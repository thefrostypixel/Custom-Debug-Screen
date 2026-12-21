package customDebugScreen;

import frostyLib.util.SavedConfig;
import frostyLib.util.TranslationPath;

import java.util.*;

@SavedConfig.Path("Custom-Debug-Screen.json")
public class Config {
    @TranslationPath("customDebugScreen.alignment")
    public enum Alignment {
        Grouped, Individual
    }
    public static Alignment alignment;

    @TranslationPath("customDebugScreen.groupedBackgrounds")
    public enum GroupedBackgrounds {
        Grouped, None
    }
    public static GroupedBackgrounds groupedBackgrounds;

    @TranslationPath("customDebugScreen.individualBackgrounds")
    public enum IndividualBackgrounds {
        Grouped, Individual, None
    }
    public static IndividualBackgrounds individualBackgrounds;

    @TranslationPath("customDebugScreen.redistribution")
    public enum Redistribution {
        Balance, WhenOverflowing, Never
    }
    public static Redistribution redistribution;

    public static boolean titles;

    @TranslationPath("customDebugScreen.color")
    public enum Color {
        Nothing, Line, Title, Text
    }
    public static Color color;

    public static boolean coloredBooleans;

    public static int scale = 0;

    @TranslationPath("customDebugScreen.messages")
    public enum Messages {
        Default(true), Reduced(false);

        Messages(boolean showDefault) {
            this.showDefault = showDefault;
        }

        public final boolean showDefault;
    }
    public static Messages messages;


    public static Map<String, Visualizers.Visibility> visualizers = new HashMap<>();


    public static List<DebugGroup> left;
    public static List<DebugGroup> right;
}
