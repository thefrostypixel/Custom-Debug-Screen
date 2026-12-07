package customDebugScreen;

import frostyLib.option.LabeledOption;
import frostyLib.option.OptionListScreen;
import frostyLib.widget.ButtonWidget;

public class TemplateScreen extends OptionListScreen {
    public TemplateScreen(ConfigScreen parent, DebugGroup.Side side) {
        super(parent, "customDebugScreen.templates.addTemplate");
        for (String template : Templates.templates) {
            options.add(new LabeledOption()
                .translatableLabel("customDebugScreen.template." + template)
                .translatableDescription("customDebugScreen.template." + template + ".description")
                .add(new ButtonWidget().translatableLabel("customDebugScreen.templates.add").onPress(() -> {
                    side.groups.get().add(Templates.get(template));
                    parent.new DebugGroupOptions(side, side.groups.get().getLast());
                    onClose();
                }))
            );
        }
    }
}
