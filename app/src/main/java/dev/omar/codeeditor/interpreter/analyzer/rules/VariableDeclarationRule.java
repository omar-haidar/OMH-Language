package dev.omar.codeeditor.interpreter.analyzer.rules;

import org.antlr.v4.runtime.Token;

import java.util.Arrays;

import dev.omar.codeeditor.interpreter.analyzer.AnalysisContext;
import dev.omar.codeeditor.interpreter.analyzer.LintRule;
import dev.omar.codeeditor.interpreter.analyzer.symbols.VariableSymbol;
import omh.lang.lexer.OMHParser;

public class VariableDeclarationRule implements LintRule {

    private static final String[] DATA_TYPES = {"int", "double", "bool", "string"};

    @Override
    public String getRuleId() {
        return "variable-declaration";
    }

    @Override
    public void visitVarDecl(OMHParser.VarDeclContext ctx, AnalysisContext context) {
        if (ctx != null && ctx.ID() != null) {
            Token idToken = ctx.ID().getSymbol();
            String id = idToken.getText();
            String declaredType = ctx.type() != null ? ctx.type().getStart().getText() : "unknown";
            boolean isImmutable = ctx.kind != null && ctx.kind.getType() == OMHParser.VAL;

            if (ctx.type() != null && !Arrays.asList(DATA_TYPES).contains(declaredType)) {
                Token typeToken = ctx.type().getStart();
                context.reportError("Unsupported data type '" + declaredType + "'",
                        typeToken.getLine(), typeToken.getCharPositionInLine(),
                        typeToken.getStartIndex(), ctx.type().getStop().getStopIndex());
            }

            if (context.getVariableSymbols().containsKey(id)) {
                context.reportError("Variable '" + id + "' is already defined.",
                        idToken.getLine(), idToken.getCharPositionInLine(),
                        idToken.getStartIndex(), idToken.getStopIndex());
            } else {
                VariableSymbol symbol = new VariableSymbol(id, declaredType, isImmutable, idToken);
                context.getVariableSymbols().put(id, symbol);

                if (ctx.expression() == null) {
                    Token assignToken = ctx.ASSIGN() != null ? ctx.ASSIGN().getSymbol() : idToken;
                    context.reportError("Expected value after '=' for variable '" + id + "'",
                            assignToken.getLine(), assignToken.getCharPositionInLine() + 1,
                            assignToken.getStartIndex(), assignToken.getStopIndex());
                }
            }
        }
    }
}
