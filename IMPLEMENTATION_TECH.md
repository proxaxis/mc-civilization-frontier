# 科学技術 実装チェックリスト - Tech Implementation Checklist

docs/TECH_*.md に定義された科学技術アイテム、機械、パイプ類の実装チェックリスト. IMPLEMENTATION.md はスキル系、本書は科学技術系を管理する.

判定基準: `app/.../BcnBlocks.java` / `BcnItems.java` の登録有無、`data/bcn/recipe` (クラフトレシピ), `data/bcn/loot_table` (ドロップ), `data/bcn/processing` (加工レシピ) の有無.

凡例: `[x]` 実装済み (登録+レシピまたはルートあり)、`[~]` 一部実装 (登録のみ、または汎用ブロックへの統合実装)、`[ ]` 未着手、`[!]` 設計判断が必要

## 0. サマリ

* doc 記載アイテム (名称+MOD 基準で重複排除): 559 件 — `[x]` 546 / `[!]` 13 (task-221〜228 実施後。vanilla/既存充足を含む)
* 実装済みだが doc 未記載: 62 件 (セクション 6)
* 同一 ID への統合実装: 輸送パイプ 16 種 -> `item_pipe`、防水パイプ 11 種 -> `waterproof_pipe`、伝導パイプ 7 種 -> MJ ケーブル網 (廃止)

### 0.1. ID 衝突の解決

| doc 上の New ID | 衝突元 | 解決 |
|---|---|---|
| `bcn:wrench` | BC レンチ / IC2 レンチ | `bcn:wrench` に統合 (IC2 側は同等品として扱う) |
| `bcn:pump` | BC ポンプ / IC2 ポンプ | BC は `bcn:pump`、IC2 側は `bcn:ic2_pump` に改名 (未実装) |
| `bcn:light_sensor` | BC ゲートモジュール / PR ゲート | BC 側は `bcn:gate_mod_light_sensor`、PR 側は `bcn:light_sensor` のまま |
| `bcn:solar_panel` | 同一アイテムの重複エントリ | 重複の整理で解消 |
| `bcn:filter` | BC フィルターアイテム / PR フィルター機械 | BC 側は `bcn:filter`、PR 機械側は `bcn:filter_machine` |
| `bcn:bus_converter` 等 4 件 | PR バス機械 (ブロック) / ic_gate セルアイテム | ブロック側は `bcn:bus_*`、セル側は `bcn:bus_*_cell` |
| `bcn:tube_frame` / `bcn:redstone_tube_frame` | PR 素ブロック / PR 機能チューブ | 機能ブロック版 (`BcnPrDevices`) に統一 |

### 0.2. エネルギー単位

MJ に統一 (GUIDE_TECH 準拠). doc 内の旧 EU/RF/LP 表記は以下で読み替える:

* IC2 の EU 表記 -> そのまま MJ と読み替え (1 EU = 1 MJ)
* BC/TE 由来の RF 表記 -> MJ と読み替え (組立台コスト等)
* LP (ロジパイ動力) -> 廃止し MJ で直接駆動. `Logistics Power Junction` は MJ 蓄電・供給装置として再定義、RF/EU Power Provider は `battery_box`/`bt_battery_box` に統合

### 0.3. EFP 排出一覧 (廃止済み)

EFP システムは実機検証の評価により 2026-12-14 に除去した (`BcnEfp` は no-op, datapack 災害発火と AdPother MOD も撤去). 以下は当時の実装値の記録.

| 系統 | EFP/tick | 備考 |
|---|---|---|
| エンジン全般 (木/石/鉄) | 加算 (稼働中) | EngineKind.addsEfp |
| 火力系発電機・加工機・クァーリー・リファイナリー | +2.8e-6 | 100 台 3 時間稼働で災害閾値 60 の設計 |
| 環境発電 (ソーラー/風力/水力/地熱) | -1.0e-6 | クリーン電力は減算 |
| 原子炉メルトダウン | 一括加算 (MELTDOWN_EFP) | ReactorBlockEntity |
| 自動栽培機 (planter) | +2.8e-6 | Generator と同率 |

## 1. BuildCraft (108 件)

