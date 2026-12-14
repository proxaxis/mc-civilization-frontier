# task-227 報告: BCN LogisticsPipes 残件 (モジュール・液体パイプ・装置・ツール)

## 結果

- gradle build BUILD SUCCESSFUL
- 新規登録 43 件: アイテムパイプ 6, 液体パイプ 7, 装置ブロック 7, モジュール 8, アップグレード 7, ツール/管理アイテム 8
- [~] 仕上げ 6 件 (hud_bow/hud_glass/hud_nose/hud_glasses/item_card/nano_hopper): レシピ追加と基本機能実装 (item_card ペア登録, nano_hopper 吸出し, hud_glasses 簡易表示)
- 新規ソース: `lp/` 配下に `BcnLpExtras.java` (登録), `BcnLpExtraEntities.java` (BE レジストリ), `LpExtraPipeBlock(+Entity)`, `LpLiquidPipeBlock(+Entity)`, `LpLiquidKind`, `LpPowerJunctionBlock(+Entity)`, `LpSecurityStationBlock(+Entity)`, `LpTableBlock(+Entity)`, `LpTableKind`, `LpMonitorItem`, `LpUpgradeManagerItem`, `LpPipeControllerItem`, `LpDiskItem`, `LpSignCreatorItem`, `LpResetPipeItem`, `LpResetModuleItem`
- assets: `blockstates/`, `items/`, `models/block/`, `textures/` に新規分を生成 (パイプは既存 multipart パターン踏襲, ツール/モジュールは色相変更テクスチャ)
- loot: `data/bcn/loot_table/blocks/` に新規ブロック分を追加
- recipe: `data/bcn/recipe/` に新規 JSON を追加 (全登録品 + `reset_pipe_*` 全 LP パイプ→basic 復元, `reset_module_*` 全モジュール→module_blank 復元のリセット系を含む)
- lang: `tools/fragments/task-227.json` を `tools/merge_fragments.py` で en_us/ja_jp に merge 済み (104 entries, mineable/pickaxe タグ追加含む)

## 完了 doc id (新規登録)

