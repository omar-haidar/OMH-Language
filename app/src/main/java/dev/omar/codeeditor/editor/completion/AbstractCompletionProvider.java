package dev.omar.codeeditor.editor.completion;

public abstract class AbstractCompletionProvider implements CompletionProvider {

	@Override
	public CompletionList provideCompletionList() {
		return CompletionList.empty();
	}
    
}
