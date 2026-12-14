#!/usr/bin/env python3
"""IC2 素材・部品・セル系アセット生成 (task-221).

生成物:
- assets/bcn/items/<id>.json + models/item/<id>.json (item/generated)
- assets/bcn/textures/item/<id>.png (16x16, zlib/struct 素朴生成・PIL 不使用)
- data/bcn/recipe/*.json (公式レシピを bcn/vanilla id に置換したもの)
- tools/fragments/task-221.json (lang en/ja, item_tags, processing 追記分)

再実行は冪等 (同じ内容を上書きするだけ).
"""
import json, os, struct, zlib

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "app/src/main/resources")
A = os.path.join(RES, "assets/bcn")
D = os.path.join(RES, "data")
FRAG = os.path.join(ROOT, "tools/fragments/task-221.json")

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
    """pixels: 16 行 x 16 文字のシンボル -> colors: {ch:(r,g,b,a)} ('.' は透過)"""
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


def rgba(c, a=255):
    return (c[0], c[1], c[2], a)


def shade(c, k):
    return tuple(max(0, min(255, int(v * k))) for v in c)


# ---------- テクスチャアーキタイプ (16x16) ----------

def g():
    return [["."] * 16 for _ in range(16)]


def px(gr, x, y, ch):
    if 0 <= x < 16 and 0 <= y < 16:
        gr[y][x] = ch


def tex_ingot(c):
    gr = g()
    for y in range(5, 11):
        for x in range(3, 13):
            px(gr, x, y, "m")
    for x in range(3, 13):
        px(gr, x, 4, "l")
        px(gr, x, 11, "o")
    for y in range(5, 11):
        px(gr, 2, y, "l")
        px(gr, 13, y, "o")
    px(gr, 3, 5, "l")
    return gr


def tex_plate(c):
    gr = g()
    for y in range(3, 13):
        for x in range(3, 13):
            px(gr, x, y, "m")
    for i in range(3, 13):
        px(gr, i, 2, "l")
        px(gr, i, 13, "o")
        px(gr, 2, i, "l")
        px(gr, 13, i, "o")
    for y in range(6, 10):
        for x in range(6, 10):
            px(gr, x, y, "a")
    return gr


def tex_dust(c):
    gr = g()
    for x in range(4, 12):
        px(gr, x, 12, "o")
    for x in range(5, 11):
        px(gr, x, 11, "m")
    for x in range(6, 10):
        px(gr, x, 10, "m")
    for x in range(7, 9):
        px(gr, x, 9, "m")
    for (x, y) in [(5, 10), (10, 10), (6, 9), (9, 8), (7, 7), (4, 11), (11, 11), (8, 9)]:
        px(gr, x, y, "l")
    return gr


def tex_ball(c):
    gr = g()
    cx, cy, r = 7.5, 8.0, 5.0
    for y in range(16):
        for x in range(16):
            d2 = (x - cx) ** 2 + (y - cy) ** 2
            if d2 <= r * r:
                px(gr, x, y, "m")
            elif d2 <= (r + 0.9) ** 2:
                px(gr, x, y, "o")
    for (x, y) in [(5, 5), (6, 4), (7, 4), (5, 6), (6, 5)]:
        px(gr, x, y, "l")
    return gr


def tex_cell(c):
    gr = g()
    # スズ殻
    for x in range(5, 11):
        px(gr, x, 2, "l")
        px(gr, x, 3, "m")
    for y in range(4, 14):
        px(gr, 5, y, "o")
        px(gr, 10, y, "o")
    for x in range(5, 11):
        px(gr, x, 14, "o")
        px(gr, x, 15, "o")
    # 内容物 (下半分) と空気 (上半分)
    for y in range(4, 14):
        for x in range(6, 10):
            px(gr, x, y, "g" if y < 8 else "f")
    for x in range(6, 10):
        px(gr, x, 13, "f")
    return gr


def tex_chip(c):
    gr = g()
    for y in range(3, 13):
        for x in range(3, 13):
            px(gr, x, y, "m")
    # 配線
    for x in range(4, 12):
        px(gr, x, 5, "a")
        px(gr, x, 10, "a")
    for y in range(4, 12):
        px(gr, 4, y, "a")
        px(gr, 11, y, "a")
    # 中央素子
    for y in range(7, 9):
        for x in range(7, 9):
            px(gr, x, y, "l")
    # 端子
    for y in (5, 8, 10):
        px(gr, 2, y, "l")
        px(gr, 13, y, "l")
    return gr


