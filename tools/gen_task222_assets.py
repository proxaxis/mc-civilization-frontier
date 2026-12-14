#!/usr/bin/env python3
"""task-222 用アセット生成: IC2 機械・装置ブロック.

生成物 (全て新規ファイル):
- assets/bcn/blockstates/, models/block/, models/item/, items/, textures/(block|item)/
- data/bcn/loot_table/blocks/, data/bcn/recipe/, data/bcn/processing/
- tools/fragments/task-222.json (lang + tags)

再実行は冪等 (上書き生成).
"""
import json, os, struct, zlib

RES = "/home/ubuntu/mc-civilization-frontier/app/src/main/resources"
A = f"{RES}/assets/bcn"
D = f"{RES}/data"
FRAG = "/home/ubuntu/mc-civilization-frontier/tools/fragments/task-222.json"

written = 0

def w(path, text):
    global written
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as f:
        f.write(text)
    written += 1

def wj(path, obj):
    w(path, json.dumps(obj, indent=2, ensure_ascii=False) + "\n")

def png16(path, pixels, colors):
    """pixels: 16文字x16行のシンボル -> colors: {ch:(r,g,b,a)} ('.' は透過)"""
    rows = []
    for y in range(16):
        row = b"\x00"
        for x in range(16):
            ch = pixels[y][x] if y < len(pixels) and x < len(pixels[y]) else "."
            row += bytes(colors.get(ch, (0, 0, 0, 0)))
        rows.append(row)
    def chunk(t, d):
        return struct.pack(">I", len(d)) + t + d + struct.pack(">I", zlib.crc32(t + d))
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "wb") as f:
        f.write(b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", 16, 16, 8, 6, 0, 0, 0))
                + chunk(b"IDAT", zlib.compress(b"".join(rows))) + chunk(b"IEND", b""))
    global written
    written += 1

def solid(c, a=255):
    return (c[0], c[1], c[2], a)

def noise_panel(base, accent, dark):
    """側面パネル: 枠 dark、内側 base、アクセント散りばめ."""
    rows = []
    for y in range(16):
        row = []
        for x in range(16):
            if x == 0 or x == 15 or y == 0 or y == 15:
                row.append("d")
            elif (x * 7 + y * 5) % 11 == 0:
                row.append("a")
            else:
                row.append("b")
        rows.append("".join(row))
    return rows

def front_panel(base, dark, center, lit=False):
    """正面パネル: 中央 6x6 に装置面 (lit で明るい中心)."""
    rows = []
    for y in range(16):
        row = []
        for x in range(16):
            if x == 0 or x == 15 or y == 0 or y == 15:
                row.append("d")
            elif 5 <= x <= 10 and 5 <= y <= 10:
                if x in (5, 10) or y in (5, 10):
                    row.append("d")
                elif lit and 6 <= x <= 9 and 6 <= y <= 9:
                    row.append("o")
                else:
                    row.append("c")
            else:
                row.append("b")
        rows.append("".join(row))
    return rows

def top_panel(base, dark):
    rows = []
    for y in range(16):
        row = []
        for x in range(16):
            if x in (0, 15) or y in (0, 15) or x == 8:
                row.append("d")
            else:
                row.append("b")
        rows.append("".join(row))
    return rows

def cube_tex(base, accent, dark):
    rows = []
    for y in range(16):
        row = []
        for x in range(16):
            if (x * 3 + y * 7) % 13 == 0:
                row.append("a")
            elif x in (0, 15) or y in (0, 15):
                row.append("d")
            else:
                row.append("b")
        rows.append("".join(row))
    return rows

def lattice(base, line):
    """足場格子."""
    rows = []
    for y in range(16):
        row = []
        for x in range(16):
            if x in (0, 1, 14, 15) or y in (0, 1, 14, 15) or x == y or x + y == 15:
                row.append("l")
            else:
                row.append(".")
        rows.append("".join(row))
    return rows

# ---- 色定義 ----
METAL = {"d": solid((70, 70, 76)), "b": solid((128, 128, 136)), "a": solid((96, 96, 104)),
         "c": solid((60, 60, 66)), "o": solid((255, 170, 40))}
