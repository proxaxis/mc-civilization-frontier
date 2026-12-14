package com.civilizationfrontier.bcn.lp;

/**
 * task-227 ロジ作業台系ブロックの役割.
 */
public enum LpTableKind {
	/** ロジスティクス作業台. グリッドのレシピを保持し材料を網から取り寄せて自動クラフト. */
	CRAFTING,
	/** ファジーロジスティクス作業台. 材料一致をコンポーネント無視で行う. */
	FUZZY,
	/** 要求作業台. 右クリしたアイテムを網から内部バッファへ取り寄せる. */
	REQUEST
}
