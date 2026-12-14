# task-221 報告: BCN IC2 素材, 中間部品, セル系

* 結果: 成功
* ビルド: `gradle build` BUILD SUCCESSFUL (並行タスクのコード確定後に全体ビルド通過を確認. jar に `BcnIc2Mats.class`, 本タスクの items/models/textures/recipes, merge 済み lang が全て同梱されることを確認)
* 変更点:
  * `item/BcnIc2Mats.java` に 55 件登録 (回路/マシン 4, 素材, 板 11, 粉, 球 9, セル 15 (stacksTo 16), 原子炉部品 3, アップグレード 4, CF 系 3, その他 6). `industrial_credit` は BcnIc2Extra (task-224) が同名で登録済みのため二重登録防止で本クラスからは除外
  * `tools/gen_ic2_mats.py` 新規: `assets/bcn/items/`, `models/item/`, `textures/item/` に 56 件ずつ生成 (16x16 簡易アイコン, zlib/struct 素朴 PNG), `data/bcn/recipe/` に 55 件のクラフトレシピ生成 (recipes_export.json の公式レシピを `c:` タグや具体 id に置換)
  * `tools/fragments/task-221.json` 新規: lang en/ja 各 56 件, item_tags 9 件, processing 追記 (macerator 8, compressor 10, extractor 5, canner 5)
  * 並行エージェントが `tools/merge_fragments.py` を既に実行しており, lang, tags, processing は本体 merge 済みの状態を確認
* 判明したこと:
  * processing レシピは "リスト先頭マッチ" のため, 既存 `coal→coal_chunk` と衝突する `coal→coal_dust` は追加せず `coal_ore`/`deepslate_coal_ore`/`coal_block` 経由で `coal_dust` を供給する形にした
  * task-222/223/224 側のレシピが `bcn:electronic_circuit`/`bcn:machine`/`bcn:advanced_alloy` 等の doc id そのままを参照しており, 本タスクの登録 id と整合している
  * task-222 側はブロック版を `bcn:ic2_machine`/`bcn:ic2_advanced_machine` で登録している様子で, `bcn:machine`/`bcn:advanced_machine` アイテムとは共存可能
* 未解決, 要判断:
  * `bcn:scrap` の供給元は暫定で extractor `cobblestone→scrap` (recycler 本体は task-222 側管轄)
  * `bcn:electrolyzed_water_cell` は暫定で canner `water_cell + su_battery` (電解槽 machine 未実装のため)
  * `cf_pellet` の製造は暫定で compressor `clay_dust x2` (本家は水との混練)

## 完了 doc id 一覧

### 新規登録 (BcnIc2Mats)

