package customDebugScreen;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang./*? if <26.3-* {*//*blaze3d*//*?} else {*/renderpearl.api/*?}*/.textures.FilterMode;
import it.unimi.dsi.fastutil.longs.LongCollection;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.client.Minecraft;
/*? if >26.2-* {*/import net.minecraft.client.RotatingSectionStorage;/*?}*/
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ChunkLevel;
import net.minecraft.server.level.progress.ChunkLoadStatusView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public class Renderers {
    public static final List<String> renderers = new ArrayList<>();
    private static final Map<String, Supplier<DebugGroup.Entry.Renderer.Size>> sizers = new HashMap<>();
    private static final Map<String, Drawer> drawers = new HashMap<>();

    public static void register(String renderer, Supplier<DebugGroup.Entry.Renderer.Size> sizer, Drawer drawer) {
        renderers.add(renderer);
        sizers.put(renderer, sizer);
        drawers.put(renderer, drawer);
    }

    public static boolean exists(String renderer) {
        return sizers.containsKey(renderer);
    }

    public static DebugGroup.Entry.Renderer.Size size(String renderer) {
        return sizers.get(renderer).get();
    }

    public static void draw(String renderer, GuiGraphicsExtractor graphics, int x, int y, DebugGroup.Entry.Renderer.Size size) {
        drawers.get(renderer).accept(graphics, x, y, size);
    }

    public interface Drawer {
        void accept(GuiGraphicsExtractor graphics, int x, int y, DebugGroup.Entry.Renderer.Size size);
    }

    static {
        register("chunkLoadStatus", () -> {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.getSingleplayerServer() != null && minecraft.player != null) {
                ChunkLoadStatusView statusView = minecraft.getSingleplayerServer().createChunkLoadStatusView(16 + ChunkLevel.RADIUS_AROUND_FULL_CHUNK);
                statusView.moveTo(minecraft.player.level().dimension(), minecraft.player.chunkPosition());
                return new ChunkLoadStatusSize(statusView);
            }
            return null;
        }, (graphics, x, y, size) -> LevelLoadingScreen.extractChunksForRendering(graphics, x + size.width / 2, y + size.height / 2, 3, 2, ((ChunkLoadStatusSize) size).statusView/*? if >26.4-* {*/, true/*?}*/));
        /*? if >26.2-* {*/register("chunkRendering", () -> {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.getCameraEntity() != null && minecraft.levelRenderer.viewArea() != null) {
                return new DebugGroup.Entry.Renderer.Size(10 * minecraft.levelRenderer.viewArea().sections.radius() + 5);
            }
            return null;
        }, (graphics, x, y, size) -> {
            LongCollection rendered = new LongOpenHashSet();
            for (SectionRenderDispatcher.RenderSection section : Minecraft.getInstance().levelRenderer.visibleSections()) {
                rendered.add(SectionPos.getZeroNode(section.getSectionNode()));
            }
            RotatingSectionStorage<SectionRenderDispatcher.RenderSection> sections = Minecraft.getInstance().levelRenderer.viewArea().sections;
            int centerX = sections.centerSectionPos().x();
            int centerZ = sections.centerSectionPos().z();
            for (int chunkX = -sections.radius(); chunkX <= sections.radius(); chunkX++) {
                for (int chunkZ = -sections.radius(); chunkZ <= sections.radius(); chunkZ++) {
                    int x0 = x + 5 * (sections.radius() + chunkX);
                    int y0 = y + 5 * (sections.radius() + chunkZ);
                    if (rendered.contains(SectionPos.getZeroNode(centerX + chunkX, centerZ + chunkZ))) {
                        graphics.fill(x0, y0, x0 + 5, y0 + 5, 0xFFFFFFFF);
                    }
                    int color = 0;
                    for (int chunkY = sections.maxY(); chunkY >= sections.minY(); chunkY--) {
                        SectionRenderDispatcher.RenderSection section = sections.getValue(centerX + chunkX, chunkY, centerZ + chunkZ);
                        if (section != null) {
                            if (section.getSectionMesh().hasRenderableLayers()) {
                                color = 0xFF00FF00;
                                break;
                            } else if (/*? if <26.4-* {*//*section.lastCompileTask != null*//*?} else {*/section.hasCompileTaskScheduled()/*?}*/) {
                                color = 0xFFFFFF00;
                            }
                        }
                    }
                    graphics.fill(x0 + 1, y0 + 1, x0 + 4, y0 + 4, color != 0 ? color : Minecraft.getInstance().level.getChunk(centerX + chunkX, centerZ + chunkZ).isEmpty() ? 0xFFFF0000 : Minecraft.getInstance().level.getLightEngine().lightOnInColumn(SectionPos.getZeroNode(centerX + chunkX, centerZ + chunkZ)) ? 0xFF000000 : 0xFFFFCCCC);
                }
            }
        });/*?}*/
        register("lightmap", () -> new DebugGroup.Entry.Renderer.Size(64), (graphics, x, y, size) -> graphics.blit(Minecraft.getInstance().gameRenderer.levelLightmap(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST), x, y, x + size.width, y + size.height, 0, 1, 1, 0));
    }

    private static class ChunkLoadStatusSize extends DebugGroup.Entry.Renderer.Size {
        public final ChunkLoadStatusView statusView;

        public ChunkLoadStatusSize(ChunkLoadStatusView statusView) {
            super(10 * statusView.radius() + 5);
            this.statusView = statusView;
        }
    }
}
