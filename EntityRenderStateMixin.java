package dev.kitemsize.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import dev.kitemsize.ItemScaleHolder;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

@Mixin(EntityRenderState.class)
public class EntityRenderStateMixin implements ItemScaleHolder {
	@Unique
	private float kitemsize$scale = 1.0f;

	@Override
	public float kitemsize$getScale() {
		return this.kitemsize$scale;
	}

	@Override
	public void kitemsize$setScale(float scale) {
		this.kitemsize$scale = scale;
	}
}
