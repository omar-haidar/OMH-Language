package dev.omar.codeeditor.interpreter.analyzer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import dev.omar.codeeditor.interpreter.analyzer.symbols.FunctionSymbol;
import dev.omar.codeeditor.interpreter.analyzer.symbols.VariableSymbol;
import dev.omar.codeeditor.interpreter.diagnostic.Diagnostic;

public class AnalysisContext {

    private final List<Diagnostic> diagnostics = new ArrayList<>();
    private final Map<String, VariableSymbol> variableSymbols = new HashMap<>();
    private final Set<String> usedVariables = new HashSet<>();

    private final Map<String, FunctionSymbol> functionSymbols = new HashMap<>();
    private final Set<String> usedFunctions = new HashSet<>();

    public void clear() {
        diagnostics.clear();
        variableSymbols.clear();
        usedVariables.clear();
        functionSymbols.clear();
        usedFunctions.clear();
    }

    public List<Diagnostic> getDiagnostics() {
        return diagnostics;
    }

    public void reportError(String message, int line, int col, int start, int end) {
        diagnostics.add(new Diagnostic(message, line, col, start, end, Diagnostic.Severity.ERROR));
    }

    public void reportWarning(String message, int line, int col, int start, int end) {
        diagnostics.add(new Diagnostic(message, line, col, start, end, Diagnostic.Severity.WARNING));
    }

    public void reportInfo(String message, int line, int col, int start, int end) {
        diagnostics.add(new Diagnostic(message, line, col, start, end, Diagnostic.Severity.INFO));
    }

    public Map<String, VariableSymbol> getVariableSymbols() {
        return variableSymbols;
    }

    public Set<String> getUsedVariables() {
        return usedVariables;
    }

    public Map<String, FunctionSymbol> getFunctionSymbols() {
        return functionSymbols;
    }

    public Set<String> getUsedFunctions() {
        return usedFunctions;
    }

    public boolean isCompatible(String declared, String actual) {
        if (declared == null || actual == null) return false;
        if (declared.equals(actual)) return true;
        return "double".equals(declared) && "int".equals(actual);
    }
}
