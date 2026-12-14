> [ガイド](./GUIDE.md) > [科学技術ガイド](./GUIDE_TECH.md) > 科学技術の追加資源

# 科学技術の追加資源

BCN で追加される鉱石、鉱石粉、インゴット、オイルなどの資源.

## `Oil` - `黒オイル`

稀にマップ上に油田形式で発見できる液体. 油田は砂漠バイオーム、海洋バイオーム、ジ・エンドで見つかりやすい. 特に砂漠では、油田と別にオイル溜まりが生成される事がある. 砂漠と海洋に油田バイオームがあり、見つけることさえできれば大量のオイルが確保できる. 大型油田の底には油源泉が存在する可能性があり、存在していればそこからまれに黒オイルが湧き出す. 液体としての性質は、無限水源が作れない以外は実質 "黒くなった水" であり、エンダーマンやブレイズはダメージを受け、サトウキビも植えられ、溶岩を黒曜石にでき、プレイヤーが泳いでも毒やダメージは受けない. 広がる速度は遅く、溶岩のように3マスまでしか広がらない. 近くに炎があると燃え移るので注意. 燃えると油源は消失する (油流になる) が、油流は自然消滅するまで燃え続ける. 

![](assets/tech_items/bc_BlockOil.png)

<!-- クラフト不可. 生成条件 -> 油溜まり=脈14×3個/一様8〜56(砂漠・海洋のみ) + 同1個/-32〜56(全域). 地表油田=砂漠1/200・海洋1/250, 砂漠油湖=1/80 -->

## `Oil Bucket` - `黒オイルバケツ`

`Oil` を `Bucket` ですくうと手に入る. 他にも、`Oil` の入った `Tank` を `Bucket` で右クリしても手に入る.

![](assets/tech_items/bc_CraftingOilBucket.png)

## `Fuel Bucket` - `金オイルバケツ`

`Refinery` で `Oil` を精製して得られる `Fuel` を `Bucket` に入れたもの. `Combustion Engine` の主燃料で、`Oil` より燃焼効率が高い.

![](assets/tech_items/bc_IconFuelBucket.png)

## `Energy Crystal` - `エナジークリスタル`

絶縁性の `Diamond` に半導性を付与し蓄電可能にしたもの. 65536 MJ (およそ 6 万) の保持が可能で、`MFE Unit` および `MFS Unit` で充電、放電が可能. 機械装置では、`Induction Furnace` でのみ使用可能.

![](assets/tech_items/ic2_エナジークリスタル.png)

<!-- レシピ: `Redstone` x8 + `Diamond` x1 -> [Crafting Table]{`AAA`,`ABA`,`AAA`} -> `Energy Crystal` x1 -->

## `Lapotron Crystal` - `ラポトロンクリスタル`

`Energy Crystal` の上位版で 1,048,576 MJ (およそ 100 万) ほど保持が可能. `MFS Unit` でのみ充電、放電が可能.

![](assets/tech_items/ic2_ラポトロンクリスタル.png)

<!-- レシピ: `Lapis Lazuli` x6 + `Circuit` x2 + `Energy Crystal` x1 -> [Crafting Table]{`ABA`,`ACA`,`ABA`} -> `Lapotron Crystal` x1 -->

## `Tesla Coil` - `テスラコイル`

攻撃型の防衛装置. 内部に 8,192 MJ (およそ 8千) のストレージを持ち、 蓄電量に応じたダメージを範囲内のキャラクター全てに与える(分散なし). 建造物やドロップアイテムにまったく被害を出さすに敵を始末出来る. しかし、いかなるキャラクターでも射程内ならダメージを受けるため扱いには注意が必要. 防具で軽減できるとはいえ、最大電力ではハート 12.5 個分もの威力になるため即死しかねない. 中圧まで対応. 攻撃範囲はコイルを中心に 9x9x9. 1回の放電で全電力を消費する. レッドストーン入力が必要で、入力されている間は2秒毎に (最低稼働電力が溜まっていれば) 放電を行う.

![](./assets/tech_items/ic2_テスラコイル.png)

<!-- レシピ: `Redstone` x5 + `MV Transformer` x1 + `Refined Iron Ingot` x2 + `Circuit` x1 -> [Crafting Table]{`AAA`,`ABA`,`CDC`} -> `Tesla Coil` x1 -->

## `Refined Iron` - `精錬鉄`

`Iron Ingot` を更に `Furnace`、`Iron Furnace`、`Electric Furnace`、`Induction Furnace` などで精錬することで精製出来る上質な鉄. 本作ではこれを主体として機械や道具を作ることになる. `Macerator` で粉砕すると `Iron Dust` になるので、普通の鉄に戻すことが可能.

![](assets/tech_items/ic2_精錬鉄.png)

<!-- レシピ: `Iron Ingot` x1 -> [Furnace] -> `Refined Iron` x1 -->
<!-- レシピ: `Iron Ingot` x1 -> [Iron Furnace] -> `Refined Iron` x1 -->
<!-- レシピ: `Iron Ingot` x1 -> [Electric Furnace] -> `Refined Iron` x1 -->
<!-- レシピ: `Iron Ingot` x1 -> [Induction Furnace] -> `Refined Iron` x1 -->
<!-- レシピ: `Refined Iron` x1 -> [Macerator] -> `Iron Dust` x1 -->

