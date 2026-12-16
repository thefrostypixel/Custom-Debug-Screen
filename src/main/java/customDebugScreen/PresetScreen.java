package customDebugScreen;

import frostyLib.option.LabeledOption;
import frostyLib.option.OptionListScreen;
import frostyLib.option.TitledGroup;
import frostyLib.widget.ButtonWidget;

public class PresetScreen extends OptionListScreen {
    public PresetScreen(ConfigScreen parent) {
        super(parent, "customDebugScreen.presets.loadPreset");
        for (String preset : Presets.presets) {
            options.add(new TitledGroup().collapsed(true)
                .translatableTitle("customDebugScreen.preset." + preset)
                .translatableDescription("customDebugScreen.preset." + preset + ".description")
                .addWidget(new ButtonWidget().translatableLabel("customDebugScreen.presets.load").onPress(() -> {
                    Presets.apply(preset);
                    minecraft./*? if >26.2-* {*/gui./*?}*/setScreen(new ConfigScreen(parent.parent));
                }))
                .add(new LabeledOption()
                    .translatableLabel("customDebugScreen.appearance")
                    .add(new ButtonWidget().translatableLabel("customDebugScreen.presets.apply").onPress(() -> {
                        Presets.applyAppearance(preset);
                        this.parent = new ConfigScreen(parent.parent);
                    }))
                )
                .add(new LabeledOption()
                    .translatableLabel("customDebugScreen.entries")
                    .add(new ButtonWidget().translatableLabel("customDebugScreen.presets.apply").onPress(() -> {
                        Presets.applyEntries(preset);
                        this.parent = new ConfigScreen(parent.parent);
                    }))
                )
                .add(new LabeledOption()
                    .translatableLabel("customDebugScreen.visualizers")
                    .add(new ButtonWidget().translatableLabel("customDebugScreen.presets.apply").onPress(() -> {
                        Presets.applyVisualizers(preset);
                        this.parent = new ConfigScreen(parent.parent);
                    }))
                )
            );
        }
    }
}
