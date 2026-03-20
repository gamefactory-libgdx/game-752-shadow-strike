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

public class ShopScreen implements Screen {

    private static final String BG = "ui/shop.png";

    // Skin config: name, price, texture path
    private static final String[] SKIN_NAMES = {
        "UNIT I",  "UNIT II", "UNIT III", "UNIT IV", "UNIT V"
    };
    private static final int[] SKIN_PRICES = {
        Constants.SKIN_DEFAULT_PRICE,
        Constants.SKIN_ALT1_PRICE,
        Constants.SKIN_ALT2_PRICE,
        Constants.SKIN_ALT3_PRICE,
        Constants.SKIN_ALT4_PRICE
    };
    private static final String[] SKIN_TEXTURES = {
        "sprites/character/Ship_LVL_1.png",
        "sprites/character/Ship_LVL_2.png",
        "sprites/character/Ship_LVL_3.png",
        "sprites/character/Ship_LVL_4.png",
        "sprites/character/Ship_LVL_5.png"
    };

    private final MainGame game;
    private OrthographicCamera camera;
    private Viewport viewport;
    private Stage    stage;

    // Scroll balance label — updated after purchase
    private Label balanceLabel;

    public ShopScreen(MainGame game) {
        this.game = game;

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage    = new Stage(viewport, game.batch);

        if (!game.manager.isLoaded(BG)) {
            game.manager.load(BG, Texture.class);
            game.manager.finishLoading();
        }
        // Ensure skin textures loaded
        for (String s : SKIN_TEXTURES) {
            if (!game.manager.isLoaded(s)) {
                game.manager.load(s, Texture.class);
            }
        }
        game.manager.finishLoading();

        buildUI();
        game.playMusic(Constants.MUSIC_MENU);
    }

    private void buildUI() {
        TextButton.TextButtonStyle rectStyle  = UiFactory.makeRectStyle(game.manager, game.fontBody);
        TextButton.TextButtonStyle smallStyle = UiFactory.makeRectStyle(game.manager, game.fontSmall);

        Label.LabelStyle titleStyle = new Label.LabelStyle(game.fontTitle,  Color.WHITE);
        Label.LabelStyle bodyStyle  = new Label.LabelStyle(game.fontBody,   Color.WHITE);
        Label.LabelStyle smallLabelStyle = new Label.LabelStyle(game.fontSmall, Color.WHITE);

        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);

        // SHOP title — figma top-Y=95, h=48 → libgdxY = 854-95-48 = 711
        Label titleLabel = new Label("SHOP", titleStyle);
        titleLabel.setWidth(300f);
        titleLabel.setAlignment(Align.center);
        titleLabel.setPosition((Constants.WORLD_WIDTH - 300f) / 2f, 711f);
        stage.addActor(titleLabel);

        // Scroll balance — figma top-Y=35, h=40, x=right@20 → libgdxY = 854-35-40=779, x=480-20-120=340
        int balance = prefs.getInteger(Constants.PREF_SCROLLS, 0);
        balanceLabel = new Label("SCR: " + balance, smallLabelStyle);
        balanceLabel.setPosition(340f, 779f);
        stage.addActor(balanceLabel);

