package com.github.arrivedbog593.customgear.resources;

import com.github.arrivedbog593.customgear.Constants;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.resources.Identifier;

import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Item definitions: assets/&lt;ns&gt;/items/&lt;id&gt;.json, which every item needs
 * since 1.21.4 to be drawn at all. A definition picks the model to draw; the
 * models themselves (models/item/...) are what they were, but their
 * "overrides" are gone, so what an override chose (bow frames, trims, an open
 * backpack) is chosen here instead, with vanilla's own properties where there
 * is one.
 * <p>
 * The builders return the "model" object of a definition; {@link #write}
 * wraps one and adds it to the pack.
 */
public final class ItemDefinitions {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private ItemDefinitions() {}

    /** assets/customgear/items/&lt;itemId&gt;.json */
    public static Identifier location(String itemId) {
        return Constants.id("items/" + itemId + ".json");
    }

    public static void write(PackSink pack, String itemId, JsonObject model) {
        JsonObject root = new JsonObject();
        root.add("model", model);
        pack.addRaw(location(itemId), GSON.toJson(root).getBytes(StandardCharsets.UTF_8));
    }

    /** The common case: the item is drawn with its own model, customgear:item/&lt;itemId&gt;. */
    public static void writeOwnModel(PackSink pack, String itemId) {
        write(pack, itemId, model(ModelConstants.NAMESPACE + ":item/" + itemId));
    }

    // ── Builders ─────────────────────────────────────────────────────────────

    /** A plain model: {"type": "minecraft:model", "model": ...}. */
    public static JsonObject model(String model) {
        JsonObject o = new JsonObject();
        o.addProperty("type", "minecraft:model");
        o.addProperty("model", model);
        return o;
    }

    /** Several models drawn together, in order: {"type": "minecraft:composite"}. */
    public static JsonObject composite(JsonObject... models) {
        JsonArray list = new JsonArray();
        for (JsonObject model : models) list.add(model);
        JsonObject o = new JsonObject();
        o.addProperty("type", "minecraft:composite");
        o.add("models", list);
        return o;
    }

    /** One of two models by a true/false property. */
    public static JsonObject condition(String property, JsonObject onTrue, JsonObject onFalse) {
        JsonObject o = new JsonObject();
        o.addProperty("type", "minecraft:condition");
        o.addProperty("property", property);
        o.add("on_true", onTrue);
        o.add("on_false", onFalse);
        return o;
    }

    /**
     * A model by a number: the entry with the highest threshold not above the
     * property's value (times scale), or the fallback below all of them.
     *
     * @param entries threshold → model, in any order
     */
    public static JsonObject rangeDispatch(String property, float scale, Map<Float, JsonObject> entries,
                                           JsonObject fallback) {
        JsonObject o = new JsonObject();
        o.addProperty("type", "minecraft:range_dispatch");
        o.addProperty("property", property);
        if (scale != 1.0f) o.addProperty("scale", scale);
        JsonArray list = new JsonArray();
        entries.forEach((threshold, model) -> {
            JsonObject entry = new JsonObject();
            entry.addProperty("threshold", threshold);
            entry.add("model", model);
            list.add(entry);
        });
        o.add("entries", list);
        o.add("fallback", fallback);
        return o;
    }

    /**
     * A model by a value: the case whose "when" matches, or the fallback.
     *
     * @param cases value → model
     */
    public static JsonObject select(String property, Map<String, JsonObject> cases, JsonObject fallback) {
        JsonObject o = new JsonObject();
        o.addProperty("type", "minecraft:select");
        o.addProperty("property", property);
        JsonArray list = new JsonArray();
        cases.forEach((when, model) -> {
            JsonObject entry = new JsonObject();
            entry.addProperty("when", when);
            entry.add("model", model);
            list.add(entry);
        });
        o.add("cases", list);
        o.add("fallback", fallback);
        return o;
    }
}
