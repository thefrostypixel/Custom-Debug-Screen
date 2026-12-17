package customDebugScreen;

import com.mojang.blaze3d.platform.VideoMode;
import com.mojang.blaze3d.systems.*;
/*? if >26.3-* {*/import com.mojang.renderpearl.api.device.DeviceInfo;
import com.mojang.renderpearl.api.device.DeviceType;
import com.mojang.renderpearl.api.device.GpuSurface;/*?}*/
import frostyLib.util.Keybind;
import net.minecraft.SharedConstants;
import net.minecraft.client.*;
import net.minecraft.client.gui.components.debug.DebugEntryMemory;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
/*? if >26.3-* {*/import net.minecraft.resources.Identifier;/*?}*/
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.PackType;
import net.minecraft.util.Mth;
/*? if >26.3-* {*/import net.minecraft.util.Util;/*?}*/
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.Zone;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.timeline.Timeline;
import net.minecraft.world.timeline.Timelines;
import oshi.hardware.CentralProcessor;
import oshi./*? if <26.4-* {*//*SystemInfo*//*?} else {*/spi.SystemInfoFactory/*?}*/;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryUsage;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
/*? if >26.3-* {*/import java.util.stream.Collectors;/*?}*/

public class Variables {
    public static Minecraft minecraft;
    public static Entity entity;
    public static BlockPos blockPos;
    public static Direction facing;
    public static Vec3 vel;

    public static Level level;
    public static ServerLevel serverLevel;

    public static ChunkPos chunkPos;
    public static LevelChunk clientChunk;
    public static CompletableFuture<LevelChunk> serverChunkFuture;
    public static LevelChunk serverChunk;

    public static long last20Ticks = 0;
    public static long secondToLast20Ticks = 0;

    public static final List<Integer> serverEntities = new ArrayList<>();

    public static int particlesSingleQuad;
    public static int particlesItemPickup;
    public static int particlesElderGuardian;
    public static int particlesNoRender;
    public static int particlesTotal;
    public static String particlesDisplayed;

    public static Timeline timeline;
    public static long time;

    public static DifficultyInstance difficultyInstance;

    public static SoundBufferLibrary.DebugOutput.Counter soundCacheCounter;

    public static final MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
    public static MemoryUsage heap;
    public static MemoryUsage nonHeap;
    public static final DebugEntryMemory.AllocationRateCalculator allocationRateCalculator = new DebugEntryMemory.AllocationRateCalculator();

    public static CentralProcessor cpu;
    public static /*? if <26.2-* {*//*GpuDevice*//*?} else {*/ DeviceInfo/*?}*/ gpu;

    public static BlockHitResult targetBlock;
    public static BlockState targetBlockState;

    public static BlockHitResult targetFluid;
    public static FluidState targetFluidState;

    public static void prepare() {
        minecraft = Minecraft.getInstance();
        entity = minecraft.getCameraEntity();
        blockPos = entity == null ? null : entity.blockPosition();
        facing = entity == null ? null : entity.getDirection();
        vel = entity == null ? null : entity.getKnownSpeed();

        try (Zone zone = Profiler.get().zone("world")) {
            level = minecraft.level == null ? null : Objects.requireNonNullElse(minecraft.getSingleplayerServer() == null ? null : minecraft.getSingleplayerServer().getLevel(minecraft.level.dimension()), minecraft.level);
            serverLevel = level instanceof ServerLevel ? (ServerLevel) level : null;
            ChunkPos newChunkPos = entity == null || minecraft.level == null ? null : ChunkPos.containing(blockPos);
            if (!Objects.equals(chunkPos, newChunkPos)) {
                chunkPos = newChunkPos;
                clientChunk = null;
                serverChunkFuture = null;
                serverChunk = null;
            }
            if (clientChunk == null && chunkPos != null) {
                clientChunk = minecraft.level.getChunk(chunkPos.x(), chunkPos.z());
            }
            if (serverChunkFuture == null && chunkPos != null && serverLevel != null) {
                serverChunkFuture = serverLevel.getChunkSource().getChunkFuture(chunkPos.x(), chunkPos.z(), ChunkStatus.FULL, false).thenApply(chunkResult -> (LevelChunk) chunkResult.orElse(null));
            }
            serverChunk = serverChunkFuture == null ? null : serverChunkFuture.getNow(null);
        }

        try (Zone zone = Profiler.get().zone("entities")) {
            serverEntities.clear();
            if (serverLevel != null) {
                for (String string : serverLevel.entityManager.gatherStats().split(",")) {
                    try {
                        serverEntities.add(Integer.parseInt(string));
                    } catch (Throwable error) {
                        serverEntities.add(null);
                    }
                }
            }
        }

        try (Zone zone = Profiler.get().zone("particles")) {
            particlesSingleQuad = 0;
            particlesItemPickup = 0;
            particlesElderGuardian = 0;
            particlesNoRender = 0;
            for (Map.Entry<ParticleRenderType, ParticleGroup<?>> particleType : minecraft.particleEngine.particles.entrySet()) {
                if (particleType.getKey() == ParticleRenderType.SINGLE_QUADS) {
                    particlesSingleQuad = particleType.getValue().size();
                } else if (particleType.getKey() == ParticleRenderType.ITEM_PICKUP) {
                    particlesItemPickup = particleType.getValue().size();
                } else if (particleType.getKey() == ParticleRenderType.ELDER_GUARDIANS) {
                    particlesElderGuardian = particleType.getValue().size();
                } else {
                    particlesNoRender = particleType.getValue().size();
                }
            }
            particlesTotal = particlesSingleQuad + particlesItemPickup + particlesElderGuardian + particlesNoRender;
        }

        try (Zone zone = Profiler.get().zone("misc")) {
            Optional<Holder.Reference<Timeline>> optionalTimeline = level == null ? null : level.registryAccess().get(Timelines.OVERWORLD_DAY);
            timeline = optionalTimeline == null || optionalTimeline.isEmpty() ? null : optionalTimeline.orElse(null).value();
            time = timeline == null ? 0 : (timeline.getCurrentTicks(level.clockManager()) + 6000) % 24000;

            difficultyInstance = entity == null || serverChunk == null || serverLevel == null || !serverLevel.isInsideBuildHeight(blockPos.getY()) ? null : new DifficultyInstance(serverLevel.getDifficulty(), serverLevel.getOverworldClockTime(), serverChunk.getInhabitedTime(), serverLevel.getMoonBrightness(blockPos));

            minecraft.getSoundManager().getSoundCacheDebugStats(soundCacheCounter = new SoundBufferLibrary.DebugOutput.Counter());
        }

        try (Zone zone = Profiler.get().zone("hardware")) {
            heap = memoryBean.getHeapMemoryUsage();
            nonHeap = memoryBean.getNonHeapMemoryUsage();

            if (cpu == null) {
                cpu = /*? if <26.4-* {*//*new SystemInfo()*//*?} else {*/SystemInfoFactory.create()/*?}*/.getHardware().getProcessor();
            }
            if (gpu == null) {
                gpu = RenderSystem.getDevice()/*? if >26.2-* {*/.getDeviceInfo()/*?}*/;
            }
        }

        try (Zone zone = Profiler.get().zone("target")) {
            targetBlock = entity == null || !(entity.pick(20, 0, false) instanceof BlockHitResult blockHit) ? null : blockHit;
            targetBlockState = targetBlock == null ? null : minecraft.level.getBlockState(targetBlock.getBlockPos());
            if (targetBlockState == null || targetBlockState.isAir()) {
                targetBlock = null;
                targetBlockState = null;
            }

            targetFluid = entity == null || !(entity.pick(20, 0, true) instanceof BlockHitResult blockHit) ? null : blockHit;
            targetFluidState = targetFluid == null ? null : minecraft.level.getFluidState(targetFluid.getBlockPos());
            if (targetFluidState != null && targetFluidState.isEmpty()) {
                targetFluid = null;
                targetFluidState = null;
            }
        }
    }

    private static String cap(String text) {
        return text.isEmpty() ? text : Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }

    public static final List<String> variables = new ArrayList<>();
    private static final Map<String, BiFunction<Integer, String, ColoredText>> wrappers = new HashMap<>();
    private static final Map<String, Supplier<?>> suppliers = new HashMap<>();

    public static void register(String variable, BiFunction<Integer, String, ColoredText> wrapper, Supplier<?> supplier) {
        variables.add(variable);
        wrappers.put(variable, wrapper);
        suppliers.put(variable, supplier);
    }
    public static void register(String variable, Supplier<?> supplier) {
        register(variable, ColoredText::bright, supplier);
    }

    public static ColoredText resolve(String key, Function<Number, String> numberFormatter, int color) {
        try (Zone zone = Profiler.get().zone("resolve")) {
            try (Zone zone2 = Profiler.get().zone(key)) {
                Object obj = suppliers.get(key).get();
                return obj == null ? null : wrappers.get(key).apply(color, obj instanceof String string ? string : numberFormatter.apply((Number) obj));
            }
        } catch (Throwable error) {}
        return ColoredText.error("{" + key + "}");
    }