IRON = {"d": solid((120, 120, 126)), "b": solid((190, 190, 196)), "a": solid((160, 160, 168)),
        "c": solid((150, 60, 40)), "o": solid((255, 150, 40))}
BRASS = {"d": solid((80, 64, 40)), "b": solid((140, 116, 68)), "a": solid((110, 90, 52)),
         "c": solid((70, 60, 40)), "o": solid((120, 220, 120))}
WOOD = {"l": solid((160, 120, 60))}
IRONLINE = {"l": solid((170, 170, 178))}

# orientable machine: id -> (色定義, 前面センター色)
ORIENTABLE = {
    "electric_furnace": METAL, "induction_furnace": METAL, "iron_furnace": IRON,
    "electrolyzer": METAL, "mass_fabricator": METAL, "recycler": METAL,
    "miner": METAL, "terraformer": METAL, "tesla_coil": METAL,
    "crop_matron": BRASS, "personal_safe": METAL,
}

# cube_all block: id -> (base, accent, dark)
CUBE_COLORS = {
    "machine_block": ((150, 150, 156), (120, 120, 128), (90, 90, 96)),
    "advanced_machine_block": ((110, 110, 150), (90, 90, 130), (70, 70, 100)),
    "reinforced_stone": ((90, 90, 96), (70, 70, 78), (55, 55, 62)),
    "reinforced_glass": ((200, 220, 230), (170, 190, 200), (150, 170, 180)),
    "mining_pipe": ((150, 150, 158), (110, 110, 118), (80, 80, 88)),
    "teleporter": ((80, 60, 120), (60, 45, 95), (40, 30, 65)),
    "luminator": ((240, 240, 180), (220, 220, 150), (180, 180, 120)),
    "magnetizer": ((140, 90, 90), (110, 70, 70), (85, 55, 55)),
    "trade_o_mat": ((90, 130, 90), (70, 105, 70), (55, 80, 55)),
}

# ---------- blockstates ----------

def blockstate_orientable(mid):
    v = {}
    facing_map = {
        "down": {"x": 180}, "up": {}, "north": {},
        "south": {"y": 180}, "west": {"y": 90}, "east": {"y": 270},
    }
    for f, rot in facing_map.items():
        for active in ("false", "true"):
            m = {"model": f"bcn:block/{mid}" if active == "false" else f"bcn:block/{mid}_on"}
            m.update(rot)
            v[f"facing={f},active={active}"] = m
    return {"variants": v}

for mid in ORIENTABLE:
    wj(f"{A}/blockstates/{mid}.json", blockstate_orientable(mid))
    # models
    wj(f"{A}/models/block/{mid}.json", {
        "parent": "minecraft:block/orientable",
        "textures": {"top": f"bcn:block/{mid}_top", "front": f"bcn:block/{mid}_front",
                     "side": f"bcn:block/{mid}_side"}})
    wj(f"{A}/models/block/{mid}_on.json", {
        "parent": "minecraft:block/orientable",
        "textures": {"top": f"bcn:block/{mid}_top", "front": f"bcn:block/{mid}_front_on",
                     "side": f"bcn:block/{mid}_side"}})
    # textures
    c = ORIENTABLE[mid]
    png16(f"{A}/textures/block/{mid}_side.png", noise_panel(None, None, None), c)
    png16(f"{A}/textures/block/{mid}_top.png", top_panel(None, None), c)
    png16(f"{A}/textures/block/{mid}_front.png", front_panel(None, None, None, False), c)
    png16(f"{A}/textures/block/{mid}_front_on.png", front_panel(None, None, None, True), c)

for bid, cols in CUBE_COLORS.items():
    bs = {"variants": {"": {"model": f"bcn:block/{bid}"}}}
    if bid == "reinforced_glass":
        bs["render_type"] = "translucent"
    wj(f"{A}/blockstates/{bid}.json", bs)
    wj(f"{A}/models/block/{bid}.json", {
        "parent": "minecraft:block/cube_all", "textures": {"all": f"bcn:block/{bid}"}})
    pal = {"b": solid(cols[0]), "a": solid(cols[1]), "d": solid(cols[2])}
    if bid == "reinforced_glass":
        pal["b"] = solid(cols[0], 60)
        pal["a"] = solid(cols[1], 60)
    png16(f"{A}/textures/block/{bid}.png", cube_tex(*cols), pal)

