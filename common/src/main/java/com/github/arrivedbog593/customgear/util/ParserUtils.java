package com.github.arrivedbog593.customgear.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;

/**
 * Shared utilities for GearParser and UniversalParser.
 * Centralizes logic that was duplicated across both classes.
 */
public final class ParserUtils {

    private static final Logger LOGGER = LoggerFactory.getLogger("CustomGear");

    private ParserUtils() {}

    /**
     * The highest potion effect amplifier (level 256). The game saves an
     * effect's amplifier as an unsigned byte, so anything outside 0-255 may
     * not survive a save or a reconnect; /effect accepts the same range.
     */
    public static final int MAX_AMPLIFIER = 255;

    /** Whether an effect amplifier is one the game can keep. */
    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public static boolean isValidAmplifier(int amplifier) {
        return amplifier >= 0 && amplifier <= MAX_AMPLIFIER;
    }

    /**
     * Extracts the "type" field from a JSON string without fully parsing it.
     * Returns {@code null} if the JSON is malformed or the field is absent.
     */
    public static String extractType(String json) {
        try {
            JsonElement root = JsonParser.parseString(json);
            if (!root.isJsonObject()) return null;
            JsonElement typeEl = root.getAsJsonObject().get("type");
            if (typeEl == null || !typeEl.isJsonPrimitive()) return null;
            return typeEl.getAsString();
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Creates {@code folder} if it does not exist.
     * Returns {@code false} and logs an error if creation fails,
     * which should cause the caller to abort loading.
     */
    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public static boolean ensureFolderExists(Path folder) {
        if (Files.exists(folder)) return true;
        try {
            Files.createDirectories(folder);
            LOGGER.info("[CustomGear] Folder created: {}", folder);
            return true;
        } catch (IOException e) {
            LOGGER.error("[CustomGear] Could not create folder: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Returns {@code null} and logs an error if resolution fails,
     * which should cause the caller to abort loading.
     */
    public static Path resolveCanonical(Path folder) {
        try {
            return folder.toRealPath();
        } catch (IOException e) {
            LOGGER.error("[CustomGear] Cannot resolve base folder path: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Returns {@code true} if {@code file} is safely inside {@code canonicalBase}.
     * Always call {@link #resolveCanonical} on the base folder first.
     */
    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public static boolean isSafeChild(Path file, Path canonicalBase) {
        try {
            return file.toRealPath().startsWith(canonicalBase);
        } catch (IOException e) {
            LOGGER.warn("[CustomGear] Cannot resolve path, skipping: {} — {}", file, e.getMessage());
            return false;
        }
    }

    /**
     * Whether a file under one content root is content: a .json outside the
     * folders the mod keeps there for itself. The parsers and ContentHasher
     * both use this, so the hash covers exactly the files that were loaded.
     * <ul>
     *   <li>.cache: the parsers' own cache.</li>
     *   <li>packs: its zips are read as roots of their own.</li>
     *   <li>dump: what /customgear dump writes. Left in, a server where someone
     *       ran it hashed its dumps too, and turned every client away under
     *       ENFORCE (seen in the dev server, 2026-12-06).</li>
     * </ul>
     */
    public static boolean isContentFile(Path root, Path file) {
        if (!file.toString().endsWith(".json")) return false;
        Path relative = root.relativize(file);
        return !relative.startsWith(".cache")
                && !relative.startsWith("packs")
                && !relative.startsWith("dump");
    }

    /**
     * The order the parsers visit the files of one root: by path relative to
     * the root, with '/' as the separator, case-sensitive. The first file with
     * a given id wins, so client and server must visit files in the same
     * order — and neither Files.walk nor Path's own ordering gives that across
     * OSes (Windows compares ignoring case and with '\').
     */
    public static Comparator<Path> walkOrder(Path root) {
        return Comparator.comparing(p -> root.relativize(p).toString().replace('\\', '/'));
    }
}