    static {
        register("x", () -> entity == null ? null : entity.getX());
        register("y", () -> entity == null ? null : entity.getY());
        register("z", () -> entity == null ? null : entity.getZ());

        register("nether.x", () -> entity == null || minecraft.level == null || minecraft.level.dimension() != Level.OVERWORLD ? null : .125 * entity.getX());
        register("nether.y", () -> entity == null || minecraft.level == null || minecraft.level.dimension() != Level.OVERWORLD ? null : .125 * entity.getY());
        register("nether.z", () -> entity == null || minecraft.level == null || minecraft.level.dimension() != Level.OVERWORLD ? null : .125 * entity.getZ());

        register("overworld.x", () -> entity == null || minecraft.level == null || minecraft.level.dimension() != Level.NETHER ? null : 8 * entity.getX());
        register("overworld.y", () -> entity == null || minecraft.level == null || minecraft.level.dimension() != Level.NETHER ? null : 8 * entity.getY());
        register("overworld.z", () -> entity == null || minecraft.level == null || minecraft.level.dimension() != Level.NETHER ? null : 8 * entity.getZ());

        register("in-chunk.x", () -> entity == null ? null : entity.getX() - (entity.getBlockX() >> 4 << 4));
        register("in-chunk.y", () -> entity == null ? null : entity.getY() - (entity.getBlockY() >> 4 << 4));
        register("in-chunk.z", () -> entity == null ? null : entity.getZ() - (entity.getBlockZ() >> 4 << 4));

        register("facing.yaw", () -> entity == null ? null : Mth.wrapDegrees(entity.getYRot()));
        register("facing.yaw.360", () -> entity == null ? null : (entity.getYRot() % 360 + 360) % 360);
        register("facing.yaw.acc", () -> entity == null ? null : entity.getYRot());
        register("facing.pitch", () -> entity == null ? null : entity.getXRot());

        register("vel.x", () -> entity == null ? null : vel.x);
        register("vel.x.sec", () -> entity == null ? null : 20 * vel.x);
        register("vel.y", () -> entity == null ? null : vel.y);
        register("vel.y.sec", () -> entity == null ? null : 20 * vel.y);
        register("vel.z", () -> entity == null ? null : vel.z);
        register("vel.z.sec", () -> entity == null ? null : 20 * vel.z);

        register("speed.horizontal", () -> entity == null ? null : Math.sqrt(vel.x * vel.x + vel.z * vel.z));
        register("speed.horizontal.sec", () -> entity == null ? null : 20 * Math.sqrt(vel.x * vel.x + vel.z * vel.z));
        register("speed.total", () -> entity == null ? null : vel.length());
        register("speed.total.sec", () -> entity == null ? null : 20 * vel.length());

        register("chunk.x", () -> entity == null ? null : entity.getBlockX() >> 4);
        register("chunk.y", () -> entity == null ? null : entity.getBlockY() >> 4);
        register("chunk.z", () -> entity == null ? null : entity.getBlockZ() >> 4);
        register("chunk-in-file.x", () -> entity == null ? null : String.valueOf(entity.getBlockX() >> 4 & 31));
        register("chunk-in-file.z", () -> entity == null ? null : String.valueOf(entity.getBlockZ() >> 4 & 31));
        register("chunk-file", () -> entity == null ? null : "r." + (entity.getBlockX() >> 9) + "." + (entity.getBlockZ() >> 9) + ".mca");

        register("facing.cardinal", () -> entity == null ? null : facing.getName());
        register("facing.cardinal.cap", () -> entity == null ? null : cap(facing.getName()));
        register("facing.axis", () -> entity == null ? null : facing == Direction.NORTH ? "-Z" : facing == Direction.SOUTH ? "+Z" : facing == Direction.WEST ? "-X" : "+X");
        register("facing.axis.named", () -> entity == null ? null : facing == Direction.NORTH ? "negative Z" : facing == Direction.SOUTH ? "positive Z" : facing == Direction.WEST ? "negative X" : "positive X");
        register("facing.axis.named.cap", () -> entity == null ? null : facing == Direction.NORTH ? "Negative Z" : facing == Direction.SOUTH ? "Positive Z" : facing == Direction.WEST ? "Negative X" : "Positive X");

        register("biome", () -> entity == null || minecraft.level == null || !minecraft.level.isInsideBuildHeight(entity.blockPosition().getY()) ? null : minecraft.level.getBiome(entity.blockPosition()).unwrap().map(resourceKey -> resourceKey.identifier().toString(), biome -> "[unregistered " + biome + "]"));
        register("biome.no-mc", () -> entity == null || minecraft.level == null || !minecraft.level.isInsideBuildHeight(entity.blockPosition().getY()) ? null : minecraft.level.getBiome(entity.blockPosition()).unwrap().map(resourceKey -> "minecraft".equals(resourceKey.identifier().getNamespace()) ? resourceKey.identifier().getPath() : resourceKey.identifier().toString(), biome -> "[unregistered " + biome + "]"));
        register("biome.no-ns", () -> entity == null || minecraft.level == null || !minecraft.level.isInsideBuildHeight(entity.blockPosition().getY()) ? null : minecraft.level.getBiome(entity.blockPosition()).unwrap().map(resourceKey -> resourceKey.identifier().getPath(), biome -> "[unregistered " + biome + "]"));

        register("dimension", () -> entity == null || minecraft.level == null ? null : minecraft.level.dimension().identifier().toString());
        register("dimension.no-mc", () -> entity == null || minecraft.level == null ? null : "minecraft".equals(minecraft.level.dimension().identifier().getNamespace()) ? minecraft.level.dimension().identifier().getPath() : minecraft.level.dimension().identifier().toString());
        register("dimension.no-ns", () -> entity == null || minecraft.level == null ? null : minecraft.level.dimension().identifier().getPath());

        register("health", () -> minecraft.player == null ? null : minecraft.player.getHealth());
        register("health.hearts", () -> minecraft.player == null ? null : .5 * minecraft.player.getHealth());
        register("health.max", () -> minecraft.player == null ? null : minecraft.player.getMaxHealth());
        register("health.max.hearts", () -> minecraft.player == null ? null : .5 * minecraft.player.getMaxHealth());
        register("health.absorption", () -> minecraft.player == null ? null : minecraft.player.getAbsorptionAmount());
        register("health.absorption.hearts", () -> minecraft.player == null ? null : .5 * minecraft.player.getAbsorptionAmount());
        register("health.%", () -> minecraft.player == null ? null : 100 * minecraft.player.getHealth() / minecraft.player.getMaxHealth());

        register("food", () -> minecraft.player == null ? null : minecraft.player.getFoodData().getFoodLevel());
        register("food.bars", () -> minecraft.player == null ? null : .5 * minecraft.player.getFoodData().getFoodLevel());
        register("food.%", () -> minecraft.player == null ? null : 5 * minecraft.player.getFoodData().getFoodLevel());
        register("saturation", () -> minecraft.player == null ? null : minecraft.player.getFoodData().getSaturationLevel());
        register("saturation.bars", () -> minecraft.player == null ? null : .5 * minecraft.player.getFoodData().getSaturationLevel());
        register("saturation.%", () -> minecraft.player == null ? null : 5 * minecraft.player.getFoodData().getSaturationLevel());
        register("nourishment.%", () -> minecraft.player == null ? null : 2.5 * (minecraft.player.getFoodData().getFoodLevel() + minecraft.player.getFoodData().getSaturationLevel()));

        register("air", () -> minecraft.player == null ? null : minecraft.player.getAirSupply());
        register("air.bubbles", () -> minecraft.player == null ? null : .5 * minecraft.player.getAirSupply());
        register("air.max", () -> minecraft.player == null ? null : minecraft.player.getMaxAirSupply());
        register("air.max.bubbles", () -> minecraft.player == null ? null : .5 * minecraft.player.getMaxAirSupply());
        register("air.%", () -> minecraft.player == null ? null : 100D * minecraft.player.getAirSupply() / minecraft.player.getMaxAirSupply());

        register("armor", () -> minecraft.player == null ? null : minecraft.player.getArmorValue());
        register("armor.bars", () -> minecraft.player == null ? null : .5 * minecraft.player.getArmorValue());
        register("armor.%", () -> minecraft.player == null ? null : 5 * minecraft.player.getArmorValue());

        register("xp.levels", () -> minecraft.player == null ? null : minecraft.player.experienceLevel);
        register("xp.levels.partial", () -> minecraft.player == null ? null : minecraft.player.experienceLevel + minecraft.player.experienceProgress);
        register("xp.points", () -> minecraft.player == null ? null : Math.round(minecraft.player.experienceProgress * minecraft.player.getXpNeededForNextLevel()));
        register("xp.points.next", () -> minecraft.player == null ? null : Math.round((1 - minecraft.player.experienceProgress) * minecraft.player.getXpNeededForNextLevel()));
        register("xp.points.next", () -> minecraft.player == null ? null : minecraft.player.getXpNeededForNextLevel());
        register("xp.points.total", () -> minecraft.player == null ? null : minecraft.player.totalExperience);
        register("xp.points.%", () -> minecraft.player == null ? null : 100 * minecraft.player.experienceProgress);

        register("mood.%", () -> minecraft.player == null ? null : 100 * minecraft.player.getCurrentMood());

        register("day", () -> timeline == null ? null : timeline.getPeriodCount(level.clockManager()));
        register("time", () -> timeline == null ? null : (int) timeline.getCurrentTicks(level.clockManager()));
        register("time.24h", () -> timeline == null ? null : String.format("%02d:%02d", time / 1000, 60 * (time % 1000) / 1000));
        register("time.12h", () -> timeline == null ? null : String.format("%02d:%02d %s", time / 1000 % 12, 60 * (time % 1000) / 1000, time < 12000 ? "am" : "pm"));

        register("weather", () -> minecraft.level == null ? null : minecraft.level.isThundering() ? "thunder" : minecraft.level.isRaining() ? "rain" : "clear");
        register("weather.cap", () -> minecraft.level == null ? null : minecraft.level.isThundering() ? "Thunder" : minecraft.level.isRaining() ? "Rain" : "Clear");
        register("weather.optional", () -> minecraft.level == null ? null : minecraft.level.isThundering() ? "thunder" : minecraft.level.isRaining() ? "rain" : null);
        register("weather.optional.cap", () -> minecraft.level == null ? null : minecraft.level.isThundering() ? "Thunder" : minecraft.level.isRaining() ? "Rain" : null);

        register("light", () -> minecraft.level == null || blockPos == null ? null : minecraft.level.getChunkSource().getLightEngine().getRawBrightness(blockPos, 0));
        register("light.sky", () -> minecraft.level == null || blockPos == null ? null : minecraft.level.getBrightness(LightLayer.SKY, blockPos));
        register("light.block", () -> minecraft.level == null || blockPos == null ? null : minecraft.level.getBrightness(LightLayer.BLOCK, blockPos));

        register("local-difficulty", () -> difficultyInstance == null ? null : difficultyInstance.getEffectiveDifficulty());
        register("local-difficulty.special-multiplier", () -> difficultyInstance == null ? null : difficultyInstance.getSpecialMultiplier());

        register("difficulty", () -> minecraft.level == null ? null : minecraft.level.getLevelData().isHardcore() ? "hardcore" : minecraft.level.getDifficulty().getSerializedName());
        register("difficulty.cap", () -> minecraft.level == null ? null : minecraft.level.getLevelData().isHardcore() ? "Hardcore" : cap(minecraft.level.getDifficulty().getSerializedName()));

        register("gamemode", () -> minecraft.player == null ? null : minecraft.player.gameMode().getName());
        register("gamemode.cap", () -> minecraft.player == null ? null : cap(minecraft.player.gameMode().getName()));

        register("target.block.x", () -> targetBlock == null ? null : targetBlock.getBlockPos().getX());
        register("target.block.y", () -> targetBlock == null ? null : targetBlock.getBlockPos().getY());
        register("target.block.z", () -> targetBlock == null ? null : targetBlock.getBlockPos().getZ());
        register("target.block.type", () -> targetBlock == null ? null : targetBlockState.typeHolder().getRegisteredName());
        register("target.block.type.no-mc", () -> targetBlock == null ? null : "minecraft".equals(targetBlockState.typeHolder().unwrapKey().orElseThrow().identifier().getNamespace()) ? targetBlockState.typeHolder().unwrapKey().orElseThrow().identifier().getPath() : targetBlockState.typeHolder().getRegisteredName());
        register("target.block.type.no-ns", () -> targetBlock == null ? null : targetBlockState.typeHolder().unwrapKey().orElseThrow().identifier().getPath());
        register("target.block.tags", ColoredText::dim, () -> {
            if (targetBlock == null) {
                return null;
            }
            StringBuilder tags = new StringBuilder();
            targetBlockState.tags().forEach(entry -> {
                if (!tags.isEmpty()) {
                    tags.append("\n");
                }
                tags.append("#").append(entry.location());
            });
            return tags.isEmpty() ? null : tags.toString();
        });
        register("target.block.tags.no-mc", ColoredText::dim, () -> {
            if (targetBlock == null) {
                return null;
            }
            StringBuilder tags = new StringBuilder();
            targetBlockState.tags().forEach(entry -> {
                if (!tags.isEmpty()) {
                    tags.append("\n");
                }
                tags.append("#").append("minecraft".equals(entry.location().getNamespace()) ? entry.location().getPath() : entry.location());
            });
            return tags.isEmpty() ? null : tags.toString();
        });
        register("target.block.tags.no-ns", ColoredText::dim, () -> {
            if (targetBlock == null) {
                return null;
            }
            StringBuilder tags = new StringBuilder();
            targetBlockState.tags().forEach(entry -> {
                if (!tags.isEmpty()) {
                    tags.append("\n");
                }
                tags.append("#").append(entry.location().getPath());
            });
            return tags.isEmpty() ? null : tags.toString();
        });

        register("target.fluid.x", () -> targetFluid == null ? null : targetFluid.getBlockPos().getX());
        register("target.fluid.y", () -> targetFluid == null ? null : targetFluid.getBlockPos().getY());
        register("target.fluid.z", () -> targetFluid == null ? null : targetFluid.getBlockPos().getZ());
        register("target.fluid.type", () -> targetFluid == null ? null : targetFluidState.typeHolder().getRegisteredName());
        register("target.fluid.type.no-mc", () -> targetFluid == null ? null : "minecraft".equals(targetFluidState.typeHolder().unwrapKey().orElseThrow().identifier().getNamespace()) ? targetFluidState.typeHolder().unwrapKey().orElseThrow().identifier().getPath() : targetFluidState.typeHolder().getRegisteredName());
        register("target.fluid.type.no-ns", () -> targetFluid == null ? null : targetFluidState.typeHolder().unwrapKey().orElseThrow().identifier().getPath());
        register("target.fluid.tags", ColoredText::dim, () -> {
            if (targetFluid == null) {
                return null;
            }
            StringBuilder tags = new StringBuilder();
            targetFluidState.tags().forEach(entry -> {
                if (!tags.isEmpty()) {
                    tags.append("\n");
                }
                tags.append("#").append(entry.location());
            });
            return tags.isEmpty() ? null : tags.toString();
        });
        register("target.fluid.tags.no-mc", ColoredText::dim, () -> {
            if (targetFluid == null) {
                return null;
            }
            StringBuilder tags = new StringBuilder();
            targetFluidState.tags().forEach(entry -> {
                if (!tags.isEmpty()) {
                    tags.append("\n");
                }
                tags.append("#").append("minecraft".equals(entry.location().getNamespace()) ? entry.location().getPath() : entry.location());
            });
            return tags.isEmpty() ? null : tags.toString();
        });
        register("target.fluid.tags.no-ns", ColoredText::dim, () -> {
            if (targetFluid == null) {
                return null;
            }
            StringBuilder tags = new StringBuilder();
            targetFluidState.tags().forEach(entry -> {
                if (!tags.isEmpty()) {
                    tags.append("\n");
                }
                tags.append("#").append(entry.location().getPath());
            });
            return tags.isEmpty() ? null : tags.toString();
        });

        register("target.entity.x", () -> minecraft.crosshairPickEntity == null ? null : minecraft.crosshairPickEntity.getX());
        register("target.entity.y", () -> minecraft.crosshairPickEntity == null ? null : minecraft.crosshairPickEntity.getY());
        register("target.entity.z", () -> minecraft.crosshairPickEntity == null ? null : minecraft.crosshairPickEntity.getZ());
        register("target.entity.type", () -> minecraft.crosshairPickEntity == null ? null : BuiltInRegistries.ENTITY_TYPE.getKey(minecraft.crosshairPickEntity.getType()).toString());
        register("target.entity.type.no-mc", () -> minecraft.crosshairPickEntity == null ? null : "minecraft".equals(BuiltInRegistries.ENTITY_TYPE.getKey(minecraft.crosshairPickEntity.getType()).getNamespace()) ? BuiltInRegistries.ENTITY_TYPE.getKey(minecraft.crosshairPickEntity.getType()).getPath() : BuiltInRegistries.ENTITY_TYPE.getKey(minecraft.crosshairPickEntity.getType()).toString());
        register("target.entity.type.no-ns", () -> minecraft.crosshairPickEntity == null ? null : BuiltInRegistries.ENTITY_TYPE.getKey(minecraft.crosshairPickEntity.getType()).getPath());
        register("target.entity.tags", ColoredText::dim, () -> {
            if (minecraft.crosshairPickEntity == null) {
                return null;
            }
            StringBuilder tags = new StringBuilder();
            minecraft.crosshairPickEntity.tags().forEach(entry -> {
                if (!tags.isEmpty()) {
                    tags.append("\n");
                }
                tags.append("#").append(entry.location());
            });
            return tags.isEmpty() ? null : tags.toString();
        });
        register("target.entity.tags.no-mc", ColoredText::dim, () -> {
            if (minecraft.crosshairPickEntity == null) {
                return null;
            }
            StringBuilder tags = new StringBuilder();
            minecraft.crosshairPickEntity.tags().forEach(entry -> {
                if (!tags.isEmpty()) {
                    tags.append("\n");
                }
                tags.append("#").append("minecraft".equals(entry.location().getNamespace()) ? entry.location().getPath() : entry.location());
            });
            return tags.isEmpty() ? null : tags.toString();
        });
        register("target.entity.tags.no-ns", ColoredText::dim, () -> {
            if (minecraft.crosshairPickEntity == null) {
                return null;
            }
            StringBuilder tags = new StringBuilder();
            minecraft.crosshairPickEntity.tags().forEach(entry -> {
                if (!tags.isEmpty()) {
                    tags.append("\n");
                }
                tags.append("#").append(entry.location().getPath());
            });
            return tags.isEmpty() ? null : tags.toString();
        });

        register("entity-spawns.chunks", () -> entity == null || serverLevel == null || serverLevel.getChunkSource().getLastSpawnState() == null ? null : serverLevel.getChunkSource().getLastSpawnState().getSpawnableChunkCount());

        register("entity-spawns.category.monster", () -> entity == null || serverLevel == null || serverLevel.getChunkSource().getLastSpawnState() == null ? null : serverLevel.getChunkSource().getLastSpawnState().getMobCategoryCounts().getInt(MobCategory.MONSTER));
        register("entity-spawns.category.creature", () -> entity == null || serverLevel == null || serverLevel.getChunkSource().getLastSpawnState() == null ? null : serverLevel.getChunkSource().getLastSpawnState().getMobCategoryCounts().getInt(MobCategory.CREATURE));
        register("entity-spawns.category.ambient", () -> entity == null || serverLevel == null || serverLevel.getChunkSource().getLastSpawnState() == null ? null : serverLevel.getChunkSource().getLastSpawnState().getMobCategoryCounts().getInt(MobCategory.AMBIENT));
        register("entity-spawns.category.axolotl", () -> entity == null || serverLevel == null || serverLevel.getChunkSource().getLastSpawnState() == null ? null : serverLevel.getChunkSource().getLastSpawnState().getMobCategoryCounts().getInt(MobCategory.AXOLOTLS));
        register("entity-spawns.category.underground-water-creature", () -> entity == null || serverLevel == null || serverLevel.getChunkSource().getLastSpawnState() == null ? null : serverLevel.getChunkSource().getLastSpawnState().getMobCategoryCounts().getInt(MobCategory.UNDERGROUND_WATER_CREATURE));
        register("entity-spawns.category.water-creature", () -> entity == null || serverLevel == null || serverLevel.getChunkSource().getLastSpawnState() == null ? null : serverLevel.getChunkSource().getLastSpawnState().getMobCategoryCounts().getInt(MobCategory.WATER_CREATURE));
        register("entity-spawns.category.water-ambient", () -> entity == null || serverLevel == null || serverLevel.getChunkSource().getLastSpawnState() == null ? null : serverLevel.getChunkSource().getLastSpawnState().getMobCategoryCounts().getInt(MobCategory.WATER_AMBIENT));
        register("entity-spawns.category.misc", () -> entity == null || serverLevel == null || serverLevel.getChunkSource().getLastSpawnState() == null ? null : serverLevel.getChunkSource().getLastSpawnState().getMobCategoryCounts().getInt(MobCategory.MISC));

        register("height.worldgen-surface", () -> entity == null || minecraft.level == null || clientChunk == null && serverChunk == null || clientChunk != null && serverChunk != null && clientChunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, blockPos.getX(), blockPos.getZ()) != serverChunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, blockPos.getX(), blockPos.getZ()) ? null : (clientChunk == null ? serverChunk : clientChunk).getHeight(Heightmap.Types.WORLD_SURFACE_WG, blockPos.getX(), blockPos.getZ()));
        register("height.worldgen-surface.client", () -> entity == null || minecraft.level == null || clientChunk == null ? null : clientChunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, blockPos.getX(), blockPos.getZ()));
        register("height.worldgen-surface.server", () -> entity == null || minecraft.level == null || serverChunk == null ? null : serverChunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, blockPos.getX(), blockPos.getZ()));
        register("height.worldgen-surface.diff.client", () -> entity == null || minecraft.level == null || clientChunk == null || serverChunk == null || clientChunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, blockPos.getX(), blockPos.getZ()) == serverChunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, blockPos.getX(), blockPos.getZ()) ? null : clientChunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, blockPos.getX(), blockPos.getZ()));
        register("height.worldgen-surface.diff.server", () -> entity == null || minecraft.level == null || clientChunk == null || serverChunk == null || clientChunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, blockPos.getX(), blockPos.getZ()) == serverChunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, blockPos.getX(), blockPos.getZ()) ? null : serverChunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, blockPos.getX(), blockPos.getZ()));

        register("height.surface", () -> entity == null || minecraft.level == null || clientChunk == null && serverChunk == null || clientChunk != null && serverChunk != null && clientChunk.getHeight(Heightmap.Types.WORLD_SURFACE, blockPos.getX(), blockPos.getZ()) != serverChunk.getHeight(Heightmap.Types.WORLD_SURFACE, blockPos.getX(), blockPos.getZ()) ? null : (clientChunk == null ? serverChunk : clientChunk).getHeight(Heightmap.Types.WORLD_SURFACE, blockPos.getX(), blockPos.getZ()));
        register("height.surface.client", () -> entity == null || minecraft.level == null || clientChunk == null ? null : clientChunk.getHeight(Heightmap.Types.WORLD_SURFACE, blockPos.getX(), blockPos.getZ()));
        register("height.surface.server", () -> entity == null || minecraft.level == null || serverChunk == null ? null : serverChunk.getHeight(Heightmap.Types.WORLD_SURFACE, blockPos.getX(), blockPos.getZ()));
        register("height.surface.diff.client", () -> entity == null || minecraft.level == null || clientChunk == null || serverChunk == null || clientChunk.getHeight(Heightmap.Types.WORLD_SURFACE, blockPos.getX(), blockPos.getZ()) == serverChunk.getHeight(Heightmap.Types.WORLD_SURFACE, blockPos.getX(), blockPos.getZ()) ? null : clientChunk.getHeight(Heightmap.Types.WORLD_SURFACE, blockPos.getX(), blockPos.getZ()));
        register("height.surface.diff.server", () -> entity == null || minecraft.level == null || clientChunk == null || serverChunk == null || clientChunk.getHeight(Heightmap.Types.WORLD_SURFACE, blockPos.getX(), blockPos.getZ()) == serverChunk.getHeight(Heightmap.Types.WORLD_SURFACE, blockPos.getX(), blockPos.getZ()) ? null : serverChunk.getHeight(Heightmap.Types.WORLD_SURFACE, blockPos.getX(), blockPos.getZ()));

        register("height.worldgen-ocean-floor", () -> entity == null || minecraft.level == null || clientChunk == null && serverChunk == null || clientChunk != null && serverChunk != null && clientChunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, blockPos.getX(), blockPos.getZ()) != serverChunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, blockPos.getX(), blockPos.getZ()) ? null : (clientChunk == null ? serverChunk : clientChunk).getHeight(Heightmap.Types.OCEAN_FLOOR_WG, blockPos.getX(), blockPos.getZ()));
        register("height.worldgen-ocean-floor.client", () -> entity == null || minecraft.level == null || clientChunk == null ? null : clientChunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, blockPos.getX(), blockPos.getZ()));
        register("height.worldgen-ocean-floor.server", () -> entity == null || minecraft.level == null || serverChunk == null ? null : serverChunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, blockPos.getX(), blockPos.getZ()));
        register("height.worldgen-ocean-floor.diff.client", () -> entity == null || minecraft.level == null || clientChunk == null || serverChunk == null || clientChunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, blockPos.getX(), blockPos.getZ()) == serverChunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, blockPos.getX(), blockPos.getZ()) ? null : clientChunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, blockPos.getX(), blockPos.getZ()));
        register("height.worldgen-ocean-floor.diff.server", () -> entity == null || minecraft.level == null || clientChunk == null || serverChunk == null || clientChunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, blockPos.getX(), blockPos.getZ()) == serverChunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, blockPos.getX(), blockPos.getZ()) ? null : serverChunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, blockPos.getX(), blockPos.getZ()));

        register("height.ocean-floor", () -> entity == null || minecraft.level == null || clientChunk == null && serverChunk == null || clientChunk != null && serverChunk != null && clientChunk.getHeight(Heightmap.Types.OCEAN_FLOOR, blockPos.getX(), blockPos.getZ()) != serverChunk.getHeight(Heightmap.Types.OCEAN_FLOOR, blockPos.getX(), blockPos.getZ()) ? null : (clientChunk == null ? serverChunk : clientChunk).getHeight(Heightmap.Types.OCEAN_FLOOR, blockPos.getX(), blockPos.getZ()));
        register("height.ocean-floor.client", () -> entity == null || minecraft.level == null || clientChunk == null ? null : clientChunk.getHeight(Heightmap.Types.OCEAN_FLOOR, blockPos.getX(), blockPos.getZ()));
        register("height.ocean-floor.server", () -> entity == null || minecraft.level == null || serverChunk == null ? null : serverChunk.getHeight(Heightmap.Types.OCEAN_FLOOR, blockPos.getX(), blockPos.getZ()));
        register("height.ocean-floor.diff.client", () -> entity == null || minecraft.level == null || clientChunk == null || serverChunk == null || clientChunk.getHeight(Heightmap.Types.OCEAN_FLOOR, blockPos.getX(), blockPos.getZ()) == serverChunk.getHeight(Heightmap.Types.OCEAN_FLOOR, blockPos.getX(), blockPos.getZ()) ? null : clientChunk.getHeight(Heightmap.Types.OCEAN_FLOOR, blockPos.getX(), blockPos.getZ()));
        register("height.ocean-floor.diff.server", () -> entity == null || minecraft.level == null || clientChunk == null || serverChunk == null || clientChunk.getHeight(Heightmap.Types.OCEAN_FLOOR, blockPos.getX(), blockPos.getZ()) == serverChunk.getHeight(Heightmap.Types.OCEAN_FLOOR, blockPos.getX(), blockPos.getZ()) ? null : serverChunk.getHeight(Heightmap.Types.OCEAN_FLOOR, blockPos.getX(), blockPos.getZ()));

        register("height.motion-blocking", () -> entity == null || minecraft.level == null || clientChunk == null && serverChunk == null || clientChunk != null && serverChunk != null && clientChunk.getHeight(Heightmap.Types.MOTION_BLOCKING, blockPos.getX(), blockPos.getZ()) != serverChunk.getHeight(Heightmap.Types.MOTION_BLOCKING, blockPos.getX(), blockPos.getZ()) ? null : (clientChunk == null ? serverChunk : clientChunk).getHeight(Heightmap.Types.MOTION_BLOCKING, blockPos.getX(), blockPos.getZ()));
        register("height.motion-blocking.client", () -> entity == null || minecraft.level == null || clientChunk == null ? null : clientChunk.getHeight(Heightmap.Types.MOTION_BLOCKING, blockPos.getX(), blockPos.getZ()));
        register("height.motion-blocking.server", () -> entity == null || minecraft.level == null || serverChunk == null ? null : serverChunk.getHeight(Heightmap.Types.MOTION_BLOCKING, blockPos.getX(), blockPos.getZ()));
        register("height.motion-blocking.diff.client", () -> entity == null || minecraft.level == null || clientChunk == null || serverChunk == null || clientChunk.getHeight(Heightmap.Types.MOTION_BLOCKING, blockPos.getX(), blockPos.getZ()) == serverChunk.getHeight(Heightmap.Types.MOTION_BLOCKING, blockPos.getX(), blockPos.getZ()) ? null : clientChunk.getHeight(Heightmap.Types.MOTION_BLOCKING, blockPos.getX(), blockPos.getZ()));
        register("height.motion-blocking.diff.server", () -> entity == null || minecraft.level == null || clientChunk == null || serverChunk == null || clientChunk.getHeight(Heightmap.Types.MOTION_BLOCKING, blockPos.getX(), blockPos.getZ()) == serverChunk.getHeight(Heightmap.Types.MOTION_BLOCKING, blockPos.getX(), blockPos.getZ()) ? null : serverChunk.getHeight(Heightmap.Types.MOTION_BLOCKING, blockPos.getX(), blockPos.getZ()));

        register("height.motion-blocking-non-leaves", () -> entity == null || minecraft.level == null || clientChunk == null && serverChunk == null || clientChunk != null && serverChunk != null && clientChunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, blockPos.getX(), blockPos.getZ()) != serverChunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, blockPos.getX(), blockPos.getZ()) ? null : (clientChunk == null ? serverChunk : clientChunk).getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, blockPos.getX(), blockPos.getZ()));
        register("height.motion-blocking-non-leaves.client", () -> entity == null || minecraft.level == null || clientChunk == null ? null : clientChunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, blockPos.getX(), blockPos.getZ()));
        register("height.motion-blocking-non-leaves.server", () -> entity == null || minecraft.level == null || serverChunk == null ? null : serverChunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, blockPos.getX(), blockPos.getZ()));
        register("height.motion-blocking-non-leaves.diff.client", () -> entity == null || minecraft.level == null || clientChunk == null || serverChunk == null || clientChunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, blockPos.getX(), blockPos.getZ()) == serverChunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, blockPos.getX(), blockPos.getZ()) ? null : clientChunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, blockPos.getX(), blockPos.getZ()));
        register("height.motion-blocking-non-leaves.diff.server", () -> entity == null || minecraft.level == null || clientChunk == null || serverChunk == null || clientChunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, blockPos.getX(), blockPos.getZ()) == serverChunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, blockPos.getX(), blockPos.getZ()) ? null : serverChunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, blockPos.getX(), blockPos.getZ()));

        register("key.debug", () -> Keybind.key(Minecraft.getInstance().options.keyDebugOverlay).getDisplayName().getString());
        register("key.debug.config", () -> Keybind.key(Minecraft.getInstance().options.keyDebugDebugOptions).getDisplayName().getString());

        register("key.debug.crash", () -> Keybind.key(Minecraft.getInstance().options.keyDebugCrash).getDisplayName().getString());
        register("key.debug.reload-chunks", () -> Keybind.key(Minecraft.getInstance().options.keyDebugReloadChunk).getDisplayName().getString());
        register("key.debug.clear-chat", () -> Keybind.key(Minecraft.getInstance().options.keyDebugClearChat).getDisplayName().getString());
        register("key.debug.copy-recreate-command", () -> Keybind.key(Minecraft.getInstance().options.keyDebugCopyRecreateCommand).getDisplayName().getString());
        register("key.debug.spectate", () -> Keybind.key(Minecraft.getInstance().options.keyDebugSpectate).getDisplayName().getString());
        register("key.debug.gamemode", () -> Keybind.key(Minecraft.getInstance().options.keyDebugSwitchGameMode).getDisplayName().getString());
        register("key.debug.focus-pause", () -> Keybind.key(Minecraft.getInstance().options.keyDebugFocusPause).getDisplayName().getString());
        register("key.debug.dump-dynamic-textures", () -> Keybind.key(Minecraft.getInstance().options.keyDebugDumpDynamicTextures).getDisplayName().getString());
        register("key.debug.reload-resource-packs", () -> Keybind.key(Minecraft.getInstance().options.keyDebugReloadResourcePacks).getDisplayName().getString());
        register("key.debug.profile", () -> Keybind.key(Minecraft.getInstance().options.keyDebugProfiling).getDisplayName().getString());
        register("key.debug.copy-locations", () -> Keybind.key(Minecraft.getInstance().options.keyDebugCopyLocation).getDisplayName().getString());
        register("key.debug.dump-version", () -> Keybind.key(Minecraft.getInstance().options.keyDebugDumpVersion).getDisplayName().getString());
        /*? if >26.3-* {*/register("key.debug.translucency-mode", () -> Keybind.key(Minecraft.getInstance().options.keyDebugSwitchTranslucencyMode).getDisplayName().getString());/*?}*/

        register("key.debug.profiler", () -> Keybind.key(Minecraft.getInstance().options.keyDebugPofilingChart).getDisplayName().getString());
        register("key.debug.fps", () -> Keybind.key(Minecraft.getInstance().options.keyDebugFpsCharts).getDisplayName().getString());
        register("key.debug.network", () -> Keybind.key(Minecraft.getInstance().options.keyDebugNetworkCharts).getDisplayName().getString());
        register("key.debug.advanced-tooltips", () -> Keybind.key(Minecraft.getInstance().options.keyDebugShowAdvancedTooltips).getDisplayName().getString());
        register("key.debug.hitboxes", () -> Keybind.key(Minecraft.getInstance().options.keyDebugShowHitboxes).getDisplayName().getString());
        register("key.debug.chunk-borders", () -> Keybind.key(Minecraft.getInstance().options.keyDebugShowChunkBorders).getDisplayName().getString());

        register("visibility.profiler", ColoredText::dim, () -> Visualizers.visible("profiler") ? "visible" : "hidden");
        register("visibility.profiler.cap", ColoredText::dim, () -> Visualizers.visible("profiler") ? "Visible" : "Hidden");
        register("visibility.fps", ColoredText::dim, () -> Visualizers.visible("fps") ? "visible" : "hidden");
        register("visibility.fps.cap", ColoredText::dim, () -> Visualizers.visible("fps") ? "Visible" : "Hidden");
        register("visibility.network", ColoredText::dim, () -> Visualizers.visible("network") ? "visible" : "hidden");
        register("visibility.network.cap", ColoredText::dim, () -> Visualizers.visible("network") ? "Visible" : "Hidden");
        register("visibility.advanced-tooltips", ColoredText::dim, () -> Visualizers.visible("advancedTooltips") ? "visible" : "hidden");
        register("visibility.advanced-tooltips.cap", ColoredText::dim, () -> Visualizers.visible("advancedTooltips") ? "Visible" : "Hidden");
        register("visibility.3d-crosshair", ColoredText::dim, () -> Visualizers.visible("crosshair3D") ? "visible" : "hidden");
        register("visibility.3d-crosshair.cap", ColoredText::dim, () -> Visualizers.visible("crosshair3D") ? "Visible" : "Hidden");
        register("visibility.hitboxes", ColoredText::dim, () -> Visualizers.visible("hitboxes") ? "visible" : "hidden");
        register("visibility.hitboxes.cap", ColoredText::dim, () -> Visualizers.visible("hitboxes") ? "Visible" : "Hidden");
        register("visibility.chunk-borders", ColoredText::dim, () -> Visualizers.visible("chunkBorders") ? "visible" : "hidden");
        register("visibility.chunk-borders.cap", ColoredText::dim, () -> Visualizers.visible("chunkBorders") ? "Visible" : "Hidden");
        register("visibility.chunk-section-octree", ColoredText::dim, () -> Visualizers.visible("chunkSectionOctree") ? "visible" : "hidden");
        register("visibility.chunk-section-octree.cap", ColoredText::dim, () -> Visualizers.visible("chunkSectionOctree") ? "Visible" : "Hidden");
        register("visibility.chunk-section-paths", ColoredText::dim, () -> Visualizers.visible("chunkSectionPaths") ? "visible" : "hidden");
        register("visibility.chunk-section-paths.cap", ColoredText::dim, () -> Visualizers.visible("chunkSectionPaths") ? "Visible" : "Hidden");
        register("visibility.chunk-section-visibility", ColoredText::dim, () -> Visualizers.visible("chunkSectionVisibility") ? "visible" : "hidden");
        register("visibility.chunk-section-visibility.cap", ColoredText::dim, () -> Visualizers.visible("chunkSectionVisibility") ? "Visible" : "Hidden");
        register("visibility.block-light-levels", ColoredText::dim, () -> Visualizers.visible("blockLightLevels") ? "visible" : "hidden");
        register("visibility.block-light-levels.cap", ColoredText::dim, () -> Visualizers.visible("blockLightLevels") ? "Visible" : "Hidden");
        register("visibility.server-chunks", ColoredText::dim, () -> Visualizers.visible("serverChunks") ? "visible" : "hidden");
        register("visibility.server-chunks.cap", ColoredText::dim, () -> Visualizers.visible("serverChunks") ? "Visible" : "Hidden");
        register("visibility.collision-boxes", ColoredText::dim, () -> Visualizers.visible("collisionBoxes") ? "visible" : "hidden");
        register("visibility.collision-boxes.cap", ColoredText::dim, () -> Visualizers.visible("collisionBoxes") ? "Visible" : "Hidden");
        register("visibility.entity-supporting-blocks", ColoredText::dim, () -> Visualizers.visible("entitySupportingBlocks") ? "visible" : "hidden");
        register("visibility.entity-supporting-blocks.cap", ColoredText::dim, () -> Visualizers.visible("entitySupportingBlocks") ? "Visible" : "Hidden");
        register("visibility.heightmap", ColoredText::dim, () -> Visualizers.visible("heightmap") ? "visible" : "hidden");
        register("visibility.heightmap.cap", ColoredText::dim, () -> Visualizers.visible("heightmap") ? "Visible" : "Hidden");
        register("visibility.sky-light-levels", ColoredText::dim, () -> Visualizers.visible("skyLightLevels") ? "visible" : "hidden");
        register("visibility.sky-light-levels.cap", ColoredText::dim, () -> Visualizers.visible("skyLightLevels") ? "Visible" : "Hidden");
        register("visibility.sky-light-sections", ColoredText::dim, () -> Visualizers.visible("skyLightSections") ? "visible" : "hidden");
        register("visibility.sky-light-sections.cap", ColoredText::dim, () -> Visualizers.visible("skyLightSections") ? "Visible" : "Hidden");
        register("visibility.solid-faces", ColoredText::dim, () -> Visualizers.visible("solidFaces") ? "visible" : "hidden");
        register("visibility.solid-faces.cap", ColoredText::dim, () -> Visualizers.visible("solidFaces") ? "Visible" : "Hidden");
        register("visibility.water-levels", ColoredText::dim, () -> Visualizers.visible("waterLevels") ? "visible" : "hidden");
        register("visibility.water-levels.cap", ColoredText::dim, () -> Visualizers.visible("waterLevels") ? "Visible" : "Hidden");

        register("java.brand", ColoredText::dim, () -> System.getProperty("java.vendor"));
        register("java.version", ColoredText::dim, () -> System.getProperty("java.version"));

        register("os.name", ColoredText::dim, () -> System.getProperty("os.name"));
        register("os.version", ColoredText::dim, () -> System.getProperty("os.version"));
        register("os.arch", ColoredText::dim, () -> System.getProperty("os.arch"));

        register("client.brand", ColoredText::dim, ClientBrandRetriever::getClientModName);
        register("client.brand.cap", ColoredText::dim, () -> cap(ClientBrandRetriever.getClientModName()));
        register("client.version", ColoredText::dim, () -> SharedConstants.getCurrentVersion().name());
        register("client.version.id", ColoredText::dim, () -> minecraft.getLaunchedVersion());

        register("client.chunks.loaded", () -> minecraft.level == null ? null : minecraft.level.getChunkSource().getLoadedChunksCount());
        register("client.chunks.max", () -> minecraft.level == null ? null : minecraft.level.getChunkSource().storage.chunks.length());

        register("client.entities.loaded", () -> minecraft.level == null ? null : minecraft.level.entityStorage.count());
        register("client.sections.containing-entities", () -> minecraft.level == null ? null : minecraft.level.entityStorage.sectionStorage.count());
        register("client.entity-chunks.ticking", () -> minecraft.level == null ? null : minecraft.level.entityStorage.tickingChunks.size());

        register("server.address", ColoredText::dim, () -> minecraft.getCurrentServer() == null ? null : minecraft.getCurrentServer().ip);
        register("server.version", ColoredText::dim, () -> minecraft.getCurrentServer() == null ? null : minecraft.getCurrentServer().version.getString());
        register("server.brand", ColoredText::dim, () -> minecraft.player == null ? null :  minecraft.getSingleplayerServer() == null ? minecraft.player.connection.serverBrand() : "Integrated");

        register("server.chunks.loaded", () -> serverLevel == null ? null : serverLevel.getChunkSource().getLoadedChunksCount());

        register("server.entities.known", () -> serverEntities.isEmpty() ? null : serverEntities.getFirst());
        register("server.entities.loaded", () -> serverEntities.size() < 2 ? null : serverEntities.get(1));
        register("server.sections.containing-entities", () -> serverEntities.size() < 3 ? null : serverEntities.get(2));
        register("server.entity-chunks.loaded", () -> serverEntities.size() < 4 ? null : serverEntities.get(3));
        register("server.entity-chunks.ticking", () -> serverEntities.size() < 5 ? null : serverEntities.get(4));
        register("server.entity-chunks.loading", () -> serverEntities.size() < 6 ? null : serverEntities.get(5));
        register("server.entity-chunks.unloading", () -> serverEntities.size() < 7 ? null : serverEntities.get(6));

        register("cpu.name", () -> cpu == null ? null : cpu.getProcessorIdentifier().getName().strip().replaceAll("\\s+", " "));
        register("cpu.cores", () -> cpu.getPhysicalProcessorCount());
        register("cpu.threads", () -> cpu.getLogicalProcessorCount());

        /*? if >26.2-* {*/register("gpu.name", () -> gpu.name());/*?}*/
        register("gpu.vendor", () -> gpu./*? if <26.2-* {*//*getVendor*//*?} else {*/vendorName/*?}*/().toLowerCase());
        register("gpu.vendor.cap", () -> gpu./*? if <26.2-* {*//*getVendor*//*?} else {*/vendorName/*?}*/().substring(0, 1).toUpperCase() + gpu./*? if <26.2-* {*//*getVendor*//*?} else {*/vendorName/*?}*/().substring(1).toLowerCase());
        register("gpu.vendor.caps", () -> gpu./*? if <26.2-* {*//*getVendor*//*?} else {*/vendorName/*?}*/().toUpperCase());
        /*? if >26.2-* {*/register("gpu.type", () -> gpu.type() == DeviceType.OTHER ? null : gpu.type().name().toLowerCase());/*?}*/
        /*? if >26.2-* {*/register("gpu.type.cap", () -> gpu.type() == DeviceType.OTHER ? null : cap(gpu.type().name().toLowerCase()));/*?}*/
        /*? if >26.2-* {*/register("gpu.type.short", () -> gpu.type() == DeviceType.OTHER ? null : gpu.type() == DeviceType.CPU ? "software" : (gpu.type().name().isEmpty() ? "" : gpu.type().name().substring(0, 1).toLowerCase()) + "GPU");/*?}*/
        /*? if >26.2-* {*/register("gpu.type.short.cap", () -> gpu.type() == DeviceType.OTHER ? null : gpu.type() == DeviceType.CPU ? "Software" : (gpu.type().name().isEmpty() ? "" : gpu.type().name().substring(0, 1).toUpperCase()) + "GPU");/*?}*/
        register("gpu.usage.%", () ->  Math.min(100, minecraft.getGpuUtilization()));

        register("sounds.buffers", () -> soundCacheCounter.totalCount());
        register("sounds.channels.static.used", () -> minecraft.getSoundManager().soundEngine.library.staticChannels.getUsedCount());
        register("sounds.channels.static.max", () -> minecraft.getSoundManager().soundEngine.library.staticChannels.getMaxCount());
        register("sounds.channels.streaming.used", () -> minecraft.getSoundManager().soundEngine.library.streamingChannels.getUsedCount());
        register("sounds.channels.streaming.max", () -> minecraft.getSoundManager().soundEngine.library.streamingChannels.getMaxCount());

        register("window.width", () -> minecraft.getWindow().getWidth());
        register("window.width.points", () -> minecraft.getWindow().getScreenWidth());
        register("window.height", () -> minecraft.getWindow().getHeight());
        register("window.height.points", () -> minecraft.getWindow().getScreenHeight());

        register("screen.density", () -> /*? if <26.3-* {*//*(double) minecraft.getWindow().getWidth() / minecraft.getWindow().getScreenWidth()*//*?} else {*/minecraft.getWindow().getPixelDensity()/*?}*/);
        register("screen.density.optional", () -> /*? if <26.3-* {*//*minecraft.getWindow().getWidth() == minecraft.getWindow().getScreenWidth()*//*?} else {*/minecraft.getWindow().getPixelDensity() == 1/*?}*/ ? null : /*? if <26.3-* {*//*(double) minecraft.getWindow().getWidth() / minecraft.getWindow().getScreenWidth()*//*?} else {*/minecraft.getWindow().getPixelDensity()/*?}*/);

        register("account.name", () -> minecraft.getUser().getName());
        register("account.uuid", () -> minecraft.getUser().getProfileId().toString());
        register("account.uuid.caps", () -> minecraft.getUser().getProfileId().toString().toUpperCase());

        register("fps", () -> minecraft.getFps());
        register("fps.max", () -> {
            int framerateLimit = minecraft.getFramerateLimitTracker().getFramerateLimit();
            /*? if >26.2-* {*/GpuSurface.PresentMode presentationMode = minecraft.windowSurface().currentConfiguration().map(GpuSurface.Configuration::presentMode).orElse(null);/*?}*/
            if (/*? if <26.2-* {*//*minecraft.options.enableVsync().get()*//*?} else {*/presentationMode == GpuSurface.PresentMode.FIFO || presentationMode == GpuSurface.PresentMode.FIFO_RELAXED/*?}*/) {
                VideoMode activeMode = /*? if <26.3-* {*//*minecraft.getWindow().findBestMonitor() == null ? null : minecraft.getWindow().findBestMonitor()./^? if <26.2-* {^//^getCurrentMode^//^?} else {^/currentMode/^?}^/()*//*?} else {*/minecraft.getWindow().getActiveVideoMode()/*?}*/;
                int maxVSyncFps = activeMode == null ? 0 : /*? if >26.3-* {*/(int)/*?}*/ activeMode.getRefreshRate();
                if (maxVSyncFps < framerateLimit || framerateLimit == 260) {
                    return maxVSyncFps;
                }
            }
            return framerateLimit == 260 ? "∞" : String.valueOf(framerateLimit);
        });
        register("fps.max.named", () -> {
            int framerateLimit = minecraft.getFramerateLimitTracker().getFramerateLimit();
            /*? if >26.2-* {*/GpuSurface.PresentMode presentationMode = minecraft.windowSurface().currentConfiguration().map(GpuSurface.Configuration::presentMode).orElse(null);/*?}*/
            if (/*? if <26.2-* {*//*minecraft.options.enableVsync().get()*//*?} else {*/presentationMode == GpuSurface.PresentMode.FIFO || presentationMode == GpuSurface.PresentMode.FIFO_RELAXED/*?}*/) {
                VideoMode activeMode = /*? if <26.3-* {*//*minecraft.getWindow().findBestMonitor() == null ? null : minecraft.getWindow().findBestMonitor()./^? if <26.2-* {^//^getCurrentMode^//^?} else {^/currentMode/^?}^/()*//*?} else {*/minecraft.getWindow().getActiveVideoMode()/*?}*/;
                int maxVSyncFps = activeMode == null ? 0 : /*? if >26.3-* {*/(int)/*?}*/ activeMode.getRefreshRate();
                if (maxVSyncFps < framerateLimit || framerateLimit == 260) {
                    return maxVSyncFps;
                }
            }
            return framerateLimit == 260 ? "inf" : String.valueOf(framerateLimit);
        });
        register("fps.max.optional", () -> {
            int framerateLimit = minecraft.getFramerateLimitTracker().getFramerateLimit();
            /*? if >26.2-* {*/GpuSurface.PresentMode presentationMode = minecraft.windowSurface().currentConfiguration().map(GpuSurface.Configuration::presentMode).orElse(null);/*?}*/
            if (/*? if <26.2-* {*//*minecraft.options.enableVsync().get()*//*?} else {*/presentationMode == GpuSurface.PresentMode.FIFO || presentationMode == GpuSurface.PresentMode.FIFO_RELAXED/*?}*/) {
                VideoMode activeMode = /*? if <26.3-* {*//*minecraft.getWindow().findBestMonitor() == null ? null : minecraft.getWindow().findBestMonitor()./^? if <26.2-* {^//^getCurrentMode^//^?} else {^/currentMode/^?}^/()*//*?} else {*/minecraft.getWindow().getActiveVideoMode()/*?}*/;
                int maxVSyncFps = activeMode == null ? 0 : /*? if >26.3-* {*/(int)/*?}*/ activeMode.getRefreshRate();
                if (maxVSyncFps < framerateLimit || framerateLimit == 260) {
                    return maxVSyncFps;
                }
            }
            return framerateLimit == 260 ? null : String.valueOf(framerateLimit);
        });
        register("fps.settings-max", () -> {
            int maxFps = minecraft.getFramerateLimitTracker().getFramerateLimit();
            return maxFps == 260 ? "∞" : maxFps;
        });
        register("fps.settings-max.named", () -> {
            int maxFps = minecraft.getFramerateLimitTracker().getFramerateLimit();
            return maxFps == 260 ? "inf" : maxFps;
        });
        register("fps.settings-max.optional", () -> {
            int maxFps = minecraft.getFramerateLimitTracker().getFramerateLimit();
            return maxFps == 260 ? null : maxFps;
        });
        register("fps.screen", () -> {
            VideoMode activeMode = /*? if <26.3-* {*//*minecraft.getWindow().findBestMonitor() == null ? null : minecraft.getWindow().findBestMonitor()./^? if <26.2-* {^//^getCurrentMode^//^?} else {^/currentMode/^?}^/()*//*?} else {*/minecraft.getWindow().getActiveVideoMode()/*?}*/;
            return activeMode == null ? 0 : activeMode.getRefreshRate();
        });

        register("tps", () -> level == null || minecraft.getSingleplayerServer() == null ? null : Math.min(1000 / minecraft.getSingleplayerServer().getCurrentSmoothedTickTime(), minecraft.getSingleplayerServer().tickRateManager().isSprinting() ? Double.POSITIVE_INFINITY : 1000 / level.tickRateManager().millisecondsPerTick()));
        register("tps.estimate", () -> level == null || minecraft.getSingleplayerServer() != null ? null : level.tickRateManager().isFrozen() && !level.tickRateManager().isSteppingForward() ? "?" : 20000D / Math.max(last20Ticks - secondToLast20Ticks, System.currentTimeMillis() - last20Ticks));
        register("tps.max", () -> level == null ? null : minecraft.getSingleplayerServer() != null && minecraft.getSingleplayerServer().tickRateManager().isSprinting() ? Double.POSITIVE_INFINITY : 1000 / level.tickRateManager().millisecondsPerTick());
        register("tps.max.optional", () -> level == null || minecraft.getSingleplayerServer() != null && minecraft.getSingleplayerServer().tickRateManager().isSprinting() ? null : 1000 / level.tickRateManager().millisecondsPerTick());

        register("mspt", () -> level == null || minecraft.getSingleplayerServer() == null ? null : minecraft.getSingleplayerServer().getCurrentSmoothedTickTime());
        register("mspt.optional", () -> level == null || minecraft.getSingleplayerServer() == null || !minecraft.getSingleplayerServer().tickRateManager().isSprinting() && minecraft.getSingleplayerServer().getCurrentSmoothedTickTime() <= level.tickRateManager().millisecondsPerTick() ? null : minecraft.getSingleplayerServer().getCurrentSmoothedTickTime());
        register("mspt.estimate", () -> level == null || minecraft.getSingleplayerServer() != null ? null : level.tickRateManager().isFrozen() && !level.tickRateManager().isSteppingForward() ? "?" : Math.max(last20Ticks - secondToLast20Ticks, System.currentTimeMillis() - last20Ticks) / 20D);
        register("mspt.estimate.optional", () -> level == null || minecraft.getSingleplayerServer() != null || Math.round(Math.max(last20Ticks - secondToLast20Ticks, System.currentTimeMillis() - last20Ticks) / 20D) == level.tickRateManager().millisecondsPerTick() || level.tickRateManager().isFrozen() && !level.tickRateManager().isSteppingForward() ? null : Math.max(last20Ticks - secondToLast20Ticks, System.currentTimeMillis() - last20Ticks) / 20D);
        register("mspt.max", () -> level == null ? null : minecraft.getSingleplayerServer() != null && minecraft.getSingleplayerServer().tickRateManager().isSprinting() ? "-" :  level.tickRateManager().millisecondsPerTick());
        register("mspt.max.optional", () -> level == null || minecraft.getSingleplayerServer() != null && minecraft.getSingleplayerServer().tickRateManager().isSprinting() ? null : level.tickRateManager().millisecondsPerTick());

        register("run-status", () -> level == null ? null : level.tickRateManager().isFrozen() ? level.tickRateManager().isSteppingForward() ? "stepping" : "frozen" : minecraft.getSingleplayerServer() != null && minecraft.getSingleplayerServer().tickRateManager().isSprinting() ? "sprinting" : "running");
        register("run-status.cap", () -> level == null ? null : level.tickRateManager().isFrozen() ? level.tickRateManager().isSteppingForward() ? "Stepping" : "Frozen" : minecraft.getSingleplayerServer() != null && minecraft.getSingleplayerServer().tickRateManager().isSprinting() ? "Sprinting" : "Running");
        register("run-status.long", () -> level == null ? null : level.tickRateManager().isFrozen() ? level.tickRateManager().isSteppingForward() ? "frozen - stepping" : "frozen" : minecraft.getSingleplayerServer() != null && minecraft.getSingleplayerServer().tickRateManager().isSprinting() ? "sprinting" : "running");
        register("run-status.optional", () -> level == null ? null : level.tickRateManager().isFrozen() ? level.tickRateManager().isSteppingForward() ? "stepping" : "frozen" : minecraft.getSingleplayerServer() != null && minecraft.getSingleplayerServer().tickRateManager().isSprinting() ? "sprinting" : null);
        register("run-status.optional.cap", () -> level == null ? null : level.tickRateManager().isFrozen() ? level.tickRateManager().isSteppingForward() ? "Stepping" : "Frozen" : minecraft.getSingleplayerServer() != null && minecraft.getSingleplayerServer().tickRateManager().isSprinting() ? "Sprinting" : null);
        register("run-status.optional.long", () -> level == null ? null : level.tickRateManager().isFrozen() ? level.tickRateManager().isSteppingForward() ? "frozen - stepping" : "frozen" : minecraft.getSingleplayerServer() != null && minecraft.getSingleplayerServer().tickRateManager().isSprinting() ? "sprinting" : null);

        register("rendering.distance", () -> entity == null ? null : (int) minecraft./*? if <26.2-* {*//*levelRenderer.getLastViewDistance()*//*?} else {*/levelExtractor.lastViewDistance()/*?}*/);

        register("rendering.backend", () -> gpu./*? if <26.2-* {*//*getBackendName*//*?} else {*/backendName/*?}*/());
        /*? if >26.2-* {*/register("rendering.driver", () -> gpu.driverInfo().lines().findFirst().orElse(""));/*?}*/
        /*? if >26.4-* {*/register("rendering.dxgi", () -> Util.getPlatform() != Util.OS.WINDOWS ? null : minecraft.windowSurface().isDXGI() ? "on" : "off");/*?}*/
        /*? if >26.4-* {*/register("rendering.dxgi.cap", () -> Util.getPlatform() != Util.OS.WINDOWS ? null : minecraft.windowSurface().isDXGI() ? "on" : "Off");/*?}*/

        register("rendering.presentation-mode", ColoredText::dim, () -> minecraft./*? if <26.2-* {*//*options.enableVsync().get() ? "vsync" : "immediate"*//*?} else {*/windowSurface().currentConfiguration().map(configuration -> configuration.presentMode().name().toLowerCase().replace("_", " ")).orElse(null)/*?}*/);
        register("rendering.presentation-mode.cap", ColoredText::dim, () -> minecraft./*? if <26.2-* {*//*options.enableVsync().get() ? "VSync" : "Immediate"*//*?} else {*/windowSurface().currentConfiguration().map(configuration -> cap(configuration.presentMode().name().toLowerCase().replace("_", " ").replace("fifo", "FIFO"))).orElse(null)/*?}*/);

        register("rendering.chunks.rendered", () -> entity == null ? null : minecraft./*? if <26.2-* {*//*levelRenderer*//*?} else {*/levelExtractor/*?}*/.countRenderedSections());
        register("rendering.chunks.total", () -> entity == null || minecraft.levelRenderer.viewArea == null ? null : minecraft.levelRenderer.viewArea./*? if <26.2-* {*//*sections.length*//*?} else {*/size()/*?}*/);
        register("rendering.chunks.queued", () -> entity == null || minecraft.levelRenderer./*? if <26.2-* {*//*getSectionRenderDispatcher*//*?} else {*/sectionRenderDispatcher/*?}*/() == null ? null : minecraft.levelRenderer./*? if <26.2-* {*//*getSectionRenderDispatcher*//*?} else {*/sectionRenderDispatcher/*?}*/().getCompileQueueSize());
        register("rendering.buffers.available", () -> entity == null || minecraft.levelRenderer./*? if <26.2-* {*//*getSectionRenderDispatcher*//*?} else {*/sectionRenderDispatcher/*?}*/() == null ? null : minecraft.levelRenderer./*? if <26.2-* {*//*getSectionRenderDispatcher*//*?} else {*/sectionRenderDispatcher/*?}*/().getFreeBufferCount());
        register("rendering.entities.rendered", () -> minecraft.level == null || minecraft.levelRenderer == null ? null : minecraft.levelRenderer.levelRenderState.lastEntityRenderStateCount);
        register("rendering.entities.total", () -> minecraft.level == null ? null : minecraft.level.getEntityCount());

        register("rendering.culling", () -> minecraft.smartCull ? "on" : "off");
        register("rendering.culling.cap", () -> minecraft.smartCull ? "On" : "Off");
        register("rendering.culling.optional", () -> minecraft.smartCull ? null : "off");
        register("rendering.culling.optional.cap", () -> minecraft.smartCull ? null : "Off");

        register("graphics.improved-transparency", () -> minecraft.options.improvedTransparency().get() ? "on" : "off");
        register("graphics.improved-transparency.cap", () -> minecraft.options.improvedTransparency().get() ? "On" : "Off");
        register("graphics.clouds", () -> minecraft.options.cloudStatus().get() == CloudStatus.OFF ? "off" : minecraft.options.cloudStatus().get() == CloudStatus.FAST ? "fast" : "fancy");
        register("graphics.clouds.cap", () -> minecraft.options.cloudStatus().get() == CloudStatus.OFF ? "Off" : minecraft.options.cloudStatus().get() == CloudStatus.FAST ? "Fast" : "Fancy");
        register("graphics.biome-blending.radius", () -> minecraft.options.biomeBlendRadius().get());
        register("graphics.biome-blending.diameter", () -> 1 + 2 * minecraft.options.biomeBlendRadius().get());
        register("graphics.texture-filtering", () -> minecraft.options.textureFiltering().get() == TextureFilteringMethod.NONE ? "none" : minecraft.options.textureFiltering().get() == TextureFilteringMethod.ANISOTROPIC ? "anisotropic " + minecraft.options.maxAnisotropyValue() + "x" : minecraft.options.textureFiltering().get().caption().getString().toLowerCase());
        register("graphics.texture-filtering.cap", () -> minecraft.options.textureFiltering().get() == TextureFilteringMethod.NONE ? "None" : minecraft.options.textureFiltering().get() == TextureFilteringMethod.ANISOTROPIC ? "Anisotropic " + minecraft.options.maxAnisotropyValue() + "x" : cap(minecraft.options.textureFiltering().get().caption().getString()));
        /*? if >26.3-* {*/register("graphics.multi-draw", () -> minecraft.levelRenderer.isChunkRenderingUsingMultiDrawIndirect() ? "on" : "off");
        register("graphics.multi-draw.cap", () -> minecraft.levelRenderer.isChunkRenderingUsingMultiDrawIndirect() ? "On" : "Off");/*?}*/
        /*? if >26.3-* {*/register("graphics.post-effects", () -> minecraft.gameRenderer.getAppliedPostEffects().isEmpty() ? null : minecraft.gameRenderer.getAppliedPostEffects().stream().map(Identifier::toString).collect(Collectors.joining(", ")));/*?}*/

        register("particles.single-quad", () -> entity == null ? null : particlesSingleQuad);
        register("particles.single-quad.optional", () -> entity == null || particlesSingleQuad == 0 ? null : particlesSingleQuad);
        register("particles.item-pickup", () -> entity == null ? null : particlesItemPickup);
        register("particles.item-pickup.optional", () -> entity == null || particlesItemPickup == 0 ? null : particlesItemPickup);
        register("particles.elder-guardian", () -> entity == null ? null : particlesElderGuardian);
        register("particles.elder-guardian.optional", () -> entity == null || particlesElderGuardian == 0 ? null : particlesElderGuardian);
        register("particles.no-render", () -> entity == null ? null : particlesNoRender);
        register("particles.no-render.optional", () -> entity == null || particlesNoRender == 0 ? null : particlesNoRender);
        register("particles.total", () -> entity == null ? null : particlesTotal);
        register("particles.total.optional", () -> entity == null || particlesTotal == 0 ? null : particlesTotal);

        register("simulation.distance", () -> minecraft.level == null ? null : minecraft.level.getServerSimulationDistance());

        register("protocol.version", ColoredText::dim, SharedConstants::getProtocolVersion);
        register("protocol.version.hex", ColoredText::dim, () -> String.format("%08X", SharedConstants.getProtocolVersion()));

        register("resource-pack.version", ColoredText::dim, () -> SharedConstants.getCurrentVersion().packVersion(PackType.CLIENT_RESOURCES).toString());

        register("data-pack.version", ColoredText::dim, () -> SharedConstants.getCurrentVersion().packVersion(PackType.SERVER_DATA).toString());

        register("connection.ping.ms", () -> minecraft.player == null || minecraft.player.connection == null ? null : minecraft.player.connection.getPlayerInfo(minecraft.player.getUUID()).getLatency());
        register("connection.ping.sec", () -> minecraft.player == null || minecraft.player.connection == null ? null : minecraft.player.connection.getPlayerInfo(minecraft.player.getUUID()).getLatency() / 1000D);

        register("packets.sent.avg.sec", () -> minecraft.player == null ? null : minecraft.player.connection.getConnection().getAverageSentPackets());
        register("packets.received.avg.sec", () -> minecraft.player == null ? null : minecraft.player.connection.getConnection().getAverageReceivedPackets());

        register("sounds.buffers.kb", () -> soundCacheCounter.totalSize() / 1000D);
        register("sounds.buffers.kib", () -> soundCacheCounter.totalSize() / 1024D);
        register("sounds.buffers.mb", () -> soundCacheCounter.totalSize() / 1000000D);
        register("sounds.buffers.mib", () -> soundCacheCounter.totalSize() / 1048576D);

        register("memory.heap.initial.kb", () -> heap.getInit() / 1000D);
        register("memory.heap.initial.kib", () -> heap.getInit() / 1024D);
        register("memory.heap.initial.mb", () -> heap.getInit() / 1000000D);
        register("memory.heap.initial.mib", () -> heap.getInit() / 1048576D);
        register("memory.heap.initial.gb", () -> heap.getInit() / 1000000000D);
        register("memory.heap.initial.gib", () -> heap.getInit() / 1073741824D);

        register("memory.heap.used.kb", () -> heap.getUsed() / 1000D);
        register("memory.heap.used.kib", () -> heap.getUsed() / 1024D);
        register("memory.heap.used.mb", () -> heap.getUsed() / 1000000D);
        register("memory.heap.used.mib", () -> heap.getUsed() / 1048576D);
        register("memory.heap.used.gb", () -> heap.getUsed() / 1000000000D);
        register("memory.heap.used.gib", () -> heap.getUsed() / 1073741824D);

        register("memory.heap.committed.kb", () -> heap.getCommitted() / 1000D);
        register("memory.heap.committed.kib", () -> heap.getCommitted() / 1024D);
        register("memory.heap.committed.mb", () -> heap.getCommitted() / 1000000D);
        register("memory.heap.committed.mib", () -> heap.getCommitted() / 1048576D);
        register("memory.heap.committed.gb", () -> heap.getCommitted() / 1000000000D);
        register("memory.heap.committed.gib", () -> heap.getCommitted() / 1073741824D);

        register("memory.heap.max.kb", () -> heap.getMax() / 1000D);
        register("memory.heap.max.kib", () -> heap.getMax() / 1024D);
        register("memory.heap.max.mb", () -> heap.getMax() / 1000000D);
        register("memory.heap.max.mib", () -> heap.getMax() / 1048576D);
        register("memory.heap.max.gb", () -> heap.getMax() / 1000000000D);
        register("memory.heap.max.gib", () -> heap.getMax() / 1073741824D);

        register("memory.heap.free.committed.kb", () -> (heap.getCommitted() - heap.getUsed()) / 1000D);
        register("memory.heap.free.committed.kib", () -> (heap.getCommitted() - heap.getUsed()) / 1024D);
        register("memory.heap.free.committed.mb", () -> (heap.getCommitted() - heap.getUsed()) / 1000000D);
        register("memory.heap.free.committed.mib", () -> (heap.getCommitted() - heap.getUsed()) / 1048576D);
        register("memory.heap.free.committed.gb", () -> (heap.getCommitted() - heap.getUsed()) / 1000000000D);
        register("memory.heap.free.committed.gib", () -> (heap.getCommitted() - heap.getUsed()) / 1073741824D);

        register("memory.heap.free.max.kb", () -> (heap.getMax() - heap.getUsed()) / 1000D);
        register("memory.heap.free.max.kib", () -> (heap.getMax() - heap.getUsed()) / 1024D);
        register("memory.heap.free.max.mb", () -> (heap.getMax() - heap.getUsed()) / 1000000D);
        register("memory.heap.free.max.mib", () -> (heap.getMax() - heap.getUsed()) / 1048576D);
        register("memory.heap.free.max.gb", () -> (heap.getMax() - heap.getUsed()) / 1000000000D);
        register("memory.heap.free.max.gib", () -> (heap.getMax() - heap.getUsed()) / 1073741824D);

        register("memory.heap.used.%.committed", () -> 100D * heap.getUsed() / heap.getCommitted());
        register("memory.heap.used.%.max", () -> 100D * heap.getUsed() / heap.getMax());
        register("memory.heap.committed.%.max", () -> 100D * heap.getCommitted() / heap.getMax());
        register("memory.heap.free.%.committed", () -> 100D - 100D * heap.getUsed() / heap.getCommitted());
        register("memory.heap.free.%.max", () -> 100D - 100D * heap.getUsed() / heap.getMax());

        register("memory.heap.allocation-rate.kb.sec", () -> allocationRateCalculator.bytesAllocatedPerSecond(heap.getUsed()) / 1000D);
        register("memory.heap.allocation-rate.kib.sec", () -> allocationRateCalculator.bytesAllocatedPerSecond(heap.getUsed()) / 1024D);
        register("memory.heap.allocation-rate.mb.sec", () -> allocationRateCalculator.bytesAllocatedPerSecond(heap.getUsed()) / 1000000D);
        register("memory.heap.allocation-rate.mib.sec", () -> allocationRateCalculator.bytesAllocatedPerSecond(heap.getUsed()) / 1048576D);
        register("memory.heap.allocation-rate.gb.sec", () -> allocationRateCalculator.bytesAllocatedPerSecond(heap.getUsed()) / 1000000000D);
        register("memory.heap.allocation-rate.gib.sec", () -> allocationRateCalculator.bytesAllocatedPerSecond(heap.getUsed()) / 1073741824D);

        register("memory.non-heap.initial.kb", () -> nonHeap.getInit() / 1000D);
        register("memory.non-heap.initial.kib", () -> nonHeap.getInit() / 1024D);
        register("memory.non-heap.initial.mb", () -> nonHeap.getInit() / 1000000D);
        register("memory.non-heap.initial.mib", () -> nonHeap.getInit() / 1048576D);
        register("memory.non-heap.initial.gb", () -> nonHeap.getInit() / 1000000000D);
        register("memory.non-heap.initial.gib", () -> nonHeap.getInit() / 1073741824D);

        register("memory.non-heap.used.kb", () -> nonHeap.getUsed() / 1000D);
        register("memory.non-heap.used.kib", () -> nonHeap.getUsed() / 1024D);
        register("memory.non-heap.used.mb", () -> nonHeap.getUsed() / 1000000D);
        register("memory.non-heap.used.mib", () -> nonHeap.getUsed() / 1048576D);
        register("memory.non-heap.used.gb", () -> nonHeap.getUsed() / 1000000000D);
        register("memory.non-heap.used.gib", () -> nonHeap.getUsed() / 1073741824D);

        register("memory.non-heap.committed.kb", () -> nonHeap.getCommitted() / 1000D);
        register("memory.non-heap.committed.kib", () -> nonHeap.getCommitted() / 1024D);
        register("memory.non-heap.committed.mb", () -> nonHeap.getCommitted() / 1000000D);
        register("memory.non-heap.committed.mib", () -> nonHeap.getCommitted() / 1048576D);
        register("memory.non-heap.committed.gb", () -> nonHeap.getCommitted() / 1000000000D);
        register("memory.non-heap.committed.gib", () -> nonHeap.getCommitted() / 1073741824D);

        register("memory.non-heap.max.kb", () -> nonHeap.getMax() < 0 ? Double.POSITIVE_INFINITY : nonHeap.getMax() / 1000D);
        register("memory.non-heap.max.kib", () -> nonHeap.getMax() < 0 ? Double.POSITIVE_INFINITY : nonHeap.getMax() / 1024D);
        register("memory.non-heap.max.mb", () -> nonHeap.getMax() < 0 ? Double.POSITIVE_INFINITY : nonHeap.getMax() / 1000000D);
        register("memory.non-heap.max.mib", () -> nonHeap.getMax() < 0 ? Double.POSITIVE_INFINITY : nonHeap.getMax() / 1048576D);
        register("memory.non-heap.max.gb", () -> nonHeap.getMax() < 0 ? Double.POSITIVE_INFINITY : nonHeap.getMax() / 1000000000D);
        register("memory.non-heap.max.gib", () -> nonHeap.getMax() < 0 ? Double.POSITIVE_INFINITY : nonHeap.getMax() / 1073741824D);

        register("memory.non-heap.free.committed.kb", () -> (nonHeap.getCommitted() - nonHeap.getUsed()) / 1000D);
        register("memory.non-heap.free.committed.kib", () -> (nonHeap.getCommitted() - nonHeap.getUsed()) / 1024D);
        register("memory.non-heap.free.committed.mb", () -> (nonHeap.getCommitted() - nonHeap.getUsed()) / 1000000D);
        register("memory.non-heap.free.committed.mib", () -> (nonHeap.getCommitted() - nonHeap.getUsed()) / 1048576D);
        register("memory.non-heap.free.committed.gb", () -> (nonHeap.getCommitted() - nonHeap.getUsed()) / 1000000000D);
        register("memory.non-heap.free.committed.gib", () -> (nonHeap.getCommitted() - nonHeap.getUsed()) / 1073741824D);

        register("memory.non-heap.free.max.kb", () -> (nonHeap.getMax() - nonHeap.getUsed()) / 1000D);
        register("memory.non-heap.free.max.kib", () -> (nonHeap.getMax() - nonHeap.getUsed()) / 1024D);
        register("memory.non-heap.free.max.mb", () -> (nonHeap.getMax() - nonHeap.getUsed()) / 1000000D);
        register("memory.non-heap.free.max.mib", () -> (nonHeap.getMax() - nonHeap.getUsed()) / 1048576D);
        register("memory.non-heap.free.max.gb", () -> (nonHeap.getMax() - nonHeap.getUsed()) / 1000000000D);
        register("memory.non-heap.free.max.gib", () -> (nonHeap.getMax() - nonHeap.getUsed()) / 1073741824D);

        register("memory.non-heap.used.%.committed", () -> 100D * nonHeap.getUsed() / nonHeap.getCommitted());
        register("memory.non-heap.used.%.max", () -> nonHeap.getMax() < 0 ? 0 : 100D * nonHeap.getUsed() / nonHeap.getMax());
        register("memory.non-heap.committed.%.max", () -> nonHeap.getMax() < 0 ? 0 : 100D * nonHeap.getCommitted() / nonHeap.getMax());
        register("memory.non-heap.free.%.committed", () -> 100D - 100D * nonHeap.getUsed() / nonHeap.getCommitted());
        register("memory.non-heap.free.%.max", () -> nonHeap.getMax() < 0 ? Double.POSITIVE_INFINITY : 100D - 100D * nonHeap.getUsed() / nonHeap.getMax());
    }
}
