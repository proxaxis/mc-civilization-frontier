package com.civilizationfrontier.bcn.block;

import java.util.function.Function;

import com.civilizationfrontier.bcn.Bcn;
import com.civilizationfrontier.bcn.builder.LandmarkBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/** task-228 用: BuildCraft 残件ブロックの登録 (BcnBlocks とは別ファイルで管理). */
public final class BcnBcExtraBlocks {

	private BcnBcExtraBlocks() {
	}

	// ---- パイプワイヤー 4 色 (独立細線ブロックとしての簡易実装) ----
	public static final PipeWireBlock RED_PIPE_WIRE = register("red_pipe_wire", PipeWireBlock::new,
			wireProps(MapColor.COLOR_RED));
	public static final PipeWireBlock BLUE_PIPE_WIRE = register("blue_pipe_wire", PipeWireBlock::new,
			wireProps(MapColor.COLOR_BLUE));
	public static final PipeWireBlock GREEN_PIPE_WIRE = register("green_pipe_wire", PipeWireBlock::new,
			wireProps(MapColor.COLOR_GREEN));
	public static final PipeWireBlock YELLOW_PIPE_WIRE = register("yellow_pipe_wire", PipeWireBlock::new,
			wireProps(MapColor.COLOR_YELLOW));

	// ---- 構造パイプ (wire 通信用の中空パイプ、輸送しない) ----
	public static final Block COBBLESTONE_STRUCTURE_PIPE = register("cobblestone_structure_pipe", Block::new,
			BlockBehaviour.Properties.ofFullCopy(Blocks.COBBLESTONE).noOcclusion());

	// ---- 外装パネル / パイプ栓 (面貼り付きカバーとしての簡易実装) ----
	public static final BcnCoverBlock FACADE = register("facade",
			properties -> new BcnCoverBlock(properties, 2),
			BlockBehaviour.Properties.ofFullCopy(Blocks.COBBLESTONE).noOcclusion());
	public static final BcnCoverBlock PIPE_PLUG = register("pipe_plug",
			properties -> new BcnCoverBlock(properties, 4),
			BlockBehaviour.Properties.ofFullCopy(Blocks.COBBLESTONE).noOcclusion());

	// ---- マーカー / 簡易装置 ----
	public static final LandmarkBlock CONSTRUCTION_MARK = register("construction_mark",
			properties -> new LandmarkBlock(properties, false),
			BlockBehaviour.Properties.of().noOcclusion().strength(0.3F)
					.lightLevel(s -> s.getValue(LandmarkBlock.ACTIVE) ? 10 : 0));
	public static final Block REQUESTER = register("requester", Block::new, deviceProps(MapColor.COLOR_ORANGE));
	public static final Block ZONE_PLANNER = register("zone_planner", Block::new, deviceProps(MapColor.COLOR_YELLOW));
	public static final Block ELECTRONIC_LIBRARY = register("electronic_library", Block::new,
			deviceProps(MapColor.COLOR_BROWN));

	public static <T extends Block> T registerBlock(String name, Function<BlockBehaviour.Properties, T> factory,
			BlockBehaviour.Properties properties) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Bcn.id(name));
		return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
	}

	public static Item registerBlockItem(String name, Block block) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Bcn.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key,
				new BlockItem(block, new Item.Properties().setId(key).useBlockDescriptionPrefix()));
	}

	/** ブロック + BlockItem をまとめて登録する. */
	public static <T extends Block> T register(String name, Function<BlockBehaviour.Properties, T> factory,
			BlockBehaviour.Properties properties) {
		T block = registerBlock(name, factory, properties);
		registerBlockItem(name, block);
		return block;
	}

	private static BlockBehaviour.Properties wireProps(MapColor color) {
		return BlockBehaviour.Properties.of()
				.mapColor(color)
				.noCollision()
				.noOcclusion()
				.strength(0.1F)
				.pushReaction(PushReaction.POPPED);
	}

	private static BlockBehaviour.Properties deviceProps(MapColor color) {
		return BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(color);
	}

	public static void init() {
	}
}