        // BACK — figma top-Y=30, h=44, x=left@20 → libgdxY=780
        TextButton backBtn = UiFactory.makeButton("BACK", smallStyle,
                Constants.BTN_W_SMALL, Constants.BTN_H_SMALL);
        backBtn.setPosition(20f, 780f);
        backBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.playSound(Constants.SFX_BACK);
                game.setScreen(new DojoSelectScreen(game));
            }
        });
        stage.addActor(backBtn);

        // Section label
        Label skinsTitle = new Label("NINJA UNITS", bodyStyle);
        skinsTitle.setWidth(400f);
        skinsTitle.setAlignment(Align.center);
        skinsTitle.setPosition((Constants.WORLD_WIDTH - 400f) / 2f, 660f);
        stage.addActor(skinsTitle);

        // ── 5 skin cards in a 2-column grid ──────────────────────────────────────
        // Left column x=30, right column x=250 (width=200)
        // Rows: top-Y = 220, 420, 620
        // Card height=120, price button h=44

        float[] rowTopY   = { 220f, 390f, 560f };
        float[] colX      = { 30f, 250f };
        float   cardW     = 190f;
        float   cardH     = 120f;
        float   priceBtnH = 44f;

        for (int i = 0; i < SKIN_NAMES.length; i++) {
            int   col   = i % 2;
            int   row   = i / 2;
            float figmaTopY = rowTopY[row];
            float cardLibY  = Constants.WORLD_HEIGHT - figmaTopY - cardH; // e.g. 854-220-120=514
            float btnLibY   = cardLibY - priceBtnH - 4f;
            float x         = colX[col];

            final int skinIdx = i;

            // Skin preview image (drawn in render, below)
            // Name label centered in card
            Label nameLabel = new Label(SKIN_NAMES[i], smallLabelStyle);
            nameLabel.setWidth(cardW);
            nameLabel.setAlignment(Align.center);
            nameLabel.setPosition(x, cardLibY + cardH / 2f - 8f);
            stage.addActor(nameLabel);

            // Price / equip / owned button
            boolean owned    = (i == 0) || prefs.getBoolean(Constants.PREF_SKIN_OWNED + i, false);
            boolean equipped = prefs.getInteger(Constants.PREF_SKIN, 0) == i;
            String  btnText  = equipped ? "EQUIPPED"
                             : owned    ? "EQUIP"
                             : SKIN_PRICES[i] + " SCR";

            TextButton skinBtn = UiFactory.makeButton(btnText, rectStyle, cardW, priceBtnH);
            skinBtn.setPosition(x, btnLibY);
            skinBtn.addListener(new ChangeListener() {
                @Override public void changed(ChangeEvent event, Actor actor) {
                    handleSkinAction(skinIdx);
                }
            });
            stage.addActor(skinBtn);
        }

        // ── Power-ups section ─────────────────────────────────────────────────────
        Label powerTitle = new Label("POWER-UPS", bodyStyle);
        powerTitle.setWidth(400f);
        powerTitle.setAlignment(Align.center);
        // Place below skins
        powerTitle.setPosition((Constants.WORLD_WIDTH - 400f) / 2f, 80f);
        stage.addActor(powerTitle);

        // Three power-up buttons in a row
        addPowerUpButton("SHIELD\n20 SCR",  Constants.PREF_SHIELD,  Constants.POWERUP_SHIELD_PRICE,  40f,  40f);
        addPowerUpButton("MAGNET\n30 SCR",  Constants.PREF_MAGNET,  Constants.POWERUP_MAGNET_PRICE, 175f,  40f);
        addPowerUpButton("2x SCORE\n50 SCR",Constants.PREF_DOUBLE,  Constants.POWERUP_DOUBLE_PRICE, 310f,  40f);
    }

    private void addPowerUpButton(String label, String prefKey, int price,
                                   float x, float y) {
        TextButton.TextButtonStyle s = UiFactory.makeRectStyle(game.manager, game.fontSmall);
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        boolean purchased = prefs.getBoolean(prefKey, false);
        String text = purchased ? label.split("\n")[0] + "\n(READY)" : label;

        TextButton btn = UiFactory.makeButton(text, s, 120f, 56f);
        btn.setPosition(x, y);
        btn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                handlePowerUpPurchase(prefKey, price);
            }
        });
        stage.addActor(btn);
    }

    private void handleSkinAction(int skinIdx) {
        Preferences prefs   = Gdx.app.getPreferences(Constants.PREFS_NAME);
        boolean owned       = (skinIdx == 0) || prefs.getBoolean(Constants.PREF_SKIN_OWNED + skinIdx, false);
        int     balance     = prefs.getInteger(Constants.PREF_SCROLLS, 0);
        int     price       = SKIN_PRICES[skinIdx];
        boolean equipped    = prefs.getInteger(Constants.PREF_SKIN, 0) == skinIdx;

        if (equipped) return; // already equipped

        if (owned) {
            // Just equip
            prefs.putInteger(Constants.PREF_SKIN, skinIdx);
            prefs.flush();
            game.playSound(Constants.SFX_CLICK);
            refreshScreen();
        } else if (balance >= price) {
            // Purchase and equip
            prefs.putInteger(Constants.PREF_SCROLLS, balance - price);
            prefs.putBoolean(Constants.PREF_SKIN_OWNED + skinIdx, true);
            prefs.putInteger(Constants.PREF_SKIN, skinIdx);
            prefs.flush();
            game.playSound(Constants.SFX_COIN);
            refreshScreen();
        } else {
            // Not enough scrolls — play denied sound
            game.playSound(Constants.SFX_HIT);
        }
    }

    private void handlePowerUpPurchase(String prefKey, int price) {
        Preferences prefs   = Gdx.app.getPreferences(Constants.PREFS_NAME);
        boolean alreadyHas  = prefs.getBoolean(prefKey, false);
        int     balance     = prefs.getInteger(Constants.PREF_SCROLLS, 0);

        if (alreadyHas) return; // already queued for next run
        if (balance >= price) {
            prefs.putInteger(Constants.PREF_SCROLLS, balance - price);
            prefs.putBoolean(prefKey, true);
            prefs.flush();
            game.playSound(Constants.SFX_POWER_UP);
            refreshScreen();
        } else {
            game.playSound(Constants.SFX_HIT);
        }
    }

    /** Rebuild UI with updated prefs. */
    private void refreshScreen() {
        game.setScreen(new ShopScreen(game));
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

        // Background
        game.batch.begin();
        game.batch.draw(game.manager.get(BG, Texture.class),
                0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);

        // Draw skin preview thumbnails in each card slot
        float[] rowTopY = { 220f, 390f, 560f };
        float[] colX    = { 30f, 250f };
        float   cardH   = 120f;
        float   cardW   = 190f;
        float   thumbW  = 70f;
        float   thumbH  = 70f;
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);

        for (int i = 0; i < SKIN_TEXTURES.length; i++) {
            int   col      = i % 2;
            int   row      = i / 2;
            float figmaTopY = rowTopY[row];
            float cardLibY  = Constants.WORLD_HEIGHT - figmaTopY - cardH;
            float x         = colX[col] + (cardW - thumbW) / 2f;
            float y         = cardLibY + cardH - thumbH - 4f;

            boolean owned    = (i == 0) || prefs.getBoolean(Constants.PREF_SKIN_OWNED + i, false);
            boolean equipped = prefs.getInteger(Constants.PREF_SKIN, 0) == i;

            if (owned) {
                game.batch.setColor(Color.WHITE);
            } else {
                game.batch.setColor(0.4f, 0.4f, 0.4f, 1f); // greyed-out
            }
            if (equipped) {
                game.batch.setColor(0f, 0.85f, 1f, 1f); // cyan tint for equipped
            }

            game.batch.draw(game.manager.get(SKIN_TEXTURES[i], Texture.class),
                    x, y, thumbW, thumbH);
        }
        game.batch.setColor(Color.WHITE);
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
