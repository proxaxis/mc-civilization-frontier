# task-225 報告: BCN Project:Red 素材・ウェハー・IC 素子・宝石ツール・配線

## 結果

- gradle build BUILD SUCCESSFUL
- `item/BcnPrParts.java` を新規実装し, ブロック 24 + 独立アイテム 68 の計 92 id を登録. `init()` は `BuildCraftNeo` から既存の呼出で起動 (worldgen + UseBlockCallback 登録)
- 新規クラス: `item/IcCellItem.java` (cell 種別 + 入出力マスク保持), `item/BcnSickleItem.java` (5x5x1 作物・葉範囲破壊クワ), `item/BcnAthameItem.java` (エンダーマン特効の銀剣), `worldgen/BcnPrWorldgen.java` (green_sapphire_ore の `BiomeModifications.addFeature`, `BcnWorldgen.addOverworldOres` と同型)
- assets: items 92, models/item 68 + textures/item 68, models/block 27, blockstates 28 を新規生成
- data: recipe 81 件 (cell 各種, ウェハー, ツール, 絶縁ワイヤー再染色 16 色 `#bcn:insulated_wires` 使用, framed 系等), loot_table/blocks 28 件, worldgen feature/placed_feature 各 1 件 (`green_sapphire_ore`, ruby_ore/electrotine_ore と同型)
- fragments: `tools/fragments/task-225.json` に lang_en/lang_ja 各 92 キー, block_tags 4 タグ (mineable/pickaxe 24, needs_iron_tool 2, c:ores/green_sapphire 2, c:ores 1), item_tags 4 タグ (c:gems/green_sapphire, c:ingots/red_alloy, c:ingots/electrotine_alloy, c:dusts/redstone), processing.alloy_smelter 12 レシピを記述. `tools/merge_fragments.py` 実行済みで冪等 0 追加 (内容は既に本体へ反映済みを確認)
- 共有ファイル (BcnItems/BcnBlocks/BcnWorldgen/lang/processing/tags 等) の直接編集なし. BuildCraftNeo の init 呼出行のみ既存のものを利用

## ic_gate 紐付け状況

- `BcnIcGateBlock.useItemOn` は `BcnGateBlock` の BlockItem (gate_and 等) しか受け付けず, 同クラスは編集禁止のため, `BcnPrParts.init()` で Fabric `UseBlockCallback` を登録し `IcCellItem` を `IcGateBlockEntity.cells()` へ横から挿入する方式を採用 (`BcnPrParts.java` `onUseIcGateWithCell`)
- `IcGateBlockEntity.Cell` の真理値表が対応する type は `not/buffer/or/nor/and/nand/xor/xnor/rs_latch/t_latch` の 10 種. 以下の 11 cell は挿入後に実際に回路として動作する: not_cell, invert_cell (type "not" へマップ), buffer_cell, or_cell, nor_cell, and_cell, nand_cell, xor_cell, xnor_cell, rs_latch_cell (type "rs_latch"), toggle_latch (type "t_latch")
- 残り 20 cell (null_cell, stacking_latch, transparent_latch, pulse_former, repeater, randomizer, comparator, counter, multiplexer, redstone_sequencer, redstone_timer, state_cell, synchronizer, light_sensor, rain_sensor, segment_display, bus_transceiver, bus_randomizer, bus_converter, bus_input_panel) は挿入・NBT 永続化・inMask/outMask/src の保持までは動作するが, `truth()` の `default -> false` により出力は常時 OFF のイナート状態. 個別ロジック実装は `IcGateBlockEntity` 側の拡張タスクへ引継ぎ

## 完了 doc id (新規登録)

