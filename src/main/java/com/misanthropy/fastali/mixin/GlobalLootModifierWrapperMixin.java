package com.misanthropy.fastali.mixin;

import com.google.gson.JsonElement;
import com.misanthropy.fastali.FastAliConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "com.yanny.ali.plugin.glm.GlobalLootModifierWrapper", remap = false)
public abstract class GlobalLootModifierWrapperMixin {
	@Unique
	private JsonElement fastali$serialized;

	@Inject(method = "serialize", at = @At("HEAD"), cancellable = true)
	private void fastali$reuseSerialized(CallbackInfoReturnable<JsonElement> cir) {
		if (FastAliConfig.OPTIMIZE_ALI && FastAliConfig.OPTIMIZE_ALI_GLM_JSON && this.fastali$serialized != null) {
			cir.setReturnValue(this.fastali$serialized.deepCopy());
		}
	}

	@Inject(method = "serialize", at = @At("RETURN"))
	private void fastali$keepSerialized(CallbackInfoReturnable<JsonElement> cir) {
		JsonElement json = cir.getReturnValue();
		if (FastAliConfig.OPTIMIZE_ALI && FastAliConfig.OPTIMIZE_ALI_GLM_JSON && this.fastali$serialized == null && json != null) {
			this.fastali$serialized = json.deepCopy();
		}
	}
}
