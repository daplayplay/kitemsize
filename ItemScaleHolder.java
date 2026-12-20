package dev.kitemsize;

/** Implemented (via mixin) by EntityRenderState so the scale can travel from extract to render. */
public interface ItemScaleHolder {
	float kitemsize$getScale();

	void kitemsize$setScale(float scale);
}
