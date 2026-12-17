package customDebugScreen;

import frostyLib.option.*;
import frostyLib.util.TranslationPath;
import frostyLib.widget.*;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.*;
import java.util.stream.IntStream;

public class ConfigScreen extends TabbedOptionListScreen {
    public LabeledOption groupedBackgrounds;
    public CycleButtonWidget<Config.GroupedBackgrounds> groupedBackgroundsButton;
    public LabeledOption individualBackgrounds;
    public CycleButtonWidget<Config.IndividualBackgrounds> individualBackgroundsButton;
    public CycleButtonWidget<Config.Color> colorButton;

    public Map<String, VisualizerOption> visualizerOptions = new HashMap<>();

    public final Screen parent;

    public ConfigScreen(Screen parent) {
        super(this.parent = parent, "customDebugScreen");

        Tab appearance = trailingTab().translatableLabel("customDebugScreen.appearance");
        appearance.options.add(new LabeledOption()
            .translatableLabel("customDebugScreen.alignment")
            .translatableDescription("customDebugScreen.alignment.description")
            .add(CycleButtonWidget
                .ofSelected(Config.alignment)
                .onCycle(selected -> {
                    if (Config.alignment == Config.Alignment.Individual && selected == Config.Alignment.Grouped) {
                        groupedBackgroundsButton.selected(Config.groupedBackgrounds = Config.individualBackgrounds == Config.IndividualBackgrounds.None ? Config.GroupedBackgrounds.None : Config.GroupedBackgrounds.Grouped);
                    } else if (Config.alignment == Config.Alignment.Grouped && selected == Config.Alignment.Individual) {
                        individualBackgroundsButton.selected(Config.individualBackgrounds = Config.groupedBackgrounds == Config.GroupedBackgrounds.None ? Config.IndividualBackgrounds.None : Config.individualBackgrounds == Config.IndividualBackgrounds.None ? Config.IndividualBackgrounds.Grouped : Config.individualBackgrounds);
                    }
                    Config.alignment = selected;
                    update();
                })
            )
        );
        appearance.options.add(groupedBackgrounds = new LabeledOption()
            .translatableLabel("customDebugScreen.groupedBackgrounds")
            .translatableDescription("customDebugScreen.groupedBackgrounds.description")
            .add(groupedBackgroundsButton = CycleButtonWidget
                .ofSelected(Config.groupedBackgrounds)
                .onCycle(selected -> Config.groupedBackgrounds = selected)
            )
        );
        appearance.options.add(individualBackgrounds = new LabeledOption()
            .translatableLabel("customDebugScreen.individualBackgrounds")
            .translatableDescription("customDebugScreen.individualBackgrounds.description")
            .add(individualBackgroundsButton = CycleButtonWidget
                .ofSelected(Config.individualBackgrounds)
                .onCycle(selected -> Config.individualBackgrounds = selected)
            )
        );
        appearance.options.add(new LabeledOption()
            .translatableLabel("customDebugScreen.redistribution")
            .translatableDescription("customDebugScreen.redistribution.description")
            .add(CycleButtonWidget
                .ofSelected(Config.redistribution)
                .onCycle(selected -> Config.redistribution = selected)
            )
        );
        appearance.options.add(new LabeledOption()
            .translatableLabel("customDebugScreen.titles")
            .translatableDescription("customDebugScreen.titles.description")
            .add(CycleButtonWidget
                .ofSelected(Config.titles)
                .onCycle(selected -> {
                    Config.titles = selected;
                    colorButton.options(Config.titles ? Config.Color.values() : new Config.Color[]{Config.Color.Nothing, Config.Color.Line, Config.Color.Text});
                    if (!Config.titles && Config.color == Config.Color.Title) {
                        colorButton.selected(Config.color = Config.Color.Line);
                    }
                })
            )
        );
        appearance.options.add(new LabeledOption()
            .translatableLabel("customDebugScreen.color")
            .translatableDescription("customDebugScreen.color.description")
            .add(colorButton = CycleButtonWidget
                .ofSelected(Config.titles ? Config.Color.values() : new Config.Color[]{Config.Color.Nothing, Config.Color.Line, Config.Color.Text}, Config.color)
                .onCycle(selected -> Config.color = selected)
            )
        );
        appearance.options.add(new LabeledOption()
            .translatableLabel("customDebugScreen.coloredBooleans")
            .translatableDescription("customDebugScreen.coloredBooleans.description")
            .add(CycleButtonWidget
                .ofSelected(Config.coloredBooleans)
                .onCycle(selected -> Config.coloredBooleans = selected)
            )
        );
        appearance.options.add(new LabeledOption()
            .translatableLabel("customDebugScreen.scale")
            .translatableDescription("customDebugScreen.scale.description")
            .add(SliderWidget.ofSelected(IntStream.range(1, Minecraft.getInstance().getWindow().getGuiScale() + 1).map(scale -> scale < Minecraft.getInstance().getWindow().getGuiScale() ? scale : 0).boxed().toArray(Integer[]::new), Minecraft.getInstance().getWindow().getGuiScale() < Config.scale + 1 ? 0 : Config.scale)
                .text(selected -> 0 < selected ? Component.literal(selected.toString()) : Component.translatable("customDebugScreen.scale.unchanged"))
                .onSlide(selected -> Config.scale = selected)
            )
        );
        appearance.options.add(new LabeledOption()
            .translatableLabel("customDebugScreen.messages")
            .translatableDescription("customDebugScreen.messages.description")
            .add(CycleButtonWidget
                .ofSelected(Config.messages)
                .onCycle(selected -> Config.messages = selected)
            )
        );

        Tab entries = trailingTab().translatableLabel("customDebugScreen.entries");
        entries.options.add(new DebugSideOptions(DebugGroup.Side.Left).sideGroup);
        entries.options.add(new DebugSideOptions(DebugGroup.Side.Right).sideGroup);
        updateMoveButtons();

        Tab visualizers = trailingTab().translatableLabel("customDebugScreen.visualizers");
        for (String visualizer : Visualizers.visualizers) {
            visualizerOptions.put(visualizer, new VisualizerOption(visualizer));
            visualizers.options.add(visualizerOptions.get(visualizer).option);
        }

        Tab documentation = trailingTab().translatableLabel("customDebugScreen.documentation");
        documentation.options.add(new LabeledOption().translatableLabel("customDebugScreen.documentation.variables"));
        documentation.options.add(new LabeledOption().translatableLabel("customDebugScreen.documentation.disappearing"));
        documentation.options.add(new LabeledOption().translatableLabel("customDebugScreen.documentation.numbers"));
        documentation.options.add(new LabeledOption().translatableLabel("customDebugScreen.documentation.escaping"));
        for (String variable : Variables.variables) {
            documentation.options.add(new SpaceOption());
            documentation.options.add(new LabeledOption().literalLabel(variable));
            documentation.options.add(new LabeledOption().translatableLabel("customDebugScreen.variable." + variable));
        }

        leadingButton(new ButtonWidget().translatableLabel("customDebugScreen.presets.loadPreset").onPress(() -> minecraft./*? if >26.2-* {*/gui./*?}*/setScreen(new PresetScreen(this))));

        update();
    }

