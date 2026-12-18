package com.hyperos.gamerush;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.concurrent.TimeUnit;

/** Reads real system properties through getprop. The child process is never hooked. */
public final class PropReader {
    private PropReader() {}

    public static PropState read(String key) {
        Process process = null;
        try {
            process = new ProcessBuilder("/system/bin/getprop", key).redirectErrorStream(true).start();
            if (!process.waitFor(3, TimeUnit.SECONDS)) return PropState.TIMEOUT;
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line = reader.readLine();
                if (process.exitValue() != 0) return PropState.ERROR;
                if (line == null || line.trim().isEmpty()) return PropState.EMPTY;
                return "true".equals(line.trim()) ? PropState.TRUE : PropState.FALSE;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return PropState.ERROR;
        } catch (Exception e) {
            return PropState.ERROR;
        } finally {
            if (process != null) process.destroy();
        }
    }
}
