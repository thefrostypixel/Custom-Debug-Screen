package customDebugScreen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.Zone;

import java.util.*;

public class DebugScreenRenderer {
    public static void render(GuiGraphicsExtractor graphics, int screenWidth, int screenHeight, boolean all) {
        try (Zone zone = Profiler.get().zone("prepare")) {
            Variables.prepare();
        }

        Font font = Minecraft.getInstance().font;

        int leftY = 1;
        int rightY = 1;

        int leftIndex = 0;
        int rightIndex = 0;

        List<DebugGroup> left = all ? Config.left : Config.left.stream().filter(group -> group.pinned).toList();
        List<DebugGroup> right = all ? Config.right : Config.right.stream().filter(group -> group.pinned).toList();

        if (Config.redistribution != Config.Redistribution.Balance) {
            while (leftIndex < left.size()) {
                DebugGroup group = left.get(leftIndex++);
                List<DebugGroup.Baked> contents = group.bake();
                if (!contents.isEmpty()) {
                    DebugScreenRenderer renderer = new DebugScreenRenderer(group, contents);
                    if (Config.redistribution == Config.Redistribution.WhenOverflowing && screenHeight < leftY + renderer.height) {
                        leftIndex--;
                        break;
                    }
                    leftY = renderer.render(graphics, screenWidth, leftY, DebugGroup.Side.Left) + font.lineHeight;
                }
            }
            while (rightIndex < right.size()) {
                DebugGroup group = right.get(rightIndex++);
                List<DebugGroup.Baked> contents = group.bake();
                if (!contents.isEmpty()) {
                    DebugScreenRenderer renderer = new DebugScreenRenderer(group, contents);
                    if (Config.redistribution == Config.Redistribution.WhenOverflowing && screenHeight < rightY + renderer.height) {
                        rightIndex--;
                        break;
                    }
                    rightY = renderer.render(graphics, screenWidth, rightY, DebugGroup.Side.Right) + font.lineHeight;
                }
            }
            while (leftIndex < left.size() || rightIndex < right.size()) {
                DebugGroup group;
                if (leftY <= rightY && leftIndex < left.size() || rightIndex == right.size()) {
                    group = left.get(leftIndex++);
                } else {
                    group = right.get(rightIndex++);
                }
                List<DebugGroup.Baked> contents = group.bake();
                if (!contents.isEmpty()) {
                    if (leftY <= rightY) {
                        leftY = new DebugScreenRenderer(group, contents).render(graphics, screenWidth, leftY, DebugGroup.Side.Left) + font.lineHeight;
                    } else {
                        rightY = new DebugScreenRenderer(group, contents).render(graphics, screenWidth, rightY, DebugGroup.Side.Right) + font.lineHeight;
                    }
                }
            }
        }
    }

    public DebugGroup group;
    private final List<DebugGroup.Baked> contents;

    private final boolean groupedAlignment;
    private final boolean groupedBackground;
    private final boolean individualBackground;
    private final boolean noBackground;

    private final Font font;

    private final int titleWidth;

    private int width;
    private int height;

    private final int[][] plainWidths;

    private final int namedGap;
    private int namedNamesWidth;
    private final int[] namedWidths;
    private final int[] namedNameWidths;
    private final int[][] namedValueWidths;

    private DebugScreenRenderer(DebugGroup group, List<DebugGroup.Baked> contents) {
        try (Zone zone = Profiler.get().zone("layout")) {
            this.group = group;
            this.contents = contents;

            groupedAlignment = Config.alignment == Config.Alignment.Grouped;
            groupedBackground = groupedAlignment ? Config.groupedBackgrounds == Config.GroupedBackgrounds.Grouped : Config.individualBackgrounds == Config.IndividualBackgrounds.Grouped;
            individualBackground = Config.alignment == Config.Alignment.Individual && Config.individualBackgrounds == Config.IndividualBackgrounds.Individual;
            noBackground = groupedAlignment ? Config.groupedBackgrounds == Config.GroupedBackgrounds.None : Config.individualBackgrounds == Config.IndividualBackgrounds.None;

            font = Minecraft.getInstance().font;

            titleWidth = Config.titles ? font.width(group.title) : 0;

            width = titleWidth + 5;
            height = titleWidth > 0 ? font.lineHeight : 0;

            plainWidths = new int[contents.size()][];

            namedGap = font.width(": ");
            namedNamesWidth = 0;
            int namedValuesWidth = 0;
            namedWidths = new int[contents.size()];
            namedNameWidths = new int[contents.size()];
            int[] namedValuesWidths = new int[contents.size()];
            namedValueWidths = new int[contents.size()][];

            for (int i = 0; i < contents.size(); i++) {
                if (contents.get(i) instanceof DebugGroup.Baked.Plain plain) {
                    plainWidths[i] = new int[plain.text.size()];
                    for (int j = 0; j < plainWidths[i].length; j++) {
                        width = Math.max(width, plainWidths[i][j] = font.width(plain.text.get(j)) + 1);
                    }
                    height += plainWidths[i].length * font.lineHeight;
                } else if (contents.get(i) instanceof DebugGroup.Baked.Named named) {
                    namedNamesWidth = Math.max(namedNamesWidth, namedNameWidths[i] = font.width(named.name));

                    namedValueWidths[i] = new int[named.value.size()];
                    for (int j = 0; j < namedValueWidths[i].length; j++) {
                        namedValuesWidths[i] = Math.max(namedValuesWidths[i], namedValueWidths[i][j] = font.width(named.value.get(j)));
                    }
                    namedValuesWidth = Math.max(namedValuesWidth, namedValuesWidths[i]);
                    height += namedValueWidths[i].length * font.lineHeight;

                    width = Math.max(width, namedWidths[i] = namedNameWidths[i] + namedGap + namedValuesWidths[i] + 1);
                } else if (contents.get(i) instanceof DebugGroup.Baked.Renderer customRenderer) {
                    width = Math.max(width, customRenderer.size.width + 2);
                    height += customRenderer.size.height + 2;
                }
            }

            if (groupedAlignment) {
                width = Math.max(width, namedNamesWidth + namedGap + namedValuesWidth + 1);
            }
        }
    }

