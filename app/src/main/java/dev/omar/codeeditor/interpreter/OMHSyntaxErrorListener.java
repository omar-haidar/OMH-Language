package dev.omar.codeeditor.interpreter;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;
import org.antlr.v4.runtime.Token;

import java.util.List;

import dev.omar.codeeditor.interpreter.diagnostic.Diagnostic;

public class OMHSyntaxErrorListener extends BaseErrorListener {

    private final List<Diagnostic> diagnosticsList;
    private final OMHAnalyzer analyzer;

    public OMHSyntaxErrorListener(List<Diagnostic> diagnosticsList) {
        this.diagnosticsList = diagnosticsList;
        this.analyzer = null;
    }

    public OMHSyntaxErrorListener(OMHAnalyzer analyzer) {
        this.analyzer = analyzer;
        this.diagnosticsList = null;
    }

    @Override
    public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol,
                            int line, int charPositionInLine,
                            String msg, RecognitionException e) {

        int start = 0;
        int end = 0;

        if (offendingSymbol instanceof Token) {
            Token token = (Token) offendingSymbol;
            start = token.getStartIndex();
            end = token.getStopIndex();
        }

        String formattedMsg = "Syntax Error: " + msg;
        Diagnostic d = new Diagnostic(formattedMsg, line, charPositionInLine, start, end, Diagnostic.Severity.ERROR);

        if (diagnosticsList != null) {
            diagnosticsList.add(d);
        }
        if (analyzer != null) {
            analyzer.report(formattedMsg, line, charPositionInLine, start, end, Diagnostic.Severity.ERROR);
        }
    }
}
