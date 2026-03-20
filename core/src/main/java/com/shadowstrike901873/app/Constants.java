package com.shadowstrike901873.app;

public class Constants {

    // World dimensions
    public static final float WORLD_WIDTH  = 480f;
    public static final float WORLD_HEIGHT = 854f;

    // Fonts
    public static final String FONT_TITLE = "fonts/Xirod.otf";
    public static final String FONT_BODY  = "fonts/Electroharmonix.otf";
    public static final int    FONT_SIZE_SMALL  = 16;
    public static final int    FONT_SIZE_BODY   = 24;
    public static final int    FONT_SIZE_LARGE  = 36;
    public static final int    FONT_SIZE_TITLE  = 48;
    public static final int    FONT_SIZE_HUD    = 20;

    // UI button sizes
    public static final float BTN_W_MAIN   = 280f;
    public static final float BTN_H_MAIN   =  56f;
    public static final float BTN_W_SMALL  = 100f;
    public static final float BTN_H_SMALL  =  44f;
    public static final float BTN_W_ROUND  =  56f;
    public static final float BTN_H_ROUND  =  56f;
    public static final float BTN_W_PAUSE  =  50f;
    public static final float BTN_H_PAUSE  =  50f;

    // HUD / gameplay layout
    public static final float HUD_MARGIN   =  20f;
    public static final float HUD_H        =  40f;
    public static final float HUD_TOP_Y    =  85f;  // figma top-Y
    public static final float COMBO_TOP_Y  = 765f;
    public static final float SCORE_TOP_Y  = 815f;

    // Player / ninja
    public static final float PLAYER_WIDTH        =  64f;
    public static final float PLAYER_HEIGHT       =  64f;
    public static final float PLAYER_START_X      = (WORLD_WIDTH - 64f) / 2f;
    public static final float PLAYER_START_Y      = 120f;
    public static final float PLAYER_MOVE_SPEED   = 300f;
    public static final float PLAYER_DODGE_SPEED  = 500f;
    public static final int   PLAYER_MAX_LIVES     =   3;

    // Beams / lasers
    public static final float BEAM_WIDTH           =  18f;
    public static final float BEAM_HEIGHT          = WORLD_HEIGHT;
    public static final float BEAM_WARNING_TIME    =   1.0f;   // seconds before beam fires
    public static final float BEAM_ACTIVE_TIME     =   0.4f;   // seconds beam is lethal
    public static final float BEAM_SPAWN_INTERVAL_INIT =  2.5f;
    public static final float BEAM_SPAWN_INTERVAL_MIN  =  0.6f;
    public static final float BEAM_INTERVAL_DECREMENT  =  0.05f; // per difficulty step

    // Dojo difficulty tiers
    public static final int   DOJO_BAMBOO  = 0; // Easy
    public static final int   DOJO_SANCTUM = 1; // Medium
    public static final int   DOJO_VOID    = 2; // Hard

    // Difficulty multipliers
    public static final float DIFF_BAMBOO_SPEED   = 1.0f;
    public static final float DIFF_SANCTUM_SPEED  = 1.4f;
    public static final float DIFF_VOID_SPEED      = 2.0f;
    public static final int   DIFF_BAMBOO_BEAMS   = 1;
    public static final int   DIFF_SANCTUM_BEAMS  = 2;
    public static final int   DIFF_VOID_BEAMS     = 3;

    // Scroll (currency) rewards
    public static final int   SCROLL_REWARD_PER_DODGE = 1;
    public static final int   SCROLL_COMBO_BONUS      = 5;
    public static final int   SCROLL_SURVIVE_BONUS    = 10;

    // Combo system
    public static final int   COMBO_THRESHOLD = 5;   // dodges before combo activates
    public static final float COMBO_MULTIPLIER_MAX = 4.0f;
    public static final float COMBO_RESET_DELAY    = 3.0f;  // seconds idle before combo resets

    // Score values
    public static final int   SCORE_DODGE       =  10;
    public static final int   SCORE_COMBO_BASE  =  25;
    public static final int   SCORE_SURVIVE_SEC =   5;

    // Shop — ninja skin prices
    public static final int   SKIN_DEFAULT_PRICE = 0;
    public static final int   SKIN_ALT1_PRICE    = 100;
    public static final int   SKIN_ALT2_PRICE    = 150;
    public static final int   SKIN_ALT3_PRICE    = 200;
    public static final int   SKIN_ALT4_PRICE    = 300;
    public static final int   SKIN_ALT5_PRICE    = 500;

    // Shop — power-up prices
    public static final int   POWERUP_SHIELD_PRICE   =  20;
    public static final int   POWERUP_MAGNET_PRICE   =  30;
    public static final int   POWERUP_DOUBLE_PRICE   =  50;

    // Power-up durations (seconds)
    public static final float SHIELD_DURATION  =  5f;
    public static final float MAGNET_DURATION  = 10f;
    public static final float DOUBLE_DURATION  = 30f; // lasts one run

    // Leaderboard
    public static final int   LEADERBOARD_SIZE = 10;

    // SharedPreferences keys
    public static final String PREFS_NAME         = "ShadowStrikePrefs";
    public static final String PREF_MUSIC         = "musicEnabled";
    public static final String PREF_SFX           = "sfxEnabled";
    public static final String PREF_VIBRATION     = "vibrationEnabled";
    public static final String PREF_HIGH_SCORE    = "highScore";
    public static final String PREF_SCROLLS       = "scrollBalance";
    public static final String PREF_SKIN          = "selectedSkin";
    public static final String PREF_SHIELD        = "hasPowerupShield";
    public static final String PREF_MAGNET        = "hasPowerupMagnet";
    public static final String PREF_DOUBLE        = "hasPowerupDouble";
    public static final String PREF_DOJO          = "selectedDojo";
    public static final String PREF_SKIN_OWNED    = "skinOwned_";    // + skinIndex suffix
    public static final String PREF_SCORES_PREFIX = "lb_score_";     // + rank suffix

    // Audio paths
    public static final String MUSIC_MENU      = "sounds/music/music_menu.ogg";
    public static final String MUSIC_GAMEPLAY  = "sounds/music/music_gameplay.ogg";
    public static final String MUSIC_GAME_OVER = "sounds/music/music_game_over.ogg";
    public static final String SFX_CLICK       = "sounds/sfx/sfx_button_click.ogg";
    public static final String SFX_BACK        = "sounds/sfx/sfx_button_back.ogg";
    public static final String SFX_TOGGLE      = "sounds/sfx/sfx_toggle.ogg";
    public static final String SFX_HIT         = "sounds/sfx/sfx_hit.ogg";
    public static final String SFX_GAME_OVER   = "sounds/sfx/sfx_game_over.ogg";
    public static final String SFX_POWER_UP    = "sounds/sfx/sfx_power_up.ogg";
    public static final String SFX_COIN        = "sounds/sfx/sfx_coin.ogg";
    public static final String SFX_SHOOT       = "sounds/sfx/sfx_shoot.ogg";
    public static final String SFX_LEVEL_COMPLETE = "sounds/sfx/sfx_level_complete.ogg";

    // UI button sprite paths
    public static final String BTN_RECT_UP   = "ui/buttons/button_rectangle_depth_gradient.png";
    public static final String BTN_RECT_DOWN = "ui/buttons/button_rectangle_depth_flat.png";
    public static final String BTN_ROUND_UP  = "ui/buttons/button_round_depth_gradient.png";
    public static final String BTN_ROUND_DOWN= "ui/buttons/button_round_depth_flat.png";
}
