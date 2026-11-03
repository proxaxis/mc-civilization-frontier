package com.civilizationfrontier.bcn.client;

import com.civilizationfrontier.bcn.Bcn;
import com.civilizationfrontier.bcn.entity.EnduranceWallEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;

/** 忍耐の壁のレンダラー. 3x2 ブロックの半透明な障壁板を描画する. */
@Environment(EnvType.CLIENT)
public final class EnduranceWallRenderer
		extends EntityRenderer<EnduranceWallEntity, EnduranceWallRenderer.State> {
	public static final ModelLayerLocation LAYER =
			new ModelLayerLocation(Bcn.id("endurance_wall"), "main");
	private static final Identifier TEXTURE =
			Identifier.fromNamespaceAndPath("minecraft", "textures/block/stone_bricks.png");

	private final WallModel model;

	public EnduranceWallRenderer(EntityRendererProvider.Context context) {
		super(context);
		this.model = new WallModel(context.bakeLayer(LAYER));
		this.shadowRadius = 0.0f;
	}

	public static LayerDefinition createLayer() {
		MeshDefinition mesh = new MeshDefinition();
		// 80x48x16 (5x3x1 block) の長方形平板. 足元から上へ描く.
		mesh.getRoot().addOrReplaceChild("wall",
				CubeListBuilder.create().texOffs(0, 0)
						.addBox(-40.0f, 0.0f, -8.0f, 80.0f, 48.0f, 16.0f),
				PartPose.ZERO);
		return LayerDefinition.create(mesh, 128, 64);
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(EnduranceWallEntity entity, State state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		state.yRot = entity.getYRot();
		state.life = Math.min(1.0f, entity.tickCount + partialTick)
				/ EnduranceWallEntity.LIFETIME_TICKS;
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector,
			CameraRenderState camera) {
		poseStack.pushPose();
		poseStack.mulPose(new org.joml.Matrix4f()
				.rotationY((float) Math.toRadians(180.0f - state.yRot)));
		collector.submitModel(this.model, state, poseStack,
				RenderTypes.entitySolid(TEXTURE),
				state.lightCoords, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,
				state.outlineColor);
		poseStack.popPose();
		super.submit(state, poseStack, collector, camera);
	}

	public static final class State extends EntityRenderState {
		float yRot;
		float life;
	}

	private static final class WallModel extends EntityModel<State> {
		WallModel(ModelPart root) {
			super(root);
		}
	}
}
