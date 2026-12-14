#!/usr/bin/env python3
"""task-227 data generator: loot tables + recipes."""
import json, os

DATA = "/home/ubuntu/mc-civilization-frontier/app/src/main/resources/data/bcn"


def save_json(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as f:
        f.write(json.dumps(obj, indent=2) + "\n")


def loot(name):
    save_json(f"{DATA}/loot_table/blocks/{name}.json",
              {"type": "minecraft:block",
               "pools": [{"rolls": 1,
                          "entries": [{"type": "minecraft:item",
                                       "name": f"bcn:{name}"}]}]})


def shapeless(name, ingredients, count=1):
    save_json(f"{DATA}/recipe/{name}.json",
              {"type": "minecraft:crafting_shapeless",
               "category": "misc",
               "ingredients": ingredients,
               "result": {"id": f"bcn:{name}", "count": count}})


blocks = [
    "satellite_logistics_pipe", "logistics_firewall_pipe",
    "logistics_system_entrance_pipe", "logistics_system_destination_pipe",
    "logistics_inventory_system_connector", "unrouted_transport_pipe",
    "logistics_liquid_basic_pipe", "logistics_liquid_connector_pipe",
    "logistics_liquid_extractor_pipe", "logistics_liquid_insertion_pipe",
    "logistics_liquid_provider_pipe", "logistics_liquid_request_pipe",
    "logistics_liquid_satellite_pipe",
    "logistics_power_junction", "logistics_eu_power_provider",
    "logistics_rf_power_provider", "logistics_crafting_table",
    "logistics_fuzzy_crafting_table", "logistics_request_table",
    "logistic_security_station",
]
for b in blocks:
    loot(b)

B = "bcn:"
M = "minecraft:"

# ---- item pipes ----
shapeless("satellite_logistics_pipe", [B + "pipe_basic_logistics", M + "redstone", M + "redstone"])
shapeless("logistics_firewall_pipe", [B + "pipe_basic_logistics", M + "nether_brick",
                                      M + "nether_brick", M + "nether_brick",
                                      M + "nether_brick", B + "gear_diamond"])
shapeless("logistics_system_entrance_pipe", [B + "pipe_provider", M + "green_dye"])
shapeless("logistics_system_destination_pipe", [B + "pipe_provider", M + "red_dye"])
shapeless("logistics_inventory_system_connector", [B + "pipe_basic_logistics",
                                                   M + "ender_pearl", M + "redstone",
                                                   M + "redstone"])
shapeless("unrouted_transport_pipe", [M + "glass", M + "iron_ingot", M + "iron_ingot",
                                      M + "redstone"], count=8)

# ---- liquid pipes ----
shapeless("logistics_liquid_basic_pipe", [B + "waterproof_pipe", M + "bucket",
                                          M + "redstone"])
shapeless("logistics_liquid_connector_pipe", [B + "logistics_liquid_basic_pipe",
                                              M + "gold_ingot", M + "glass"])
shapeless("logistics_liquid_extractor_pipe", [B + "logistics_liquid_basic_pipe",
                                              M + "iron_ingot"])
shapeless("logistics_liquid_insertion_pipe", [B + "logistics_liquid_basic_pipe",
                                              M + "glass_bottle"])
shapeless("logistics_liquid_provider_pipe", [B + "logistics_liquid_basic_pipe",
                                             M + "glass_bottle", M + "lapis_lazuli"])
shapeless("logistics_liquid_request_pipe", [B + "logistics_liquid_basic_pipe",
                                            M + "glass_bottle", M + "glass_bottle"])
shapeless("logistics_liquid_satellite_pipe", [B + "logistics_liquid_basic_pipe",
                                              M + "redstone", M + "redstone"])

# ---- machines ----
shapeless("logistics_power_junction", [M + "redstone_block", M + "redstone", M + "redstone",
                                       M + "iron_ingot", M + "iron_ingot", M + "iron_ingot",
                                       M + "iron_ingot", M + "iron_ingot", M + "iron_ingot"])
shapeless("logistics_eu_power_provider", [M + "redstone_block", M + "iron_ingot",
                                          M + "iron_ingot", M + "iron_ingot",
                                          M + "iron_ingot", B + "gear_iron"])
shapeless("logistics_rf_power_provider", [M + "redstone_block", M + "iron_ingot",
                                          M + "iron_ingot", M + "iron_ingot",
                                          M + "iron_ingot", B + "gear_gold"])
shapeless("logistics_crafting_table", [M + "crafting_table", M + "chest", M + "piston",
                                       B + "gear_stone", M + "oak_planks", M + "oak_planks",
                                       M + "oak_planks", M + "oak_planks"])
shapeless("logistics_fuzzy_crafting_table", [B + "logistics_crafting_table", M + "quartz"])
shapeless("logistics_request_table", [M + "crafting_table", M + "hopper", M + "chest",
                                      B + "pipe_crafting", B + "pipe_request",
                                      B + "gear_diamond"])
shapeless("logistic_security_station", [B + "pipe_basic_logistics", M + "redstone",
                                        M + "redstone", M + "iron_ingot", M + "iron_ingot",
                                        M + "iron_ingot", M + "iron_ingot", M + "iron_ingot",
                                        B + "gear_diamond"])

# ---- modules ----
shapeless("advanced_extractor_module", [B + "module_extractor", M + "redstone"])
shapeless("mod_based_itemsink_module", [B + "module_item_sink", B + "gear_gold"])
shapeless("creative_tab_based_itemsink_module", [B + "oredict_itemsink_module",
                                                 B + "gear_gold"])
shapeless("oredict_itemsink_module", [B + "mod_based_itemsink_module", M + "book"])
shapeless("enchantment_sink_module", [B + "module_item_sink", M + "enchanted_book"])
shapeless("electric_buffer_module", [B + "module_blank", M + "redstone", M + "redstone",
                                     M + "redstone", B + "bt_battery", B + "gear_iron"])
shapeless("electric_manage_module", [B + "module_blank", M + "redstone", M + "redstone",
                                     M + "redstone", B + "bt_battery", B + "gear_gold"])
shapeless("drone_terminus_module", [B + "module_terminus", M + "ink_sac", M + "ink_sac",
                                    M + "purple_dye", M + "purple_dye"])

# ---- upgrade chips ----
shapeless("fuzzy_upgrade", [B + "gear_gold", M + "paper", M + "paper", M + "paper",
                            M + "paper", M + "quartz", M + "quartz", M + "quartz",
                            M + "quartz"])
shapeless("item_speed_upgrade", [B + "gear_iron", M + "gold_ingot", M + "gold_ingot",
                                 M + "gold_ingot", M + "gold_ingot", M + "paper",
                                 M + "paper", M + "paper", M + "paper"])
shapeless("placement_rules_upgrade", [B + "gear_iron", M + "redstone", M + "redstone",
                                      M + "iron_ingot", M + "iron_ingot", M + "iron_ingot",
                                      M + "hopper", M + "red_dye", M + "yellow_dye"])
shapeless("sneaky_combination_upgrade", [B + "gear_iron", M + "redstone", M + "redstone",
                                         M + "redstone", M + "redstone", M + "paper",
                                         M + "paper", M + "paper", M + "paper"])
shapeless("crafting_byproduct_extracting_upgrade",
          [B + "gear_iron", M + "redstone", M + "redstone", M + "redstone", M + "redstone",
           B + "gear_wood", B + "gear_wood", B + "gear_wood", B + "gear_wood"])
shapeless("fluid_crafting_upgrade", [B + "gear_gold", M + "redstone", M + "redstone",
                                     M + "redstone", M + "redstone", M + "glass_bottle",
                                     M + "glass_bottle", M + "glass_bottle",
                                     M + "glass_bottle"])
shapeless("advanced_satellite_upgrade", [B + "gear_gold", M + "iron_ingot", M + "iron_ingot",
                                         M + "iron_ingot", M + "iron_ingot", M + "paper",
                                         M + "paper", M + "paper", M + "paper"])

# ---- tools ----
shapeless("network_monitor", [B + "gear_gold", M + "gold_ingot", M + "gold_ingot",
                              M + "gold_ingot"])
shapeless("upgrade_manager", [B + "network_monitor", B + "wrench"])
shapeless("logistics_pipe_controller", [B + "gear_gold", M + "gold_ingot", M + "gold_ingot",
                                        M + "gold_ingot", B + "gear_iron"])
shapeless("logistics_disk", [M + "iron_ingot", M + "iron_ingot", M + "iron_ingot",
                             M + "iron_ingot", M + "redstone", M + "redstone",
                             M + "redstone", M + "redstone", M + "gold_nugget"])
shapeless("crafting_sign_creator", [M + "oak_sign", B + "gear_gold", B + "gear_gold",
                                    B + "gear_diamond"])
shapeless("reset_pipe", [M + "iron_nugget", M + "paper"])
shapeless("reset_module", [M + "paper", M + "redstone"])

# ---- reset recipes: pipe -> basic, module -> module (NBT 除去) ----
pipes_to_basic = [
    "pipe_provider", "pipe_request", "pipe_supplier", "pipe_crafting",
    "pipe_chassis_mk1", "pipe_chassis_mk2", "pipe_chassis_mk3", "pipe_chassis_mk4",
    "pipe_chassis_mk5", "satellite_logistics_pipe", "logistics_firewall_pipe",
    "logistics_system_entrance_pipe", "logistics_system_destination_pipe",
    "logistics_inventory_system_connector", "unrouted_transport_pipe",
]
for src in pipes_to_basic:
    save_json(f"{DATA}/recipe/reset_pipe_{src}.json",
              {"type": "minecraft:crafting_shapeless",
               "category": "misc",
               "ingredients": [f"bcn:{src}"],
               "result": {"id": "bcn:pipe_basic_logistics", "count": 1}})

modules_reset = [
    "module_item_sink", "module_polymorphic", "module_terminus",
    "module_passive_supplier", "module_provider", "module_extractor",
    "module_quick_sort", "module_active_supplier", "module_crafting",
    "advanced_extractor_module", "mod_based_itemsink_module",
    "creative_tab_based_itemsink_module", "oredict_itemsink_module",
    "enchantment_sink_module", "electric_buffer_module", "electric_manage_module",
    "drone_terminus_module",
]
for mod in modules_reset:
    save_json(f"{DATA}/recipe/reset_module_{mod}.json",
              {"type": "minecraft:crafting_shapeless",
               "category": "misc",
               "ingredients": [f"bcn:{mod}"],
               "result": {"id": f"bcn:{mod}", "count": 1}})

print("done")
