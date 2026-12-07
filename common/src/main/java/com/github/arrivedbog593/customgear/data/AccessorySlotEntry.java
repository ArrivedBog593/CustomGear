package com.github.arrivedbog593.customgear.data;

import com.google.gson.JsonParseException;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * One entry of accessory_slots: a slot name, and optionally how many of that
 * slot the player should have at least.
 * <p>
 * Written as a plain name ({@code "necklace"}) or as an object
 * ({@code {"slot": "ring", "size": 2}}). The size is a MINIMUM: Curios and
 * Trinkets both keep the largest size any pack declares for a slot, so this
 * can raise a slot but never take room away from another mod.
 *
 * @param size null when the entry is a plain name: the slot keeps whatever
 *             size the mods define for it
 */
public record AccessorySlotEntry(String slot, Integer size) {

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
                } else if (entry.size() == null) {
                    out.value(entry.slot());
                } else {
                    out.beginObject();
                    out.name("slot").value(entry.slot());
                    out.name("size").value(entry.size());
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
                    case STRING -> entries.add(new AccessorySlotEntry(in.nextString(), null));
                    case NULL -> {
                        in.nextNull();
                        entries.add(null);
                    }
                    case BEGIN_OBJECT -> entries.add(readObject(in));
                    default -> throw new JsonParseException("accessory_slots: each entry is a slot "
                            + "name or {\"slot\": ..., \"size\": ...}, not " + in.peek());
                }
            }
            in.endArray();
            return entries;
        }

        private static AccessorySlotEntry readObject(JsonReader in) throws IOException {
            String slot = null;
            Integer size = null;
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
                    default -> in.skipValue();
                }
            }
            in.endObject();
            return new AccessorySlotEntry(slot, size);
        }
    }
}
