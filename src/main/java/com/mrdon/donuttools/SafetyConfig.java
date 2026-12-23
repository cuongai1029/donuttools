package com.mrdon.donuttools;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class SafetyConfig {
    private static final Logger LOG = LoggerFactory.getLogger("DonutTools");

    public static boolean enabled = true;
    /** Warn when a purchase costs more than this (0 = off). */
    public static double buyLimit = 50_000_000;
    /** Confirm /pay above this (0 = off). */
    public static double payLimit = 100_000_000;
    /** Seconds the Confirm button stays locked. */
    public static int delay = 5;
    /** UI accent palette index (see ui.Theme). */
    public static int accent = 0;
    /** Floating background particles in the menu. */
    public static boolean particles = true;

    private SafetyConfig() {}

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("donuttools-safety.properties");
    }

    public static void load() {
        Path f = file();
        if (!Files.exists(f)) {
            save();
            return;
        }
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(f)) {
            p.load(in);
            enabled = Boolean.parseBoolean(p.getProperty("enabled", "true"));
            buyLimit = Double.parseDouble(p.getProperty("buyLimit", "50000000"));
            payLimit = Double.parseDouble(p.getProperty("payLimit", "100000000"));
            delay = Math.max(1, Math.min(30, Integer.parseInt(p.getProperty("delaySeconds", "5"))));
            accent = Math.max(0, Math.min(3, Integer.parseInt(p.getProperty("accent", "0"))));
            particles = Boolean.parseBoolean(p.getProperty("particles", "true"));
        } catch (IOException | NumberFormatException e) {
            LOG.warn("Could not read safety config, using defaults", e);
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("enabled", Boolean.toString(enabled));
        p.setProperty("buyLimit", Long.toString((long) buyLimit));
        p.setProperty("payLimit", Long.toString((long) payLimit));
        p.setProperty("delaySeconds", Integer.toString(delay));
        p.setProperty("accent", Integer.toString(accent));
        p.setProperty("particles", Boolean.toString(particles));
        try (OutputStream out = Files.newOutputStream(file())) {
            p.store(out, "DonutTools spending safety (0 = off)");
        } catch (IOException e) {
            LOG.warn("Could not save safety config", e);
        }
    }
}
