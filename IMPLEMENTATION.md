# 実装チェックリスト - Implementation Checklist

docs/JOB_GUARDIAN.md、docs/JOB_ASSASSIN.md、docs/JOB_MAGE.md、docs/JOB_PALADIN.md に定義された全スキルの実装チェックリスト. ここに記載の仕様を実装の正とする.

凡例: ⬆️自分へのバフ、⬇️相手へのデバフ、↔️効果時間、🔄クールダウン、🍖消費満腹度(隠し満腹度を含む)、💎消費素材

実装状態: `[x]` 完了、`[~]` 途中まで実装、`[ ]` 未着手、`[!]` 検討が必要

## 1. 共通仕様

* パッシブスキル: 常時発動、コストなし. XP で Tier 1→5 を強化する. 習得済みパッシブは死亡しても消えない. スキル交換用の未使用 XP は死亡で消失する
* パッシブ XP コスト(全職業共通): T1 100 / T2 200 / T3 400 / T4 700 / T5 1100. 1 職業全パッシブ Tier 5 で合計 12,500 XP
* アクティブスキル: 満腹度、素材を消費して発動する. 各スキルにクールダウンあり
* アクティブの発動には対応するツリー習得ノードが必要. Tier 配置と前提関係は docs/SKILL_TREE.md を参照

### 1.1. 現状の実装基盤

* ツリー: `resources/datapacks/cfb_skills/data/cfb/puffish_skills/categories/<job>/` に 4 職業 × 40 ノード(パッシブ 25 + アクティブ 15)を定義済み
* パッシブ: `puffish_skills:attribute` 報酬で属性を付与. 仕様と一致する属性が無いものは `luck` 等で占位中
* アクティブ: `puffish_skills:command` 報酬で `cfb:<job>_<skill>` のスペル巻物を付与. スペル本体は `resources/datapacks/cfb_skills/data/cfb/spell/` に 60 件全て定義済み
* コスト: 🍖 は `cost.exhaust`(満腹度消費)で実装. 💎 は `cost.item` で一部のみ実装. 旧 ⚡隠し満腹度は満腹度プールに統合済み(🍖値は旧 🍖+⚡ の合算)🍖 は `cost.exhaust`(満腹度消費)で実装. 💎 は `cost.item` で実装(OR 条件は cfb タグで受入、装備必須は BCN キャスト拒否フックで実装). 旧 ⚡隠し満腹度は満腹度プールに統合済み(🍖値は旧 🍖+⚡ の合算)
* 数値差: `cost.exhaust` は統合後の 🍖 値に合わせて各スペルの従来換算比で再スケール済み. CD、効果時間、増幅量は仕様より短く軽い値で仮調整されているため要チューニング`cost.exhaust` は統合後の 🍖 値に合わせて再スケール済み. CD、効果時間、増幅量は仕様値へ一括チューニング済み

## 2. 守護者 - Guardian

参照: docs/JOB_GUARDIAN.md

### 2.1. パッシブスキル

- [x] 鋼の肉体 - Iron Physique: 最大体力 T1 +4% / T2 +8% / T3 +12% / T4 +16% / T5 +20%
- [x] 重装甲適性 - Heavy Plating: 防御力 T1 +3% / T2 +6% / T3 +9% / T4 +12% / T5 +15% — 実装: `armor` 属性で一致
- [x] 不動の足場 - Stalwart Stance: ノックバック耐性 T1 +10% / T2 +20% / T3 +30% / T4 +40% / T5 +50%
- [x] 巨盾の心得 - Greatshield Mastery: 盾構え中の受ダメージ T1 -6% / T2 -12% / T3 -18% / T4 -24% / T5 -30% — 実装: BCN hurtServer フックで保持者が `isBlocking` (盾構え) 中の被ダメージを `shield_lv`×6% 減算. 常時 `armor_toughness` 占位は無条件防御となり仕様と乖離するため `luck` 占位へ差替え
- [x] 挑発の威圧 - Provoking Presence: 敵探知半径 T1 +2m / T2 +4m / T3 +6m / T4 +8m / T5 +10m — 実装: BCN TargetingConditionsMixin が `TargetingConditions.test` の距離二乗評価をリダイレクトし、ターゲットが保持プレイヤーなら実効探知半径を +2m×Tier 加算(沈黙の殺気と同一フック、合成は殺気割引→威圧加算の順、非戦闘条件は除外). `luck` 占位報酬は残存

### 2.2. アクティブスキル