def tex_box(c):
    gr = g()
    for y in range(2, 14):
        for x in range(2, 14):
            px(gr, x, y, "m")
    for i in range(2, 14):
        px(gr, i, 2, "o")
        px(gr, i, 13, "o")
        px(gr, 2, i, "o")
        px(gr, 13, i, "o")
    for y in range(5, 11):
        for x in range(5, 11):
            px(gr, x, y, "o")
    for y in range(6, 10):
        for x in range(6, 10):
            px(gr, x, y, "a")
    return gr


def tex_bars(c):
    gr = g()
    for y in range(3, 13):
        for x in (3, 4, 7, 8, 11, 12):
            px(gr, x, y, "m")
    for x in range(3, 13):
        px(gr, x, 5, "l")
        px(gr, x, 10, "l")
    return gr


def tex_tool(c):
    gr = g()
    for i in range(10):
        for dx, dy in [(0, 0), (1, 0), (0, 1)]:
            px(gr, 3 + i + dx, 3 + (9 - i) + dy, "m")
    for (x, y) in [(3, 12), (4, 13), (3, 13), (4, 12), (11, 4), (12, 3), (12, 4), (11, 3)]:
        px(gr, x, y, "a")
    return gr


def tex_pellet(c):
    gr = g()
    for y in range(6, 11):
        for x in range(5, 11):
            px(gr, x, y, "m")
    for x in range(6, 10):
        px(gr, x, 5, "l")
    for y in (6, 10):
        px(gr, 5, y, "l")
    px(gr, 10, 10, "o")
    px(gr, 10, 6, "o")
    return gr


def tex_coin(c):
    gr = g()
    cx, cy, r = 7.5, 7.5, 4.2
    for y in range(16):
        for x in range(16):
            d2 = (x - cx) ** 2 + (y - cy) ** 2
            if d2 <= r * r:
                px(gr, x, y, "a")
            elif d2 <= (r + 0.8) ** 2:
                px(gr, x, y, "o")
    for (x, y) in [(6, 5), (7, 4), (5, 6)]:
        px(gr, x, y, "l")
    return gr


def tex_card(c):
    gr = g()
    for y in range(4, 12):
        for x in range(3, 13):
            px(gr, x, y, "m")
    for x in range(3, 13):
        px(gr, x, 5, "a")
    for y in range(7, 10):
        for x in range(5, 8):
            px(gr, x, y, "l")
    for x in (9, 10, 11):
        px(gr, x, 8, "o")
    return gr


def tex_scrap(c):
    gr = g()
    import random
    rnd = random.Random(42)
    for _ in range(46):
        x = rnd.randint(3, 12)
        y = rnd.randint(4, 13)
        if abs(x - 8) + abs(y - 9) < 8:
            px(gr, x, y, "m")
    for _ in range(14):
        x = rnd.randint(3, 12)
        y = rnd.randint(4, 13)
        if gr[y][x] == "m":
            px(gr, x, y, "l")
        elif abs(x - 8) + abs(y - 9) < 8:
            px(gr, x, y, "o")
    return gr


ARCH = {
    "ingot": tex_ingot, "plate": tex_plate, "dust": tex_dust, "ball": tex_ball,
    "cell": tex_cell, "chip": tex_chip, "box": tex_box, "bars": tex_bars,
    "tool": tex_tool, "pellet": tex_pellet, "coin": tex_coin, "card": tex_card,
    "scrap": tex_scrap,
}

