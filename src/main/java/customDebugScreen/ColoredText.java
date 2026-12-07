package customDebugScreen;

import net.minecraft.network.chat.Component;

import java.util.List;

public class ColoredText {
    public final String text;
    public final int color;

    private ColoredText(String text, int color) {
        this.text = text;
        this.color = color;
    }

    public static ColoredText bright(String text) {
        return text == null ? null : new ColoredText(text, 0xFFFFFFFF);
    }
    public static ColoredText dim(String text) {
        return text == null ? null : new ColoredText(text, 0xFFE0E0E0);
    }
    public static ColoredText error(String text) {
        return text == null ? null : new ColoredText(text, 0xFFFF0201);
    }
    public static ColoredText bool(Boolean bool) {
        return bool == null ? null : Config.coloredBooleans.bool ? new ColoredText(Boolean.toString(bool), bool ? 0xFF00FF00 : 0xFFFF0201) : bright(Boolean.toString(bool));
    }

    public Component component() {
        return Component.literal(text).withColor(color);
    }
    public List<Component> components() {
        return List.of(Component.literal(text).withColor(color));
    }
}