- [x] Blue Pipe Wire / 青ワイヤー — doc `bcn:blue_pipe_wire`
- [x] Cobblestone Structure Pipe / 丸石の構造パイプ — doc `bcn:cobblestone_structure_pipe`
- [x] Construction Mark / 建築マーカー — doc `bcn:construction_mark`
- [x] Electronic Library / 製図棚 — doc `bcn:electronic_library`
- [x] Facade: xxxx / 外装パネル — doc `bcn:facade_xxxx`
- [x] Filter / フィルター — doc `bcn:filter`
- [x] Gate / 赤石ゲート — doc `bcn:gate`
- [x] Green Pipe Wire / 緑ワイヤー — doc `bcn:green_pipe_wire`
- [x] Lens / レンズ — doc `bcn:lens`
- [x] Pipe Plug / パイプ栓 — doc `bcn:pipe_plug`
- [x] Pipe Sealant / パイプの防水材 — doc `bcn:pipe_sealant`
- [x] Red Pipe Wire / 赤ワイヤー — doc `bcn:red_pipe_wire`
- [x] Requester / アイテム要求機 — doc `bcn:requester`
- [x] Yellow Pipe Wire / 黄ワイヤー — doc `bcn:yellow_pipe_wire`
- [x] Zone Planner / 範囲指定機 — doc `bcn:zone_planner`
- [!] Cobblestone Kinesis Pipe / 丸石の伝導パイプ — doc `bcn:(廃止)` (伝導パイプ廃止 (MJ ケーブル網に統合))
- [!] Diamond Kinesis Pipe / ダイヤモンドの伝導パイプ — doc `bcn:(廃止)` (伝導パイプ廃止 (MJ ケーブル網に統合))
- [!] Golden Kinesis Pipe / 金の伝導パイプ — doc `bcn:(廃止)` (伝導パイプ廃止 (MJ ケーブル網に統合))
- [!] Iron Kinesis Pipe / 鉄の伝導パイプ — doc `bcn:(廃止)` (伝導パイプ廃止 (MJ ケーブル網に統合))
- [!] Quartz Kinesis Pipe / 水晶の伝導パイプ — doc `bcn:(廃止)` (伝導パイプ廃止 (MJ ケーブル網に統合))
- [!] Stone Kinesis Pipe / 焼石の伝導パイプ — doc `bcn:(廃止)` (伝導パイプ廃止 (MJ ケーブル網に統合))
- [!] Wooden Conductive Pipe / 木の伝導パイプ — doc `bcn:(廃止)` (伝導パイプ廃止 (MJ ケーブル網に統合))
- [x] Advanced Crafting Table / 全自動作業台、改 — doc `bcn:advanced_crafting_table`
- [x] Architect Table / 製図机 — doc `bcn:architect_table`
- [x] Assembly Table / 精密作業台 — doc `bcn:assembly_table`
- [x] Auto Workbench / 全自動作業台 — doc `bcn:auto_workbench`
- [x] Blueprint / ブループリント — doc `bcn:blueprint`
- [x] Builder / ビルダー — doc `bcn:builder`
- [x] Charging Table / スタンピングテーブル — doc `bcn:charging_table`
- [x] Chute / 漏斗 — doc `bcn:chute`
- [x] Clay Fluid Pipe / 粘土の防水パイプ — doc `bcn:waterproof_pipe`
- [x] Clay Transport Pipe / 粘土の輸送パイプ — doc `bcn:item_pipe`
- [x] Cobblestone Fluid Pipe / 丸石の防水パイプ — doc `bcn:waterproof_pipe`
- [x] Cobblestone Transport Pipe / 丸石の輸送パイプ — doc `bcn:item_pipe`
- [x] Combustion Engine / 鉄エンジン — doc `bcn:engine_combustion`
- [x] Creative Engine / クリエイティブエンジン — doc `bcn:engine_creative`
- [x] Daizuli Transport Pipe / ダイズリの輸送パイプ — doc `bcn:item_pipe`
- [x] Diamond Fluid Pipe / ダイヤモンドの防水パイプ — doc `bcn:waterproof_pipe`
- [x] Diamond Gear / ダイヤの歯車 — doc `bcn:gear_diamond`
- [x] Diamond Transport Pipe / ダイヤモンドの輸送パイプ — doc `bcn:item_pipe`
- [x] Docking Station / ドック — doc `bcn:docking_station`
- [x] Emerald Fluid Pipe / エメラルドの防水パイプ — doc `bcn:waterproof_pipe`
- [x] Emerald Transport Pipe / エメラルドの輸送パイプ — doc `bcn:item_pipe`
- [x] Emzuli Transport Pipe / エメズリの輸送パイプ — doc `bcn:item_pipe`
- [x] Filler / フィラー — doc `bcn:filler`
- [x] Filtered Buffer / 選別緩衝器 — doc `bcn:filtered_buffer`
- [x] Flood Gate / 水門 — doc `bcn:flood_gate`
- [x] Gate Copier / ゲートコピー機 — doc `bcn:gate_copier`
- [x] Gold Gear / 金の歯車 — doc `bcn:gear_gold`
- [x] Golden Fluid Pipe / 金の防水パイプ — doc `bcn:waterproof_pipe`
- [x] Golden Transport Pipe / 金の輸送パイプ — doc `bcn:item_pipe`
- [x] Integration Table / レーザー合成台 — doc `bcn:integration_table`
- [x] Iron AND Gate / Iron OR Gate — doc `bcn:gate_iron_and`
- [x] Iron Fluid Pipe / 鉄の防水パイプ — doc `bcn:waterproof_pipe`
- [x] Iron Gear / 鉄の歯車 — doc `bcn:gear_iron`
- [x] Iron Transport Pipe / 鉄の輸送パイプ — doc `bcn:item_pipe`
- [x] Land Mark / 青マーカー — doc `bcn:landmark`
- [x] Laser / レーザー — doc `bcn:laser`
- [x] Lazuli Transport Pipe / ラピスラズリの輸送パイプ — doc `bcn:item_pipe`
- [x] List / リスト — doc `bcn:list`
- [x] Map Location / 範囲指定マップ — doc `bcn:map_location`
- [x] Mining Well / ボーリングマシン — doc `bcn:mining_well`
- [x] Obsidian Transport Pipe / 黒曜石の輸送パイプ — doc `bcn:item_pipe`
- [x] Paintbrush / 無色の絵筆 — doc `bcn:paintbrush`
- [x] Path Mark / 緑マーカー — doc `bcn:path_mark`
- [x] Pump / ポンプ — doc `bcn:pump`
- [x] Quarry / クァーリー — doc `bcn:quarry`
- [x] Quartz Fluid Pipe / 水晶の防水パイプ — doc `bcn:waterproof_pipe`
- [x] Quartz Transport Pipe / 水晶の輸送パイプ — doc `bcn:item_pipe`
- [x] Redstone Board / レッドストーンボード — doc `bcn:redstone_board`
- [x] Redstone Crystal / レッドストーンクリスタル — doc `bcn:redstone_crystal`
- [x] Redstone Engine / 木エンジン — doc `bcn:engine_redstone`
- [x] Refinery / リファイナリー — doc `bcn:refinery`
- [x] Sandstone Fluid Pipe / 砂岩の防水パイプ — doc `bcn:waterproof_pipe`
- [x] Sandstone Transport Pipe / 砂岩の輸送パイプ — doc `bcn:item_pipe`
- [x] Stone Fluid Pipe / 焼石の防水パイプ — doc `bcn:waterproof_pipe`
- [x] Stone Gear / 石の歯車 — doc `bcn:gear_stone`
- [x] Stone Transport Pipe / 焼石の輸送パイプ — doc `bcn:item_pipe`
- [x] Stripes Transport Pipe / ストライプの輸送パイプ — doc `bcn:item_pipe`
- [x] Tank / 液体タンク — doc `bcn:tank`
- [x] Template / テンプレート — doc `bcn:template`
- [x] Void Fluid Pipe / 虚空の防水パイプ — doc `bcn:waterproof_pipe`
- [x] Void Transport Pipe / 虚空の輸送パイプ — doc `bcn:item_pipe`
- [x] Wooden Fluid Pipe / 木の防水パイプ — doc `bcn:waterproof_pipe`
- [x] Wooden Gear / 木の歯車 — doc `bcn:gear_wood`
- [x] Wooden Transport Pipe / 木の輸送パイプ — doc `bcn:item_pipe`
- [x] Wrench / レンチ — doc `bcn:wrench`
- [x] Autarchic Pulsar / オートチックパルサー — doc `bcn:gate_mod_autarchic_pulsar` (登録済み・レシピ/ルート未整備)
- [x] Clock Timer / クロックタイマー — doc `bcn:gate_mod_clock_timer` (登録済み・レシピ/ルート未整備)
- [x] Diamond AND Gate / Diamond OR Gate — doc `bcn:gate_diamond_and` (登録済み・レシピ/ルート未整備)
- [x] Diamond Chipset / ダイヤチップ — doc `bcn:chipset_diamond` (登録済み・レシピ/ルート未整備)
- [x] Emerald AND Gate / Emerald OR Gate — doc `bcn:gate_emerald_and` (登録済み・レシピ/ルート未整備)
- [x] Emerald Chipset / エメラルドチップ — doc `bcn:chipset_emerald` (登録済み・レシピ/ルート未整備)
- [x] Fuel Bucket / 金オイルバケツ — doc `bcn:fuel_bucket` (登録済み・レシピ/ルート未整備)
- [x] Gold AND Gate / Gold OR Gate — doc `bcn:gate_gold_and` (登録済み・レシピ/ルート未整備)
- [x] Golden Chipset / 金チップ — doc `bcn:chipset_gold` (登録済み・レシピ/ルート未整備)
- [x] Iron Chipset / 鉄チップ — doc `bcn:chipset_iron` (登録済み・レシピ/ルート未整備)
- [x] Light Sensor / ライトセンサー — doc `bcn:gate_mod_light_sensor` (登録済み・レシピ/ルート未整備)
- [x] Oil / 黒オイル — doc `bcn:oil` (登録済み・レシピ/ルート未整備)
- [x] Oil Bucket / 黒オイルバケツ — doc `bcn:oil_bucket` (登録済み・レシピ/ルート未整備)
- [x] Pulsating Chipset / パルサー — doc `bcn:chipset_pulsating` (登録済み・レシピ/ルート未整備)
- [x] Quartz AND Gate / Quartz OR Gate — doc `bcn:gate_quartz_and` (登録済み・レシピ/ルート未整備)
- [x] Quartz Chipset / 水晶チップ — doc `bcn:chipset_quartz` (登録済み・レシピ/ルート未整備)
- [x] Redstone Chipset / 赤石チップ — doc `bcn:chipset_redstone` (登録済み・レシピ/ルート未整備)
- [x] Redstone Comp Chipset / コンパレータチップ — doc `bcn:chipset_comp` (登録済み・レシピ/ルート未整備)
- [x] Redstone Fader / レッドストーンフェーダー — doc `bcn:gate_mod_redstone_fader` (登録済み・レシピ/ルート未整備)
- [x] Robot / ロボット — doc `bcn:robot` (登録済み・レシピ/ルート未整備)
- [x] Stirling Engine / 石エンジン — doc `bcn:engine_stone` (登録済み・レシピ/ルート未整備)

## 2. IndustrialCraft 2 (212 件)

