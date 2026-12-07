package customDebugScreen.mixin;

import customDebugScreen.Visualizers;
/*? if >26.4-* {*/import net.minecraft.client.gui.components.debug.DebugScreenEntry;/*?}*/
import net.minecraft.client.gui.components.debug.DebugScreenEntryList;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
import net.minecraft.resources./*? if <26.4-* {*//*Identifier*//*?} else {*/ResourceKey/*?}*/;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collection;

@Mixin(DebugScreenEntryList.class)
public class DebugScreenEntryListMixin {
    @Inject(method = "getStatus", at = @At("HEAD"), cancellable = true) public void onGetStatus(/*? if <26.4-* {*//*Identifier*//*?} else {*/ResourceKey<DebugScreenEntry>/*?}*/ location, CallbackInfoReturnable<DebugScreenEntryStatus> cir) {
        cir.setReturnValue(switch (Visualizers.get(Visualizers.of(location))) {
            case Visualizers.Visibility.Off -> DebugScreenEntryStatus.NEVER;
            case Visualizers.Visibility.InOverlay -> DebugScreenEntryStatus.IN_OVERLAY;
            case Visualizers.Visibility.Always -> DebugScreenEntryStatus.ALWAYS_ON;
        });
    }

    @Inject(method = "toggleStatus", at = @At("HEAD"), cancellable = true) public void onToggleStatus(/*? if <26.4-* {*//*Identifier*//*?} else {*/ResourceKey<DebugScreenEntry>/*?}*/ location, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(Visualizers.toggle(Visualizers.of(location)));
    }

    @Inject(method = "isCurrentlyEnabled", at = @At("HEAD"), cancellable = true) public void onIsCurrentlyEnabled(/*? if <26.4-* {*//*Identifier*//*?} else {*/ResourceKey<DebugScreenEntry>/*?}*/ location, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(Visualizers.visible(Visualizers.of(location)));
    }

    @Inject(method = "getCurrentlyEnabled", at = @At("HEAD"), cancellable = true) public void onGetCurrentlyEnabled(CallbackInfoReturnable<Collection</*? if <26.4-* {*//*Identifier*//*?} else {*/ResourceKey<DebugScreenEntry>/*?}*/>> cir) {
        cir.setReturnValue(Visualizers.visualizers.stream().filter(Visualizers::visible).map(Visualizers::key).toList());
    }

    @Inject(method = "getCurrentlyEnabledVersion", at = @At("HEAD"), cancellable = true) public void onGetCurrentlyEnabledVersion(CallbackInfoReturnable<Long> cir) {
        cir.setReturnValue(System.currentTimeMillis());
    }
}