    public void update() {
        groupedBackgrounds.visible(Config.alignment == Config.Alignment.Grouped);
        individualBackgrounds.visible(Config.alignment == Config.Alignment.Individual);
        for (Map.Entry<String, VisualizerOption> visualizer : visualizerOptions.entrySet()) {
            visualizer.getValue().off.enabled(Visualizers.get(visualizer.getKey()) != Visualizers.Visibility.Off);
            visualizer.getValue().inOverlay.enabled(Visualizers.get(visualizer.getKey()) != Visualizers.Visibility.InOverlay);
            visualizer.getValue().always.enabled(Visualizers.get(visualizer.getKey()) != Visualizers.Visibility.Always);
        }
        init();
    }

    @TranslationPath("customDebugScreen.entry")
    public enum ContentType {
        Plain, Named, Generator, Renderer
    }

    private final Map<DebugGroup.Side, DebugSideOptions> debugSideOptions = new HashMap<>();
    private final Map<DebugGroup, DebugGroupOptions> debugGroupOptions = new HashMap<>();
    private final Map<DebugGroup.Entry, EntryOptions> entryOptions = new HashMap<>();

    public class DebugSideOptions {
        final DebugGroup.Side side;

        final List<DebugGroup> debugGroups;

        final TitledGroup sideGroup = new TitledGroup().collapsable(false).indentChildren(false);
        final Group sideGroupsGroup = new Group();

