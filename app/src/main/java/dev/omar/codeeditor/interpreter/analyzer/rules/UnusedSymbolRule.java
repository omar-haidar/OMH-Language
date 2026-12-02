package dev.omar.codeeditor.interpreter.analyzer.rules;

import org.antlr.v4.runtime.Token;

import java.util.Map;

import dev.omar.codeeditor.interpreter.analyzer.AnalysisContext;
import dev.omar.codeeditor.interpreter.analyzer.LintRule;
import dev.omar.codeeditor.interpreter.analyzer.symbols.FunctionSymbol;
import dev.omar.codeeditor.interpreter.analyzer.symbols.VariableSymbol;

public class UnusedSymbolRule implements LintRule {

    @Override
    public String getRuleId() {
        return "unused-symbol";
    }

    @Override
    public void postAnalysis(AnalysisContext context) {
        // 1. Unused variables
        for (Map.Entry<String, VariableSymbol> entry : context.getVariableSymbols().entrySet()) {
            String varName = entry.getKey();
            VariableSymbol sym = entry.getValue();
            if (!context.getUsedVariables().contains(varName)) {
                Token token = sym.token;
                int start = token != null ? token.getStartIndex() : 0;
                int end = token != null ? token.getStopIndex() : 0;
                int line = token != null ? token.getLine() : 1;
                int col = token != null ? token.getCharPositionInLine() : 0;
                context.reportWarning("Variable '" + varName + "' is declared but never used",
                        line, col, start, end);
            }
        }

        // 2. Unused functions
        for (Map.Entry<String, FunctionSymbol> entry : context.getFunctionSymbols().entrySet()) {
            String funcName = entry.getKey();
            FunctionSymbol sym = entry.getValue();
            if (!context.getUsedFunctions().contains(funcName) && !"main".equals(funcName)) {
                Token token = sym.nameToken;
                int start = token != null ? token.getStartIndex() : 0;
                int end = token != null ? token.getStopIndex() : 0;
                int line = token != null ? token.getLine() : 1;
                int col = token != null ? token.getCharPositionInLine() : 0;
                context.reportWarning("Function '" + funcName + "' is declared but never used",
                        line, col, start, end);
            }
        }
    }
}
