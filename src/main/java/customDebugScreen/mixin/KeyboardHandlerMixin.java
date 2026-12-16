package customDebugScreen.mixin;

import com.google.common.base.MoreObjects;
import com.mojang.blaze3d.platform.TextureUtil;
/*? if >26.3-* {*/import com.mojang.blaze3d.systems.RenderSystem;/*?}*/
import customDebugScreen.Config;
import customDebugScreen.ConfigScreen;
import customDebugScreen.Visualizers;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
/*? if >26.4-* {*/import net.minecraft.client.gui.screens.debug.DebugEnvironmentAttributeOptionsScreen;/*?}*/
import net.minecraft.client.gui.screens.debug.GameModeSwitcherScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundChangeGameModePacket;
import net.minecraft.server.commands.GameModeCommand;
import net.minecraft.server.commands.VersionCommand;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.util.Util;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.levelgen.feature.FeatureCountTracker;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.nio.file.Path;
import java.util.Locale;

@Mixin(KeyboardHandler.class)
public class KeyboardHandlerMixin {
    @Final @Shadow private Minecraft minecraft;
    @Shadow private long debugCrashKeyTime;

    @Shadow private void debugFeedbackEnabledStatus(String prefix, boolean isEnabled) {}
    @Shadow private void debugFeedbackComponent(Component component) {}
    @Shadow private void debugFeedbackTranslated(String pattern/*? if <26.2-* {*//*, Object... args*//*?}*/) {}
    @Shadow private void debugFeedback(String message) {}

    /*? if <26.2-* {*//*@Shadow private void showDebugChat(final Component message) {}*//*?}*/

    @Shadow private void copyRecreateCommand(boolean addNbt, boolean pullFromServer) {}
    @Shadow public void setClipboard(String clipboard) {}

