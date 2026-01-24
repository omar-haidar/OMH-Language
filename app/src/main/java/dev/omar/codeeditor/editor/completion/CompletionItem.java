package dev.omar.codeeditor.editor.completion;

public class CompletionItem {
    
    public String title;
	public String description;
	public String commitText;
	public CompletionKind kind;

	public CompletionItem(String title, String commitText, CompletionKind kind) {
		this(title,null,commitText,kind);
	}

	public CompletionItem(String title) {
		this(title,null,title,CompletionKind.KEYWORD);
	}
	public CompletionItem(String title,CompletionKind kind) {
		this(title,null,title,kind);
	}
	public CompletionItem(String title, String description, String commitText, CompletionKind kind) {
		this.title = title;
		this.description = description;
		this.commitText = commitText;
		this.kind = kind;
	}
    
}
