package dev.omar.codeeditor.editor.completion;
import org.antlr.v4.runtime.tree.ParseTree;

public abstract class AbstractCompletionProvider implements CompletionProvider {

	@Override
	public CompletionList provideCompletionList(ParseTree tree) {
		return CompletionList.empty();
	}
    
}
