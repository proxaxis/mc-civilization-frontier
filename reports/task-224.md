# task-224 報告: BCN IC2 作物・酒造・食品・バニラ割当整理

## 結果

- gradle build BUILD SUCCESSFUL
- 作物種追加: `crop/BcnCropType.java` に ROSE (バラ, 種=ポピー, 収穫=赤染料), FLOWER (タンポポ, 種=タンポポ, 収穫=黄染料), MUSHROOM (榎茸, 種=茶キノコ, 収穫=茶/赤キノコ), RUBBERTREE (ゴムの木, 種なし=交差育種・種袋経由のみ, 収穫=rubber) を追加. WEED/WHEAT/PUMPKIN/CARROT/POTATO/MELON/SUGARCANE/BEETROOT/COCOA/NETHER_WART/COFFEE/HOPS は既存
- 種袋対応: `BcnSeedBagItem` は作物種 ID をコンポーネント保持するため追加種もそのまま植え付け・ドロップ可能. `CropStickBlockEntity.dropContents` で破壊時に種袋ドロップする既存仕様で充足. コード追加不要
- 酒造マグ追加: `item/BcnIc2Extra.java` に `registerMug` 相当ヘルパを実装し 13 種を登録 (飲用で MobEffects 付与, 飲用後 `bcn:stone_mug` 返却, stacksTo 16)
- `bcn:industrial_credit` を無機能コインアイテムとして登録
- assets: `assets/bcn/items/`, `assets/bcn/models/item/`, `assets/bcn/textures/item/` に 14 件ずつ新規追加 (テクスチャは既存マグの色相変更版と描画コイン)
- lang: `tools/fragments/task-224.json` を `tools/merge_fragments.py` で en_us/ja_jp に merge 済み (28 entries)

## 完了 doc id (新規登録)

| doc id | 登録 ID | 備考 |
| --- | --- | --- |
| `bcn:industrial_credit` | `bcn:industrial_credit` | 金貨換算用コイン |
| `bcn:brew` | `bcn:mug_brew` | 仕込液 (発酵初期) |
| `bcn:watery` | `bcn:mug_watery` | 熟成軸 |
| `bcn:lite` | `bcn:mug_lite` | 熟成軸 |
| `bcn:strong` | `bcn:mug_strong` | 熟成軸 |
| `bcn:thick` | `bcn:mug_thick` | 熟成軸 |
| `bcn:stodge` | `bcn:mug_stodge` | 熟成軸 |
| `bcn:dragonblood` | `bcn:mug_dragonblood` | 最長熟成の極上麦酒 |
| `bcn:soup` | `bcn:mug_soup` | 比率軸 強度1 |
| `bcn:alcfree` | `bcn:mug_alcfree` | 比率軸 強度2 |
| `bcn:white` | `bcn:mug_white` | 比率軸 強度3 |
| `bcn:dark` | `bcn:mug_dark` | 比率軸 強度5 |
| `bcn:full` | `bcn:mug_full` | 比率軸 強度6 |
| `bcn:black` | `bcn:mug_black` | 比率軸 強度7 |
| `bcn:rose` | 作物種 `rose` | 支柱作物として登録 (アイテム登録なし) |
| `bcn:flower` | 作物種 `flower` | 支柱作物として登録 (アイテム登録なし) |
| `bcn:mushroom` | 作物種 `mushroom` | doc 名は TFBP "榎茸" だが作物として充足 (TFBP 側は task-222 管轄) |
| `bcn:rubbertree_wood` | 作物種 `rubbertree` | 部分充足. rubber 収穫作物として対応, 原木ブロック自体は未実装 |

## バニラ/既存充足対応表 (新規登録なし)

| doc id | 充足先 |
| --- | --- |
| `bcn:wheat` | 作物種 WHEAT (種 `minecraft:wheat_seeds`, 収穫 `minecraft:wheat`) |
| `bcn:pumpkin` | 作物種 PUMPKIN (`minecraft:pumpkin`) |
| `bcn:melon` | 作物種 MELON (`minecraft:melon`) |
| `bcn:cocoa` | 作物種 COCOA (`minecraft:cocoa_beans`) |
| `bcn:sugar_canes` | 作物種 SUGARCANE (`minecraft:sugar_cane`, IC2 の "Reed" 表記に相当) |
| `bcn:nether_wart` | 作物種 NETHER_WART (`minecraft:nether_wart`) |
| `bcn:weed` | 作物種 WEED (雑草仕様は CropStickBlockEntity 実装済み) |
| `bcn:beer` | `bcn:mug_beer` (BcnItems 既存, BoozeBarrel 出力先) |
| `bcn:ale` | `bcn:mug_ale` (BcnItems 既存, BoozeBarrel 出力先) |
| `bcn:youngster` | `bcn:mug_youngster` (BcnItems 既存, BoozeBarrel 出力先) |
| `bcn:rum` | `bcn:mug_rum` + 熟成版 `bcn:mug_rum_aged` (BcnItems 既存, BoozeBarrel 出力先) |
| `bcn:black_stuff` | `bcn:mug_black_stuff` (BcnItems 既存, 失敗作出力) |
| `bcn:coffee` | `bcn:mug_coffee` (BcnItems 既存) |
| `bcn:cold_coffee` | `bcn:mug_cold_coffee` (BcnItems 既存) |
| `bcn:dark_coffee` | `bcn:mug_dark_coffee` (BcnItems 既存) |
| `bcn:food_can` | `bcn:canned_food` (既存登録と同一品, 重複登録せず統合扱い) |
| `bcn:diamond` | `minecraft:diamond` |
| `bcn:torch` | `minecraft:torch` |
| `bcn:piston` | `minecraft:piston` |
| `bcn:sticky_piston` | `minecraft:sticky_piston` |
| `bcn:rail` | `minecraft:rail` |
| `bcn:obsidian` | `minecraft:obsidian` |
| `bcn:gunpowder` | `minecraft:gunpowder` |
| `bcn:bucket` | `minecraft:bucket` (IC2 版バケツは不要と判断, vanilla 扱い) |
| `bcn:jungle_wood` | `minecraft:jungle_log` (ITEMS.md 記載どおりゴムの木加工先と同じ扱い) |
| `bcn:jungle_wooden_planks` | `minecraft:jungle_planks` |

## 未解決・補足

- `BoozeBarrelBlockEntity` は編集不可ファイルのため, 樽の出力は既存マッピング (rum/rum_aged/youngster/beer/ale/black_stuff) のまま. 新規バリアント 13 種はレジストリ登録のみで樽出力には未接続. 熟成軸・比率軸の出力分岐は BE 更新タスク側で対応要
- `bcn:mushroom` の doc は TFBP "榎茸" (terraformer blueprint). TFBP アイテム登録は task-222 管轄のため本タスクでは作物充足のみ
- `bcn:rubbertree_wood` の原木・苗木ブロックは worldgen 側で未実装. 作物種で rubber 入手経路は確保済み
- blackthorn/cyazint/stickreed/venomilia/aurelia/dandelion/tulip/ferru/redwheat/reedzia は ITEMS.md 農業節に記載が無いため仕様どおり未追加
- CARROT/POTATO/BEETROOT の作物種は既存だが doc 行は無し
- `bcn:mushroom` 食品 (mushroom stew 等) はバニラ `minecraft:mushroom_stew` で充足, 追加登録なし
