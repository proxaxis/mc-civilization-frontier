# task-223 報告: BCN IC2 装備, ツール, 武器, 爆発物

* 結果: 成功
* ビルド: `gradle build` BUILD SUCCESSFUL

## 実施内容

### 登録 (`BcnIc2Gear.java`, 40 アイテム)

* 防具 (ArmorMaterial + `Item.Properties.humanoidArmor`, 防御値あり)
  * ブロンズ 4 部位: `bronze_helmet` / `bronze_chestplate` / `bronze_leggings` / `bronze_boots` (doc `bcn:bronze_armor` に対応 — 4 id 分割で登録)
  * HAZMAT 4 部位: `hazmat_*` (doc `bcn:hazmat_suit`) + `rubber_boots` 別登録
  * `composite_vest` (胸のみ), `solar_helmet`, `static_boots`
  * ナノ 4 部位: `nano_*` (doc `bcn:nano_suits`), クアンタム 4 部位: `quantum_*` (doc `bcn:quantum_suits`) — `MjArmorItem` (MjBatteryItem 派生) で内蔵 MJ を持つ
  * `jetpack` (燃料式, 無消費の簡易版) / `electric_jetpack` (8 MJ/tick 消費)
* ツール
  * `mining_drill` / `diamond_drill` / `chain_saw` — `ElectricToolItem` (充電時に高速掘削, ブロック毎 MJ 消費, 枯渇で素手並み)
  * `electric_wrench` — `BcnWrenchItem` 準拠の回転動作 + 50 MJ/回
  * `electric_hoe` — 耕起 25 MJ/回
  * `electric_treetap` — 原木右クリックで 30% `bcn:rubber` ドロップ, 50 MJ/回
  * `mining_laser` — 視線 32 ブロック貫通破壊 (最大 10 個, 非固体は貫通, 岩盤で停止), 300+40/個 MJ
  * `nano_saber` — 右クリック ON/OFF (custom_data + グリント表示), ON 時 +16 ダメージ, 攻撃 200 MJ, 保持 2 MJ/tick
  * `od_scanner` (r6, 400 MJ) / `ov_scanner` (r9, 800 MJ) — 範囲鉱石を種別集計 + 最近傍座標をチャット表示
  * `eu_reader` — 機械右クリックで `MjStorageBlockEntity.energy()` 表示, 空中使用で逆手持ちの電池残量表示
  * `painter` — スニーク右クリックで 16 色巡回 (custom_data), 羊毛 / `bcn:insulated_wire_*` を右クリック染色
  * `toolbox` — vanilla `BundleItem` 流用の簡易携帯容器
* 爆発物 (独自 EntityType なし — renderer 登録回避の設計)
  * `dynamite` (投擲: 発射時にサーバー側で弾道即時計算→着弾点で威力 1.5 爆発), `sticky_dynamite` (着弾定置, 威力 1.8)
  * `dynamite_o_mote` — 視線先 64 ブロックへ遠隔起爆 (威力 2.5, 10 tick 後)
  * `industrialtnt` — 設置扱いで威力 5, 80 tick 信管
  * `nuke` — 威力 20 + 火災 + 周囲 Mob へ毒, 衰弱 + 放射能風パーティクル
  * 遅延起爆は `entity/BcnIc2GearEntities.java` の `scheduleBlast` スケジューラ (`ServerTickEvents.END_SERVER_TICK`) で消化. 投擲物, 設置物の実体は持たず, 爆発は `Level.explode` が描画するため renderer 不要

### 特殊効果の実装

* `HazmatSuitItem` — 4 部位フル装備で FIRE_RESISTANCE 持続付与 (60 tick 更新)
* `RubberBootsItem` — SLOW_FALLING 持続付与 (落下ダメージ軽減の簡易版)
* `SolarHelmetItem` — 日中 + 天空光 >=12 で胸スロットの `MjBatteryItem` へ 20 MJ/s 発電
* `StaticBootsItem` — 移動中に同様の充電
* `JetpackItem` / `ElectricJetpackItem` — 胸スロット装備中に "空中 + 上向き視線 + 降下" で推力 (キー入力検知が server 側不可のため視線条件で代替, 落下距離は毎 tick リセット)

### assets / data

* `assets/bcn/items/*.json` + `models/item/*.json` + `textures/item/*.png` — 42 品分. テクスチャは `resources/industrialcraft/assets/ic2/textures/` の実 IC2 素材を流用
* `data/bcn/recipe/*.json` — 40 レシピ (防具一式, ジェットパック, ツール全般, 爆発物). 公式構成を bcn 素材 (`steel_ingot`, `electronic_circuit`, `energy_crystal`, `advanced_alloy`, `carbon_plate`, `iridium_plate`, `cable_copper` 等) に写経
* `tools/fragments/task-223.json` — lang en/ja (42 品), item_tags `bcn:repairs/{bronze,rubber,iron,diamond}` (防具, ツールの修理素材) → `merge_fragments.py` で 84 件 merge 済み (treetap 等 6 キーは先行 fragment 済み)

## 完了 doc id 一覧

* `bcn:bronze_armor` (→ bronze_helmet/chestplate/leggings/boots 4 id で実装)
* `bcn:hazmat_suit` (→ hazmat_* 4 id), `bcn:rubber_boots`, `bcn:composite_vest`, `bcn:solar_helmet`, `bcn:static_boots`
* `bcn:nano_suits` (→ nano_* 4 id), `bcn:quantum_suits` (→ quantum_* 4 id)
* `bcn:jetpack`, `bcn:electric_jetpack`
* `bcn:mining_drill`, `bcn:diamond_drill`, `bcn:chain_saw`, `bcn:electric_wrench`, `bcn:electric_hoe`, `bcn:electric_treetap`, `bcn:mining_laser`, `bcn:nano_saber`, `bcn:od_scanner`, `bcn:ov_scanner`, `bcn:eu_reader`, `bcn:painter`, `bcn:toolbox`
* `bcn:dynamite`, `bcn:sticky_dynamite`, `bcn:dynamite_o_mote`, `bcn:industrialtnt`, `bcn:nuke`

計 29 doc id (40 アイテム登録).

## 未解決, 要判断

* `bcn:treetap` / `bcn:inslation_cutter` / `bcn:frequency_transmitter`: task-221 の `BcnIc2Mats` が先行登録済みのため重複登録を回避 (二重登録は起動時例外). inslation_cutter は mats 側が素アイテム登録のため ShearsItem 版への昇格は mats 側の判断待ち
* nano/quantum の "MJ でダメージ吸収" は高防御値, 高 toughness のみで代替 (被弾フックで MJ を削る実装は未導入の簡易版). 防具は内蔵 MJ を持つが現状充電の役割は solar/static/jetpack 連携向け
* `jetpack` (燃料式) は燃料消費なし, 推力弱めの簡易版. `electric_jetpack` は MJ 消費ありで動作する
* dynamite 投擲は軌道即時計算のため空中の見た目は無い (爆発自体は通常描画). 飛翔体の見た目が必要なら client renderer 経路が必要
* 並行タスク (task-222 IC2 機械, PR/LP 系) の編集中ファイルで一時的に compileJava が失敗したが, 対象側の修正後に BUILD SUCCESSFUL を確認. 本タスク起因のエラーはなし
