package dev.omar.codeeditor.editor.completion;
import org.antlr.v4.runtime.tree.ParseTree;
import io.github.rosemoe.sora.text.CharPosition;

public class KeywordsCP extends AbstractCompletionProvider {

	@Override
	public boolean accept(ParseTree tree) {
		return true;
	}


	@Override
	public CompletionList provideCompletionList(ParseTree tree,CharPosition pos) {
		CompletionList list = super.provideCompletionList(tree,pos);
		list.addItem(new CompletionItem("true",CompletionKind.KEYWORD));
		list.addItem(new CompletionItem("false",CompletionKind.KEYWORD));
		list.addItem(new CompletionItem("int",CompletionKind.KEYWORD));
		list.addItem(new CompletionItem("double",CompletionKind.KEYWORD));
		list.addItem(new CompletionItem("string",CompletionKind.KEYWORD));
		list.addItem(new CompletionItem("bool",CompletionKind.KEYWORD));
		list.addItem(new CompletionItem("val",CompletionKind.KEYWORD));
		list.addItem(new CompletionItem("var",CompletionKind.KEYWORD));
		return list;
	}
	
	
	
}
