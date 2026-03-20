package com.shadowstrike901873.app.screens;

import com.shadowstrike901873.app.Constants;
import com.shadowstrike901873.app.MainGame;

/** Dojo 3 — Void Chamber (Hard). */
public class VoidScreen extends BaseGameScreen {

    public VoidScreen(MainGame game) {
        super(game);
    }

    @Override protected String getBackground()          { return "ui/game_void.png"; }
    @Override protected float  getSpeedMultiplier()     { return Constants.DIFF_VOID_SPEED; }
    @Override protected int    getMaxSimultaneousBeams(){ return Constants.DIFF_VOID_BEAMS; }
    @Override protected int    getDojo()                { return Constants.DOJO_VOID; }
}