| doc id | 登録 ID | 備考 |
| --- | --- | --- |
| `bcn:satellite_logistics_pipe` | `bcn:satellite_logistics_pipe` | 加工補佐パイプ (受動宛先) |
| `bcn:logistics_firewall_pipe` | `bcn:logistics_firewall_pipe` | 通過専用, シンク/供給にならない |
| `bcn:logistics_system_entrance_pipe` | `bcn:logistics_system_entrance_pipe` | item_card ペアで DESTINATION へ転送 |
| `bcn:logistics_system_destination_pipe` | `bcn:logistics_system_destination_pipe` | ENTRANCE からの転送を受ける |
| `bcn:logistics_inventory_system_connector` | `bcn:logistics_inventory_system_connector` | カード ID 同士の擬似接続 |
| `bcn:unrouted_transport_pipe` | `bcn:unrouted_transport_pipe` | 不定経路の素輸送パイプ |
| `bcn:logistics_liquid_basic_pipe` | `bcn:logistics_liquid_basic_pipe` | 隣接タンクへ 1 バケツ維持供給 |
| `bcn:logistics_liquid_connector_pipe` | `bcn:logistics_liquid_connector_pipe` | 液体網の接続専用 |
| `bcn:logistics_liquid_extractor_pipe` | `bcn:logistics_liquid_extractor_pipe` | 隣接タンクから吸出し |
| `bcn:logistics_liquid_insertion_pipe` | `bcn:logistics_liquid_insertion_pipe` | 隣接タンクへ挿入 |
| `bcn:logistics_liquid_provider_pipe` | `bcn:logistics_liquid_provider_pipe` | 供給元目印 + 通過 |
| `bcn:logistics_liquid_request_pipe` | `bcn:logistics_liquid_request_pipe` | 設定液体を要求供給 (supplier 方式) |
| `bcn:logistics_liquid_satellite_pipe` | `bcn:logistics_liquid_satellite_pipe` | 液体網宛先 |
| `bcn:logistics_power_junction` | `bcn:logistics_power_junction` | MJ 受電→LP 変換, 200 万 LP 蓄電 (動力方針どおり) |
| `bcn:logistics_eu_power_provider` | `bcn:logistics_eu_power_provider` | junction 簡易版 (50 万 LP) |
| `bcn:logistics_rf_power_provider` | `bcn:logistics_rf_power_provider` | junction 簡易版 (50 万 LP) |
| `bcn:logistic_security_station` | `bcn:logistic_security_station` | 権限管理 (簡易, doc id は s 1 個) |
| `bcn:logistics_crafting_table` | `bcn:logistics_crafting_table` | 材料要求+自動クラフト 9 スロット |
| `bcn:logistics_fuzzy_crafting_table` | `bcn:logistics_fuzzy_crafting_table` | コンポーネント無視マッチの作業台 |
| `bcn:logistics_request_table` | `bcn:logistics_request_table` | remote_orderer 据置版 (要求 UI 簡易) |
| `bcn:advanced_extractor_module` | `bcn:advanced_extractor_module` | フィルタ一致品のみ抽出 |
| `bcn:mod_based_itemsink_module` | `bcn:mod_based_itemsink_module` | 同 namespace のアイテム回収 |
| `bcn:creative_tab_based_itemsink_module` | `bcn:creative_tab_based_itemsink_module` | minecraft 系共有タグで近似 |
| `bcn:oredict_itemsink_module` | `bcn:oredict_itemsink_module` | 任意タグ共有で鉱石辞書相当 |
| `bcn:enchantment_sink_module` | `bcn:enchantment_sink_module` | エンチャ付きのみ回収 |
| `bcn:electric_buffer_module` | `bcn:electric_buffer_module` | MjBatteryItem 回収+供給登録 |
| `bcn:electric_manage_module` | `bcn:electric_manage_module` | 充電品の管理抽出 (フィルタ可) |
| `bcn:drone_terminus_module` | `bcn:drone_terminus_module` | 低優先の終端回収 |
| `bcn:fuzzy_upgrade` | `bcn:fuzzy_upgrade` | シンク系フィルタをコンポーネント無視一致 |
| `bcn:item_speed_upgrade` | `bcn:item_speed_upgrade` | 通過アイテム加速 |
| `bcn:placement_rules_upgrade` | `bcn:placement_rules_upgrade` | 配置規則 (設定は NBT 保持) |
| `bcn:sneaky_combination_upgrade` | `bcn:sneaky_combination_upgrade` | 搬入偽装組合せ (設定は NBT 保持) |
| `bcn:crafting_byproduct_extracting_upgrade` | `bcn:crafting_byproduct_extracting_upgrade` | 副産物排出 (設定は NBT 保持) |
| `bcn:fluid_crafting_upgrade` | `bcn:fluid_crafting_upgrade` | 液体加工補佐 (設定は NBT 保持) |
| `bcn:advanced_satellite_upgrade` | `bcn:advanced_satellite_upgrade` | 衛星拡張 (設定は NBT 保持) |
| `bcn:upgrade_manager` | `bcn:upgrade_manager` | パイプ/装置のアップグレード一覧表示 |
| `bcn:logistics_pipe_controller` | `bcn:logistics_pipe_controller` | パイプへのモジュール/アップグレード挿入 |
| `bcn:network_monitor` | `bcn:network_monitor` | 網のメンバー/電源/要求の表示 |
| `bcn:logistics_disk` | `bcn:logistics_disk` | 要求内容の記録ディスク (簡易) |
| `bcn:crafting_sign_creator` | `bcn:crafting_sign_creator` | 加工看板作成 (耐久 101) |
| `bcn:reset_pipe` | `bcn:reset_pipe` | パイプ設定初期化 (レシピで basic 復元) |
| `bcn:reset_module` | `bcn:reset_module` | モジュール設定初期化 (レシピで blank 復元) |

## [~] 仕上げ対応 (既存登録にレシピ+基本機能を追加)

| doc id | 対応 |
| --- | --- |
| `bcn:hud_bow` | shapeless レシピ追加 (鉄+レッドストーン) |
| `bcn:hud_glass` | shapeless レシピ追加 (ガラス板+シリコンチップ+強化ガラス) |
| `bcn:hud_nose` | shapeless レシピ追加 (鉄+レッドストーン+鉄チップ) |
| `bcn:hud_glasses` | 3 部品合成レシピ + 装着中にパイプを右クリで `LpMonitorItem.describe` の簡易内蔵表示 (UseBlockCallback) |
| `bcn:item_card` | レシピ追加 + パイプ右クリでペア ID を `custom_data` に書込/読出 (ENTRANCE/DESTINATION/INV_CONNECTOR で使用) |
| `bcn:nano_hopper` | レシピ追加 + パイプ右クリで接続コンテナから 1 個吸出して手元/ドロップ |

## [!] 除外 (Forestry/Thaumcraft 未導入のため実装せず)

- `bcn:apiary_refiller_module`
- `bcn:bee_analyzer_module`
- `bcn:beesink_module`
- `bcn:bee_analyzer_logistics_pipe`
- `bcn:beesink_logistics_pipe`
- `bcn:thaumic_aspectsink_module`