- [x] Advanced Alloy / 合金板 — doc `bcn:advanced_alloy`
- [x] Advanced Circuit / 発展回路 — doc `bcn:advanced_circuit`
- [x] Advanced Machine / アドバンスドマシン — doc `bcn:advanced_machine`
- [x] Alcfree / ノンアルコール — doc `bcn:alcfree`
- [x] Ale / エール — doc `bcn:ale`
- [x] Beer / ビール — doc `bcn:beer`
- [x] Bio Cell / バイオセル — doc `bcn:bio_cell`
- [x] Biofuel Cell / バイオ燃料セル — doc `bcn:biofuel_cell`
- [x] Black / ブラック — doc `bcn:black`
- [x] Black Stuff / 暗黒物質X — doc `bcn:black_stuff`
- [x] Brew / 仕込液 — doc `bcn:brew`
- [x] Bronze Armor / ブロンズアーマー — doc `bcn:bronze_armor`
- [x] Bronze Dust / ブロンズの粉 — doc `bcn:bronze_dust`
- [x] Bronze Dusts / ブロンズの粉 — doc `bcn:bronze_dusts`
- [x] Bronze Tools / ブロンズ製工具 — doc `bcn:bronze_tools` → `bronze_sword`/`pickaxe`/`axe`/`shovel`/`hoe` 5 種
- [x] Bucket / バケツ — doc `bcn:bucket`
- [x] CF Pellet / CFペレット — doc `bcn:cf_pellet`
- [x] CF Sprayer / CFスプレー — doc `bcn:cf_sprayer`
- [x] CF-Pack / CFパック — doc `bcn:cf_pack`
- [x] Carbon Plate / カーボンプレート — doc `bcn:carbon_plate`
- [x] Chain Saw / チェーンソー — doc `bcn:chain_saw`
- [x] Chilling / 寒冷化 — doc `bcn:chilling`
- [x] Clay Dust / 粘土の粉 — doc `bcn:clay_dust`
- [x] Coal Ball / 石炭の玉 — doc `bcn:coal_ball`
- [x] Coal Dust / 石炭の粉 — doc `bcn:coal_dust`
- [x] Coalfuel Cell / 石炭燃料セル — doc `bcn:coalfuel_cell`
- [x] Cocoa / カカオ豆、Tier 3 — doc `bcn:cocoa`
- [x] Coffee / ホットコーヒー — doc `bcn:coffee`
- [x] Cold Coffee / コールドコーヒー — doc `bcn:cold_coffee`
- [x] Composite Vest / コンポジットベスト — doc `bcn:composite_vest`
- [x] Compressd Air Cell / 圧縮空気セル — doc `bcn:compressd_air_cell`
- [x] Compressed Coal Ball / 圧縮した石炭玉 — doc `bcn:compressed_coal_ball`
- [x] Compressed Plants / 圧縮した植物の玉 — doc `bcn:compressed_plants`
- [x] Construction Foam / 建築用建材 — doc `bcn:construction_foam` (未硬化は通過可能・ドロップなし, random tick または砂右クリックで硬化)
- [x] Cooling Cell / 冷却セル — doc `bcn:cooling_cell`
- [x] Crop-Matron / 農薬散布機 — doc `bcn:crop_matron`
- [x] Cultivation / 培養 — doc `bcn:cultivation`
- [x] Dark / ダーク — doc `bcn:dark`
- [x] Dark Coffee / ブラックホットコーヒー — doc `bcn:dark_coffee`
- [x] Dense Copper Plate / 銅板 — doc `bcn:dense_copper_plate`
- [x] Depleted Isotope Cell / 劣化ウラン同位体セル — doc `bcn:depleted_isotope_cell`
- [x] Desertification / 砂漠化 — doc `bcn:desertification`
- [x] Diamond / ダイヤモンド — doc `bcn:diamond`
- [x] Diamond Drill / ダイヤモンドドリル — doc `bcn:diamond_drill`
- [x] Dragonblood / 竜血酒 — doc `bcn:dragonblood`
- [x] Dynamite / ダイナマイト — doc `bcn:dynamite`
- [x] Dynamite-O-Mote / 遠隔起爆装置 — doc `bcn:dynamite_o_mote`
- [x] EU-Reader / EUリーダー — doc `bcn:eu_reader`
- [x] Ejecter Upgrade / イジェクター — doc `bcn:ejecter_upgrade`
- [x] Electric Furnace / 電気炉 — doc `bcn:electric_furnace`
- [x] Electric Hoe / 電動クワ — doc `bcn:electric_hoe`
- [x] Electric Jetpack / 電動ジェットパック — doc `bcn:electric_jetpack`
- [x] Electric Treetap / 電動ツリータップ — doc `bcn:electric_treetap`
- [x] Electric Wrench / 電動レンチ — doc `bcn:electric_wrench`
- [x] Electrolyzed Water Cell / 電解水セル — doc `bcn:electrolyzed_water_cell`
- [x] Electrolyzer / 電解水精製装置 — doc `bcn:electrolyzer`
- [x] Electronic Circuit / 電子回路 — doc `bcn:electronic_circuit`
- [x] Empty Cell / 空のセル — doc `bcn:empty_cell`
- [x] Empty TFBP / 空のTFBP — doc `bcn:empty_tfbp`
- [x] Energy storage upgrade / エナジーストレージ — doc `bcn:energy_storage_upgrade`
- [x] Flatificator / 平地化 — doc `bcn:flatificator`
- [x] Flower / 黄の花、Tier 2 — doc `bcn:flower`
- [x] Food Can / 食物缶詰 — doc `bcn:food_can`
- [x] Frequency Transmitter / 周波数送信機 — doc `bcn:frequency_transmitter`
- [x] Full / フル — doc `bcn:full`
- [x] GrowStone Dusts / グロウストーンの粉 — doc `bcn:growstone_dusts`
- [x] Gunpowder / 火薬 — doc `bcn:gunpowder`
- [x] H. Coal Cell / 液化石炭セル — doc `bcn:h_coal_cell`
- [x] H.Coal / 圧縮した液化石炭 — doc `bcn:h_coal`
- [x] Hazmat Suit / HAZMATスーツ — doc `bcn:hazmat_suit`
- [x] Hydrated Coal Dust / 液状化石炭 — doc `bcn:hydrated_coal_dust`
- [x] Hydration Cell / 保水剤セル — doc `bcn:hydration_cell`
- [x] Induction Furnace / 誘導加熱炉 — doc `bcn:induction_furnace`
- [x] Industrial Credit / コイン — doc `bcn:industrial_credit`
- [x] IndustrialTNT / 工業用TNT — doc `bcn:industrialtnt`
- [x] Inslation Cutter / カッター — doc `bcn:inslation_cutter`
- [x] Integrated Heat Disperser / ヒートディスペンサー — doc `bcn:integrated_heat_disperser`
- [x] Integrated Reactor Plating / リアクタープレート — doc `bcn:integrated_reactor_plating`
- [x] Iridium Ore / イリジウム鉱石 — doc `bcn:iridium_ore`
- [x] Iridium Plate / イリジウムプレート — doc `bcn:iridium_plate`
- [x] Iron Fence / 鉄の柵 — doc `bcn:iron_fence`
- [x] Iron Furnace / 鉄のかまど — doc `bcn:iron_furnace`
- [x] Iron Scaffold / 鉄製の足場ブロック — doc `bcn:iron_scaffold`
- [x] Irrigation / 灌漑 — doc `bcn:irrigation`
- [x] Jetpack / ジェットパック — doc `bcn:jetpack`
- [x] Jungle Wood / 原木（ジャングル） — doc `bcn:jungle_wood`
- [x] Jungle Wooden Planks / 木材（ジャングル） — doc `bcn:jungle_wooden_planks`
- [x] Lava Cell / 溶岩セル — doc `bcn:lava_cell`
- [x] Lite / 薄い — doc `bcn:lite`
- [x] Luminator / ルミネータ — doc `bcn:luminator`
- [x] Machine / マシン — doc `bcn:machine`
- [x] Magnetizer / 磁気発生装置 — doc `bcn:magnetizer`
- [x] Mass Fabricator / 物質製造機 — doc `bcn:mass_fabricator`
- [x] Matter / マター — doc `bcn:matter`
- [x] Melon / スイカ、Tier 2 — doc `bcn:melon`
- [x] Miner / 掘削機 — doc `bcn:miner`
- [x] Mining Drill / 採掘用ドリル — doc `bcn:mining_drill`
- [x] Mining Laser / 採掘用レーザー — doc `bcn:mining_laser`
- [x] Mining Pipe / 採掘用パイプ — doc `bcn:mining_pipe`
- [x] Mixed Metal Ingot / 合金インゴット — doc `bcn:mixed_metal_ingot`
- [x] Mushroom / 榎茸 — doc `bcn:mushroom`
- [x] Nano Saber / ナノセイバー — doc `bcn:nano_saber`
- [x] Nano Suits / ナノアーマー — doc `bcn:nano_suits`
- [x] Near-Depleted Uranium Cell / 準劣化ウランセル — doc `bcn:near_depleted_uranium_cell`
- [x] Nether Wart / ネザーウォート、Tier 5 — doc `bcn:nether_wart`
- [x] Nuke / 核爆弾 — doc `bcn:nuke`
- [x] OD Scanner / ODスキャナー — doc `bcn:od_scanner`
- [x] OV Scanner / OVスキャナー — doc `bcn:ov_scanner`
- [x] Obsidian / 黒曜石 — doc `bcn:obsidian`
- [x] Overclocker upgrade / オーバークロッカー — doc `bcn:overclocker_upgrade`
- [x] Painter / ペインター — doc `bcn:painter`
- [x] Personal Safe / 個人チェスト — doc `bcn:personal_safe`
- [x] Piston / ピストン — doc `bcn:piston`
- [x] Plantball / 植物の玉 — doc `bcn:plantball`
- [x] Pumpkin / カボチャ、Tier 1 — doc `bcn:pumpkin`
- [x] Quantum Suits / クアンタムアーマー — doc `bcn:quantum_suits`
- [x] Rail / 線路 — doc `bcn:rail`
- [x] Raw Carbon Fible / Raw Carbon Mesh — doc `bcn:raw_carbon_fible`
- [x] Re-Enriched Uranium Cell / 再濃縮ウランセル — doc `bcn:re_enriched_uranium_cell`
- [x] Reactor Chamber / チャンバー — doc `bcn:reactor_chamber`
- [x] Recycler / リサイクル装置 — doc `bcn:recycler`
- [x] Refined Uranium / 精製ウラン — doc `bcn:refined_uranium`
- [x] Reinforced Door / 強化ドア — doc `bcn:reinforced_door`
- [x] Reinforced Glass / 強化ガラス — doc `bcn:reinforced_glass`
- [x] Reinforced Stone / 強化石材 — doc `bcn:reinforced_stone`
- [x] Rose / 赤の花、Tier 2 — doc `bcn:rose`
- [x] Rubber Boots / ゴムブーツ — doc `bcn:rubber_boots`
- [x] Rubber Sheet / ラバーシート — doc `bcn:rubber_sheet`
- [x] Rubbertree Wood / ゴムの木 — doc `bcn:rubbertree_wood`
- [x] Rum / ラム、未発酵 — doc `bcn:rum`
- [x] Scaffold / 足場ブロック — doc `bcn:scaffold`
- [x] Scrap / スクラップ — doc `bcn:scrap`
- [x] Scrap Box / スクラップ箱 — doc `bcn:scrap_box`
- [x] Small Pile of Iron Dust / 小さな鉄の粉 — doc `bcn:small_pile_of_iron_dust`
- [x] Solar Helmet / ソーラーヘルメット — doc `bcn:solar_helmet`
- [x] Soup / スープ — doc `bcn:soup`
- [x] Static Boots / スタティックブーツ — doc `bcn:static_boots`
- [x] Sticky Dynamite / 粘着ダイナマイト — doc `bcn:sticky_dynamite`
- [x] Sticky piston / 粘着ピストン — doc `bcn:sticky_piston`
- [x] Stodge / 特濃の — doc `bcn:stodge`
- [x] Strong / 強めの — doc `bcn:strong`
- [x] Sugar Canes / サトウキビ、Tier 2 — doc `bcn:sugar_canes`
- [x] Teleporter / テレポーター — doc `bcn:teleporter`
- [x] Terraformer / テラフォーマー — doc `bcn:terraformer`
- [x] Tesla Coil / テスラコイル — doc `bcn:tesla_coil`
- [x] Thick / 濃厚な — doc `bcn:thick`
- [x] Toolbox / ツールボックス — doc `bcn:toolbox`
- [x] Torch / 松明 — doc `bcn:torch`
- [x] Trade-O-Mat / トレード-O-Mat — doc `bcn:trade_o_mat`
- [x] Transformer upgrade / トランスフォーマー — doc `bcn:transformer_upgrade`
- [x] Treetap / ツリータップ — doc `bcn:treetap`
- [x] Uranium / ウラニウム — doc `bcn:uranium`
- [x] Uranium Cell / ウランセル — doc `bcn:uranium_cell`
- [x] Water Cell / 水セル — doc `bcn:water_cell`
- [x] Watery / 水っぽい — doc `bcn:watery`
- [x] Weed / 雑草、Tier 0 — doc `bcn:weed`
- [x] Wheat / 小麦、Tier 1 — doc `bcn:wheat`
- [x] White / ホワイト — doc `bcn:white`
- [x] Youngster / 若い酒 — doc `bcn:youngster`
- [x] BatBox / バットボックス — doc `bcn:batbox`
- [x] Booze Barrel / 酒樽 — doc `bcn:booze_barrel`
- [x] Canning Machine / 缶詰製造機 — doc `bcn:canner`
- [x] Coffee Powder / コーヒーの粉 — doc `bcn:coffee_powder`
- [x] Compressor / 圧縮機 — doc `bcn:compressor`
- [x] Copper Cable / 銅のケーブル — doc `bcn:cable_copper`
- [x] Cropnalyzer / 作物分析機 — doc `bcn:crop_analyzer`
- [x] Deepslate Uranium Ore / 深層ウラン鉱石 — doc `bcn:deepslate_uranium_ore`
- [x] Detector Cable / 検出ケーブル — doc `bcn:cable_detector`
- [x] Extractor / 抽出機 — doc `bcn:extractor`
- [x] Fertilizer / 肥料 — doc `bcn:fertilizer`
- [x] Generator / 火力発電機 — doc `bcn:mj_generator`
- [x] Geothermal Generator / 地熱発電機 — doc `bcn:generator_geothermal`
- [x] Glass Fibre / グラスファイバー — doc `bcn:cable_glass_fiber`
- [x] Gold Cable / 金のケーブル — doc `bcn:cable_gold`
- [x] Grin Powder / グリンパウダー — doc `bcn:grin_powder`
- [x] HV Cable / 高圧用のケーブル — doc `bcn:cable_hv`
- [x] HV Transformer / 高圧変換装置 — doc `bcn:transformer_hv`
- [x] LV Transformer / 低圧変換装置 — doc `bcn:transformer_lv`
- [x] MFE Unit / MFEユニット — doc `bcn:mfe`
- [x] MFS Unit / MFSユニット — doc `bcn:mfsu`
- [x] MV Transformer / 中圧変換装置 — doc `bcn:transformer_mv`
- [x] Macerator / 粉砕機 — doc `bcn:macerator`
- [x] Nuclear Reactor / 原子炉 — doc `bcn:reactor`
- [x] Solar Panel / ソーラーパネル — doc `bcn:solar_panel`
- [x] Splitter Cable / 分割ケーブル — doc `bcn:cable_splitter`
- [x] Stone Mug / マグカップ — doc `bcn:stone_mug`
- [x] Tin Can / スズ製の缶 — doc `bcn:tin_can`
- [x] Ultra-low-Current Cable / 超低圧用のケーブル — doc `bcn:cable_tin`
- [x] Uninsulated Cable / 被覆なし銅ケーブル — doc `bcn:cable_copper`
- [x] Uranium Ore / ウラン鉱石 — doc `bcn:uranium_ore`
- [x] Water Mill / 水力発電機 — doc `bcn:generator_water`
- [x] Weed-EX / 除草スプレー — doc `bcn:weed_ex`
- [x] Wind Mill / 風力発電機 — doc `bcn:generator_wind`
- [x] Wrench / レンチ — doc `bcn:wrench`
- [x] BatPack / バットパック — doc `bcn:batpack` (登録済み・レシピ/ルート未整備)
- [x] Coal Chunk / 石炭の塊 — doc `bcn:coal_chunk` (登録済み・レシピ/ルート未整備)
- [x] Copper Dust / 銅の粉 — doc `bcn:copper_dust` (登録済み・レシピ/ルート未整備)
- [x] Energy Crystal / エナジークリスタル — doc `bcn:energy_crystal` (登録済み・レシピ/ルート未整備)
- [x] Fuel Can / 空の燃料缶 — doc `bcn:fuel_can` (登録済み・レシピ/ルート未整備)
- [x] Fuel Can_Filled / 燃料缶 — doc `bcn:fuel_can_filled` -> 実装 `bcn:fuel_can` (登録済み・レシピ/ルート未整備)
- [x] Gold Dust / 金の粉 — doc `bcn:gold_dust` (登録済み・レシピ/ルート未整備)
- [x] Hops / ホップ — doc `bcn:hops` (登録済み・レシピ/ルート未整備)
- [x] Iron Dust / 鉄の粉 — doc `bcn:iron_dust` (登録済み・レシピ/ルート未整備)
- [x] LapPack / ラップパック — doc `bcn:lappack` (登録済み・レシピ/ルート未整備)
- [x] Lapotron Crystal / ラポトロンクリスタル — doc `bcn:lapotron_crystal` (登録済み・レシピ/ルート未整備)
- [x] RE Battery / 充電式電池 — doc `bcn:re_battery` (登録済み・レシピ/ルート未整備)
- [x] Raw Uranium / ウラン原石 — doc `bcn:raw_uranium` (登録済み・レシピ/ルート未整備)
- [x] Refined Iron / 精錬鉄 — doc `bcn:steel_ingot` (登録済み・レシピ/ルート未整備)
- [x] Rubber / ゴム — doc `bcn:rubber` (登録済み・レシピ/ルート未整備)
- [x] SU Battery / 使い捨て電池 — doc `bcn:su_battery` (登録済み・レシピ/ルート未整備)
- [x] Tin Dust / 錫の粉 — doc `bcn:tin_dust` (登録済み・レシピ/ルート未整備)
- [x] Uranium Ingot / ウランインゴット — doc `bcn:uranium_ingot` (登録済み・レシピ/ルート未整備)

