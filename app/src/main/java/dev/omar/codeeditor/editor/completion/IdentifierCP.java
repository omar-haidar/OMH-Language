package dev.omar.codeeditor.editor.completion;

import org.antlr.v4.runtime.tree.ParseTree;
import io.github.rosemoe.sora.text.CharPosition;

public class IdentifierCP extends AbstractCompletionProvider {

	@Override
	public boolean accept(ParseTree tree) {
		return true;
	}

	@Override
	public CompletionList provideCompletionList(ParseTree tree,CharPosition pos) {
		CompletionList list = super.provideCompletionList(tree,pos);
		list.addItem(new CompletionItem("println","println(any?value)","println(\"|\")",CompletionKind.FUNCTION));
		list.addItem(new CompletionItem("printMoj3s","printMoj3s()","printMoj3s()",CompletionKind.FUNCTION));
		
		return list;
	}
    
}
