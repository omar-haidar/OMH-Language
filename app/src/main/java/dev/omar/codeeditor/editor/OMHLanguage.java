package dev.omar.codeeditor.editor;

import android.content.Context;
import android.os.Bundle;
import dev.omar.codeeditor.editor.completion.CompletionEngine;
import io.github.rosemoe.sora.lang.EmptyLanguage;
import io.github.rosemoe.sora.lang.analysis.AnalyzeManager;
import io.github.rosemoe.sora.lang.completion.CompletionHelper;
import io.github.rosemoe.sora.lang.completion.CompletionPublisher;
import io.github.rosemoe.sora.text.CharPosition;
import io.github.rosemoe.sora.text.ContentReference;
import io.github.rosemoe.sora.widget.CodeEditor;

public class OMHLanguage extends EmptyLanguage {

	private CodeEditor editor;

	private CodeAnalyzer codeAnalyzer = new CodeAnalyzer();

	
	public OMHLanguage(CodeEditor editor) {
		this.editor = editor;
	}


	@Override
	public AnalyzeManager getAnalyzeManager() {
		return codeAnalyzer;
	}

	@Override
	public void requireAutoComplete(ContentReference content, CharPosition position, CompletionPublisher publisher, Bundle extraArguments) {
		String prefix = CompletionHelper.computePrefix(content, position, 
		new CompletionHelper.PrefixChecker(){
				@Override
				public boolean check(char p) {
					return Character.isJavaIdentifierPart(p);
				}
			});
		Context context = editor.getContext();
		CompletionEngine.get().complete(context,prefix,publisher);
	}



}
