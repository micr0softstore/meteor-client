/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.pipeline.PipelineCache;
import meteordevelopment.meteorclient.renderer.MeteorRenderPipelines;
import net.minecraft.client.renderer.ShaderManager;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ShaderManager.class)
public abstract class ShaderManagerMixin {
    @ModifyExpressionValue(
        method = "loadShader",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/server/packs/resources/Resource;readAllAsString()Ljava/lang/String;")
    )
    private static String meteor$preserveTerrainAlpha(String source, @Local(argsOnly = true) Identifier path) {
        if (path.equals(Identifier.withDefaultNamespace("shaders/core/terrain.fsh"))) {
            // Apply the texture cutout threshold before multiplying by the requested opacity.
            return source
                .replace("vec4 color = (UseRgss", "vec4 texel = (UseRgss")
                .replace(") * vertexColor;", ");\n    vec4 color = texel * vertexColor;")
                .replace("if (color.a < ALPHA_CUTOUT)", "if (texel.a < ALPHA_CUTOUT)");
        }
        if (!path.equals(Identifier.withDefaultNamespace("shaders/core/terrain.vsh"))) return source;

        return source.replace(
            "vec4(unpackUnorm(colorPacked).yzw * brightness, 1.0f)",
            "vec4(unpackUnorm(colorPacked).yzw * brightness, float(uint(posPacked) >> 24u) / 255.0f)"
        );
    }

    @Inject(method = "apply", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;setCurrentPipelineCache(Lcom/mojang/blaze3d/pipeline/PipelineCache;)Lcom/mojang/blaze3d/pipeline/PipelineCache;"))
    private void meteor$reloadPipelines(CallbackInfo ci, @Local(name = "pipelineCache") PipelineCache pipelineCache) {
        MeteorRenderPipelines.precompile(pipelineCache);
    }
}