# scaffold / iron_scaffold: 格子テクスチャ (cutout相当だがsolidで)
for sid, line_col in (("scaffold", WOOD), ("iron_scaffold", IRONLINE)):
    wj(f"{A}/blockstates/{sid}.json",
       {"variants": {"": {"model": f"bcn:block/{sid}"}}, "render_type": "cutout"})
    wj(f"{A}/models/block/{sid}.json", {
        "parent": "minecraft:block/cube_all", "textures": {"all": f"bcn:block/{sid}"}})
    png16(f"{A}/textures/block/{sid}.png", lattice(None, None), line_col)

# reinforced_door
door_variants = {}
facing_rot = {"north": 0, "east": 90, "south": 180, "west": 270}
for half in ("lower", "upper"):
    for hinge in ("left", "right"):
        for op in ("false", "true"):
            for powered in ("false", "true"):
                for facing, rot in facing_rot.items():
                    if half == "lower":
                        if hinge == "left":
                            model = "door_bottom_left" if op == "false" else "door_bottom_right_open"
                        else:
                            model = "door_bottom_right" if op == "false" else "door_bottom_left_open"
                    else:
                        if hinge == "left":
                            model = "door_top_left" if op == "false" else "door_top_right_open"
                        else:
                            model = "door_top_right" if op == "false" else "door_top_left_open"
                    key = f"facing={facing},half={half},hinge={hinge},open={op},powered={powered}"
                    door_variants[key] = {"model": f"bcn:block/reinforced_{model}", "y": rot}
wj(f"{A}/blockstates/reinforced_door.json", {"variants": door_variants})
door_tex = {"bottom": "bcn:block/reinforced_door_bottom", "top": "bcn:block/reinforced_door_top"}
for m in ("door_bottom_left", "door_bottom_left_open", "door_bottom_right", "door_bottom_right_open",
          "door_top_left", "door_top_left_open", "door_top_right", "door_top_right_open"):
    wj(f"{A}/models/block/reinforced_{m}.json", {"parent": f"minecraft:block/{m}", "textures": door_tex})
# door textures: 16x32 は半分ずつ使われる (上半分=upper, 下半分=lower) -> ここでは 16x16 を上下で共用
door_rows_top = []
door_rows_bottom = []
for y in range(16):
    rt = []
    rb = []
    for x in range(16):
        if x in (0, 15):
            rt.append("d"); rb.append("d")
        elif 4 <= x <= 11 and 2 <= y <= 6:
            rt.append("g")  # 上部小窓
            rb.append("b")
        else:
            rt.append("b"); rb.append("b")
    door_rows_top.append("".join(rt))
    door_rows_bottom.append("".join(rb))
door_pal = {"d": solid((60, 60, 68)), "b": solid((95, 95, 105)), "g": solid((160, 190, 220))}
png16(f"{A}/textures/block/reinforced_door_top.png", door_rows_top, door_pal)
png16(f"{A}/textures/block/reinforced_door_bottom.png", door_rows_bottom, door_pal)

# ---------- items / models/item ----------
ALL_BLOCKS = list(ORIENTABLE) + list(CUBE_COLORS) + ["scaffold", "iron_scaffold", "reinforced_door"]
for bid in ALL_BLOCKS:
    wj(f"{A}/items/{bid}.json", {"model": {"type": "minecraft:model", "model": f"bcn:item/{bid}"}})
    if bid == "reinforced_door":
        wj(f"{A}/models/item/{bid}.json", {"parent": "minecraft:item/generated",
                                          "textures": {"layer0": f"bcn:item/{bid}"}})
        # door item テクスチャ (簡易: 中央縦長)
        rows = []
        for y in range(16):
            row = []
            for x in range(16):
                if 5 <= x <= 10:
                    row.append("b" if y < 6 else ("d" if y < 8 else "b"))
                else:
                    row.append(".")
            rows.append("".join(row))
        png16(f"{A}/textures/item/{bid}.png", rows,
              {"b": solid((95, 95, 105)), "d": solid((160, 190, 220))})
    else:
        wj(f"{A}/models/item/{bid}.json", {"parent": f"bcn:block/{bid}"})