# id -> (archetype, {l,m,o,a,f,g}, en, ja)
TIN = (150, 155, 162)
STEEL = (140, 150, 165)
DARK = (40, 42, 46)
ITEMS = {
    # 回路・マシン
    "electronic_circuit": ("chip", {"m": (34, 100, 48), "a": (196, 118, 60), "l": (220, 220, 210), "o": DARK},
                           "Electronic Circuit", "電子回路"),
    "advanced_circuit": ("chip", {"m": (30, 78, 140), "a": (232, 190, 60), "l": (220, 225, 235), "o": DARK},
                         "Advanced Circuit", "発展回路"),
    "machine": ("box", {"m": STEEL, "a": (60, 62, 68), "o": (70, 74, 82), "l": (190, 198, 210)},
                "Machine Block", "マシンブロック"),
    "advanced_machine": ("box", {"m": (110, 118, 132), "a": (170, 60, 60), "o": (54, 58, 66), "l": (185, 195, 210)},
                         "Advanced Machine Block", "アドバンスドマシン"),
    # 素材・板
    "advanced_alloy": ("plate", {"m": (200, 185, 160), "l": (235, 225, 205), "o": (120, 108, 88), "a": (150, 138, 116)},
                       "Advanced Alloy", "合金板"),
    "mixed_metal_ingot": ("ingot", {"m": (170, 140, 120), "l": (215, 190, 170), "o": (105, 85, 70)},
                          "Mixed Metal Ingot", "合金インゴット"),
    "carbon_plate": ("plate", {"m": (38, 38, 44), "l": (70, 72, 80), "o": (20, 20, 24), "a": (56, 58, 66)},
                     "Carbon Plate", "カーボンプレート"),
    "raw_carbon_fible": ("bars", {"m": (44, 44, 50), "l": (66, 68, 76), "o": (24, 24, 28)},
                         "Raw Carbon Fiber", "炭素繊維"),
    "raw_carbon_mesh": ("plate", {"m": (52, 52, 60), "l": (78, 80, 90), "o": (28, 28, 34), "a": (40, 40, 48)},
                        "Raw Carbon Mesh", "炭素メッシュ"),
    "dense_copper_plate": ("plate", {"m": (184, 96, 56), "l": (222, 138, 90), "o": (110, 56, 32), "a": (148, 74, 42)},
                         "Dense Copper Plate", "銅板"),
    "iridium_ore": ("ball", {"m": (214, 214, 226), "l": (245, 245, 252), "o": (140, 140, 155)},
                    "Iridium Ore", "イリジウム鉱石"),
    "iridium_plate": ("plate", {"m": (226, 220, 235), "l": (250, 248, 255), "o": (150, 145, 165), "a": (190, 182, 205)},
                      "Iridium Plate", "イリジウムプレート"),
    "refined_uranium": ("ingot", {"m": (228, 140, 30), "l": (255, 185, 80), "o": (140, 82, 20)},
                        "Refined Uranium", "精製ウラン"),
    "rubber_sheet": ("plate", {"m": (52, 50, 54), "l": (74, 72, 78), "o": (30, 28, 32), "a": (42, 40, 44)},
                     "Rubber Sheet", "ラバーシート"),
    "iron_fence": ("bars", {"m": (168, 172, 178), "l": (205, 210, 218), "o": (100, 104, 110)},
                   "Iron Fence", "鉄の柵"),
    # 粉・球
    "clay_dust": ("dust", {"m": (164, 158, 148), "l": (198, 192, 182), "o": (104, 98, 90)},
                  "Clay Dust", "粘土の粉"),
    "coal_dust": ("dust", {"m": (34, 32, 34), "l": (62, 60, 62), "o": (16, 15, 16)},
                  "Coal Dust", "石炭の粉"),
    "small_pile_of_iron_dust": ("dust", {"m": (150, 150, 155), "l": (185, 185, 192), "o": (95, 95, 100)},
                                "Small Pile of Iron Dust", "小さな鉄の粉"),
    "bronze_dust": ("dust", {"m": (180, 118, 62), "l": (215, 155, 95), "o": (110, 70, 38)},
                    "Bronze Dust", "ブロンズの粉"),
    "coal_ball": ("ball", {"m": (38, 36, 38), "l": (66, 63, 66), "o": (18, 17, 18)},
                  "Coal Ball", "石炭の玉"),
    "compressed_coal_ball": ("ball", {"m": (24, 23, 26), "l": (48, 46, 52), "o": (12, 12, 14)},
                             "Compressed Coal Ball", "圧縮した石炭玉"),
    "h_coal": ("ball", {"m": (30, 38, 56), "l": (52, 64, 90), "o": (16, 20, 32)},
               "H.Coal", "圧縮した液化石炭"),
    "plantball": ("ball", {"m": (66, 130, 50), "l": (100, 168, 76), "o": (36, 78, 28)},
                  "Plantball", "植物の玉"),
    "compressed_plants": ("ball", {"m": (46, 96, 36), "l": (72, 130, 54), "o": (26, 56, 20)},
                          "Compressed Plants", "圧縮した植物の玉"),
    # セル (f=内容物色, g=上部空隙)
    "empty_cell": ("cell", {"l": (205, 210, 218), "m": TIN, "o": (95, 99, 106), "f": (168, 172, 178), "g": (120, 124, 130)},
                   "Empty Cell", "空のセル"),
    "water_cell": ("cell", {"l": (205, 210, 218), "m": TIN, "o": (95, 99, 106), "f": (54, 104, 220), "g": (140, 170, 230)},
                   "Water Cell", "水セル"),
    "lava_cell": ("cell", {"l": (205, 210, 218), "m": TIN, "o": (95, 99, 106), "f": (228, 110, 22), "g": (240, 160, 80)},
                  "Lava Cell", "溶岩セル"),
    "bio_cell": ("cell", {"l": (205, 210, 218), "m": TIN, "o": (95, 99, 106), "f": (104, 160, 56), "g": (150, 195, 105)},
                 "Bio Cell", "バイオセル"),
    "biofuel_cell": ("cell", {"l": (205, 210, 218), "m": TIN, "o": (95, 99, 106), "f": (150, 190, 40), "g": (190, 215, 90)},
                     "Biofuel Cell", "バイオ燃料セル"),
    "coalfuel_cell": ("cell", {"l": (205, 210, 218), "m": TIN, "o": (95, 99, 106), "f": (48, 42, 42), "g": (90, 82, 80)},
                      "Coalfuel Cell", "石炭燃料セル"),
    "h_coal_cell": ("cell", {"l": (205, 210, 218), "m": TIN, "o": (95, 99, 106), "f": (38, 48, 68), "g": (80, 95, 120)},
                    "H. Coal Cell", "液化石炭セル"),
    "electrolyzed_water_cell": ("cell", {"l": (205, 210, 218), "m": TIN, "o": (95, 99, 106), "f": (86, 196, 220), "g": (150, 220, 235)},
                                "Electrolyzed Water Cell", "電解水セル"),
    "hydration_cell": ("cell", {"l": (205, 210, 218), "m": TIN, "o": (95, 99, 106), "f": (36, 158, 138), "g": (90, 195, 175)},
                       "Hydration Cell", "保水剤セル"),
    "compressd_air_cell": ("cell", {"l": (205, 210, 218), "m": TIN, "o": (95, 99, 106), "f": (200, 218, 228), "g": (220, 232, 240)},
                           "Compressed Air Cell", "圧縮空気セル"),
    "cooling_cell": ("cell", {"l": (205, 210, 218), "m": TIN, "o": (95, 99, 106), "f": (130, 185, 240), "g": (175, 210, 245)},
                     "10K Coolant Cell", "冷却セル"),
    "uranium_cell": ("cell", {"l": (205, 210, 218), "m": TIN, "o": (95, 99, 106), "f": (228, 148, 30), "g": (245, 190, 95)},
                     "Uranium Cell", "ウランセル"),
    "near_depleted_uranium_cell": ("cell", {"l": (205, 210, 218), "m": TIN, "o": (95, 99, 106), "f": (150, 100, 42), "g": (185, 140, 80)},
                                   "Near-Depleted Uranium Cell", "準劣化ウランセル"),
    "depleted_isotope_cell": ("cell", {"l": (205, 210, 218), "m": TIN, "o": (95, 99, 106), "f": (120, 82, 50), "g": (155, 120, 82)},
                              "Depleted Isotope Cell", "劣化ウラン同位体セル"),
    "re_enriched_uranium_cell": ("cell", {"l": (205, 210, 218), "m": TIN, "o": (95, 99, 106), "f": (250, 190, 45), "g": (255, 220, 120)},
                                 "Re-Enriched Uranium Cell", "再濃縮ウランセル"),
    # 原子炉部品
    "integrated_heat_disperser": ("bars", {"m": (150, 92, 60), "l": (190, 130, 95), "o": (90, 55, 36)},
                                  "Integrated Heat Disperser", "ヒートディスペンサー"),
    "integrated_reactor_plating": ("plate", {"m": (170, 120, 80), "l": (210, 165, 120), "o": (105, 72, 46), "a": (140, 95, 60)},
                                   "Integrated Reactor Plating", "リアクタープレート"),
    "reactor_chamber": ("box", {"m": (160, 110, 70), "a": (70, 60, 55), "o": (95, 65, 42), "l": (200, 155, 110)},
                        "Reactor Chamber", "チャンバー"),
    # アップグレード
    "overclocker_upgrade": ("chip", {"m": (60, 60, 68), "a": (80, 190, 220), "l": (225, 225, 230), "o": DARK},
                            "Overclocker Upgrade", "オーバークロッカー"),
    "transformer_upgrade": ("chip", {"m": (60, 60, 68), "a": (230, 200, 60), "l": (225, 225, 230), "o": DARK},
                            "Transformer Upgrade", "トランスフォーマー"),
    "energy_storage_upgrade": ("chip", {"m": (60, 60, 68), "a": (215, 70, 60), "l": (225, 225, 230), "o": DARK},
                               "Energy Storage Upgrade", "エナジーストレージ"),
    "ejecter_upgrade": ("chip", {"m": (60, 60, 68), "a": (170, 90, 200), "l": (225, 225, 230), "o": DARK},
                        "Ejector Upgrade", "イジェクター"),
    # CF 関連
    "cf_pellet": ("pellet", {"m": (205, 205, 198), "l": (235, 235, 228), "o": (140, 140, 132)},
                  "CF Pellet", "CFペレット"),
    "cf_sprayer": ("tool", {"m": (140, 138, 130), "a": (200, 200, 192), "o": DARK, "l": (220, 218, 210)},
                   "CF Sprayer", "CFスプレー"),
    "cf_pack": ("box", {"m": (170, 150, 110), "a": (210, 210, 200), "o": (105, 90, 62), "l": (220, 205, 165)},
                "CF-Pack", "CFパック"),
    # その他
    "scrap": ("scrap", {"m": (120, 100, 82), "l": (170, 150, 120), "o": (70, 58, 46)},
              "Scrap", "スクラップ"),
    "scrap_box": ("box", {"m": (150, 128, 96), "a": (110, 92, 68), "o": (88, 74, 55), "l": (190, 168, 132)},
                  "Scrap Box", "スクラップ箱"),
    "industrial_credit": ("coin", {"a": (228, 190, 70), "l": (250, 225, 130), "o": (140, 112, 40)},
                          "Industrial Credit", "コイン"),
    "frequency_transmitter": ("tool", {"m": (90, 95, 105), "a": (220, 80, 70), "o": DARK, "l": (180, 185, 195)},
                              "Frequency Transmitter", "周波数送信機"),
    "inslation_cutter": ("tool", {"m": (175, 180, 190), "a": (110, 115, 125), "o": DARK, "l": (215, 220, 230)},
                         "Insulation Cutter", "カッター"),
    "treetap": ("tool", {"m": (160, 120, 70), "a": (120, 88, 48), "o": DARK, "l": (195, 155, 100)},
                "Treetap", "ツリータップ"),
    "empty_tfbp": ("card", {"m": (55, 80, 130), "a": (90, 200, 220), "l": (200, 210, 225), "o": DARK},
                   "Empty TFBP", "空のTFBP"),
}


