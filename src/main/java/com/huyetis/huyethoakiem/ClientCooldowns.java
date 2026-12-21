package com.huyetis.huyethoakiem;

/** Luu thoi gian hoi chieu cac ky nang o phia client (de ve bang ky nang). */
public final class ClientCooldowns {
    public static final int SLASH = 0;   // phim X
    public static final int GATE = 1;    // phim Z
    public static final int DOMAIN = 2;  // phim V

    /** Tong thoi gian hoi chieu (tick) cua tung ky nang. */
    private static final int[] MAX_TICKS = {100, 300, 4000};
    private static final long[] READY_AT_MS = new long[3];

    private ClientCooldowns() {
    }

    public static void set(int skill, int remainingTicks) {
        if (skill >= 0 && skill < READY_AT_MS.length) {
            READY_AT_MS[skill] = System.currentTimeMillis() + remainingTicks * 50L;
        }
    }

    public static double remainingSeconds(int skill) {
        long left = READY_AT_MS[skill] - System.currentTimeMillis();
        return left <= 0L ? 0.0D : left / 1000.0D;
    }

    public static double maxSeconds(int skill) {
        return MAX_TICKS[skill] / 20.0D;
    }
}
