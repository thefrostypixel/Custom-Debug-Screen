package customDebugScreen;

import frostyLib.util.SavedConfig;
import frostyLib.widget.CycleButtonWidget;

import java.util.*;

@SavedConfig.Path("Custom-Debug-Screen.json")
public class Config {
    @CycleButtonWidget.Cyclable.TranslationPath("customDebugScreen.alignment")
    public enum Alignment implements CycleButtonWidget.Cyclable {
        Grouped, Individual
    }
    public static Alignment alignment;

    @CycleButtonWidget.Cyclable.TranslationPath("customDebugScreen.groupedBackgrounds")
    public enum GroupedBackgrounds implements CycleButtonWidget.Cyclable {
        Grouped, None
    }
    public static GroupedBackgrounds groupedBackgrounds;

    @CycleButtonWidget.Cyclable.TranslationPath("customDebugScreen.individualBackgrounds")
    public enum IndividualBackgrounds implements CycleButtonWidget.Cyclable {
        Grouped, Individual, None
    }
    public static IndividualBackgrounds individualBackgrounds;

    @CycleButtonWidget.Cyclable.TranslationPath("customDebugScreen.redistribution")
    public enum Redistribution implements CycleButtonWidget.Cyclable {
        Balance, WhenOverflowing, Never
    }
    public static Redistribution redistribution;

    public static CycleButtonWidget.Togglable titles;

    public static CycleButtonWidget.Togglable coloredLines;

    public static CycleButtonWidget.Togglable coloredBooleans;

    public static int scale = 0;

    public static List<DebugGroup> left;
    public static List<DebugGroup> right;

    public static Map<String, Visualizers.Visibility> visualizers = new HashMap<>();
}
