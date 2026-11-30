package ru.merzko63.life.utils;

public enum StatusUtil {
    NONE, BORN, LIVE, DIED;

    public StatusUtil step1(int around) {
        switch (this) {
            case NONE: return (around == 3) ? BORN : NONE;
            case LIVE: return (around <= 1 || around >= 4) ? DIED : LIVE;
            default:   return this;
        }
    }

    public StatusUtil step2() {
        switch (this) {
            case BORN: return LIVE;
            case DIED: return NONE;
            default:   return this;
        }
    }

    public boolean isLive() { return this == LIVE || this == DIED; }

    public static StatusUtil fromByte(byte b) { return values()[b]; }
    public byte toByte() { return (byte) ordinal(); }
}