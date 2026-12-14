package com.civilizationfrontier.bcn.item;

import net.minecraft.world.item.Item;

/**
 * 集積回路ゲート ({@code bcn:ic_gate}) に差し込むセルアイテム.
 * {@link com.civilizationfrontier.bcn.block.entity.IcGateBlockEntity.Cell} の
 * (type, inMask, outMask) を保持し、右クリックでセルとして追加される.
 *
 * 端子マスクはローカル面のビット: front=1, back=2, left=4, right=8.
 */
public class IcCellItem extends Item {

	private final String cellType;
	private final int inMask;
	private final int outMask;

	public IcCellItem(String cellType, int inMask, int outMask, Properties properties) {
		super(properties);
		this.cellType = cellType;
		this.inMask = inMask;
		this.outMask = outMask;
	}

	public String cellType() {
		return cellType;
	}

	public int inMask() {
		return inMask;
	}

	public int outMask() {
		return outMask;
	}
}
