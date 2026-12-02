package dev.omar.codeeditor.interpreter.analyzer.rules;

import org.antlr.v4.runtime.Token;

import dev.omar.codeeditor.interpreter.analyzer.AnalysisContext;
import dev.omar.codeeditor.interpreter.analyzer.LintRule;
import dev.omar.codeeditor.interpreter.analyzer.symbols.FunctionSymbol;
import omh.lang.lexer.OMHParser;

public class FunctionCallRule implements LintRule {

    @Override
    public String getRuleId() {
        return "function-call";
    }

    @Override
    public void visitFunctionCallExpr(OMHParser.FunctionCallExprContext ctx, AnalysisContext context) {
        if (ctx != null && ctx.ID() != null) {
            Token funcToken = ctx.ID().getSymbol();
            String funcName = funcToken.getText();

            if ("println".equals(funcName) || "printMoj3s".equals(funcName)) {
                context.getUsedFunctions().add(funcName);
                return;
            }

            if (!context.getFunctionSymbols().containsKey(funcName)) {
                context.reportError("Function '" + funcName + "' is not defined.",
                        funcToken.getLine(), funcToken.getCharPositionInLine(),
                        funcToken.getStartIndex(), funcToken.getStopIndex());
                return;
            }

            context.getUsedFunctions().add(funcName);
            FunctionSymbol funcSym = context.getFunctionSymbols().get(funcName);
            if (funcSym != null) {
                int expectedArgs = funcSym.parameters.size();
                int providedArgs = (ctx.argumentList() != null && ctx.argumentList().expression() != null)
                        ? ctx.argumentList().expression().size() : 0;

                if (providedArgs != expectedArgs) {
                    context.reportError("Function '" + funcName + "' expects " + expectedArgs + " argument(s), but " + providedArgs + " provided.",
                            funcToken.getLine(), funcToken.getCharPositionInLine(),
                            funcToken.getStartIndex(), funcToken.getStopIndex());
                }
            }
        }
    }
}
