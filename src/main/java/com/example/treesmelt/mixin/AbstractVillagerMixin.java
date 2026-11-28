package com.example.treesmelt.mixin;

import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Turns the vanilla "20 string -> 1 emerald" trade into "1 string -> 2 emeralds".
 */
@Mixin(AbstractVillager.class)
public abstract class AbstractVillagerMixin {

    @Inject(method = "getOffers", at = @At("RETURN"))
    private void treesmelt$betterString(CallbackInfoReturnable<MerchantOffers> cir) {
        MerchantOffers offers = cir.getReturnValue();
        if (offers == null) return;

        for (int i = 0; i < offers.size(); i++) {
            MerchantOffer offer = offers.get(i);
            ItemStack cost = offer.getBaseCostA();
            ItemStack result = offer.getResult();

            if (cost.is(Items.STRING) && cost.getCount() == 20
                    && offer.getCostB().isEmpty()
                    && result.is(Items.EMERALD) && result.getCount() == 1) {
                offers.set(i, new MerchantOffer(
                        new ItemCost(Items.STRING, 1),
                        new ItemStack(Items.EMERALD, 2),
                        offer.getMaxUses(),
                        offer.getXp(),
                        offer.getPriceMultiplier()));
            }
        }
    }
}
