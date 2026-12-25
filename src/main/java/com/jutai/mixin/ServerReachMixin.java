package com.jutai.mixin;

import com.jutai.item.FusionToolItems;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.objectweb.asm.Opcodes;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerReachMixin {
    @Redirect(
            method = "handleInteract",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;MAX_INTERACTION_DISTANCE:D",
                    opcode = Opcodes.GETSTATIC
            )
    )
    private double jutaifusion$extendMeleeReach() {
        ServerGamePacketListenerImpl listener = (ServerGamePacketListenerImpl) (Object) this;
        return listener.player.getMainHandItem().is(FusionToolItems.SWORD)
                ? 64.0D
                : ServerGamePacketListenerImpl.MAX_INTERACTION_DISTANCE;
    }
}