    private int render(GuiGraphicsExtractor graphics, int scaledScreenWidth, int y, DebugGroup.Side side) {
        try (Zone zone = Profiler.get().zone("render")) {
            int titleBackground = 0x90303030;
            int contentBackground = 0x90505050;

            boolean isLeft = side == DebugGroup.Side.Left;

            if (Config.color == Config.Color.Line) {
                int x = isLeft ? 0 : scaledScreenWidth - 1;
                graphics.fill(x, y, x + 1, y + height, group.color);
            }

            int left = isLeft ? 1 : scaledScreenWidth - width - 1;
            int right = left + width;
            if (titleWidth > 0) {
                if (groupedBackground) {
                    graphics.fill(left, y, right, y + font.lineHeight, titleBackground);
                } else if (individualBackground) {
                    int x = isLeft ? left : right - titleWidth - 5;
                    graphics.fill(x, y, x + titleWidth + 5, y + font.lineHeight, titleBackground);
                }
                graphics.text(font, group.title, groupedAlignment || isLeft ? left + 3 : right - titleWidth - 2, y + 1, group.titleColor(), noBackground);
                y += font.lineHeight;
            }

            if (groupedBackground) {
                graphics.fill(left, y, right, y + height - (titleWidth > 0 ? font.lineHeight : 0), contentBackground);
            }

            for (int i = 0; i < contents.size(); i++) {
                if (contents.get(i) instanceof DebugGroup.Baked.Plain plain) {
                    for (int j = 0; j < plain.text.size(); j++) {
                        if (individualBackground) {
                            int x = isLeft ? left : right - plainWidths[i][j];
                            graphics.fill(x, y, x + plainWidths[i][j], y + font.lineHeight, contentBackground);
                        }
                        graphics.text(font, plain.text.get(j), groupedAlignment || isLeft ? left + 1 : right - plainWidths[i][j] + 1, y + 1, group.textColor(), noBackground);
                        y += font.lineHeight;
                    }
                } else if (contents.get(i) instanceof DebugGroup.Baked.Named named) {
                    if (groupedAlignment) {
                        graphics.text(font, named.name + ":", left + namedNamesWidth - namedNameWidths[i] + 1, y + 1, group.textColor(), noBackground);
                        for (int j = 0; j < named.value.size(); j++) {
                            graphics.text(font, named.value.get(j), left + namedNamesWidth + namedGap + 1, y + 1, group.textColor(), noBackground);
                            y += font.lineHeight;
                        }
                    } else {
                        int x = isLeft ? left : right - namedWidths[i];
                        if (individualBackground) {
                            if (isLeft) {
                                graphics.fill(left, y, x + namedNameWidths[i] + namedGap + namedValueWidths[i][0] + 1, y + font.lineHeight, contentBackground);
                            } else {
                                graphics.fill(x, y, right, y + font.lineHeight, contentBackground);
                            }
                        }
                        graphics.text(font, named.name + ":", x + 1, y + 1, group.textColor(), noBackground);
                        x += namedNameWidths[i] + namedGap;
                        for (int j = 0; j < named.value.size(); j++) {
                            if (j > 0 && individualBackground) {
                                if (isLeft) {
                                    graphics.fill(left, y, x + namedValueWidths[i][j] + 1, y + font.lineHeight, contentBackground);
                                } else {
                                    graphics.fill(x, y, right, y + font.lineHeight, contentBackground);
                                }
                            }
                            graphics.text(font, named.value.get(j), x + 1, y + 1, group.textColor(), noBackground);
                            y += font.lineHeight;
                        }
                    }
                } else if (contents.get(i) instanceof DebugGroup.Baked.Renderer customRenderer) {
                    if (individualBackground) {
                        int x = isLeft ? left : right - customRenderer.size.width - 2;
                        graphics.fill(x, y, x + customRenderer.size.width + 2, y + customRenderer.size.height + 2, contentBackground);
                    }
                    customRenderer.render(graphics, left + 1, y + 1);
                    y += customRenderer.size.height + 2;
                }
            }

            return y;
        }
    }
}