## `Mixed Metal Ingot` - `合金インゴット`

`Refined Iron Ingot` と `Bronze Ingot` と `Aluminium` の三種類の金属を組み合わせて作れる. このままでは何にも使えない.

![](assets/tech_items/ic2_合金インゴット.png)

<!-- レシピ: `Refined Iron Ingot` x3 + `Bronze Ingot` x3 + `Aluminium` x3 -> [Crafting Table]{`AAA`,`BBB`,`CCC`} -> `Mixed Metal Ingot` x2 -->

## `Advanced Alloy` - `合金板`

`Mixed Metal Ingot` を `Compressor` で圧縮したもの.

![](assets/tech_items/ic2_合金板.png)

<!-- レシピ: `Mixed Metal Ingot` x1 -> [Compressor] -> `Advanced Alloy` x1 -->

## `Dense Copper Plate` - `銅板`

`Copper Ingot` 8枚を `Compressor` にかけると出来る中間素材.

![](./assets/tech_items/ic2_銅板.png)

<!-- レシピ: `Copper Ingot` x8 -> [Compressor] -> `Dense Copper Plate` x1 -->

## `Iridium Ore` - `イリジウム鉱石`

`Matter` を 7 個組み合わせることで `Iridium Ore` が製作可能. 自然界には生成されない.

![](assets/tech_items/ic2_イリジウム鉱石.png)

<!-- レシピ: `Matter` x7 -> [Crafting Table]{`AAA`,`0A0`,`AAA`} -> `Iridium Ore` x1 -->

## `Iridium Plate` - `イリジウムプレート`

イリジウム鉱石を組み合わせることでイリジウム板が製作可能.

![](assets/tech_items/ic2_イリジウムプレート.png)

<!-- レシピ: `Iridium Ore` x4 + `Plate Advanced Alloy` x4 + `Diamond` x1 -> [Crafting Table]{`ABA`,`BCB`,`ABA`} -> `Iridium Plate` x1 -->

## `Coal Dust` - `石炭の粉`

`Coal` を `Macerator` で砕いたもの. `Charcoal` で作ることは出来ない. なお、`Block of Coal` を `Macerator` で砕くこともでき、その場合は 9 個の `Coal Dust` ができる.

![](assets/tech_items/ic2_Coal_Dust.gif)

<!-- レシピ: `Coal` x1 -> [Macerator] -> `Coal Dust` x1 -->
<!-- レシピ: `Block of Coal` x1 -> [Macerator] -> `Coal Dust` x9 -->

## `Bronze Dust` - `ブロンズの粉`

`Copper Dust` と `Tin Dust` を混ぜたもの. 精錬することでインゴットになる.

![](assets/tech_items/ic2_Bronze_Dust.gif)

<!-- レシピ: `Copper Dust` x3 + `Tin Dust` x1 -> [Crafting Table]{`AA0`,`AB0`,`000`} -> `Bronze Dust` x2 -->

## `Clay Dust` - `粘土の粉`

`Clay` を `Macerator` で砕いたもの.

![](./assets/tech_items/ic2_粘土の粉.png)

<!-- レシピ: `Clay` x1 -> [Macerator] -> `Clay Dust` x2 -->

## `Raw Carbon Fible` - `炭素繊維`

`Coal Dust` を組み合わせて作成する.

![](./assets/tech_items/ic2_炭素繊維.png)

<!-- レシピ: `Coal Dust` x4 -> [Crafting Table]{`AA0`,`AA0`,`000`} -> `Raw Carbon Fible` x1 -->

## `Raw Carbon Mesh` - `炭素メッシュ`

`Raw Carbon Fible` を組み合わせて作成する.

![](./assets/tech_items/ic2_炭素メッシュ.png)

<!-- レシピ: `Raw Carbon Fible` x2 -> [Crafting Table]{`A00`,`A00`,`000`} -> `Raw Carbon Mesh` x1 -->

## `Carbon Plate` - `カーボンプレート`

ナノスーツなどの材料になる.

![](assets/tech_items/ic2_カーボンプレート.png)

<!-- レシピ: `Raw Carbon Mesh` x1 -> [Compressor] -> `Carbon Plate` x1 -->

## `Rubber tree` - `ゴムの木`

新しい木のひとつ.  `Log`・`Leaves`・`Sapling`・`Rubber Sap` で構成される. `Rubber tree` は湿地帯のバイオームに多く見られ、寒冷地では群生量が少ない. `Rubber tree` の `Leaves` を壊すと `Rubber tree` の `Sapling` が手に入る. `Rubber tree` の `Log` を伐採、もしくは `Rubber Sap` が出ている部分に `Treetap` または `Electric Treetap` を使うと `Rubber Sap` が手に入る. `Rubber Sap` を採取した後、時間が経つと再び採取できるようになる. `Rubber Sap` が復活する前に再度それらを使っても `Rubber Sap` が追加で手に入る可能性があるが、穴が潰れて `Rubber Sap` が出てこなくなる可能性もあるので注意. `Rubber tree` の `Log` は、`Crafting Table` で加工すると `Jungle tree` からできるものと同じ `Planks` が3個に、 精錬すると `Jungle tree` の `Log` になる.

![](assets/tech_items/ic2_ゴムの木.png)

<!-- クラフト不可の自然生成物 -->

