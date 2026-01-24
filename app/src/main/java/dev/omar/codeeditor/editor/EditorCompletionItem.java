package dev.omar.codeeditor.editor;

import android.graphics.drawable.Drawable;
import io.github.rosemoe.sora.lang.completion.SimpleCompletionItem;
import io.github.rosemoe.sora.text.Content;
import io.github.rosemoe.sora.widget.CodeEditor;

public class EditorCompletionItem extends SimpleCompletionItem {

    public EditorCompletionItem(CharSequence label, CharSequence desc, Drawable icon, int prefixLength, String commitText) {
		super(label, desc, icon, prefixLength, commitText);
	}

	@Override
	public void performCompletion(CodeEditor editor, Content text, int line, int column) {
		if (commitText == null) {
            return;
        }
		int index = commitText.lastIndexOf('|');
		String ctext = formatCommitText(commitText);
        if (prefixLength == 0) {
            text.insert(line, column, ctext);
            return;
        }
        text.replace(line, column - prefixLength, line, column, ctext);
		if (index > -1) {
			text.getCursor().set(line, index);

		}
	}

	private String formatCommitText(String text) {
		return text.replace("|", "");
	}



}