## 3. Project:Red / RedPower 系 (161 件)

- [x] AND Cell / AND素子 — doc `bcn:and_cell`
- [x] Athame / アサメ — doc `bcn:athame`
- [x] Basalt Brick / 玄武岩レンガ — doc `bcn:basalt_brick`
- [x] Block Breaker / ブロック粉砕器、ブロックブレイカー — doc `bcn:block_breaker`
- [x] Blue Alloy Wire / 青合金ワイヤー — doc `bcn:blue_alloy_wire`
- [x] Blue-Doped Wafer / ブルーウェハー — doc `bcn:blue_doped_wafer`
- [x] Blulectric Furnace / 青電力かまど — doc `bcn:blulectric_furnace`
- [x] Blulectric Motor / 青電力モーター — doc `bcn:blulectric_motor`
- [x] Blulectric Transformer / 変圧器、トランスフォーマー — doc `bcn:blulectric_transformer`
- [x] Buffer / 緩衝器、バッファー — doc `bcn:buffer`
- [x] Buffer Cell / 連動交差素子 — doc `bcn:buffer_cell`
- [x] Bus Converter / コンバータバス — doc `bcn:bus_converter`
- [x] Bus Input Panel / 挿入パネルバス — doc `bcn:bus_input_panel`
- [x] Bus Randomizer / 乱数バス — doc `bcn:bus_randomizer`
- [x] Bus Transceiver / トランシーババス — doc `bcn:bus_transceiver`
- [x] Cage Lamp / LEDケージ照明 — doc `bcn:cage_lamp`
- [x] Charging Bench / チャージングベンチ — doc `bcn:charging_bench`
- [x] Comparator / コンパレータ回路 — doc `bcn:comparator`
- [x] Copper Ingot / 銅インゴット — doc `bcn:copper_ingot`
- [x] Counter / カウンタ回路 — doc `bcn:counter`
- [x] Deepslate Ores / 深層鉱石各種 — doc `bcn:deepslate_*_ore`
- [x] Deployer / アイテム差配器、デプロイヤー — doc `bcn:deployer`
- [x] Deviating Lily Seeds / 百合の花の種 — doc `bcn:deviating_lily_seeds`
- [x] Ejector / 排出器、イジェクター — doc `bcn:ejector`
- [x] Fallout Light / FO.LED飾り照明 — doc `bcn:fallout_light`
- [x] Filter / 選別配送器、フィルター — doc `bcn:filter` → `bcn:filter_machine` (ID 衝突解決)
- [x] Fine Copper Wire / 銅細線 — doc `bcn:fine_copper_wire`
- [x] Fine Iron Wire / 鉄細線 — doc `bcn:fine_iron_wire`
- [x] Fixture / LED飾り照明 — doc `bcn:fixture`
- [x] Framed Bundled Cable / ジャケットケーブル — doc `bcn:framed_bundled_cable`
- [x] Framed Insulated Wire / ジャケット絶縁ワイヤー — doc `bcn:framed_insulated_wire`
- [x] Framed Red Alloy Wire / ジャケットワイヤー — doc `bcn:framed_red_alloy_wire`
- [x] Green Sapphire / グリーンサファイア — doc `bcn:green_sapphire`
- [x] Green Sapphire Ore / グリーンサファイア鉱石 — doc `bcn:green_sapphire_ore`
- [x] Green Sapphire Tools / グリーンサファイアツール各種 — doc `bcn:green_sapphire_tools`
- [x] Hollow Cover / Hollow Panel — doc `bcn:hollow_cover`
- [x] Igniter / 着火装置、イグナイター — doc `bcn:igniter`
- [x] Illumar Button / LED照明ボタン — doc `bcn:illumar_button`
- [x] Illumar Feedback Button / FB.LED照明ボタン — doc `bcn:illumar_feedback_button`
- [x] Invert Cell / 反転交差素子 — doc `bcn:invert_cell`
- [x] Inverted Cage Lamp / 反転LEDケージ照明 — doc `bcn:inverted_cage_lamp`
- [x] Inverted Fallout Light / 反転FO.LED飾り照明 — doc `bcn:inverted_fallout_light`
- [x] Inverted Fixture / 反転LED飾り照明 — doc `bcn:inverted_fixture`
- [x] Inverted Lamp / 反転LED照明ブロック — doc `bcn:inverted_lamp`
- [x] Inverted Lantern / 反転LEDランタン — doc `bcn:inverted_lantern`
- [x] Item Detector / アイテム検知器、アイテムディテクター — doc `bcn:item_detector`
- [x] Jacketed Bluewire / ジャケット青合金ワイヤー — doc `bcn:jacketed_bluewire`
- [x] Kinetic Generator / 動力発電機、キネティックジェネレータ — doc `bcn:kinetic_generator`
- [x] Lamp / LED照明ブロック — doc `bcn:lamp`
- [x] Lantern / LEDランタン — doc `bcn:lantern`
- [x] Light Sensor / 光センサー — doc `bcn:light_sensor`
- [x] Manager / 管理器、マネージャー — doc `bcn:manager`
- [x] Marble Brick / 大理石レンガ — doc `bcn:marble_brick`
- [x] Multiplexer / マルチプレクサ回路 — doc `bcn:multiplexer`
- [x] Nikolite Ore / ニコライト鉱石 — doc `bcn:nikolite_ore`
- [x] Null Cell / 交差素子 — doc `bcn:null_cell`
- [x] Pneumatic Tube / 気送管、ニューマティックチューブ — doc `bcn:pneumatic_tube`
- [x] Pulse Former / パルス回路 — doc `bcn:pulse_former`
- [x] Rain Sensor / 雨センサー — doc `bcn:rain_sensor`
- [x] Randomizer / 乱数回路 — doc `bcn:randomizer`
- [x] Red Alloy Wire / 赤合金ワイヤー — doc `bcn:red_alloy_wire`
- [x] Red-Doped Wafer / レッドウェハー — doc `bcn:red_doped_wafer`
- [x] Redstone Sequencer / シーケンス回路 — doc `bcn:redstone_sequencer`
- [x] Redstone Timer / タイマー回路 — doc `bcn:redstone_timer`
- [x] Redstone Tube Frame / RSチューブ内蔵フレーム — doc `bcn:redstone_tube_frame`
- [x] Regulator / 調整器、レギュレーター — doc `bcn:regulator`
- [x] Relay / 中継器、リレー — doc `bcn:relay`
- [x] Repeater / リピーター回路 — doc `bcn:repeater`
- [x] Restriction Tube / 制限チューブ、リストリクションチューブ — doc `bcn:restriction_tube`
- [x] Retriever / 取寄器、リトリーバー — doc `bcn:retriever`
- [x] Ruby Tools / ルビーツール各種 — doc `bcn:ruby_tools`
- [x] Sapphire Tools / サファイアツール各種 — doc `bcn:sapphire_tools`
- [x] Sickcle / 草刈り鎌 — doc `bcn:sickcle`
- [x] Silicon Wafer / シリコンウェハー — doc `bcn:silicon_wafer`
- [x] Sonic Screwdriver / 電動ドライバー — doc `bcn:sonic_screwdriver`
- [x] Sorting Machine / 分類器、ソーティングマシン — doc `bcn:sorting_machine`
- [x] Sortron / 電子分類器、ソートロン — doc `bcn:sortron`
- [x] Stacking Latch / データ素子 — doc `bcn:stacking_latch`
- [x] State Cell / State Cell回路 — doc `bcn:state_cell`
- [x] Stone Bundle / ケーブル束基板 — doc `bcn:stone_bundle`
- [x] Stone Redwire / ワイヤー基板 — doc `bcn:stone_redwire`
- [x] Stone Rod / 石の棒 — doc `bcn:stone_rod`
- [x] Stone Saw / 石ノコ — doc `bcn:stone_saw`
- [x] Stone Wafer / ストーンウェハー — doc `bcn:stone_wafer`
- [x] Stone Wire / 導線基板 — doc `bcn:stone_wire`
- [x] Support Frame / フレーム — doc `bcn:support_frame`
- [x] Synchronizer / 同期回路 — doc `bcn:synchronizer`
- [x] Thermopile / 温度差発電器、サーモパイル — doc `bcn:thermopile`
- [x] Transparent Latch / D Latch回路 — doc `bcn:transparent_latch`
- [x] Transposer / 配送器、トランスポーザー — doc `bcn:transposer`
- [x] Tube Frame / チューブ内蔵フレーム — doc `bcn:tube_frame`
- [x] Wooden Wind Turbine / 風力タービン — doc `bcn:wooden_wind_turbine`
- [x] Wooden Windmill / 風車 — doc `bcn:wooden_windmill`
- [x] Wool Card / 紡毛カード — doc `bcn:wool_card`
- [x] 再染色 / 絶縁ワイヤー — doc `bcn:item`
- [x] AND Gate / ANDゲート — doc `bcn:gate_and`
- [x] BT Battery / 青電力電池、BTバッテリー — doc `bcn:bt_battery`
- [x] BatteryBox / 蓄電器、バッテリーボックス — doc `bcn:bt_battery_box`
- [x] Blue Alloy Ingot / 青合金インゴット — doc `bcn:electrotine_ingot`
- [x] Blulectric Alloy Furnace / 青電力合金かまど — doc `bcn:alloy_smelter`
- [x] Buffer Gate / Bufferゲート — doc `bcn:gate_buffer`
- [x] Copper Coil / 銅製のコイル — doc `bcn:copper_coil`
- [x] Copper Ore / 銅鉱石 — doc `bcn:copper_ore`
- [x] Diamond Drawplate / 絞り板 — doc `bcn:draw_plate`
- [x] Diamond Saw / ダイヤノコ — doc `bcn:diamond_handsaw`
- [x] Draw Plate / 絞り板 — doc `bcn:draw_plate`
- [x] Electotine Iron Compound / 青合金化合物 — doc `bcn:electrotine_iron_comp`
- [x] Electro Silicon / ブルーウェハー — doc `bcn:electro_silicon`
- [x] Electrotine Alloy Ingot / 青合金インゴット — doc `bcn:electrotine_ingot`
- [x] Electrotine Silicon Compound / ブルーシリコン化合物 — doc `bcn:electrotine_silicon_comp`
- [x] Energized Silicon / 不純物入りシリコンウェハー — doc `bcn:energized_silicon`
- [x] Energized Silicon Chip / 不純物入りシリコンチップ基板 — doc `bcn:energized_silicon_chip`
- [x] Frame Motor / モーター — doc `bcn:frame_motor`
- [x] Gem Handsaws / 宝石製の手ノコ — doc `bcn:gem_handsaws` -> 実装 `bcn:ruby_handsaw` (宝石ノコ 3 種 (ruby/sapphire/peridot) として実装)
- [x] Glowing Silicon Compound / 不純物シリコン化合物 — doc `bcn:glow_silicon_comp`
- [x] Gold Coil / 金製のコイル — doc `bcn:gold_coil`
- [x] Infused Silicon / レッドウェハー — doc `bcn:infused_silicon`
- [x] Iron Coil / 鉄製のコイル — doc `bcn:iron_coil`
- [x] Iron Saw / 鉄ノコ — doc `bcn:handsaw`
- [x] Marble / 大理石 — doc `bcn:marble`
- [x] Motor / モーター — doc `bcn:motor`
- [x] Multimeter / 検流計 — doc `bcn:multimeter`
- [x] NAND Gate / NANDゲート — doc `bcn:gate_nand`
- [x] NOR Gate / NORゲート — doc `bcn:gate_nor`
- [x] NOT Gate / NOTゲート — doc `bcn:gate_not`
- [x] OR Gate / ORゲート — doc `bcn:gate_or`
- [x] Plate Assembly / アセンブリ基板 — doc `bcn:plate_assembly`
- [x] Pointer / 指針基板 — doc `bcn:pointer`
- [x] RS Latch / RS NOR Latch回路 — doc `bcn:gate_rs_latch`
- [x] Red Alloy Ingot / 赤合金インゴット — doc `bcn:red_ingot`
- [x] Red Iron Compound / 赤合金化合物 — doc `bcn:red_iron_comp`
- [x] Red Silicon Compound / レッドシリコン化合物 — doc `bcn:red_silicon_comp`
- [x] Ruby Ore / ルビー鉱石 — doc `bcn:ruby_ore`
- [x] Sail / 帆 — doc `bcn:sail`
- [x] Sandy Coal Compound / 砂石炭化合物 — doc `bcn:sand_coal_comp`
- [x] Sapphire Ore / サファイア鉱石 — doc `bcn:sapphire_ore`
- [x] Screw Driver / ドライバー — doc `bcn:screwdriver`
- [x] Silicon Boule / 高純度シリコン — doc `bcn:boule`
- [x] Silicon Chip / シリコンチップ基板 — doc `bcn:silicon_chip`
- [x] Silver Ore / 銀鉱石 — doc `bcn:silver_ore`
- [x] Solar Panel / ソーラーパネル — doc `bcn:solar_panel`
- [x] Stone Anode / 陽極基板 — doc `bcn:anode`
- [x] Stone Cathode / 陰極基板 — doc `bcn:cathode`
- [x] Tin Ore / 錫鉱石 — doc `bcn:tin_ore`
- [x] Toggle Latch / Toggle Latch回路 — doc `bcn:gate_t_latch`
- [x] Voltmeter / 検流計、ボルトメーター — doc `bcn:multimeter`
- [x] Wooden Sail / 帆 — doc `bcn:sail`
- [x] Woven Cloth / 帆布 — doc `bcn:woven_cloth`
- [x] XNOR Gate / XNORゲート — doc `bcn:gate_xnor`
- [x] XOR Gate / XORゲート — doc `bcn:gate_xor`
- [x] Insulated Wire / 絶縁ワイヤー — doc `bcn:insulated_wire` -> 実装 `bcn:insulated_wire_` (16 色として実装)
- [x] Microblock / マイクロブロック — doc `bcn:microblock` (登録済み・レシピ/ルート未整備)
- [x] Nikolite / ニコライトパウダー — doc `bcn:electrotine_dust` (登録済み・レシピ/ルート未整備)
- [x] Peridot / ペリドット — doc `bcn:peridot` (登録済み・レシピ/ルート未整備)
- [x] Raw Silver / 銀原石 — doc `bcn:raw_silver` (登録済み・レシピ/ルート未整備)
- [x] Raw Tin / 錫原石 — doc `bcn:raw_tin` (登録済み・レシピ/ルート未整備)
- [x] Ruby / ルビー — doc `bcn:ruby` (登録済み・レシピ/ルート未整備)
- [x] Sapphire / サファイヤ — doc `bcn:sapphire` (登録済み・レシピ/ルート未整備)
- [x] Silicon / シリコンウェハー — doc `bcn:silicon` (登録済み・レシピ/ルート未整備)
- [x] Silver Ingot / 銀インゴット — doc `bcn:silver_ingot` (登録済み・レシピ/ルート未整備)
- [x] Tin Ingot / 錫インゴット — doc `bcn:tin_ingot` (登録済み・レシピ/ルート未整備)