## `Rubber` - `ゴム`

`Rubber tree` から得られる素材を加工したもので主に各種ケーブルを作るときに使う.

* `Rubber Sap` -> 精錬: 1個
* `Rubber Sap` -> 抽出機: 3個
* `Rubber tree` の `Log` -> 抽出機: 1個
* `Rubber tree` の `Sapling` -> 抽出機: 1個

![](assets/tech_items/ic2_ゴム.gif)

<!-- レシピ: `Rubber Sap` x1 -> [Furnace] -> `Rubber` x1 -->
<!-- レシピ: `Rubber Sap` x1 -> [Iron Furnace] -> `Rubber` x1 -->
<!-- レシピ: `Rubber Sap` x1 -> [Electric Furnace] -> `Rubber` x1 -->
<!-- レシピ: `Rubber Sap` x1 -> [Induction Furnace] -> `Rubber` x1 -->
<!-- レシピ: `Rubber Sap` x1 -> [Extractor] -> `Rubber` x3 -->
<!-- レシピ: `Rubber tree Log` x1 -> [Extractor] -> `Rubber` x1 -->
<!-- レシピ: `Rubber tree Sapling` x1 -> [Extractor] -> `Rubber` x1 -->

## `Silicon Chip` - `シリコンチップ基板`

中間素材.

![](assets/tech_items/pr_CraftSiliconChip.png)

<!-- 実装メモ
* 源流MOD: PR,Origin: `projectred_core:silicon_chip`,New: `bcn:silicon_chip`
* レシピ: `Infused Silicon` x1 + `Plate` x3 -> `Silicon Chip` x1
* レシピ配置図: `0A0`,`BBB`
* 専用GUI: 無
-->

## `Energized Silicon Chip` - `不純物入りシリコンチップ基板`

中間素材.

![](assets/tech_items/pr_CraftEnergizedSiliconChip.png)

<!-- 実装メモ
* 源流MOD: PR,Origin: `projectred_core:energized_silicon_chip`,New: `bcn:energized_silicon_chip`
* レシピ: `Energized Silicon` x1 + `Plate` x3 -> `Energized Silicon Chip` x1
* レシピ配置図: `0A0`,`BBB`
* 専用GUI: 無
-->

## `Plate Assembly` - `アセンブリ基板`

中間素材. 二枚のワイヤー基盤を仕込んで、小さな櫓状に組み上げた装置. 配列素子の作成に使用する.

![](assets/tech_items/pr_CraftPlateAssembly-1.7.10.png)

<!-- 実装メモ
* 源流MOD: PR,Origin: `-`,New: `bcn:plate_assembly`
* レシピ: `Stone Wafer` x3 + `Stick` x2 + `Stone Redwire` x2 -> `Plate Assembly` x1
* 専用GUI: 無
-->

## `Red Alloy Ingot` - `赤合金インゴット`

レッドストーンを添加し合金化した金属. これを材料にして作られる各種ワイヤーは、 レッドストーンパウダーの実に16倍(256マス)という脅威の伝達距離を誇る. 銅インゴットからも作成可能.

![](assets/tech_items/pr_CraftRedAlloyIngot.png)

<!-- 実装メモ
* 源流MOD: PR,Origin: `projectred_core:red_ingot`,New: `bcn:red_ingot`
* レシピ: 赤鉄化合物を精錬
* 専用GUI: 無
-->

## `Silicon Boule` - `高純度シリコン`

◆合金かまど(Alloy Furnace)で精錬 石炭でも木炭でも作成可能 ICチップの素材としてお馴染みのシリコン. 半導体として高い適性を持つ. ちなみに"Boule"とは、棒状に成長させた巨大な単結晶のこと.

![](assets/tech_items/pr_CraftSiliconBoule.png)

<!-- 実装メモ
* 源流MOD: PR,Origin: `projectred_core:boule`,New: `bcn:boule`
* レシピ: 砂石炭化合物を精錬
* 専用GUI: 無
-->

## `Silicon` - `シリコンウェハー`

分かりやすく言えばシリコンの薄切り. 様々な用途に使用される.

![](assets/tech_items/pr_CraftSilicon-1.7.10.png)

<!-- 実装メモ
* 源流MOD: PR,Origin: `projectred_core:silicon`,New: `bcn:silicon`
* レシピ: `Diamond Saw` x1 + `Boule` x1 -> `Silicon` x8
* レシピ配置図: `A`,`B`
* 専用GUI: 無
-->

## `Infused Silicon` - `レッドウェハー`

レッドストーンとシリコンの化合物. こちらも様々な用途に使用される.

![](assets/tech_items/pr_CraftInfusedSilicon-1.7.10.png)

<!-- 実装メモ
* 源流MOD: PR,Origin: `projectred_core:infused_silicon`,New: `bcn:infused_silicon`
* レシピ: レッドシリコン化合物を製錬
* 専用GUI: 無
-->

## `Energized Silicon` - `不純物入りシリコンウェハー`

シリコンに不純物を混ぜたもの. こちらも様々な用途に使用される.

![](assets/tech_items/pr_CraftEnergizedSilicon-1.7.10.png)

<!-- 実装メモ
* 源流MOD: PR,Origin: `projectred_core:energized_silicon`,New: `bcn:energized_silicon`
* レシピ: 不純物シリコン化合物を製錬
* 専用GUI: 無
-->

