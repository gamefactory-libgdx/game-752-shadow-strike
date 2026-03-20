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
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.shadowstrike901873.app.Constants;
import com.shadowstrike901873.app.MainGame;
import com.shadowstrike901873.app.UiFactory;

/**
 * Abstract base for all three dojo game screens.
 * Subclasses provide: background path, speed multiplier, max beams, dojo index.
 */
public abstract class BaseGameScreen implements Screen {

    // ── Subclass config ────────────────────────────────────────────────────────
    protected abstract String getBackground();
    protected abstract float  getSpeedMultiplier();   // affects how fast spawn interval shrinks
    protected abstract int    getMaxSimultaneousBeams();
    protected abstract int    getDojo();

    // ── Beam constants ─────────────────────────────────────────────────────────
    private static final int   BEAM_STATE_WARNING = 0;
    private static final int   BEAM_STATE_ACTIVE  = 1;
    private static final int   BEAM_STATE_FADING  = 2;
    private static final float FADING_DURATION    = 0.3f;

    // 5 fixed horizontal lanes (center x of each beam)
    private static final float[] LANES = { 60f, 150f, 240f, 330f, 420f };

    // Player skin textures — loaded from sprites/character/
    private static final String[] SKIN_TEXTURES = {
        "sprites/character/Ship_LVL_1.png",
        "sprites/character/Ship_LVL_2.png",
        "sprites/character/Ship_LVL_3.png",
        "sprites/character/Ship_LVL_4.png",
        "sprites/character/Ship_LVL_5.png",
        "sprites/character/Ship_LVL_5.png"   // skin 5 shares skin 4 sprite
    };

    private static final String BEAM_TEX = "sprites/character/Laser_1_1.png";

    // ── Engine ──────────────────────────────────────────────────────────────────
    protected final MainGame game;
    private OrthographicCamera camera;
    private Viewport viewport;
    private Stage    hudStage;
    private ShapeRenderer shapeRenderer;

    // HUD labels (updated every frame)
    private Label livesLabel;
    private Label scrollsLabel;
    private Label comboLabel;
    private Label scoreLabel;

    // Player state
    private float playerX;
    private float playerY = Constants.PLAYER_START_Y;
    private int   lives;
    private float invincibilityTimer;
    private static final float INVINCIBILITY_DURATION = 1.5f;

    // Beam list
    private final Array<float[]> beams = new Array<>();
    // Each float[]: [x-center, state, timer, hitPlayer(0/1)]

    // Spawn timing
    private float spawnTimer;
    private float spawnInterval;

    // Score / combo / scrolls
    private int   score;
    private int   scrollsEarned;
    private float survivalTime;
    private int   dodgeCount;          // consecutive beam dodges
    private float comboMultiplier;
    private float scoreAccumTimer;

    // Power-ups (read from prefs, consumed for this run)
    private boolean shieldActive;
    private float   shieldTimer;
    private boolean doubleScoreActive;

    // Game over flag
    private boolean gameOver;

    public BaseGameScreen(MainGame game) {
        this.game = game;

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        hudStage = new Stage(viewport, game.batch);

        shapeRenderer = new ShapeRenderer();
        shapeRenderer.setProjectionMatrix(camera.combined);

        preloadTextures();
        initGame();
        buildHud();

        game.playMusic(Constants.MUSIC_GAMEPLAY);
    }

    // ── Asset loading ───────────────────────────────────────────────────────────

    private void preloadTextures() {
        String bg = getBackground();
        if (!game.manager.isLoaded(bg))
            game.manager.load(bg, Texture.class);

        if (!game.manager.isLoaded(BEAM_TEX))
            game.manager.load(BEAM_TEX, Texture.class);

        for (String s : SKIN_TEXTURES) {
            if (!game.manager.isLoaded(s))
                game.manager.load(s, Texture.class);
        }

        game.manager.finishLoading();
    }

    // ── Initialise game state ───────────────────────────────────────────────────

    private void initGame() {
        playerX  = Constants.PLAYER_START_X;
        playerY  = Constants.PLAYER_START_Y;
        lives    = Constants.PLAYER_MAX_LIVES;
        invincibilityTimer = 0f;

        spawnInterval = Constants.BEAM_SPAWN_INTERVAL_INIT;
        spawnTimer    = spawnInterval;

        score          = 0;
        scrollsEarned  = 0;
        survivalTime   = 0f;
        dodgeCount     = 0;
        comboMultiplier = 1.0f;
        scoreAccumTimer = 0f;
        gameOver       = false;

        beams.clear();

        // Apply power-ups from prefs (consumed once per run)
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        if (prefs.getBoolean(Constants.PREF_SHIELD, false)) {
            shieldActive = true;
            shieldTimer  = Constants.SHIELD_DURATION;
            invincibilityTimer = Constants.SHIELD_DURATION;
            prefs.putBoolean(Constants.PREF_SHIELD, false);
            prefs.flush();
        }
        if (prefs.getBoolean(Constants.PREF_DOUBLE, false)) {
            doubleScoreActive = true;
            prefs.putBoolean(Constants.PREF_DOUBLE, false);
            prefs.flush();
        }
    }

