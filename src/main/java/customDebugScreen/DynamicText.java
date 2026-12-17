package customDebugScreen;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

public class DynamicText {
    public DynamicText() {
        text = "";
    }
    public DynamicText(String text) {
        text(text);
    }

    private String text;
    public String text() {
        return text;
    }
    public DynamicText text(String text) {
        this.text = text;
        List<List<Object>> stack = new ArrayList<>();
        stack.add(new ArrayList<>());
        String previous = null;
        StringBuilder current = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            if (i + 1 < text.length() && text.charAt(i) == '\\') {
                current.append(text.charAt(++i));
            } else if (previous == null && text.charAt(i) == '{') {
                previous = current.toString();
                current = new StringBuilder();
            } else if (previous != null && text.charAt(i) == '}') {
                if (!previous.isEmpty()) {
                    stack.getLast().add(previous);
                }
                String key = current.toString();
                int mode = 1;
                int precision = 0;
                for (int j = 0; j < key.length(); j++) {
                    if (key.charAt(j) == '_' || key.charAt(j) == '#' || key.charAt(j) == '^') {
                        mode = key.charAt(j) == '_' ? 0 : key.charAt(j) == '#' ? 1 : 2;
                        try {
                            precision = Integer.parseInt(key.substring(j + 1));
                        } catch (Throwable error) {}
                        key = key.substring(0, j);
                        break;
                    }
                }
                stack.getLast().add(new Variable(key, formatters[mode][precision]));
                previous = null;
                current = new StringBuilder();
            } else if (previous == null && text.charAt(i) == '[') {
                if (!current.isEmpty()) {
                    stack.getLast().add(current.toString());
                    current = new StringBuilder();
                }
                stack.add(new ArrayList<>());
            } else if (previous == null && 1 < stack.size() && text.charAt(i) == ']') {
                if (!current.isEmpty()) {
                    stack.getLast().add(current.toString());
                    current = new StringBuilder();
                }
                List<Object> items = stack.removeLast();
                stack.getLast().add(items);
            } else {
                current.append(text.charAt(i));
            }
        }
        if (previous != null) {
            stack.getLast().add(previous + "{" + current);
        } else if (!current.isEmpty()) {
            stack.getLast().add(current.toString());
        }
        while (1 < stack.size()) {
            List<Object> items = stack.removeLast();
            stack.getLast().add("[");
            stack.getLast().add(items);
        }
        parsed.clear();
        parsed.addAll(stack.getFirst());
        return this;
    }

     private final List<Object> parsed = new ArrayList<>();
    public List<Component> lines(int color) {
        List<Component> lines = new ArrayList<>();
        addItems(lines, parsed, color);
        return lines;
    }
    private static void addItems(List<Component> lines, List<Object> parsed, int color) {
        List<Component> components = new ArrayList<>();
        for (Object item : parsed) {
            if (item instanceof List<?>) {
                addItems(components, (List<Object>) item, color);
            } else {
                ColoredText text = item instanceof Variable(String key, Function<Number, String> numberFormatter) ? Variables.resolve(key, numberFormatter, color) : ColoredText.dim(color, (String) item);
                if (text == null) {
                    return;
                }
                String[] itemLines = text.text.split("\n");
                for (int i = 0; i < itemLines.length; i++) {
                    if (i == 0 && !components.isEmpty()) {
                        ((MutableComponent) components.getLast()).append(Component.literal(itemLines[0]).withColor(text.color));
                    } else {
                        components.add(Component.literal(itemLines[i]).withColor(text.color));
                    }
                }
            }
        }
        if (!components.isEmpty()) {
            if (!lines.isEmpty()) {
                ((MutableComponent) lines.getLast()).append(components.removeFirst());
            }
            lines.addAll(components);
        }
    }

    private record Variable(String key, Function<Number, String> numberFormatter) {}

    private static final Function<Number, String>[][] formatters = new Function[3][11];

    static {
        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(Locale.ROOT);
        for (int mode = 0; mode < 3; mode++) {
            for (int precision = 0; precision <= 10; precision++) {
                DecimalFormat format = new DecimalFormat(precision < 1 ? "0" : "0." + "0".repeat(precision), symbols);
                format.setRoundingMode(mode == 0 ? RoundingMode.FLOOR : mode == 1 ? RoundingMode.CEILING : RoundingMode.HALF_UP);
                String minus0 = precision < 1 ? "-0" : "-0." + "0".repeat(Math.min(precision, 10));
                formatters[mode][precision] = number -> {
                    String string = format.format(number);
                    if (minus0.equals(string)) {
                        return string.substring(1);
                    }
                    return string;
                };
            }
        }
    }
}
