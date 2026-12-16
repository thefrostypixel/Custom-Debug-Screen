package customDebugScreen;

import java.util.*;

public class Templates {
    public static final List<String> templates = new ArrayList<>();
    private static final Map<String, DebugGroup> groups = new HashMap<>();

    public static void register(String template, DebugGroup group) {
        templates.add(template);
        groups.put(template, group);
    }

    public static DebugGroup get(String template) {
        return groups.get(template).clone();
    }

    static {
        register("summary", new DebugGroup()
            .plain("{client.brand.cap} {client.version}")
            .named("FPS", "{fps}[/{fps.max.optional}]")
            .named("TPS", "[{tps}][≈{tps.estimate}][/{tps.max.optional}][ ({mspt.optional} ms/t)][ (≈{mspt.estimate.optional} ms/t)][ ({run-status.optional})]")
        );
        register("impactors", new DebugGroup("Impactors")
            .named("Entities", "{rendering.entities.rendered}/{rendering.entities.total}")
            .named("Particles", "{particles.total}")
        );
        register("position", new DebugGroup("Position")
            .named("Coordinates", "{x#3} {y#3} {z#3}")
            .named("Nether", "{nether.x} {nether.y} {nether.z}")
            .named("Overworld", "{overworld.x} {overworld.y} {overworld.z}")
            .named("Facing", "{facing.cardinal.cap} ({facing.axis}) {facing.yaw#2} {facing.pitch#2}")
            .named("Velocity", "{speed.total.sec#3} blocks/sec")
            .named("Speed", "{speed.horizontal.sec#3} blocks/sec")
            .named("Biome", "{biome.no-mc}")
            .named("Dimension", "{dimension.no-mc}")
        );
        register("world", new DebugGroup("World")
            .named("Day", "{day}")
            .named("Time", "{time} ({time.24h})")
            .named("Light", "{light} ({light.sky} sky, {light.block} block)")
        );
        register("lookingAtBlock", new DebugGroup("Looking at block")
            .named("Coordinates", "{target.block.x} {target.block.y} {target.block.z}")
            .named("Type", "{target.block.type.no-mc}")
            .generator(new DebugGroup.Entry.Generator("targetBlockState"))
        );
        register("lookingAtBlockWithTags", new DebugGroup("Looking at block")
            .named("Coordinates", "{target.block.x} {target.block.y} {target.block.z}")
            .named("Type", "{target.block.type.no-mc}")
            .generator(new DebugGroup.Entry.Generator("targetBlockState"))
            .plain("{target.block.tags.no-mc}")
        );
        register("lookingAtFluid", new DebugGroup("Looking at fluid")
            .named("Coordinates", "{target.fluid.x} {target.fluid.y} {target.fluid.z}")
            .named("Type", "{target.fluid.type.no-mc}")
            .generator(new DebugGroup.Entry.Generator("targetFluidState"))
            .plain("{target.fluid.tags.no-mc}")
        );
        register("lookingAtFluidWithTags", new DebugGroup("Looking at fluid")
            .named("Coordinates", "{target.fluid.x} {target.fluid.y} {target.fluid.z}")
            .named("Type", "{target.fluid.type.no-mc}")
            .generator(new DebugGroup.Entry.Generator("targetFluidState"))
        );
        register("lookingAtEntity", new DebugGroup("Looking at entity")
            .named("Coordinates", "{target.entity.x#2}, {target.entity.y#2}, {target.entity.z#2}")
            .named("Type", "{target.entity.type.no-mc}")
        );
        register("lookingAtEntityWithTags", new DebugGroup("Looking at entity")
            .named("Coordinates", "{target.entity.x#2}, {target.entity.y#2}, {target.entity.z#2}")
            .named("Type", "{target.entity.type.no-mc}")
            .plain("{target.entity.tags.no-mc}")
        );
        register("help", new DebugGroup("Help")
            .named("Profiler", "\\[{key.debug}+{key.debug.profiler}\\] {visibility.profiler}")
            .named("Advanced tooltips", "\\[{key.debug}+{key.debug.advanced-tooltips}\\] {visibility.advanced-tooltips}")
            .named("Hitboxes", "\\[{key.debug}+{key.debug.hitboxes}\\] {visibility.hitboxes}")
            .named("Chunk borders", "\\[{key.debug}+{key.debug.chunk-borders}\\] {visibility.chunk-borders}")
            .named("Edit", "\\[{key.debug}+{key.debug.config}\\]")
        );

        register("vanillaFPS", new DebugGroup()
            .plain("{fps} fps T: {fps.settings-max.named} ({rendering.presentation-mode}) @{fps.screen}Hz")
        );
        register("vanillaPosition", new DebugGroup("Position", 0xFFFFFFFF)
            .named("Biome", "{biome}")
            .named("XYZ", "{x#3} / {y#5} / {z#3}")
            .named("Block", "{x_0} {y_0} {z_0}")
            .named("Chunk", "{chunk.x} {chunk.y} {chunk.z} \\[{chunk-in-file.x} {chunk-in-file.z} in {chunk-file}\\]")
            .named("Facing", "{facing.cardinal.cap} (towards {facing.axis.named}) ({facing.yaw.acc#1} / {facing.pitch#1})")
            .named("Dimension", "{dimension}")
            .named("Section-Relative", "{in-chunk.x_0} {in-chunk.y_0} {in-chunk.z_0}")
            .named("Speed", "{speed.total#3} blocks/tick")
        );
        register("vanillaVersion", new DebugGroup()
            .plain("Minecraft {client.version} ({client.version.id}/{client.brand})")
        );
        register("vanillaChunkGeneration", new DebugGroup("Chunk Generation", 0xFFB0FCB1)
            .generator(new DebugGroup.Entry.Generator("chunkGen"))
        );
        register("vanillaChunkLoadStatus", new DebugGroup("Chunk Load Status", 0xFFB8FCB9)
            .renderer(new DebugGroup.Entry.Renderer("chunkLoadStatus"))
        );
        register("vanillaChunkRendering", new DebugGroup("Chunk Rendering", 0xFFE6B2A3)
            .named("Chunk Sections", "{rendering.chunks.rendered} / {rendering.chunks.total}")
            .named("Culling", "{rendering.culling.optional.cap}")
            .named("View Distance", "{rendering.distance}")
            .named("Queued", "{rendering.chunks.queued}")
            .named("Avail Buffers", "{rendering.buffers.available}")
            .renderer(new DebugGroup.Entry.Renderer("chunkRendering"))
        );
        register("vanillaReducedPerformanceImpactors", new DebugGroup("Performance Impactors", 0xFF75FC4C)
            .named("OIT", "{graphics.improved-transparency.cap}")
            .named("Clouds", "{graphics.clouds.cap}")
            .named("Biome Blend", "{graphics.biome-blending.radius}")
            .named("Filtering", "{graphics.texture-filtering.cap}")
            /*? if >26.3-* {*/.named("Multi-draw", "{graphics.multi-draw.cap}")/*?}*/
        );
        register("vanillaPerformanceImpactors", new DebugGroup("Performance Impactors", 0xFF75FC4C)
            .named("Client Chunks", "{client.chunks.loaded} loaded ({client.chunks.max} max)")
            .named("Client Entities", "{client.entities.loaded} in {client.sections.containing-entities} sections ({client.entity-chunks.ticking} ticking chunks)")
            .named("Server Chunks", "{server.chunks.loaded} loaded")
            .named("Server Entities", "{server.entities.known},{server.entities.loaded},{server.sections.containing-entities},{server.entity-chunks.loaded},{server.entity-chunks.ticking},{server.entity-chunks.loading},{server.entity-chunks.unloading}")
            .named("Particles", "[SQ {particles.single-quad.optional} ][IP {particles.item-pickup.optional} ][EG {particles.elder-guardian.optional} ][NR {particles.no-render.optional} ][T {particles.total}]")
            .named("OIT", "{graphics.improved-transparency.cap}")
            .named("Clouds", "{graphics.clouds.cap}")
            .named("Biome Blend", "{graphics.biome-blending.radius}")
            .named("Filtering", "{graphics.texture-filtering.cap}")
            /*? if >26.3-* {*/.named("Multi-draw", "{graphics.multi-draw.cap}")/*?}*/
        );
        register("vanillaMisc", new DebugGroup()
            .named("Day", "{day}")
            .named("Entities", "{rendering.entities.rendered} / {rendering.entities.total}")
            .named("Simulation Distance", "{simulation.distance}")
            .named("GPU Utilization", "{gpu.usage.%#1}%")
            .named("Light", "{light} ({light.sky} sky, {light.block} block)")
            .named("Local Difficulty", "{local-difficulty#2} // {local-difficulty.special-multiplier#2}")
            /*? if >26.3-* {*/.named("Post Effects", "{graphics.post-effects}")/*?}*/
            .named("Sound Cache", "{sounds.buffers} buffers, {sounds.buffers.mib^0} MiB")
            .named("Sounds", "{sounds.channels.static.used}/{sounds.channels.static.max} static + {sounds.channels.streaming.used}/{sounds.channels.streaming.max} streaming")
            .named("Mood", "{mood.%#2}%")
            .named("Server", "{server.brand}[ @ {mspt#1}/{mspt.max#1} ms][ ({run-status.optional.long})]")
            .named("Packets", "{packets.sent.avg.sec} tx, {packets.received.avg.sec} rx")
        );
        register("vanillaDetailedMemory", new DebugGroup("Memory", 0xFFF1A039)
            .named("Heap", "i={memory.heap.initial.mib}MiB u={memory.heap.used.mib}MiB c={memory.heap.committed.mib}MiB m={memory.heap.max.mib}MiB")
            .named("Non-heap", "i={memory.non-heap.initial.mib}MiB u={memory.non-heap.used.mib}MiB c={memory.non-heap.committed.mib}MiB m={memory.non-heap.max.mib}MiB")
        );
        register("vanillaEntitySpawnCounts", new DebugGroup("Entity Spawn Counts", 0xFFEB544D)
            .named("Chunks", "{entity-spawns.chunks}")
            .named("Monsters", "{entity-spawns.category.monster}")
            .named("Creatures", "{entity-spawns.category.creature}")
            .named("Ambients", "{entity-spawns.category.ambient}")
            .named("Axolotls", "{entity-spawns.category.axolotl}")
            .named("UG Water Creatures", "{entity-spawns.category.underground-water-creature}")
            .named("Water Creatures", "{entity-spawns.category.water-creature}")
            .named("Water Ambients", "{entity-spawns.category.water-ambient}")
            .named("Misc", "{entity-spawns.category.misc}")
        );
        register("vanillaHeightmap", new DebugGroup("Heightmap", 0xFF4CA7F8)
            .named("(WG) Surface", "[{height.worldgen-surface}][{height.worldgen-surface.diff.client} (client); {height.worldgen-surface.diff.server} (server)]")
            .named("Surface", "[{height.surface}][{height.surface.diff.client} (client); {height.surface.diff.server} (server)]")
            .named("(WG) Ocean Floor", "[{height.worldgen-ocean-floor}][{height.worldgen-ocean-floor.diff.client} (client); {height.worldgen-ocean-floor.diff.server} (server)]")
            .named("Ocean Floor", "[{height.ocean-floor}][{height.ocean-floor.diff.client} (client); {height.ocean-floor.diff.server} (server)]")
            .named("Motion", "[{height.motion-blocking}][{height.motion-blocking.diff.client} (client); {height.motion-blocking.diff.server} (server)]")
            .named("Motion (w/o Leaves)", "[{height.motion-blocking-non-leaves}][{height.motion-blocking-non-leaves.diff.client} (client); {height.motion-blocking-non-leaves.diff.server} (server)]")
        );
        register("vanillaLightmap", new DebugGroup("Light", 0xFFFFFF54)
            .renderer(new DebugGroup.Entry.Renderer("lightmap"))
        );
        register("vanillaMemory", new DebugGroup("Memory", 0xFFF1A039)
            .named("Used", "{memory.heap.used.%.max}% {memory.heap.used.mib}/{memory.heap.max.mib}MiB")
            .named("Alloc Rate", "{memory.heap.allocation-rate.mib.sec}MiB/s")
            .named("Allocated", "{memory.heap.committed.%.max}% {memory.heap.committed.mib}MiB")
        );
        register("vanillaSystemSpecs", new DebugGroup("System Specs", 0xFFEA3323)
            .named("Java", "{java.version}")
            .named("CPU", "{cpu.threads}x {cpu.name}")
            .named("Display", "{window.width}x{window.height} ({gpu.vendor.caps})")
            .named("Window", "{window.width.points}x{window.height.points} ({screen.density#2}x pixel density)")
            /*? if >26.4-* {*/.named("DXGI", "{rendering.dxgi.cap}")/*?}*/
            /*? if <26.2-* {*//*.plain("{rendering.backend}")*//*?} else {*/.plain("{gpu.name}[ ({gpu.type.short})]")
            .plain("{rendering.backend} {rendering.driver}")/*?}*/
        );
        register("vanillaLookingAtBlock", new DebugGroup("Looking At Block", 0xFFBB27F6)
            .named("Coordinates", "{target.block.x}, {target.block.y}, {target.block.z}")
            .named("Type", "{target.block.type}")
            .generator(new DebugGroup.Entry.Generator("targetBlockState"))
            .plain("{target.block.tags}")
        );
        register("vanillaLookingAtFluid", new DebugGroup("Looking At Fluid", 0xFFF7CE46)
            .named("Coordinates", "{target.fluid.x}, {target.fluid.y}, {target.fluid.z}")
            .named("Type", "{target.fluid.type}")
            .generator(new DebugGroup.Entry.Generator("targetFluidState"))
            .plain("{target.fluid.tags}")
        );
        register("vanillaLookingAtEntity", new DebugGroup("Looking At Entity", 0xFF75FCCF)
            .named("Coordinates", "{target.entity.x#2}, {target.entity.y#2}, {target.entity.z#2}")
            .named("Type", "{target.entity.type}")
            .plain("{target.entity.tags}")
        );
        register("vanillaHelp", new DebugGroup("Help")
            .plain("Debug charts: \\[{key.debug}+{key.debug.profiler}\\] Profiler {visibility.profiler}; \\[{key.debug}+{key.debug.fps}\\] fps {visibility.fps};")
            .plain("\\[{key.debug}+{key.debug.network}\\] Bandwidth + Ping {visibility.network}")
            .plain("To edit: press \\[{key.debug}+{key.debug.config}\\]")
        );
    }
}
