package dev.omar.codeeditor.interpreter.analyzer.symbols;

import org.antlr.v4.runtime.Token;

public class VariableSymbol {

    public final String name;
    public final String type;
    public final boolean isImmutable;
    public final Token token;

    public VariableSymbol(String name, String type, boolean isImmutable, Token token) {
        this.name = name;
        this.type = type;
        this.isImmutable = isImmutable;
        this.token = token;
    }
}
