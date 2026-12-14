package com.civilizationfrontier.bcn.lp;

import java.util.List;
import java.util.Optional;

import com.civilizationfrontier.bcn.block.entity.ItemPipeBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * task-227 ロジ作業台系の BlockEntity. 9 スロットコンテナ.
 *
 * <p>REQUEST: 右クリしたアイテムを隣接ロジパイプ網から内部スロットへ取り寄せる.
 * <p>CRAFTING/FUZZY: スロットが有効なクラフトレシピを形成すればテンプレート化し,
 * 消費 → 結果を隣接パイプ網/コンテナへ送出 → 不足スロットを網から補充する自動クラフト.
 * FUZZY は材料一致をコンポーネント無視で行う.
 */
public class LpTableBlockEntity extends BlockEntity implements WorldlyContainer {

	private static final int SIZE = 9;
	private static final int WORK_INTERVAL = 20;
	private static final int[] SLOTS = { 0, 1, 2, 3, 4, 5, 6, 7, 8 };

	private final NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
	private final NonNullList<ItemStack> template = NonNullList.withSize(SIZE, ItemStack.EMPTY);
	private int workCd;

	public LpTableBlockEntity(BlockPos pos, BlockState state) {
		super(BcnLpExtraEntities.LP_TABLE, pos, state);
	}

	public LpTableKind kind() {
		return ((LpTableBlock) getBlockState().getBlock()).kind();
	}

	public String describe() {
		int n = 0;
		for (ItemStack s : items) {
			if (!s.isEmpty()) {
				n += s.getCount();
			}
		}
		return kind() + " table: " + n + " item(s)";
	}

	/** 手持ちアイテムをスロットへ 1 個入れる. */
	public boolean manualInsert(ItemStack held) {
		if (held.isEmpty()) {
			return false;
		}
		int free = -1;
		for (int i = 0; i < SIZE; i++) {
			ItemStack s = items.get(i);
			if (ItemStack.isSameItemSameComponents(s, held) && s.getCount() < s.getMaxStackSize()) {
				s.grow(1);
				held.shrink(1);
				setChanged();
				return true;
			}
			if (s.isEmpty() && free < 0) {
				free = i;
			}
		}
		if (free < 0) {
			return false;
		}
		items.set(free, held.copyWithCount(1));
		held.shrink(1);
		setChanged();
		return true;
	}

	/** 隣接する物流パイプと、そのパイプから見たこの台の面を返す. */
	private record PipeLink(BlockPos pos, int destFace) {
	}

	private PipeLink link(Level level) {
		for (Direction d : Direction.values()) {
			BlockPos rel = worldPosition.relative(d);
			if (level.getBlockEntity(rel) instanceof ItemPipeBlockEntity) {
				return new PipeLink(rel, d.getOpposite().ordinal());
			}
		}
		return null;
	}

	/** REQUEST: want 個の stack を網からこの台へ取り寄せる. */
	public int requestItem(ItemStack want) {
		PipeLink link = link(level);
		if (link == null || want.isEmpty()) {
			return 0;
		}
		return LogisticsNetwork.request(level,
				want.copyWithCount(Math.min(want.getCount(), want.getMaxStackSize())),
				link.pos(), link.pos(), link.destFace());
	}

	// ---- tick ----

	public void tick(Level level, BlockPos pos) {
		if (kind() == LpTableKind.REQUEST || --workCd > 0) {
			return;
		}
		workCd = WORK_INTERVAL;
		Optional<RecipeHolder<CraftingRecipe>> recipe = currentRecipe();
		if (recipe.isPresent()) {
			craftOnce(level, pos, recipe.get());
		} else {
			restock(level);
		}
	}

	private Optional<RecipeHolder<CraftingRecipe>> currentRecipe() {
		CraftingInput input = CraftingInput.of(3, 3, List.copyOf(items));
		if (input.isEmpty()) {
			return Optional.empty();
		}
		return level.getServer().getRecipeManager()
				.getRecipeFor(RecipeType.CRAFTING, input, level);
	}

	private boolean matchesTemplate(int slot) {
		ItemStack t = template.get(slot);
		ItemStack s = items.get(slot);
		if (t.isEmpty()) {
			return s.isEmpty();
		}
		boolean fuzzy = kind() == LpTableKind.FUZZY;
		return fuzzy ? ItemStack.isSameItem(s, t) : ItemStack.isSameItemSameComponents(s, t);
	}

