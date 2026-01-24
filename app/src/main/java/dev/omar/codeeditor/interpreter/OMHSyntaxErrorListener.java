package dev.omar.codeeditor.interpreter;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;
import org.antlr.v4.runtime.Token;

public class OMHSyntaxErrorListener extends BaseErrorListener {
    private final OMHAnalyzer analyzer;

    public OMHSyntaxErrorListener(OMHAnalyzer analyzer) {
        this.analyzer = analyzer;
    }

    @Override
    public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol,
                            int line, int charPositionInLine,
                            String msg, RecognitionException e) {

        int start = 0;
        int end = 0;

        if (offendingSymbol instanceof Token) {
			Token token = (Token)offendingSymbol;
            start = token.getStartIndex();
            end = token.getStopIndex();
        }

        // إرسال خطأ النحو إلى قائمة الـ diagnostics في المحلل
        analyzer.report("Syntax Error: " + msg, line, charPositionInLine, start, end);
    }
}

