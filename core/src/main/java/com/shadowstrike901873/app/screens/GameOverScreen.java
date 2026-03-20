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

public class GameOverScreen implements Screen {

    private static final String BG = "ui/game_over.png";

    private final MainGame game;
    private final int score;
    private final int scrollsEarned;

    private OrthographicCamera camera;
    private Viewport viewport;
    private Stage stage;

    /** @param score        final run score
     *  @param scrollsEarned scrolls (currency) collected this run */
    public GameOverScreen(MainGame game, int score, int scrollsEarned) {
        this.game          = game;
        this.score         = score;
        this.scrollsEarned = scrollsEarned;

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage    = new Stage(viewport, game.batch);

        if (!game.manager.isLoaded(BG)) {
            game.manager.load(BG, Texture.class);
            game.manager.finishLoading();
        }

        // Persist high score and add to leaderboard
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        int best = prefs.getInteger(Constants.PREF_HIGH_SCORE, 0);
        if (score > best) {
            prefs.putInteger(Constants.PREF_HIGH_SCORE, score);
            prefs.flush();
        }
        // Add scrolls earned to running balance
        int balance = prefs.getInteger(Constants.PREF_SCROLLS, 0) + scrollsEarned;
        prefs.putInteger(Constants.PREF_SCROLLS, balance);
        prefs.flush();

        LeaderboardScreen.addScore(score);

        buildUI(prefs.getInteger(Constants.PREF_HIGH_SCORE, 0));
        game.playMusicOnce(Constants.MUSIC_GAME_OVER);
    }

    private void buildUI(int bestScore) {
        TextButton.TextButtonStyle rectStyle  = UiFactory.makeRectStyle(game.manager, game.fontBody);
        TextButton.TextButtonStyle smallStyle = UiFactory.makeRectStyle(game.manager, game.fontSmall);

        Label.LabelStyle titleStyle = new Label.LabelStyle(game.fontTitle,
                com.badlogic.gdx.graphics.Color.WHITE);
        Label.LabelStyle bodyStyle  = new Label.LabelStyle(game.fontBody,
                com.badlogic.gdx.graphics.Color.WHITE);
        Label.LabelStyle smallLabelStyle = new Label.LabelStyle(game.fontSmall,
                com.badlogic.gdx.graphics.Color.WHITE);

        // "GAME OVER" title — figma top-Y=95, h=48 → libgdxY = 854-95-48 = 711
        Label titleLabel = new Label("GAME OVER", titleStyle);
        titleLabel.setWidth(300f);
        titleLabel.setAlignment(Align.center);
        titleLabel.setPosition((Constants.WORLD_WIDTH - 300f) / 2f, 711f);
        stage.addActor(titleLabel);

        // Final score — figma top-Y=190, h=40 → libgdxY = 854-190-40 = 624
        Label scoreLabel = new Label("SCORE:  " + score, bodyStyle);
        scoreLabel.setWidth(320f);
        scoreLabel.setAlignment(Align.center);
        scoreLabel.setPosition((Constants.WORLD_WIDTH - 320f) / 2f, 624f);
        stage.addActor(scoreLabel);

        // Personal best — figma top-Y=245, h=40 → libgdxY = 854-245-40 = 569
        Label bestLabel = new Label("BEST:   " + bestScore, bodyStyle);
        bestLabel.setWidth(320f);
        bestLabel.setAlignment(Align.center);
        bestLabel.setPosition((Constants.WORLD_WIDTH - 320f) / 2f, 569f);
        stage.addActor(bestLabel);

        // Scrolls earned — figma top-Y=300, h=40 → libgdxY = 854-300-40 = 514
        Label scrollsLabel = new Label("SCROLLS:  +" + scrollsEarned, smallLabelStyle);
        scrollsLabel.setWidth(320f);
        scrollsLabel.setAlignment(Align.center);
        scrollsLabel.setPosition((Constants.WORLD_WIDTH - 320f) / 2f, 514f);
        stage.addActor(scrollsLabel);

        // PLAY AGAIN — figma top-Y=580, h=56 → libgdxY = 854-580-56 = 218
        TextButton retryBtn = UiFactory.makeButton("PLAY AGAIN", rectStyle,
                Constants.BTN_W_MAIN, Constants.BTN_H_MAIN);
        retryBtn.setPosition((Constants.WORLD_WIDTH - Constants.BTN_W_MAIN) / 2f, 218f);
        retryBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.playSound(Constants.SFX_CLICK);
                game.setScreen(new DojoSelectScreen(game));
            }
        });
        stage.addActor(retryBtn);

        // MAIN MENU — figma top-Y=655, h=56 → libgdxY = 854-655-56 = 143
        TextButton menuBtn = UiFactory.makeButton("MAIN MENU", rectStyle,
                Constants.BTN_W_MAIN, Constants.BTN_H_MAIN);
        menuBtn.setPosition((Constants.WORLD_WIDTH - Constants.BTN_W_MAIN) / 2f, 143f);
        menuBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.playSound(Constants.SFX_CLICK);
                game.setScreen(new MainMenuScreen(game));
            }
        });
        stage.addActor(menuBtn);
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

    @Override
    public void dispose() {
        stage.dispose();
    }
}
