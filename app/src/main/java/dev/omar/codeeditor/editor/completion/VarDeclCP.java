package dev.omar.codeeditor.editor.completion;

import dev.omar.codeeditor.editor.completion.visitors.VarsCollector;
import org.antlr.v4.runtime.tree.ParseTree;
import dev.omar.codeeditor.editor.completion.visitors.FindTreeAt;
import io.github.rosemoe.sora.text.CharPosition;

public class VarDeclCP extends AbstractCompletionProvider {

	@Override
	public boolean accept(ParseTree tree) {
		return true;
	}

	@Override
	public CompletionList provideCompletionList(ParseTree tree,CharPosition position) {
	
		CompletionList list = super.provideCompletionList(tree,position);
		VarsCollector collector = new VarsCollector(list,position);
		collector.visit(tree);
		return list;
	}
    
}