# plain items
ITEM_TEX = {
    "matter": ((220, 60, 200), (160, 30, 140)),
    "tfbp_cultivation": ((90, 180, 90), (60, 120, 60)),
    "tfbp_irrigation": ((80, 140, 220), (50, 90, 160)),
    "tfbp_desertification": ((220, 190, 110), (170, 140, 70)),
    "tfbp_chilling": ((170, 220, 240), (120, 170, 210)),
    "tfbp_flatificator": ((200, 200, 200), (140, 140, 140)),
}
for iid, (main, edge) in ITEM_TEX.items():
    wj(f"{A}/items/{iid}.json", {"model": {"type": "minecraft:model", "model": f"bcn:item/{iid}"}})
    wj(f"{A}/models/item/{iid}.json", {"parent": "minecraft:item/generated",
                                      "textures": {"layer0": f"bcn:item/{iid}"}})
    rows = []
    for y in range(16):
        row = []
        for x in range(16):
            if x in (0, 15) or y in (0, 15):
                row.append("d")
            elif 4 <= x <= 11 and 4 <= y <= 11:
                row.append("c")
            else:
                row.append("b")
        rows.append("".join(row))
    png16(f"{A}/textures/item/{iid}.png", rows,
          {"d": solid(edge), "b": solid(main), "c": solid((240, 240, 240))})

# ---------- loot tables ----------
for bid in ALL_BLOCKS:
    if bid == "reinforced_door":
        wj(f"{D}/bcn/loot_table/blocks/{bid}.json", {
            "type": "minecraft:block",
            "pools": [{"rolls": 1, "entries": [{
                "type": "minecraft:item", "name": f"bcn:{bid}",
                "conditions": [{"condition": "minecraft:block_state_property",
                                "block": f"bcn:{bid}", "properties": {"half": "lower"}}]}],
                "conditions": [{"condition": "minecraft:survives_explosion"}]}],
            "random_sequence": f"bcn:blocks/{bid}"})
    else:
        wj(f"{D}/bcn/loot_table/blocks/{bid}.json", {
            "type": "minecraft:block",
            "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"bcn:{bid}"}],
                       "conditions": [{"condition": "minecraft:survives_explosion"}]}],
            "random_sequence": f"bcn:blocks/{bid}"})

# ---------- recipes ----------
def shaped(name, pattern, key, count=None):
    r = {"type": "minecraft:crafting_shaped", "category": "misc",
         "key": key, "pattern": pattern, "result": {"id": f"bcn:{name}"}}
    if count:
        r["result"]["count"] = count
    wj(f"{D}/bcn/recipe/{name}.json", r)

def shapeless(name, ingredients, count=None):
    r = {"type": "minecraft:crafting_shapeless", "category": "misc",
         "ingredients": ingredients, "result": {"id": f"bcn:{name}"}}
    if count:
        r["result"]["count"] = count
    wj(f"{D}/bcn/recipe/{name}.json", r)

S = "bcn:steel_ingot"
# machine_block / advanced_machine_block: task-221 の item (machine/advanced_machine) から
# 設置可能な筐体ブロックへの変換レシピ (素材側のクラフトは task-221 管轄).
shapeless("machine_block", ["bcn:machine"])
shapeless("advanced_machine_block", ["bcn:advanced_machine"])
shaped("iron_furnace", ["III", "I I", "IFI"], {"I": "minecraft:iron_ingot", "F": "minecraft:furnace"})
shaped("electric_furnace", [" R ", "RFR", "SMS"],                           # circuit=redstone coil 代替
       {"R": "minecraft:redstone", "F": "bcn:iron_furnace", "M": "bcn:machine", "S": S})
shaped("induction_furnace", ["CCC", "CFC", "CMC"],
       {"C": "minecraft:copper_ingot", "F": "bcn:electric_furnace", "M": "bcn:advanced_machine"})
