package customDebugScreen;

import frostyLib.widget.CycleButtonWidget;

import java.util.*;

public class Presets {
    public static final List<String> presets = new ArrayList<>();
    private static final Map<String, Runnable> appearances = new HashMap<>();
    private static final Map<String, Runnable> entries = new HashMap<>();
    private static final Map<String, Runnable> visualizers = new HashMap<>();

    public static void register(String preset, Runnable appearance, Runnable entries, Runnable visualizers) {
        presets.add(preset);
        appearances.put(preset, appearance);
        Presets.entries.put(preset, entries);
        Presets.visualizers.put(preset, visualizers);
    }
    public static void register(String preset, Runnable appearance, Runnable entries) {
        presets.add(preset);
        appearances.put(preset, appearance);
        Presets.entries.put(preset, entries);
        Presets.visualizers.put(preset, () -> {});
    }

    public static void applyAppearance(String preset) {
        appearances.get(preset).run();
    }
    public static void applyEntries(String preset) {
        entries.get(preset).run();
    }
    public static void applyVisualizers(String preset) {
        for (String visualizer : Visualizers.visualizers) {
            Visualizers.set(visualizer, Visualizers.Visibility.Off);
        }
        visualizers.get(preset).run();
    }
    public static void apply(String preset) {
        applyAppearance(preset);
        applyEntries(preset);
        applyVisualizers(preset);
    }

    static {
        register("default", () -> {
            Config.alignment = Config.Alignment.Grouped;
            Config.groupedBackgrounds = Config.GroupedBackgrounds.Grouped;
            Config.individualBackgrounds = Config.IndividualBackgrounds.Grouped;
            Config.coloredLines = CycleButtonWidget.Togglable.On;
            Config.redistribution = Config.Redistribution.WhenOverflowing;
            Config.titles = CycleButtonWidget.Togglable.On;
            Config.coloredBooleans = CycleButtonWidget.Togglable.Off;
        }, () -> {
            Config.left = new ArrayList<>(List.of(
                Templates.get("summary"),
                Templates.get("position"),
                Templates.get("help")
            ));
            Config.right = new ArrayList<>(List.of(
                Templates.get("impactors"),
                Templates.get("world"),
                Templates.get("lookingAtBlock"),
                Templates.get("lookingAtFluid"),
                Templates.get("lookingAtEntity")
            ));
        });

        register("newVanillaDefault", () -> {
            Config.alignment = Config.Alignment.Grouped;
            Config.groupedBackgrounds = Config.GroupedBackgrounds.Grouped;
            Config.individualBackgrounds = Config.IndividualBackgrounds.Individual;
            Config.coloredLines = CycleButtonWidget.Togglable.On;
            Config.redistribution = Config.Redistribution.WhenOverflowing;
            Config.titles = CycleButtonWidget.Togglable.On;
            Config.coloredBooleans = CycleButtonWidget.Togglable.On;
        }, () -> {
            Config.left = new ArrayList<>(List.of(
                Templates.get("vanillaFPS"),
                Templates.get("vanillaPosition"),
                new DebugGroup()
                    .named("Server", "{server.brand}[ @ {mspt#1}/{mspt.max#1} ms][ ({run-status.optional.long})]")
                    .named("Packets", "{packets.sent.avg.sec} tx, {packets.received.avg.sec} rx"),
                Templates.get("vanillaHelp")
            ));
            Config.right = new ArrayList<>(List.of(
                Templates.get("vanillaVersion"),
                Templates.get("vanillaMemory"),
                Templates.get("vanillaReducedPerformanceImpactors"),
                Templates.get("vanillaSystemSpecs")
            ));
        }, () -> Visualizers.set("3DCrosshair", Visualizers.Visibility.InOverlay));

        register("newVanillaPerformance", () -> {
            Config.alignment = Config.Alignment.Grouped;
            Config.groupedBackgrounds = Config.GroupedBackgrounds.Grouped;
            Config.individualBackgrounds = Config.IndividualBackgrounds.Individual;
            Config.coloredLines = CycleButtonWidget.Togglable.On;
            Config.redistribution = Config.Redistribution.WhenOverflowing;
            Config.titles = CycleButtonWidget.Togglable.On;
            Config.coloredBooleans = CycleButtonWidget.Togglable.On;
        }, () -> {
            Config.left = new ArrayList<>(List.of(
                Templates.get("vanillaFPS").pinned(true),
                new DebugGroup()
                    .named("GPU Utilization", "{gpu.usage.%#1}%")
                    .named("Server", "{server.brand}[ @ {mspt#1}/{mspt.max#1} ms][ ({run-status.optional.long})]")
                    .named("Packets", "{packets.sent.avg.sec} tx, {packets.received.avg.sec} rx"),
                Templates.get("vanillaHelp")
            ));
            Config.right = new ArrayList<>(List.of(
                Templates.get("vanillaMemory"),
                Templates.get("vanillaReducedPerformanceImpactors")
            ));
        });

        register("oldVanillaDefault", () -> {
            Config.alignment = Config.Alignment.Individual;
            Config.groupedBackgrounds = Config.GroupedBackgrounds.Grouped;
            Config.individualBackgrounds = Config.IndividualBackgrounds.Individual;
            Config.coloredLines = CycleButtonWidget.Togglable.Off;
            Config.redistribution = Config.Redistribution.Never;
            Config.titles = CycleButtonWidget.Togglable.Off;
            Config.coloredBooleans = CycleButtonWidget.Togglable.On;
        }, () -> {
            Config.left = new ArrayList<>(List.of(
                Templates.get("vanillaFPS"),
                Templates.get("vanillaPosition"),
                new DebugGroup()
                    .named("Server", "{server.brand}[ @ {mspt#1}/{mspt.max#1} ms][ ({run-status.optional.long})]")
                    .named("Packets", "{packets.sent.avg.sec} tx, {packets.received.avg.sec} rx"),
                Templates.get("vanillaHelp")
            ));
            Config.right = new ArrayList<>(List.of(
                Templates.get("vanillaVersion"),
                Templates.get("vanillaMemory"),
                Templates.get("vanillaReducedPerformanceImpactors"),
                Templates.get("vanillaSystemSpecs")
            ));
        }, () -> Visualizers.set("3DCrosshair", Visualizers.Visibility.InOverlay));

        register("oldVanillaPerformance", () -> {
            Config.alignment = Config.Alignment.Individual;
            Config.groupedBackgrounds = Config.GroupedBackgrounds.Grouped;
            Config.individualBackgrounds = Config.IndividualBackgrounds.Individual;
            Config.coloredLines = CycleButtonWidget.Togglable.Off;
            Config.redistribution = Config.Redistribution.Never;
            Config.titles = CycleButtonWidget.Togglable.Off;
            Config.coloredBooleans = CycleButtonWidget.Togglable.On;
        }, () -> {
            Config.left = new ArrayList<>(List.of(
                Templates.get("vanillaFPS").pinned(true),
                new DebugGroup()
                    .named("GPU Utilization", "{gpu.usage.%#1}%")
                    .named("Server", "{server.brand}[ @ {mspt#1}/{mspt.max#1} ms][ ({run-status.optional.long})]")
                    .named("Packets", "{packets.sent.avg.sec} tx, {packets.received.avg.sec} rx"),
                Templates.get("vanillaHelp")
            ));
            Config.right = new ArrayList<>(List.of(
                Templates.get("vanillaMemory"),
                Templates.get("vanillaReducedPerformanceImpactors")
            ));
        });
    }
}
