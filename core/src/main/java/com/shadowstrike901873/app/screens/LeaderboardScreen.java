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

public class LeaderboardScreen implements Screen {

    private static final String BG = "ui/leaderboard.png";

    // Figma row layout: first row top-Y=230, each row h=40, spacing=40
    // libgdxY = 854 - topY - 40
    private static final float ROW_HEIGHT  = 40f;
    private static final int   ROW_COUNT   = Constants.LEADERBOARD_SIZE;

    private final MainGame game;
    private OrthographicCamera camera;
    private Viewport viewport;
    private Stage stage;

    /** Insert a score into the top-10 leaderboard stored in SharedPreferences. */
    public static void addScore(int newScore) {
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        int[] scores = new int[ROW_COUNT];
        for (int i = 0; i < ROW_COUNT; i++) {
            scores[i] = prefs.getInteger(Constants.PREF_SCORES_PREFIX + i, 0);
        }
        // Insert and sort descending
        for (int i = 0; i < ROW_COUNT; i++) {
            if (newScore > scores[i]) {
                // Shift down
                for (int j = ROW_COUNT - 1; j > i; j--) {
                    scores[j] = scores[j - 1];
                }
                scores[i] = newScore;
                break;
            }
        }
        for (int i = 0; i < ROW_COUNT; i++) {
            prefs.putInteger(Constants.PREF_SCORES_PREFIX + i, scores[i]);
        }
        prefs.flush();
    }

    public LeaderboardScreen(MainGame game) {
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

        Label.LabelStyle titleStyle = new Label.LabelStyle(game.fontTitle,
                com.badlogic.gdx.graphics.Color.WHITE);
        Label.LabelStyle bodyStyle  = new Label.LabelStyle(game.fontBody,
                com.badlogic.gdx.graphics.Color.WHITE);
        Label.LabelStyle rowStyle   = new Label.LabelStyle(game.fontSmall,
                com.badlogic.gdx.graphics.Color.WHITE);

        // Title — figma top-Y=100, h=56 → libgdxY = 854-100-56 = 698
        Label titleLabel = new Label("LEADERBOARD", titleStyle);
        titleLabel.setWidth(300f);
        titleLabel.setAlignment(Align.center);
        titleLabel.setPosition((Constants.WORLD_WIDTH - 300f) / 2f, 698f);
        stage.addActor(titleLabel);

        // Column headers — figma top-Y=190, h=32 → libgdxY = 854-190-32 = 632
        Label rankHeader  = new Label("#",     bodyStyle);
        Label scoreHeader = new Label("SCORE", bodyStyle);
        rankHeader.setPosition(30f, 632f);
        scoreHeader.setPosition(Constants.WORLD_WIDTH - 30f - scoreHeader.getPrefWidth(), 632f);
        stage.addActor(rankHeader);
        stage.addActor(scoreHeader);

        // Load scores from prefs
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);

        // Rows — figma row 1 top-Y=230, each row 40px tall, 40px spacing
        // libgdxY for row i = 854 - (230 + i*40) - 40 = 584 - i*40
        for (int i = 0; i < ROW_COUNT; i++) {
            int rowScore = prefs.getInteger(Constants.PREF_SCORES_PREFIX + i, 0);
            float rowY   = 584f - i * ROW_HEIGHT;

            Label rankLabel  = new Label((i + 1) + ".", rowStyle);
            rankLabel.setPosition(30f, rowY);
            stage.addActor(rankLabel);

            String scoreText = rowScore > 0 ? String.valueOf(rowScore) : "---";
            Label scoreLabel = new Label(scoreText, rowStyle);
            scoreLabel.setPosition(Constants.WORLD_WIDTH - 110f, rowY);
            stage.addActor(scoreLabel);
        }

        // BACK — figma top-Y=30, h=44 → libgdxY = 854-30-44 = 780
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
