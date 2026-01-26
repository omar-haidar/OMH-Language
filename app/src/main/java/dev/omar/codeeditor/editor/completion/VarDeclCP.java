package dev.omar.codeeditor.editor.completion;

import dev.omar.codeeditor.editor.completion.visitors.VarsCollector;
import org.antlr.v4.runtime.tree.ParseTree;
import dev.omar.codeeditor.editor.completion.visitors.FindTreeAt;

public class VarDeclCP extends AbstractCompletionProvider {

	@Override
	public boolean accept(ParseTree tree) {
		return true;
	}

	@Override
	public CompletionList provideCompletionList(ParseTree tree) {
	
		CompletionList list = super.provideCompletionList(tree);
		VarsCollector collector = new VarsCollector(list);
		collector.visit(tree);
		return list;
	}
    
}
