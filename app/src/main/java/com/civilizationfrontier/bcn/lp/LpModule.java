package com.civilizationfrontier.bcn.lp;

/**
 * 物流制御パイプに挿入するモジュールの種別.
 * シンク系は宛先解決 (resolveSink) で消費され、能動系は chassis tick で動く.
 */
public enum LpModule {
	/** 無機能. 他モジュールの素材. */
	BLANK,
	/** 指定アイテムの回収ポイント (優先度高). */
	ITEM_SINK,
	/** 隣接コンテナ内の在庫種別と同じアイテムの回収ポイント. */
	POLYMORPHIC_SINK,
	/** 回収ポイント (優先度低). */
	TERMINUS_SINK,
	/** 指定アイテムを指定個数まで回収 (優先度最高). */
	PASSIVE_SUPPLIER,
	/** 隣接コンテナを供給源として網に登録. */
	PROVIDER,
	/** 隣接コンテナから定期的にアイテムを吸い出し網へ送る. */
	EXTRACTOR,
	/** 隣接コンテナの中身を回収ポイントに合わせて高速仕分け. */
	QUICK_SORT,
	/** 隣接コンテナへ指定アイテムを補充し続ける. */
	ACTIVE_SUPPLIER,
	/** 隣接クラフターのレシピで要求クラフト. */
	CRAFTING,
	/** task-227: フィルタ一致品のみを吸い出す抽出モジュール改. */
	ADVANCED_EXTRACTOR,
	/** task-227: フィルタ品と同じ MOD (namespace) のアイテムを回収. */
	MOD_SINK,
	/** task-227: フィルタ品と minecraft 系タグを共有するアイテムを回収 (クリエイティブタブ近似). */
	CREATIVE_TAB_SINK,
	/** task-227: フィルタ品と何らかのタグを共有するアイテムを回収 (鉱石辞書相当). */
	OREDICT_SINK,
	/** task-227: エンチャント付きアイテムのみ回収. */
	ENCHANTMENT_SINK,
	/** task-227: 充電可能アイテム (MjBatteryItem) の回収 + 供給登録. */
	ELECTRIC_BUFFER,
	/** task-227: 充電可能アイテムの管理抽出 (フィルタ指定可). */
	ELECTRIC_MANAGER,
	/** task-227: 指定の無いアイテムを拾う終端回収 (default route より高い低優先度). */
	DRONE_TERMINUS,
	/** task-227 アップグレード: シンク系フィルタをコンポーネント無視で一致させる. */
	UPG_FUZZY,
	/** task-227 アップグレード: 通過アイテムを加速する. */
	UPG_ITEM_SPEED,
	/** task-227 アップグレード: 補給配置規則 (設定は NBT 保持のみ). */
	UPG_PLACEMENT,
	/** task-227 アップグレード: 搬入偽装組み合わせ (設定は NBT 保持のみ). */
	UPG_SNEAKY_COMBO,
	/** task-227 アップグレード: 加工副産物排出 (設定は NBT 保持のみ). */
	UPG_BYPRODUCT,
	/** task-227 アップグレード: 液体加工補佐 (設定は NBT 保持のみ). */
	UPG_FLUID_CRAFT,
	/** task-227 アップグレード: 発展型加工補佐 (設定は NBT 保持のみ). */
	UPG_SATELLITE
}
