package com.github.arrivedbog593.customgear.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * "Which recipes produce this item" — asked by /customgear recipes and by
 * recipe_patch's remove-by-item, so the command always shows exactly what a
 * patch would match.
 * <p>
 * A recipe has at most one MAIN output: what it reports through its
 * {@code display()} (getResultItem before 1.21.2). Machines with several outputs (Create's crushing,
 * Mekanism's sawmill) report only the first, so the rest — SECONDARY outputs —
 * are found by encoding the recipe back to JSON and reading its output fields.
 * A recipe that reports nothing (Mekanism's sawmill and reaction chamber)
 * still gets a main output when its JSON has exactly one output item, or
 * exactly one outside fields named "secondary" — the sawmill's
 * {@code main_output} next to its {@code secondary_output}. Otherwise all of
 * them count as secondary.
 * <p>
 * The split matters because removing a recipe removes ALL of it: a patch that
 * matched secondary outputs would wipe Create's gold crushing to stop
 * experience nuggets. Remove-by-item uses {@link #mainOutput} only; secondary
 * matches are shown by the command and must be targeted by id on purpose.
 * <p>
 * A "recipe" that only exists in JEI (drawn by a mod's JEI plugin from code,
 * like Iron's Spells' scroll forge) is not in the recipe manager at all, so
 * nothing here can see it.
 */
public final class RecipeQueries {

    private static final Logger LOGGER = LoggerFactory.getLogger("CustomGear");

    private RecipeQueries() {}

    /** What a recipe makes. Not an ItemStack: during a recipe load items have no components yet (since 26.1). */
    public record Output(Item item, int count) {

        public static final Output NONE = new Output(Items.AIR, 0);

        public boolean isEmpty() {
            return item == Items.AIR;
        }
    }

    /** Recipes that produce an item, split by whether it is their main output. */
    public record Matches(List<RecipeHolder<?>> main, List<RecipeHolder<?>> secondary) {}

    /**
     * The recipe's MAIN output, or AIR when it has none (see the class doc).
     * What recipe_patch's remove-by-item compares against. Encodes the recipe
     * to JSON only when it doesn't report a result.
     */
    public static Item mainOutput(RecipeHolder<?> holder, HolderLookup.Provider registries) {
        return mainOutputWithCount(holder, registries).item();
    }

    /**
     * The recipe's MAIN output with how many it makes, or NONE when it has
     * none. The count comes from the JSON too when the recipe reports nothing:
     * during a recipe load, before the item tags are bound, a recipe whose
     * ingredients read a tag's contents (NeoForge's difference ingredient in
     * its hopper recipe, the smithing trims) can't build its display.
     */
    public static Output mainOutputWithCount(RecipeHolder<?> holder, HolderLookup.Provider registries) {
        Output reported = reportedResult(holder, registries);
        if (!reported.isEmpty()) return reported;
        JsonOutputs outputs = jsonOutputs(holder, registries);
        Item item = outputs.mainItem();
        return item == Items.AIR ? Output.NONE : new Output(item, outputs.counts().getOrDefault(item, 1));
    }

    /** Main and secondary matches together, for the command. Encodes recipes to JSON, so it is not cheap. */
    public static Matches find(RecipeManager recipes, HolderLookup.Provider registries, Item item) {
        List<RecipeHolder<?>> main = new ArrayList<>();
        List<RecipeHolder<?>> secondary = new ArrayList<>();
        for (RecipeHolder<?> holder : recipes.getRecipes()) {
            Item reported = reportedResult(holder, registries).item();
            if (reported == item) {
                main.add(holder);
                continue;
            }
            // Vanilla's own recipe types have a single output, already reported.
            if (reported != Items.AIR && isVanillaSerializer(holder)) continue;

            JsonOutputs outputs = jsonOutputs(holder, registries);
            if (!outputs.all().contains(item)) continue;
            if (reported == Items.AIR && outputs.mainItem() == item) main.add(holder);
            else secondary.add(holder);
        }
        main.sort(ORDER);
        secondary.sort(ORDER);
        return new Matches(main, secondary);
    }

    /** The recipe type's id, e.g. minecraft:smelting or create:crushing. */
    public static Identifier typeId(RecipeHolder<?> holder) {
        Identifier id = BuiltInRegistries.RECIPE_TYPE.getKey(holder.value().getType());
        return id != null ? id : Identifier.withDefaultNamespace("unknown");
    }

    // ── Internals ─────────────────────────────────────────────────────────────

    private static final Comparator<RecipeHolder<?>> ORDER =
            Comparator.<RecipeHolder<?>, String>comparing(h -> typeId(h).toString())
                    .thenComparing(h -> h.id().identifier().toString());

    /**
     * What the recipe reports as its result, or NONE when it can't or
     * won't say: the first of its displays (what the recipe book shows) whose
     * result resolves to an item. A recipe with no display — special ones, and
     * other mods' that leave it out — says nothing, as one whose
     * getResultItem gave nothing did before 1.21.2. A plain result is read
     * from the display itself; only the rest builds a stack, which fails
     * during a recipe load (see Output) and leaves the answer to the JSON.
     */
    private static Output reportedResult(RecipeHolder<?> holder, HolderLookup.Provider registries) {
        try {
            ContextMap context = new ContextMap.Builder()
                    .withParameter(SlotDisplayContext.REGISTRIES, registries)
                    .create(SlotDisplayContext.CONTEXT);
            for (RecipeDisplay display : holder.value().display()) {
                Output result = switch (display.result()) {
                    case SlotDisplay.ItemStackSlotDisplay shown ->
                            new Output(shown.stack().item().value(), shown.stack().count());
                    case SlotDisplay.ItemSlotDisplay shown -> new Output(shown.item().value(), 1);
                    case SlotDisplay other -> {
                        ItemStack stack = other.resolveForFirstStack(context);
                        yield stack.isEmpty() ? Output.NONE : new Output(stack.getItem(), stack.getCount());
                    }
                };
                if (!result.isEmpty()) return result;
            }
            return Output.NONE;
        } catch (Exception e) {
            // Some mods build the result from the crafting input and throw without one.
            LOGGER.debug("[CustomGear] Recipe {} did not report a result: {}", holder.id().identifier(), e.toString());
            return Output.NONE;
        }
    }

    private static boolean isVanillaSerializer(RecipeHolder<?> holder) {
        Identifier id = BuiltInRegistries.RECIPE_SERIALIZER.getKey(holder.value().getSerializer());
        return id != null && id.getNamespace().equals("minecraft");
    }

    /**
     * Output items found in a recipe's JSON. {@code unmarked} are the ones not
     * under a field named "secondary", which is what can still make one of
     * them the main output of a recipe that reports nothing. {@code counts}
     * holds the "count" next to an item's id, the first time it is named.
     */
    private record JsonOutputs(Set<Item> all, Set<Item> unmarked, Map<Item, Integer> counts) {

        /** The single output, else the single unmarked one, else AIR. */
        Item mainItem() {
            if (all.size() == 1) return all.iterator().next();
            if (unmarked.size() == 1) return unmarked.iterator().next();
            return Items.AIR;
        }
    }

    /**
     * Every item named under an output field of the recipe's JSON, in order.
     * Output fields are the keys containing "result" or "output" — result,
     * results, output, main_output, secondary_output, item_output... Ingredient
     * fields never match, so "uses gold" is never mistaken for "makes gold".
     */
    private static JsonOutputs jsonOutputs(RecipeHolder<?> holder, HolderLookup.Provider registries) {
        JsonOutputs out = new JsonOutputs(new LinkedHashSet<>(), new LinkedHashSet<>(), new HashMap<>());
        try {
            DataResult<JsonElement> encoded = Recipe.CODEC.encodeStart(jsonOps(registries), holder.value());
            JsonElement json = encoded.result().orElse(null);
            if (json == null) {
                LOGGER.debug("[CustomGear] Recipe {} could not be read as JSON: {}", holder.id().identifier(),
                        encoded.error().map(DataResult.Error::message).orElse(""));
            } else if (json.isJsonObject()) {
                collectFields(json.getAsJsonObject(), false, false, 1, out);
            }
        } catch (Exception e) {
            LOGGER.debug("[CustomGear] Recipe {} could not be read as JSON: {}", holder.id().identifier(), e.toString());
        }
        return out;
    }

    /**
     * JSON ops that can write the tags a recipe holds, also during a recipe
     * load. The RecipeManager's registries then see each registry through a
     * delegate holding the tags being loaded, but a tag ingredient still
     * belongs to the registry itself, and the codec only writes a tag whose
     * owner is exactly the one the ops name ("not valid in current registry
     * set"). Naming the registry behind the delegate as the owner fixes that;
     * the ops' getter (for reading) stays the delegate.
     */
    private static RegistryOps<JsonElement> jsonOps(HolderLookup.Provider registries) {
        return RegistryOps.create(JsonOps.INSTANCE, new RegistryOps.RegistryInfoLookup() {
            @Override
            public <T> @NonNull Optional<RegistryOps.RegistryInfo<T>> lookup(
                    @NonNull ResourceKey<? extends Registry<? extends T>> key) {
                return registries.lookup(key).map(lookup -> {
                    HolderLookup.RegistryLookup<T> owner = lookup;
                    while (owner instanceof HolderLookup.RegistryLookup.Delegate<T> delegate) {
                        owner = delegate.parent();
                    }
                    return new RegistryOps.RegistryInfo<>(owner, lookup, lookup.registryLifecycle());
                });
            }
        });
    }

    private static void collectOutputs(JsonElement element, boolean inOutput, boolean secondary, int count,
                                       JsonOutputs out) {
        if (element.isJsonArray()) {
            for (JsonElement child : element.getAsJsonArray()) collectOutputs(child, inOutput, secondary, count, out);
            return;
        }
        if (element.isJsonPrimitive()) {
            // "result": "minecraft:stone", the short form some mods write.
            if (inOutput && element.getAsJsonPrimitive().isString()) addItem(element.getAsString(), secondary, count, out);
            return;
        }
        if (!element.isJsonObject()) return;

        JsonObject object = element.getAsJsonObject();
        // A fluid or chemical stack carries "amount"; an item stack doesn't.
        if (inOutput && object.has("amount")) return;
        // A nested object with its own "type" outside the outputs is a recipe inside
        // the recipe — Create's sequenced assembly steps. Its results are
        // intermediate items, not what this recipe makes.
        if (!inOutput && object.has("type")) return;

        collectFields(object, inOutput, secondary, inOutput ? countOf(object) : 1, out);
    }

    private static void collectFields(JsonObject object, boolean inOutput, boolean secondary, int count,
                                      JsonOutputs out) {
        for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
            String key = entry.getKey().toLowerCase(Locale.ROOT);
            JsonElement value = entry.getValue();
            if (key.contains("result") || key.contains("output")) {
                collectOutputs(value, true, secondary || key.contains("secondary"), 1, out);
            } else if (inOutput && (key.equals("id") || key.equals("item") || key.equals("stack")
                    || key.equals("name") || key.equals("block"))) {
                // Only the stack's own id: "components", "chance"... may hold ids that aren't outputs.
                // "name" and "block" are block outputs, like Botania's pure daisy {"name": "botania:livingrock"};
                // the block's item shares its id.
                collectOutputs(value, true, secondary, count, out);
            } else if (!inOutput && !value.isJsonPrimitive()) {
                // Outputs can sit deeper, under a wrapper object.
                collectOutputs(value, false, secondary, 1, out);
            }
        }
    }

    /** The "count" of an output stack; 1 when it has none or it isn't a number. */
    private static int countOf(JsonObject stack) {
        JsonElement count = stack.get("count");
        return count != null && count.isJsonPrimitive() && count.getAsJsonPrimitive().isNumber()
                ? Math.max(1, count.getAsInt()) : 1;
    }

    private static void addItem(String id, boolean secondary, int count, JsonOutputs out) {
        Identifier location = Identifier.tryParse(id);
        if (location == null) return;
        BuiltInRegistries.ITEM.getOptional(location)
                .filter(item -> item != Items.AIR)
                .ifPresent(item -> {
                    out.all().add(item);
                    if (!secondary) out.unmarked().add(item);
                    out.counts().putIfAbsent(item, count);
                });
    }
}
