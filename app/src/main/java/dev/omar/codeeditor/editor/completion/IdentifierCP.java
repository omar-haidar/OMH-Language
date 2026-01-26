package dev.omar.codeeditor.editor.completion;

import org.antlr.v4.runtime.tree.ParseTree;

public class IdentifierCP extends AbstractCompletionProvider {

	@Override
	public boolean accept(ParseTree tree) {
		return true;
	}

	@Override
	public CompletionList provideCompletionList(ParseTree tree) {
		CompletionList list = super.provideCompletionList(tree);
		list.addItem(new CompletionItem("println","println(any?value)","println(\"|\")",CompletionKind.FUNCTION));
		list.addItem(new CompletionItem("printMoj3s","printMoj3s()","printMoj3s()",CompletionKind.FUNCTION));
		
		return list;
	}
    
}
