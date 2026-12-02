package dev.omar.codeeditor.interpreter.analyzer.symbols;

import org.antlr.v4.runtime.Token;

import java.util.ArrayList;
import java.util.List;

public class FunctionSymbol {

    public final String name;
    public final String returnType;
    public final List<VariableSymbol> parameters;
    public final Token nameToken;

    public FunctionSymbol(String name, String returnType, List<VariableSymbol> parameters, Token nameToken) {
        this.name = name;
        this.returnType = returnType != null ? returnType : "void";
        this.parameters = parameters != null ? parameters : new ArrayList<>();
        this.nameToken = nameToken;
    }
}
