package com.shadowstrike901873.app.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.shadowstrike901873.app.Constants;
import com.shadowstrike901873.app.MainGame;
import com.shadowstrike901873.app.UiFactory;

public class HowToPlayScreen implements Screen {

    private static final String BG = "ui/how_to_play.png";

    // Four tutorial steps
    private static final String[] STEP_TITLES = {
        "STEP 1 — MOVE",
        "STEP 2 — DODGE BEAMS",
        "STEP 3 — BUILD COMBOS",
        "STEP 4 — EARN SCROLLS"
    };
    private static final String[] STEP_BODIES = {
        "Tap the LEFT half of the screen to move your ninja left.\n" +
        "Tap the RIGHT half to move right.\n" +
        "Stay in motion — hesitation is fatal.",

        "Glowing YELLOW warning lines appear above beam lanes.\n" +
        "When the beam turns CYAN it fires — you have ~1 second\n" +
        "to move clear. Getting hit costs 1 life (you have 3).",

        "Dodge 5 beams in a row to activate your COMBO.\n" +
        "Each additional dodge increases the score multiplier\n" +
        "up to 4×. Getting hit resets the combo to zero.",

        "Every dodged beam earns SCROLLS (your currency).\n" +
        "Combo dodges earn bonus Scrolls.\n" +
        "Spend Scrolls in the SHOP for new ninja units\n" +
        "and power-ups like Shield, Magnet, and 2× Score."
    };

    private final MainGame game;
    private OrthographicCamera camera;
    private Viewport viewport;
    private Stage    stage;

    private int currentStep = 0;

    // Stage actors that change per step
    private Label stepTitleLabel;
    private Label stepBodyLabel;
    private Label stepCounterLabel;

    public HowToPlayScreen(MainGame game) {
        this.game = game;

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage    = new Stage(viewport, game.batch);

        if (!game.manager.isLoaded(BG)) {
            game.manager.load(BG, Texture.class);
            game.manager.finishLoading();
        }

        buildUI();
        game.playMusic(Constants.MUSIC_MENU);
    }

    private void buildUI() {
        TextButton.TextButtonStyle rectStyle  = UiFactory.makeRectStyle(game.manager, game.fontBody);
        TextButton.TextButtonStyle smallStyle = UiFactory.makeRectStyle(game.manager, game.fontSmall);

        Label.LabelStyle titleStyle = new Label.LabelStyle(game.fontTitle, Color.WHITE);
        Label.LabelStyle bodyStyle  = new Label.LabelStyle(game.fontBody,  Color.WHITE);
        Label.LabelStyle smallLabelStyle = new Label.LabelStyle(game.fontSmall, Color.WHITE);

        // Screen title — figma top-Y=50, h=40 → libgdxY = 854-50-40 = 764
        Label screenTitle = new Label("HOW TO PLAY", titleStyle);
        screenTitle.setWidth(300f);
        screenTitle.setAlignment(Align.center);
        screenTitle.setPosition((Constants.WORLD_WIDTH - 300f) / 2f, 764f);
        stage.addActor(screenTitle);

        // CLOSE button — figma top-Y=30, h=50, x=right@20 → libgdxY=774, x=410
        TextButton closeBtn = UiFactory.makeButton("X", smallStyle, 50f, 50f);
        closeBtn.setPosition(410f, 774f);
        closeBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.playSound(Constants.SFX_BACK);
                game.setScreen(new DojoSelectScreen(game));
            }
        });
        stage.addActor(closeBtn);

        // Step counter label — e.g. "1 / 4"
        stepCounterLabel = new Label(stepCounter(), smallLabelStyle);
        stepCounterLabel.setWidth(100f);
        stepCounterLabel.setAlignment(Align.center);
        stepCounterLabel.setPosition((Constants.WORLD_WIDTH - 100f) / 2f, 68f);
        stage.addActor(stepCounterLabel);

        // ── Step card interior ────────────────────────────────────────────────────
        // Card area spans figma top-Y=110 … 760 (4 cards stacked).
        // We use one large card area and swap text content.
        // Card area: libgdxY = 854-110-650 = 94, height=650
        // Step title inside card — top of card area:
        stepTitleLabel = new Label(STEP_TITLES[currentStep], bodyStyle);
        stepTitleLabel.setWidth(340f);
        stepTitleLabel.setWrap(true);
        stepTitleLabel.setAlignment(Align.center);
        stepTitleLabel.setPosition((Constants.WORLD_WIDTH - 340f) / 2f, 560f);
        stage.addActor(stepTitleLabel);

        // Step body text
        stepBodyLabel = new Label(STEP_BODIES[currentStep], smallLabelStyle);
        stepBodyLabel.setWidth(340f);
        stepBodyLabel.setWrap(true);
        stepBodyLabel.setAlignment(Align.left);
        stepBodyLabel.setPosition((Constants.WORLD_WIDTH - 340f) / 2f, 320f);
        stage.addActor(stepBodyLabel);

        // Navigation: PREV (left) and NEXT (right) — figma top-Y=785, h=40
        // PREV: x=left@40, libgdxY = 854-785-40 = 29
        TextButton prevBtn = UiFactory.makeButton("< PREV", smallStyle, 100f, 44f);
        prevBtn.setPosition(40f, 29f);
        prevBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                if (currentStep > 0) {
                    currentStep--;
                    game.playSound(Constants.SFX_CLICK);
                    updateStepContent();
                }
            }
        });
        stage.addActor(prevBtn);

        // NEXT: x=right@40, libgdxY=29
        TextButton nextBtn = UiFactory.makeButton("NEXT >", smallStyle, 100f, 44f);
        nextBtn.setPosition(Constants.WORLD_WIDTH - 100f - 40f, 29f);
        nextBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                if (currentStep < STEP_TITLES.length - 1) {
                    currentStep++;
                    game.playSound(Constants.SFX_CLICK);
                    updateStepContent();
                } else {
                    // Last step — NEXT acts as "Start Playing"
                    game.playSound(Constants.SFX_CLICK);
                    game.setScreen(new DojoSelectScreen(game));
                }
            }
        });
        stage.addActor(nextBtn);

        // SKIP button — centered, figma top-Y=785
        TextButton skipBtn = UiFactory.makeButton("SKIP", smallStyle, 100f, 44f);
        skipBtn.setPosition((Constants.WORLD_WIDTH - 100f) / 2f, 29f);
        skipBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.playSound(Constants.SFX_BACK);
                game.setScreen(new DojoSelectScreen(game));
            }
        });
        stage.addActor(skipBtn);
    }

    private void updateStepContent() {
        stepTitleLabel.setText(STEP_TITLES[currentStep]);
        stepBodyLabel.setText(STEP_BODIES[currentStep]);
        stepCounterLabel.setText(stepCounter());
    }

    private String stepCounter() {
        return (currentStep + 1) + " / " + STEP_TITLES.length;
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(new InputMultiplexer(stage, new InputAdapter() {
            @Override public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.BACK) {
                    game.setScreen(new DojoSelectScreen(game));
                    return true;
                }
                return false;
            }
        }));
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        game.batch.begin();
        game.batch.draw(game.manager.get(BG, Texture.class),
                0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        game.batch.end();

        stage.act(delta);
        stage.draw();
    }

    @Override public void resize(int w, int h) { viewport.update(w, h, true); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override public void dispose() { stage.dispose(); }
}
