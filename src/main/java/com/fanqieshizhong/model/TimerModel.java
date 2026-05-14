package com.fanqieshizhong.model;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

public class TimerModel {

    public enum Mode { WORK, SHORT_BREAK, LONG_BREAK }

    public static final String PROP_MODE       = "mode";
    public static final String PROP_REMAINING  = "remaining";
    public static final String PROP_TOTAL      = "totalSeconds";
    public static final String PROP_RUNNING    = "running";
    public static final String PROP_SESSIONS   = "sessions";
    public static final String PROP_SETTINGS   = "settings";

    private final PropertyChangeSupport pcs = new PropertyChangeSupport(this);

    private Mode mode = Mode.WORK;
    private int remaining;
    private int totalSeconds;
    private boolean running;
    private int sessions;

    private int workDuration      = 25;
    private int shortBreakDuration = 5;
    private int longBreakDuration  = 15;

    public TimerModel() {
        this.totalSeconds = workDuration * 60;
        this.remaining = totalSeconds;
    }

    // ── Getters ──────────────────────────────────────────────

    public Mode getMode()                { return mode; }
    public int  getRemaining()           { return remaining; }
    public int  getTotalSeconds()        { return totalSeconds; }
    public boolean isRunning()           { return running; }
    public int  getSessions()            { return sessions; }
    public int  getWorkDuration()        { return workDuration; }
    public int  getShortBreakDuration()  { return shortBreakDuration; }
    public int  getLongBreakDuration()   { return longBreakDuration; }

    public double getProgress() {
        return totalSeconds == 0 ? 0 : (double) remaining / totalSeconds;
    }

    // ── Setters (with property change) ───────────────────────

    public void setMode(Mode m) {
        Mode old = this.mode;
        this.mode = m;
        updateTotalFromMode();
        remaining = totalSeconds;
        running = false;
        pcs.firePropertyChange(PROP_MODE, old, m);
        pcs.firePropertyChange(PROP_TOTAL, -1, totalSeconds);
        pcs.firePropertyChange(PROP_REMAINING, -1, remaining);
        pcs.firePropertyChange(PROP_RUNNING, !running, running);
    }

    public void setRemaining(int r) {
        int old = this.remaining;
        this.remaining = Math.max(0, r);
        pcs.firePropertyChange(PROP_REMAINING, old, this.remaining);
    }

    public void setRunning(boolean r) {
        boolean old = this.running;
        this.running = r;
        pcs.firePropertyChange(PROP_RUNNING, old, r);
    }

    public void setSessions(int s) {
        int old = this.sessions;
        this.sessions = s;
        pcs.firePropertyChange(PROP_SESSIONS, old, s);
    }

    public void setWorkDuration(int mins) {
        int old = this.workDuration;
        this.workDuration = Math.max(1, Math.min(60, mins));
        pcs.firePropertyChange(PROP_SETTINGS, old, this.workDuration);
        if (mode == Mode.WORK) refreshFromSettings();
    }

    public void setShortBreakDuration(int mins) {
        int old = this.shortBreakDuration;
        this.shortBreakDuration = Math.max(1, Math.min(30, mins));
        pcs.firePropertyChange(PROP_SETTINGS, old, this.shortBreakDuration);
        if (mode == Mode.SHORT_BREAK) refreshFromSettings();
    }

    public void setLongBreakDuration(int mins) {
        int old = this.longBreakDuration;
        this.longBreakDuration = Math.max(1, Math.min(60, mins));
        pcs.firePropertyChange(PROP_SETTINGS, old, this.longBreakDuration);
        if (mode == Mode.LONG_BREAK) refreshFromSettings();
    }

    // ── Tick ─────────────────────────────────────────────────

    /** @return true if the timer reached zero on this tick */
    public boolean tick() {
        if (!running) return false;
        if (remaining <= 0) return false;
        remaining--;
        pcs.firePropertyChange(PROP_REMAINING, remaining + 1, remaining);
        return remaining == 0;
    }

    // ── Helpers ──────────────────────────────────────────────

    private void updateTotalFromMode() {
        switch (mode) {
            case WORK:        totalSeconds = workDuration * 60;       break;
            case SHORT_BREAK: totalSeconds = shortBreakDuration * 60; break;
            case LONG_BREAK:  totalSeconds = longBreakDuration * 60;  break;
        }
    }

    public void refreshFromSettings() {
        updateTotalFromMode();
        remaining = totalSeconds;
        running = false;
        pcs.firePropertyChange(PROP_TOTAL, -1, totalSeconds);
        pcs.firePropertyChange(PROP_REMAINING, -1, remaining);
        pcs.firePropertyChange(PROP_RUNNING, !running, running);
    }

    public void reset() {
        remaining = totalSeconds;
        running = false;
        pcs.firePropertyChange(PROP_REMAINING, -1, remaining);
        pcs.firePropertyChange(PROP_RUNNING, !running, running);
    }

    // ── Listener support ─────────────────────────────────────

    public void addListener(PropertyChangeListener l) { pcs.addPropertyChangeListener(l); }
    public void removeListener(PropertyChangeListener l) { pcs.removePropertyChangeListener(l); }
}
