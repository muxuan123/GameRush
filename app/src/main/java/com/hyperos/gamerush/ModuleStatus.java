package com.hyperos.gamerush;

/** Marker that is replaced only when the Xposed framework loads this module into its own app. */
public final class ModuleStatus {
    private ModuleStatus() {}

    public static boolean isActive() {
        return false;
    }
}
