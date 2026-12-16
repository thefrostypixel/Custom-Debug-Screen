package customDebugScreen.mixin;

import customDebugScreen.ConfigScreen;
import customDebugScreen.Visualizers;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(KeyboardHandler.class)
public class KeyboardHandlerMixin {
    @Final @Shadow private Minecraft minecraft;

    @Shadow private void debugFeedbackTranslated(String pattern) {}

    @Inject(method = "handleDebugKeys", at = @At("HEAD"), cancellable = true) private void handleDebugKeys(KeyEvent event, CallbackInfoReturnable<Boolean> ci) {
        if (minecraft.options.keyDebugDebugOptions.matches(event)) {
            if (minecraft.gui.screen() instanceof ConfigScreen) {
                minecraft.gui.screen().onClose();
            } else if (minecraft.canInterruptScreen()) {
                minecraft.gui.setScreen(new ConfigScreen(minecraft.gui.screen()));
            }
        }
        else if (minecraft.options.keyDebugPofilingChart.matches(event)) {
            Visualizers.toggle("profiler");
        }
        else if (minecraft.options.keyDebugFpsCharts.matches(event)) {
            Visualizers.toggle("fps");
        }
        else if (minecraft.options.keyDebugNetworkCharts.matches(event)) {
            Visualizers.toggle("network");
        }
        else if (minecraft.options.keyDebugShowAdvancedTooltips.matches(event)) {
            Visualizers.toggle("advancedTooltips");
            this.debugFeedbackTranslated(Visualizers.toggle("advancedTooltips") ? "debug.advanced_tooltips.on" : "debug.advanced_tooltips.off");
        }
        else {
            return;
        }
        ci.setReturnValue(true);
    }
}