def gen_item_assets():
    for iid, (arch, pal, _en, _ja) in ITEMS.items():
        wj(f"{A}/items/{iid}.json",
           {"model": {"type": "minecraft:model", "model": f"bcn:item/{iid}"}})
        wj(f"{A}/models/item/{iid}.json",
           {"parent": "item/generated", "textures": {"layer0": f"bcn:item/{iid}"}})
        colors = {k: rgba(v) for k, v in pal.items()}
        grid = ARCH[arch](None)
        png16(f"{A}/textures/item/{iid}.png", ["".join(r) for r in grid], colors)


# ---------- レシピ ----------

def shaped(name, pattern, key, result, count=1):
    wj(f"{D}/bcn/recipe/{name}.json", {
        "type": "minecraft:crafting_shaped",
        "category": "misc",
        "key": key,
        "pattern": pattern,
        "result": {"id": result, "count": count},
    })


def shapeless(name, ingredients, result, count=1):
    wj(f"{D}/bcn/recipe/{name}.json", {
        "type": "minecraft:crafting_shapeless",
        "category": "misc",
        "ingredients": ingredients,
        "result": {"id": result, "count": count},
    })


def gen_recipes():
    ST, CU, CB = "bcn:steel_ingot", "bcn:cable_copper", "minecraft:copper_ingot"
    # 回路・マシン (公式: 銅ケーブル6+レッドストーン2+精錬鉄 / RSR+LSL+GSG+回路 / 精錬鉄8 / 炭素+合金+マシン)
    shaped("electronic_circuit", ["CCC", "RIR", "CCC"],
           {"C": CU, "R": "minecraft:redstone", "I": ST}, "bcn:electronic_circuit")
    shaped("advanced_circuit", ["RGR", "LCL", "RGR"],
           {"R": "minecraft:redstone", "G": "minecraft:glowstone_dust",
            "L": "minecraft:lapis_lazuli", "C": "bcn:electronic_circuit"}, "bcn:advanced_circuit")
    shaped("machine", ["XXX", "X X", "XXX"], {"X": ST}, "bcn:machine")
    shaped("advanced_machine", [" X ", "YCY", " X "],
           {"X": "bcn:carbon_plate", "Y": "bcn:advanced_alloy", "C": "bcn:machine"}, "bcn:advanced_machine")
    # 素材・板
    shaped("mixed_metal_ingot", ["III", "BBB", "TTT"],
           {"I": ST, "B": "bcn:bronze_ingot", "T": "bcn:tin_ingot"}, "bcn:mixed_metal_ingot", 2)
    shaped("iridium_plate", ["IAI", "ADA", "IAI"],
           {"I": "bcn:iridium_ore", "A": "bcn:advanced_alloy", "D": "minecraft:diamond"}, "bcn:iridium_plate")
    shaped("rubber_sheet", ["RRR", "RRR"], {"R": "bcn:rubber"}, "bcn:rubber_sheet", 3)
    shaped("iron_fence", ["III", "III"], {"I": ST}, "bcn:iron_fence", 12)
    # 粉・球
    shaped("coal_ball", ["CCC", "CFC", "CCC"],
           {"C": "bcn:coal_dust", "F": "minecraft:flint"}, "bcn:coal_ball")
    shaped("coal_chunk_from_obsidian", ["CCC", "COC", "CCC"],
           {"C": "bcn:compressed_coal_ball", "O": "minecraft:obsidian"}, "bcn:coal_chunk")
    shaped("coal_chunk_from_bricks", ["CCC", "COC", "CCC"],
           {"C": "bcn:compressed_coal_ball", "O": "minecraft:bricks"}, "bcn:coal_chunk")
    shapeless("bronze_dust", ["bcn:tin_dust", "bcn:copper_dust", "bcn:copper_dust", "bcn:copper_dust"],
              "bcn:bronze_dust", 4)
    shaped("small_pile_of_iron_dust", ["CTC", "TCT", "CTC"],
           {"C": "bcn:copper_dust", "T": "bcn:tin_dust"}, "bcn:small_pile_of_iron_dust", 2)
    shapeless("iron_dust_from_small_pile", ["bcn:small_pile_of_iron_dust", "bcn:small_pile_of_iron_dust"],
              "bcn:iron_dust")
    shaped("plantball_from_saplings", ["PPP", "P P", "PPP"],
           {"P": "#minecraft:saplings"}, "bcn:plantball", 2)
    shaped("plantball_from_crops", ["PPP", "P P", "PPP"],
           {"P": "minecraft:wheat"}, "bcn:plantball")
    shaped("plantball_from_leaves", ["PPP", "P P", "PPP"],
           {"P": "#minecraft:leaves"}, "bcn:plantball")
    shaped("raw_carbon_fible", ["CC", "CC"], {"C": "bcn:coal_dust"}, "bcn:raw_carbon_fible")
    shapeless("raw_carbon_mesh", ["bcn:raw_carbon_fible", "bcn:raw_carbon_fible"], "bcn:raw_carbon_mesh")
    # セル
    shaped("empty_cell", [" T ", "T T", " T "], {"T": "bcn:tin_ingot"}, "bcn:empty_cell", 16)
    shapeless("water_cell", ["bcn:empty_cell", "minecraft:water_bucket"], "bcn:water_cell")
    shapeless("lava_cell", ["bcn:empty_cell", "minecraft:lava_bucket"], "bcn:lava_cell")
    shapeless("bio_cell", ["bcn:empty_cell", "bcn:compressed_plants"], "bcn:bio_cell")
    shapeless("h_coal_cell", ["bcn:empty_cell", "bcn:h_coal"], "bcn:h_coal_cell")
    shapeless("hydrated_coal_from_dust", ["bcn:coal_dust", "minecraft:water_bucket"], "bcn:hydrated_coal")
    shaped("hydrated_coal_mass", ["CCC", "CWC", "CCC"],
           {"C": "bcn:coal_dust", "W": "minecraft:water_bucket"}, "bcn:hydrated_coal", 8)
    shaped("cooling_cell", [" T ", "TWT", " T "],
           {"T": "bcn:tin_ingot", "W": "bcn:water_cell"}, "bcn:cooling_cell")
    # ウランセル系 (cell_empty + 精製ウラン / 劣化系チェイン)
    shapeless("uranium_cell", ["bcn:empty_cell", "bcn:refined_uranium"], "bcn:uranium_cell")
    shaped("near_depleted_uranium_cell", ["XXX", "XYX", "XXX"],
           {"X": "bcn:empty_cell", "Y": "bcn:refined_uranium"}, "bcn:near_depleted_uranium_cell", 8)
    shapeless("depleted_isotope_cell", ["bcn:near_depleted_uranium_cell", "bcn:coal_dust"],
              "bcn:depleted_isotope_cell")
    shapeless("re_enriched_uranium_cell", ["bcn:depleted_isotope_cell", "bcn:coal_dust"],
              "bcn:re_enriched_uranium_cell")
    shapeless("uranium_cell_from_re_enriched", ["bcn:re_enriched_uranium_cell", "bcn:coal_dust"],
              "bcn:uranium_cell")
    # 原子炉部品
    shapeless("integrated_reactor_plating", ["bcn:dense_copper_plate", "bcn:advanced_alloy"],
              "bcn:integrated_reactor_plating")
    shaped("reactor_chamber", [" X ", "XYX", " X "],
           {"X": "bcn:dense_copper_plate", "Y": "bcn:machine"}, "bcn:reactor_chamber")
    shaped("integrated_heat_disperser", ["I#I", "# #", "I#I"],
           {"I": ST, "#": "minecraft:iron_bars"}, "bcn:integrated_heat_disperser")
    # アップグレード
    shaped("overclocker_upgrade", ["CCC", "WEW"],
           {"C": "bcn:cooling_cell", "W": CU, "E": "bcn:electronic_circuit"}, "bcn:overclocker_upgrade")
    shaped("transformer_upgrade", ["GGG", "WTW", "GEG"],
           {"G": "minecraft:glass", "W": "bcn:cable_gold_2x", "T": "bcn:transformer_mv",
            "E": "bcn:electronic_circuit"}, "bcn:transformer_upgrade")
    shaped("energy_storage_upgrade", ["www", "WBW", "wEw"],
           {"w": "#minecraft:planks", "W": CU, "B": "bcn:re_battery",
            "E": "bcn:electronic_circuit"}, "bcn:energy_storage_upgrade")
    shapeless("ejecter_upgrade", ["minecraft:piston", "minecraft:piston", "bcn:electronic_circuit",
                                  CU, CU, "minecraft:hopper"], "bcn:ejecter_upgrade")
    # CF 関連
    shaped("cf_sprayer", ["SS ", "Ss ", "  S"],
           {"S": "minecraft:cobblestone", "s": "minecraft:stick"}, "bcn:cf_sprayer")
    shaped("cf_pack", ["SCS", "FTF", "F F"],
           {"S": "bcn:cf_sprayer", "C": "bcn:electronic_circuit",
            "F": "bcn:fuel_can", "T": "bcn:tin_ingot"}, "bcn:cf_pack")
    # その他
    shaped("scrap_box", ["SSS", "SSS", "SSS"], {"S": "bcn:scrap"}, "bcn:scrap_box")
    shaped("empty_tfbp", [" C ", " A ", "R R"],
           {"C": "bcn:electronic_circuit", "A": "bcn:advanced_circuit",
            "R": "minecraft:redstone"}, "bcn:empty_tfbp")
    shapeless("frequency_transmitter", ["bcn:electronic_circuit", CU], "bcn:frequency_transmitter")
    shaped("inslation_cutter", ["A A", " A ", "I I"],
           {"A": ST, "I": "minecraft:iron_ingot"}, "bcn:inslation_cutter")
    shaped("treetap", [" P ", "PPP", "P  "], {"P": "#minecraft:planks"}, "bcn:treetap")
    shapeless("industrial_credit", [ST], "bcn:industrial_credit", 8)
    # バニラ代替レシピ (IC2 の既存アイテム追加レシピ)
    shaped("bucket_from_tin", ["T T", " T "], {"T": "bcn:tin_ingot"}, "minecraft:bucket")
    shaped("rail_from_bronze", ["B B", "BsB", "B B"],
           {"B": "bcn:bronze_ingot", "s": "minecraft:stick"}, "minecraft:rail", 8)
    shaped("piston_from_bronze", ["XXX", "YCY", "YVY"],
           {"X": "#minecraft:planks", "Y": "minecraft:cobblestone",
            "C": "bcn:bronze_ingot", "V": "minecraft:redstone"}, "minecraft:piston")
    shaped("gunpowder_from_dusts", ["RCR", "CRC", "RCR"],
           {"R": "minecraft:redstone", "C": "bcn:coal_dust"}, "minecraft:gunpowder", 3)
    shaped("glowstone_dust_from_dusts", ["RGR", "GRG", "RGR"],
           {"R": "minecraft:redstone", "G": "bcn:gold_dust"}, "minecraft:glowstone_dust")
    shapeless("obsidian_from_cells", ["bcn:water_cell", "bcn:water_cell",
                                      "bcn:lava_cell", "bcn:lava_cell"], "minecraft:obsidian")
    shaped("torch_from_rubber", ["R", "S"], {"R": "bcn:rubber", "S": "minecraft:stick"},
           "minecraft:torch", 4)
    shapeless("sticky_piston_from_rubber", ["minecraft:piston", "bcn:rubber"], "minecraft:sticky_piston")


