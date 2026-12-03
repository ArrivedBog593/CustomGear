package com.github.arrivedbog593.customgear.data;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * Lets "mob_drops" be a single object, as it always was, or a list of them,
 * each with its own mobs and values. See MobDropHandler for which entry a
 * mob gets when several match it.
 */
public class MobDropsListDeserializer implements JsonDeserializer<List<ItemData.MobDropsData>> {

    @Override
    public List<ItemData.MobDropsData> deserialize(JsonElement json, Type typeOfT,
                                                   JsonDeserializationContext context)
            throws JsonParseException {
        List<ItemData.MobDropsData> list = new ArrayList<>();
        if (json.isJsonArray()) {
            for (JsonElement element : json.getAsJsonArray()) {
                list.add(context.deserialize(element, ItemData.MobDropsData.class));
            }
        } else if (json.isJsonObject()) {
            list.add(context.deserialize(json, ItemData.MobDropsData.class));
        }
        return list;
    }
}
