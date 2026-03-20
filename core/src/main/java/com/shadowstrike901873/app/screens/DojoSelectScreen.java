package com.shadowstrike901873.app.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Preferences;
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

public class DojoSelectScreen implements Screen {

    private static final String BG = "ui/dojo_select.png";

    private final MainGame game;
    private OrthographicCamera camera;
    private Viewport viewport;
    private Stage stage;

    public DojoSelectScreen(MainGame game) {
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
        Label.LabelStyle smallLabelStyle = new Label.LabelStyle(game.fontSmall, Color.WHITE);

        // Page title — figma top-Y=110, h=36 → libgdxY = 854-110-36 = 708
        Label pageTitle = new Label("SELECT DOJO", titleStyle);
        pageTitle.setWidth(300f);
        pageTitle.setAlignment(Align.center);
        pageTitle.setPosition((Constants.WORLD_WIDTH - 300f) / 2f, 708f);
        stage.addActor(pageTitle);

        // ── Bamboo Maze ──
        // Card — figma top-Y=210, h=160 → libgdxY = 484
        TextButton bambooBtn = UiFactory.makeButton("BAMBOO MAZE", rectStyle, 200f, 130f);
        bambooBtn.setPosition((Constants.WORLD_WIDTH - 200f) / 2f, 484f);
        bambooBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.playSound(Constants.SFX_CLICK);
                Preferences p = Gdx.app.getPreferences(Constants.PREFS_NAME);
                p.putInteger(Constants.PREF_DOJO, Constants.DOJO_BAMBOO);
                p.flush();
                game.setScreen(new BambooScreen(game));
            }
        });
        stage.addActor(bambooBtn);

        // Difficulty label — figma top-Y=380, h=24 → libgdxY = 450
        Label bambooLabel = new Label("EASY", smallLabelStyle);
        bambooLabel.setWidth(200f);
        bambooLabel.setAlignment(Align.center);
        bambooLabel.setPosition((Constants.WORLD_WIDTH - 200f) / 2f, 450f);
        stage.addActor(bambooLabel);

        // ── Shadow Sanctum ──
        // Card — figma top-Y=430, h=160 → libgdxY = 264
        TextButton sanctumBtn = UiFactory.makeButton("SHADOW SANCTUM", rectStyle, 200f, 130f);
        sanctumBtn.setPosition((Constants.WORLD_WIDTH - 200f) / 2f, 264f);
        sanctumBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.playSound(Constants.SFX_CLICK);
                Preferences p = Gdx.app.getPreferences(Constants.PREFS_NAME);
                p.putInteger(Constants.PREF_DOJO, Constants.DOJO_SANCTUM);
                p.flush();
                game.setScreen(new SanctumScreen(game));
            }
        });
        stage.addActor(sanctumBtn);

        // Difficulty label — figma top-Y=600, h=24 → libgdxY = 230
        Label sanctumLabel = new Label("MEDIUM", smallLabelStyle);
        sanctumLabel.setWidth(200f);
        sanctumLabel.setAlignment(Align.center);
        sanctumLabel.setPosition((Constants.WORLD_WIDTH - 200f) / 2f, 230f);
        stage.addActor(sanctumLabel);

        // ── Void Chamber ──
        // Card — figma top-Y=650, h=160 → libgdxY = 44
        TextButton voidBtn = UiFactory.makeButton("VOID CHAMBER", rectStyle, 200f, 130f);
        voidBtn.setPosition((Constants.WORLD_WIDTH - 200f) / 2f, 84f);
        voidBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.playSound(Constants.SFX_CLICK);
                Preferences p = Gdx.app.getPreferences(Constants.PREFS_NAME);
                p.putInteger(Constants.PREF_DOJO, Constants.DOJO_VOID);
                p.flush();
                game.setScreen(new VoidScreen(game));
            }
        });
        stage.addActor(voidBtn);

        // Difficulty label — figma top-Y=820, h=24 → libgdxY = 10
        Label voidLabel = new Label("HARD", smallLabelStyle);
        voidLabel.setWidth(200f);
        voidLabel.setAlignment(Align.center);
        voidLabel.setPosition((Constants.WORLD_WIDTH - 200f) / 2f, 54f);
        stage.addActor(voidLabel);

        // BACK button — figma top-Y=30, h=44 → libgdxY = 780, x=left@20
        TextButton backBtn = UiFactory.makeButton("BACK", smallStyle,
                Constants.BTN_W_SMALL, Constants.BTN_H_SMALL);
        backBtn.setPosition(20f, 780f);
        backBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.playSound(Constants.SFX_BACK);
                game.setScreen(new MainMenuScreen(game));
            }
        });
        stage.addActor(backBtn);

        // SHOP button — top-right
        TextButton shopBtn = UiFactory.makeButton("SHOP", smallStyle,
                Constants.BTN_W_SMALL, Constants.BTN_H_SMALL);
        shopBtn.setPosition(Constants.WORLD_WIDTH - Constants.BTN_W_SMALL - 20f, 780f);
        shopBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.playSound(Constants.SFX_CLICK);
                game.setScreen(new ShopScreen(game));
            }
        });
        stage.addActor(shopBtn);

        // HOW TO PLAY button — below back
        TextButton howBtn = UiFactory.makeButton("HOW TO PLAY", smallStyle,
                Constants.BTN_W_SMALL + 60f, Constants.BTN_H_SMALL);
        howBtn.setPosition((Constants.WORLD_WIDTH - Constants.BTN_W_SMALL - 60f) / 2f, 780f);
        howBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.playSound(Constants.SFX_CLICK);
                game.setScreen(new HowToPlayScreen(game));
            }
        });
        stage.addActor(howBtn);
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(new InputMultiplexer(stage, new InputAdapter() {
            @Override public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.BACK) {
                    game.setScreen(new MainMenuScreen(game));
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