shaped("recycler", [" D ", "SCS", "GMG"],
       {"D": "minecraft:dirt", "S": S, "C": "bcn:compressor",
        "G": "minecraft:glowstone_dust", "M": "bcn:machine"})
shaped("mass_fabricator", ["GAG", "ELE", "GAG"],
       {"G": "minecraft:glowstone_dust", "A": "bcn:advanced_machine",
        "E": "bcn:energized_silicon_chip", "L": "bcn:lapotron_crystal"})
shaped("electrolyzer", ["C C", "CMC", "G G"],
       {"C": "bcn:cable_copper", "M": "bcn:machine", "G": "minecraft:glass"})
shaped("miner", ["PHP", "CMC", "P P"],
       {"P": "bcn:mining_pipe", "H": "minecraft:iron_pickaxe",
        "C": "bcn:copper_coil", "M": "bcn:machine"})
shaped("mining_pipe", ["S S", "S S", "S S"], {"S": S}, 8)
shaped("teleporter", ["EAE", "CMC", "GDG"],
       {"E": "bcn:energized_silicon_chip", "A": "bcn:advanced_machine",
        "C": "bcn:cable_glass_fiber", "M": "bcn:machine",
        "G": "minecraft:glass", "D": "minecraft:diamond"})
shaped("terraformer", ["GDG", "DMD", "GDG"],
       {"G": "minecraft:glowstone_dust", "D": "minecraft:dirt", "M": "bcn:advanced_machine"})
shaped("luminator", ["GGG", "TCT", "SRS"],
       {"G": "minecraft:glass", "T": "bcn:cable_tin", "C": "bcn:cable_copper",
        "S": S, "R": "minecraft:redstone"}, 8)
shaped("magnetizer", ["RFR", "RFR", "RMR"],
       {"R": "minecraft:redstone", "F": "minecraft:iron_bars", "M": "bcn:machine"})
shaped("tesla_coil", ["RSR", "RTR", "RMR"],
       {"R": "minecraft:redstone", "S": S, "T": "bcn:transformer_mv", "M": "bcn:machine"})
shaped("personal_safe", ["SSS", "SCS", "SMS"],
       {"S": S, "C": "minecraft:chest", "M": "bcn:machine"})
shaped("trade_o_mat", ["SCS", "RER", "SMS"],
       {"S": S, "C": "minecraft:chest", "R": "minecraft:redstone",
        "E": "minecraft:emerald", "M": "bcn:machine"})
shaped("scaffold", ["PSP", "P P", "P P"],
       {"P": "minecraft:oak_planks", "S": "minecraft:stick"}, 16)
shaped("iron_scaffold", ["SBS", "B B", "B B"],
       {"S": S, "B": "minecraft:iron_bars"}, 16)
shaped("reinforced_stone", ["TTT", "TST", "TTT"],
       {"T": "minecraft:stone", "S": S}, 8)
shaped("reinforced_glass", ["GSG", "GGG", "GSG"],
       {"G": "minecraft:glass", "S": S}, 7)
shaped("reinforced_door", ["RR", "RR", "RR"], {"R": "bcn:reinforced_stone"})
shaped("crop_matron", ["CCC", "CHC", "SMS"],
       {"C": "bcn:crop_stick", "H": "minecraft:chest", "S": S, "M": "bcn:machine"})
# TFBP ブループリント (empty_tfbp は task-221)
shaped("tfbp_cultivation", ["SSS", "SES", "SSS"],
       {"S": "minecraft:wheat_seeds", "E": "bcn:empty_tfbp"})
shaped("tfbp_irrigation", ["WWW", "WEW", "WWW"],
       {"W": "minecraft:water_bucket", "E": "bcn:empty_tfbp"})
shaped("tfbp_desertification", ["SSS", "SES", "SSS"],
       {"S": "minecraft:sand", "E": "bcn:empty_tfbp"})
shaped("tfbp_chilling", ["SSS", "SES", "SSS"],
       {"S": "minecraft:snowball", "E": "bcn:empty_tfbp"})
shaped("tfbp_flatificator", ["PPP", "PEP", "PPP"],
       {"P": "minecraft:iron_pickaxe", "E": "bcn:empty_tfbp"})
