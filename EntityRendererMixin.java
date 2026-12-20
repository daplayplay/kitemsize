package dev.kitemsize.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.kitemsize.ItemScaleHolder;
import dev.kitemsize.ItemSizeConfig;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;

/** Copies the configured scale of a dropped item into its render state. */
@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {
	@Inject(
			method = "extractRenderState(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/entity/state/EntityRenderState;F)V",
			at = @At("TAIL"))
	private void kitemsize$captureScale(Entity entity, EntityRenderState state, float partialTick, CallbackInfo ci) {
		float scale = 1.0f;

		if (entity instanceof ItemEntity itemEntity) {
			scale = ItemSizeConfig.getScale(itemEntity.getItem().getItem());
		}

		((ItemScaleHolder) state).kitemsize$setScale(scale);
	}
}