## 実装深度メモ

- パイプ挙動: 新規アイテムパイプは `LpExtraPipeBlockEntity` (既存 `LogisticsPipeBlockEntity` 継承) に集約. ENTRANCE はカード ID 一致の DESTINATION を探索して転送, INV_CONNECTOR は同 ID 同士を擬似接続, FIREWALL/UNROUTED/SATELLITE/DESTINATION はシンク・供給にならない受動/通過種別. 接続描画は既存 multipart を流用
- 液体パイプ: `LpLiquidKind` (BASIC/CONNECTOR/EXTRACTOR/INSERTION/PROVIDER/REQUEST/SATELLITE) で role 分岐. REQUEST/BASIC は `LiquidSupplierPipeBlockEntity` と同型で `LogisticsNetwork.members/route` を用いた網内タンクからの配送 (MJ 消費). それ以外は搬送/挿入/抽出のベース挙動
- 動力: `LpPowerJunctionBlockEntity` は `MjReceiver` 実装で MJ を LP に等価蓄電 (junction 200 万 LP, eu/rf provider は 50 万 LP の簡易版). 10 tick 毎に隣接パイプ網へ供給
- 作業台: `LpTableBlockEntity` (WorldlyContainer, 9 スロット) が隣接 LP パイプの網へ `requestItem` で材料要求し自動クラフト. FUZZY はテンプレート照合でコンポーネント無視, REQUEST は要求のみ. 手投入/ホッパー搬出入対応
- セキュリティ: `LpSecurityStationBlockEntity` は stationId と承認フラグのみの簡易実装. 網全体のアクセス拒否までは未接続
- モジュール: `LpModule` に 8 種追加. MOD_SINK/OREDICT_SINK/CREATIVE_TAB_SINK は `sharesTag` (タグ共有, vanillaOnly オプション) でフィルタ品との近似一致. ENCHANTMENT_SINK は `ItemStack.isEnchanted`. ELECTRIC_BUFFER/MANAGER は `MjBatteryItem` 対象. DRONE_TERMINUS は default route より優先の低順位シンク
- アップグレード: `LpModule` に 7 種追加. UPG_FUZZY (コンポーネント無視一致) と UPG_ITEM_SPEED (ディスパッチ加速) は動作実装, 残り 5 種は NBT 保持のみの設定スロット扱い
- ツール: `LpMonitorItem.describe(BlockEntity)` で網情報を文字列化 (hud_glasses からも再利用). `LpSignCreatorItem` は耐久 101. `LpResetPipeItem`/`LpResetModuleItem` は右クリでパイプ/モジュールをリセット + レシピ復元の二経路
- `reset_pipe` はブロックではなくアイテムとして実装 (task 9 の "設定初期化アイテム" 仕様に合致)

## 既存 lp/*.java への最小追記 (所有権上の報告)

- `lp/LpKind.java`: 6 kind 追加 (SATELLITE, FIREWALL, ENTRANCE, DESTINATION, INV_CONNECTOR, UNROUTED). いずれも moduleSlots=0 の受動種別
- `lp/LpModule.java`: モジュール 8 種 (ADVANCED_EXTRACTOR, MOD_SINK, CREATIVE_TAB_SINK, OREDICT_SINK, ENCHANTMENT_SINK, ELECTRIC_BUFFER, ELECTRIC_MANAGER, DRONE_TERMINUS) + アップグレード 7 種 (UPG_FUZZY, UPG_ITEM_SPEED, UPG_PLACEMENT, UPG_SNEAKY_COMBO, UPG_BYPRODUCT, UPG_FLUID_CRAFT, UPG_SATELLITE) を enum に追加
- `lp/LogisticsPipeBlockEntity.java`: import 追加 (`MjBatteryItem`, `BuiltInRegistries`), `sharesTag(a,b,vanillaOnly)` ヘルパ追加, シンク/抽出経路に新規モジュール kind の分岐を追加 (約 +100 行). 既存挙動は非変更

## 未解決・補足

- セキュリティステーションは登録+状態保持のみで, 網アクセス制御への組込みは今後の BE 更新タスク
- 作業台は GUI 未実装のためテンプレートは最初に投入したレシピを記憶する方式
- カード ID は `custom_data` に保持し視覚 UI なし. `logistics_disk` も簡易記録のみ
- 本タスク範囲外の IMPLEMENTATION_TECH LP 節残件 (mk2/mk3 パイプ, sneaky/disconnection 方向別アップグレード, remote_orderer 色違い, builder supplier 等) は未対応