## `Copper Coil` - `銅製のコイル`

中間素材. 下の青電力モーターの作成に必要.

![](assets/tech_items/pr_CraftCopperCoil-1.7.10.png)

<!-- 実装メモ
* 源流MOD: PR,Origin: `projectred_core:copper_coil`,New: `bcn:copper_coil`
* レシピ: `Copper Ingot` x1 + `Draw Plate` x1 -> `Copper Coil` x1
* レシピ配置図: `AB`
* 専用GUI: 無
* 実装方法: 生成条件: 油溜まり=脈14×3個/一様8〜56(砂漠・海洋のみ) + 同1個/-32〜56(全域). 地表油田=砂漠1/200・海洋1/250, 砂漠油湖=1/80
-->

## `Iron Coil` - `鉄製のコイル`

Baseのみでも作成可能だが使い道がない. 絞り板は素材として消費しない. いくつかのアイテムの作成に必要.

![](assets/tech_items/pr_CraftIronCoil-1.7.10.png)

<!-- 実装メモ
* 源流MOD: PR,Origin: `projectred_core:iron_coil`,New: `bcn:iron_coil`
* レシピ: `Iron Ingot` x1 + `Draw Plate` x1 -> `Iron Coil` x1
* レシピ配置図: `AB`
* 専用GUI: 無
* 実装方法: 生成条件: 油溜まり=脈14×3個/一様8〜56(砂漠・海洋のみ) + 同1個/-32〜56(全域). 地表油田=砂漠1/200・海洋1/250, 砂漠油湖=1/80
-->

## `Gold Coil` - `金製のコイル`

Baseのみでも作成可能だが使い道がない. 絞り板は素材として消費しない. いくつかのアイテムの作成に必要.

![](assets/tech_items/pr_CraftGoldCoil-1.7.10.png)

<!-- 実装メモ
* 源流MOD: PR,Origin: `projectred_core:gold_coil`,New: `bcn:gold_coil`
* レシピ: `Gold` x1 + `Draw Plate` x1 -> `Gold Coil` x1
* レシピ配置図: `AB`
* 専用GUI: 無
* 実装方法: 生成条件: 油溜まり=脈14×3個/一様8〜56(砂漠・海洋のみ) + 同1個/-32〜56(全域). 地表油田=砂漠1/200・海洋1/250, 砂漠油湖=1/80
-->

## `Ruby` - `ルビー`

それぞれ対応する鉱石ブロックを破壊した際、1つドロップする. ダイヤやレッドストーン同様、鉱石ブロックを直接回収する事はできない. 基本的には各種ツールの材料に使うしか用途がない. グリーンサファイアのみ電動ドライバーの材料として使用する.

![](assets/tech_items/pr_Ruby.png)

<!-- 実装メモ
* 源流MOD: PR,Origin: `projectred_core:ruby`,New: `bcn:ruby`
* レシピ: `Ruby Block` x1 -> `Ruby` x9
* レシピ配置図: `[不定形]`
* 専用GUI: 無
-->

## `Sapphire` - `サファイヤ`

* 専用GUI: 無

![](assets/tech_items/pr_Sapphire.png)

<!-- 実装メモ
* 源流MOD: PR,Origin: `projectred_core:sapphire`,New: `bcn:sapphire`
* レシピ: `Sapphire Block` x1 -> `Sapphire` x9
* レシピ配置図: `[不定形]`
* 専用GUI: 無
-->

## `Peridot` - `ペリドット`

【Base】のみでは使い道なし.

![](assets/tech_items/pr_Peridot.png)

<!-- 実装メモ
* 源流MOD: PR,Origin: `projectred_core:peridot`,New: `bcn:peridot`
* レシピ: `Peridot Block` x1 -> `Peridot` x9
* レシピ配置図: `[不定形]`
* 専用GUI: 無
-->

## `Sandy Coal Compound` - `砂石炭化合物`

砂に石炭を化合したもの. これを精錬することで高純度シリコンを作成できる.

![](assets/tech_items/pr_CraftSandyCoalCompound-1.7.10.png)

<!-- 実装メモ
* 源流MOD: PR,Origin: `-`,New: `bcn:sand_coal_comp`
* レシピ: `Coal Block` x1 + `Sand`,`Red Sand` x8 -> `Sandy Coal Compound` x1
* 専用GUI: 無
-->

## `Red Silicon Compound` - `レッドシリコン化合物`

シリコンにレッドストーンを化合したもの. これを精錬することでレッドウェハーを作成できる.

![](assets/tech_items/pr_CraftRedSiliconCompound.png)

<!-- 実装メモ
* 源流MOD: PR,Origin: `projectred_core:red_silicon_comp`,New: `bcn:red_silicon_comp`
* レシピ: `Redstone` x8 + `Silicon` x1 -> `Red Silicon Compound` x1
* レシピ配置図: `AAA`,`ABA`,`AAA`
* 専用GUI: 無
-->

## `Glowing Silicon Compound` - `不純物シリコン化合物`

シリコンにグロウストーンを化合したもの. これを精錬することで不純物入りシリコンウェハーを作成できる.

![](assets/tech_items/pr_CraftGlowingSiliconCompound.png)

