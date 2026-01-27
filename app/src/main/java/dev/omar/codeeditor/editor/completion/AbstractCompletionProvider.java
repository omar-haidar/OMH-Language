package dev.omar.codeeditor.editor.completion;
import org.antlr.v4.runtime.tree.ParseTree;
import io.github.rosemoe.sora.text.CharPosition;

public abstract class AbstractCompletionProvider implements CompletionProvider {

	@Override
	public CompletionList provideCompletionList(ParseTree tree,CharPosition pos) {
		return CompletionList.empty();
	}
    
}
