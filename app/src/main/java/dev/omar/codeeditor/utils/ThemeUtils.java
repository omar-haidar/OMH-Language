package dev.omar.codeeditor.utils;

import android.content.Context;
import io.github.rosemoe.sora.widget.schemes.EditorColorScheme;

public final class ThemeUtils {

    public static EditorColorScheme getEditorScheme(Context context) {
        return new SchemeMaterial3(context);
    }

}