<!-- 実装メモ
* 源流MOD: PR,Origin: `projectred_core:glow_silicon_comp`,New: `bcn:glow_silicon_comp`
* レシピ: `Glowstone Dust` x8 + `Silicon` x1 -> `Glowing Silicon Compound` x1
* レシピ配置図: `AAA`,`ABA`,`AAA`
* 専用GUI: 無
-->

## `Electrotine Alloy Ingot` - `青合金インゴット`

ニコライトと鉄の化合物. こちらも様々な用途に使用される.

![](assets/tech_items/pr_CraftElectrotineAlloyIngot.png)

<!-- 実装メモ
* 源流MOD: PR,Origin: `projectred_core:electrotine_ingot`,New: `bcn:electrotine_ingot`
* レシピ: 青合金化合物を製錬
* 専用GUI: 無
-->

## `Electrotine Silicon Compound` - `ブルーシリコン化合物`

シリコンにニコライトを化合したもの. これを精錬することでブルーウェハーを作成できる.

![](assets/tech_items/pr_CraftElectrotineSiliconCompound.png)

<!-- 実装メモ
* 源流MOD: PR,Origin: `projectred_core:electrotine_silicon_comp`,New: `bcn:electrotine_silicon_comp`
* レシピ: `Electrotine` x8 + `Silicon` x1 -> `Electrotine Silicon Compound` x1
* レシピ配置図: `AAA`,`ABA`,`AAA`
* 専用GUI: 無
-->

## `Electro Silicon` - `ブルーウェハー`

ニコライトとシリコンの化合物. こちらも様々な用途に使用される.

![](assets/tech_items/pr_CraftElectroSilicon.png)

<!-- 実装メモ
* 源流MOD: PR,Origin: `-`,New: `bcn:electro_silicon`
* レシピ: ブルーシリコン化合物を製錬
* 専用GUI: 無
-->

## `Draw Plate` - `絞り板`

コイルの作成に使用.

![](assets/tech_items/pr_CraftDrawPlate.png)

<!-- 実装メモ
* 源流MOD: PR,Origin: `projectred_core:draw_plate`,New: `bcn:draw_plate`
* レシピ: `Iron Block` x4 + `Diamond Block` x1 -> `Draw Plate` x1
* レシピ配置図: `0A0`,`ABA`,`0A0`
* 専用GUI: 無
-->

## `Diamond Drawplate` - `絞り板`

中間素材. 銅を引き絞って導線に加工するもの. 【Digital】の手ノコと同じように、1回クラフティングに使用するごとに耐久値が1減る. 耐久値は1281. 1つ作るのにもダイヤが9個要るので地味にコストが高い. Pre5からは分割ダイヤブロックを元のダイヤに変換できるようになった.

![](assets/tech_items/pr_CraftDiamondDrawplate.png)

<!-- 実装メモ
* 源流MOD: PR,Origin: `-`,New: `bcn:draw_plate`
* レシピ: `1`,`Diamond Block` x4 + `1`,`*` x1,`Iron Block` x4 -> `Diamond Drawplate` x1
* 専用GUI: 無
-->

## `Copper Coil` - `銅線コイル`

中間素材. 下の青電力モーターの作成に必要.

![](assets/tech_items/pr_CraftCopperCoil-1.7.10.png)

<!-- 実装メモ
* 源流MOD: PR,Origin: `projectred_core:copper_coil`,New: `bcn:copper_coil`
* レシピ: `Copper Ingot` x1 + `Draw Plate` x1 -> `Copper Coil` x1
* レシピ配置図: `AB`
* 専用GUI: 無
* 実装方法: 生成条件: 油溜まり=脈14×3個/一様8〜56(砂漠・海洋のみ) + 同1個/-32〜56(全域). 地表油田=砂漠1/200・海洋1/250, 砂漠油湖=1/80
-->

## `Ruby Ore` - `ルビー鉱石`