shapeless("matter_to_diamond_hint", [])  # placeholder 削除用 (未使用) -> 書かない
os.remove(f"{D}/bcn/recipe/matter_to_diamond_hint.json")

# ---------- processing ----------
SMELT = [
    ("minecraft:iron_ore", "minecraft:iron_ingot"), ("minecraft:deepslate_iron_ore", "minecraft:iron_ingot"),
    ("minecraft:raw_iron", "minecraft:iron_ingot"),
    ("minecraft:gold_ore", "minecraft:gold_ingot"), ("minecraft:deepslate_gold_ore", "minecraft:gold_ingot"),
    ("minecraft:raw_gold", "minecraft:gold_ingot"),
    ("minecraft:copper_ore", "minecraft:copper_ingot"), ("minecraft:deepslate_copper_ore", "minecraft:copper_ingot"),
    ("minecraft:raw_copper", "minecraft:copper_ingot"),
    ("bcn:tin_ore", "bcn:tin_ingot"), ("bcn:deepslate_tin_ore", "bcn:tin_ingot"), ("bcn:raw_tin", "bcn:tin_ingot"),
    ("bcn:silver_ore", "bcn:silver_ingot"), ("bcn:deepslate_silver_ore", "bcn:silver_ingot"),
    ("bcn:raw_silver", "bcn:silver_ingot"),
    ("bcn:uranium_ore", "bcn:uranium_ingot"), ("bcn:deepslate_uranium_ore", "bcn:uranium_ingot"),
    ("bcn:raw_uranium", "bcn:uranium_ingot"),
    ("bcn:iron_dust", "minecraft:iron_ingot"), ("bcn:gold_dust", "minecraft:gold_ingot"),
    ("bcn:copper_dust", "minecraft:copper_ingot"), ("bcn:tin_dust", "bcn:tin_ingot"),
    ("minecraft:sand", "minecraft:glass"), ("minecraft:cobblestone", "minecraft:stone"),
    ("minecraft:stone", "minecraft:smooth_stone"), ("minecraft:clay_ball", "minecraft:brick"),
    ("minecraft:netherrack", "minecraft:nether_brick"), ("minecraft:cactus", "minecraft:green_dye"),
    ("minecraft:raw_beef", "minecraft:cooked_beef"), ("minecraft:raw_porkchop", "minecraft:cooked_porkchop"),
    ("minecraft:raw_chicken", "minecraft:cooked_chicken"), ("minecraft:raw_mutton", "minecraft:cooked_mutton"),
    ("minecraft:raw_rabbit", "minecraft:cooked_rabbit"), ("minecraft:raw_cod", "minecraft:cooked_cod"),
    ("minecraft:raw_salmon", "minecraft:cooked_salmon"), ("minecraft:potato", "minecraft:baked_potato"),
    ("minecraft:kelp", "minecraft:dried_kelp"), ("minecraft:oak_log", "minecraft:charcoal"),
    ("minecraft:wet_sponge", "minecraft:sponge"), ("minecraft:ancient_debris", "minecraft:netherite_scrap"),
    ("minecraft:chorus_fruit", "minecraft:popped_chorus_fruit"),
    ("minecraft:basalt", "minecraft:smooth_basalt"), ("minecraft:quartz_block", "minecraft:smooth_quartz"),
]

def proc(name, entries, ticks, mj):
    wj(f"{D}/bcn/processing/{name}.json",
       {"recipes": [{"in": [[i, 1]], "out": [o, 1], "ticks": ticks, "mj_per_tick": mj}
                    for i, o in entries]})

proc("electric_furnace", SMELT, 160, 3.0)
proc("induction_furnace", SMELT, 70, 6.0)
proc("iron_furnace", SMELT, 200, 0.0)
wj(f"{D}/bcn/processing/mass_fabricator.json", {"recipes": [
    {"in": [["bcn:scrap", 8]], "out": ["bcn:matter", 1], "ticks": 1200, "mj_per_tick": 16.0},
    {"in": [["bcn:scrap_box", 1]], "out": ["bcn:matter", 1], "ticks": 1200, "mj_per_tick": 16.0},
    {"in": [["bcn:scrap", 1]], "out": ["bcn:matter", 1], "ticks": 4000, "mj_per_tick": 16.0},
]})
wj(f"{D}/bcn/processing/electrolyzer.json", {"recipes": [
    {"in": [["bcn:water_cell", 1]], "out": ["bcn:electrolyzed_water_cell", 1], "ticks": 400, "mj_per_tick": 8.0},
]})

