package com.civilizationfrontier.bcn.block.entity;

import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** 個人チェスト. 設置者 (owner) だけが開ける 27 スロットの金庫. */
public class PersonalSafeBlockEntity extends RandomizableContainerBlockEntity {

	private NonNullList<ItemStack> items = NonNullList.withSize(27, ItemStack.EMPTY);
	private UUID owner;

	public PersonalSafeBlockEntity(BlockPos pos, BlockState state) {
		super(BcnIc2MachineEntities.PERSONAL_SAFE, pos, state);
	}

	public UUID owner() {
		return owner;
	}

	public void setOwner(UUID owner) {
		this.owner = owner;
		setChanged();
	}

	/** owner 未設定 (据付直前) または本人なら true. */
	public boolean canOpen(Player player) {
		return owner == null || owner.equals(player.getUUID());
	}

	@Override
	protected Component getDefaultName() {
		return Component.translatable("block.bcn.personal_safe");
	}

	@Override
	protected NonNullList<ItemStack> getItems() {
		return items;
	}

	@Override
	protected void setItems(NonNullList<ItemStack> items) {
		this.items = items;
	}

	@Override
	protected AbstractContainerMenu createMenu(int containerId, Inventory playerInventory) {
		return ChestMenu.threeRows(containerId, playerInventory, this);
	}

	@Override
	public int getContainerSize() {
		return items.size();
	}

	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		super.preRemoveSideEffects(pos, state);
		if (level != null) {
			Containers.dropContents(level, pos, this);
		}
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		if (owner != null) {
			output.putString("owner", owner.toString());
		}
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		String o = input.getStringOr("owner", "");
		owner = o.isEmpty() ? null : UUID.fromString(o);
	}
}