- [x] 鉄壁の構え - Bulwark Stance: ⬆️被ダメージ -60% / ↔️8秒 / 🔄15秒 / 🍖12 / 💎盾装備必須 — 実装: Resistance III(-60%) 8s、CD15s. 盾装備必須は BCN `CASTING_ATTEMPT` 拒否フック(#cfb:required_shield)で実装
- [x] 守護の咆哮 - Guardian's Roar: ⬆️敵のターゲットを自身へ / ↔️10秒 / 🔄15秒 / 🍖15 — 実装: AGGRO pull + Weakness 10s、CD15s
- [x] 聖盾の加護 - Aegis Ward: ⬆️ダメージ吸収バリア 20% / ↔️6秒 / 🔄30秒 / 🍖18 / 💎聖印または高位巻物 — 実装: Absorption III+Resistance I 6s、CD30s、💎`#cfb:sigil_or_scroll`(healing_stone/soul_stone または各種巻物)消費
- [x] 盾突撃 - Shield Charge: ⬇️対象をノックバック+スタン / ↔️3秒 / 🔄10秒 / 🍖10 / 💎盾装備必須 — 実装: VELOCITY ダッシュ + CUSTOM impact `bcn:shield_charge`(HELPFUL)、発動から 10tick 後に発進点→着地点線分 2m 内の敵へ DMG(4+power×0.5)+前方ノックバック+`spell_engine:stun` 3s、CD10s. 盾装備必須は BCN フック(#cfb:required_shield)で実装. 実機検証済み
- [x] 城塞の号令 - Bastion Call: ⬆️範囲味方の防御力 +15% / ↔️8秒 / 🔄20秒 / 🍖15 — 実装: 範囲 Resistance I(-20%、+15% の近似) 8s、CD20s
- [x] 忍耐の壁 - Wall of Endurance: ⬆️障壁展開(耐久値付き) / ↔️10秒 / 🔄40秒 / 🍖13 / 💎鉄ブロック1 — 実装: CUSTOM impact → bcn:endurance_wall エンティティ召喚(HP60耐久, 3x2当たり判定で敵を物理遮断, 10秒消滅)、💎`minecraft:iron_block` 消費
- [x] 鉄の抵抗 - Iron Resolve: ⬆️デバフ無効 / ↔️8秒 / 🔄20秒 / 🍖12 — 実装: Spell Engine `IMMUNITY` アクション(160tick、有害効果を無効化)、CD20s
- [x] 楯の乱打 - Shield Barrage: ⬇️面前の敵に連続打撃+ノックバック / 🔄6秒 / 🍖8 — 実装: 範囲 DMG+kb、CD6s
- [x] 不屈の誓い - Vow of Indomitability: ⬆️致死ダメージを1度だけ耐える / ↔️1回 / 🔄100秒 / 🍖23 — 実装: bcn:indomitability 60s フラグ + ALLOW_DEATH 致死キャンセル(HP1確保, トーテム演出, Resistance II+火炎耐性付与, フラグ消費)
- [x] 覆い隠す盾 - Covering Shield: ⬆️背後の味方の被ダメージを50%代償 / ↔️6秒 / 🔄20秒 / 🍖15 — 実装: bcn:covering_shield 6s フラグ + AFTER_DAMAGE で背後半球の味方被弾を50%術者へ転嫁(術者防御で再計算, 連鎖防止あり)
- [x] 地震槌 - Seismic Slam: ⬇️周囲の敵にダメージ+鈍足 / ↔️4秒 / 🔄10秒 / 🍖11 / 💎メイス装備必須 — 実装: 範囲 DMG+Slowness 4s+kb、CD10s. メイス装備必須は BCN フック(#cfb:required_mace)で実装
- [x] 防戦結界 - Defensive Field: ⬆️範囲内味方の被ダメージ -15% / ↔️12秒 / 🔄40秒 / 🍖18 — 実装: 範囲 Resistance I(-20%、-15% の近似) 12s、CD40s
- [x] 肉壁の咆哮 - Flesh Wall Roar: ⬆️自身の防御力 +25% / ↔️10秒 / 🔄30秒 / 🍖15 — 実装: AGGRO+Resistance I(-20%、防御 +25% の近似) 10s、CD30s
- [x] 起死回生 - Second Wind: ⬆️体力を徐々に回復 / ↔️10秒 / 🔄50秒 / 🍖16 — 実装: HEAL+Regeneration 10s、CD50s
- [x] 断固たる防壁 - Unbreakable Bulwark: ⬆️被ダメージ -90%、移動不可 / ↔️6秒 / 🔄90秒 / 🍖30 — 実装: Resistance IV(-80%)+Regen+`spell_engine:immobilize` 6s、CD90s. -90% は表現不能のため最寄りの -80%(amp3)を採用(amp4=-100% は完全無敵で過剰)

## 3. 暗殺者 - Assassin

参照: docs/JOB_ASSASSIN.md

### 3.1. パッシブスキル

- [x] 影の歩法 - Shadow Step: 移動速度 T1 +3% / T2 +6% / T3 +9% / T4 +12% / T5 +15%
- [x] 急所の目 - Vital Eye: クリティカル発生率 T1 +2% / T2 +4% / T3 +6% / T4 +8% / T5 +10% — 実装: BCN hurtServer フックで基礎 25% + eye_lv×2% のランダムクリティカル(1.5倍+演出). `luck` 占位報酬は残存
- [x] 暗殺の間合い - Assassin's Measure: 背後攻撃力 T1 +4% / T2 +8% / T3 +12% / T4 +16% / T5 +20% — 実装: BCN hurtServer フックで PLAYER_ATTACK 被弾時、被害者の水平視線と被害者→術者ベクトルの内積<0 で背後判定 (覆い隠す盾と同型)、背後なら +4%×`measure_lv`. 常時 `attack_damage` 占位は無条件攻撃力となり仕様と乖離するため `luck` 占位へ差替え
- [x] 沈黙の殺気 - Silent Killing Aura: 敵探知半径 T1 -4% / T2 -8% / T3 -12% / T4 -16% / T5 -20% — 実装: 挑発の威圧と共通の TargetingConditionsMixin で、基礎探知半径(follow_range×可視率、下限2m)へ -4%×Tier の乗算割引. `armor_toughness` 占位報酬は残存
- [x] 軽業の体 - Acrobatic Body: 落下ダメージ T1 -6% / T2 -12% / T3 -18% / T4 -24% / T5 -30% — 実装: `fall_damage_multiplier` に差替え済み(累積積算で -6/-12/-18/-24/-30%)

### 3.2. アクティブスキル

- [x] 煙幕 - Smoke Veil: ⬆️範囲味方をステルス化 / ↔️6秒 / 🔄30秒 / 🍖12 / 💎煙幕玉 — 実装: 範囲 Invisibility 6s(有利効果のため術者+味方のみ適用)+敵への補助として Blindness 6s、Slowness 4s を併用、CD30s、💎煙幕玉は `minecraft:gunpowder` で近似(同名アイテムなし)
- [x] 影縫い - Shadow Strike: ⬇️毒+出血付与 / ↔️5秒 / 🔄20秒 / 🍖15 / 💎短剣装備必須 — 実装: 背後 TELEPORT+DMG+`spell_engine:bleed`+Poison 5s、CD20s. 短剣装備必須は BCN フック(#cfb:required_dagger)で実装
- [x] ステルス - Stealth: ⬆️完全透明化 / ↔️8秒 / 🔄40秒 / 🍖17 — 実装: Invisibility+Speed 8s、CD40s
- [x] 瞬刃 - Flash Blade: ⬇️接近+単体斬撃 / 🔄10秒 / 🍖9 — 実装: AIM 命中時に VELOCITY(LOOK 前方 push、`apply_to_caster` で術者へ転送)による突進+DMG の斬撃、CD10s. 対象目前への厳密 TP ではなく前方プッシュ近似、命中時のみ突進が発火
- [x] 影走り - Shadow Dash: ⬆️前方へ高速ダッシュ / 🔄8秒 / 🍖8 — 実装: VELOCITY 前方ダッシュ、CD8s
- [x] 致命打 - Deathblow: ⬆️次の近接攻撃が確定クリティカル / 🔄40秒 / 🍖18 / 💎短剣装備必須 — 実装: CASTER 対象 + bcn:deathblow 20s フラグ(次の近接攻撃が確定クリティカル+消費). AIM 対象+HELPFUL では発火しないため自己対象型へ修正済み、実機検証済み. 短剣装備必須は BCN フックで実装
- [x] 麻痺針 - Paralytic Needle: ⬇️対象を麻痺(行動不能) / ↔️4秒 / 🔄25秒 / 🍖12 / 💎麻痺針1 — 実装: `spell_engine:stun` 4s+DMG+Poison、CD25s、💎麻痺針は `minecraft:fermented_spider_eye` で近似(同名アイテムなし)
- [x] 残像 - Afterimage: ⬆️敵の命中率低下 / ↔️6秒 / 🔄20秒 / 🍖12 — 実装: bcn:afterimage 6s フラグ (CUSTOM impact、術者対象). 保有中の被弾を 30% で完全回避 (敵命中率低下の近似として回避率方式 a を採用、被弾側で完結し Blindness 散布より体感が近い). Speed+JumpBoost 占位を撤去
- [x] 闇遁 - Vanish: ⬆️即時透明化+移動 / ↔️3秒 / 🔄60秒 / 🍖17 — 実装: Invisibility 3s+VELOCITY、CD60s
- [x] 影分身 - Shadow Clone: ⬆️分身召喚(ダメージ分散) / ↔️8秒 / 🔄60秒 / 🍖22 — 実装: CUSTOM impact → bcn:shadow_clone(Mannequin 派生, 術者 GameProfile スキン複写). 敵のターゲット引き受け+術者被弾 50% 転送, 8秒消滅
- [x] 断脚刃 - Hamstring: ⬇️移動速度 -40% / ↔️4秒 / 🔄15秒 / 🍖9 — 実装: Slowness II(-30%、-40% の近似) 4s+DMG、CD15s. -40% は表現不能(amp2=-60% は過剰)
- [x] 挑発の影 - Shadow Taunt: ⬇️対象のターゲットを攪乱 / ↔️6秒 / 🔄30秒 / 🍖12 — 実装: CUSTOM impact `bcn:taunt`、対象 Mob を 6 秒間攪乱(8m 内の最寄り別 Mob へリターゲット、不在なら setTarget(null)を毎 tick 強制)、CD30s
- [x] 深淵の呼吸 - Abyssal Breath: ⬆️次回攻撃力 +50% / ↔️12秒 / 🔄40秒 / 🍖15 — 実装: bcn:abyssal_breath 12s フラグ (CUSTOM impact、術者対象). 次の近接攻撃 (PLAYER_ATTACK) を ×1.5 にしてフラグ消費 (致命打と同型の構造). Strength+Speed 占位を撤去
- [x] 血痕の追跡 - Blood Trail: ⬆️対象をマーキング / ↔️15秒 / 🔄20秒 / 🍖6 — 実装: Glowing 15s、CD20s
- [x] 影葬 - Shadow Burial: ⬇️単体超特大ダメージ / 🔄90秒 / 🍖30 / 💎伝説武器装備必須 — 実装: 単体 DMG+kb、CD90s. 伝説武器装備必須は BCN フック(#cfb:required_legendary_weapon = `rpg_series:loot_tier/tier_5_weapons`、Arsenal 固有武器)で実装

## 4. 魔道士 - Mage

参照: docs/JOB_MAGE.md

### 4.1. パッシブスキル

- [x] 深き魔力 - Deep Mana: 隠し満腹度の最大値 T1 +6% / T2 +12% / T3 +18% / T4 +24% / T5 +30% — 実装: BCN mixin(FoodDataMixin)で saturation クランプを `1+0.06×Tier` に拡張済み. `luck` 占位報酬は残存
- [x] 魔力循環 - Mana Circulation: 術の満腹度消費 T1 -5% / T2 -10% / T3 -15% / T4 -20% / T5 -25% — 実装: BCN `SpellCostDiscounts` で exhaust コストを Tier×5% 還元済み. `armor_toughness` 占位報酬は残存
- [x] 術式強化 - Spell Amplification: 魔法攻撃力 T1 +4% / T2 +8% / T3 +12% / T4 +16% / T5 +20% — 実装: `spell_power:generic` に差替え済み
- [x] 詠唱熟達 - Chanting Mastery: 術のクールダウン T1 -3% / T2 -6% / T3 -9% / T4 -12% / T5 -15% — 実装: `spell_power:haste` 属性(+3→15%)に差替え済み
- [x] 属性適性 - Elemental Affinity: 属性術式の威力 T1 +4% / T2 +8% / T3 +12% / T4 +16% / T5 +20% — 実装: `spell_power:fire`+`frost`+`lightning` の3報酬に差替え済み、値も +4→20% に修正

### 4.2. アクティブスキル

- [x] 属性爆発 - Elemental Burst: ⬇️火炎または雷撃の範囲爆発 / 🔄20秒 / 🍖満腹度18 / 💎杖または術式巻物 — 実装: 2 巻物構成で解決. `cfb:mage_burst`(fire、範囲 DMG+FIRE 5s)と `cfb:mage_burst_lightning`(lightning、範囲 DMG+`spell_engine:stun` 1s)を puffish 報酬で両方配布、CD20s、💎`#cfb:wand_or_scroll`(杖または術式巻物)消費
- [x] 魔道加速 - Arcane Surge: ⬆️詠唱速度 +50% / ↔️8秒 / 🔄40秒 / 🍖満腹度18 — 実装: `spell_power:haste` X(+50%) 8s、CD40s
- [x] 瞬間移動 - Blink: ⬆️前方へ瞬間移動 / 🔄12秒 / 🍖満腹度12 — 実装: TELEPORT FORWARD、CD12s
- [x] 火炎弾 - Firebolt: ⬇️単体火炎ダメージ+火傷 / ↔️2秒 / 🔄4秒 / 🍖満腹度6 / 💎火炎ルーン1 — 実装: DMG+FIRE 2s、CD4s、💎`runes:fire_stone`
- [x] 氷結弾 - Frostbolt: ⬇️単体凍結ダメージ+鈍足 / ↔️4秒 / 🔄10秒 / 🍖満腹度8 / 💎氷結ルーン1 — 実装: DMG+Slowness 4s、CD10s、💎`runes:frost_stone`
- [x] 雷撃弾 - Shockbolt: ⬇️単体雷撃ダメージ+スタン / ↔️2秒 / 🔄12秒 / 🍖満腹度9 / 💎雷撃ルーン1 — 実装: DMG+`spell_engine:stun` 2s、CD12s、💎`runes:lightning_stone`(雷撃ルーン)
- [x] 魔力障壁 - Mana Shield: ⬆️被ダメージの30%を満腹度消費で相殺 / ↔️8秒 / 🔄20秒 / 🍖満腹度12 — 実装: `bcn:mana_shield` 8s、CD20s. BCN mixin(LivingEntityMixin)で被ダメージ 30% を exhaustion 変換済み
- [x] 範囲火炎 - Inferno Wave: ⬇️扇状範囲火炎ダメージ / 🔄15秒 / 🍖満腹度12 / 💎火炎ルーン2 — 実装: 範囲 DMG+FIRE 4s、CD15s、💎`runes:fire_stone`x2
- [x] 氷結領域 - Frost Domain: ⬇️範囲内の敵に鈍足+継続凍結 / ↔️6秒 / 🔄25秒 / 🍖満腹度15 / 💎氷結ルーン2 — 実装: 範囲 Slowness II 6s+DMG、CD25s、💎`runes:frost_stone`x2
- [x] 雷鎖 - Chain Lightning: ⬇️最大5体に連鎖雷撃 / 🔄20秒 / 🍖満腹度15 / 💎雷撃ルーン2 — 実装: 単体 DMG + CUSTOM impact `bcn:chain_lightning`(命中体から 5m 内の未ヒット敵を最寄り順にたどり初撃含む最大 5 体へ DMG+visual-only 稲妻)、CD20s、💎`runes:lightning_stone`x2
- [x] 魔力鮮明 - Mana Flare: ⬇️周囲の敵に衝撃+ノックバック / 🔄15秒 / 🍖満腹度12 — 実装: DMG+kb+Glowing、CD15s
- [x] 術式保存 - Spell Cache: ⬆️次回術コスト0 / ↔️10秒 / 🔄90秒 / 🍖満腹度15 — 実装: bcn:spell_cache 10s フラグをスペルが付与. フラグ保有中の最初のキャストで SpellAmmoMixin が `Ammo.ammoForSpell` を satisfied+consume 0 にし cost.item を免除(素材不要+未消費)、`SpellCostDiscounts` が COST_CONSUME で exhaust を全額還元してフラグ消費、CD90s. exhaust は 🍖15 相当の 6.0 へ調整(メイジ換算比 0.4)
- [x] 属性同調 - Elemental Attunement: ⬆️属性術式威力 +30% / ↔️15秒 / 🔄90秒 / 🍖満腹度18 — 実装: `spell_power:fire`/`frost`/`lightning` III(+30%) 15s、CD90s
- [x] 重力操作 - Gravity Well: ⬇️範囲内の敵を吸い寄せ+移動封じ / ↔️6秒 / 🔄30秒 / 🍖満腹度18 / 💎高位術式巻物 — 実装: CUSTOM impact `bcn:gravity_well`、術者前方 4m に GravityWellEntity(不可視, 6 秒生存)を召喚し tick ごとに半径 6m の敵へ中心方向 velocity 付与(REVERSE_PORTAL 演出)、術者以外の対象へ `spell_engine:immobilize` 6s 付与、CD30s、💎`#cfb:high_tier_scroll` 消費
- [x] 終末術式 - Final Incantation: ⬇️超広範囲属性大爆発 / 🔄120秒 / 🍖満腹度35 / 💎高位術式巻物3 — 実装: 半径 6→12m 拡大、fire、frost、lightning の 3 属性 DMG(impact 毎に `school` 指定、各係数 2.0、合計 6.0)+FIRE 6s+Slowness II 5s、CD120s、💎`#cfb:high_tier_scroll`x3

## 5. 聖職者 - Paladin

参照: docs/JOB_PALADIN.md

### 5.1. パッシブスキル

- [x] 聖なる結界 - Holy Barrier: 受回復効果 T1 +4% / T2 +8% / T3 +12% / T4 +16% / T5 +20% — 実装: BCN heal() フックで回復量を barrier_lv×4% 増幅. `armor_toughness` 占位報酬は残存
- [x] 信仰の耐性 - Faith Resilience: 状態異常耐性 T1 +5% / T2 +10% / T3 +15% / T4 +20% / T5 +25% — 実装: BCN addEffect() フックで有害効果を faith_lv×5% 持続時間割引、即効/超短時間効果は同確率でキャンセル. `knockback_resistance` 占位報酬は残存
- [x] 慈悲の供給 - Merciful Supply: 満腹度消耗 T1 -3% / T2 -6% / T3 -9% / T4 -12% / T5 -15% — 実装: BCN mixin(PlayerMixin)で exhaustion 蓄積を Tier×3% 割引済み. `luck` 占位報酬は残存
- [x] 回復術式熟達 - Healing Mastery: 回復量 T1 +5% / T2 +10% / T3 +15% / T4 +20% / T5 +25% — 実装: `spell_power:healing` に差替え済み
- [x] 清らかな息吹 - Pure Breath: 範囲味方の自然回復 T1 +2%/s / T2 +4%/s / T3 +6%/s / T4 +8%/s / T5 +10%/s — 実装: BCN BcnPassiveAuras で毎秒(20tick毎)、保持者の周囲 8m の全プレイヤー(保持者自身を含む)へ対象自身の最大体力の 2%×Tier を heal. 「自然回復 +X%/s」は最大体力の X%/s を直接回復するオーラと解釈、複数保持者のオーラが重なった場合は対象へ届く最大 Tier のみ適用で非加算. `luck` 占位報酬は残存

### 5.2. アクティブスキル

- [x] 即時回復 - Heal: ⬆️単体または範囲の即時体力回復 / 🔄8秒 / 🍖満腹度9 / 💎聖印または術式巻物 — 実装: HEAL 係数1.5、CD8s、💎`#cfb:sigil_or_scroll`
- [x] 祝福 - Blessing: ⬆️攻撃力、防御力 +20% / ↔️12秒 / 🔄40秒 / 🍖満腹度15 — 実装: Strength I+Resistance I 12s(+20% の近似)、CD40s
- [x] 聖域の展開 - Sanctuary: ⬆️範囲内味方に継続回復 / ↔️10秒 / 🔄50秒 / 🍖満腹度18 / 💎高位術式巻物 — 実装: 範囲 Regen+Resistance 10s、CD50s、💎`#cfb:high_tier_scroll`
- [x] 浄化 - Purify: ⬆️対象のデバフ全解除 / 🔄20秒 / 🍖満腹度12 — 実装: HEAL+Regen+`STATUS_EFFECT.remove`(selector ALL、有害のみ)、CD20s
- [x] 迅速回復 - Quick Mend: ⬆️対象の体力を少し回復 / 🔄4秒 / 🍖満腹度6 — 実装: HEAL 係数0.8、CD4s(仕様に 💎 なしのため item コスト撤廃)
- [x] 鼓舞の祈祷 - Rallying Prayer: ⬆️移動速度、攻撃速度 +15% / ↔️12秒 / 🔄25秒 / 🍖満腹度12 — 実装: Speed I(+20% 移動)+Haste I(+10% 攻撃速度) 12s、CD25s. +15% の近似
- [x] 守護光 - Ward of Light: ⬆️次回被ダメージ 1 回無効 / ↔️10秒 / 🔄30秒 / 🍖満腹度15 — 実装: bcn:ward 10s フラグ (CUSTOM impact、AIM 対象+術者フォールバック). hurtServer 先頭で最初の被弾 1 回を無効化してフラグ消費 (不屈の誓いのキャンセル系簡易版). Absorption+Resistance 占位を撤去
- [x] 聖別 - Consecrate: ⬇️範囲内アンデッドに継続ダメージ / ↔️8秒 / 🔄30秒 / 🍖満腹度15 — 実装: CUSTOM impact `bcn:consecrate`、`EntityTypeTags.UNDEAD` の対象のみへ `bcn:consecrate` 有害効果(毎秒 2 マジック DMG)を 8 秒付与、非アンデッドは除外、CD30s
- [x] 力の賛歌 - Hymn of Might: ⬆️範囲内味方の攻撃力 +20% / ↔️10秒 / 🔄30秒 / 🍖満腹度15 — 実装: 範囲 Strength I 10s、CD30s
- [x] 治癒の輪 - Circle of Healing: ⬆️範囲内全味方を即時回復 / 🔄40秒 / 🍖満腹度18 — 実装: 範囲 HEAL 係数2.0+Regen、CD40s
- [x] 再生の誓い - Vow of Regeneration: ⬆️対象に継続回復 / ↔️20秒 / 🔄30秒 / 🍖満腹度12 — 実装: Regeneration 20s、CD30s
- [x] 苦痛の代償 - Martyr's Bond: ⬆️対象の被ダメージを50%代償 / ↔️6秒 / 🔄30秒 / 🍖満腹度18 — 実装: スペルで対象へ bcn:martyrs_bond 6s フラグ+術者ペア記録、AFTER_DAMAGE で50%術者へ転嫁(共通転嫁機構)
- [x] 信仰の爆発 - Faith Eruption: ⬇️周囲の敵に聖別ダメージ+ノックバック / 🔄20秒 / 🍖満腹度15 — 実装: 範囲 DMG+kb+HEAL、CD20s
- [x] 魂の安寧 - Soul Repose: ⬆️倒れた味方を復活 / 🔄90秒 / 🍖満腹度24 / 💎高位術式巻物2 — 実装: bcn:soul_repose 300s フラグ → 死亡時スナップショット, リスポーン時に死亡座標 TP+ドロップ削除+インベントリ復元、💎`#cfb:high_tier_scroll`x2
- [x] 大聖域 - Grand Sanctuary: ⬆️広域継続回復+防御強化 / ↔️20秒 / 🔄120秒 / 🍖満腹度32 / 💎高位術式巻物3 — 実装: 範囲 HEAL 係数3.0+Regen II+Resistance 20s、CD120s、💎`#cfb:high_tier_scroll`x3

## 6. 進捗サマリ

| 職業 | パッシブ | アクティブ | 計 |
|---|---|---|---|
| Guardian | x5 | x15 | x20 |
| Assassin | x5 | x15 | x20 |
| Mage | x5 | x15 | x20 |
| Paladin | x5 / 未0 | x15 | x20 |
| 合計 | x20 / 未0 | x60 | x80 |

## 7. 設計論点の状態

1. ~~隠し満腹度リソース~~ — 解決済み. 満腹度プールに統合し、⚡コストは 🍖 に合算した. 深き魔力は BCN mixin によるサチュレーション上限拡張方式で実装する方針
2. ~~Mob 探知半径~~ — 実装済み. TargetingConditionsMixin が `TargetingConditions.test` の距離二乗評価をリダイレクトし、ターゲットがプレイヤーなら実効半径を `(1-0.04×auraTier)×max(follow_range×可視率,2) + 2m×presenceTier` に変換(殺気割引を先、威圧加算を後に適用、非戦闘条件は除外)
3. ~~状態異常系~~ — 実装済み. 鉄の抵抗は Spell Engine `IMMUNITY`、浄化は `STATUS_EFFECT.remove`(ALL、有害のみ)、信仰の耐性は addEffect() フックで有害効果を faith_lv×5% 時間割引+即効/超短時間効果は同確率キャンセル(BcnCombatHooks)
4. 特殊機構 — 実装済み(BcnSpecialMechanics, 実機検証済み):
   * ~~不屈の誓い~~: bcn:indomitability フラグ + ALLOW_DEATH で致死キャンセル, トーテム演出+バフ付与
   * ~~ダメージ肩代わり(苦痛の代償、覆い隠す盾)~~: AFTER_DAMAGE フックで実被弾の 50% を術者へ転嫁. 覆い隠す盾は背後半球判定、苦痛の代償はペア記録方式. 連鎖防止フラグ付き(BcnCombatHooks, 実機検証済み)
   * ~~魂の安寧~~: bcn:soul_repose フラグ → 死亡スナップショット, リスポーン時 TP+ドロップ削除+インベントリ復元
   * ~~忍耐の壁~~: bcn:endurance_wall エンティティ(HP60耐久, 3x2 衝突, 10秒消滅)を CUSTOM impact で召喚
   * ~~影分身~~: bcn:shadow_clone(Mannequin 派生, 術者 GameProfile スキン)を CUSTOM impact で召喚, ターゲット引き受け+被弾 50% 転送
   * ~~術式保存~~: bcn:spell_cache 10s フラグ + SpellAmmoMixin で cost.item 免除(satisfied+consume 0, クリエイティブ相当) + COST_CONSUME で exhaust 全額還元+フラグ消費
   * ~~深淵の呼吸~~: bcn:abyssal_breath 12s フラグ → 次の近接攻撃 ×1.5 後に消費(致命打と同型)
   * ~~守護光~~: bcn:ward 10s フラグ → hurtServer 先頭で最初の被弾 1 回を無効化して消費
   * ~~残像~~: bcn:afterimage 6s フラグ → 被弾 30% 完全回避(敵命中率低下の近似)
   * ~~盾突撃~~: bcn:shield_charge → ダッシュ予約, 10tick 後に発進点→着地点線分 2m 内の敵へ DMG+ノックバック+`spell_engine:stun` 3s
   * ~~雷鎖~~: bcn:chain_lightning → 命中体から 5m 内の未ヒット敵を最寄り順にたどり最大 5 体へ DMG+visual-only 稲妻
   * ~~重力操作~~: bcn:gravity_well → GravityWellEntity(不可視, 6 秒生存)召喚, tick 毎に半径 6m の敵へ中心方向 velocity+術者以外へ `spell_engine:immobilize` 6s
   * ~~挑発の影~~: bcn:taunt → 対象 Mob を 6 秒攪乱(8m 内の最寄り別 Mob へリターゲットまたは setTarget(null)を毎 tick 強制)
   * ~~聖別~~: bcn:consecrate → `EntityTypeTags.UNDEAD` の対象のみへ `bcn:consecrate` DoT(毎秒 2 マジック DMG)8 秒付与
5. ~~クリティカル制御~~ — 実装済み(BcnCombatHooks + LivingEntityMixin, 実機検証済み). hurtServer フックで PLAYER_ATTACK 被弾に基礎 25% + eye_lv×2% の乱数判定、成立時 1.5 倍 + Player#crit パーティクル + PLAYER_ATTACK_CRIT 音. 致命打は bcn:deathblow フラグで次の近接を強制クリティカル化. 術系は `spell_power:critical_chance` 属性が別系で存在
6. ~~占位属性の差替え~~ — 解決済み. 術式強化→`spell_power:generic`、詠唱熟達→`spell_power:haste`、属性適性→`spell_power:fire/frost/lightning`、回復術式熟達→`spell_power:healing`、軽業の体→`fall_damage_multiplier` に全て差替え完了
7. BCN カスタム実装 — 全件実装済み: 深き魔力、魔力循環、慈悲の供給、魔力障壁、装備必須判定(盾/短剣/メイス/伝説武器)、不屈の誓い、魂の安寧、忍耐の壁、影分身、近接クリティカル(急所の目、致命打)、ダメージ肩代わり(苦痛の代償、覆い隠す盾)、受回復増幅(聖なる結界)、状態異常耐性(信仰の耐性)、探知距離係数(威圧、殺気)、範囲オーラ回復(清らかな息吹)、次回術コスト0(術式保存)、次回攻撃増幅(深淵の呼吸)、被弾1回無効(守護光)、確率回避(残像)、盾構え中軽減(巨盾の心得)、背後攻撃判定(暗殺の間合い)、ダッシュ経路打撃(盾突撃)、連鎖雷撃(雷鎖)、吸い寄せ井戸(重力操作)、ターゲット攪乱(挑発の影)、アンデッド限定 DoT(聖別)
8. ~~数値チューニング~~ — 解決済み. 全 60 スペルの CD、効果時間、増幅量を仕様値へ一括調整済み. 表現不能な値は最寄り近似で各行に明記
