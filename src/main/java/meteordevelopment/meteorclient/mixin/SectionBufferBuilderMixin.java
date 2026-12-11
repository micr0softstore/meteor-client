/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.SectionBufferBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(SectionBufferBuilder.class)
public abstract class SectionBufferBuilderMixin {
    @ModifyArg(
        method = "addQuad(Lnet/minecraft/client/resources/model/geometry/BakedQuad;FFFIIJ)V",
        at = @At(value = "INVOKE", target = "Lorg/lwjgl/system/MemoryUtil;memPutInt(JI)V", ordinal = 0),
        index = 1
    )
    private int meteor$packTerrainAlpha(int position, @Local(argsOnly = true, ordinal = 0) int color) {
        // The packed position uses three bytes. The terrain shader reads alpha from the fourth.
        return (position & 0x00ffffff) | (color & 0xff000000);
    }
}
