// Every content type and field the editor knows. The forms and most of the
// checks are built from here, so a new field in the mod only needs an entry in
// this file and its texts in app/locales/.
//
// What follows "export default" is plain JSON (double quotes, no comments, no
// trailing commas): tools/CheckEditorSchema.java parses it and compares it with
// the mod's classes. The keys are explained in README.md.

export default {
"groups": ["basic", "stats", "behavior", "effects", "resist", "look", "drops", "recipes"],
"families": ["gear", "items", "world", "patches"],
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
"suggestions": {
  "language": ["en_us", "es_mx", "es_es", "pt_br", "fr_fr", "de_de", "it_it", "ja_jp", "ko_kr", "zh_cn", "ru_ru", "pl_pl"],
  "slot": ["ring", "necklace", "back", "belt", "charm", "head", "face", "body", "hands", "bracelet", "anklet", "feet", "curio"]
},
"keySets": {
  "armor":   ["helmet", "chestplate", "leggings", "boots"],
  "tools":   ["pickaxe", "axe", "shovel", "hoe"],
  "weapons": ["sword", "bow", "crossbow", "shield"],
  "layers":  ["layer_1", "layer_2"]
},
"types": {
  "armor_set": {
    "struct": "GearData", "family": "gear", "keys": "armor",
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
    "fields": ["id", "type", "names", "max_stack_size", "tags", "fire_resistant", "accessory_slots", "inventory_effects", "worn_effects", "mob_drops", "texture", "recipe"],
    "textures": ["item"],
    "starter": {
      "id": "my_item", "type": "item", "names": {"en_us": "My Item"},
      "texture": {"refs": {"item": "minecraft:item/emerald"}}
    }
  },
  "food": {
    "struct": "ItemData", "family": "items",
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
    "fields": ["type", "comment", "registry", "tag", "values", "remove"],
    "starter": {"type": "tag_patch", "registry": "item", "tag": "customgear:my_tag", "values": ["minecraft:diamond"]}
  },
  "recipe_patch": {
    "struct": "RecipePatchData", "family": "patches",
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
      "id": {"type": "string", "format": "contentId", "group": "basic", "required": true},
      "type": {"type": "string", "group": "basic", "fixed": true},
      "names": {"type": "names", "group": "basic"},
      "piece_names": {"type": "keyedNames", "keys": "armor", "group": "basic"},
      "tool_names": {"type": "keyedNames", "keys": "tools", "group": "basic"},
      "weapon_names": {"type": "keyedNames", "keys": "weapons", "group": "basic"},
      "durability": {"type": "int", "min": 0, "group": "stats"},
      "enchantable": {"type": "bool", "default": false, "group": "stats"},
      "enchantability": {"type": "int", "group": "stats"},
      "repair_material": {"type": "string", "format": "ingredient", "severity": "warning", "group": "stats", "example": "minecraft:diamond"},
      "texture": {"type": "object", "struct": "GearTextureData", "group": "look"},
      "pieces": {"type": "keyed", "keys": "armor", "of": {"type": "object", "struct": "PieceData"}, "group": "stats"},
      "piece_effects": {"type": "keyed", "keys": "armor", "of": {"type": "list", "of": {"type": "object", "struct": "EffectData"}}, "group": "effects"},
      "set_bonus": {"type": "object", "struct": "SetBonusData", "optional": true, "group": "effects"},
      "attack_damage": {"type": "float", "min": 0, "group": "stats"},
      "attack_damage_bonus": {"type": "float", "group": "stats"},
      "attack_speed": {"type": "float", "group": "stats"},
      "mining_speed": {"type": "float", "group": "stats"},
      "harvest_level": {"type": "int", "group": "stats",
        "choices": [0, 1, 2, 3, 4]},
      "held_effects": {"type": "list", "of": {"type": "object", "struct": "EffectData"}, "group": "effects"},
      "till_radius": {"type": "int", "min": 0, "group": "stats"},
      "tools": {"type": "keyed", "keys": "tools", "of": {"type": "object", "struct": "ToolData"}, "group": "stats"},
      "weapons": {"type": "keyed", "keys": "weapons", "of": {"type": "object", "struct": "WeaponData"}, "group": "stats"},
      "damage_multiplier": {"type": "float", "min": 0, "default": 1, "group": "stats"},
      "arrow_damage": {"type": "float", "min": 0, "group": "stats"},
      "arrow_damage_bonus": {"type": "float", "group": "stats"},
      "arrow_damage_multiplier": {"type": "float", "min": 0, "default": 1, "group": "stats"},
      "charge_speed": {"type": "float", "min": 0, "default": 1, "group": "stats"},
      "recipes": {"type": "keyed", "keysOfType": true, "of": {"type": "list", "oneOrMany": true, "of": {"type": "object", "struct": "RecipeData"}}, "group": "recipes"},
      "recipe": {"type": "list", "oneOrMany": true, "of": {"type": "object", "struct": "RecipeData"}, "group": "recipes"},
      "fire_resistant": {"type": "bool", "default": false, "group": "behavior"},
      "trimmable": {"type": "bool", "default": false, "group": "behavior"},
      "accepts_banners": {"type": "bool", "default": false, "group": "behavior"},
      "damage_resistances": {"type": "map", "keyFormat": "ingredient", "keyIds": "damage_type", "keyExample": "#minecraft:is_fire", "of": {"type": "float", "min": 0, "max": 1, "severity": "warning"}, "group": "resist"},
      "attacker_resistances": {"type": "map", "keyFormat": "entity", "keyExample": "minecraft:zombie", "of": {"type": "float", "min": 0, "max": 1, "severity": "warning"}, "group": "resist"},
      "show_player_resistances": {"type": "bool", "default": false, "group": "resist"},
      "conditional_resistances": {"type": "list", "of": {"type": "object", "struct": "ConditionalResistance"}, "group": "resist"}
    }
  },
  "GearTextureData": {
    "java": "GearData.GearTextureData", "extends": "TextureData",
    "fields": {
      "armor_layers": {"type": "keyed", "keys": "layers", "inline": true, "of": {"type": "string", "format": "layer"}, "onlyTypes": ["armor_set"]},
      "armor_3d": {"type": "object", "struct": "Armor3DData", "optional": true, "onlyTypes": ["armor_set"]}
    }
  },
  "TextureData": {
    "java": "TextureData",
    "fields": {
      "refs": {"type": "refs"}
    }
  },
  "PieceData": {
    "java": "GearData.PieceData",
    "fields": {
      "durability": {"type": "int", "min": 0},
      "defense": {"type": "int", "min": 0},
      "toughness": {"type": "float", "min": 0},
      "knockback_resistance": {"type": "float", "min": 0, "max": 1},
      "inherit_set_resistances": {"type": "bool", "default": true, "advanced": true},
      "damage_resistances": {"same": "GearData.damage_resistances", "advanced": true},
      "attacker_resistances": {"same": "GearData.attacker_resistances", "advanced": true},
      "conditional_resistances": {"same": "GearData.conditional_resistances", "advanced": true}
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
      "accepts_banners": {"type": "bool", "onlyKeys": ["shield"]},
      "held_effects": {"same": "GearData.held_effects"}
    }
  },
  "EffectData": {
    "java": "GearData.EffectData",
    "fields": {
      "effect": {"type": "string", "format": "effect", "required": true, "example": "minecraft:strength"},
      "amplifier": {"type": "int", "min": 0, "max": 255, "default": 0, "level": true}
    }
  },
  "SetBonusData": {
    "java": "GearData.SetBonusData",
    "fields": {
      "required_pieces": {"type": "int", "min": 1, "max": 4, "severity": "warning"},
      "effects": {"type": "list", "of": {"type": "object", "struct": "EffectData"}}
    }
  },
  "Armor3DData": {
    "java": "GearData.Armor3DData",
    "fields": {
      "model": {"type": "string", "format": "file", "required": true, "severity": "warning", "example": "models/my_armor.geo.json"},
      "texture": {"type": "string", "format": "file", "required": true, "severity": "warning", "example": "textures/my_armor_3d.png"},
      "animation": {"type": "string", "format": "file", "example": "models/my_armor.animation.json"}
    }
  },
  "ConditionalResistance": {
    "java": "GearData.ConditionalResistance",
    "fields": {
      "attacker": {"type": "string", "format": "entity", "severity": "warning", "example": "minecraft:blaze"},
      "damage": {"type": "string", "format": "ingredient", "ids": "damage_type", "severity": "warning", "example": "#minecraft:is_fire"},
      "amount": {"type": "float", "min": 0, "max": 1, "severity": "warning"}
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
      "type": {"type": "enum", "enum": "recipe", "required": true},
      "pattern": {"type": "pattern", "required": true},
      "key": {"type": "map", "keyFormat": "symbol", "keyExample": "#", "of": {"type": "string", "format": "ingredient", "required": true, "example": "minecraft:diamond"}, "required": true},
      "ingredients": {"type": "list", "of": {"type": "string", "format": "ingredient", "required": true, "example": "minecraft:diamond"}, "required": true},
      "ingredient": {"type": "string", "format": "ingredient", "required": true, "example": "minecraft:iron_ore"},
      "experience": {"type": "float", "default": 0.1},
      "cooking_time": {"type": "float", "unit": "s", "default": -1},
      "template": {"type": "string", "format": "ingredient", "required": true, "example": "minecraft:netherite_upgrade_smithing_template"},
      "base": {"type": "string", "format": "ingredient", "required": true, "example": "minecraft:diamond_sword"},
      "addition": {"type": "string", "format": "ingredient", "required": true, "example": "minecraft:netherite_ingot"},
      "json": {"type": "json", "required": true},
      "requires": {"type": "list", "of": {"type": "string", "format": "modid", "required": true, "example": "create"}},
      "result_count": {"type": "int", "min": 1, "max": 64, "severity": "warning", "default": 1}
    }
  },
  "ItemData": {
    "java": "ItemData",
    "fields": {
      "id": {"same": "GearData.id"},
      "type": {"same": "GearData.type"},
      "names": {"same": "GearData.names"},
      "tags": {"type": "list", "of": {"type": "string", "format": "tag", "required": true, "example": "c:gems/ruby"}, "group": "basic"},
      "fire_resistant": {"same": "GearData.fire_resistant"},
      "texture": {"type": "object", "struct": "TextureData", "group": "look"},
      "recipe": {"same": "GearData.recipe"},
      "accessory_slots": {"type": "list", "of": {"type": "object", "struct": "AccessorySlotEntry", "shorthand": "slot"}, "group": "behavior"},
      "inventory_effects": {"type": "list", "of": {"type": "object", "struct": "EffectData"}, "group": "effects"},
      "worn_effects": {"type": "list", "of": {"type": "object", "struct": "EffectData"}, "group": "effects"},
      "max_stack_size": {"type": "int", "min": 1, "max": 99, "severity": "warning", "group": "stats"},
      "nutrition": {"type": "int", "default": 0, "group": "stats"},
      "saturation": {"type": "float", "default": 0.6, "group": "stats"},
      "always_edible": {"type": "bool", "default": false, "group": "behavior"},
      "fast_food": {"type": "bool", "default": false, "group": "behavior"},
      "eat_duration": {"type": "float", "unit": "s", "default": -1, "group": "behavior"},
      "on_eat_effects": {"type": "list", "of": {"type": "object", "struct": "FoodEffectData"}, "group": "effects"},
      "mob_drops": {"type": "list", "oneOrMany": true, "of": {"type": "object", "struct": "MobDropsData"}, "group": "drops"}
    }
  },
  "FoodEffectData": {
    "java": "ItemData.FoodEffectData",
    "fields": {
      "effect": {"same": "EffectData.effect"},
      "amplifier": {"same": "EffectData.amplifier"},
      "duration": {"type": "float", "unit": "s", "default": 5},
      "probability": {"type": "float", "min": 0, "max": 1, "severity": "warning", "default": 1}
    }
  },
  "MobDropsData": {
    "java": "ItemData.MobDropsData",
    "starter": {"entities": ["minecraft:zombie"], "chance": 0.05, "min": 1, "max": 1, "requires_player_kill": true},
    "fields": {
      "entities": {"type": "list", "of": {"type": "string", "format": "entity", "severity": "warning", "required": true, "example": "minecraft:zombie"}},
      "chance": {"type": "float", "min": 0, "max": 1, "default": 0.05},
      "min": {"type": "int", "min": 0, "default": 1},
      "max": {"type": "int", "min": 0, "default": 1},
      "requires_player_kill": {"type": "bool"},
      "looting_mode": {"type": "enum", "enum": "looting", "severity": "warning", "default": "count"},
      "looting_chance_bonus": {"type": "float", "default": 0.01}
    }
  },
  "AccessorySlotEntry": {
    "java": "AccessorySlotEntry",
    "fields": {
      "slot": {"type": "string", "format": "slot", "required": true, "example": "ring"},
      "size": {"type": "int", "min": 1, "advanced": true},
      "names": {"type": "names", "advanced": true},
      "icon": {"type": "string", "format": "texture", "severity": "warning", "advanced": true}
    }
  },
  "BlockData": {
    "java": "BlockData",
    "fields": {
      "id": {"same": "GearData.id"},
      "type": {"same": "GearData.type"},
      "names": {"same": "GearData.names"},
      "light_level": {"type": "int", "min": 0, "max": 15, "severity": "warning", "default": 0, "group": "behavior"},
      "destroy_time": {"type": "float", "default": 3, "group": "stats"},
      "explosion_resistance": {"type": "float", "default": 3, "group": "stats"},
      "sound": {"type": "enum", "enum": "sound", "severity": "warning", "default": "stone", "group": "behavior"},
      "directional": {"type": "bool", "default": false, "group": "behavior"},
      "gravity": {"type": "bool", "default": false, "group": "behavior"},
      "map_color": {"type": "enum", "enum": "map_color", "severity": "warning", "default": "stone", "group": "behavior"},
      "required_tool": {"type": "enum", "enum": "tool", "severity": "warning", "default": "none", "group": "stats"},
      "harvest_level": {"type": "int", "default": 0, "group": "stats",
        "choices": [0, 1, 2, 3, 4]},
      "tags": {"same": "ItemData.tags"},
      "fire_resistant": {"same": "GearData.fire_resistant"},
      "texture": {"type": "object", "struct": "BlockTextureData", "group": "look"},
      "recipe": {"same": "GearData.recipe"}
    }
  },
  "BlockTextureData": {
    "java": "BlockData.BlockTextureData", "extends": "TextureData",
    "ignored": ["faces"],
    "fields": {}
  },
  "ContainerContentData": {
    "java": "ContainerContentData", "extends": "BlockData",
    "ignored": ["directional", "gravity"],
    "fields": {
      "container": {"type": "object", "struct": "ContainerData", "required": true, "group": "stats"},
      "destroy_time": {"same": "BlockData.destroy_time", "notFor": {"field": "container.type", "values": ["backpack"]}},
      "explosion_resistance": {"same": "BlockData.explosion_resistance", "notFor": {"field": "container.type", "values": ["backpack"]}},
      "required_tool": {"same": "BlockData.required_tool", "notFor": {"field": "container.type", "values": ["backpack"]}},
      "harvest_level": {"same": "BlockData.harvest_level", "notFor": {"field": "container.type", "values": ["backpack"]}},
      "light_level": {"same": "BlockData.light_level", "notFor": {"field": "container.type", "values": ["backpack"]}},
      "sound": {"same": "BlockData.sound", "notFor": {"field": "container.type", "values": ["backpack"]}},
      "map_color": {"same": "BlockData.map_color", "notFor": {"field": "container.type", "values": ["backpack"]}}
    }
  },
  "ContainerData": {
    "java": "ContainerData",
    "fields": {
      "type": {"type": "enum", "enum": "container", "required": true},
      "slots": {"type": "int", "min": 1, "required": true},
      "columns": {"type": "int", "min": 1, "severity": "warning"},
      "max_columns": {"type": "int", "min": 1, "severity": "warning", "default": 12},
      "keeps_contents": {"type": "bool"},
      "openable_when_obstructed": {"type": "bool", "notFor": {"field": "container.type", "values": ["backpack"]}},
      "accessory_slots": {"same": "ItemData.accessory_slots", "onlyFor": {"field": "container.type", "values": ["backpack"]}}
    }
  },
  "FluidData": {
    "java": "FluidData",
    "fields": {
      "id": {"same": "GearData.id"},
      "type": {"same": "GearData.type"},
      "names": {"same": "GearData.names"},
      "bucket_names": {"type": "names", "group": "basic"},
      "light_level": {"same": "BlockData.light_level"},
      "fire_resistant": {"same": "GearData.fire_resistant"},
      "tags": {"same": "ItemData.tags"},
      "allow_tint": {"type": "bool", "default": false, "group": "look"},
      "color": {"type": "color", "severity": "warning", "example": "0xFF3F76E4", "group": "look"},
      "texture": {"type": "object", "struct": "TextureData", "group": "look"},
      "flow_delay": {"type": "float", "unit": "s", "default": 0.25, "group": "behavior"},
      "spread_distance": {"type": "int", "min": 2, "max": 32, "severity": "warning", "default": 8, "group": "behavior"},
      "infinite_source": {"type": "bool", "default": false, "group": "behavior"},
      "behavior": {"type": "enum", "enum": "fluid_behavior", "severity": "warning", "default": "water", "group": "behavior"},
      "movement": {"type": "enum", "enum": "fluid_movement", "severity": "warning", "group": "behavior"},
      "can_drown": {"type": "bool", "group": "behavior"},
      "pushes_entities": {"type": "bool", "group": "behavior"},
      "extinguishes_fire": {"type": "bool", "group": "behavior"},
      "burns_entities": {"type": "bool", "group": "behavior"},
      "burn_duration": {"type": "float", "unit": "s", "default": 5, "group": "behavior"},
      "fall_damage": {"type": "fall", "enum": "fall_damage", "severity": "warning", "group": "behavior"},
      "contact_effects": {"type": "list", "of": {"type": "object", "struct": "ContactEffectData"}, "group": "effects"},
      "contact_effect_interval": {"type": "float", "unit": "s", "default": 1, "group": "effects"}
    }
  },
  "ContactEffectData": {
    "java": "FluidData.ContactEffectData",
    "fields": {
      "effect": {"same": "EffectData.effect"},
      "amplifier": {"same": "EffectData.amplifier"},
      "duration": {"type": "float", "unit": "s", "default": 3}
    }
  },
  "RecipePatchData": {
    "java": "RecipePatchData",
    "fields": {
      "type": {"same": "GearData.type"},
      "comment": {"type": "string", "group": "basic"},
      "add": {"type": "map", "keyFormat": "item", "keyExample": "minecraft:saddle", "of": {"type": "list", "oneOrMany": true, "of": {"type": "object", "struct": "RecipeData"}}, "group": "recipes"},
      "remove": {"type": "list", "of": {"type": "string", "format": "item", "ids": "recipe", "required": true, "example": "minecraft:gold_ingot_from_nuggets"}, "group": "recipes"},
      "remove_output": {"type": "list", "of": {"type": "string", "format": "item", "required": true, "example": "minecraft:golden_apple"}, "group": "recipes"},
      "recipe_types": {"type": "list", "of": {"type": "string", "format": "item", "ids": "recipe_type", "required": true, "example": "minecraft:crafting"}, "group": "recipes"},
      "replace": {"type": "map", "keyFormat": "item", "keyIds": "recipe", "keyExample": "minecraft:hopper", "of": {"type": "object", "struct": "Replacement"}, "group": "recipes"}
    }
  },
  "Replacement": {
    "java": "RecipePatchData.Replacement", "extends": "RecipeData",
    "fields": {
      "result": {"type": "string", "format": "item", "example": "minecraft:hopper", "allVariantsBut": ["passthrough"]}
    }
  },
  "TagPatchData": {
    "java": "TagPatchData",
    "fields": {
      "type": {"same": "GearData.type"},
      "comment": {"same": "RecipePatchData.comment"},
      "registry": {"type": "string", "format": "registry", "required": true, "group": "basic", "example": "item"},
      "tag": {"type": "string", "format": "tag", "ids": "registry", "required": true, "group": "basic", "example": "customgear:my_tag"},
      "values": {"type": "list", "of": {"type": "string", "format": "ingredient", "ids": "registry", "required": true, "example": "minecraft:diamond"}, "group": "basic"},
      "remove": {"type": "list", "of": {"type": "string", "format": "ingredient", "ids": "registry", "required": true, "example": "minecraft:diamond"}, "group": "basic"}
    }
  }
}
};
