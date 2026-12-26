// Every content type and field the editor knows. The forms, the help texts and
// most of the checks are built from here, so a new field in the mod only needs
// a new entry in this file.
//
// What follows the "=" is plain JSON (double quotes, no comments, no trailing
// commas): tools/CheckEditorSchema.java parses it and compares it with the
// classes in common/.../customgear/data. The keys are explained in README.md.
window.CG_SCHEMA = {
"groups": {
  "basic":    "Basics",
  "stats":    "Stats",
  "behavior": "Behavior",
  "effects":  "Effects",
  "resist":   "Resistances",
  "look":     "Textures",
  "drops":    "Mob drops",
  "recipes":  "Recipes"
},
"families": {
  "gear":    "Armor, weapons and tools",
  "items":   "Items and food",
  "world":   "Blocks, fluids and storage",
  "patches": "Changes to other content"
},
"enums": {
  "tool": ["none", "pickaxe", "axe", "shovel", "hoe", "sword"],
  "looting": ["count", "chance", "none"],
  "fluid_behavior": ["water", "lava"],
  "fluid_movement": ["swim", "lava", "sink"],
  "fall_damage": ["water", "lava", "none"],
  "container": ["barrel", "chest", "shulker", "backpack"],
  "recipe": ["shaped", "shapeless", "smelting", "blasting", "smoking", "campfire_cooking", "stonecutting", "smithing_transform", "passthrough"],
  "registry": ["item", "block", "fluid", "entity_type", "damage_type", "enchantment", "biome", "game_event", "banner_pattern", "instrument", "painting_variant", "point_of_interest_type"],
  "sound": ["stone", "gravel", "sand", "suspicious_sand", "suspicious_gravel", "grass", "wet_grass", "rooted_dirt", "mud", "packed_mud", "powder_snow", "snow", "soul_sand", "soul_soil", "calcite", "tuff", "tuff_bricks", "polished_tuff", "basalt", "dripstone", "pointed_dripstone", "deepslate", "deepslate_bricks", "deepslate_tiles", "polished_deepslate", "wood", "bamboo_wood", "nether_wood", "cherry_wood", "ladder", "scaffolding", "bamboo", "bamboo_sapling", "lily_pad", "vine", "cave_vines", "weeping_vines", "twisting_vines", "azalea_leaves", "cherry_leaves", "sweet_berry_bush", "crop", "hard_crop", "stem", "netherrack", "nether_bricks", "nether_ore", "nether_gold_ore", "nether_wart", "nether_sprouts", "wart_block", "shroomlight", "nylium", "fungus", "roots", "bone_block", "metal", "netherite", "ancient_debris", "lodestone", "chain", "copper", "copper_bulb", "copper_grate", "gilded_blackstone", "anvil", "amethyst", "amethyst_cluster", "large_amethyst", "medium_amethyst", "small_amethyst", "sculk", "sculk_catalyst", "sculk_sensor", "sculk_shrieker", "sculk_vein", "glass", "wool", "slime", "honey", "sponge", "wet_sponge", "cobweb", "moss", "moss_carpet", "glow_lichen", "azalea", "flowering_azalea", "spore_blossom", "big_dripleaf", "small_dripleaf", "hanging_roots", "pink_petals", "coral", "mangrove_roots", "muddy_mangrove", "mud_bricks", "lantern", "candle", "froglight", "frogspawn", "chiseled_bookshelf", "decorated_pot", "decorated_pot_cracked", "trial_spawner", "vault", "heavy_core", "hanging_sign", "nether_wood_hanging_sign", "bamboo_wood_hanging_sign", "cherry_wood_hanging_sign", "cherry_sapling"],
  "map_color": ["none", "grass", "sand", "wool", "fire", "ice", "metal", "plant", "snow", "clay", "dirt", "stone", "water", "wood", "quartz", "orange", "magenta", "light_blue", "yellow", "light_green", "pink", "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black", "gold", "diamond", "lapis", "emerald", "podzol", "nether", "terracotta_white", "terracotta_orange", "terracotta_magenta", "terracotta_light_blue", "terracotta_yellow", "terracotta_light_green", "terracotta_pink", "terracotta_gray", "terracotta_light_gray", "terracotta_cyan", "terracotta_purple", "terracotta_blue", "terracotta_brown", "terracotta_green", "terracotta_red", "terracotta_black", "crimson_nylium", "crimson_stem", "crimson_hyphae", "warped_nylium", "warped_stem", "warped_hyphae", "warped_wart_block", "deepslate", "raw_iron", "glow_lichen"]
},
"enumSources": {
  "sound": "util/BlockSoundResolver.java",
  "map_color": "util/MapColorResolver.java"
},
"enumLabels": {
  "looting": {
    "count":  "count — more items per level",
    "chance": "chance — higher chance per level",
    "none":   "none — Looting does nothing"
  },
  "fluid_movement": {
    "swim": "swim — as in water",
    "lava": "lava — slow and thick",
    "sink": "sink — nobody rises"
  },
  "container": {
    "barrel":   "barrel — barrel",
    "chest":    "chest — chest, joins into a double",
    "shulker":  "shulker — shulker box",
    "backpack": "backpack — item you carry"
  },
  "recipe": {
    "shaped":             "shaped — crafting table, with a pattern",
    "shapeless":          "shapeless — crafting table, any order",
    "smelting":           "smelting — furnace",
    "blasting":           "blasting — blast furnace",
    "smoking":            "smoking — smoker",
    "campfire_cooking":   "campfire_cooking — campfire",
    "stonecutting":       "stonecutting — stonecutter",
    "smithing_transform": "smithing_transform — smithing table",
    "passthrough":        "passthrough — another mod's recipe type"
  }
},
"suggestions": {
  "language": ["en_us", "es_mx", "es_es", "pt_br", "fr_fr", "de_de", "it_it", "ja_jp", "ko_kr", "zh_cn", "ru_ru", "pl_pl"],
  "slot": ["ring", "necklace", "back", "belt", "charm", "head", "face", "body", "hands", "bracelet", "anklet", "feet", "curio"],
  "effect": ["minecraft:absorption", "minecraft:bad_omen", "minecraft:blindness", "minecraft:conduit_power", "minecraft:darkness", "minecraft:dolphins_grace", "minecraft:fire_resistance", "minecraft:glowing", "minecraft:haste", "minecraft:health_boost", "minecraft:hero_of_the_village", "minecraft:hunger", "minecraft:infested", "minecraft:instant_damage", "minecraft:instant_health", "minecraft:invisibility", "minecraft:jump_boost", "minecraft:levitation", "minecraft:luck", "minecraft:mining_fatigue", "minecraft:nausea", "minecraft:night_vision", "minecraft:oozing", "minecraft:poison", "minecraft:raid_omen", "minecraft:regeneration", "minecraft:resistance", "minecraft:saturation", "minecraft:slow_falling", "minecraft:slowness", "minecraft:speed", "minecraft:strength", "minecraft:trial_omen", "minecraft:unluck", "minecraft:water_breathing", "minecraft:weakness", "minecraft:weaving", "minecraft:wind_charged", "minecraft:wither"]
},
"keySets": {
  "armor":   {"helmet": "Helmet", "chestplate": "Chestplate", "leggings": "Leggings", "boots": "Boots"},
  "tools":   {"pickaxe": "Pickaxe", "axe": "Axe", "shovel": "Shovel", "hoe": "Hoe"},
  "weapons": {"sword": "Sword", "bow": "Bow", "crossbow": "Crossbow", "shield": "Shield"},
  "layers":  {"layer_1": "Helmet, chestplate and boots", "layer_2": "Leggings"}
},
"textureKeys": {
  "helmet": "Helmet icon",
  "chestplate": "Chestplate icon",
  "leggings": "Leggings icon",
  "boots": "Boots icon",
  "helmet_overlay": "Screen overlay while the helmet is worn",
  "pickaxe": "Pickaxe",
  "axe": "Axe",
  "shovel": "Shovel",
  "hoe": "Hoe",
  "sword": "Sword",
  "bow": "Bow",
  "bow_pulling_0": "Bow, first draw frame",
  "bow_pulling_1": "Bow, second draw frame",
  "bow_pulling_2": "Bow, fully drawn",
  "crossbow": "Crossbow",
  "crossbow_pulling_0": "Crossbow, first draw frame",
  "crossbow_pulling_1": "Crossbow, second draw frame",
  "crossbow_pulling_2": "Crossbow, last draw frame",
  "crossbow_arrow": "Crossbow loaded with an arrow",
  "crossbow_firework": "Crossbow loaded with a firework",
  "shield": "Shield (vanilla shield template)",
  "shield_particle": "What the shield breaks into",
  "item": "Icon",
  "item_open": "Icon while open",
  "all": "All six faces",
  "top": "Top",
  "bottom": "Bottom",
  "side": "The four sides",
  "north": "North (the front if directional)",
  "south": "South",
  "east": "East",
  "west": "West",
  "top_open": "Top while open",
  "particle": "What the block breaks into",
  "still": "Still fluid",
  "flowing": "Flowing fluid",
  "bucket": "Bucket (omit to show the fluid itself)",
  "single": "Texture",
  "left": "Left half of a double chest",
  "right": "Right half of a double chest"
},
"types": {
  "armor_set": {
    "struct": "GearData", "family": "gear", "keys": "armor",
    "label": "Armor set",
    "fields": ["id", "type", "piece_names", "pieces", "enchantable", "enchantability", "repair_material", "fire_resistant", "trimmable", "piece_effects", "set_bonus", "damage_resistances", "attacker_resistances", "conditional_resistances", "show_player_resistances", "texture", "recipes"],
    "textures": ["helmet", "chestplate", "leggings", "boots", "helmet_overlay"],
    "starter": {
      "id": "my_armor", "type": "armor_set",
      "piece_names": {"en_us": {"helmet": "My Helmet", "chestplate": "My Chestplate", "leggings": "My Leggings", "boots": "My Boots"}},
      "pieces": {
        "helmet": {"durability": 165, "defense": 2, "toughness": 0, "knockback_resistance": 0},
        "chestplate": {"durability": 240, "defense": 6, "toughness": 0, "knockback_resistance": 0},
        "leggings": {"durability": 225, "defense": 5, "toughness": 0, "knockback_resistance": 0},
        "boots": {"durability": 195, "defense": 2, "toughness": 0, "knockback_resistance": 0}
      },
      "enchantable": true, "enchantability": 9,
      "texture": {
        "refs": {"helmet": "minecraft:item/iron_helmet", "chestplate": "minecraft:item/iron_chestplate", "leggings": "minecraft:item/iron_leggings", "boots": "minecraft:item/iron_boots"},
        "armor_layers": {"layer_1": "minecraft:iron", "layer_2": "minecraft:iron"}
      }
    }
  },
  "tool_set": {
    "struct": "GearData", "family": "gear", "keys": "tools",
    "label": "Tool set",
    "fields": ["id", "type", "tool_names", "tools", "enchantable", "enchantability", "repair_material", "fire_resistant", "texture", "recipes"],
    "textures": ["pickaxe", "axe", "shovel", "hoe"], "modelTextures": true,
    "starter": {
      "id": "my_tools", "type": "tool_set",
      "tool_names": {"en_us": {"pickaxe": "My Pickaxe", "axe": "My Axe", "shovel": "My Shovel", "hoe": "My Hoe"}},
      "tools": {
        "pickaxe": {"durability": 250, "attack_damage": 4, "attack_speed": 1.2, "mining_speed": 6, "harvest_level": 2},
        "axe": {"durability": 250, "attack_damage": 9, "attack_speed": 0.9, "mining_speed": 6, "harvest_level": 2},
        "shovel": {"durability": 250, "attack_damage": 4.5, "attack_speed": 1, "mining_speed": 6, "harvest_level": 2},
        "hoe": {"durability": 250, "attack_damage": 1, "attack_speed": 3, "mining_speed": 6, "harvest_level": 2}
      },
      "enchantable": true, "enchantability": 14,
      "texture": {"refs": {"pickaxe": "minecraft:item/iron_pickaxe", "axe": "minecraft:item/iron_axe", "shovel": "minecraft:item/iron_shovel", "hoe": "minecraft:item/iron_hoe"}}
    }
  },
  "weapon_set": {
    "struct": "GearData", "family": "gear", "keys": "weapons",
    "label": "Weapon set",
    "fields": ["id", "type", "weapon_names", "weapons", "enchantable", "enchantability", "repair_material", "fire_resistant", "accepts_banners", "texture", "recipes"],
    "textures": ["sword", "bow", "bow_pulling_0", "bow_pulling_1", "bow_pulling_2", "crossbow", "crossbow_pulling_0", "crossbow_pulling_1", "crossbow_pulling_2", "crossbow_arrow", "crossbow_firework", "shield", "shield_particle"], "modelTextures": true,
    "starter": {
      "id": "my_weapons", "type": "weapon_set",
      "weapon_names": {"en_us": {"sword": "My Sword", "bow": "My Bow", "crossbow": "My Crossbow", "shield": "My Shield"}},
      "weapons": {
        "sword": {"durability": 250, "attack_damage": 6, "attack_speed": 1.6},
        "bow": {"durability": 384, "arrow_damage": 9},
        "crossbow": {"durability": 465, "arrow_damage": 9},
        "shield": {"durability": 336}
      },
      "enchantable": true, "enchantability": 14,
      "texture": {"refs": {"sword": "minecraft:item/iron_sword", "bow": "minecraft:item/bow", "crossbow": "minecraft:item/crossbow", "shield": "minecraft:entity/shield_base_nopattern"}}
    }
  },
  "sword": {
    "struct": "GearData", "family": "gear",
    "label": "Sword",
    "fields": ["id", "type", "names", "durability", "attack_damage", "attack_damage_bonus", "damage_multiplier", "attack_speed", "enchantable", "enchantability", "repair_material", "fire_resistant", "held_effects", "texture", "recipe"],
    "textures": ["sword"], "modelTextures": true,
    "starter": {
      "id": "my_sword", "type": "sword", "names": {"en_us": "My Sword"},
      "durability": 250, "attack_damage": 6, "attack_speed": 1.6, "enchantable": true, "enchantability": 14,
      "texture": {"refs": {"sword": "minecraft:item/iron_sword"}}
    }
  },
  "bow": {
    "struct": "GearData", "family": "gear",
    "label": "Bow",
    "fields": ["id", "type", "names", "durability", "arrow_damage", "arrow_damage_bonus", "arrow_damage_multiplier", "charge_speed", "enchantable", "enchantability", "repair_material", "fire_resistant", "held_effects", "texture", "recipe"],
    "textures": ["bow", "bow_pulling_0", "bow_pulling_1", "bow_pulling_2"], "modelTextures": true,
    "starter": {
      "id": "my_bow", "type": "bow", "names": {"en_us": "My Bow"},
      "durability": 384, "arrow_damage": 9, "enchantable": true, "enchantability": 14,
      "texture": {"refs": {"bow": "minecraft:item/bow"}}
    }
  },
  "crossbow": {
    "struct": "GearData", "family": "gear",
    "label": "Crossbow",
    "fields": ["id", "type", "names", "durability", "arrow_damage", "arrow_damage_bonus", "arrow_damage_multiplier", "charge_speed", "enchantable", "enchantability", "repair_material", "fire_resistant", "held_effects", "texture", "recipe"],
    "textures": ["crossbow", "crossbow_pulling_0", "crossbow_pulling_1", "crossbow_pulling_2", "crossbow_arrow", "crossbow_firework"], "modelTextures": true,
    "starter": {
      "id": "my_crossbow", "type": "crossbow", "names": {"en_us": "My Crossbow"},
      "durability": 465, "arrow_damage": 9, "enchantable": true, "enchantability": 14,
      "texture": {"refs": {"crossbow": "minecraft:item/crossbow"}}
    }
  },
  "shield": {
    "struct": "GearData", "family": "gear",
    "label": "Shield",
    "fields": ["id", "type", "names", "durability", "enchantable", "enchantability", "repair_material", "fire_resistant", "accepts_banners", "held_effects", "texture", "recipe"],
    "textures": ["shield", "shield_particle"],
    "starter": {
      "id": "my_shield", "type": "shield", "names": {"en_us": "My Shield"},
      "durability": 336, "enchantable": true, "enchantability": 14,
      "texture": {"refs": {"shield": "minecraft:entity/shield_base_nopattern"}}
    }
  },
  "pickaxe": {
    "struct": "GearData", "family": "gear",
    "label": "Pickaxe",
    "fields": ["id", "type", "names", "durability", "attack_damage", "attack_damage_bonus", "damage_multiplier", "attack_speed", "mining_speed", "harvest_level", "enchantable", "enchantability", "repair_material", "fire_resistant", "held_effects", "texture", "recipe"],
    "textures": ["pickaxe"], "modelTextures": true,
    "starter": {
      "id": "my_pickaxe", "type": "pickaxe", "names": {"en_us": "My Pickaxe"},
      "durability": 250, "attack_damage": 4, "attack_speed": 1.2, "mining_speed": 6, "harvest_level": 2, "enchantable": true, "enchantability": 14,
      "texture": {"refs": {"pickaxe": "minecraft:item/iron_pickaxe"}}
    }
  },
  "axe": {
    "struct": "GearData", "family": "gear",
    "label": "Axe",
    "fields": ["id", "type", "names", "durability", "attack_damage", "attack_damage_bonus", "damage_multiplier", "attack_speed", "mining_speed", "harvest_level", "enchantable", "enchantability", "repair_material", "fire_resistant", "held_effects", "texture", "recipe"],
    "textures": ["axe"], "modelTextures": true,
    "starter": {
      "id": "my_axe", "type": "axe", "names": {"en_us": "My Axe"},
      "durability": 250, "attack_damage": 9, "attack_speed": 0.9, "mining_speed": 6, "harvest_level": 2, "enchantable": true, "enchantability": 14,
      "texture": {"refs": {"axe": "minecraft:item/iron_axe"}}
    }
  },
  "shovel": {
    "struct": "GearData", "family": "gear",
    "label": "Shovel",
    "fields": ["id", "type", "names", "durability", "attack_damage", "attack_damage_bonus", "damage_multiplier", "attack_speed", "mining_speed", "harvest_level", "enchantable", "enchantability", "repair_material", "fire_resistant", "held_effects", "texture", "recipe"],
    "textures": ["shovel"], "modelTextures": true,
    "starter": {
      "id": "my_shovel", "type": "shovel", "names": {"en_us": "My Shovel"},
      "durability": 250, "attack_damage": 4.5, "attack_speed": 1, "mining_speed": 6, "harvest_level": 2, "enchantable": true, "enchantability": 14,
      "texture": {"refs": {"shovel": "minecraft:item/iron_shovel"}}
    }
  },
  "hoe": {
    "struct": "GearData", "family": "gear",
    "label": "Hoe",
    "fields": ["id", "type", "names", "durability", "attack_damage", "attack_damage_bonus", "damage_multiplier", "attack_speed", "mining_speed", "harvest_level", "till_radius", "enchantable", "enchantability", "repair_material", "fire_resistant", "held_effects", "texture", "recipe"],
    "textures": ["hoe"], "modelTextures": true,
    "starter": {
      "id": "my_hoe", "type": "hoe", "names": {"en_us": "My Hoe"},
      "durability": 250, "attack_damage": 1, "attack_speed": 3, "mining_speed": 6, "harvest_level": 2, "till_radius": 1, "enchantable": true, "enchantability": 14,
      "texture": {"refs": {"hoe": "minecraft:item/iron_hoe"}}
    }
  },
  "item": {
    "struct": "ItemData", "family": "items",
    "label": "Item or accessory",
    "fields": ["id", "type", "names", "max_stack_size", "tags", "fire_resistant", "accessory_slots", "inventory_effects", "worn_effects", "mob_drops", "texture", "recipe"],
    "textures": ["item"],
    "starter": {
      "id": "my_item", "type": "item", "names": {"en_us": "My Item"},
      "texture": {"refs": {"item": "minecraft:item/emerald"}}
    }
  },
  "food": {
    "struct": "ItemData", "family": "items",
    "label": "Food",
    "fields": ["id", "type", "names", "nutrition", "saturation", "always_edible", "fast_food", "eat_duration", "max_stack_size", "tags", "fire_resistant", "on_eat_effects", "accessory_slots", "inventory_effects", "worn_effects", "mob_drops", "texture", "recipe"],
    "textures": ["item"],
    "starter": {
      "id": "my_food", "type": "food", "names": {"en_us": "My Food"},
      "nutrition": 4, "saturation": 0.3,
      "texture": {"refs": {"item": "minecraft:item/apple"}}
    }
  },
  "block": {
    "struct": "BlockData", "family": "world",
    "label": "Block",
    "fields": ["id", "type", "names", "destroy_time", "explosion_resistance", "required_tool", "harvest_level", "light_level", "sound", "map_color", "directional", "gravity", "tags", "fire_resistant", "texture", "recipe"],
    "textures": ["all", "top", "bottom", "side", "north", "south", "east", "west", "particle"],
    "starter": {
      "id": "my_block", "type": "block", "names": {"en_us": "My Block"},
      "destroy_time": 1.5, "explosion_resistance": 6, "required_tool": "pickaxe", "harvest_level": 1, "sound": "stone", "map_color": "stone",
      "texture": {"refs": {"all": "minecraft:block/stone"}}
    }
  },
  "fluid": {
    "struct": "FluidData", "family": "world",
    "label": "Fluid",
    "fields": ["id", "type", "names", "bucket_names", "light_level", "flow_delay", "spread_distance", "infinite_source", "behavior", "movement", "can_drown", "pushes_entities", "extinguishes_fire", "burns_entities", "burn_duration", "fall_damage", "contact_effects", "contact_effect_interval", "tags", "fire_resistant", "allow_tint", "color", "texture"],
    "textures": ["still", "flowing", "bucket"],
    "starter": {
      "id": "my_fluid", "type": "fluid", "names": {"en_us": "My Fluid"},
      "bucket_names": {"en_us": "{fluid_name} Bucket"},
      "allow_tint": true, "color": "0xFF7FFF3F"
    }
  },
  "container": {
    "struct": "ContainerContentData", "family": "world",
    "label": "Container",
    "fields": ["id", "type", "names", "container", "destroy_time", "explosion_resistance", "required_tool", "harvest_level", "light_level", "sound", "map_color", "tags", "fire_resistant", "texture", "recipe"],
    "texturesBy": {
      "field": "container.type",
      "barrel": ["top", "bottom", "side", "north", "south", "east", "west", "top_open", "particle"],
      "chest": ["single", "left", "right", "particle"],
      "shulker": ["single", "particle"],
      "backpack": ["item", "item_open"]
    },
    "starter": {
      "id": "my_barrel", "type": "container", "names": {"en_us": "My Barrel"},
      "container": {"type": "barrel", "slots": 27}
    }
  },
  "tag_patch": {
    "struct": "TagPatchData", "family": "patches",
    "label": "Tag patch",
    "fields": ["type", "comment", "registry", "tag", "values", "remove"],
    "starter": {"type": "tag_patch", "registry": "item", "tag": "customgear:my_tag", "values": ["minecraft:diamond"]}
  },
  "recipe_patch": {
    "struct": "RecipePatchData", "family": "patches",
    "label": "Recipe patch",
    "fields": ["type", "comment", "add", "remove", "remove_output", "recipe_types", "replace"],
    "starter": {
      "type": "recipe_patch",
      "add": {"minecraft:saddle": {"type": "shaped", "pattern": ["LLL", "L L"], "key": {"L": "minecraft:leather"}}}
    }
  }
},
"skippedTypes": ["advancement"],
"structs": {
  "GearData": {
    "java": "GearData",
    "fields": {
      "id": {"type": "string", "format": "contentId", "group": "basic", "required": true,
        "label": "ID",
        "help": "Unique name: lowercase letters, numbers and _, 2 to 64 characters, starting with a letter. In game it is customgear:<id>."},
      "type": {"type": "string", "group": "basic", "fixed": true, "label": "Type"},
      "names": {"type": "names", "group": "basic",
        "label": "Name",
        "help": "One per language. Players in any other language see en_us."},
      "piece_names": {"type": "keyedNames", "keys": "armor", "group": "basic", "label": "Piece names",
        "help": "Full name of each piece, per language."},
      "tool_names": {"type": "keyedNames", "keys": "tools", "group": "basic", "label": "Tool names",
        "help": "Full name of each tool, per language."},
      "weapon_names": {"type": "keyedNames", "keys": "weapons", "group": "basic", "label": "Weapon names",
        "help": "Full name of each weapon, per language."},
      "durability": {"type": "int", "min": 0, "group": "stats", "label": "Durability",
        "help": "Vanilla: iron 250, diamond 1561, netherite 2031, bow 384, crossbow 465, shield 336."},
      "enchantable": {"type": "bool", "default": false, "group": "stats", "label": "Can be enchanted"},
      "enchantability": {"type": "int", "group": "stats", "label": "Enchantability",
        "help": "Higher gives better enchantments. Diamond is 10 and netherite 15."},
      "repair_material": {"type": "string", "format": "ingredient", "severity": "warning", "group": "stats", "example": "minecraft:diamond", "label": "Repair material",
        "help": "What repairs it in an anvil: an item, or a tag with #. Without it, only combining two works."},
      "texture": {"type": "object", "struct": "GearTextureData", "group": "look", "label": "Textures"},
      "pieces": {"type": "keyed", "keys": "armor", "of": {"type": "object", "struct": "PieceData"}, "group": "stats", "label": "Pieces",
        "help": "A piece you leave out is not created."},
      "piece_effects": {"type": "keyed", "keys": "armor", "of": {"type": "list", "of": {"type": "object", "struct": "EffectData"}}, "group": "effects", "label": "Effects of each piece",
        "help": "Active while that piece is worn, on its own."},
      "set_bonus": {"type": "object", "struct": "SetBonusData", "optional": true, "group": "effects", "label": "Set bonus"},
      "attack_damage": {"type": "float", "min": 0, "group": "stats", "label": "Attack damage",
        "help": "As the tooltip shows it. Swords: iron 6, diamond 7, netherite 8."},
      "attack_damage_bonus": {"type": "float", "group": "stats", "label": "Extra damage",
        "help": "Added at the end, after the multiplier."},
      "attack_speed": {"type": "float", "group": "stats", "label": "Attack speed",
        "help": "Hits per second. Vanilla: sword 1.6, pickaxe 1.2, axe 0.8 to 1, shovel 1."},
      "mining_speed": {"type": "float", "group": "stats", "label": "Mining speed",
        "help": "Vanilla: iron 6, diamond 8, netherite 9, gold 12."},
      "harvest_level": {"type": "int", "group": "stats", "label": "Mining level",
        "choices": {"0": "0 — wood", "1": "1 — stone", "2": "2 — iron", "3": "3 — diamond", "4": "4 — netherite"}},
      "held_effects": {"type": "list", "of": {"type": "object", "struct": "EffectData"}, "group": "effects", "label": "Effects while held"},
      "till_radius": {"type": "int", "min": 0, "group": "stats", "label": "Tilling radius",
        "help": "Blocks tilled around the one you click. 0 tills only that one."},
      "tools": {"type": "keyed", "keys": "tools", "of": {"type": "object", "struct": "ToolData"}, "group": "stats", "label": "Tools",
        "help": "A tool you leave out is not created."},
      "weapons": {"type": "keyed", "keys": "weapons", "of": {"type": "object", "struct": "WeaponData"}, "group": "stats", "label": "Weapons",
        "help": "A weapon you leave out is not created."},
      "damage_multiplier": {"type": "float", "min": 0, "default": 1, "group": "stats", "label": "Damage multiplier",
        "help": "Multiplies the attack damage, before the extra damage."},
      "arrow_damage": {"type": "float", "min": 0, "group": "stats", "label": "Arrow damage",
        "help": "9 is vanilla's and 18 doubles it. 0 or empty leaves vanilla's."},
      "arrow_damage_bonus": {"type": "float", "group": "stats", "label": "Extra arrow damage",
        "help": "Added to the arrow's base damage, before its speed multiplies it."},
      "arrow_damage_multiplier": {"type": "float", "min": 0, "default": 1, "group": "stats", "label": "Arrow damage multiplier"},
      "charge_speed": {"type": "float", "min": 0, "default": 1, "group": "stats", "label": "Charge speed",
        "help": "Reserved: it does not change how long it takes to draw yet."},
      "recipes": {"type": "keyed", "keysOfType": true, "of": {"type": "list", "oneOrMany": true, "of": {"type": "object", "struct": "RecipeData"}}, "group": "recipes", "label": "Recipes"},
      "recipe": {"type": "list", "oneOrMany": true, "of": {"type": "object", "struct": "RecipeData"}, "group": "recipes", "label": "Recipes"},
      "fire_resistant": {"type": "bool", "default": false, "group": "behavior", "label": "Survives fire and lava",
        "help": "The dropped item does, like netherite. It does not protect whoever carries it."},
      "trimmable": {"type": "bool", "default": false, "group": "behavior", "label": "Accepts armor trims"},
      "accepts_banners": {"type": "bool", "default": false, "group": "behavior", "label": "Shield accepts banners",
        "help": "Lets a banner decorate it in the crafting table."},
      "damage_resistances": {"type": "map", "keyFormat": "ingredient", "keyExample": "#minecraft:is_fire", "of": {"type": "float", "min": 0, "max": 1, "severity": "warning"}, "group": "resist", "label": "By damage type",
        "help": "Reduction per worn piece, 0 to 1: 0.1 on four pieces is 40%. The key is a damage type, or a tag with #."},
      "attacker_resistances": {"type": "map", "keyFormat": "entity", "keyExample": "minecraft:zombie", "of": {"type": "float", "min": 0, "max": 1, "severity": "warning"}, "group": "resist", "label": "By attacker",
        "help": "Per worn piece. The key is a mob, a #tag, a whole mod (mekanism:*), a player (player:Name) or all."},
      "show_player_resistances": {"type": "bool", "default": false, "group": "resist", "label": "Show player: entries in the tooltip"},
      "conditional_resistances": {"type": "list", "of": {"type": "object", "struct": "ConditionalResistance"}, "group": "resist", "label": "By attacker and damage type",
        "help": "Applies only when both match."}
    }
  },
  "GearTextureData": {
    "java": "GearData.GearTextureData", "extends": "TextureData",
    "fields": {
      "armor_layers": {"type": "keyed", "keys": "layers", "inline": true, "of": {"type": "string", "format": "layer"}, "onlyTypes": ["armor_set"], "label": "Worn armor",
        "help": "minecraft:diamond, a PNG of yours, or transparent to make it invisible."},
      "armor_3d": {"type": "object", "struct": "Armor3DData", "optional": true, "onlyTypes": ["armor_set"], "label": "3D model (GeckoLib)",
        "help": "Needs GeckoLib. Keep the worn armor textures as a fallback."}
    }
  },
  "TextureData": {
    "java": "TextureData",
    "fields": {
      "refs": {"type": "refs", "label": "Images",
        "help": "Another mod's or vanilla's (minecraft:item/apple), or a file in your customgear folder (textures/my_item.png). Empty uses the default."}
    }
  },
  "PieceData": {
    "java": "GearData.PieceData",
    "fields": {
      "durability": {"type": "int", "min": 0, "label": "Durability",
        "help": "Diamond: 363, 528, 495, 429 from helmet to boots."},
      "defense": {"type": "int", "min": 0, "label": "Armor points",
        "help": "Diamond: 3, 8, 6, 3 from helmet to boots."},
      "toughness": {"type": "float", "min": 0, "label": "Toughness",
        "help": "Diamond 2, netherite 3."},
      "knockback_resistance": {"type": "float", "min": 0, "max": 1, "label": "Knockback resistance",
        "help": "0 to 1. Netherite 0.1."},
      "inherit_set_resistances": {"type": "bool", "default": true, "advanced": true, "label": "Uses the set's resistances"},
      "damage_resistances": {"same": "GearData.damage_resistances", "advanced": true, "label": "Its own, by damage type"},
      "attacker_resistances": {"same": "GearData.attacker_resistances", "advanced": true, "label": "Its own, by attacker"},
      "conditional_resistances": {"same": "GearData.conditional_resistances", "advanced": true, "label": "Its own, by attacker and damage type"}
    }
  },
  "ToolData": {
    "java": "GearData.ToolData",
    "fields": {
      "durability": {"same": "GearData.durability"},
      "attack_damage": {"same": "GearData.attack_damage"},
      "attack_damage_bonus": {"same": "GearData.attack_damage_bonus"},
      "damage_multiplier": {"same": "GearData.damage_multiplier"},
      "attack_speed": {"same": "GearData.attack_speed"},
      "mining_speed": {"same": "GearData.mining_speed", "min": 0},
      "harvest_level": {"same": "GearData.harvest_level"},
      "till_radius": {"same": "GearData.till_radius", "onlyKeys": ["hoe"]},
      "held_effects": {"same": "GearData.held_effects"}
    }
  },
  "WeaponData": {
    "java": "GearData.WeaponData",
    "fields": {
      "durability": {"same": "GearData.durability"},
      "attack_damage": {"same": "GearData.attack_damage", "onlyKeys": ["sword"]},
      "attack_damage_bonus": {"same": "GearData.attack_damage_bonus", "onlyKeys": ["sword"]},
      "damage_multiplier": {"same": "GearData.damage_multiplier", "onlyKeys": ["sword"]},
      "attack_speed": {"same": "GearData.attack_speed", "onlyKeys": ["sword"]},
      "arrow_damage": {"same": "GearData.arrow_damage", "onlyKeys": ["bow", "crossbow"]},
      "arrow_damage_bonus": {"same": "GearData.arrow_damage_bonus", "onlyKeys": ["bow", "crossbow"]},
      "arrow_damage_multiplier": {"same": "GearData.arrow_damage_multiplier", "onlyKeys": ["bow", "crossbow"]},
      "charge_speed": {"same": "GearData.charge_speed", "onlyKeys": ["bow", "crossbow"]},
      "accepts_banners": {"type": "bool", "defaultLabel": "the set's", "onlyKeys": ["shield"], "label": "Accepts banners"},
      "held_effects": {"same": "GearData.held_effects"}
    }
  },
  "EffectData": {
    "java": "GearData.EffectData",
    "fields": {
      "effect": {"type": "string", "format": "effect", "required": true, "example": "minecraft:strength", "label": "Effect"},
      "amplifier": {"type": "int", "min": 0, "max": 255, "default": 0, "level": true, "label": "Amplifier",
        "help": "The level minus 1: 0 is level I."}
    }
  },
  "SetBonusData": {
    "java": "GearData.SetBonusData",
    "fields": {
      "required_pieces": {"type": "int", "min": 1, "max": 4, "severity": "warning", "label": "Pieces needed"},
      "effects": {"type": "list", "of": {"type": "object", "struct": "EffectData"}, "label": "Effects"}
    }
  },
  "Armor3DData": {
    "java": "GearData.Armor3DData",
    "fields": {
      "model": {"type": "string", "format": "file", "required": true, "severity": "warning", "example": "models/my_armor.geo.json", "label": "Model",
        "help": "The .geo.json exported from Blockbench, with its full path."},
      "texture": {"type": "string", "format": "file", "required": true, "severity": "warning", "example": "textures/my_armor_3d.png", "label": "Model texture"},
      "animation": {"type": "string", "format": "file", "example": "models/my_armor.animation.json", "label": "Animation",
        "help": "Without it the model does not move."}
    }
  },
  "ConditionalResistance": {
    "java": "GearData.ConditionalResistance",
    "fields": {
      "attacker": {"type": "string", "format": "entity", "severity": "warning", "example": "minecraft:blaze", "label": "Attacker"},
      "damage": {"type": "string", "format": "ingredient", "severity": "warning", "example": "#minecraft:is_fire", "label": "Damage type"},
      "amount": {"type": "float", "min": 0, "max": 1, "severity": "warning", "label": "Reduction per piece"}
    }
  },
  "RecipeData": {
    "java": "RecipeData",
    "variants": {
      "by": "type",
      "shaped": ["type", "pattern", "key", "result_count"],
      "shapeless": ["type", "ingredients", "result_count"],
      "smelting": ["type", "ingredient", "experience", "cooking_time"],
      "blasting": ["type", "ingredient", "experience", "cooking_time"],
      "smoking": ["type", "ingredient", "experience", "cooking_time"],
      "campfire_cooking": ["type", "ingredient", "experience", "cooking_time"],
      "stonecutting": ["type", "ingredient", "result_count"],
      "smithing_transform": ["type", "template", "base", "addition"],
      "passthrough": ["type", "requires", "json"]
    },
    "starter": {"type": "shaped", "pattern": ["###"], "key": {"#": "minecraft:diamond"}},
    "fields": {
      "type": {"type": "enum", "enum": "recipe", "required": true, "label": "Recipe type"},
      "pattern": {"type": "pattern", "required": true, "label": "Pattern",
        "help": "One character per ingredient, up to 3 rows of 3. A space is an empty slot, and all rows are the same length."},
      "key": {"type": "map", "keyFormat": "symbol", "keyExample": "#", "of": {"type": "string", "format": "ingredient", "required": true, "example": "minecraft:diamond"}, "required": true, "label": "What each character is",
        "help": "An item, or a tag with #: #minecraft:planks takes any planks."},
      "ingredients": {"type": "list", "of": {"type": "string", "format": "ingredient", "required": true, "example": "minecraft:diamond"}, "required": true, "label": "Ingredients",
        "help": "Up to 9 items, or tags with #."},
      "ingredient": {"type": "string", "format": "ingredient", "required": true, "example": "minecraft:iron_ore", "label": "Ingredient"},
      "experience": {"type": "float", "default": 0.1, "label": "Experience"},
      "cooking_time": {"type": "float", "unit": "s", "default": -1, "defaultLabel": "the oven's: 10, 5, 5 or 30 s", "label": "Cooking time",
        "help": "In seconds, not ticks: vanilla's 200 is 10 here."},
      "template": {"type": "string", "format": "ingredient", "required": true, "example": "minecraft:netherite_upgrade_smithing_template", "label": "Template"},
      "base": {"type": "string", "format": "ingredient", "required": true, "example": "minecraft:diamond_sword", "label": "Item to upgrade"},
      "addition": {"type": "string", "format": "ingredient", "required": true, "example": "minecraft:netherite_ingot", "label": "Material"},
      "json": {"type": "json", "required": true, "label": "The other mod's recipe",
        "help": "Copied as it is, result included. Write it as that mod documents it."},
      "requires": {"type": "list", "of": {"type": "string", "format": "modid", "required": true, "example": "create"}, "label": "Extra mods needed",
        "help": "Only if the recipe uses more mods than the one of its type."},
      "result_count": {"type": "int", "min": 1, "max": 64, "severity": "warning", "default": 1, "label": "Amount made"}
    }
  },
  "ItemData": {
    "java": "ItemData",
    "fields": {
      "id": {"same": "GearData.id"},
      "type": {"same": "GearData.type"},
      "names": {"same": "GearData.names"},
      "tags": {"type": "list", "of": {"type": "string", "format": "tag", "required": true, "example": "c:gems/ruby"}, "group": "basic", "label": "Tags",
        "help": "Without #. Recipes that ask for that tag accept this."},
      "fire_resistant": {"same": "GearData.fire_resistant"},
      "texture": {"type": "object", "struct": "TextureData", "group": "look", "label": "Textures"},
      "recipe": {"same": "GearData.recipe"},
      "accessory_slots": {"type": "list", "of": {"type": "object", "struct": "AccessorySlotEntry", "shorthand": "slot"}, "group": "behavior", "label": "Accessory slots",
        "help": "Where it can be worn, with Curios, Trinkets or Accessories. curio is any slot."},
      "inventory_effects": {"type": "list", "of": {"type": "object", "struct": "EffectData"}, "group": "effects", "label": "Effects while carried or worn"},
      "worn_effects": {"type": "list", "of": {"type": "object", "struct": "EffectData"}, "group": "effects", "label": "Effects only while worn"},
      "max_stack_size": {"type": "int", "min": 1, "max": 99, "severity": "warning", "defaultLabel": "64, or 1 with slots or effects", "group": "stats", "label": "Stack size"},
      "nutrition": {"type": "int", "default": 0, "group": "stats", "label": "Hunger restored",
        "help": "Two points are one drumstick. Bread 5, steak 8, apple 4."},
      "saturation": {"type": "float", "default": 0.6, "group": "stats", "label": "Saturation",
        "help": "Apple 0.3, bread 0.6, steak 0.8, golden apple 1.2."},
      "always_edible": {"type": "bool", "default": false, "group": "behavior", "label": "Can be eaten when full"},
      "fast_food": {"type": "bool", "default": false, "group": "behavior", "label": "Eaten fast, like dried kelp"},
      "eat_duration": {"type": "float", "unit": "s", "default": -1, "defaultLabel": "1.6 s, or 0.8 s if eaten fast", "group": "behavior", "label": "Time to eat",
        "help": "In seconds. 0 is instant."},
      "on_eat_effects": {"type": "list", "of": {"type": "object", "struct": "FoodEffectData"}, "group": "effects", "label": "Effects when eaten"},
      "mob_drops": {"type": "list", "oneOrMany": true, "of": {"type": "object", "struct": "MobDropsData"}, "group": "drops", "label": "Dropped by mobs",
        "help": "With several entries, each mob uses the one that names it most exactly."}
    }
  },
  "FoodEffectData": {
    "java": "ItemData.FoodEffectData",
    "fields": {
      "effect": {"same": "EffectData.effect"},
      "amplifier": {"same": "EffectData.amplifier"},
      "duration": {"type": "float", "unit": "s", "default": 5, "label": "Duration", "help": "In seconds."},
      "probability": {"type": "float", "min": 0, "max": 1, "severity": "warning", "default": 1, "label": "Chance", "help": "0 to 1; 1 is always."}
    }
  },
  "MobDropsData": {
    "java": "ItemData.MobDropsData",
    "starter": {"entities": ["minecraft:zombie"], "chance": 0.05, "min": 1, "max": 1, "requires_player_kill": true},
    "fields": {
      "entities": {"type": "list", "of": {"type": "string", "format": "entity", "severity": "warning", "required": true, "example": "minecraft:zombie"}, "label": "Mobs",
        "help": "A mob, a #tag (#minecraft:undead), a whole mod (mekanism:*) or all. Without any, nothing drops."},
      "chance": {"type": "float", "min": 0, "max": 1, "default": 0.05, "label": "Chance", "help": "0 to 1: 0.05 is 5%."},
      "min": {"type": "int", "min": 0, "default": 1, "label": "Minimum amount"},
      "max": {"type": "int", "min": 0, "default": 1, "label": "Maximum amount"},
      "requires_player_kill": {"type": "bool", "defaultLabel": "no, with a warning in the log", "label": "Only if a player was involved",
        "help": "Yes keeps automatic farms from producing it."},
      "looting_mode": {"type": "enum", "enum": "looting", "severity": "warning", "default": "count", "label": "Looting"},
      "looting_chance_bonus": {"type": "float", "default": 0.01, "label": "Chance added per Looting level", "help": "Only with looting_mode chance."}
    }
  },
  "AccessorySlotEntry": {
    "java": "AccessorySlotEntry",
    "fields": {
      "slot": {"type": "string", "format": "slot", "required": true, "example": "ring", "label": "Slot"},
      "size": {"type": "int", "min": 1, "advanced": true, "label": "How many the player has",
        "help": "A minimum: it never removes slots another mod gives."},
      "names": {"type": "names", "advanced": true, "label": "Slot name", "help": "Only for a slot your pack invents."},
      "icon": {"type": "string", "format": "texture", "severity": "warning", "advanced": true, "label": "Slot icon", "help": "Only for a slot your pack invents."}
    }
  },
  "BlockData": {
    "java": "BlockData",
    "fields": {
      "id": {"same": "GearData.id"},
      "type": {"same": "GearData.type"},
      "names": {"same": "GearData.names"},
      "light_level": {"type": "int", "min": 0, "max": 15, "severity": "warning", "default": 0, "group": "behavior", "label": "Light", "help": "0 to 15. Torch 14, glowstone 15."},
      "destroy_time": {"type": "float", "default": 3, "group": "stats", "label": "Hardness",
        "help": "Not seconds. Dirt 0.5, stone 1.5, ores 3, obsidian 50, -1 unbreakable."},
      "explosion_resistance": {"type": "float", "default": 3, "group": "stats", "label": "Explosion resistance", "help": "Stone 6, obsidian 1200."},
      "sound": {"type": "enum", "enum": "sound", "severity": "warning", "default": "stone", "group": "behavior", "label": "Sound"},
      "directional": {"type": "bool", "default": false, "group": "behavior", "label": "Faces the player when placed", "help": "Like a furnace. Its front is the north texture."},
      "gravity": {"type": "bool", "default": false, "group": "behavior", "label": "Falls like sand", "help": "Not together with directional."},
      "map_color": {"type": "enum", "enum": "map_color", "severity": "warning", "default": "stone", "group": "behavior", "label": "Color on maps"},
      "required_tool": {"type": "enum", "enum": "tool", "severity": "warning", "default": "none", "group": "stats", "label": "Tool", "help": "The one that breaks it faster. The mining level decides whether it drops."},
      "harvest_level": {"type": "int", "default": 0, "group": "stats", "label": "Mining level to drop",
        "choices": {"0": "0 — drops with anything", "1": "1 — stone", "2": "2 — iron", "3": "3 — diamond", "4": "4 — same as diamond"}},
      "tags": {"same": "ItemData.tags"},
      "fire_resistant": {"same": "GearData.fire_resistant"},
      "texture": {"type": "object", "struct": "BlockTextureData", "group": "look", "label": "Textures"},
      "recipe": {"same": "GearData.recipe"}
    }
  },
  "BlockTextureData": {
    "java": "BlockData.BlockTextureData", "extends": "TextureData",
    "ignored": {"faces": "Removed in 1.1.0: move its keys into refs."},
    "fields": {}
  },
  "ContainerContentData": {
    "java": "ContainerContentData", "extends": "BlockData",
    "ignored": {"directional": "Each kind of container already decides how it is placed.", "gravity": "Containers do not fall."},
    "fields": {
      "container": {"type": "object", "struct": "ContainerData", "required": true, "group": "stats", "label": "Storage"},
      "destroy_time": {"same": "BlockData.destroy_time", "defaultLabel": "2.5, or 2 for a shulker", "notFor": {"field": "container.type", "values": ["backpack"]}},
      "explosion_resistance": {"same": "BlockData.explosion_resistance", "defaultLabel": "2.5, or 2 for a shulker", "notFor": {"field": "container.type", "values": ["backpack"]}},
      "required_tool": {"same": "BlockData.required_tool", "defaultLabel": "axe, or pickaxe for a shulker", "notFor": {"field": "container.type", "values": ["backpack"]}},
      "harvest_level": {"same": "BlockData.harvest_level", "notFor": {"field": "container.type", "values": ["backpack"]}},
      "light_level": {"same": "BlockData.light_level", "notFor": {"field": "container.type", "values": ["backpack"]}},
      "sound": {"same": "BlockData.sound", "notFor": {"field": "container.type", "values": ["backpack"]}},
      "map_color": {"same": "BlockData.map_color", "notFor": {"field": "container.type", "values": ["backpack"]}}
    }
  },
  "ContainerData": {
    "java": "ContainerData",
    "fields": {
      "type": {"type": "enum", "enum": "container", "required": true, "label": "Kind"},
      "slots": {"type": "int", "min": 1, "required": true, "label": "Slots", "help": "A chest has 27 and a double one 54. Above 128, moving many at once can disconnect the player."},
      "columns": {"type": "int", "min": 1, "severity": "warning", "defaultLabel": "automatic", "label": "Slots per row"},
      "max_columns": {"type": "int", "min": 1, "severity": "warning", "default": 12, "label": "Widest automatic row", "help": "Ignored if you set the slots per row."},
      "keeps_contents": {"type": "bool", "defaultLabel": "yes for shulkers and backpacks", "label": "Keeps its contents when broken"},
      "openable_when_obstructed": {"type": "bool", "defaultLabel": "no for chests and shulkers", "notFor": {"field": "container.type", "values": ["backpack"]}, "label": "Opens with a block in the way"},
      "accessory_slots": {"same": "ItemData.accessory_slots", "onlyFor": {"field": "container.type", "values": ["backpack"]}}
    }
  },
  "FluidData": {
    "java": "FluidData",
    "fields": {
      "id": {"same": "GearData.id"},
      "type": {"same": "GearData.type"},
      "names": {"same": "GearData.names"},
      "bucket_names": {"type": "names", "group": "basic", "label": "Bucket name", "help": "{fluid_name} is replaced with the fluid's name."},
      "light_level": {"same": "BlockData.light_level"},
      "fire_resistant": {"same": "GearData.fire_resistant", "label": "Bucket survives fire and lava"},
      "tags": {"same": "ItemData.tags"},
      "allow_tint": {"type": "bool", "default": false, "group": "look", "label": "Apply the tint", "help": "Without this the color is ignored."},
      "color": {"type": "color", "severity": "warning", "example": "0xFF3F76E4", "group": "look", "label": "Tint", "help": "0xAARRGGBB, 0xRRGGBB or #RRGGBB. It multiplies the texture, so it can only darken it."},
      "texture": {"type": "object", "struct": "TextureData", "group": "look", "label": "Textures", "help": "Give both still and flowing, or neither: then it looks like water."},
      "flow_delay": {"type": "float", "unit": "s", "default": 0.25, "group": "behavior", "label": "Time between steps as it spreads", "help": "In seconds. Water 0.25, lava 1.5."},
      "spread_distance": {"type": "int", "min": 2, "max": 32, "severity": "warning", "default": 8, "group": "behavior", "label": "Reach in blocks", "help": "Counting the source. Water 8, lava 4."},
      "infinite_source": {"type": "bool", "default": false, "group": "behavior", "label": "Infinite source, like water"},
      "behavior": {"type": "enum", "enum": "fluid_behavior", "severity": "warning", "default": "water", "group": "behavior", "label": "Behaves like", "help": "Sets the values below. Change only the ones you want different."},
      "movement": {"type": "enum", "enum": "fluid_movement", "severity": "warning", "defaultLabel": "the behavior's", "group": "behavior", "label": "Movement inside"},
      "can_drown": {"type": "bool", "defaultLabel": "the behavior's", "group": "behavior", "label": "You can drown in it"},
      "pushes_entities": {"type": "bool", "defaultLabel": "yes", "group": "behavior", "label": "The current pushes"},
      "extinguishes_fire": {"type": "bool", "defaultLabel": "the behavior's", "group": "behavior", "label": "Puts out fire on entities"},
      "burns_entities": {"type": "bool", "defaultLabel": "the behavior's", "group": "behavior", "label": "Sets entities on fire", "help": "It also destroys items dropped in it, like lava."},
      "burn_duration": {"type": "float", "unit": "s", "default": 5, "group": "behavior", "label": "Burning time", "help": "In seconds. Only if it sets entities on fire."},
      "fall_damage": {"type": "fall", "enum": "fall_damage", "severity": "warning", "defaultLabel": "the behavior's", "group": "behavior", "label": "Falling into it", "help": "water, lava, none, or how many blocks deep it must be to cancel a fall."},
      "contact_effects": {"type": "list", "of": {"type": "object", "struct": "ContactEffectData"}, "group": "effects", "label": "Effects while inside"},
      "contact_effect_interval": {"type": "float", "unit": "s", "default": 1, "group": "effects", "label": "Time between applications", "help": "In seconds. Give the effects about 2 more."}
    }
  },
  "ContactEffectData": {
    "java": "FluidData.ContactEffectData",
    "fields": {
      "effect": {"same": "EffectData.effect"},
      "amplifier": {"same": "EffectData.amplifier"},
      "duration": {"type": "float", "unit": "s", "default": 3, "label": "Duration", "help": "In seconds."}
    }
  },
  "RecipePatchData": {
    "java": "RecipePatchData",
    "fields": {
      "type": {"same": "GearData.type"},
      "comment": {"type": "string", "group": "basic", "label": "Note", "help": "For whoever reads the file. The mod ignores it."},
      "add": {"type": "map", "keyFormat": "item", "keyExample": "minecraft:saddle", "of": {"type": "list", "oneOrMany": true, "of": {"type": "object", "struct": "RecipeData"}}, "group": "recipes", "label": "New recipes", "help": "The key is the item they make."},
      "remove": {"type": "list", "of": {"type": "string", "format": "item", "required": true, "example": "minecraft:gold_ingot_from_nuggets"}, "group": "recipes", "label": "Remove by recipe id", "help": "/customgear recipes <item> lists the ids."},
      "remove_output": {"type": "list", "of": {"type": "string", "format": "item", "required": true, "example": "minecraft:golden_apple"}, "group": "recipes", "label": "Remove every recipe that makes"},
      "recipe_types": {"type": "list", "of": {"type": "string", "format": "item", "required": true, "example": "minecraft:crafting"}, "group": "recipes", "label": "…but only of these types", "help": "Limits only the field above. Empty is every type."},
      "replace": {"type": "map", "keyFormat": "item", "keyExample": "minecraft:hopper", "of": {"type": "object", "struct": "Replacement"}, "group": "recipes", "label": "Replace recipes", "help": "The key is the id of the recipe that changes."}
    }
  },
  "Replacement": {
    "java": "RecipePatchData.Replacement", "extends": "RecipeData",
    "fields": {
      "result": {"type": "string", "format": "item", "example": "minecraft:hopper", "defaultLabel": "the same item as before", "allVariantsBut": ["passthrough"], "label": "Item made"}
    }
  },
  "TagPatchData": {
    "java": "TagPatchData",
    "fields": {
      "type": {"same": "GearData.type"},
      "comment": {"same": "RecipePatchData.comment"},
      "registry": {"type": "string", "format": "registry", "suggest": "registry", "required": true, "group": "basic", "example": "item", "label": "What it groups", "help": "item, block, fluid, entity_type, damage_type…"},
      "tag": {"type": "string", "format": "tag", "required": true, "group": "basic", "example": "customgear:my_tag", "label": "Tag", "help": "Without #."},
      "values": {"type": "list", "of": {"type": "string", "format": "ingredient", "required": true, "example": "minecraft:diamond"}, "group": "basic", "label": "Add to the tag"},
      "remove": {"type": "list", "of": {"type": "string", "format": "ingredient", "required": true, "example": "minecraft:diamond"}, "group": "basic", "label": "Take out of the tag"}
    }
  }
}
};
