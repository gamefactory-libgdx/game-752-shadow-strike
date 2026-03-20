package com.shadowstrike901873.app.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Screen;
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

public class SettingsScreen implements Screen {

    private static final String BG = "ui/settings.png";

    private final MainGame game;
    private OrthographicCamera camera;
    private Viewport viewport;
    private Stage stage;

    private TextButton musicToggleBtn;
    private TextButton sfxToggleBtn;

    public SettingsScreen(MainGame game) {
        this.game = game;

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage    = new Stage(viewport, game.batch);

        if (!game.manager.isLoaded(BG)) {
            game.manager.load(BG, Texture.class);
            game.manager.finishLoading();
        }

        // Sync state from prefs
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        game.musicEnabled = prefs.getBoolean(Constants.PREF_MUSIC, true);
        game.sfxEnabled   = prefs.getBoolean(Constants.PREF_SFX,   true);

        buildUI();
        game.playMusic(Constants.MUSIC_MENU);
    }

    private void buildUI() {
        TextButton.TextButtonStyle rectStyle  = UiFactory.makeRectStyle(game.manager, game.fontBody);
        TextButton.TextButtonStyle smallStyle = UiFactory.makeRectStyle(game.manager, game.fontSmall);

        Label.LabelStyle titleStyle = new Label.LabelStyle(game.fontTitle,
                com.badlogic.gdx.graphics.Color.WHITE);
        Label.LabelStyle bodyStyle  = new Label.LabelStyle(game.fontBody,
                com.badlogic.gdx.graphics.Color.WHITE);

        // Title — figma top-Y=95, h=48 → libgdxY = 854-95-48 = 711
        Label titleLabel = new Label("SETTINGS", titleStyle);
        titleLabel.setWidth(300f);
        titleLabel.setAlignment(Align.center);
        titleLabel.setPosition((Constants.WORLD_WIDTH - 300f) / 2f, 711f);
        stage.addActor(titleLabel);

        // Sound label — figma top-Y=165, h=48 → libgdxY = 854-165-48 = 641
        Label soundLabel = new Label("SOUND EFFECTS", bodyStyle);
        soundLabel.setPosition(40f, 641f);
        stage.addActor(soundLabel);

        // Sound toggle — figma top-Y=175, h=32 → libgdxY = 854-175-32 = 647
        sfxToggleBtn = UiFactory.makeButton(
                game.sfxEnabled ? "ON" : "OFF", rectStyle, 100f, 44f);
        sfxToggleBtn.setPosition(Constants.WORLD_WIDTH - 40f - 100f, 647f);
        sfxToggleBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
                game.sfxEnabled = !game.sfxEnabled;
                prefs.putBoolean(Constants.PREF_SFX, game.sfxEnabled);
                prefs.flush();
                sfxToggleBtn.setText(game.sfxEnabled ? "ON" : "OFF");
                if (game.sfxEnabled)
                    game.manager.get(Constants.SFX_TOGGLE,
                            com.badlogic.gdx.audio.Sound.class).play(0.5f);
            }
        });
        stage.addActor(sfxToggleBtn);

        // Music label — figma top-Y=245, h=48 → libgdxY = 854-245-48 = 561
        Label musicLabel = new Label("MUSIC", bodyStyle);
        musicLabel.setPosition(40f, 561f);
        stage.addActor(musicLabel);

        // Music toggle — figma top-Y=255, h=32 → libgdxY = 854-255-32 = 567
        musicToggleBtn = UiFactory.makeButton(
                game.musicEnabled ? "ON" : "OFF", rectStyle, 100f, 44f);
        musicToggleBtn.setPosition(Constants.WORLD_WIDTH - 40f - 100f, 567f);
        musicToggleBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
                game.musicEnabled = !game.musicEnabled;
                prefs.putBoolean(Constants.PREF_MUSIC, game.musicEnabled);
                prefs.flush();
                if (game.currentMusic != null) {
                    if (game.musicEnabled) game.currentMusic.play();
                    else                   game.currentMusic.pause();
                }
                musicToggleBtn.setText(game.musicEnabled ? "ON" : "OFF");
                if (game.sfxEnabled)
                    game.manager.get(Constants.SFX_TOGGLE,
                            com.badlogic.gdx.audio.Sound.class).play(0.5f);
            }
        });
        stage.addActor(musicToggleBtn);

        // BACK button — figma top-Y=30, h=44 → libgdxY = 854-30-44 = 780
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
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(new InputMultiplexer(stage, new InputAdapter() {
            @Override public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.BACK) {
                    game.playSound(Constants.SFX_BACK);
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

    @Override
    public void dispose() {
        stage.dispose();
    }
}
