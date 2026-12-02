package dev.omar.codeeditor.interpreter.analyzer.rules;

import org.antlr.v4.runtime.Token;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import dev.omar.codeeditor.interpreter.analyzer.AnalysisContext;
import dev.omar.codeeditor.interpreter.analyzer.LintRule;
import dev.omar.codeeditor.interpreter.analyzer.symbols.FunctionSymbol;
import dev.omar.codeeditor.interpreter.analyzer.symbols.VariableSymbol;
import omh.lang.lexer.OMHParser;

public class FunctionDeclarationRule implements LintRule {

    @Override
    public String getRuleId() {
        return "function-declaration";
    }

    @Override
    public void visitFunctionDecl(OMHParser.FunctionDeclContext ctx, AnalysisContext context) {
        if (ctx != null && ctx.ID() != null) {
            Token funcToken = ctx.ID().getSymbol();
            String funcName = funcToken.getText();
            String returnType = ctx.type() != null ? ctx.type().getText() : "void";

            if (context.getFunctionSymbols().containsKey(funcName)) {
                context.reportError("Function '" + funcName + "' is already defined.",
                        funcToken.getLine(), funcToken.getCharPositionInLine(),
                        funcToken.getStartIndex(), funcToken.getStopIndex());
            } else {
                List<VariableSymbol> params = new ArrayList<>();
                if (ctx.parameterList() != null && ctx.parameterList().parameter() != null) {
                    Set<String> paramNames = new HashSet<>();
                    for (OMHParser.ParameterContext pCtx : ctx.parameterList().parameter()) {
                        if (pCtx.ID() != null) {
                            Token pToken = pCtx.ID().getSymbol();
                            String pName = pToken.getText();
                            String pType = pCtx.type() != null ? pCtx.type().getText() : "unknown";
                            if (paramNames.contains(pName)) {
                                context.reportError("Parameter '" + pName + "' is already defined in function '" + funcName + "'",
                                        pToken.getLine(), pToken.getCharPositionInLine(),
                                        pToken.getStartIndex(), pToken.getStopIndex());
                            } else {
                                paramNames.add(pName);
                                VariableSymbol paramSym = new VariableSymbol(pName, pType, false, pToken);
                                params.add(paramSym);
                                context.getVariableSymbols().put(pName, paramSym);
                            }
                        }
                    }
                }

                FunctionSymbol funcSym = new FunctionSymbol(funcName, returnType, params, funcToken);
                context.getFunctionSymbols().put(funcName, funcSym);
            }
        }
    }
}
