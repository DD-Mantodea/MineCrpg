package com.mantodea.minecrpg.engine.time;

public final class EventDrivenWorldTime {
    public static final int TICKS_PER_DAY = 24000;

    private long absoluteTicks;

    public EventDrivenWorldTime(long absoluteTicks) {
        setAbsoluteTicks(absoluteTicks);
    }

    public long absoluteTicks() {
        return absoluteTicks;
    }

    public long day() {
        return absoluteTicks / TICKS_PER_DAY;
    }

    public int timeOfDay() {
        return (int) (absoluteTicks % TICKS_PER_DAY);
    }

    public void setAbsoluteTicks(long absoluteTicks) {
        if (absoluteTicks < 0)
            throw new IllegalArgumentException("absoluteTicks cannot be negative");

        this.absoluteTicks = absoluteTicks;
    }

    public void setDay(long day) {
        if (day < 0)
            throw new IllegalArgumentException("day cannot be negative");

        this.absoluteTicks = day * TICKS_PER_DAY + timeOfDay();
    }

    public void setTimeOfDay(int timeOfDay) {
        if (timeOfDay < 0 || timeOfDay >= TICKS_PER_DAY)
            throw new IllegalArgumentException("timeOfDay must be between 0 and 23999");

        this.absoluteTicks = day() * TICKS_PER_DAY + timeOfDay;
    }

    public void advanceByEvent(long ticks) {
        if (ticks < 0)
            throw new IllegalArgumentException("event time delta cannot be negative");

        absoluteTicks += ticks;
    }
}