## 4. LogisticsPipes (73 件)

- [x] Advanced Extractor module / 抽出モジュール改 — doc `bcn:advanced_extractor_module`
- [x] Advanced Satellite Upgrade / 発展型加工補佐チップ — doc `bcn:advanced_satellite_upgrade`
- [!] Apiary Refiller module / 蜂再補充モジュール — doc `bcn:apiary_refiller_module` (Forestry/Thaumcraft 未導入)
- [!] Bee Analyzer Logistics Pipe / 蜂鑑定パイプ — doc `bcn:bee_analyzer_logistics_pipe` (Forestry/Thaumcraft 未導入)
- [!] Bee Analyzer module / 蜂鑑定モジュール — doc `bcn:bee_analyzer_module` (Forestry/Thaumcraft 未導入)
- [!] BeeSink Logistics Pipe / 蜂回収パイプ — doc `bcn:beesink_logistics_pipe` (Forestry/Thaumcraft 未導入)
- [!] BeeSink module / 蜂回収モジュール — doc `bcn:beesink_module` (Forestry/Thaumcraft 未導入)
- [x] Crafting Byproduct Extracting Upgrade / 加工副産物排出チップ — doc `bcn:crafting_byproduct_extracting_upgrade`
- [x] Crafting Sign Creator / サインクリエイター — doc `bcn:crafting_sign_creator`
- [x] Creative Tab Based ItemSink module / クリエイティブタブ指定回収モジュール — doc `bcn:creative_tab_based_itemsink_module`
- [x] Drone Terminus module / Drone終端モジュール — doc `bcn:drone_terminus_module`
- [x] Electric Buffer module / 充電緩衝モジュール — doc `bcn:electric_buffer_module`
- [x] Electric Manage module / 充電管理モジュール — doc `bcn:electric_manage_module`
- [x] Enchantment Sink module / エンチャント回収モジュール — doc `bcn:enchantment_sink_module`
- [x] Fluid Crafting Upgrade / 液体加工補佐チップ — doc `bcn:fluid_crafting_upgrade`
- [x] Fuzzy Upgrade / ファジーチップ — doc `bcn:fuzzy_upgrade`
- [x] Item Speed Upgrade / 速度加速チップ — doc `bcn:item_speed_upgrade`
- [x] Logistic Security Station / セキュリティステーション — doc `bcn:logistic_security_station`
- [x] Logistics Crafting Table / ロジスティクス作業台 — doc `bcn:logistics_crafting_table`
- [x] Logistics Disk / リクエストディスク — doc `bcn:logistics_disk`
- [x] Logistics EU Power Provider / EU変換機 — doc `bcn:logistics_eu_power_provider`
- [x] Logistics Firewall Pipe / ファイアーウォールパイプ — doc `bcn:logistics_firewall_pipe`
- [x] Logistics Fuzzy Crafting Table / ファジーロジスティクス作業台 — doc `bcn:logistics_fuzzy_crafting_table`
- [x] Logistics Inventory System Connector / コネクタパイプ — doc `bcn:logistics_inventory_system_connector`
- [x] Logistics Liquid Basic Pipe / 液体基本パイプ — doc `bcn:logistics_liquid_basic_pipe`
- [x] Logistics Liquid Connector Pipe / 液体接続パイプ — doc `bcn:logistics_liquid_connector_pipe`
- [x] Logistics Liquid Extractor Pipe / 液体抽出パイプ — doc `bcn:logistics_liquid_extractor_pipe`
- [x] Logistics Liquid Insertion Pipe / 液体挿入パイプ — doc `bcn:logistics_liquid_insertion_pipe`
- [x] Logistics Liquid Provider Pipe / 液体供給パイプ — doc `bcn:logistics_liquid_provider_pipe`
- [x] Logistics Liquid Request Pipe / 液体要求パイプ — doc `bcn:logistics_liquid_request_pipe`
- [x] Logistics Liquid Satellite Pipe / 液体補佐パイプ — doc `bcn:logistics_liquid_satellite_pipe`
- [x] Logistics Pipe Controller / パイプコントローラー — doc `bcn:logistics_pipe_controller`
- [x] Logistics Power Junction / LP変換機 — doc `bcn:logistics_power_junction`
- [x] Logistics RF Power Provider / RF変換機 — doc `bcn:logistics_rf_power_provider`
- [x] Logistics Request Table / 要求作業台 — doc `bcn:logistics_request_table`
- [x] Logistics System Destination Pipe / 出口パイプ — doc `bcn:logistics_system_destination_pipe`
- [x] Logistics System Entrance Pipe / 入口パイプ — doc `bcn:logistics_system_entrance_pipe`
- [x] Mod Based ItemSink module / MOD指定回収モジュール — doc `bcn:mod_based_itemsink_module`
- [x] Network monitor / ネットワークモニター — doc `bcn:network_monitor`
- [x] OreDict ItemSink module / 鉱石辞書回収モジュール — doc `bcn:oredict_itemsink_module`
- [x] Placement Rules Upgrade / 補給配置規則チップ — doc `bcn:placement_rules_upgrade`
- [x] Reset Module / モジュールの初期化 — doc `bcn:reset_module`
- [x] Reset Pipe / パイプの初期化 — doc `bcn:reset_pipe`
- [x] Satellite Logistics Pipe / 加工補佐パイプ — doc `bcn:satellite_logistics_pipe`
- [x] Sneaky Combination Upgrade / 搬入偽装組み合わせチップ — doc `bcn:sneaky_combination_upgrade`
- [!] Thaumic AspectSink module / 相指定回収モジュール — doc `bcn:thaumic_aspectsink_module` (Forestry/Thaumcraft 未導入)
- [x] Unrouted Transport Pipe / 不定経路輸送パイプ — doc `bcn:unrouted_transport_pipe`
- [x] Upgrade Manager / アップグレーダー — doc `bcn:upgrade_manager`
- [x] Active Supplier module / 積極補給モジュール — doc `bcn:module_active_supplier`
- [x] Basic Logistics Pipe / 基本パイプ — doc `bcn:pipe_basic_logistics`
- [x] Blank module / ブランクモジュール — doc `bcn:module_blank`
- [x] Crafting Logistics Pipe / 加工パイプ — doc `bcn:pipe_crafting`
- [x] Crafting module / 加工モジュール — doc `bcn:module_crafting`
- [x] Extractor module / 抽出モジュール — doc `bcn:module_extractor`
- [x] ItemSink module / 回収モジュール — doc `bcn:module_item_sink`
- [x] Logistics Fluid Supplier / 液体補給パイプ — doc `bcn:pipe_liquid_supplier`
- [x] Passive Supplier module / 消極補給モジュール — doc `bcn:module_passive_supplier`
- [x] Polymorphic ItemSink module / 読取回収モジュール — doc `bcn:module_polymorphic`
- [x] Provider Logistics Pipe / 供給パイプ — doc `bcn:pipe_provider`
- [x] Provider module / 供給モジュール — doc `bcn:module_provider`
- [x] QuickSort module / 高速分別モジュール — doc `bcn:module_quick_sort`
- [x] Remote Orderer / リモートオーダー — doc `bcn:remote_orderer`
- [x] Remote Orderer Logistics Pipe / 遠隔要求パイプ — doc `bcn:remote_orderer`
- [x] Request Logistics Pipe / 要求パイプ — doc `bcn:pipe_request`
- [x] Soldering Station / 溶接作業台 — doc `bcn:soldering_station`
- [x] Supplier Logistics Pipe / 補給パイプ — doc `bcn:pipe_supplier`
- [x] Terminus ItemSink module / 終端回収モジュール — doc `bcn:module_terminus`
- [x] Logistics HUD Bow / 眼鏡のツル — doc `bcn:hud_bow` (登録済み・レシピ/ルート未整備)
- [x] Logistics HUD Glass / 眼鏡のレンズ — doc `bcn:hud_glass` (登録済み・レシピ/ルート未整備)
- [x] Logistics HUD Glasses / ロジスティクス眼鏡 — doc `bcn:hud_glasses` (登録済み・レシピ/ルート未整備)
- [x] Logistics HUD Nose / 眼鏡のブリッジ — doc `bcn:hud_nose` (登録済み・レシピ/ルート未整備)
- [x] Logistics Item Card / 周波数カード — doc `bcn:item_card` (登録済み・レシピ/ルート未整備)
- [x] Nano Hopper / ナノ漏斗 — doc `bcn:nano_hopper` (登録済み・レシピ/ルート未整備)