y=53以下に、ダイヤと同程度の比率で配置される. 性能やレア度にほとんど違いは無いので、『宝石』というダイヤの3倍の埋蔵量の鉱石と見て差し支えない. pre5からグリーンサファイア(旧称エメラルド）を材料に指定するアイテム（"電動ドライバー"）が追加された.

![](assets/tech_items/pr_Ruby.png)

<!-- 実装メモ
* 源流MOD: PR,Origin: `-`,New: `bcn:ruby_ore`
* レシピ: なし
* 専用GUI: 無
* 実装方法: 生成条件: 脈サイズ=8, 回数/チャンク=1, 高度分布=台形 -80〜80
-->

## `Sapphire Ore` - `サファイア鉱石`

* 専用GUI: 無

![](assets/tech_items/pr_Sapphire.png)

<!-- 実装メモ
* 源流MOD: PR,Origin: `-`,New: `bcn:sapphire_ore`
* レシピ: なし
* 専用GUI: 無
* 実装方法: 生成条件: 脈サイズ=8, 回数/チャンク=1, 高度分布=台形 -80〜80
-->

## `Green Sapphire Ore` - `グリーンサファイア鉱石`

* 専用GUI: 無

<!-- 実装メモ
* 源流MOD: PR,Origin: `-`,New: `bcn:green_sapphire_ore`
* レシピ: なし
* 専用GUI: 無
* 実装方法: 生成条件: 脈サイズ=8, 回数/チャンク=1, 高度分布=台形 -80〜80
-->

## `Copper Ore` - `銅鉱石`

y=68以下に、石炭と同程度の比率で配置される.

<!-- 実装メモ
* 源流MOD: PR,Origin: `-`,New: `bcn:copper_ore`
* レシピ: なし
* 専用GUI: 無
* 実装方法: 生成条件: 脈サイズ=9, 回数/チャンク=8, 高度分布=台形 0〜64
-->

## `Tin Ore` - `錫鉱石`

y=53以下に、鉄よりやや多めの比率で配置される.

<!-- 実装メモ
* 源流MOD: PR,Origin: `-`,New: `bcn:tin_ore`
* レシピ: なし
* 専用GUI: 無
* 実装方法: 生成条件: 脈サイズ=8, 回数/チャンク=8, 高度分布=台形 -24〜56
-->

## `Silver Ore` - `銀鉱石`

y=31以下に、金よりやや多めの比率で配置される. 錫鉱石と非常に見分けがつきにくい.

<!-- 実装メモ
* 源流MOD: PR,Origin: `-`,New: `bcn:silver_ore`
* レシピ: なし
* 専用GUI: 無
* 実装方法: 生成条件: 脈サイズ=9, 回数/チャンク=6, 高度分布=台形 -64〜32
-->

## `Nikolite Ore` - `ニコライト鉱石`

y=20以下に、レッドストーンと同程度の比率で配置される. RP2の独自鉱石で、RP2装置類のエネルギーシステム青電力(Blulectricity)の導体として使用される. ダイヤ鉱石と非常に見分けがつきにくい.

<!-- 実装メモ
* 源流MOD: PR,Origin: `-`,New: `bcn:nikolite_ore`
* レシピ: なし
* 専用GUI: 無
* 実装方法: <!-- 画像なし -->
-->

## `Marble` - `大理石`

y=64以下に、しばしば巨大鉱脈(?)として見つかる石材. 鉱脈の生成率こそ低いのだが、1つの鉱脈の塊がとにかく巨大なので、一度見つけさえすれば粘土や石炭など比較にならないほど大量に手に入る. 建材としての用途以外、今のところ使い道はない.

<!-- 実装メモ
* 源流MOD: PR,Origin: `-`,New: `bcn:marble`
* レシピ: なし
* 専用GUI: 無
* 実装方法: 生成条件: 脈サイズ=64, 回数/チャンク=1, 高度分布=一様 -64〜64
-->

## `Marble Brick` - `大理石レンガ`

砂岩や石レンガと同じように、大理石を4つ組み合わせて作ったレンガ. 建材や装飾として用いる以外、特に用途はない. RP2で追加される火山の大部分を占める石. 火山は丸ごとこれで構成されているので、見つければ採り放題. ただし建材としての用途以外、今のところ使い道はない. また通常の石(stone)同様、破壊して回収すると丸石(cobble)化してしまう. 直すには通常の丸石同様、かまどでの精錬過程を経る必要あり. プレイヤーにツルハシで回収された際、丸石化してしまった玄武岩. かまどで精錬すればもとの滑らかな玄武岩に戻せる. 建材や装飾として用いる以外、特に用途はない.

![](assets/tech_items/pr_CraftMarbleBrick.png)

<!-- 実装メモ
* 源流MOD: PR,Origin: `projectred_exploration:marble_brick`,New: `bcn:marble_brick`
* レシピ: `Marble` x4 -> `Marble Brick` x4
* レシピ配置図: `AA`,`AA`
* 専用GUI: 無
* 実装方法: 生成条件: 脈サイズ=64, 回数/チャンク=1, 高度分布=一様 -64〜64
-->

## `Basalt Brick` - `玄武岩レンガ`

砂岩や石レンガと同じように、玄武岩を4つ組み合わせて作ったレンガ. 建材や装飾として用いる以外に特に用途はない. pre6追加レシピ: 玄武岩レンガ4 → サークル玄武岩レンガ4 玄武岩（焼石) → スムース玄武岩レンガ

![](assets/tech_items/pr_CraftBasaltBrick.png)

<!-- 実装メモ
* 源流MOD: PR,Origin: `projectred_exploration:basalt_brick`,New: `bcn:basalt_brick`
* レシピ: `Basalt` x4 -> `Basalt Brick` x4
* レシピ配置図: `AA`,`AA`
* 専用GUI: 無
-->

## `Nikolite` - `ニコライトパウダー`

ニコライトの鉱石ブロックを破壊した際、3～5個ドロップする. ダイヤやレッドストーン同様、鉱石ブロックを直接回収する事はできない. レッドストーンと似た見た目だが、地面に撒く事はできず、青電力関連のアイテムの材料として必要になる素材.

![](assets/tech_items/pr_IconNikolite.png)

<!-- 実装メモ
* 源流MOD: PR,Origin: `-`,New: `bcn:electrotine_dust`
* レシピ: なし
* 専用GUI: 無
-->

## `Sapphire` - `サファイア`

* 専用GUI: 無

![](assets/tech_items/pr_Sapphire.png)

<!-- 実装メモ
* 源流MOD: PR,Origin: `projectred_core:sapphire`,New: `bcn:sapphire`
* レシピ: `Sapphire Block` x1 -> `Sapphire` x9
* レシピ配置図: `[不定形]`
* 専用GUI: 無
-->

