package dev.omar.codeeditor.utils;
import android.content.Context;
import dev.omar.codeeditor.R;
import io.github.rosemoe.sora.widget.schemes.EditorColorScheme;
import io.github.rosemoe.sora.widget.schemes.SchemeDarcula;
import io.github.rosemoe.sora.widget.schemes.SchemeEclipse;
import io.github.rosemoe.sora.widget.schemes.SchemeVS2019;
import io.github.rosemoe.sora.widget.schemes.SchemeGitHub;

public final class ThemeUtils {

    public static EditorColorScheme getEditorScheme(Context context) {
		if (context != null) {
			return context.getResources().getBoolean(R.bool.isLightTheme) ? new SchemeEclipse() : new SchemeDarcula();
		}
		return new SchemeEclipse();
	}

}
