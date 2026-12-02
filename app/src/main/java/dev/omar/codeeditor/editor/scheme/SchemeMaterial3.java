package dev.omar.codeeditor.editor.scheme;

import android.content.Context;
import android.content.res.Configuration;
import com.google.android.material.color.MaterialColors;
import io.github.rosemoe.sora.widget.schemes.EditorColorScheme;

import java.util.HashMap;
import java.util.Map;

/**
 * Material 3 (M3) ColorScheme for Sora CodeEditor.
 * Dynamically resolves Material Design 3 color tokens from the app theme.
 */
public class SchemeMaterial3 extends EditorColorScheme {

    public static final int COLOR_HEX_DEFAULT = 256;

    private final Context context;
    private final Map<Integer, Integer> customColorMap = new HashMap<>();
    private final Map<Integer, Integer> customBgColorMap = new HashMap<>();
    private int nextCustomColorId = 257;

    public SchemeMaterial3() {
        this(null, true);
    }

    public SchemeMaterial3(boolean isDark) {
        this(null, isDark);
    }

    public SchemeMaterial3(Context context) {
        this(context, isDarkTheme(context));
    }

    public SchemeMaterial3(Context context, boolean isDark) {
        super(isDark);
        this.context = context;
        applyDefault();
    }

    private static boolean isDarkTheme(Context context) {
        if (context == null) return true;
        int nightMode = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return nightMode == Configuration.UI_MODE_NIGHT_YES;
    }

    public synchronized int[] getOrCreateHexColorIds(int argbColor) {
        int fgId = COLOR_HEX_DEFAULT;
        int bgId = 0;

        for (Map.Entry<Integer, Integer> entry : customColorMap.entrySet()) {
            if (entry.getValue() == argbColor) {
                fgId = entry.getKey();
                break;
            }
        }
        if (fgId == COLOR_HEX_DEFAULT && nextCustomColorId < 1000) {
            fgId = nextCustomColorId++;
            customColorMap.put(fgId, argbColor);
            setColor(fgId, argbColor);
        }

        int bgArgb = (argbColor & 0x00ffffff) | 0x26000000; // 15% opacity translucent color badge background
        for (Map.Entry<Integer, Integer> entry : customBgColorMap.entrySet()) {
            if (entry.getValue() == bgArgb) {
                bgId = entry.getKey();
                break;
            }
        }
        if (bgId == 0 && nextCustomColorId < 1000) {
            bgId = nextCustomColorId++;
            customBgColorMap.put(bgId, bgArgb);
            setColor(bgId, bgArgb);
        }

        return new int[]{fgId, bgId};
    }