        public DebugSideOptions(DebugGroup.Side side) {
            this.side = side;
            debugSideOptions.put(side, this);
            debugGroups = side.groups.get();
            sideGroup.translatableTitle("customDebugScreen.side." + side.name);
            sideGroup.add(sideGroupsGroup);
            for (DebugGroup debugGroup : debugGroups) {
                new DebugGroupOptions(side, debugGroup);
            }
            sideGroup.add(new LabeledOption().add(new ButtonWidget().translatableLabel("customDebugScreen.group.add").onPress(() -> {
                side.groups.get().add(new DebugGroup());
                new DebugGroupOptions(side, side.groups.get().getLast());
                updateMoveButtons();
            })).add(new ButtonWidget().translatableLabel("customDebugScreen.group.add.template").onPress(() -> minecraft./*? if >26.2-* {*/gui./*?}*/setScreen(new TemplateScreen(ConfigScreen.this, side)))));
        }
    }

    public class DebugGroupOptions {
        DebugGroup.Side side;
        final DebugGroup debugGroup;

        final DebugSideOptions debugSideOptions() {
            return debugSideOptions.get(side);
        }

        final TitledGroup debugGroupGroup = new TitledGroup().collapsed(true);
        final Group entriesGroup = new Group();

        final ButtonWidget pinButton = new ButtonWidget();
        final ButtonWidget upButton = new ButtonWidget().literalLabel("▲");
        final ButtonWidget downButton = new ButtonWidget().literalLabel("▼");

        public DebugGroupOptions(DebugGroup.Side side, DebugGroup debugGroup) {
            this.side = side;
            this.debugGroup = debugGroup;
            debugGroupOptions.put(debugGroup, this);
            debugSideOptions().sideGroupsGroup.add(debugGroupGroup);
            debugGroupGroup.title(debugGroup.title.isEmpty() ? Component.translatable("customDebugScreen.group.untitled").withStyle(ChatFormatting.GRAY) : Component.literal(debugGroup.title))
                .addWidget(pinButton.translatableLabel("customDebugScreen.group." + (debugGroup.pinned ? "unpin" : "pin")).onPress(() -> {
                    debugGroup.pinned = !debugGroup.pinned;
                    pinButton.translatableLabel("customDebugScreen.group." + (debugGroup.pinned ? "unpin" : "pin"));
                }), 3)
                .addWidget(upButton.onPress(() -> {
                    int groupIndex = this.side.groups.get().indexOf(debugGroup);
                    this.side.groups.get().remove(groupIndex);
                    debugSideOptions().sideGroupsGroup.remove(groupIndex);
                    if (0 < groupIndex) {
                        this.side.groups.get().add(groupIndex - 1, debugGroup);
                        debugSideOptions().sideGroupsGroup.add(groupIndex - 1, debugGroupGroup);
                    } else {
                        this.side = DebugGroup.Side.Left;
                        this.side.groups.get().add(debugGroup);
                        debugSideOptions().sideGroupsGroup.add(debugGroupGroup);
                    }
                    updateMoveButtons();
                }))
                .addWidget(downButton.onPress(() -> {
                    int groupIndex = this.side.groups.get().indexOf(debugGroup);
                    this.side.groups.get().remove(groupIndex);
                    debugSideOptions().sideGroupsGroup.remove(groupIndex);
                    if (groupIndex < this.side.groups.get().size()) {
                        this.side.groups.get().add(groupIndex + 1, debugGroup);
                        debugSideOptions().sideGroupsGroup.add(groupIndex + 1, debugGroupGroup);
                    } else {
                        this.side = DebugGroup.Side.Right;
                        this.side.groups.get().addFirst(debugGroup);
                        debugSideOptions().sideGroupsGroup.add(0, debugGroupGroup);
                    }
                    updateMoveButtons();
                }))
                .addWidget(new ButtonWidget().literalLabel("×").onPress(() -> {
                    this.side.groups.get().remove(debugGroup);
                    debugSideOptions().sideGroupsGroup.remove(debugGroupGroup);
                    debugGroupOptions.remove(debugGroup);
                    updateMoveButtons();
                }));
            debugGroupGroup.add(new LabeledOption()
                .translatableLabel("customDebugScreen.group.title")
                .add(new TextInputWidget().text(debugGroup.title).onEdit(title -> {
                    debugGroup.title(title);
                    debugGroupGroup.title(title.isEmpty() ? Component.translatable("customDebugScreen.group.untitled").withStyle(ChatFormatting.GRAY) : Component.literal(title));
                }))
            );
            debugGroupGroup.add(new LabeledOption()
                .translatableLabel("customDebugScreen.group.color")
                .add(new ColorWidget().color(debugGroup.color).onChange(debugGroup::color))
            );
            debugGroupGroup.add(new SpaceOption());
            debugGroupGroup.add(entriesGroup);
            for (DebugGroup.Entry entry : debugGroup.entries) {
                new EntryOptions(debugGroup, entry);
            }
            debugGroupGroup.add(new LabeledOption().add(new ButtonWidget().translatableLabel("customDebugScreen.entry.add").onPress(() -> {
                debugGroup.entries.add(new DebugGroup.Entry.Plain(""));
                new EntryOptions(debugGroup, debugGroup.entries.getLast());
                updateMoveButtons();
            })));
            debugGroupGroup.add(new SpaceOption());
        }
    }

