package customDebugScreen.mixin;

import customDebugScreen.Variables;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {
    @Unique private static long lastGameTime = 0;

    @Inject(method = "handleLogin", at = @At("HEAD")) private void onLogin(ClientboundLoginPacket packet, CallbackInfo ci) {
        lastGameTime = 0;
        Variables.secondToLast20Ticks = Variables.last20Ticks = System.currentTimeMillis();
    }

    @Inject(method = "handleSetTime", at = @At("HEAD")) private void handleSetTime(ClientboundSetTimePacket packet, CallbackInfo ci) {
        if (lastGameTime < packet.gameTime()) {
            lastGameTime = packet.gameTime();
            Variables.secondToLast20Ticks = Variables.last20Ticks;
            Variables.last20Ticks = System.currentTimeMillis();
        }
    }
}
