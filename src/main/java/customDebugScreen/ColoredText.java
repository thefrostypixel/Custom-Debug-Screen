package customDebugScreen;

import net.minecraft.network.chat.Component;

import java.util.List;

public class ColoredText {
    private static final double dim = 0xE0 / 255D;

    public static ColoredText bright(int color, String text) {
        return text == null ? null : new ColoredText(color, text);
    }
    public static ColoredText dim(int color, String text) {return text == null ? null : new ColoredText(color & 0xFF000000 | (int) ((color >> 16 & 0xFF) * dim) << 16 | (int) ((color >> 8 & 0xFF) * dim) << 8 | (int) ((color & 0xFF) * dim), text);}
    public static ColoredText error(String text) {
        return text == null ? null : new ColoredText(0xFFFF0201, text);
    }
    public static ColoredText bool(int color, Boolean bool) {
        return bool == null ? null : new ColoredText(Config.coloredBooleans ? bool ? 0xFF00FF00 : 0xFFFF0201 : color, Boolean.toString(bool));
    }

    private ColoredText(int color, String text) {
        this.color = color;
        this.text = text;
    }

    public final int color;
    public final String text;

    public Component component() {
        return Component.literal(text).withColor(color);
    }
    public List<Component> components() {
        return List.of(Component.literal(text).withColor(color));
    }
}
