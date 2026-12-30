package gtnhqol.podzol;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * config/podzol.properties, with the keys, defaults and comments of the original's config/podzol.cfg. Features read the
 * fields live. No Minecraft types here, so it can be tested on its own.
 */
public final class PodzolConfig {

    public static final int MIN_PICK_RANGE = 0;
    public static final int MAX_PICK_RANGE = 1024;
    public static final int DEFAULT_PICK_RANGE = 256;
    public static final String FILE_NAME = "podzol.properties";

    /** The on/off options, in the order the original's config screen lists everything (by name). */
    public enum Option {
        CREATIVE_NOCLIP("creativeNoclip", "Noclip while flying in creative."),
        FAST_LANG("fastLang", "Only reload language files when switching language."),
        NOCLIP_HIDE_INSIDE_FACES("noclipHideInsideFaces",
                "Keep the terrain drawn while the camera is inside blocks."),
        NOCLIP_HIDE_OVERLAYS("noclipHideOverlays", "Hide block, water and fire overlays while noclipping."),
        NOCLIP_PLACE_INSIDE("noclipPlaceInside", "Allow placing blocks inside noclipping players.");

        public final String key;
        public final String comment;

        Option(String key, String comment) {
            this.key = key;
            this.comment = comment;
        }

        public boolean get() {
            return switch (this) {
                case CREATIVE_NOCLIP -> creativeNoclip;
                case FAST_LANG -> fastLang;
                case NOCLIP_HIDE_INSIDE_FACES -> noclipHideInsideFaces;
                case NOCLIP_HIDE_OVERLAYS -> noclipHideOverlays;
                case NOCLIP_PLACE_INSIDE -> noclipPlaceInside;
            };
        }

        public void set(boolean value) {
            switch (this) {
                case CREATIVE_NOCLIP -> creativeNoclip = value;
                case FAST_LANG -> fastLang = value;
                case NOCLIP_HIDE_INSIDE_FACES -> noclipHideInsideFaces = value;
                case NOCLIP_HIDE_OVERLAYS -> noclipHideOverlays = value;
                case NOCLIP_PLACE_INSIDE -> noclipPlaceInside = value;
            }
        }
    }

    public static final String PICK_RANGE_KEY = "pickBlockRange";
    public static final String PICK_RANGE_COMMENT =
            "Creative pick block range when nothing is in normal reach. 0 = vanilla.";

    public static volatile boolean creativeNoclip = true;
    public static volatile boolean fastLang = true;
    public static volatile boolean noclipHideInsideFaces = true;
    public static volatile boolean noclipHideOverlays = true;
    public static volatile boolean noclipPlaceInside = true;
    public static volatile int pickBlockRange = DEFAULT_PICK_RANGE;

    private static Path file;

    private PodzolConfig() {
    }

    /**
     * Reads the file, and writes it when it is new, lacks a key or has a value that is not one (which becomes the
     * default, as in 1.7.10). A file that cannot be read is left alone.
     */
    public static synchronized void load(Path configDir) {
        file = configDir.resolve(FILE_NAME);
        Properties properties = new Properties();
        if (Files.exists(file)) {
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                properties.load(reader);
            } catch (IOException | IllegalArgumentException e) {
                Podzol.LOGGER.warn("Could not read {}, using the defaults", file, e);
                reset();
                return;
            }
        }
        boolean complete = isNumber(properties.getProperty(PICK_RANGE_KEY));
        reset();
        for (Option option : Option.values()) {
            String value = properties.getProperty(option.key);
            complete &= isBoolean(value);
            option.set(parseBoolean(value, option.get()));
        }
        pickBlockRange = parseRange(properties.getProperty(PICK_RANGE_KEY), DEFAULT_PICK_RANGE);
        if (!complete) save();
    }

    /** Writes the current values to the file {@link #load} read. */
    public static synchronized void save() {
        if (file == null) return;
        StringBuilder text = new StringBuilder("# Podzol\n");
        for (Option option : Option.values()) {
            text.append("\n# ").append(option.comment).append(" [default: true]\n");
            text.append(option.key).append('=').append(option.get()).append('\n');
        }
        text.append("\n# ").append(PICK_RANGE_COMMENT)
                .append(" [range: ").append(MIN_PICK_RANGE).append(" ~ ").append(MAX_PICK_RANGE)
                .append(", default: ").append(DEFAULT_PICK_RANGE).append("]\n");
        text.append(PICK_RANGE_KEY).append('=').append(pickBlockRange).append('\n');
        try {
            Files.createDirectories(file.getParent());
            try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                writer.write(text.toString());
            }
        } catch (IOException e) {
            Podzol.LOGGER.warn("Could not write {}", file, e);
        }
    }

    public static void reset() {
        creativeNoclip = true;
        fastLang = true;
        noclipHideInsideFaces = true;
        noclipHideOverlays = true;
        noclipPlaceInside = true;
        pickBlockRange = DEFAULT_PICK_RANGE;
    }

    private static boolean isBoolean(String value) {
        // both fallbacks agree only when the value itself decides
        return parseBoolean(value, true) == parseBoolean(value, false);
    }

    private static boolean isNumber(String value) {
        // likewise: no number in range is negative
        return parseRange(value, -1) != -1;
    }

    /** "true" and "false" in any case; anything else gives {@code fallback}, as Forge 1.7.10 does. */
    public static boolean parseBoolean(String value, boolean fallback) {
        if (value == null) return fallback;
        if (value.trim().equalsIgnoreCase("true")) return true;
        if (value.trim().equalsIgnoreCase("false")) return false;
        return fallback;
    }

    /** A whole number clamped to the allowed range; anything else gives {@code fallback}. */
    public static int parseRange(String value, int fallback) {
        if (value == null) return fallback;
        try {
            return Math.max(MIN_PICK_RANGE, Math.min(MAX_PICK_RANGE, Integer.parseInt(value.trim())));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
