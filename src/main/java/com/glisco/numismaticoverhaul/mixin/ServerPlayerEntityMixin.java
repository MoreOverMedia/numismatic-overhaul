package com.glisco.numismaticoverhaul.mixin;

import com.glisco.numismaticoverhaul.ModComponents;
import com.glisco.numismaticoverhaul.NumismaticOverhaul;
import com.glisco.numismaticoverhaul.currency.CurrencyConverter;
import com.glisco.numismaticoverhaul.currency.CurrencyResolver;
import com.glisco.numismaticoverhaul.item.MoneyBagItem;
import io.wispforest.owo.ops.ItemOps;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static com.glisco.numismaticoverhaul.NumismaticOverhaul.CONFIG;

@Mixin(PlayerEntity.class)
public class ServerPlayerEntityMixin {

    @Inject(method = "vanishCursedItems", at = @At("TAIL"))
    public void onServerDeath(CallbackInfo ci) {
        var player = (PlayerEntity) (Object) this;

        final var world = player.getWorld();
        if (world.isClient) return;

        final var component = ModComponents.CURRENCY.get(player);

        int percentage = world.getGameRules().get(NumismaticOverhaul.MONEY_DROP_PERCENTAGE).get();
        long value = component.getValue();
        long dropped = value / 100 * percentage + (value % 100 * percentage) / 100;

        if (dropped > 0) {
            var moneyBag = MoneyBagItem.createCombined(CurrencyResolver.splitValues(dropped));
            player.dropItem(moneyBag, true, false);
        }

        component.modify(-dropped);
    }

}