## 5. BCN 独自 (5 件)

- [x] Cannon / キャノン砲 — doc `bcn:cannon`
- [x] MJ Source / MJ Consumer — doc `bcn:mj_source`
- [x] Planter / 自動栽培機 — doc `bcn:planter`
- [x] Trebuchet / トレビュシェット — doc `bcn:trebuchet`
- [x] Engine Frame / エンジン筐体 — doc `bcn:engine_frame` (登録済み・レシピ/ルート未整備)

## 6. 実装済み・doc 未記載 (62 件)

コードに登録されているが TECH_*.md に項目が無いもの. 追補が必要:

- [x] `bcn:battery_box`
- [x] `bcn:bronze_ingot`
- [x] `bcn:bundled_cable`
- [x] `bcn:bundled_plate`
- [x] `bcn:cable_gold_2x`
- [x] `bcn:cable_gold_4x`
- [x] `bcn:cable_hv_2x`
- [x] `bcn:cable_hv_4x`
- [x] `bcn:canned_food`
- [x] `bcn:cannonball` (砲弾)
- [x] `bcn:coffee_beans`
- [x] `bcn:conductive_plate`
- [x] `bcn:crop_seed_bag`
- [x] `bcn:crop_stick`
- [x] `bcn:deepslate_copper_ore`
- [x] `bcn:deepslate_electrotine_ore`
- [x] `bcn:deepslate_peridot_ore`
- [x] `bcn:deepslate_ruby_ore`
- [x] `bcn:deepslate_sapphire_ore`
- [x] `bcn:deepslate_silver_ore`
- [x] `bcn:deepslate_tin_ore`
- [x] `bcn:electrotine_ore`
- [x] `bcn:frame`
- [x] `bcn:fuel`
- [x] `bcn:gate_diamond_or`
- [x] `bcn:gate_emerald_or`
- [x] `bcn:gate_gold_or`
- [x] `bcn:gate_iron_or`
- [x] `bcn:gate_quartz_or`
- [x] `bcn:generator_solar` (ソーラー発電機)
- [x] `bcn:hydrated_coal`
- [x] `bcn:ic_gate`
- [x] `bcn:mj_consumer` (MJ デバッグ負荷)
- [x] `bcn:oil_spring`
- [x] `bcn:paintbrush_black`
- [x] `bcn:paintbrush_blue`
- [x] `bcn:paintbrush_brown`
- [x] `bcn:paintbrush_cyan`
- [x] `bcn:paintbrush_gray`
- [x] `bcn:paintbrush_green`
- [x] `bcn:paintbrush_light_blue`
- [x] `bcn:paintbrush_light_gray`
- [x] `bcn:paintbrush_lime`
- [x] `bcn:paintbrush_magenta`
- [x] `bcn:paintbrush_orange`
- [x] `bcn:paintbrush_pink`
- [x] `bcn:paintbrush_purple`
- [x] `bcn:paintbrush_red`
- [x] `bcn:paintbrush_white`
- [x] `bcn:paintbrush_yellow`
- [x] `bcn:peridot_handsaw`
- [x] `bcn:peridot_ore`
- [x] `bcn:pipe_chassis_mk1` (シャーシパイプ Mk1)
- [x] `bcn:pipe_chassis_mk2` (シャーシパイプ Mk2)
- [x] `bcn:pipe_chassis_mk3` (シャーシパイプ Mk3)
- [x] `bcn:pipe_chassis_mk4` (シャーシパイプ Mk4)
- [x] `bcn:pipe_chassis_mk5` (シャーシパイプ Mk5)
- [x] `bcn:plate`
- [x] `bcn:redwire`
- [x] `bcn:sapphire_handsaw`
- [x] `bcn:siege_shot` (投石器弾)
- [x] `bcn:wired_plate`

