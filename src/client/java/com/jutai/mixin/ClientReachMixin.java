package com.jutai.mixin;

import com.jutai.item.FusionToolItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
public abstract class ClientReachMixin {
    @Inject(method = "getPickRange", at = @At("RETURN"), cancellable = true)
    private void jutaifusion$extendPickRange(CallbackInfoReturnable<Float> callback) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null && minecraft.player.getMainHandItem().is(FusionToolItems.SWORD)) {
            callback.setReturnValue(8.0F);
        }
    }
}
