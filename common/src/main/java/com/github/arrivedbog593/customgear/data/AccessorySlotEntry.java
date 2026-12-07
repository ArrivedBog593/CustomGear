package com.github.arrivedbog593.customgear.data;

import com.google.gson.JsonParseException;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * One entry of accessory_slots: a slot name, and optionally how many of that
 * slot the player should have at least, and what the slot is called and
 * looks like.
 * <p>
 * Written as a plain name ({@code "necklace"}) or as an object
 * ({@code {"slot": "ring", "size": 2}}). The size is a MINIMUM: Curios and
 * Trinkets both keep the largest size any pack declares for a slot, so this
 * can raise a slot but never take room away from another mod.
 *
 * @param size  null when the entry is a plain name: the slot keeps whatever
 *              size the mods define for it
 * @param names the slot's name by language code, for a slot no mod names
 *              (one the pack invents); null when not given. Curios, Trinkets
 *              and Accessories draw it from their own language keys, so
 *              AccessorySlotLoader writes those keys.
 * @param icon  the slot's icon, for a slot the pack invents: a PNG of the
 *              pack or another texture by reference, as every other texture
 *              key; null when not given. Curios then draws its generic icon,
 *              and Trinkets this mod's generic one when the slot has names.
 */
public record AccessorySlotEntry(String slot, Integer size, Map<String, String> names, String icon) {

    /** Names, for everything that only needs to know which slots. */
    public static List<String> names(List<AccessorySlotEntry> entries) {
        if (entries == null) return List.of();
        List<String> names = new ArrayList<>(entries.size());
        for (AccessorySlotEntry entry : entries) names.add(entry == null ? null : entry.slot());
        return names;
    }

    /**
     * Reads and writes the list in both forms. On the field rather than on a
     * Gson instance, so the parse cache, which has its own plain Gson, writes
     * and reads it the same way.
     */
    public static final class ListAdapter extends TypeAdapter<List<AccessorySlotEntry>> {

        @Override
        public void write(JsonWriter out, List<AccessorySlotEntry> entries) throws IOException {
            if (entries == null) {
                out.nullValue();
                return;
            }
            out.beginArray();
            for (AccessorySlotEntry entry : entries) {
                if (entry == null) {
                    out.nullValue();
                } else if (entry.size() == null && entry.names() == null && entry.icon() == null) {
                    out.value(entry.slot());
                } else {
                    out.beginObject();
                    out.name("slot").value(entry.slot());
                    if (entry.size() != null) out.name("size").value(entry.size());
                    if (entry.names() != null) {
                        out.name("names").beginObject();
                        for (Map.Entry<String, String> name : entry.names().entrySet()) {
                            out.name(name.getKey()).value(name.getValue());
                        }
                        out.endObject();
                    }
                    if (entry.icon() != null) out.name("icon").value(entry.icon());
                    out.endObject();
                }
            }
            out.endArray();
        }

        @Override
        public List<AccessorySlotEntry> read(JsonReader in) throws IOException {
            if (in.peek() == JsonToken.NULL) {
                in.nextNull();
                return null;
            }
            List<AccessorySlotEntry> entries = new ArrayList<>();
            in.beginArray();
            while (in.hasNext()) {
                switch (in.peek()) {
                    case STRING -> entries.add(new AccessorySlotEntry(in.nextString(), null, null, null));
                    case NULL -> {
                        in.nextNull();
                        entries.add(null);
                    }
                    case BEGIN_OBJECT -> entries.add(readObject(in));
                    default -> throw new JsonParseException("accessory_slots: each entry is a slot "
                            + "name or {\"slot\": ..., \"size\": ..., \"names\": {...}, \"icon\": ...}, not " + in.peek());
                }
            }
            in.endArray();
            return entries;
        }

        private static AccessorySlotEntry readObject(JsonReader in) throws IOException {
            String slot = null;
            Integer size = null;
            Map<String, String> names = null;
            String icon = null;
            in.beginObject();
            while (in.hasNext()) {
                String name = in.nextName();
                if (in.peek() == JsonToken.NULL) {
                    in.nextNull();
                    continue;
                }
                switch (name) {
                    case "slot" -> slot = in.nextString();
                    case "size" -> size = in.nextInt();
                    case "names" -> names = readNames(in);
                    case "icon" -> icon = in.nextString();
                    default -> in.skipValue();
                }
            }
            in.endObject();
            return new AccessorySlotEntry(slot, size, names, icon);
        }

        private static Map<String, String> readNames(JsonReader in) throws IOException {
            if (in.peek() != JsonToken.BEGIN_OBJECT) {
                throw new JsonParseException("accessory_slots: 'names' is an object of language "
                        + "codes, {\"en_us\": \"...\"}, not " + in.peek());
            }
            Map<String, String> names = new LinkedHashMap<>();
            in.beginObject();
            while (in.hasNext()) {
                String lang = in.nextName();
                if (in.peek() == JsonToken.NULL) {
                    in.nextNull();
                    continue;
                }
                names.put(lang, in.nextString());
            }
            in.endObject();
            return names;
        }
    }
}