| doc id | 登録 ID | 備考 |
| --- | --- | --- |
| `bcn:green_sapphire` | `bcn:green_sapphire` | peridot の別名役 (RP2 で green sapphire = peridot 相当). c:gems/green_sapphire タグ付与 |
| `bcn:green_sapphire_ore` | `bcn:green_sapphire_ore` + `bcn:deepslate_green_sapphire_ore` | worldgen feature/placed_feature + `BcnPrWorldgen` で overworld 生成. ルートは electrotine/ruby と同型 |
| `bcn:blue_alloy_wire` | `bcn:blue_alloy_wire` (BcnWireBlock) | 青電力は未実装のため既存 RS 伝播ロジックを共有する暫定仕様 |
| `bcn:framed_red_alloy_wire` | `bcn:framed_red_alloy_wire` | 簡易ブロック (信号伝播ロジックなし) |
| `bcn:framed_insulated_wire` | `bcn:framed_insulated_wire_<16色>` | 簡易ブロック 16 色 |
| `bcn:framed_bundled_cable` | `bcn:framed_bundled_cable` | 簡易ブロック |
| `bcn:jacketed_bluewire` | `bcn:jacketed_bluewire` | 簡易ブロック |
| `bcn:tube_frame` | `bcn:tube_frame` | パイプ兼用フレーム (簡易ブロック) |
| `bcn:redstone_tube_frame` | `bcn:redstone_tube_frame` | 同上 |
| `bcn:stone_wafer` | `bcn:stone_wafer` | ITEMS.md の plate 相当として別名登録 |
| `bcn:stone_wire` | `bcn:stone_wire` | conductive_plate 相当 |
| `bcn:stone_redwire` | `bcn:stone_redwire` | wired_plate 相当 |
| `bcn:stone_bundle` | `bcn:stone_bundle` | bundled_plate 相当 |
| `bcn:silicon_wafer` | `bcn:silicon_wafer` | silicon 相当 |
| `bcn:red_doped_wafer` | `bcn:red_doped_wafer` | infused_silicon 相当 |
| `bcn:blue_doped_wafer` | `bcn:blue_doped_wafer` | electro_silicon 相当 |
| `bcn:red_alloy_wire` | `bcn:red_alloy_wire` | redwire ブロック相当のアイテム |
| `bcn:stone_rod` | `bcn:stone_rod` | 石の棒 |
| `bcn:stone_saw` | `bcn:stone_saw` (BcnHandsawItem) | 石ノコ |
| `bcn:wool_card` | `bcn:wool_card` | 耐久 64, 羊毛 + カードで糸 4 つのレシピ |
| `bcn:fine_copper_wire` | `bcn:fine_copper_wire` | 銅細線. alloy_smelter で銅へ還元可 |
| `bcn:fine_iron_wire` | `bcn:fine_iron_wire` | 鉄細線. 同上 |
| `bcn:hollow_cover` | `bcn:hollow_cover` | 中空カバー |
| `bcn:sickcle` | `bcn:sickcle` (BcnSickleItem) | 5x5x1 の作物・葉範囲破壊 |
| `bcn:athame` | `bcn:athame` (BcnAthameItem) | 銀剣. エンダーマンへ大ダメージ, それ以外は素手並み |
| `bcn:ruby_tools` | `bcn:ruby_{sword,pickaxe,axe,shovel,hoe}` | 宝石ツール (耐久 500, 採掘速度 8.0, 鉄相当採掘可, 修繕 `c:gems/ruby`) |
| `bcn:sapphire_tools` | `bcn:sapphire_*` 5 種 | 同上 |
| `bcn:green_sapphire_tools` | `bcn:green_sapphire_*` 5 種 | 同上 |
| `bcn:peridot_tools` | `bcn:peridot_*` 5 種 | 同上 |
| `bcn:and_cell` | `bcn:and_cell` | 機能する cell (type "and") |
| `bcn:invert_cell` | `bcn:invert_cell` | 機能する cell (type "not") |
| `bcn:null_cell` | `bcn:null_cell` | イナート (未対応 type) |
| `bcn:buffer_cell` | `bcn:buffer_cell` | 機能する cell |
| `bcn:or_cell` / `bcn:nand_cell` / `bcn:nor_cell` / `bcn:xor_cell` / `bcn:xnor_cell` / `bcn:not_cell` | 同名 | 機能する cell |
| `bcn:stacking_latch` / `bcn:transparent_latch` | 同名 | イナート |
| `bcn:toggle_latch` / `bcn:rs_latch_cell` | 同名 | 機能する cell (t_latch / rs_latch) |
| `bcn:pulse_former` / `bcn:repeater` / `bcn:randomizer` / `bcn:comparator` / `bcn:counter` | 同名 | イナート |
| `bcn:multiplexer` / `bcn:state_cell` / `bcn:synchronizer` | 同名 | イナート |
| `bcn:redstone_timer` / `bcn:redstone_sequencer` | 同名 | ITEMS.md の timer/sequencer 相当, イナート |
| `bcn:light_sensor` / `bcn:rain_sensor` | 同名 | イナート |
| `bcn:segment_display` | `bcn:segment_display` | イナート |
| `bcn:bus_transceiver` / `bcn:bus_randomizer` / `bcn:bus_converter` / `bcn:bus_input_panel` | 同名 | bundled 配列素子, イナート |
| `bcn:item` (絶縁ワイヤー再染色) | recipe `insulated_wire_<色>_redye` 16 件 | `#bcn:insulated_wires` + 各色染料で塗替 |