    public class EntryOptions {
        DebugGroup debugGroup;
        DebugGroup.Entry entry;

        final DebugSideOptions debugSideOptions() {
            return debugSideOptions.get(debugGroupOptions().side);
        }
        final DebugGroupOptions debugGroupOptions() {
            return debugGroupOptions.get(debugGroup);
        }

        final Group entryGroup = new Group();
        final CycleButtonWidget<ContentType> typeButton;
        final ButtonWidget upButton = new ButtonWidget().literalLabel("▲");
        final ButtonWidget downButton = new ButtonWidget().literalLabel("▼");
        final ButtonWidget removeButton = new ButtonWidget().literalLabel("×");
        final Group optionsGroup = new Group();

        public EntryOptions(DebugGroup debugGroup, DebugGroup.Entry entry) {
            this.debugGroup = debugGroup;
            this.entry = entry;
            entryOptions.put(entry, this);
            debugGroupOptions().entriesGroup.add(entryGroup);
            typeButton = CycleButtonWidget.ofSelected(entry instanceof DebugGroup.Entry.Plain ? ContentType.Plain : entry instanceof DebugGroup.Entry.Named ? ContentType.Named : entry instanceof DebugGroup.Entry.Generator ? ContentType.Generator : ContentType.Renderer);
            entryGroup.add(new LabeledOption()
                .add(typeButton.onCycle(selected -> {
                    int index = this.debugGroup.entries.indexOf(this.entry);
                    this.debugGroup.entries.remove(index);
                    entryOptions.remove(this.entry);
                    String text = this.entry instanceof DebugGroup.Entry.Plain plain ? plain.text() : this.entry instanceof DebugGroup.Entry.Named named ? named.value() : "";
                    this.entry = switch (selected) {
                        case Plain -> new DebugGroup.Entry.Plain(text);
                        case Named -> new DebugGroup.Entry.Named("", text);
                        case Generator -> new DebugGroup.Entry.Generator(Generators.generators.getFirst());
                        default -> new DebugGroup.Entry.Renderer(Renderers.renderers.getFirst());
                    };
                    this.debugGroup.entries.add(index, this.entry);
                    entryOptions.put(this.entry, this);
                    setUp();
                }), 3)
                .add(upButton.onPress(() -> {
                    int entryIndex = this.debugGroup.entries.indexOf(this.entry);
                    this.debugGroup.entries.remove(entryIndex);
                    debugGroupOptions().entriesGroup.remove(entryIndex);
                    if (0 < entryIndex) {
                        this.debugGroup.entries.add(entryIndex - 1, this.entry);
                        debugGroupOptions().entriesGroup.add(entryIndex - 1, entryGroup);
                    } else {
                        int groupIndex = debugGroupOptions().side.groups.get().indexOf(this.debugGroup);
                        if (0 < groupIndex) {
                            this.debugGroup = debugSideOptions().debugGroups.get(debugSideOptions().debugGroups.indexOf(this.debugGroup) - 1);
                        } else {
                            this.debugGroup = DebugGroup.Side.Left.groups.get().getLast();
                        }
                        this.debugGroup.entries.add(this.entry);
                        debugGroupOptions().entriesGroup.add(entryGroup);
                    }
                    updateMoveButtons();
                }))
                .add(downButton.onPress(() -> {
                    int entryIndex = this.debugGroup.entries.indexOf(this.entry);
                    this.debugGroup.entries.remove(entryIndex);
                    debugGroupOptions().entriesGroup.remove(entryIndex);
                    if (entryIndex < this.debugGroup.entries.size()) {
                        this.debugGroup.entries.add(entryIndex + 1, this.entry);
                        debugGroupOptions().entriesGroup.add(entryIndex + 1, entryGroup);
                    } else {
                        int groupIndex = debugGroupOptions().side.groups.get().indexOf(this.debugGroup);
                        if (groupIndex + 1 < debugGroupOptions().side.groups.get().size()) {
                            this.debugGroup = debugSideOptions().debugGroups.get(debugSideOptions().debugGroups.indexOf(this.debugGroup) + 1);
                        } else {
                            this.debugGroup = DebugGroup.Side.Right.groups.get().getFirst();
                        }
                        this.debugGroup.entries.addFirst(this.entry);
                        debugGroupOptions().entriesGroup.add(0, entryGroup);
                    }
                    updateMoveButtons();
                }))
                .add(removeButton.onPress(() -> {
                    this.debugGroup.entries.remove(this.entry);
                    debugGroupOptions().entriesGroup.remove(entryGroup);
                    entryOptions.remove(this.entry);
                    updateMoveButtons();
                }))
            );
            entryGroup.add(optionsGroup);
            entryGroup.add(new SpaceOption());
            setUp();
        }