	private void rememberTemplate() {
		for (int i = 0; i < SIZE; i++) {
			template.set(i, items.get(i).copyWithCount(1));
		}
	}

	private void craftOnce(Level level, BlockPos pos, RecipeHolder<CraftingRecipe> recipe) {
		CraftingInput input = CraftingInput.of(3, 3, List.copyOf(items));
		ItemStack result = recipe.value().assemble(input);
		if (result.isEmpty()) {
			return;
		}
		// 有効グリッドをテンプレートとして記憶してから消費する
		rememberTemplate();
		for (int i = 0; i < SIZE; i++) {
			ItemStack s = items.get(i);
			if (!s.isEmpty()) {
				s.shrink(1);
				if (s.isEmpty()) {
					items.set(i, ItemStack.EMPTY);
				}
			}
		}
		// 結果は隣接パイプ網へ送出し、無ければ隣接コンテナ/ドロップ
		for (Direction d : Direction.values()) {
			BlockPos rel = pos.relative(d);
			if (level.getBlockEntity(rel) instanceof ItemPipeBlockEntity pipe
					&& pipe.addTransit(result, d.getOpposite())) {
				setChanged();
				return;
			}
		}
		Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5,
				result);
		setChanged();
	}

	/** テンプレートに対して欠けている材料を網から取り寄せる. */
	private void restock(Level level) {
		boolean hasTemplate = false;
		for (ItemStack t : template) {
			if (!t.isEmpty()) {
				hasTemplate = true;
				break;
			}
		}
		if (!hasTemplate) {
			return;
		}
		PipeLink link = link(level);
		if (link == null) {
			return;
		}
		for (int i = 0; i < SIZE; i++) {
			ItemStack t = template.get(i);
			if (t.isEmpty() || matchesTemplate(i)) {
				continue;
			}
			int sent = LogisticsNetwork.request(level, t.copyWithCount(1), link.pos(),
					link.pos(), link.destFace());
			if (sent > 0) {
				setChanged();
				return;
			}
		}
	}

	// ---- Container ----

	@Override
	public int getContainerSize() {
		return SIZE;
	}

	@Override
	public boolean isEmpty() {
		for (ItemStack s : items) {
			if (!s.isEmpty()) {
				return false;
			}
		}
		return true;
	}

	@Override
	public ItemStack getItem(int slot) {
		return items.get(slot);
	}

	@Override
	public ItemStack removeItem(int slot, int amount) {
		return ContainerHelper.removeItem(items, slot, amount);
	}

	@Override
	public ItemStack removeItemNoUpdate(int slot) {
		return ContainerHelper.takeItem(items, slot);
	}

	@Override
	public void setItem(int slot, ItemStack stack) {
		items.set(slot, stack);
		setChanged();
	}

	@Override
	public boolean stillValid(Player player) {
		return Container.stillValidBlockEntity(this, player);
	}

	@Override
	public void clearContent() {
		items.clear();
		template.clear();
	}

	@Override
	public int[] getSlotsForFace(Direction side) {
		return SLOTS;
	}

	@Override
	public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
		return slot < SIZE;
	}

	@Override
	public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
		return slot < SIZE;
	}

	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		super.preRemoveSideEffects(pos, state);
		if (level != null && !level.isClientSide()) {
			Containers.dropContents(level, pos, this);
		}
	}

	// ---- NBT ----

	@Override
	protected void saveAdditional(ValueOutput out) {
		super.saveAdditional(out);
		ContainerHelper.saveAllItems(out, items);
		ValueOutput.ValueOutputList list = out.childrenList("tpl");
		for (ItemStack t : template) {
			list.addChild().store("s", ItemStack.OPTIONAL_CODEC, t);
		}
	}

	@Override
	protected void loadAdditional(ValueInput in) {
		super.loadAdditional(in);
		ContainerHelper.loadAllItems(in, items);
		int i = 0;
		for (ValueInput child : in.childrenListOrEmpty("tpl")) {
			if (i < SIZE) {
				template.set(i++, child.read("s", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY));
			}
		}
	}
}
