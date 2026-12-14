##  - task 222 BCN IC2 機械, 装置ブロック

* 結果: 成功
* 変更点:
  * `block/BcnIc2Machines.java` に IC2 機械, 装置ブロック 23 件 + アイテム 6 件 (matter, TFBP 5 種) を登録. `registerMachine` で block+item 同時登録, `registerItem` ヘルパを新設
  * 新規 java (block/): `BcnIc2ProcessorBlock` (汎用 MJ 加工機, machine 名 + 許容圧 MjPressure 持ち), `BcnIronFurnaceBlock`, `BcnRecyclerBlock`, `BcnMinerBlock`, `BcnTerraformerBlock`, `BcnTeslaCoilBlock`, `BcnPersonalSafeBlock`, `BcnCropMatronBlock`, `BcnTeleporterBlock`, `BcnScaffoldBlock`, `BcnReinforcedGlassBlock`, `BcnReinforcedDoorBlock` (TransparentBlock/DoorBlock は protected ctor のため薄い subclass)
  * 新規 java (block/entity/): `BcnIc2MachineEntities` (task-222 専用 BE 登録 8 種, `init()` は BcnIc2Machines.init から呼出) + `Ic2ProcessorBlockEntity`, `IronFurnaceBlockEntity`, `RecyclerBlockEntity`, `MinerBlockEntity`, `TerraformerBlockEntity`, `TeslaCoilBlockEntity`, `PersonalSafeBlockEntity`, `CropMatronBlockEntity`
  * 生成スクリプト `tools/gen_task222_assets.py` を新設し blockstates/models/items/textures/loot_table/recipe/processing と `tools/fragments/task-222.json` を一括生成 (244 ファイル). merge_fragments.py で lang/tags を本体へ merge 済み (冪等)
  * `data/bcn/processing/` に `electric_furnace`/`induction_furnace`/`iron_furnace`/`mass_fabricator`/`electrolyzer` を新設 (ファイル名=機種名で自動ロード)
* 実装の要点:
  * electric_furnace/induction_furnace/electrolyzer/mass_fabricator は汎用 processor BE + processing json (electric 160tick/3MJ, induction 70tick/6MJ, electrolyzer 水セル→電解水セル, mass_fabricator scrap→matter 1200tick/16MJ HV 受入)
  * iron_furnace は燃料燃焼式 (slot3 燃料, 効率 1.25x, 精錬は processing/iron_furnace.json 参照)
  * recycler は任意アイテムを 20tick/1.2MJ で処理し 1/8 で `bcn:scrap` 排出 (棒, 板ガラス, 雪玉, 足場はブラックリスト. scrap はレジストリ遅延解決)
  * miner は直下へ掘り進み掘ったマスに mining_pipe を残す (quarry 縮小版, ドロップは背面容器へ排出)
  * teleporter は設置位置を内部レジストリで追跡し右クリックで 512m 以内の最寄り別テレポーター直上へ転移 (frequency_transmitter 連携は未実装)
  * terraformer は TFBP 1 枚差込みで 9x9 範囲へ緩やかにブロック変換 (5 種 blueprint アイテム登録, empty_tfbp は task-221 側)
  * luminator は常時 light 15 の照明ブロック, tesla_coil は redstone 信号中に 4m 内へ 40tick 毎放電 (MJ 消費)
  * personal_safe は設置者 owner を記録し本人のみチェスト GUI を開く (RandomizableContainerBlockEntity 27 slot)
  * crop_matron は 9x3x9 内の crop_stick BE へ肥料/保水/除草ストックを適用 (3 スロット消費)
  * scaffold/iron_scaffold は足場アイテム所持で右クリックすると列天辺積上げと側面張出し, climbable タグ付与. magnetizer/trade_o_mat は登録+装飾
  * machine/advanced_machine は IC2 ではブロック (machine_block) なのでこちらでブロック登録 (下記要判断)
* 判明したこと:
  * `TransparentBlock`/`DoorBlock` のコンストラクタは protected のため subclass 経由が必須
  * 26.3 では `Player#displayClientMessage` が無い (sendSystemMessage を使用). `ItemStack#getTags` も無い (他タスクのエラー原因)
  * blockstates に `"render_type": "translucent"` キーで透過描画可能 (reinforced_glass/scaffold に使用)
  * processing ローダは未知アイテム参照でそのファイル全体をスキップするだけでクラッシュしない (electrolyzer/mass_fabricator の bcn:water_cell/bcn:scrap 等は task-221 着弾までレシピ未ロードのまま)
* 未解決, 要判断:
  * task-221 が `bcn:machine`/`bcn:advanced_machine` を item 登録していたため筐体ブロックは `bcn:machine_block`/`bcn:advanced_machine_block` で登録 (本家 IC2 の block id と一致). `bcn:machine` (item) と `bcn:machine_block` (block) が並存する形で統一するかどうかは要判断
  * task-221 の machine item 用に `models/item/{machine,advanced_machine}.json` を item/generated 形式へ修正済み (自分の古い block parent 参照を除去)
  * lang に死にキー `block.bcn.machine`/`block.bcn.advanced_machine` が残存 (fragments は削除機能なし, 実害なし)
  * `bcn:scrap`, `bcn:water_cell`, `bcn:electrolyzed_water_cell`, `bcn:empty_tfbp` 等は task-221 のものを参照. `bcn:weedex` は task-221 でも未登録だったため crop_matron の除草剤スロットは任意アイテム受付のまま
  * miner のパイプアイテム消費と OD スキャナ, マグネタイザーの昇降効果, trade_o_mat の売買, luminator の MJ 消費は簡易化 (登録+装飾 or 簡易動作)
  * 作業中に task-224 (lp) / task-228 (Pr) の未完了ファイルで一時的に compileJava が失敗していた. 検証は他タスクファイルを一時隔離した clean build + 復元で実施, 最終的に共有ツリー全体で `gradle clean build` BUILD SUCCESSFUL を確認
* 完了 doc id:
  * block/item: `bcn:electric_furnace`, `bcn:induction_furnace`, `bcn:iron_furnace`, `bcn:recycler`, `bcn:mass_fabricator`, `bcn:electrolyzer`, `bcn:miner`, `bcn:mining_pipe`, `bcn:teleporter`, `bcn:terraformer`, `bcn:luminator`, `bcn:magnetizer`, `bcn:tesla_coil`, `bcn:personal_safe`, `bcn:trade_o_mat`, `bcn:crop_matron`, `bcn:machine_block`, `bcn:advanced_machine_block`, `bcn:scaffold`, `bcn:iron_scaffold`, `bcn:reinforced_stone`, `bcn:reinforced_glass`, `bcn:reinforced_door`
  * item: `bcn:matter`, `bcn:tfbp_cultivation`, `bcn:tfbp_irrigation`, `bcn:tfbp_desertification`, `bcn:tfbp_chilling`, `bcn:tfbp_flatificator`
  * block_entity_type: `bcn:ic2_processor`, `bcn:iron_furnace`, `bcn:recycler`, `bcn:miner`, `bcn:terraformer`, `bcn:tesla_coil`, `bcn:personal_safe`, `bcn:crop_matron`
  * processing 機種: `electric_furnace`, `induction_furnace`, `iron_furnace`, `mass_fabricator`, `electrolyzer`
