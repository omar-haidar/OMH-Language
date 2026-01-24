package dev.omar.codeeditor.editor.completion;

public class IdentifierCP extends AbstractCompletionProvider {

	@Override
	public CompletionList provideCompletionList() {
		CompletionList list = super.provideCompletionList();
		list.addItem(new CompletionItem("println","println(any?value)","println(\"|\")",CompletionKind.FUNCTION));
		list.addItem(new CompletionItem("printMoj3s","printMoj3s()","printMoj3s()",CompletionKind.FUNCTION));
		
		return list;
	}
    
}
