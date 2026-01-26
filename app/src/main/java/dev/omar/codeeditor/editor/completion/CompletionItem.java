package dev.omar.codeeditor.editor.completion;

public class CompletionItem implements Comparable<CompletionItem> {

    @Override
    public int compareTo(CompletionItem other) {
        if (other == null) return -1;

        // ترتيب حسب النوع أولاً
        int typeCompare = Integer.compare(
            getKindPriority(this.kind),
            getKindPriority(other.kind)
        );

        if (typeCompare != 0) {
            return typeCompare;
        }

        // إذا كانت الأنواع متساوية، نرتب حسب العنوان
        if (this.title == null && other.title == null) {
            return 0;
        }
        if (this.title == null) {
            return 1; // العناصر ذات العنوان null تأتي في النهاية
        }
        if (other.title == null) {
            return -1;
        }

        return this.title.compareToIgnoreCase(other.title);
    }

    private int getKindPriority(CompletionKind kind) {
        if (kind == null) return 999; // القيم null تأتي في النهاية

        switch (kind) {
            case KEYWORD:
                return 1;
            case VARIABLE:
                return 2;
            case FUNCTION:
                return 3;
            default:
                return 999; // أي أنواع أخرى تأتي في النهاية
        }
    }

    public String title;
    public String description;
    public String commitText;
    public CompletionKind kind;

    public CompletionItem(String title, String commitText, CompletionKind kind) {
        this(title, null, commitText, kind);
    }

    public CompletionItem(String title) {
        this(title, null, title, CompletionKind.KEYWORD);
    }

    public CompletionItem(String title, CompletionKind kind) {
        this(title, null, title, kind);
    }

    public CompletionItem(String title, String description, String commitText, CompletionKind kind) {
        this.title = title;
        this.description = description;
        this.commitText = commitText;
        this.kind = kind;
    }
}