## `Green Sapphire` - `グリーンサファイア`

* 専用GUI: 無

![](assets/tech_items/pr_Sapphire.png)

<!-- 実装メモ
* 源流MOD: PR,Origin: `-`,New: `bcn:green_sapphire`
* レシピ: なし
* 専用GUI: 無
-->

## `Copper Ingot` - `銅インゴット`

銅の鋳塊. かまどで銅鉱石を精錬したもの. 赤合金インゴットやブラスインゴットetc.の材料に使用.

![](assets/tech_items/pr_CraftCopperIngot.png)

<!-- 実装メモ
* 源流MOD: PR,Origin: `-`,New: `bcn:copper_ingot`
* レシピ: `Copper` x1 -> `Copper Ingot` x1
* レシピ配置図: `[不定形]`
* 専用GUI: 無
-->

## `Tin Ingot` - `錫インゴット`

錫の鋳塊. かまどで錫鉱石を精錬したもの. ブラスインゴットや錫合板etc.の合金材料として使用.

![](assets/tech_items/pr_CraftTinIngot.png)

<!-- 実装メモ
* 源流MOD: PR,Origin: `projectred_exploration:tin_ingot`,New: `bcn:tin_ingot`
* レシピ: `Tin Block` x1 -> `Tin Ingot` x9
* レシピ配置図: `[不定形]`
* 専用GUI: 無
-->

## `Silver Ingot` - `銀インゴット`

銀の鋳塊. かまどで銀鉱石を精錬したもの. 青合金インゴットetc.の合金材料として使用.

![](assets/tech_items/pr_CraftSilverIngot.png)

<!-- 実装メモ
* 源流MOD: PR,Origin: `projectred_exploration:silver_ingot`,New: `bcn:silver_ingot`
* レシピ: `Silver Block` x1 -> `Silver Ingot` x9
* レシピ配置図: `[不定形]`
* 専用GUI: 無
-->

## `Blue Alloy Ingot` - `青合金インゴット`

◆合金かまど(Alloy Furnace)で精錬 青電力伝達のための専用導体. レシピに使用するのは銀インゴット

![](assets/tech_items/pr_CraftBlueAlloyIngot.png)

<!-- 実装メモ
* 源流MOD: PR,Origin: `-`,New: `bcn:electrotine_ingot`
* レシピ: `Silver Ingot` + `Nikolite` x4 -> `Blue Alloy Ingot` x1
* 専用GUI: 無
-->

## `Silicon Wafer` - `シリコンウェハー`

ダイヤノコは耐久値を消費するだけで、素材としては消費されない. ダイヤの手ノコで16枚にスライスされたシリコンウェハー. 実質、砂0.5＋木炭0.5から1枚作れる計算. 鉄や宝石の手ノコではここまで薄く切れないのか、ダイヤノコでしか作れない.

![](assets/tech_items/pr_CraftSiliconWafer.png)

<!-- 実装メモ
* 源流MOD: PR,Origin: `-`,New: `bcn:silicon_wafer`
* レシピ: `Diamond Saw` + `Silicon Boule` -> `Silicon Wafer` x1
* 専用GUI: 無
-->

## `Gem Handsaws` - `宝石製の手ノコ`

宝石製の手ノコ. 性能は三種全てでどれも同じ(耐久値500、攻撃力＝素手並) "黒曜石"、"高純度シリコン"の2種を除いた、 ダイヤ手ノコがカットできる全てのブロックをカットする事ができる.

<!-- 実装メモ
* 源流MOD: PR,Origin: `-`,New: `bcn:gem_handsaws`
* レシピ: `Stick` x3 + `Iron Ingot` x2 + `Gems` x2 -> `Gem Handsaws` x1
* 専用GUI: 無
* 実装方法: <!-- 画像なし -->
-->

## `Ruby Tools` - `ルビーツール各種`

宝石製のツール. 基本5種＋草刈り鎌. 性能は三種全てでどれも同じ(耐久値500、攻撃力&採掘速度＝ダイヤ並) ただし破壊可能なブロックは鉄ツールと同等、黒曜石の破壊はできない. また、クワと草刈り鎌だけは、攻撃力は素手と同じ0.5で固定. 宝石はツール以外に使い道が無いため備蓄を特に気にせず使い潰せる.

![](assets/tech_items/pr_CraftRubyTools.gif)

<!-- 実装メモ
* 源流MOD: PR,Origin: `-`,New: `bcn:ruby_tools`
* レシピ: なし
* 専用GUI: 無
-->

## `Sapphire Tools` - `サファイアツール各種`

* 専用GUI: 無

![](assets/tech_items/pr_CraftSapphireTools.gif)

<!-- 実装メモ
* 源流MOD: PR,Origin: `-`,New: `bcn:sapphire_tools`
* レシピ: なし
* 専用GUI: 無
-->

## `Green Sapphire Tools` - `グリーンサファイアツール各種`

* 専用GUI: 無

![](assets/tech_items/pr_CraftSapphireTools.gif)

<!-- 実装メモ
* 源流MOD: PR,Origin: `-`,New: `bcn:green_sapphire_tools`
* レシピ: なし
* 専用GUI: 無
-->

## `Uranium Ore` - `ウラン鉱石`

ウラン原石を採掘できる鉱石. シルクタッチでブロックのまま採れる. 通常はウラン原石 x1 をドロップする. 原子炉の燃料材料.