        private void setUp() {
            optionsGroup.clear();
            if (entry instanceof DebugGroup.Entry.Plain plain) {
                optionsGroup.add(new LabeledOption()
                    .translatableLabel("customDebugScreen.entry.plain.text")
                    .add(new TextInputWidget().multiLine(true).text(plain.text()).onEdit(plain::text))
                );
            } else if (entry instanceof DebugGroup.Entry.Named named) {
                optionsGroup.add(new LabeledOption()
                    .translatableLabel("customDebugScreen.entry.named.name")
                    .add(new TextInputWidget().text(named.name()).onEdit(named::name))
                );
                optionsGroup.add(new LabeledOption()
                    .translatableLabel("customDebugScreen.entry.named.value")
                    .add(new TextInputWidget().multiLine(true).text(named.value()).onEdit(named::value))
                );
            } else if (entry instanceof DebugGroup.Entry.Generator generator) {
                optionsGroup.add(new LabeledOption()
                    .translatableLabel("customDebugScreen.entry.generator")
                    .add(CycleButtonWidget.ofSelected(Generators.generators.toArray(String[]::new), generator.generator)
                        .text(selected -> Component.translatable("customDebugScreen.entry.generator." + selected))
                        .onCycle(selected -> generator.generator = selected)
                    )
                );
            } else if (entry instanceof DebugGroup.Entry.Renderer renderer) {
                optionsGroup.add(new LabeledOption()
                    .translatableLabel("customDebugScreen.entry.renderer")
                    .add(CycleButtonWidget.ofSelected(Renderers.renderers.toArray(String[]::new), renderer.renderer)
                        .text(selected -> Component.translatable("customDebugScreen.entry.generator." + selected))
                        .onCycle(selected -> renderer.renderer = selected)
                    )
                );
            }
        }
    }

    public void updateMoveButtons() {
        for (int i = 0; i < DebugGroup.Side.values().length; i++) {
            List<DebugGroup> debugGroups = DebugGroup.Side.values()[i].groups.get();
            for (int j = 0; j < debugGroups.size(); j++) {
                debugGroupOptions.get(debugGroups.get(j)).upButton.enabled(0 < i || 0 < j);
                debugGroupOptions.get(debugGroups.get(j)).downButton.enabled(i + 1 < DebugGroup.Side.values().length || j + 1 < debugGroups.size());
                for (int k = 0; k < debugGroups.get(j).entries.size(); k++) {
                    entryOptions.get(debugGroups.get(j).entries.get(k)).upButton.enabled(0 < i && !DebugGroup.Side.values()[i - 1].groups.get().isEmpty() || 0 < j || 0 < k);
                    entryOptions.get(debugGroups.get(j).entries.get(k)).downButton.enabled(i + 1 < DebugGroup.Side.values().length && !DebugGroup.Side.values()[i + 1].groups.get().isEmpty() || j + 1 < debugGroups.size() || k + 1 < debugGroups.get(j).entries.size());
                }
            }
        }
    }

    public class VisualizerOption {
        public VisualizerOption(String visualizer) {
            this.visualizer = visualizer;
            off = new ButtonWidget().literalLabel("Off").onPress(() -> {
                Visualizers.set(visualizer, Visualizers.Visibility.Off);
                update();
            });
            inOverlay = new ButtonWidget().literalLabel("In Overlay").onPress(() -> {
                Visualizers.set(visualizer, Visualizers.Visibility.InOverlay);
                update();
            });
            always = new ButtonWidget().literalLabel("Always").onPress(() -> {
                Visualizers.set(visualizer, Visualizers.Visibility.Always);
                update();
            });
            option = new LabeledOption().translatableLabel("customDebugScreen.visualizer." + visualizer).add(off).add(inOverlay).add(always);
        }

        public final String visualizer;
        public final ButtonWidget off;
        public final ButtonWidget inOverlay;
        public final ButtonWidget always;
        public final LabeledOption option;
    }
}
