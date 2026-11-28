package com.example.treesmelt.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.VillagerMakeLove;
import net.minecraft.world.entity.npc.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

/**
 * 25% chance that a villager breeding produces a second baby (twins).
 */
@Mixin(VillagerMakeLove.class)
public abstract class VillagerMakeLoveMixin {

    private static final float TWIN_CHANCE = 0.25F;

    @Inject(method = "breed", at = @At("RETURN"))
    private void treesmelt$twins(ServerLevel level, Villager parent, Villager partner,
                                 CallbackInfoReturnable<Optional<Villager>> cir) {
        Optional<Villager> firstBaby = cir.getReturnValue();
        if (firstBaby == null || firstBaby.isEmpty()) return;
        if (level.getRandom().nextFloat() >= TWIN_CHANCE) return;

        Villager twin = parent.getBreedOffspring(level, partner);
        if (twin == null) return;

        twin.setAge(-24000);
        twin.setPos(parent.getX(), parent.getY(), parent.getZ());
        level.addFreshEntityWithPassengers(twin);
        level.broadcastEntityEvent(twin, (byte) 12); // heart particles
    }
}