## バニラ/既存充足対応表 (新規登録なし)

| doc id | 充足先 |
| --- | --- |
| `bcn:nikolite_ore` | `bcn:electrotine_ore` (同一鉱石, RP2 nikolite = electrotine 系). 報告のみ |
| `bcn:copper_ingot` | vanilla `minecraft:copper_ingot` (bcn 版は重複のため不採用). 報告のみ |
| `bcn:silver_ingot` / `bcn:tin_ingot` / `bcn:raw_silver` / `bcn:raw_tin` | BcnItems 既存 + recipe/loot/tags 既存. 追加対応不要を確認 |
| `bcn:deepslate_*_ore` | ruby/sapphire/peridot/electrotine の deepslate は既存, green_sapphire 分のみ新規追加 |
| `bcn:red_alloy_ingot` | BcnItems 既存 |
| `bcn:insulated_wire` / `bcn:bundled_cable` / `bcn:microblock` / `bcn:handsaw` | BcnBlocks/BcnItems 既存. 再染色レシピのみ追加 |

## 未解決・補足

- 20 個のイナート cell は `IcGateBlockEntity.truth()` の拡張待ち. cell 挿入・永続化経路は本タスクで確保済み
- blue_alloy_wire は青電力 (Blulectricity) 未実装のため BcnWireBlock の RS 伝播を共有する暫定. 青電力実装時に差替要
- framed 系ブロックは信号伝播を持たない簡易ブロック (壁・天井張付や色別連結の制約ロジックは未実装)
- `wool_card`, `draw_plate` 系の「素材として消費されず耐久だけ減る」挙動は, バニラのクラフトリマインダ相当が登録 API に無いため通常消費レシピで代用 (wool_card は耐久 64 のツール扱い)
- `data/bcn/recipe/ic2_machine.json`, `ic2_advanced_machine.json` が未登録アイテム `bcn:ic2_machine` 等を参照する既存の欠損あり (他タスク領分, 本タスクのファイルではない)

## 変更ファイル

- 新規: `app/src/main/java/com/civilizationfrontier/bcn/item/BcnPrParts.java`, `item/IcCellItem.java`, `item/BcnSickleItem.java`, `item/BcnAthameItem.java`, `worldgen/BcnPrWorldgen.java`
- 新規: `app/src/main/resources/assets/bcn/{items,models,blockstates,textures}/` 配下 92 id 分, `data/bcn/recipe/` 81 件, `data/bcn/loot_table/blocks/` 28 件, `data/bcn/worldgen/{feature,placed_feature}/green_sapphire_ore.json`
- 新規: `tools/fragments/task-225.json` (lang/tags/processing 差分), 本ファイル `reports/task-225.md`
- `tools/merge_fragments.py` 実行による lang/tags/processing への反映 (冪等, 既適済み)