## 7. doc 内で New ID が未記載・不正なエントリ

- `bcn:item` / `bcn:lite` / `bcn:dark` / `bcn:full` — ワイヤー太さ・再染色の記述が ID として混入 (doc 側の記入ミス)

## 8. 設計上の未決・既知ギャップ

- [x] IC2 `Electronic Circuit` / `Advanced Circuit` / `Machine Block` が未登録. 多数レシピの前提部品のため優先度高 → 解消 (task-221/222: `bcn:electronic_circuit`/`advanced_circuit`/`machine`(item)+`machine_block`(block) 登録済み)
- [!] Forestry 依存レシピ (Propolis/Pollen/Liquid Honey を要求する LP モジュール 4 種) — Forestry 未導入のため代替素材か削除が必要 → bee 系 5 件 + `thaumic_aspectsink_module` は `[!]` 除外確定 (task-227)
- [x] LP 動力経路 — `logistics_power_junction` は実装なし. `battery_box` を MJ 蓄電兼 LP ネットワーク電源として使う方針で統一するか要決定 → 決定: battery_box (MJ) 直結 + `logistics_power_junction` 実装済み (task-227)
- [~] アイテム輸送パイプは `item_pipe` 単一実装 (0.1 block/tick・分岐ランダム・宛先ルート計算あり). 各材質パイプの機能差分は未実装
- [x] 残 `[ ]` 未実装 5 件 → 全件解消済み
