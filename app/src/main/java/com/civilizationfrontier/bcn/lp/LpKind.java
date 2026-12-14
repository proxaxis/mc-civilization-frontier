package com.civilizationfrontier.bcn.lp;

/**
 * 物流パイプの機能種別.
 * CHASSIS 系はモジュールを挿して機能を持たせる受け皿で、moduleSlots が挿入可能数.
 */
public enum LpKind {
	BASIC(0),
	PROVIDER(0),
	REQUEST(0),
	SUPPLIER(0),
	CRAFTING(0),
	CHASSIS1(1),
	CHASSIS2(2),
	CHASSIS3(3),
	CHASSIS4(4),
	CHASSIS5(8),
	/** task-227: 加工補佐パイプ (配送先としてのみ機能する受動パイプ). */
	SATELLITE(0),
	/** task-227: ファイアーウォールパイプ (シンク/供給にならない通過専用). */
	FIREWALL(0),
	/** task-227: 入口パイプ (周波数カードで対応する出口へ転送). */
	ENTRANCE(0),
	/** task-227: 出口パイプ (入口パイプからの転送を受ける). */
	DESTINATION(0),
	/** task-227: コネクタパイプ (同カード ID 同士を擬似接続). */
	INV_CONNECTOR(0),
	/** task-227: 不定経路輸送パイプ (素の輸送パイプ). */
	UNROUTED(0);

	private final int moduleSlots;

	LpKind(int moduleSlots) {
		this.moduleSlots = moduleSlots;
	}

	public int moduleSlots() {
		return moduleSlots;
	}

	public boolean isChassis() {
		return moduleSlots > 0;
	}
}
