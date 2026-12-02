package dev.omar.codeeditor.interpreter.analyzer.rules;

import org.antlr.v4.runtime.Token;

import dev.omar.codeeditor.interpreter.analyzer.AnalysisContext;
import dev.omar.codeeditor.interpreter.analyzer.LintRule;
import omh.lang.lexer.OMHParser;

public class PrintStatementRule implements LintRule {

    @Override
    public String getRuleId() {
        return "print-statement";
    }

    @Override
    public void visitPrintStmt(OMHParser.PrintStmtContext ctx, AnalysisContext context) {
        if (ctx != null) {
            Token token = ctx.getStart();
            if (ctx.expression() == null) {
                context.reportError("Error: println() requires an argument to print.",
                        token.getLine(), token.getCharPositionInLine(),
                        ctx.getStart().getStartIndex(), ctx.getStop().getStopIndex());
            } else if (ctx.LPAREN() == null) {
                context.reportError("Error: '(' expected.",
                        token.getLine(), token.getCharPositionInLine(),
                        ctx.getStart().getStartIndex(), ctx.getStart().getStopIndex() + 1);
            } else if (ctx.RPAREN() == null) {
                Token lp = ctx.LPAREN().getSymbol();
                context.reportError("Error: ')' expected.",
                        lp.getLine(), lp.getCharPositionInLine(),
                        lp.getStartIndex(), lp.getStopIndex() + 1);
            }
        }
    }

    @Override
    public void visitPrintMoj3sStmt(OMHParser.PrintMoj3sStmtContext ctx, AnalysisContext context) {
        if (ctx != null) {
            if (ctx.LPAREN() == null) {
                Token token = ctx.getStart();
                context.reportError("Error: '(' expected.",
                        token.getLine(), token.getCharPositionInLine(),
                        ctx.getStart().getStartIndex(), ctx.getStop().getStopIndex() + 1);
            } else if (ctx.RPAREN() == null) {
                Token token = ctx.LPAREN().getSymbol();
                context.reportError("Error: ')' expected.",
                        token.getLine(), token.getCharPositionInLine(),
                        token.getStartIndex(), token.getStopIndex() + 1);
            }
        }
    }
}
