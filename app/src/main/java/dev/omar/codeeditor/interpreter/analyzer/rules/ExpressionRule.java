package dev.omar.codeeditor.interpreter.analyzer.rules;

import org.antlr.v4.runtime.Token;

import dev.omar.codeeditor.interpreter.analyzer.AnalysisContext;
import dev.omar.codeeditor.interpreter.analyzer.LintRule;
import dev.omar.codeeditor.interpreter.analyzer.symbols.VariableSymbol;
import omh.lang.lexer.OMHParser;

public class ExpressionRule implements LintRule {

    @Override
    public String getRuleId() {
        return "expression";
    }

    @Override
    public void visitIdExpr(OMHParser.IdExprContext ctx, AnalysisContext context) {
        if (ctx != null && ctx.ID() != null) {
            Token token = ctx.ID().getSymbol();
            String id = token.getText();
            VariableSymbol sym = context.getVariableSymbols().get(id);
            if (sym == null) {
                context.reportError("Variable '" + id + "' is not defined.",
                        token.getLine(), token.getCharPositionInLine(),
                        token.getStartIndex(), token.getStopIndex());
            } else {
                context.getUsedVariables().add(id);
            }
        }
    }
}