# ---------- fragment (lang + tags) ----------
LANG_EN = {
    "electric_furnace": "Electric Furnace", "induction_furnace": "Induction Furnace",
    "iron_furnace": "Iron Furnace", "electrolyzer": "Electrolyzer",
    "mass_fabricator": "Mass Fabricator", "recycler": "Recycler",
    "miner": "Miner", "mining_pipe": "Mining Pipe", "teleporter": "Teleporter",
    "terraformer": "Terraformer", "luminator": "Luminator", "magnetizer": "Magnetizer",
    "tesla_coil": "Tesla Coil", "personal_safe": "Personal Safe", "trade_o_mat": "Trade-O-Mat",
    "crop_matron": "Crop-Matron", "machine_block": "Machine Block",
    "advanced_machine_block": "Advanced Machine Block",
    "scaffold": "Scaffold", "iron_scaffold": "Iron Scaffold",
    "reinforced_stone": "Reinforced Stone", "reinforced_glass": "Reinforced Glass",
    "reinforced_door": "Reinforced Door",
}
LANG_JA = {
    "electric_furnace": "電気炉", "induction_furnace": "誘導加熱炉",
    "iron_furnace": "鉄のかまど", "electrolyzer": "電解水精製装置",
    "mass_fabricator": "物質製造機", "recycler": "リサイクル装置",
    "miner": "掘削機", "mining_pipe": "採掘用パイプ", "teleporter": "テレポーター",
    "terraformer": "テラフォーマー", "luminator": "ルミネータ", "magnetizer": "磁気発生装置",
    "tesla_coil": "テスラコイル", "personal_safe": "個人用金庫", "trade_o_mat": "トレード-O-Mat",
    "crop_matron": "農薬散布機", "machine_block": "マシン", "advanced_machine_block": "アドバンスドマシン",
    "scaffold": "足場ブロック", "iron_scaffold": "鉄製の足場ブロック",
    "reinforced_stone": "強化石材", "reinforced_glass": "強化ガラス", "reinforced_door": "強化ドア",
}
ITEM_EN = {"matter": "UU-Matter", "tfbp_cultivation": "TFBP - Cultivation",
           "tfbp_irrigation": "TFBP - Irrigation", "tfbp_desertification": "TFBP - Desertification",
           "tfbp_chilling": "TFBP - Chilling", "tfbp_flatificator": "TFBP - Flatificator"}
ITEM_JA = {"matter": "マター", "tfbp_cultivation": "TFBP - 培養",
           "tfbp_irrigation": "TFBP - 灌漑", "tfbp_desertification": "TFBP - 砂漠化",
           "tfbp_chilling": "TFBP - 寒冷化", "tfbp_flatificator": "TFBP - 平地化"}

frag = {
    "lang_en": {f"block.bcn.{k}": v for k, v in LANG_EN.items()}
               | {f"item.bcn.{k}": v for k, v in ITEM_EN.items()},
    "lang_ja": {f"block.bcn.{k}": v for k, v in LANG_JA.items()}
               | {f"item.bcn.{k}": v for k, v in ITEM_JA.items()},
    "block_tags": {
        "minecraft:mineable/pickaxe": [f"bcn:{b}" for b in ALL_BLOCKS if b != "scaffold"],
        "minecraft:needs_iron_tool": ["bcn:reinforced_stone", "bcn:reinforced_glass",
                                      "bcn:reinforced_door", "bcn:advanced_machine"],
        "minecraft:mineable/axe": ["bcn:scaffold"],
        "minecraft:climbable": ["bcn:scaffold", "bcn:iron_scaffold"],
        "minecraft:doors": ["bcn:reinforced_door"],
    },
    "item_tags": {},
}
wj(FRAG, frag)

print(f"task-222: {written} files written")
