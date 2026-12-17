package customDebugScreen;

/*? if >26.3-* {*/import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;/*?}*/

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Generators {
    public static final List<String> generators = new ArrayList<>();
    private static final Map<String, Function<Integer, List<DebugGroup.Baked.Named>>> bakers = new HashMap<>();

    public static void register(String generator, Function<Integer, List<DebugGroup.Baked.Named>> baker) {
        generators.add(generator);
        bakers.put(generator, baker);
    }

    public static boolean exists(String generator) {
        return bakers.containsKey(generator);
    }

    public static List<DebugGroup.Baked.Named> bake(String generator, int color) {
        try {
            return bakers.get(generator).apply(color);
        } catch (Throwable error) {
            throw new RuntimeException("Tried to bake " + generator + " but only had " + generators);
        }
    }

    static {
        register("chunkGen", color -> {
            List<DebugGroup.Baked.Named> named = new ArrayList<>();
            if (Variables.entity != null && Variables.serverLevel != null) {
                /*? if >26.3-* {*/SamplerContext samplerContext = SamplerContext.builder().enableCaches().build();/*?}*/
                /*? if <26.4-* {*/
                /*List<String> lines = new ArrayList<>();
                Variables.serverLevel.getChunkSource().getGenerator().addDebugScreenInfo(lines, Variables.serverLevel.getChunkSource().randomState(), Variables.entity.blockPosition()/^? if >26.3-* {^/, samplerContext/^?}^/);
                Variables.serverLevel.getChunkSource().getGenerator().getBiomeSource().addDebugInfo(lines, Variables.entity.blockPosition(), Variables.serverLevel.getChunkSource().randomState()./^? if <26.3-* {^//^sampler()^//^?} else {^/createClimateSampler(samplerContext)/^?}^/);
                named = lines.stream().map(line -> new DebugGroup.Baked.Named(line.split(":", 2)[0], ColoredText.bright(color, line.split(":", 2)[1]).components())).collect(Collectors.toList());
                *//*?} else {*/
                Variables.serverLevel.getChunkSource().getGenerator().addDebugScreenInfo((key, value) -> named.add(new DebugGroup.Baked.Named(key, ColoredText.bright(color, value).components())), Variables.serverLevel.getChunkSource().randomState(), Variables.entity.blockPosition(), samplerContext);
                Variables.serverLevel.getChunkSource().getGenerator().getBiomeSource().addDebugInfo((key, value) -> named.add(new DebugGroup.Baked.Named(key, ColoredText.bright(color, value).components())), Variables.entity.blockPosition(), Variables.serverLevel.getChunkSource().randomState().createClimateSampler(samplerContext));
                /*?}*/
            }
            return named;
        });
        register("targetBlockState", color -> {
            if (Variables.targetBlock != null) {
                return Variables.targetBlockState.getValues().map(entry -> new DebugGroup.Baked.Named(entry.property().getName(), (entry.value() instanceof Boolean ? ColoredText.bool(color, (Boolean) entry.value()) : ColoredText.bright(color, entry.valueName())).components())).collect(Collectors.toList());
            }
            return new ArrayList<>();
        });
        register("targetFluidState", color -> {
            if (Variables.targetFluid != null) {
                return Variables.targetFluidState.getValues().map(entry -> new DebugGroup.Baked.Named(entry.property().getName(), (entry.value() instanceof Boolean ? ColoredText.bool(color, (Boolean) entry.value()) : ColoredText.bright(color, entry.valueName())).components())).collect(Collectors.toList());
            }
            return new ArrayList<>();
        });
    }
}
