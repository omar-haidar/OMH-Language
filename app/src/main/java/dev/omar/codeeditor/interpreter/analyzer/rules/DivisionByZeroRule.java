package dev.omar.codeeditor.interpreter.analyzer.rules;

import org.antlr.v4.runtime.Token;

import dev.omar.codeeditor.interpreter.analyzer.AnalysisContext;
import dev.omar.codeeditor.interpreter.analyzer.LintRule;
import omh.lang.lexer.OMHParser;

public class DivisionByZeroRule implements LintRule {

    @Override
    public String getRuleId() {
        return "division-by-zero";
    }

    @Override
    public void visitMulDivExpr(OMHParser.MulDivExprContext ctx, AnalysisContext context) {
        if (ctx != null && ctx.op != null && ctx.op.getType() == OMHParser.DIV && ctx.right != null) {
            String rightText = ctx.right.getText();
            if ("0".equals(rightText) || "0.0".equals(rightText)) {
                Token rToken = ctx.right.getStart();
                context.reportError("Division by zero is undefined.",
                        rToken.getLine(), rToken.getCharPositionInLine(),
                        rToken.getStartIndex(), ctx.right.getStop().getStopIndex());
            }
        }
    }
}