    @Inject(method = "handleDebugKeys", at = @At("HEAD"), cancellable = true) private void handleDebugKeys(KeyEvent event, CallbackInfoReturnable<Boolean> ci) {
        if (debugCrashKeyTime > 0L && debugCrashKeyTime + 100L < Util.getMillis()) {}
        else if (SharedConstants.DEBUG_HOTKEYS && event./*? if <26.3-* {*//*key() == 69*//*?} else {*/shortcutKey() == 101/*?}*/ && minecraft.player != null) {
            Visualizers.toggle("chunkSectionPaths");
            if (Config.messages.showDefault) {
                debugFeedback("SectionPath: " + (Visualizers.visible("chunkSectionPaths") ? "shown" : "hidden"));
            }
        }
        else if (SharedConstants.DEBUG_HOTKEYS && event./*? if <26.3-* {*//*key() == 70*//*?} else {*/shortcutKey() == 102/*?}*/) {
            boolean fogEnabled = FogRenderer.toggleFog();
            if (Config.messages.showDefault) {
                debugFeedbackEnabledStatus("Fog: ", fogEnabled);
            }
        }
        else if (SharedConstants.DEBUG_HOTKEYS && event./*? if <26.3-* {*//*key() == 76*//*?} else {*/shortcutKey() == 108/*?}*/) {
            minecraft.smartCull = !minecraft.smartCull;
            if (Config.messages.showDefault) {
                debugFeedbackEnabledStatus("SmartCull: ", minecraft.smartCull);
            }
        }
        /*? if >26.3-* {*/else if (SharedConstants.DEBUG_HOTKEYS && event.shortcutKey() == 109) {
            minecraft.multiDrawIndirect = !minecraft.multiDrawIndirect;
            if (Config.messages.showDefault) {
                debugFeedbackEnabledStatus("MultiDrawIndirect: ", minecraft.multiDrawIndirect);
            }
        }/*?}*/
        else if (SharedConstants.DEBUG_HOTKEYS && event./*? if <26.3-* {*//*key() == 79*//*?} else {*/shortcutKey() == 111/*?}*/ && minecraft.player != null) {
            Visualizers.toggle("chunkSectionOctree");
            if (Config.messages.showDefault) {
                debugFeedbackEnabledStatus("Frustum culling Octree: ", Visualizers.visible("chunkSectionOctree"));
            }
        }
        else if (SharedConstants.DEBUG_HOTKEYS && event./*? if <26.3-* {*//*key() == 85*//*?} else {*/shortcutKey() == 117/*?}*/) {
            if (event.hasShiftDown()) {
                minecraft.gameRenderer./*? if <26.2-* {*//*getMainCamera*//*?} else {*/mainCamera/*?}*/().killFrustum();
                if (Config.messages.showDefault) {
                    debugFeedback("Killed frustum");
                }
            } else {
                minecraft.gameRenderer./*? if <26.2-* {*//*getMainCamera*//*?} else {*/mainCamera/*?}*/().captureFrustum();
                if (Config.messages.showDefault) {
                    debugFeedback("Captured frustum");
                }
            }
        }
        else if (SharedConstants.DEBUG_HOTKEYS && event./*? if <26.3-* {*//*key() == 86*//*?} else {*/shortcutKey() == 118/*?}*/ && minecraft.player != null) {
            Visualizers.toggle("chunkSectionVisibility");
            if (Config.messages.showDefault) {
                debugFeedbackEnabledStatus("SectionVisibility: ", Visualizers.visible("chunkSectionVisibility"));
            }
        }
        else if (SharedConstants.DEBUG_HOTKEYS && event./*? if <26.3-* {*//*key() == 87*//*?} else {*/shortcutKey() == 119/*?}*/) {
            /*? if >26.3-* {*/if (RenderSystem.isWireframeAvailable()) {/*?}*/
                minecraft.wireframe = !minecraft.wireframe;
                if (Config.messages.showDefault) {
                    debugFeedbackEnabledStatus("WireFrame: ", minecraft.wireframe);
                }
            /*? if >26.3-* {*/} else {
                debugFeedback("Unable to enable WireFrame");
            }/*?}*/
        }
        else if (SharedConstants.DEBUG_FEATURE_COUNT && event./*? if <26.3-* {*//*key() == 76*//*?} else {*/shortcutKey() == 108/*?}*/) {
            FeatureCountTracker.logCounts();
        }
        else if (SharedConstants.DEBUG_FEATURE_COUNT && event./*? if <26.3-* {*//*key() == 82*//*?} else {*/shortcutKey() == 114/*?}*/) {
            FeatureCountTracker.clearCounts();
        }
        else if (minecraft.options.keyDebugReloadChunk.matches(event)) {
            minecraft./*? if <26.2-* {*//*levelRenderer*//*?} else {*/levelExtractor/*?}*/.allChanged();
            if (Config.messages.showDefault) {
                debugFeedbackTranslated("debug.reload_chunks.message");
            }
        }
        else if (minecraft.options.keyDebugShowHitboxes.matches(event)) {
            Visualizers.toggle("hitboxes");
            if (Config.messages.showDefault) {
                debugFeedbackTranslated(Visualizers.visible("hitboxes") ? "debug.show_hitboxes.on" : "debug.show_hitboxes.off");
            }
        }
        else if (minecraft.options.keyDebugClearChat.matches(event)) {
            minecraft.gui./*? if >26.2-* {*/hud./*?}*/getChat().clearMessages(false);
        }
        else if (minecraft.options.keyDebugShowChunkBorders.matches(event)) {
            Visualizers.toggle("chunkBorders");
            if (Config.messages.showDefault) {
                debugFeedbackTranslated(Visualizers.visible("chunkBorders") ? "debug.chunk_boundaries.on" : "debug.chunk_boundaries.off");
            }
        }
        else if (minecraft.options.keyDebugShowAdvancedTooltips.matches(event)) {
            Visualizers.toggle("advancedTooltips");
            if (Config.messages.showDefault) {
                debugFeedbackTranslated(Visualizers.toggle("advancedTooltips") ? "debug.advanced_tooltips.on" : "debug.advanced_tooltips.off");
            }
        }
        else if (minecraft.options.keyDebugCopyRecreateCommand.matches(event)) {
            if (minecraft.player != null && !minecraft.showOnlyReducedInfo()) {
                copyRecreateCommand(minecraft.player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER), !event.hasShiftDown());
            }
        }
        else if (minecraft.options.keyDebugSpectate.matches(event) && minecraft.level != null && minecraft./*? if <26.2-* {*//*screen*//*?} else {*/gui.screen()/*?}*/ == null) {
            if (minecraft.canSwitchGameMode() && GameModeCommand.PERMISSION_CHECK.check(minecraft.player.permissions())) {
                if (minecraft.player.isSpectator()) {
                    minecraft.player.connection.send(new ServerboundChangeGameModePacket(MoreObjects.firstNonNull(minecraft.gameMode.getPreviousPlayerMode(), GameType.CREATIVE)));
                } else {
                    minecraft.player.connection.send(new ServerboundChangeGameModePacket(GameType.SPECTATOR));
                }
            } else {
                debugFeedbackTranslated("debug.creative_spectator.error");
            }
        }
        else if (minecraft.options.keyDebugSwitchGameMode.matches(event) && minecraft.level != null && minecraft./*? if <26.2-* {*//*screen*//*?} else {*/gui.screen()/*?}*/ == null) {
            if (minecraft.canSwitchGameMode() && GameModeCommand.PERMISSION_CHECK.check(minecraft.player.permissions())) {
                minecraft./*? if >26.2-* {*/gui./*?}*/setScreen(new GameModeSwitcherScreen());
            } else {
                debugFeedbackTranslated("debug.gamemodes.error");
            }
        }
        else if (minecraft.options.keyDebugDebugOptions.matches(event)) {
            if (minecraft./*? if <26.2-* {*//*screen*//*?} else {*/gui.screen()/*?}*/ instanceof ConfigScreen) {
                minecraft./*? if <26.2-* {*//*screen*//*?} else {*/gui.screen()/*?}*/.onClose();
            } else if (minecraft.canInterruptScreen()) {
                minecraft./*? if >26.2-* {*/gui./*?}*/setScreen(new ConfigScreen(minecraft./*? if <26.2-* {*//*screen*//*?} else {*/gui.screen()/*?}*/));
            }
        }
        /*? if >26.4-* {*/else if (minecraft.options.keyDebugEnvironmentAttributeOptions.matches(event) && minecraft.canUseRestrictedDebugFeatures() && !minecraft.showOnlyReducedInfo()) {
            if (minecraft.gui.screen() instanceof DebugEnvironmentAttributeOptionsScreen) {
                minecraft.gui.screen().onClose();
            } else if (minecraft.canInterruptScreen()) {
                minecraft.gui.setScreen(new DebugEnvironmentAttributeOptionsScreen(minecraft.gui.screen()));
            }
        }/*?}*/
        else if (minecraft.options.keyDebugFocusPause.matches(event)) {
            minecraft.options.pauseOnLostFocus = !minecraft.options.pauseOnLostFocus;
            minecraft.options.save();
            if (Config.messages.showDefault) {
                debugFeedbackTranslated(minecraft.options.pauseOnLostFocus ? "debug.pause_focus.on" : "debug.pause_focus.off");
            }
        }
        else if (minecraft.options.keyDebugDumpDynamicTextures.matches(event)) {
            Path gameDirectory = minecraft.gameDirectory.toPath().toAbsolutePath();
            Path debugTexturePath = TextureUtil.getDebugTexturePath(gameDirectory);
            /*? if <26.4-* {*//*minecraft.getTextureManager().dumpAllSheets(debugTexturePath);*//*?} else {*/
            minecraft.getTextureManager().dumpTextures(debugTexturePath);
            minecraft.getAtlasManager().dumpAllSprites(debugTexturePath);/*?}*/
            debugFeedbackComponent(Component.translatable("debug.dump_dynamic_textures", Component.literal(gameDirectory.relativize(debugTexturePath).toString()).withStyle(ChatFormatting.UNDERLINE).withStyle(style -> style.withClickEvent(new ClickEvent.OpenFile(debugTexturePath)))));
        }
        else if (minecraft.options.keyDebugReloadResourcePacks.matches(event)) {
            if (Config.messages.showDefault) {
                debugFeedbackTranslated("debug.reload_resourcepacks.message");
            }
            minecraft.reloadResourcePacks();
        }
        else if (minecraft.options.keyDebugProfiling.matches(event)) {
            if (minecraft.debugClientMetricsStart(this::debugFeedbackComponent)) {
                debugFeedbackComponent(Component.translatable("debug.profiling.start", 10, minecraft.options.keyDebugModifier.getTranslatedKeyMessage(), minecraft.options.keyDebugProfiling.getTranslatedKeyMessage()));
            }
        }
        else if (minecraft.options.keyDebugCopyLocation.matches(event) && minecraft.player != null && !minecraft.showOnlyReducedInfo()) {
            setClipboard(String.format(Locale.ROOT, "/execute in %s run tp @s %.2f %.2f %.2f %.2f %.2f", minecraft.player.level().dimension().identifier(), minecraft.player.getX(), minecraft.player.getY(), minecraft.player.getZ(), minecraft.player.getYRot(), minecraft.player.getXRot()));
            if (Config.messages.showDefault) {
                debugFeedbackTranslated("debug.copy_location.message");
            }
        }
        else if (minecraft.options.keyDebugDumpVersion.matches(event)) {
            if (Config.messages.showDefault) {
                debugFeedbackTranslated("debug.version.header");
            }
            VersionCommand.dumpVersion(/*? if <26.2-* {*//*this*//*?} else {*/minecraft/*?}*/::showDebugChat);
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
        else if (minecraft.options.keyDebugLightmapTexture.matches(event)) {}
        /*? if >26.3-* {*/else if (minecraft.options.keyDebugSwitchTranslucencyMode.matches(event)) {
            minecraft.options.improvedTransparency().set(!minecraft.options.improvedTransparency().get());
            minecraft.options.save();
            if (Config.messages.showDefault) {
                debugFeedbackTranslated(minecraft.options.improvedTransparency().get() ? "debug.improvedTransparency.on" : "debug.improvedTransparency.off");
            }
        }/*?}*/
        else {
            return;
        }
        ci.setReturnValue(true);
    }
}
