package com.shadowstrike901873.app.screens;

import com.shadowstrike901873.app.Constants;
import com.shadowstrike901873.app.MainGame;

/** Dojo 1 — Bamboo Maze (Easy). */
public class BambooScreen extends BaseGameScreen {

    public BambooScreen(MainGame game) {
        super(game);
    }

    @Override protected String getBackground()          { return "ui/game_bamboo.png"; }
    @Override protected float  getSpeedMultiplier()     { return Constants.DIFF_BAMBOO_SPEED; }
    @Override protected int    getMaxSimultaneousBeams(){ return Constants.DIFF_BAMBOO_BEAMS; }
    @Override protected int    getDojo()                { return Constants.DOJO_BAMBOO; }
}
