package customDebugScreen;

import frostyLib.widget.CycleButtonWidget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.*;

public class Visualizers {
    public static final List<String> visualizers = new ArrayList<>();
    private static final Map<String, List<String>> incompatibilities = new HashMap<>();
    private static final Map</*? if <26.4-* {*//*Identifier*//*?} else {*/ResourceKey<DebugScreenEntry>/*?}*/, String> fromKeys = new LinkedHashMap<>();
    private static final Map<String, /*? if <26.4-* {*//*Identifier*//*?} else {*/ResourceKey<DebugScreenEntry>/*?}*/> toKeys = new LinkedHashMap<>();

    public static void register(String visualizer, String... incompatibilities) {
        visualizers.add(visualizer);
        Visualizers.incompatibilities.putIfAbsent(visualizer, new ArrayList<>());
        for (String incompatibility : incompatibilities) {
            Visualizers.incompatibilities.putIfAbsent(incompatibility, new ArrayList<>());
            Visualizers.incompatibilities.get(visualizer).add(incompatibility);
            Visualizers.incompatibilities.get(incompatibility).add(visualizer);
        }
    }
    public static void register(String visualizer, /*? if <26.4-* {*//*Identifier*//*?} else {*/ResourceKey<DebugScreenEntry>/*?}*/ key, String... incompatibilities) {
        register(visualizer, incompatibilities);
        fromKeys.put(key, visualizer);
        toKeys.put(visualizer, key);
    }

    public static void set(String visualizer, Visibility visibility) {
        Config.visualizers.put(visualizer, visibility);
        if (visibility != Visibility.Off) {
            for (String incompatibility : incompatibilities.get(visualizer)) {
                Config.visualizers.put(incompatibility, Visibility.Off);
            }
        }
        if (Minecraft.getInstance().gui != null && Minecraft.getInstance().gui.screen() instanceof ConfigScreen screen) {
            screen.update();
        }
    }

    public static Visibility get(String visualizer) {
        return Config.visualizers.getOrDefault(visualizer, Visibility.Off);
    }

    public static boolean toggle(String visualizer) {
        set(visualizer, visible(visualizer) ? Visibility.Off : Minecraft.getInstance().debugEntries.isOverlayVisible() ? Visibility.InOverlay : Visibility.Always);
        return visible(visualizer);
    }

    public static boolean visible(String visualizer) {
        return get(visualizer) == Visibility.Always || get(visualizer) == Visibility.InOverlay && Minecraft.getInstance().debugEntries.isOverlayVisible();
    }

    public static String of(/*? if <26.4-* {*//*Identifier*//*?} else {*/ResourceKey<DebugScreenEntry>/*?}*/ key) {
        return fromKeys.get(key);
    }
    public static /*? if <26.4-* {*//*Identifier*//*?} else {*/ResourceKey<DebugScreenEntry>/*?}*/ key(String visualizer) {
        return toKeys.get(visualizer);
    }

    @CycleButtonWidget.Cyclable.TranslationPath("customDebugScreen.visualizerVisibility")
    public enum Visibility implements CycleButtonWidget.Cyclable {
        Off, InOverlay, Always
    }

    static {
        register("profiler");
        register("fps", "network");
        register("network", "fps");
        register("advancedTooltips");
        register("3DCrosshair", DebugScreenEntries.THREE_DIMENSIONAL_CROSSHAIR);
        register("hitboxes", DebugScreenEntries.ENTITY_HITBOXES);
        register("chunkBorders", DebugScreenEntries.CHUNK_BORDERS);
        register("chunkSectionOctree", DebugScreenEntries.CHUNK_SECTION_OCTREE);
        register("chunkSectionPaths", DebugScreenEntries.CHUNK_SECTION_PATHS);
        register("chunkSectionVisibility", DebugScreenEntries.CHUNK_SECTION_VISIBILITY);
        register("blockLightLevels", DebugScreenEntries.VISUALIZE_BLOCK_LIGHT_LEVELS);
        register("serverChunks", DebugScreenEntries.VISUALIZE_CHUNKS_ON_SERVER);
        register("collisionBoxes", DebugScreenEntries.VISUALIZE_COLLISION_BOXES);
        register("entitySupportingBlocks", DebugScreenEntries.VISUALIZE_ENTITY_SUPPORTING_BLOCKS);
        register("heightmap", DebugScreenEntries.VISUALIZE_HEIGHTMAP);
        register("skyLightLevels", DebugScreenEntries.VISUALIZE_SKY_LIGHT_LEVELS);
        register("skyLightSections", DebugScreenEntries.VISUALIZE_SKY_LIGHT_SECTIONS);
        register("solidFaces", DebugScreenEntries.VISUALIZE_SOLID_FACES);
        register("waterLevels", DebugScreenEntries.VISUALIZE_WATER_LEVELS);
    }
}
