package com.hyperos.gamerush;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public final class GameVideoHook implements IXposedHookLoadPackage {
    private static final String TAG = "[GameVideoProps] ";
    private static final AtomicBoolean INSTALLED = new AtomicBoolean();
    private static final AtomicInteger EVENTS = new AtomicInteger();

    static boolean isTarget(Object key) {
        return "debug.game.video.support".equals(key)
                || "debug.game.video.speed".equals(key);
    }

    private static boolean reserveLogSlot() {
        // Do not build log strings or keep incrementing the counter after the limit.
        int count;
        do {
            count = EVENTS.get();
            if (count >= 20) return false;
        } while (!EVENTS.compareAndSet(count, count + 1));
        return true;
    }

    @Override public void handleLoadPackage(XC_LoadPackage.LoadPackageParam p) {
        // In our own process only hook the status marker; keep property reads independent.
        if ("com.hyperos.gamerush".equals(p.packageName)) {
            try {
                XposedHelpers.findAndHookMethod("com.hyperos.gamerush.ModuleStatus", p.classLoader,
                        "isActive", new XC_MethodHook() {
                            @Override protected void beforeHookedMethod(MethodHookParam param) {
                                param.setResult(true);
                            }
                        });
            } catch (Throwable e) {
                XposedBridge.log(TAG + "module status marker: " + e);
            }
            return;
        }
        if ("com.termux".equals(p.packageName)) return;
        // The framework decides which processes are in scope; avoid duplicate hooks in shared processes.
        if (!INSTALLED.compareAndSet(false, true)) return;
        final Class<?> props;
        try {
            props = XposedHelpers.findClass("android.os.SystemProperties", null);
        } catch (Throwable e) {
            XposedBridge.log(TAG + "SystemProperties unavailable: " + e);
            return;
        }

        final String process = p.processName;
        int installed = 0;
        XC_MethodHook stringRead = new XC_MethodHook() {
            @Override protected void beforeHookedMethod(MethodHookParam param) {
                if (!isTarget(param.args[0])) return;
                param.setResult("true");
                if (reserveLogSlot()) {
                    XposedBridge.log(TAG + process + " read " + param.args[0] + " -> true (local)");
                }
            }
        };
        try {
            XposedHelpers.findAndHookMethod(props, "get", String.class, stringRead);
            installed++;
        } catch (Throwable e) { XposedBridge.log(TAG + "get(key): " + e); }
        try {
            XposedHelpers.findAndHookMethod(props, "get", String.class, String.class, stringRead);
            installed++;
        } catch (Throwable e) { XposedBridge.log(TAG + "get(key, default): " + e); }
        try {
            XposedHelpers.findAndHookMethod(props, "getBoolean", String.class, boolean.class,
                    new XC_MethodHook() {
                        @Override protected void beforeHookedMethod(MethodHookParam param) {
                            if (!isTarget(param.args[0])) return;
                            param.setResult(true);
                            if (reserveLogSlot()) {
                                XposedBridge.log(TAG + process + " read bool " + param.args[0] + " -> true (local)");
                            }
                        }
                    });
            installed++;
        } catch (Throwable e) { XposedBridge.log(TAG + "getBoolean: " + e); }

        // Redirect only writes to the two exact keys, preserving genuine permission errors.
        try {
            XposedHelpers.findAndHookMethod(props, "set", String.class, String.class,
                    new XC_MethodHook() {
                        @Override protected void beforeHookedMethod(MethodHookParam param) {
                            if (isTarget(param.args[0]) && !"true".equals(param.args[1])) {
                                if (reserveLogSlot()) {
                                    XposedBridge.log(TAG + process + " write " + param.args[0] + " -> true");
                                }
                                param.args[1] = "true";
                            }
                        }
                    });
            installed++;
        } catch (Throwable e) { XposedBridge.log(TAG + "set: " + e); }

        XposedBridge.log(TAG + "loaded " + process + ", hooks=" + installed + "/4");
    }
}
