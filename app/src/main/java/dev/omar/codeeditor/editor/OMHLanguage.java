package dev.omar.codeeditor.editor;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Bundle;

import org.antlr.v4.runtime.tree.ParseTree;

import dev.omar.codeeditor.R;
import dev.omar.codeeditor.editor.completion.CompletionEngine;
import dev.omar.codeeditor.interpreter.OMHCompiler;
import io.github.rosemoe.sora.lang.EmptyLanguage;
import io.github.rosemoe.sora.lang.analysis.AnalyzeManager;
import io.github.rosemoe.sora.lang.completion.CompletionHelper;
import io.github.rosemoe.sora.lang.completion.CompletionPublisher;
import io.github.rosemoe.sora.text.CharPosition;
import io.github.rosemoe.sora.text.ContentReference;
import io.github.rosemoe.sora.widget.CodeEditor;

public class OMHLanguage extends EmptyLanguage {

    private final CodeEditor editor;
    private final CodeAnalyzer codeAnalyzer;

    public OMHLanguage(CodeEditor editor) {
        this.editor = editor;
        this.codeAnalyzer = new CodeAnalyzer(editor);
    }

    @Override
    public AnalyzeManager getAnalyzeManager() {
        return codeAnalyzer;
    }

    @Override
    @SuppressLint("ThreadConstraint")
    public void requireAutoComplete(ContentReference content, CharPosition position, CompletionPublisher publisher, Bundle extraArguments) {
        String prefix = CompletionHelper.computePrefix(content, position,
                p -> Character.isJavaIdentifierPart(p));
        final Context context = editor.getContext();
        ParseTree tree = null;
        try {
            tree = OMHCompiler.compile(content.getReference().toString());
            CompletionEngine.get().complete(context, tree, position, prefix, publisher);
        } catch (Exception err) {
            publisher.addItem(new EditorCompletionItem("Completion exception",
                    err.getMessage(),
                    context.getDrawable(R.drawable.ic_function_variant)
                    , prefix.length(),
                    "")
            );
        }

    }
}
