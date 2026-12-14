package com.civilizationfrontier.bcn.lp;

import java.util.List;

import com.civilizationfrontier.bcn.lp.LogisticsNetwork.FaceContainer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * task-227 追加パイプの BlockEntity.
 *
 * <p>種別ごとの役割:
 * <ul>
 * <li>SATELLITE: 加工パイプからの材料配送の受け皿 (配送先指定でのみ働く受動パイプ).
 * <li>FIREWALL: シンク/供給にならない通過専用パイプ (網分離の代替簡易実装).
 * <li>ENTRANCE: 無宛先アイテムを、同じカード ID の DESTINATION パイプへ転送する.
 * <li>DESTINATION: ENTRANCE からの転送先. 到達品は隣接コンテナへ出る.
 * <li>INV_CONNECTOR: 同じカード ID の別コネクタへ無宛先アイテムを転送する双方向版.
 * <li>UNROUTED: 素の輸送パイプ (宛先解決のみで自らは宛先にも供給源にもならない).
 * </ul>
 */
public class LpExtraPipeBlockEntity extends LogisticsPipeBlockEntity {

	/** 周波数カードで設定するペア ID. 0 は未設定. */
	private int cardId;

	public LpExtraPipeBlockEntity(BlockPos pos, BlockState state) {
		super(BcnLpExtraEntities.LP_EXTRA_PIPE, pos, state);
	}

	public int cardId() {
		return cardId;
	}

	public void setCardId(int id) {
		cardId = id;
		setChanged();
	}

	@Override
	protected Direction chooseExit(Level level, BlockPos pos, Transit t) {
		if (!t.hasRoute() && !t.stack.isEmpty() && cardId != 0) {
			BlockPos target = findPaired(level, pos);
			if (target != null) {
				List<Direction> route = LogisticsNetwork.route(level, pos, target);
				if (route != null) {
					FaceContainer attached = LogisticsNetwork.attachedContainer(level, target);
					t.dest = target.asLong();
					t.destFace = attached != null ? attached.face().ordinal()
							: LogisticsNetwork.FACE_EJECT;
					t.route = route.toArray(new Direction[0]);
					t.routeIdx = 0;
				}
			}
		}
		return super.chooseExit(level, pos, t);
	}

	/** 同カード ID の転送先 (ENTRANCE→DESTINATION, INV_CONNECTOR→INV_CONNECTOR). */
	private BlockPos findPaired(Level level, BlockPos pos) {
		LpKind want = kind() == LpKind.ENTRANCE ? LpKind.DESTINATION : LpKind.INV_CONNECTOR;
		for (BlockPos member : LogisticsNetwork.members(level, pos)) {
			if (member.equals(pos)) {
				continue;
			}
			BlockEntity be = level.getBlockEntity(member);
			if (be instanceof LpExtraPipeBlockEntity other
					&& other.kind() == want && other.cardId() == cardId) {
				return member;
			}
		}
		return null;
	}

	@Override
	protected void saveAdditional(ValueOutput out) {
		super.saveAdditional(out);
		out.putInt("card", cardId);
	}

	@Override
	protected void loadAdditional(ValueInput in) {
		super.loadAdditional(in);
		cardId = in.getIntOr("card", 0);
	}
}
