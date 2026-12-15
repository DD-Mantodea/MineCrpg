package com.mantodea.minecrpg.rules.dice;

import java.util.ArrayList;

public record DiceResult(int total, int modifier, ArrayList<DiceGroup> groups) {}
