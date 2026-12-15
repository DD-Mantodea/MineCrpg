package com.mantodea.minecrpg.engine.progression;

import java.util.ArrayList;

public final class ExperienceTrack {
    private final ArrayList<Integer> levelCosts = new ArrayList<>();

    private int level = 1;

    private int experience;

    public ExperienceTrack(ArrayList<Integer> levelCosts) {
        if (levelCosts == null || levelCosts.isEmpty())
            throw new IllegalArgumentException("levelCosts cannot be empty");

        for (var cost : levelCosts) {
            if (cost == null || cost <= 0)
                throw new IllegalArgumentException("level cost must be positive");

            this.levelCosts.add(cost);
        }
    }

    public void addExperience(int amount) {
        if (amount < 0)
            throw new IllegalArgumentException("experience cannot be negative");

        experience += amount;
    }

    public boolean canLevelUp() {
        return level <= levelCosts.size() && experience >= levelCosts.get(level - 1);
    }

    public boolean levelUp() {
        if (!canLevelUp())
            return false;

        experience -= levelCosts.get(level - 1);

        level++;

        return true;
    }

    public int level() {
        return level;
    }

    public int experience() {
        return experience;
    }

    public int maxLevel() {
        return levelCosts.size() + 1;
    }

    public int nextLevelCost() {
        if (level > levelCosts.size())
            return 0;

        return levelCosts.get(level - 1);
    }
}
