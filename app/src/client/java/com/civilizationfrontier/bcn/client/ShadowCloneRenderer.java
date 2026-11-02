package com.civilizationfrontier.bcn.client;

import com.civilizationfrontier.bcn.entity.ShadowCloneEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;

/**
 * 影分身デコイのレンダラー. 術者の GameProfile に紐付くスキンを
 * PlayerSkinRenderCache 経由で解決し、PlayerModel で描画する.
 */
@Environment(EnvType.CLIENT)
public final class ShadowCloneRenderer
		extends LivingEntityRenderer<ShadowCloneEntity, AvatarRenderState, PlayerModel> {
	public ShadowCloneRenderer(EntityRendererProvider.Context context) {
		super(context, new PlayerModel(context.bakeLayer(ModelLayers.PLAYER), false), 0.5f);
	}

	@Override
	public AvatarRenderState createRenderState() {
		return new AvatarRenderState();
	}

	@Override
	public void extractRenderState(ShadowCloneEntity entity, AvatarRenderState state,
			float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		state.skin = Minecraft.getInstance().playerSkinRenderCache()
				.getOrDefault(entity.getProfile()).playerSkin();
		state.showHat = true;
		state.showJacket = true;
		state.showLeftPants = true;
		state.showRightPants = true;
		state.showLeftSleeve = true;
		state.showRightSleeve = true;
		state.showCape = state.skin.cape() != null;
	}

	@Override
	public Identifier getTextureLocation(AvatarRenderState state) {
		return state.skin.body().texturePath();
	}

	@Override
	protected int getModelTint(AvatarRenderState state) {
		// 分身であることが薄暗い色調で分かるようにする.
		return 0xFFB0B0FF;
	}
}
