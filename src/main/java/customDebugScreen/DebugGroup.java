package customDebugScreen;

import com.google.gson.*;
import com.google.gson.annotations.JsonAdapter;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class DebugGroup {
    public DebugGroup() {}
    public DebugGroup(String title) {
        this.title = title;
    }
    public DebugGroup(int color) {
        this.color = color;
    }
    public DebugGroup(String title, int color) {
        this.title = title;
        this.color = color;
    }

    public String title = "";
    public DebugGroup title(String title) {
        this.title = title;
        return this;
    }

    public int color = 0;
    public DebugGroup color(int color) {
        this.color = color;
        return this;
    }
    public int titleColor() {
        return Config.color != Config.Color.Title && Config.color != Config.Color.Text || color == 0 ? 0xFFFFFFFF : color;
    }
    public int textColor() {
        return Config.color != Config.Color.Text || color == 0 ? 0xFFFFFFFF : color;
    }

    public boolean pinned = false;
    public DebugGroup pinned(boolean pinned) {
        this.pinned = pinned;
        return this;
    }

    public List<Entry> entries = new ArrayList<>();

    public DebugGroup plain(String text) {
        entries.add(new Entry.Plain(text));
        return this;
    }
    public DebugGroup named(String name, String value) {
        entries.add(new Entry.Named(name, value));
        return this;
    }
    public DebugGroup generator(Entry.Generator generator) {
        entries.add(generator);
        return this;
    }
    public DebugGroup renderer(Entry.Renderer renderer) {
        entries.add(renderer);
        return this;
    }

    @JsonAdapter(Entry.Adapter.class)
    public static abstract class Entry {
        public static class Plain extends Entry {
            public Plain(String text) {
                text(text);
            }

            private final DynamicText text = new DynamicText();
            public Plain text(String text) {
                this.text.text(text);
                return this;
            }
            public String text() {
                return text.text();
            }

            @Override public Plain clone() {
                return new Plain(text.text());
            }
        }

        public static class Named extends Entry {
            public Named(String name, String value) {
                this.name = name;
                value(value);
            }

            private String name;
            public Named name(String name) {
                this.name = name;
                return this;
            }
            public String name() {
                return name;
            }

            private final DynamicText value = new DynamicText();
            public Named value(String value) {
                this.value.text(value);
                return this;
            }
            public String value() {
                return value.text();
            }

            @Override public Named clone() {
                return new Named(name, value.text());
            }
        }

        public static class Generator extends Entry {
            public Generator(String generator) {
                this.generator = generator;
            }

            public String generator;

            @Override public Generator clone() {
                return this;
            }
        }

        public static class Renderer extends Entry {
            public Renderer(String renderer) {
                this.renderer = renderer;
            }

            public String renderer;

            public static class Size {
                public int width;
                public int height;

                public Size(int diameter) {
                    width = height = diameter;
                }
                public Size(int width, int height) {
                    this.width = width;
                    this.height = height;
                }
            }

            @Override public Renderer clone() {
                return this;
            }
        }

        @Override public abstract Entry clone();

        public static class Adapter implements JsonSerializer<Entry>, JsonDeserializer<Entry> {
            @Override
            public JsonElement serialize(Entry src, Type typeOfSrc, JsonSerializationContext context) {
                JsonObject obj = new JsonObject();
                if (src instanceof Plain plain) {
                    obj.addProperty("text", plain.text());
                } else if (src instanceof Named named) {
                    obj.addProperty("name", named.name);
                    obj.addProperty("value", named.value());
                } else if (src instanceof Generator generator) {
                    obj.addProperty("generator", generator.generator);
                } else if (src instanceof Renderer renderer) {
                    obj.addProperty("renderer", renderer.renderer);
                }
                return obj;
            }

            @Override
            public Entry deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
                JsonObject obj = json.getAsJsonObject();
                try {
                    if (obj.has("text")) {
                        return new Plain(obj.get("text").getAsString());
                    } else if (obj.has("name") && obj.has("value")) {
                        return new Named(obj.get("name").getAsString(), obj.get("value").getAsString());
                    } else if (obj.has("generator")) {
                        return new Generator(obj.get("generator").getAsString());
                    } else if (obj.has("renderer")) {
                        return new Generator(obj.get("renderer").getAsString());
                    }
                } catch (Throwable error) {
                    throw  new JsonParseException(error);
                }
                throw new JsonParseException("Could not determine type of object.");
            }
        }
    }

    private record Parsed(String text, boolean variable) {}

    public List<Baked> bake() {
        List<Baked> baked = new ArrayList<>();
        for (Entry content : entries) {
            if (content instanceof Entry.Plain plain) {
                List<Component> text = plain.text.lines(textColor());
                if (!text.isEmpty()) {
                    baked.add(new Baked.Plain(text));
                }
            } else if (content instanceof Entry.Named named) {
                List<Component> value = named.value.lines(textColor());
                if (!value.isEmpty()) {
                    baked.add(new Baked.Named(named.name, value));
                }
            } else if (content instanceof Entry.Generator generator) {
                if (Generators.exists(generator.generator)) {
                    baked.addAll(Generators.bake(generator.generator, textColor()));
                }
            } else if (content instanceof Entry.Renderer renderer) {
                if (Renderers.exists(renderer.renderer)) {
                    Entry.Renderer.Size size = Renderers.size(renderer.renderer);
                    if (size != null) {
                        baked.add(new Baked.Renderer(renderer, size));
                    }
                }
            }
        }
        return baked;
    }

    public static class Baked {
        public static class Plain extends Baked {
            public Plain(List<Component> text) {
                this.text = text;
            }

            public final List<Component> text;
        }

        public static class Named extends Baked {
            public Named(String name, List<Component> value) {
                this.name = name;
                this.value = value;
            }

            public final String name;
            public final List<Component> value;
        }

        public static class Renderer extends Baked {
            public Renderer(Entry.Renderer renderer, Entry.Renderer.Size size) {
                this.renderer = renderer;
                this.size = size;
            }

            private final Entry.Renderer renderer;
            public final Entry.Renderer.Size size;
            public void render(GuiGraphicsExtractor graphics, int x, int y) {
                Renderers.draw(renderer.renderer,graphics, x, y, size);
            }
        }
    }

    @Override public DebugGroup clone() {
        DebugGroup clone = new DebugGroup(title, color);
        for (Entry content : entries) {
            clone.entries.add(content.clone());
        }
        return clone;
    }

    public enum Side {
        Left("left", () -> Config.left), Right("right", () -> Config.right);

        Side(String name, Supplier<List<DebugGroup>> groups) {
            this.name = name;
            this.groups = groups;
        }

        final String name;
        final Supplier<List<DebugGroup>> groups;
    }
}
