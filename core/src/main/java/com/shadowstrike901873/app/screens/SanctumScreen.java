package com.shadowstrike901873.app.screens;

import com.shadowstrike901873.app.Constants;
import com.shadowstrike901873.app.MainGame;

/** Dojo 2 — Shadow Sanctum (Medium). */
public class SanctumScreen extends BaseGameScreen {

    public SanctumScreen(MainGame game) {
        super(game);
    }

    @Override protected String getBackground()          { return "ui/game_sanctum.png"; }
    @Override protected float  getSpeedMultiplier()     { return Constants.DIFF_SANCTUM_SPEED; }
    @Override protected int    getMaxSimultaneousBeams(){ return Constants.DIFF_SANCTUM_BEAMS; }
    @Override protected int    getDojo()                { return Constants.DOJO_SANCTUM; }
}