# ---------- fragments ----------

def gen_fragment():
    lang_en = {}
    lang_ja = {}
    for iid, (_a, _p, en, ja) in ITEMS.items():
        lang_en[f"item.bcn.{iid}"] = en
        lang_ja[f"item.bcn.{iid}"] = ja

    item_tags = {
        "c:dusts/coal": ["bcn:coal_dust"],
        "c:dusts/clay": ["bcn:clay_dust"],
        "c:dusts/bronze": ["bcn:bronze_dust"],
        "c:dusts/iron": ["bcn:iron_dust"],
        "c:dusts/copper": ["bcn:copper_dust"],
        "c:dusts/tin": ["bcn:tin_dust"],
        "c:dusts/gold": ["bcn:gold_dust"],
        "c:ingots/bronze": ["bcn:bronze_ingot"],
        "c:ingots/uranium": ["bcn:uranium_ingot", "bcn:refined_uranium"],
    }

    T, MJ = 400, 4.0
    processing = {
        "macerator": [
            {"in": [["minecraft:clay", 1]], "out": ["bcn:clay_dust", 2], "ticks": T, "mj_per_tick": MJ},
            {"in": [["minecraft:coal_ore", 1]], "out": ["bcn:coal_dust", 2], "ticks": T, "mj_per_tick": MJ},
            {"in": [["minecraft:deepslate_coal_ore", 1]], "out": ["bcn:coal_dust", 2], "ticks": T, "mj_per_tick": MJ},
            {"in": [["minecraft:coal_block", 1]], "out": ["bcn:coal_dust", 9], "ticks": T, "mj_per_tick": MJ},
            {"in": [["bcn:bronze_ingot", 1]], "out": ["bcn:bronze_dust", 1], "ticks": T, "mj_per_tick": MJ},
            {"in": [["bcn:steel_ingot", 1]], "out": ["bcn:iron_dust", 1], "ticks": T, "mj_per_tick": MJ},
            {"in": [["bcn:plantball", 1]], "out": ["minecraft:dirt", 8], "ticks": T, "mj_per_tick": MJ},
            {"in": [["minecraft:glowstone", 1]], "out": ["minecraft:glowstone_dust", 4], "ticks": T, "mj_per_tick": MJ},
        ],
        "compressor": [
            {"in": [["bcn:mixed_metal_ingot", 1]], "out": ["bcn:advanced_alloy", 1], "ticks": T, "mj_per_tick": MJ},
            {"in": [["bcn:raw_carbon_mesh", 1]], "out": ["bcn:carbon_plate", 1], "ticks": T, "mj_per_tick": MJ},
            {"in": [["bcn:coal_ball", 1]], "out": ["bcn:compressed_coal_ball", 1], "ticks": T, "mj_per_tick": MJ},
            {"in": [["bcn:plantball", 1]], "out": ["bcn:compressed_plants", 1], "ticks": T, "mj_per_tick": MJ},
            {"in": [["bcn:hydrated_coal", 1]], "out": ["bcn:h_coal", 1], "ticks": T, "mj_per_tick": MJ},
            {"in": [["minecraft:copper_ingot", 8]], "out": ["bcn:dense_copper_plate", 1], "ticks": T, "mj_per_tick": MJ},
            {"in": [["bcn:empty_cell", 1]], "out": ["bcn:compressd_air_cell", 1], "ticks": T, "mj_per_tick": MJ},
            {"in": [["bcn:raw_uranium", 1]], "out": ["bcn:refined_uranium", 1], "ticks": T, "mj_per_tick": MJ},
            {"in": [["bcn:uranium_ore", 1]], "out": ["bcn:refined_uranium", 1], "ticks": T, "mj_per_tick": MJ},
            {"in": [["bcn:clay_dust", 2]], "out": ["bcn:cf_pellet", 1], "ticks": T, "mj_per_tick": MJ},
        ],
        "extractor": [
            {"in": [["bcn:bio_cell", 1]], "out": ["bcn:biofuel_cell", 1], "ticks": T, "mj_per_tick": MJ},
            {"in": [["bcn:h_coal_cell", 1]], "out": ["bcn:coalfuel_cell", 1], "ticks": T, "mj_per_tick": MJ},
            {"in": [["bcn:water_cell", 1]], "out": ["bcn:hydration_cell", 1], "ticks": T, "mj_per_tick": MJ},
            {"in": [["bcn:hydration_cell", 1]], "out": ["bcn:water_cell", 1], "ticks": T, "mj_per_tick": MJ},
            {"in": [["minecraft:cobblestone", 1]], "out": ["bcn:scrap", 1], "ticks": T, "mj_per_tick": MJ},
        ],
        "canner": [
            {"in": [["bcn:empty_cell", 1], ["minecraft:water_bucket", 1]],
             "out": ["bcn:water_cell", 1], "ticks": T, "mj_per_tick": MJ},
            {"in": [["bcn:empty_cell", 1], ["minecraft:lava_bucket", 1]],
             "out": ["bcn:lava_cell", 1], "ticks": T, "mj_per_tick": MJ},
            {"in": [["bcn:empty_cell", 1], ["bcn:compressed_plants", 1]],
             "out": ["bcn:bio_cell", 1], "ticks": T, "mj_per_tick": MJ},
            {"in": [["bcn:empty_cell", 1], ["bcn:h_coal", 1]],
             "out": ["bcn:h_coal_cell", 1], "ticks": T, "mj_per_tick": MJ},
            {"in": [["bcn:water_cell", 1], ["bcn:su_battery", 1]],
             "out": ["bcn:electrolyzed_water_cell", 1], "ticks": T, "mj_per_tick": MJ},
        ],
    }

    wj(FRAG, {
        "lang_en": lang_en,
        "lang_ja": lang_ja,
        "item_tags": item_tags,
        "processing": processing,
    })


if __name__ == "__main__":
    gen_item_assets()
    gen_recipes()
    gen_fragment()
    print(f"written: {written} files")