| doc id | 登録 ID | 備考 |
| --- | --- | --- |
| `bcn:electronic_circuit` | `bcn:electronic_circuit` | 銅ケーブル6+redstone2+精錬鉄 (公式) |
| `bcn:advanced_circuit` | `bcn:advanced_circuit` | 回路+redstone4+glowstone2+lapis2 (公式) |
| `bcn:machine` | `bcn:machine` | 精錬鉄8 囲み. アイテム登録のみ |
| `bcn:advanced_machine` | `bcn:advanced_machine` | carbon_plate2+alloy2+machine |
| `bcn:advanced_alloy` | `bcn:advanced_alloy` | compressor: mixed_metal_ingot→板 |
| `bcn:mixed_metal_ingot` | `bcn:mixed_metal_ingot` | 精錬鉄+bronze+錫 各3→x2 |
| `bcn:carbon_plate` | `bcn:carbon_plate` | compressor: raw_carbon_mesh→板 |
| `bcn:raw_carbon_fible` | `bcn:raw_carbon_fible` | coal_dust x4. 派生 `bcn:raw_carbon_mesh` も登録 |
| `bcn:dense_copper_plate` | `bcn:dense_copper_plate` | compressor: 銅ingot x8 |
| `bcn:iridium_ore` | `bcn:iridium_ore` | アイテムとして登録 |
| `bcn:iridium_plate` | `bcn:iridium_plate` | iridium_ore4+alloy4+diamond (公式) |
| `bcn:refined_uranium` | `bcn:refined_uranium` | compressor: raw_uranium/uranium_ore. `c:ingots/uranium` tag 追加 |
| `bcn:rubber_sheet` | `bcn:rubber_sheet` | rubber x6→x3 |
| `bcn:iron_fence` | `bcn:iron_fence` | 精錬鉄6→x12. アイテム登録のみ |
| `bcn:clay_dust` | `bcn:clay_dust` | macerator: clay→x2 |
| `bcn:coal_dust` | `bcn:coal_dust` | macerator: coal ore 系 |
| `bcn:small_pile_of_iron_dust` | `bcn:small_pile_of_iron_dust` | 銅粉5+錫粉4→x2, x2→iron_dust |
| `bcn:bronze_dust` | `bcn:bronze_dust` | 錫粉1+銅粉3→x4 (公式) |
| `bcn:coal_ball` | `bcn:coal_ball` | coal_dust8+flint (公式) |
| `bcn:compressed_coal_ball` | `bcn:compressed_coal_ball` | compressor |
| `bcn:h_coal` | `bcn:h_coal` | compressor: hydrated_coal |
| `bcn:plantball` | `bcn:plantball` | 苗木8→x2, 小麦/葉8→x1 |
| `bcn:compressed_plants` | `bcn:compressed_plants` | compressor: plantball |
| `bcn:empty_cell` | `bcn:empty_cell` | 錫4→x16 |
| `bcn:water_cell` | `bcn:water_cell` | empty+水バケツ / canner |
| `bcn:lava_cell` | `bcn:lava_cell` | empty+溶岩バケツ / canner |
| `bcn:bio_cell` | `bcn:bio_cell` | empty+compressed_plants / canner |
| `bcn:biofuel_cell` | `bcn:biofuel_cell` | extractor: bio_cell (公式) |
| `bcn:coalfuel_cell` | `bcn:coalfuel_cell` | extractor: h_coal_cell (公式) |
| `bcn:h_coal_cell` | `bcn:h_coal_cell` | empty+h_coal / canner |
| `bcn:electrolyzed_water_cell` | `bcn:electrolyzed_water_cell` | canner: water_cell+su_battery (暫定) |
| `bcn:hydration_cell` | `bcn:hydration_cell` | extractor: water_cell (公式) |
| `bcn:compressd_air_cell` | `bcn:compressd_air_cell` | compressor: empty_cell (公式) |
| `bcn:cooling_cell` | `bcn:cooling_cell` | 錫4+water_cell (公式 10K冷却セル) |
| `bcn:uranium_cell` | `bcn:uranium_cell` | empty+refined_uranium, re_enriched+coal_dust |
| `bcn:near_depleted_uranium_cell` | `bcn:near_depleted_uranium_cell` | 空セル8+精製ウラン→x8 (公式) |
| `bcn:depleted_isotope_cell` | `bcn:depleted_isotope_cell` | near_depleted+coal_dust |
| `bcn:re_enriched_uranium_cell` | `bcn:re_enriched_uranium_cell` | isotope+coal_dust |
| `bcn:integrated_heat_disperser` | `bcn:integrated_heat_disperser` | 精錬鉄4+鉄格子4 (公式 heat_vent) |
| `bcn:integrated_reactor_plating` | `bcn:integrated_reactor_plating` | dense_copper+alloy 不定形 (公式) |
| `bcn:reactor_chamber` | `bcn:reactor_chamber` | dense_copper4+machine. アイテム登録のみ |
| `bcn:overclocker_upgrade` | `bcn:overclocker_upgrade` | cooling_cell3+銅ケーブル2+回路 |
| `bcn:transformer_upgrade` | `bcn:transformer_upgrade` | ガラス5+金2xケーブル2+transformer_mv+回路 |
| `bcn:energy_storage_upgrade` | `bcn:energy_storage_upgrade` | 木材5+銅ケーブル2+re_battery+回路 |
| `bcn:ejecter_upgrade` | `bcn:ejecter_upgrade` | ピストン2+回路+銅ケーブル2+ホッパー (wiki) |
| `bcn:cf_pellet` | `bcn:cf_pellet` | compressor: clay_dust x2 (暫定) |
| `bcn:cf_sprayer` | `bcn:cf_sprayer` | 丸石4+棒 (公式) |
| `bcn:cf_pack` | `bcn:cf_pack` | sprayer2+回路+fuel_can4+錫 (公式) |
| `bcn:scrap` | `bcn:scrap` | extractor: cobblestone→scrap (暫定) |
| `bcn:scrap_box` | `bcn:scrap_box` | scrap x9 (公式) |
| `bcn:frequency_transmitter` | `bcn:frequency_transmitter` | 回路+銅ケーブル 不定形 (公式) |
| `bcn:inslation_cutter` | `bcn:inslation_cutter` | 精錬鉄3+鉄2 (公式 cutter) |
| `bcn:treetap` | `bcn:treetap` | 木材5 (公式) |
| `bcn:empty_tfbp` | `bcn:empty_tfbp` | 回路+発展回路+redstone2 (公式) |

### 既存実装へのマッピング (新規登録なし)

| doc id | 充足先 |
| --- | --- |
| `bcn:industrial_credit` | `bcn:industrial_credit` (BcnIc2Extra / task-224 が登録. 本タスクはレシピとアセットのみ提供) |
| `bcn:hydrated_coal_dust` | `bcn:hydrated_coal` (既存. coal_dust+水バケツ の追加レシピ 2 件を提供) |
| `bcn:food_can` | `bcn:canned_food` (既存. canner で製造可) |
| `bcn:bronze_dusts` | `bcn:bronze_dust` (doc の重複エントリ. 同一アイテムで充足) |

### バニラ/作物充足 (新規登録なし, 追加レシピのものは括弧書き)

| doc id | 充足先 |
| --- | --- |
| `bcn:bucket` | `minecraft:bucket` (錫3 レシピ追加) |
| `bcn:growstone_dusts` | `minecraft:glowstone_dust` (redstone5+gold_dust4 レシピ追加) |
| `bcn:gunpowder` | `minecraft:gunpowder` (redstone5+coal_dust4 レシピ追加) |
| `bcn:obsidian` | `minecraft:obsidian` (水セル2+溶岩セル2 レシピ追加) |
| `bcn:piston` | `minecraft:piston` (bronze 版レシピ追加) |
| `bcn:sticky_piston` | `minecraft:sticky_piston` (piston+rubber, 樹脂代替) |
| `bcn:rail` | `minecraft:rail` (bronze6+棒→x8 レシピ追加) |
| `bcn:torch` | `minecraft:torch` (rubber+棒→x4, 樹脂代替) |
| `bcn:diamond` | `minecraft:diamond` (既存 compressor `coal_chunk→diamond` で充足) |
| `bcn:jungle_wood` / `bcn:jungle_wooden_planks` | vanilla jungle_log / jungle_planks |
| `bcn:melon` / `bcn:wheat` / `bcn:sugar_canes` / `bcn:cocoa` / `bcn:pumpkin` / `bcn:nether_wart` / `bcn:weed` | vanilla と既存作物種で充足 (task-224 管轄の crop 側) |
| `bcn:flower` / `bcn:rose` / `bcn:mushroom` | task-224 が作物種として登録済み |
