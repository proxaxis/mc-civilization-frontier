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
	private static final Identifier TEXTURE = Bcn.id("textures/entity/endurance_wall.png");

	private final WallModel model;

	public EnduranceWallRenderer(EntityRendererProvider.Context context) {
		super(context);
		this.model = new WallModel(context.bakeLayer(LAYER));
		this.shadowRadius = 0.0f;
	}

	public static LayerDefinition createLayer() {
		MeshDefinition mesh = new MeshDefinition();
		// 48x32x2 (3x2x0.125 block) の薄板. y はエンティティ足元原点で上向きが負.
		mesh.getRoot().addOrReplaceChild("wall",
				CubeListBuilder.create().texOffs(0, 0)
						.addBox(-24.0f, -32.0f, -1.0f, 48.0f, 32.0f, 2.0f),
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
				RenderTypes.entityTranslucent(TEXTURE),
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
