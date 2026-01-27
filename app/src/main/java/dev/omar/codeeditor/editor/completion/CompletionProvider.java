package dev.omar.codeeditor.editor.completion;
import org.antlr.v4.runtime.tree.ParseTree;
import io.github.rosemoe.sora.text.CharPosition;

public interface CompletionProvider {
	
	boolean accept(ParseTree tree);
	
    CompletionList provideCompletionList(ParseTree tree,CharPosition position);
    
}
