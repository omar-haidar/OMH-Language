package dev.omar.codeeditor.editor.completion;
import org.antlr.v4.runtime.tree.ParseTree;

public interface CompletionProvider {
	
	boolean accept(ParseTree tree);
	
    CompletionList provideCompletionList(ParseTree tree);
    
}
