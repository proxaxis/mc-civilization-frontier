# task-226 報告: BCN Project:Red 照明・機械・チューブ・Blulectric

* 結果: 成功
* ビルド: `gradle build` BUILD SUCCESSFUL

## 実施内容

### 新規登録 `[ ]` (ブロック 70 + 素アイテム 4 = 74 id)

* `BcnPrDevices` に追加 (全て `registerDevice` で block+item 同時登録)
  * ランプ系 42: `lamp_<16色>` / `inverted_lamp_<16色>` (EnumMap, 32), `lantern` / `inverted_lantern`, `cage_lamp` / `inverted_cage_lamp`, `fixture` / `inverted_fixture`, `fallout_light` / `inverted_fallout_light` (10)
  * ボタン系 2: `illumar_button`, `illumar_feedback_button`
  * 機械 (Mechanical) 14: `block_breaker`, `deployer`, `ejector`, `filter`, `igniter`, `item_detector`, `transposer`, `buffer`, `relay`, `regulator`, `manager`, `sorting_machine`, `sortron`, `retriever`
  * チューブ 5: `pneumatic_tube`, `restriction_tube`, `tube_frame`, `redstone_tube_frame`, `support_frame` (`BcnFrameBlock` 再利用)
  * Blulectric 5: `blulectric_furnace`, `blulectric_transformer`, `charging_bench`, `thermopile`, `kinetic_generator`
  * バス系 4: `bus_converter`, `bus_input_panel`, `bus_randomizer`, `bus_transceiver`
* `registerItem` で素アイテム 4: `blulectric_motor`, `wooden_windmill`, `wooden_wind_turbine`, `sonic_screwdriver` (`BcnSonicScrewdriverItem`)

### 新規クラス (block/ 7 + block/entity/ 7)

* `BcnLampBlock` — `LIT` プロパティ. 赤石信号で ON/OFF (inverted 型は既定点灯, 信号で消灯). 光量 15. `getSignal` で反転版の動作を実装
* `BcnIllumarButtonBlock` — `FaceAttachedHorizontalDirectionalBlock` 系. `face/facing/powered/lit`, 押下で短時間 powered+lit (feedback 版は powered 状態を保持して表示)
* `BcnPrTubeBlock` — `BcnPipeBlock` 継承 (Conn 6 方向). `restriction`/`redstone` フラグ. redstone チューブは BE 保持信号を 15 出力
* `BcnPrMachineBlock` — `Kind` enum (14 種) + FACING. `PrMachineBlockEntity` を持つ BaseEntityBlock
* `BcnPrBlulectricBlock` — `Kind` (5 種) + FACING + ACTIVE. `MjMachineBlock` 系の向き付き機械
* `BcnPrBusBlock` — `Kind` (4 種) + FACING + POWERED + TRIGGERED. 隣接信号を変換して出力. 連鎖時の無限ループ防止のため 0/非0 閾値変化時のみ再通知
* `BcnSonicScrewdriverItem` — 電動ドライバー. `BcnWrenchItem` と同等の `facing` 回転機能を MJ 充電付きで提供 (bt_battery と同じ `MJ_STORED` コンポーネント)
* `block/entity/BcnPrDeviceEntities` — 本タスク専用 BE 型レジストリ (PR_TUBE / PR_MACHINE / PR_CONSUMER / PR_TRANSFORMER / PR_GENERATOR の 5 型). `BcnPrDevices.init()` から初期化. `BuildCraftNeo` からは既存行で `BcnPrDevices.init()` が呼ばれることを確認済み
* `PrTubeBlockEntity` — `ItemPipeBlockEntity` のトランジット機構継承 + redstone 信号保持. `restriction` チューブは出口優先度を下げる
* `PrMachineBlockEntity` — redstone 立上りトリガの簡易機械動作. Kind 別に「正面破壊/設置/吸込み/排出/在庫中継/着火/検知信号」を実装 (複雑なフィルタ条件・遠隔系は簡易版)
* `PrConsumerBlockEntity` — `MjStorageBlockEntity` 継承. MJ を消費して製錬 (furnace) / bt_battery 充電 (charging_bench)
* `PrTransformerBlockEntity` — `MjPressure` 変換 (LV↔MV 等の packetSize 変換)
* `PrGeneratorBlockEntity` — `EnvGeneratorBlockEntity` 継承. thermopile は隣接溶岩+水/氷の温度差で発電, kinetic_generator はブレードアイテム (wooden_windmill/wind_turbine) 装着 + 高度で `computeRate` 算出

### アセット/データ (生成スクリプト `/tmp/gen226.py`, 468 ファイル)

