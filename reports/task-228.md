# task-228 報告: BCN BuildCraft 残件 + 登録済み品の仕上げ

* 結果: 成功
* ビルド: `gradle build` BUILD SUCCESSFUL

## 実施内容

### 新規登録 `[ ]` (15 件 + gate)

* `BcnBcExtraBlocks` に追加 (BlockItem 付き)
  * `bcn:red_pipe_wire` / `blue_pipe_wire` / `green_pipe_wire` / `yellow_pipe_wire` — `PipeWireBlock` 新規 (独立細線ブロックとしての簡易実装, 十字モデル)
  * `bcn:cobblestone_structure_pipe` — 中空フレーム形状の Block (輸送なし, ワイヤー載せ台)
  * `bcn:facade` / `bcn:pipe_plug` — `BcnCoverBlock` 新規 (面貼り付き薄板, 厚み 2px/4px). パイプとの multipart 共存は未対応の簡易実装
  * `bcn:construction_mark` — `LandmarkBlock` 再利用 (active 切替で範囲体積を表示)
  * `bcn:requester` / `bcn:zone_planner` / `bcn:electronic_library` — 簡易装置 Block (`integration_table` 系と同じスタブ方式)
* `BcnBcExtraItems` に追加
  * `bcn:gate` — `GateItem(Kind.AND)` 再利用, 素の赤石ゲートとしてパイプに装着可
  * `bcn:pipe_sealant` / `bcn:lens` / `bcn:filter` — 素アイテム (部品)

### `[~]` 仕上げ

* chipset 8 種: `processing.assembly_table` レシピは既に存在していたため fragments に再収録 (merge 冪等, 差分 0)
* gate 一式 (`gate` 素 + iron/gold/quartz/diamond/emerald × and/or 計 11 レシピ): fragments `processing.assembly_table` へ BC 公式構成 (chipset + pipe_wire 各色) で追加
* gate_mod 4 種: assembly_table レシピ (`bcn:gate` + 素材 → mod 品). 装着手段は `BcnBcExtraItems.init()` の `UseBlockCallback` で実装 — mod 品を item_pipe に右クリックで装着 (gate="and" として動作, mod 固有の条件拡張は未実装)
* `engine_stone`: `MachineBlockEntities.ENGINE` 配線済み (固体燃料, LV 出力) を確認しクラフトレシピ追加 (丸石3 + ガラス + 石歯車2 + ピストン)
* `engine_frame`: 筐体レシピ追加 (鉄4 + 赤石 + 石歯車)
* `robot`: `RobotItem.useOn` → `docking_station` 設置で `RobotEntity` スポーンする起動経路を確認済み. レシピ追加 (鉄5 + redstone_crystal + ダイヤチップ2)
* `oil` / `oil_bucket` / `fuel_bucket`: ルート確認済み — `oil_spring`/油田採取 → `refinery` (oil→fuel 変換は `RefineryBlockEntity` 実装済み) → `FluidStorageUtil` 経由でバケツ充填. `OilFluid.getBucket()`=oil_bucket, `FuelFluid.getBucket()`=fuel_bucket で世界汲み取りも可能. 欠落 recipe/loot なし
* 4 色パイプワイヤー + `gate` + `facade` も assembly_table レシピ化 (BC 公式準拠)

### 新規クラフトレシピ (data/bcn/recipe)

`engine_stone`, `engine_frame`, `robot`, `cobblestone_structure_pipe`, `pipe_sealant` (緑染料/スライム両方), `pipe_plug`, `lens`, `filter`, `requester`, `zone_planner`, `electronic_library`, `construction_mark` の計 13 ファイル

### その他

* `tools/fragments/task-228.json`: lang_en/ja, `minecraft:mineable/pickaxe` block tag, `c:dyes` item tag, `processing.assembly_table` 29 レシピ → `merge_fragments.py` で 73 件 merge 済み
* assets: blockstate/model/items/loot_table/texture を全新規 id 分生成 (16x16 簡易テクスチャ)

## 完了 doc id 一覧

* `[ ]` → 実装: `bcn:blue_pipe_wire`, `bcn:cobblestone_structure_pipe`, `bcn:construction_mark`, `bcn:electronic_library`, `bcn:facade` (doc `bcn:facade_xxxx`), `bcn:filter`, `bcn:gate`, `bcn:green_pipe_wire`, `bcn:lens`, `bcn:pipe_plug`, `bcn:pipe_sealant`, `bcn:red_pipe_wire`, `bcn:requester`, `bcn:yellow_pipe_wire`, `bcn:zone_planner`
* `[~]` → 仕上げ: `bcn:chipset_redstone`, `bcn:chipset_iron`, `bcn:chipset_gold`, `bcn:chipset_quartz`, `bcn:chipset_diamond`, `bcn:chipset_pulsating`, `bcn:chipset_comp`, `bcn:chipset_emerald`, `bcn:gate_iron_and`, `bcn:gate_iron_or`, `bcn:gate_gold_and`, `bcn:gate_gold_or`, `bcn:gate_quartz_and`, `bcn:gate_quartz_or`, `bcn:gate_diamond_and`, `bcn:gate_diamond_or`, `bcn:gate_emerald_and`, `bcn:gate_emerald_or`, `bcn:gate_mod_clock_timer`, `bcn:gate_mod_redstone_fader`, `bcn:gate_mod_autarchic_pulsar`, `bcn:gate_mod_light_sensor`, `bcn:engine_stone`, `bcn:oil`, `bcn:oil_bucket`, `bcn:fuel_bucket`, `bcn:robot`, `bcn:engine_frame`
* `[!]` 伝導パイプ 7 件 (wooden/cobblestone/stone/quartz/iron/golden/diamond kinesis pipe): 廃止確定のため未着手のまま (MJ ケーブル網に統合済み)

## 未解決・要判断

* パイプワイヤー/facade/pipe_plug は multipart 共存を持たない簡易実装 (パイプ表面への実装着は `ItemPipeBlockEntity`/`BcnPipeBlock` の改修が必要で本タスクの編集範囲外)
* `gate` の mod 条件 (clock_timer のタイマー動作等) は未実装. 装着すると通常 AND ゲートとして動作する
* `requester`/`zone_planner`/`electronic_library` は GUI 未実装のスタブ装置 (既存 `integration_table` 等と同等)
* 初回ビルド時に他タスク (IC2 系, `BcnIc2Machines` 等) の作成途中コードで 47 エラーが出たが, 並行作業の完了後に BUILD SUCCESSFUL を確認. 本タスクのコード起因のエラーはなし
* `merge_fragments.py` 実行時に `task-221.json` (別タスクのフラグメント, 未 merge 状態だった) も一緒に 147 件 merge された. 冪等のため問題ないが, 該当タスク担当者へ共有すること
