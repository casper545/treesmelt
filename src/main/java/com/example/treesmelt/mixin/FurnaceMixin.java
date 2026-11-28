package com.example.treesmelt.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Divides the cook time of every furnace / blast furnace / smoker by 10.
 */
@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class FurnaceMixin {

    private static final int SPEED_MULTIPLIER = 10;

    @Inject(method = "getTotalCookTime", at = @At("RETURN"), cancellable = true)
    private static void treesmelt$faster(ServerLevel level, AbstractFurnaceBlockEntity furnace,
                                         CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(Math.max(1, cir.getReturnValueI() / SPEED_MULTIPLIER));
    }
}
