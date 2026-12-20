package dev.kitemsize.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;

import dev.kitemsize.ItemScaleHolder;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;

/**
 * The dispatcher has already moved the pose stack to the entity's position (its feet),
 * so scaling right around the renderer call grows the item upwards from the ground.
 */
@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin {
	@WrapOperation(
			method = {"submit", "render"},
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;submit(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V"))
	private void kitemsize$scaleRender(EntityRenderer<?, ?> renderer, EntityRenderState state, PoseStack poseStack,
			SubmitNodeCollector collector, CameraRenderState cameraState, Operation<Void> original) {
		float scale = ((ItemScaleHolder) state).kitemsize$getScale();

		if (scale == 1.0f) {
			original.call(renderer, state, poseStack, collector, cameraState);
			return;
		}

		poseStack.pushPose();
		poseStack.scale(scale, scale, scale);
		original.call(renderer, state, poseStack, collector, cameraState);
		poseStack.popPose();
	}
}