* blockstates: lamp 系は `lit` 2 態, 機械/blulectric は FACING 6 方向回転 (blulectric は ACTIVE も), バスは facing×powered×triggered 24 態, illumar_button は face×facing×powered×lit 48 態, チューブ 4 種は `item_pipe.json` の multipart をクローンして `ptube_`/`rtube_`/`dtube_` モデルへ差替, `support_frame` は `frame.json` を再利用
* models/block: lamp は cube_all (on/off 各 1), 機械類は orientable (既存 `machine_side`/`machine_top` + 個別 front), チューブは item_pipe モデルをクローン
* models/item + items/: 全 BlockItem と素アイテム 4 件
* textures: 16x16 簡易生成 (lamp 32, 照明 8, ボタン 2, 機械 front 23, チューブ 6, アイテム 4)
* loot_table/blocks: 70 件 (全ブロック自己ドロップ)
* recipe: lamp 各色素材+再染色 (`#bcn:lamps` タグ), 反転化 (redstone_torch), 照明 4 種+反転 4, ボタン 2, 機械 14, チューブ 5, blulectric 5, バス 4, アイテム 4 の計 50 ファイル. 素材は BC/PR 公式を参考に bcn 既存品 (electrotine_ingot, copper_coil, sail, peridot, bt_battery, infused_silicon 等) で構成

### fragments

* `tools/fragments/task-226.json`: lang_en/ja 各 74 件, `minecraft:mineable/pickaxe` block tag 70 件, `bcn:lamps` item tag 32 件 → `merge_fragments.py` で 244 件 merge 済み
* 同時実行で `task-225.json` (別タスク) も 229 件 merge された. 冪等のため問題ないが共有推奨

## 実装深度 (機能別)

* lamp/照明系: 実用レベル. 赤石 ON/OFF + 反転版, 16 色, 光量・モデル・再染色レシピ完備
* illumar_button: 実用レベル. 面設置ボタン + 発光. feedback 版は信号保持表示のみの簡易差分
* 機械 14 種: 簡易実装. 赤石立上りで単発動作 (break/deploy/eject/suck/drop/ignite/detect). フィルタ条件・複数コンテナ在庫調整・遠隔取出しは単純化 (GUI なし, 内部ロジックのみ)
* チューブ: `ItemPipeBlockEntity` の実装済み輸送を継承するため輸送自体は実用. 優先度/ルーティングの高度な判定は簡易 (restriction=出口優先度低下のみ)
* Blulectric: MJ 系への代替実装. furnace/charging_bench は MJ 消費で動作, transformer は packetSize 変換, thermopile/kinetic_generator は環境発電 (EnvGenerator の仕組みそのまま). ブルー電力独自の電圧系ではない
* バス系 4: 登録 + 簡易信号変換のみ (neighbor 信号の中継/反転/乱数トリガ相当). bundled ケーブルとのプロトコル連携は未実装
* sonic_screwdriver: 回転ツールとして実用. 高度な対話 UI なし

## 完了 doc id 一覧

* `[ ]` → 実装: `bcn:lamp_*` (16), `bcn:inverted_lamp_*` (16), `bcn:lantern`, `bcn:inverted_lantern`, `bcn:cage_lamp`, `bcn:inverted_cage_lamp`, `bcn:fixture`, `bcn:inverted_fixture`, `bcn:fallout_light`, `bcn:inverted_fallout_light`, `bcn:illumar_button`, `bcn:illumar_feedback_button`, `bcn:block_breaker`, `bcn:deployer`, `bcn:ejector`, `bcn:filter`, `bcn:igniter`, `bcn:item_detector`, `bcn:transposer`, `bcn:buffer`, `bcn:relay`, `bcn:regulator`, `bcn:manager`, `bcn:sorting_machine`, `bcn:sortron`, `bcn:retriever`, `bcn:pneumatic_tube`, `bcn:restriction_tube`, `bcn:tube_frame`, `bcn:redstone_tube_frame`, `bcn:support_frame`, `bcn:blulectric_furnace`, `bcn:blulectric_transformer`, `bcn:charging_bench`, `bcn:thermopile`, `bcn:kinetic_generator`, `bcn:bus_converter`, `bcn:bus_input_panel`, `bcn:bus_randomizer`, `bcn:bus_transceiver`, `bcn:blulectric_motor`, `bcn:wooden_windmill`, `bcn:wooden_wind_turbine`, `bcn:sonic_screwdriver`
* `[~]` → 既存確認/連携: `bcn:bt_battery`, `bcn:bt_battery_box` (charging_bench の充電対象として連携済み, 変更なし), `bcn:frame` (`support_frame`/`tube_frame` 素材として参照)

## 未解決・要判断

* 機械 14 種は GUI なしの簡易動作. PR 本来のフィルタ設定/カラータグ/遠隔取出しは別タスクでの拡張が必要
* バス系は信号ブロックとしての最小動作のみ. `bundled_cable`/`insulated_wire` との通信プロトコル統合は未実装
* 初回 compileJava 時に別タスク所有の `lp/` パッケージ (`BcnLpExtraEntities` 等, `BcnLpExtras` の未追加フィールド参照) で約 20 エラーが出たが, 並行作業の完了後に BUILD SUCCESSFUL を確認. 本タスク起因のエラーはなし. `BcnPrTubeBlock` の import 欠落 1 件のみ修正済み
* レシピは全て crafting_table (shapeless/shaped). PR 本来の専用加工機レシピ化は行っていない
* `sonic_screwdriver` の lang キーは `item.bcn.sonic_screwdriver` で新規 (既存 `item.bcn.screw_driver` とは別物)