    @Override
    public void applyDefault() {
        super.applyDefault();

        boolean isDark = isDark();

        // M3 Default Color Palette fallbacks
        int defaultPrimary = isDark ? 0xffd0bcff : 0xff6750a4;
        int defaultOnPrimary = isDark ? 0xff381e72 : 0xffffffff;
        int defaultPrimaryContainer = isDark ? 0xff4f378b : 0xffeaddff;
        int defaultSecondary = isDark ? 0xffccc2dc : 0xff625b71;
        int defaultTertiary = isDark ? 0xffefb8c8 : 0xff7d5260;
        int defaultSurface = isDark ? 0xff1c1b1f : 0xfffffbfe;
        int defaultOnSurface = isDark ? 0xffe6e1e5 : 0xff1c1b1f;
        int defaultSurfaceVariant = isDark ? 0xff49454f : 0xffe7e0ec;
        int defaultOnSurfaceVariant = isDark ? 0xffcac4d0 : 0xff49454f;
        int defaultOutline = isDark ? 0xff938f99 : 0xff79747e;
        int defaultOutlineVariant = isDark ? 0xff44474f : 0xffc4c6d0;

        int primary = context != null ? MaterialColors.getColor(context, com.google.android.material.R.attr.colorPrimary, defaultPrimary) : defaultPrimary;
        int onPrimary = context != null ? MaterialColors.getColor(context, com.google.android.material.R.attr.colorOnPrimary, defaultOnPrimary) : defaultOnPrimary;
        int primaryContainer = context != null ? MaterialColors.getColor(context, com.google.android.material.R.attr.colorPrimaryContainer, defaultPrimaryContainer) : defaultPrimaryContainer;
        int secondary = context != null ? MaterialColors.getColor(context, com.google.android.material.R.attr.colorSecondary, defaultSecondary) : defaultSecondary;
        int tertiary = context != null ? MaterialColors.getColor(context, com.google.android.material.R.attr.colorTertiary, defaultTertiary) : defaultTertiary;
        int surface = context != null ? MaterialColors.getColor(context, com.google.android.material.R.attr.colorSurface, defaultSurface) : defaultSurface;
        int surfaceContainer = context != null ? MaterialColors.getColor(context, com.google.android.material.R.attr.colorSurfaceContainer, defaultSurface) : defaultSurface;
        int onSurface = context != null ? MaterialColors.getColor(context, com.google.android.material.R.attr.colorOnSurface, defaultOnSurface) : defaultOnSurface;
        int surfaceVariant = context != null ? MaterialColors.getColor(context, com.google.android.material.R.attr.colorSurfaceVariant, defaultSurfaceVariant) : defaultSurfaceVariant;
        int onSurfaceVariant = context != null ? MaterialColors.getColor(context, com.google.android.material.R.attr.colorOnSurfaceVariant, defaultOnSurfaceVariant) : defaultOnSurfaceVariant;
        int outline = context != null ? MaterialColors.getColor(context, com.google.android.material.R.attr.colorOutline, defaultOutline) : defaultOutline;
        int outlineVariant = context != null ? MaterialColors.getColor(context, com.google.android.material.R.attr.colorOutlineVariant, defaultOutlineVariant) : defaultOutlineVariant;

        // Editor Canvas & Gutter
        setColor(WHOLE_BACKGROUND, surface);
        setColor(LINE_NUMBER_BACKGROUND, surface);
        setColor(LINE_NUMBER, onSurfaceVariant);
        setColor(LINE_NUMBER_CURRENT, primary);
        setColor(LINE_DIVIDER, outlineVariant);
        setColor(CURRENT_LINE, (surfaceVariant & 0x00ffffff) | 0x30000000);

        // Text & Selection
        setColor(TEXT_NORMAL, onSurface);
        setColor(TEXT_SELECTED, onPrimary);
        setColor(SELECTED_TEXT_BACKGROUND, (primary & 0x00ffffff) | 0x40000000);
        setColor(SELECTION_INSERT, primary);
        setColor(SELECTION_HANDLE, primary);

        // M3 Syntax Highlighting
        setColor(KEYWORD, primary);
        setColor(ANNOTATION, tertiary);
        setColor(LITERAL, isDark ? 0xffa5d6a7 : 0xff2e7d32); // Soft green literal (M3 green)
        setColor(IDENTIFIER_VAR, onSurface);
        setColor(FUNCTION_NAME, secondary);
        setColor(COMMENT, outline);
        setColor(OPERATOR, secondary);

        // Hex color fallback token highlight
        int hexFallbackColor = isDark ? 0xffffb74d : 0xfff57c00;
        setColor(COLOR_HEX_DEFAULT, hexFallbackColor);

        // Auto-completion Popup Window
        setColor(COMPLETION_WND_BACKGROUND, surfaceContainer);
        setColor(COMPLETION_WND_CORNER, surfaceContainer);
        setColor(COMPLETION_WND_ITEM_CURRENT, primaryContainer);
        setColor(COMPLETION_WND_TEXT_PRIMARY, onSurface);
        setColor(COMPLETION_WND_TEXT_SECONDARY, onSurfaceVariant);

        // Scrollbar
        setColor(SCROLL_BAR_THUMB, outline);
        setColor(SCROLL_BAR_THUMB_PRESSED, primary);

        // Delimiters & Block lines
        setColor(HIGHLIGHTED_DELIMITERS_FOREGROUND, primary);
        setColor(BLOCK_LINE, outlineVariant);
        setColor(BLOCK_LINE_CURRENT, primary);
    }
}
