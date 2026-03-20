package com.shadowstrike901873.app;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.shadowstrike901873.app.screens.MainMenuScreen;

public class MainGame extends Game {

    public SpriteBatch  batch;
    public AssetManager manager;

    // Shared fonts
    public BitmapFont fontTitle;
    public BitmapFont fontBody;
    public BitmapFont fontSmall;
    public BitmapFont fontHud;

    // Audio state
    public boolean musicEnabled = true;
    public boolean sfxEnabled   = true;
    public Music   currentMusic = null;

    @Override
    public void create() {
        batch   = new SpriteBatch();
        manager = new AssetManager();

        generateFonts();
        loadCoreAssets();

        setScreen(new MainMenuScreen(this));
    }

    private void generateFonts() {
        FreeTypeFontGenerator titleGen = new FreeTypeFontGenerator(
                Gdx.files.internal("fonts/Xirod.otf"));
        FreeTypeFontGenerator bodyGen = new FreeTypeFontGenerator(
                Gdx.files.internal("fonts/Electroharmonix.otf"));

        FreeTypeFontGenerator.FreeTypeFontParameter p = new FreeTypeFontGenerator.FreeTypeFontParameter();
        p.borderColor = new Color(0f, 0f, 0f, 0.85f);

        // Title font — large
        p.size        = Constants.FONT_SIZE_TITLE;
        p.borderWidth = 3;
        fontTitle = titleGen.generateFont(p);

        // Body font — medium
        p.size        = Constants.FONT_SIZE_BODY;
        p.borderWidth = 2;
        fontBody = bodyGen.generateFont(p);

        // Small font
        p.size        = Constants.FONT_SIZE_SMALL;
        p.borderWidth = 1;
        fontSmall = bodyGen.generateFont(p);

        // HUD font
        p.size        = Constants.FONT_SIZE_HUD;
        p.borderWidth = 2;
        fontHud = bodyGen.generateFont(p);

        titleGen.dispose();
        bodyGen.dispose();
    }

    private void loadCoreAssets() {
        // Music
        manager.load(Constants.MUSIC_MENU,      Music.class);
        manager.load(Constants.MUSIC_GAMEPLAY,  Music.class);
        manager.load(Constants.MUSIC_GAME_OVER, Music.class);

        // SFX
        manager.load(Constants.SFX_CLICK,          Sound.class);
        manager.load(Constants.SFX_BACK,           Sound.class);
        manager.load(Constants.SFX_TOGGLE,         Sound.class);
        manager.load(Constants.SFX_HIT,            Sound.class);
        manager.load(Constants.SFX_GAME_OVER,      Sound.class);
        manager.load(Constants.SFX_POWER_UP,       Sound.class);
        manager.load(Constants.SFX_COIN,           Sound.class);
        manager.load(Constants.SFX_SHOOT,          Sound.class);
        manager.load(Constants.SFX_LEVEL_COMPLETE, Sound.class);

        // UI buttons
        manager.load(Constants.BTN_RECT_UP,   com.badlogic.gdx.graphics.Texture.class);
        manager.load(Constants.BTN_RECT_DOWN, com.badlogic.gdx.graphics.Texture.class);
        manager.load(Constants.BTN_ROUND_UP,  com.badlogic.gdx.graphics.Texture.class);
        manager.load(Constants.BTN_ROUND_DOWN,com.badlogic.gdx.graphics.Texture.class);

        manager.finishLoading();
    }

    /** Play looping music — skips restart if already playing same track. */
    public void playMusic(String path) {
        Music requested = manager.get(path, Music.class);
        if (requested == currentMusic && currentMusic.isPlaying()) return;
        if (currentMusic != null) currentMusic.stop();
        currentMusic = requested;
        currentMusic.setLooping(true);
        currentMusic.setVolume(0.7f);
        if (musicEnabled) currentMusic.play();
    }

    /** Play music once (game over jingle — never loops). */
    public void playMusicOnce(String path) {
        if (currentMusic != null) currentMusic.stop();
        currentMusic = manager.get(path, Music.class);
        currentMusic.setLooping(false);
        currentMusic.setVolume(0.7f);
        if (musicEnabled) currentMusic.play();
    }

    /** Play SFX if enabled. */
    public void playSound(String path) {
        if (sfxEnabled) manager.get(path, Sound.class).play(1.0f);
    }

    @Override
    public void dispose() {
        super.dispose();
        batch.dispose();
        manager.dispose();
        fontTitle.dispose();
        fontBody.dispose();
        fontSmall.dispose();
        fontHud.dispose();
    }
}