    // ── HUD (Stage) ─────────────────────────────────────────────────────────────

    private void buildHud() {
        Label.LabelStyle hudStyle   = new Label.LabelStyle(game.fontHud,  Color.WHITE);
        Label.LabelStyle smallStyle = new Label.LabelStyle(game.fontSmall, Color.WHITE);
        TextButton.TextButtonStyle roundStyle = UiFactory.makeRoundStyle(game.manager, game.fontSmall);

        // Scroll counter — figma top-Y=85, h=40, x=left@20 → libgdxY = 854-85-40 = 729
        scrollsLabel = new Label("SCR: 0", smallStyle);
        scrollsLabel.setPosition(20f, 729f);
        hudStage.addActor(scrollsLabel);

        // Lives — figma top-Y=85, h=40, x=right@20 → libgdxY = 729, x = 480-20-60 = 400
        livesLabel = new Label("♥♥♥", smallStyle);
        livesLabel.setPosition(400f, 729f);
        hudStage.addActor(livesLabel);

        // Combo — figma top-Y=765, h=36 → libgdxY = 854-765-36 = 53
        comboLabel = new Label("COMBO x1", hudStyle);
        comboLabel.setWidth(360f);
        comboLabel.setAlignment(Align.center);
        comboLabel.setPosition((Constants.WORLD_WIDTH - 360f) / 2f, 53f);
        hudStage.addActor(comboLabel);

        // Score — figma top-Y=815, h=36 → libgdxY = 854-815-36 = 3
        scoreLabel = new Label("SCORE: 0", hudStyle);
        scoreLabel.setWidth(360f);
        scoreLabel.setAlignment(Align.center);
        scoreLabel.setPosition((Constants.WORLD_WIDTH - 360f) / 2f, 3f);
        hudStage.addActor(scoreLabel);

        // PAUSE button — figma top-Y=30, h=50, x=right@20 → libgdxY = 774, x=410
        TextButton pauseBtn = UiFactory.makeButton("||", roundStyle,
                Constants.BTN_W_PAUSE, Constants.BTN_H_PAUSE);
        pauseBtn.setPosition(410f, 774f);
        pauseBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.playSound(Constants.SFX_CLICK);
                game.setScreen(new PauseScreen(game, BaseGameScreen.this, getDojo()));
            }
        });
        hudStage.addActor(pauseBtn);
    }

    // ── Update ──────────────────────────────────────────────────────────────────

    private void update(float delta) {
        if (gameOver) return;

        survivalTime += delta;

        // Survival score — every second
        scoreAccumTimer += delta;
        if (scoreAccumTimer >= 1.0f) {
            scoreAccumTimer -= 1.0f;
            int gain = Constants.SCORE_SURVIVE_SEC;
            if (doubleScoreActive) gain *= 2;
            score += gain;
        }

        // Shield power-up timer
        if (shieldActive) {
            shieldTimer -= delta;
            if (shieldTimer <= 0f) {
                shieldActive = false;
                invincibilityTimer = 0f;
            }
        }

        // Invincibility cooldown (after hit)
        if (!shieldActive && invincibilityTimer > 0f) {
            invincibilityTimer -= delta;
        }

        // Player movement — poll touch (avoids Stage event consumption issues)
        if (Gdx.input.isTouched()) {
            float tx = Gdx.input.getX();
            // Convert screen X to viewport X
            float worldX = tx / Gdx.graphics.getWidth() * Constants.WORLD_WIDTH;
            if (worldX < Constants.WORLD_WIDTH / 2f) {
                playerX -= Constants.PLAYER_MOVE_SPEED * delta;
            } else {
                playerX += Constants.PLAYER_MOVE_SPEED * delta;
            }
            playerX = Math.max(0f, Math.min(Constants.WORLD_WIDTH - Constants.PLAYER_WIDTH, playerX));
        }

        // Spawn timer — decreases over time (difficulty ramp-up)
        spawnTimer -= delta;
        if (spawnTimer <= 0f) {
            spawnBeam();
            // Shrink interval, but respect minimum
            spawnInterval = Math.max(
                    Constants.BEAM_SPAWN_INTERVAL_MIN,
                    spawnInterval - Constants.BEAM_INTERVAL_DECREMENT * getSpeedMultiplier());
            spawnTimer = spawnInterval;
        }

        // Update existing beams
        Rectangle playerRect = new Rectangle(playerX, playerY,
                Constants.PLAYER_WIDTH, Constants.PLAYER_HEIGHT);

        for (int i = beams.size - 1; i >= 0; i--) {
            float[] b = beams.get(i);
            // b[0]=centerX  b[1]=state  b[2]=timer  b[3]=hitPlayer
            b[2] -= delta;

            if ((int)b[1] == BEAM_STATE_WARNING && b[2] <= 0f) {
                b[1] = BEAM_STATE_ACTIVE;
                b[2] = Constants.BEAM_ACTIVE_TIME;
                b[3] = 0f; // not hit yet
            } else if ((int)b[1] == BEAM_STATE_ACTIVE) {
                // Collision check — only if not invincible
                if (invincibilityTimer <= 0f) {
                    Rectangle beamRect = new Rectangle(
                            b[0] - Constants.BEAM_WIDTH / 2f, 0f,
                            Constants.BEAM_WIDTH, Constants.WORLD_HEIGHT);
                    if (beamRect.overlaps(playerRect)) {
                        b[3] = 1f; // mark as hit
                        onPlayerHit();
                    }
                }
                if (b[2] <= 0f) {
                    // Beam deactivated — was player in it?
                    if (b[3] == 0f) {
                        // Successful dodge!
                        onBeamDodged();
                    }
                    b[1] = BEAM_STATE_FADING;
                    b[2] = FADING_DURATION;
                }
            } else if ((int)b[1] == BEAM_STATE_FADING && b[2] <= 0f) {
                beams.removeIndex(i);
            }
        }

        // Update HUD labels
        updateHudLabels();
    }

    private void spawnBeam() {
        int activeCount = 0;
        boolean[] laneOccupied = new boolean[LANES.length];
        for (float[] b : beams) {
            if ((int)b[1] == BEAM_STATE_WARNING || (int)b[1] == BEAM_STATE_ACTIVE) {
                for (int i = 0; i < LANES.length; i++) {
                    if (Math.abs(b[0] - LANES[i]) < 1f) {
                        laneOccupied[i] = true;
                    }
                }
                activeCount++;
            }
        }
        if (activeCount >= getMaxSimultaneousBeams()) return;

        // Collect free lanes
        Array<Integer> freeLanes = new Array<>();
        for (int i = 0; i < LANES.length; i++) {
            if (!laneOccupied[i]) freeLanes.add(i);
        }
        if (freeLanes.size == 0) return;

        int chosen = freeLanes.get(MathUtils.random(freeLanes.size - 1));
        beams.add(new float[]{ LANES[chosen], BEAM_STATE_WARNING,
                Constants.BEAM_WARNING_TIME, 0f });
        game.playSound(Constants.SFX_SHOOT);
    }

    private void onPlayerHit() {
        if (invincibilityTimer > 0f) return; // already invincible
        lives--;
        dodgeCount     = 0;
        comboMultiplier = 1.0f;
        game.playSound(Constants.SFX_HIT);
        if (lives <= 0) {
            triggerGameOver();
        } else {
            invincibilityTimer = INVINCIBILITY_DURATION;
        }
    }

    private void onBeamDodged() {
        dodgeCount++;
        int scrollGain = Constants.SCROLL_REWARD_PER_DODGE;

        // Update combo multiplier
        if (dodgeCount >= Constants.COMBO_THRESHOLD) {
            comboMultiplier = Math.min(
                    1.0f + (float)(dodgeCount - Constants.COMBO_THRESHOLD + 1) * 0.5f,
                    Constants.COMBO_MULTIPLIER_MAX);
            scrollGain += Constants.SCROLL_COMBO_BONUS;
        }

        int scoreGain = (int)(Constants.SCORE_DODGE * comboMultiplier);
        if (doubleScoreActive) scoreGain *= 2;
        score += scoreGain;
        scrollsEarned += scrollGain;

        game.playSound(Constants.SFX_COIN);
    }

    private void triggerGameOver() {
        if (gameOver) return;
        gameOver = true;
        scrollsEarned += Constants.SCROLL_SURVIVE_BONUS;
        game.playSound(Constants.SFX_GAME_OVER);
        game.setScreen(new GameOverScreen(game, score, scrollsEarned));
    }

    private void updateHudLabels() {
        // Lives hearts
        StringBuilder hearts = new StringBuilder();
        for (int i = 0; i < Constants.PLAYER_MAX_LIVES; i++) {
            hearts.append(i < lives ? "* " : "  ");
        }
        livesLabel.setText("HP:" + lives);
        scrollsLabel.setText("SCR:" + scrollsEarned);

        int comboDisplay = (int) comboMultiplier;
        comboLabel.setText("COMBO x" + comboDisplay
                + (dodgeCount >= Constants.COMBO_THRESHOLD ? " !!!" : ""));
        scoreLabel.setText("SCORE: " + score);
    }

    // ── Render ──────────────────────────────────────────────────────────────────

    @Override
    public void render(float delta) {
        // Update game logic FIRST (before stage.act — avoids pause button timing issues)
        update(delta);

        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // 1 — Background
        game.batch.begin();
        game.batch.draw(game.manager.get(getBackground(), Texture.class),
                0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        game.batch.end();

        // 2 — Beams (ShapeRenderer)
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        for (float[] b : beams) {
            float cx     = b[0];
            float left   = cx - Constants.BEAM_WIDTH / 2f;
            int   state  = (int)b[1];
            float timer  = b[2];

            if (state == BEAM_STATE_WARNING) {
                // Yellow/orange pulsing warning column (partial transparency)
                float alpha = 0.4f + 0.3f * MathUtils.sin(timer * 10f);
                shapeRenderer.setColor(1f, 0.85f, 0f, alpha);
                shapeRenderer.rect(left, 0f, Constants.BEAM_WIDTH, Constants.WORLD_HEIGHT);

                // Bright warning indicator at top
                shapeRenderer.setColor(1f, 1f, 0f, 0.9f);
                shapeRenderer.rect(left - 4f, Constants.WORLD_HEIGHT - 80f,
                        Constants.BEAM_WIDTH + 8f, 60f);
            } else if (state == BEAM_STATE_ACTIVE) {
                // Bright cyan lethal beam
                shapeRenderer.setColor(0f, 0.85f, 1f, 0.95f);
                shapeRenderer.rect(left, 0f, Constants.BEAM_WIDTH, Constants.WORLD_HEIGHT);
                // Bright core
                shapeRenderer.setColor(1f, 1f, 1f, 0.8f);
                shapeRenderer.rect(left + 4f, 0f, Constants.BEAM_WIDTH - 8f, Constants.WORLD_HEIGHT);
            } else if (state == BEAM_STATE_FADING) {
                // Fade out
                float progress = timer / FADING_DURATION;
                shapeRenderer.setColor(0f, 0.85f, 1f, progress * 0.5f);
                shapeRenderer.rect(left, 0f, Constants.BEAM_WIDTH, Constants.WORLD_HEIGHT);
            }
        }
        shapeRenderer.end();

        // 3 — Player sprite
        int   skinIdx    = Math.min(Gdx.app.getPreferences(Constants.PREFS_NAME)
                .getInteger(Constants.PREF_SKIN, 0), SKIN_TEXTURES.length - 1);
        Texture playerTex = game.manager.get(SKIN_TEXTURES[skinIdx], Texture.class);

        game.batch.begin();
        // Flash when invincible
        if (invincibilityTimer > 0f && !shieldActive) {
            float flash = ((int)(invincibilityTimer * 8f)) % 2 == 0 ? 1f : 0.2f;
            game.batch.setColor(flash, flash, flash, 1f);
        } else if (shieldActive) {
            game.batch.setColor(0f, 0.85f, 1f, 0.9f);
        } else {
            game.batch.setColor(Color.WHITE);
        }
        game.batch.draw(playerTex, playerX, playerY,
                Constants.PLAYER_WIDTH, Constants.PLAYER_HEIGHT);
        game.batch.setColor(Color.WHITE);
        game.batch.end();

        // 4 — HUD stage (ALWAYS act — so pause button fires even when paused)
        hudStage.act(delta);
        hudStage.draw();
    }

    // ── Screen lifecycle ────────────────────────────────────────────────────────

    @Override
    public void show() {
        // Re-register input every time this screen becomes active (fixes pause return bug)
        Gdx.input.setInputProcessor(new InputMultiplexer(hudStage, new InputAdapter() {
            @Override public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.BACK) {
                    game.setScreen(new PauseScreen(game, BaseGameScreen.this, getDojo()));
                    return true;
                }
                return false;
            }
        }));
    }

    @Override public void resize(int w, int h) {
        viewport.update(w, h, true);
        shapeRenderer.setProjectionMatrix(camera.combined);
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        hudStage.dispose();
        shapeRenderer.dispose();
    }
}
