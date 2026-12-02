package dev.omar.codeeditor.interpreter;

import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;

import java.util.ArrayList;
import java.util.List;

import dev.omar.codeeditor.interpreter.diagnostic.Diagnostic;
import omh.lang.lexer.OMHLexer;
import omh.lang.lexer.OMHParser;

public class OMHCompiler {

    private static String cacheCode;
    private static CompileResult cacheResult;

    public static class CompileResult {
        public final ParseTree tree;
        public final List<Diagnostic> syntaxDiagnostics;

        public CompileResult(ParseTree tree, List<Diagnostic> syntaxDiagnostics) {
            this.tree = tree;
            this.syntaxDiagnostics = syntaxDiagnostics;
        }
    }

    public static ParseTree compile(String code) {
        return compileWithDiagnostics(code).tree;
    }

    public static CompileResult compileWithDiagnostics(String code) {
        if (code != null && code.equals(cacheCode) && cacheResult != null) {
            return cacheResult;
        }

        CharStream charStream = CharStreams.fromString(code != null ? code : "");
        OMHLexer lexer = new OMHLexer(charStream);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        OMHParser parser = new OMHParser(tokens);
        parser.removeErrorListeners();

        List<Diagnostic> syntaxErrors = new ArrayList<>();
        parser.addErrorListener(new OMHSyntaxErrorListener(syntaxErrors));

        ParseTree tree = parser.program();
        CompileResult result = new CompileResult(tree, syntaxErrors);

        cacheCode = code;
        cacheResult = result;
        return result;
    }
}
