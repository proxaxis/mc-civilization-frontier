#!/usr/bin/env python3
"""task-227 assets generator: tinted textures + blockstate/model/item JSONs."""
import json, os
from PIL import Image

RES = "/home/ubuntu/mc-civilization-frontier/app/src/main/resources/assets/bcn"


def save_json(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as f:
        f.write(json.dumps(obj, indent=2) + "\n")


def tinted(src, dst, rgb):
    im = Image.open(src).convert("RGBA")
    px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = px[x, y]
            px[x, y] = (min(255, r * rgb[0] // 255), min(255, g * rgb[1] // 255),
                        min(255, b * rgb[2] // 255), a)
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    im.save(dst)


def pipe_blockstate(name):
    parts = [{"apply": {"model": f"bcn:block/{name}_core"}}]
    sides = [("north", {}), ("south", {"y": 180}), ("east", {"y": 90}),
             ("west", {"y": 270}), ("up", {"x": 270}), ("down", {"x": 90})]
    for face, rot in sides:
        apply = {"model": f"bcn:block/{name}_arm"}
        apply.update(rot)
        parts.append({"when": {"OR": [{face: "pipe"}, {face: "block"}]},
                      "apply": apply})
        cap = {"model": f"bcn:block/{name}_cap"}
        cap.update(rot)
        parts.append({"when": {face: "block"}, "apply": cap})
    save_json(f"{RES}/blockstates/{name}.json",
              {"multipart": parts, "render_type": "translucent"})
    tex = f"bcn:block/pipe_body_{name}"
    for part in ("core", "arm", "cap"):
        save_json(f"{RES}/models/block/{name}_{part}.json",
                  {"parent": f"bcn:block/item_pipe_{part}",
                   "textures": {"0": tex, "particle": tex}})
    save_json(f"{RES}/items/{name}.json",
              {"model": {"type": "minecraft:model",
                         "model": f"bcn:block/{name}_core"}})


def machine_block(name, top, side):
    save_json(f"{RES}/blockstates/{name}.json",
              {"variants": {"": {"model": f"bcn:block/{name}"}}})
    save_json(f"{RES}/models/block/{name}.json",
              {"parent": "minecraft:block/cube_column",
               "textures": {"end": f"bcn:block/{top}", "side": f"bcn:block/{side}"}})
    save_json(f"{RES}/items/{name}.json",
              {"model": {"type": "minecraft:model", "model": f"bcn:block/{name}"}})


def simple_item(name, base_item, rgb):
    dst = f"{RES}/textures/item/{name}.png"
    tinted(f"{RES}/textures/item/{base_item}.png", dst, rgb)
    save_json(f"{RES}/models/item/{name}.json",
              {"parent": "minecraft:item/generated",
               "textures": {"layer0": f"bcn:item/{name}"}})
    save_json(f"{RES}/items/{name}.json",
              {"model": {"type": "minecraft:model", "model": f"bcn:item/{name}"}})


TEX = f"{RES}/textures/block"

# ---- pipes (name, tint rgb) ----
item_pipes = {
    "satellite_logistics_pipe": (120, 200, 120),
    "logistics_firewall_pipe": (140, 90, 90),
    "logistics_system_entrance_pipe": (90, 170, 220),
    "logistics_system_destination_pipe": (230, 150, 80),
    "logistics_inventory_system_connector": (170, 110, 220),
    "unrouted_transport_pipe": (170, 170, 170),
}
liquid_pipes = {
    "logistics_liquid_basic_pipe": (90, 130, 230),
    "logistics_liquid_connector_pipe": (90, 200, 220),
    "logistics_liquid_extractor_pipe": (230, 170, 60),
    "logistics_liquid_insertion_pipe": (120, 230, 120),
    "logistics_liquid_provider_pipe": (150, 120, 230),
    "logistics_liquid_request_pipe": (230, 120, 200),
    "logistics_liquid_satellite_pipe": (190, 200, 110),
}
for name, rgb in item_pipes.items():
    tinted(f"{TEX}/pipe_body_lp_basic.png", f"{TEX}/pipe_body_{name}.png", rgb)
    pipe_blockstate(name)
for name, rgb in liquid_pipes.items():
    tinted(f"{TEX}/pipe_body_lp_liquid.png", f"{TEX}/pipe_body_{name}.png", rgb)
    pipe_blockstate(name)

# ---- machines (name, top tint, side tint) ----
machines = {
    "logistics_power_junction": ((230, 60, 60), (200, 130, 60)),
    "logistics_eu_power_provider": ((150, 60, 230), (170, 120, 220)),
    "logistics_rf_power_provider": ((60, 130, 230), (110, 160, 220)),
    "logistics_crafting_table": ((170, 120, 60), (150, 150, 150)),
    "logistics_fuzzy_crafting_table": ((200, 120, 60), (170, 140, 150)),
    "logistics_request_table": ((120, 120, 200), (150, 150, 170)),
    "logistic_security_station": ((90, 90, 110), (120, 120, 140)),
}
for name, (tt, st) in machines.items():
    tinted(f"{TEX}/machine_top.png", f"{TEX}/{name}_top.png", tt)
    tinted(f"{TEX}/machine_side.png", f"{TEX}/{name}_side.png", st)
    machine_block(name, f"{name}_top", f"{name}_side")

# ---- items ----
modules = {
    "advanced_extractor_module": (90, 200, 90),
    "mod_based_itemsink_module": (200, 160, 60),
    "creative_tab_based_itemsink_module": (230, 120, 200),
    "oredict_itemsink_module": (120, 200, 230),
    "enchantment_sink_module": (170, 90, 230),
    "electric_buffer_module": (230, 230, 90),
    "electric_manage_module": (230, 160, 60),
    "drone_terminus_module": (120, 140, 160),
}
for name, rgb in modules.items():
    simple_item(name, "module_item_sink", rgb)
upgrades = {
    "fuzzy_upgrade": (200, 90, 90),
    "item_speed_upgrade": (90, 230, 90),
    "placement_rules_upgrade": (90, 160, 230),
    "sneaky_combination_upgrade": (230, 160, 60),
    "crafting_byproduct_extracting_upgrade": (160, 230, 160),
    "fluid_crafting_upgrade": (90, 160, 230),
    "advanced_satellite_upgrade": (230, 200, 90),
}
for name, rgb in upgrades.items():
    simple_item(name, "module_blank", rgb)
tools = {
    "network_monitor": ("remote_orderer", (120, 220, 120)),
    "upgrade_manager": ("remote_orderer", (220, 170, 60)),
    "logistics_pipe_controller": ("remote_orderer", (170, 120, 220)),
    "logistics_disk": ("item_card", (80, 80, 80)),
    "crafting_sign_creator": ("remote_orderer", (200, 130, 60)),
    "reset_pipe": ("item_card", (200, 60, 60)),
    "reset_module": ("item_card", (60, 200, 200)),
}
for name, (base, rgb) in tools.items():
    simple_item(name, base, rgb)

print("done")
