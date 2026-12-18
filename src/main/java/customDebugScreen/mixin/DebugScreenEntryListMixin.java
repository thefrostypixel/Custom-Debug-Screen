package customDebugScreen.mixin;

import customDebugScreen.Visualizers;
import net.minecraft.client.Minecraft;
/*? if >26.4-* {*/import net.minecraft.client.gui.components.debug.DebugScreenEntry;/*?}*/
import net.minecraft.client.gui.components.debug.DebugScreenEntryList;
import net.minecraft.resources./*? if <26.4-* {*//*Identifier*//*?} else {*/ResourceKey/*?}*/;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collection;

@Mixin(DebugScreenEntryList.class)
public class DebugScreenEntryListMixin {
    @Inject(method = "isCurrentlyEnabled", at = @At("HEAD"), cancellable = true) public void isCurrentlyEnabled(/*? if <26.4-* {*//*Identifier*//*?} else {*/ResourceKey<DebugScreenEntry>/*?}*/ location, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(Visualizers.visible(Visualizers.of(location)));
    }

    @Unique private boolean overlayVisible = false;
    @Inject(method = "getCurrentlyEnabledVersion", at = @At("HEAD"), cancellable = true) public void getCurrentlyEnabledVersion(CallbackInfoReturnable<Long> cir) {
        if (overlayVisible != Minecraft.getInstance().debugEntries.isOverlayVisible()) {
            overlayVisible = Minecraft.getInstance().debugEntries.isOverlayVisible();
            Visualizers.version++;
        }
        cir.setReturnValue(Visualizers.version);
    }
}
