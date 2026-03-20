package com.shadowstrike901873.app.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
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

public class MainMenuScreen implements Screen {

    private static final String BG = "ui/main_menu.png";

    private final MainGame game;
    private OrthographicCamera camera;
    private Viewport viewport;
    private Stage stage;

    public MainMenuScreen(MainGame game) {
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
        TextButton.TextButtonStyle rectStyle = UiFactory.makeRectStyle(game.manager, game.fontBody);
        TextButton.TextButtonStyle smallStyle = UiFactory.makeRectStyle(game.manager, game.fontBody);

        // Title label — figma top-Y=160, h=60 → libgdxY = 854-160-60 = 634
        Label.LabelStyle titleStyle = new Label.LabelStyle(game.fontTitle,
                com.badlogic.gdx.graphics.Color.WHITE);
        Label titleLabel = new Label("SHADOW STRIKE", titleStyle);
        titleLabel.setWidth(340f);
        titleLabel.setAlignment(Align.center);
        titleLabel.setPosition((Constants.WORLD_WIDTH - 340f) / 2f, 634f);
        stage.addActor(titleLabel);

        // Subtitle — figma top-Y=225, h=28 → libgdxY = 854-225-28 = 601
        Label.LabelStyle subStyle = new Label.LabelStyle(game.fontSmall,
                com.badlogic.gdx.graphics.Color.WHITE);
        Label subLabel = new Label("REFLEX ARCADE", subStyle);
        subLabel.setWidth(280f);
        subLabel.setAlignment(Align.center);
        subLabel.setPosition((Constants.WORLD_WIDTH - 280f) / 2f, 601f);
        stage.addActor(subLabel);

        // PLAY — figma top-Y=480, h=56 → libgdxY = 854-480-56 = 318
        TextButton playBtn = UiFactory.makeButton("PLAY", rectStyle,
                Constants.BTN_W_MAIN, Constants.BTN_H_MAIN);
        playBtn.setPosition((Constants.WORLD_WIDTH - Constants.BTN_W_MAIN) / 2f, 318f);
        playBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.playSound(Constants.SFX_CLICK);
                game.setScreen(new DojoSelectScreen(game));
            }
        });
        stage.addActor(playBtn);

        // LEADERBOARD — figma top-Y=555, h=56 → libgdxY = 854-555-56 = 243
        TextButton lbBtn = UiFactory.makeButton("LEADERBOARD", rectStyle,
                Constants.BTN_W_MAIN, Constants.BTN_H_MAIN);
        lbBtn.setPosition((Constants.WORLD_WIDTH - Constants.BTN_W_MAIN) / 2f, 243f);
        lbBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.playSound(Constants.SFX_CLICK);
                game.setScreen(new LeaderboardScreen(game));
            }
        });
        stage.addActor(lbBtn);

        // SETTINGS — figma top-Y=705, h=56 → libgdxY = 854-705-56 = 93
        TextButton settBtn = UiFactory.makeButton("SETTINGS", rectStyle,
                Constants.BTN_W_MAIN, Constants.BTN_H_MAIN);
        settBtn.setPosition((Constants.WORLD_WIDTH - Constants.BTN_W_MAIN) / 2f, 93f);
        settBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.playSound(Constants.SFX_CLICK);
                game.setScreen(new SettingsScreen(game));
            }
        });
        stage.addActor(settBtn);
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(new InputMultiplexer(stage, new InputAdapter() {
            @Override public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.BACK) {
                    Gdx.app.exit();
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

    @Override
    public void dispose() {
        stage.dispose();
    }
}
