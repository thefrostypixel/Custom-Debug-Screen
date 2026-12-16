package customDebugScreen.mixin;

import customDebugScreen.Config;
import customDebugScreen.DebugScreenRenderer;
import customDebugScreen.Visualizers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.client.gui.components.debugchart.*;
import net.minecraft.util.debugchart.LocalSampleLogger;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.profiling.Zone;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DebugScreenOverlay.class)
public abstract class DebugScreenOverlayMixin {
    @Final @Shadow private Minecraft minecraft;
    @Final @Shadow private LocalSampleLogger tickTimeLogger;
    @Final @Shadow private FpsDebugChart fpsChart;
    @Final @Shadow private TpsDebugChart tpsChart;
    @Final @Shadow private PingDebugChart pingChart;
    @Final @Shadow private BandwidthDebugChart bandwidthChart;
    @Final @Shadow private ProfilerPieChart profilerPieChart;

    @Shadow public abstract boolean showFpsCharts();
    @Shadow public abstract boolean showNetworkCharts();

    @Inject(method = "showProfilerChart", at = @At("HEAD"), cancellable = true) public void onShowProfilerChart(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(Visualizers.visible("profiler"));
    }

    @Inject(method = "showFpsCharts", at = @At("HEAD"), cancellable = true) public void onShowFpsCharts(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(Visualizers.visible("fps"));
    }

    @Inject(method = "showNetworkCharts", at = @At("HEAD"), cancellable = true) public void onShowNetworkCharts(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(Visualizers.visible("network"));
    }

    @Inject(method = "showLightmapTexture", at = @At("HEAD"), cancellable = true) public void onShowLightmapTexture(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }

    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true) public void extractRenderState(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        ci.cancel();

        minecraft.options.advancedItemTooltips = Visualizers.visible("advancedTooltips");

        if (!minecraft.isGameLoadFinished() || minecraft./*? if <26.2-* {*//*options.hideGui*//*?} else {*/gui.hud.isHidden()/*?}*/ && minecraft./*? if <26.2-* {*//*screen*//*?} else {*/gui.screen()/*?}*/ == null) {
            return;
        }

        ProfilerFiller profiler = Profiler.get();
        profiler.push("debug");

        graphics.nextStratum();
        graphics.pose().pushMatrix();
        int screenHeight;
        int screenWidth;
        if (0 < Config.scale && Config.scale < minecraft.getWindow().getGuiScale()) {
            graphics.pose().scale((float) Config.scale / minecraft.getWindow().getGuiScale(), (float) Config.scale / minecraft.getWindow().getGuiScale());
            screenWidth = minecraft.getWindow().getWidth() / Config.scale;
            screenHeight = minecraft.getWindow().getHeight() / Config.scale;
        } else {
            screenWidth = graphics.guiWidth();
            screenHeight = graphics.guiHeight();
        }

        try (Zone zone = Profiler.get().zone("overlay")) {
            DebugScreenRenderer.render(graphics, screenWidth, screenHeight, minecraft.debugEntries.isOverlayVisible());
        }

        graphics.nextStratum();
        profilerPieChart.setBottomOffset(5);

        if (showFpsCharts()) {
            try (Zone zone = Profiler.get().zone("fpsChart")) {
                fpsChart.extractRenderState(graphics, /*? if >26.3-* {*/0,/*?}*/ fpsChart.getWidth(screenWidth / 2), screenHeight);
                if (tickTimeLogger.size() > 0) {
                    int width = tpsChart.getWidth(screenWidth / 2);
                    tpsChart.extractRenderState(graphics, screenWidth - width, width/*? if >26.3-* {*/, screenHeight/*?}*/);
                    profilerPieChart.setBottomOffset(tpsChart.getFullHeight() + 5);
                }
            }
        }

        if (showNetworkCharts() && minecraft.getConnection() != null) {
            try (Zone zone = Profiler.get().zone("networkChart")) {
                if (!minecraft.isLocalServer()) {
                    bandwidthChart.extractRenderState(graphics, /*? if >26.3-* {*/0,/*?}*/ bandwidthChart.getWidth(screenWidth / 2), screenHeight);
                }
                int width = pingChart.getWidth(screenWidth / 2);
                pingChart.extractRenderState(graphics, screenWidth - width, width/*? if >26.3-* {*/, screenHeight/*?}*/);
                profilerPieChart.setBottomOffset(pingChart.getFullHeight() + 5);
            }
        }

        try (Zone zone = profiler.zone("profilerPie")) {
            profilerPieChart.extractRenderState(graphics/*? if >26.3-* {*/, screenWidth, screenHeight/*?}*/);
        }

        graphics.pose().popMatrix();
        profiler.pop();
    }
}
