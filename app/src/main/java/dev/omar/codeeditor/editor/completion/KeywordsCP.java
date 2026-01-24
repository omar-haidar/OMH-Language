package dev.omar.codeeditor.editor.completion;

public class KeywordsCP extends AbstractCompletionProvider {

	@Override
	public CompletionList provideCompletionList() {
		CompletionList list = super.provideCompletionList();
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
