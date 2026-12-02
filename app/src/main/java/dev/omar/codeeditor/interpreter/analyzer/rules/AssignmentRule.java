package dev.omar.codeeditor.interpreter.analyzer.rules;

import org.antlr.v4.runtime.Token;

import dev.omar.codeeditor.interpreter.analyzer.AnalysisContext;
import dev.omar.codeeditor.interpreter.analyzer.LintRule;
import dev.omar.codeeditor.interpreter.analyzer.symbols.VariableSymbol;
import omh.lang.lexer.OMHParser;

public class AssignmentRule implements LintRule {

    @Override
    public String getRuleId() {
        return "assignment";
    }

    @Override
    public void visitAssignStmt(OMHParser.AssignStmtContext ctx, AnalysisContext context) {
        if (ctx.assignment() != null && ctx.assignment().ID() != null) {
            Token idToken = ctx.assignment().ID().getSymbol();
            String id = idToken.getText();

            VariableSymbol sym = context.getVariableSymbols().get(id);
            if (sym == null) {
                context.reportError("Variable '" + id + "' is not defined.",
                        idToken.getLine(), idToken.getCharPositionInLine(),
                        idToken.getStartIndex(), idToken.getStopIndex());
            } else if (sym.isImmutable) {
                context.reportError("Cannot reassign value to constant 'val' variable '" + id + "'.",
                        idToken.getLine(), idToken.getCharPositionInLine(),
                        idToken.getStartIndex(), idToken.getStopIndex());
            } else {
                context.getUsedVariables().add(id);
                if (ctx.assignment().expression() == null) {
                    Token assignToken = ctx.assignment().ASSIGN() != null ? ctx.assignment().ASSIGN().getSymbol() : idToken;
                    context.reportError("Assignment expected a value for '" + id + "'",
                            assignToken.getLine(), assignToken.getCharPositionInLine() + 1,
                            assignToken.getStartIndex(), assignToken.getStopIndex() + 2);
                } else {
                    if (ctx.assignment().expression() instanceof OMHParser.IdExprContext) {
                        String rhsId = ((OMHParser.IdExprContext) ctx.assignment().expression()).ID().getText();
                        if (id.equals(rhsId)) {
                            Token exprStart = ctx.assignment().expression().getStart();
                            context.reportWarning("Redundant assignment of '" + id + "' to itself",
                                    exprStart.getLine(), exprStart.getCharPositionInLine(),
                                    exprStart.getStartIndex(), ctx.assignment().expression().getStop().getStopIndex());
                        }
                    }
                }
            }
        }
    }
}
