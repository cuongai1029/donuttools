package com.mrdon.dtgames;

import net.fabricmc.loader.api.FabricLoader;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class GameConfig {
    public static int accent = 0;
    public static boolean particles = true;

    private GameConfig() {}

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("donuttools-games.properties");
    }

    public static void load() {
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(file())) {
            p.load(in);
            accent = Math.max(0, Math.min(3, Integer.parseInt(p.getProperty("accent", "0"))));
            particles = Boolean.parseBoolean(p.getProperty("particles", "true"));
        } catch (Exception e) {
            // no file yet: keep defaults
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("accent", Integer.toString(accent));
        p.setProperty("particles", Boolean.toString(particles));
        try (OutputStream out = Files.newOutputStream(file())) {
            p.store(out, "DonutTools Games");
        } catch (Exception e) {
            // settings simply stay for this session
        }
    }
}