<!-- 実装メモ
* 源流MOD: IC2,Origin: `ic2:uranium_ore`,New: `bcn:uranium_ore`
* レシピ: なし
* 専用GUI: なし
* 実装方法: 鉱脈サイズ 3. 深層版 (`bcn:deepslate_uranium_ore`) と同一フィーチャで生成
-->

## `Deepslate Uranium Ore` - `深層ウラン鉱石`

ウラン鉱石の深層岩版. ドロップ・用途はウラン鉱石と同じ.

<!-- 実装メモ
* 源流MOD: IC2,Origin: `-`,New: `bcn:deepslate_uranium_ore`
* レシピ: なし
* 専用GUI: なし
* 実装方法: `bcn:uranium_ore` と同一フィーチャで深層岩置換として生成
-->

## `Raw Uranium` - `ウラン原石`

ウラン鉱石・深層ウラン鉱石の通常ドロップ. 精錬するとウランインゴットになる.

<!-- 実装メモ
* 源流MOD: IC2,Origin: `-`,New: `bcn:raw_uranium`
* レシピ: なし (鉱石の採掘ドロップ)
* 専用GUI: なし
* 実装方法: かまど・溶鉱炉で `bcn:uranium_ingot` に精錬可能
-->

## `Uranium Ingot` - `ウランインゴット`

ウラン原石またはウラン鉱石を精錬した金属. 原子炉 (`bcn:reactor`) の素材として使用する.

<!-- 実装メモ
* 源流MOD: IC2,Origin: `-`,New: `bcn:uranium_ingot`
* レシピ: なし (原石・鉱石の精錬産物)
* 専用GUI: なし
* 実装方法: 精錬ウラン・燃料セル系への加工は IC2 系の精製チェーンとして別途定義
-->

## `Iron Dust` - `鉄の粉`

鉄鉱石・深層鉄鉱石を`Macerator`  (`bcn:macerator`) にかけた産物. 1 鉱石から 2 粉になり、精錬で鉄インゴットになるため鉱物を実質 2 倍化できる.

<!-- 実装メモ
* 源流MOD: IC2,Origin: `ic2:iron_dust`,New: `bcn:iron_dust`
* レシピ: なし (`Macerator` の産物)
* 専用GUI: なし
* 実装方法: `data/bcn/processing/macerator.json` で定義. 精錬で `minecraft:iron_ingot` 化
-->

## `Gold Dust` - `金の粉`

金鉱石系の粉砕産物. 鉄の粉と同様に鉱物 2 倍化ルートの一部.

<!-- 実装メモ
* 源流MOD: IC2,Origin: `ic2:gold_dust`,New: `bcn:gold_dust`
* レシピ: なし (`Macerator` の産物)
* 専用GUI: なし
* 実装方法: 精錬で `minecraft:gold_ingot` 化
-->

## `Copper Dust` - `銅の粉`

銅鉱石系の粉砕産物. 精錬で銅インゴットになる. ブロンズの粉の原料にもなる.

<!-- 実装メモ
* 源流MOD: IC2,Origin: `ic2:copper_dust`,New: `bcn:copper_dust`
* レシピ: なし (`Macerator` の産物)
* 専用GUI: なし
* 実装方法: 精錬で `minecraft:copper_ingot` 化
-->

## `Tin Dust` - `錫の粉`

錫鉱石系の粉砕産物. 精錬で錫インゴットになる.

<!-- 実装メモ
* 源流MOD: IC2,Origin: `ic2:tin_dust`,New: `bcn:tin_dust`
* レシピ: なし (`Macerator` の産物)
* 専用GUI: なし
* 実装方法: 精錬で `bcn:tin_ingot` 化
-->

## `Raw Tin` - `錫原石`

錫鉱石・深層錫鉱石の通常ドロップ. 精錬で錫インゴット、粉砕で錫の粉 x2 になる.

<!-- 実装メモ
* 源流MOD: PR,Origin: `-`,New: `bcn:raw_tin`
* レシピ: なし (錫鉱石の採掘ドロップ)
* 専用GUI: なし
* 実装方法: 精錬で `bcn:tin_ingot` 化
-->

## `Raw Silver` - `銀原石`

銀鉱石・深層銀鉱石の通常ドロップ. 精錬で銀インゴットになる.

<!-- 実装メモ
* 源流MOD: PR,Origin: `-`,New: `bcn:raw_silver`
* レシピ: なし (銀鉱石の採掘ドロップ)
* 専用GUI: なし
* 実装方法: 精錬で `bcn:silver_ingot` 化
-->

## `Deepslate Ores` - `深層鉱石各種`

各追加鉱石の深層岩版. `deepslate_copper_ore`、`deepslate_tin_ore`、`deepslate_silver_ore`、`deepslate_uranium_ore`、`deepslate_ruby_ore`、`deepslate_sapphire_ore`、`deepslate_peridot_ore`、`deepslate_electrotine_ore` が存在し、ドロップ・用途は各通常版と同じ.

<!-- 実装メモ
* 源流MOD: PR,Origin: `-`,New: `bcn:deepslate_*_ore`
* レシピ: なし
* 専用GUI: なし
* 実装方法: 各鉱石フィーチャの `deepslate_ore_replaceables` 対象として生成
-->
