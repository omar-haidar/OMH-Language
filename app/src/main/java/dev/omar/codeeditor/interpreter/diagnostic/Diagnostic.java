package dev.omar.codeeditor.interpreter.diagnostic;

public class Diagnostic {

    public enum Severity {
        ERROR,
        WARNING,
        INFO
    }

    public String message;
    public int line;
    public int column;
    public int startIndex;
    public int endIndex;
    public Severity severity;

    public Diagnostic(String message, int line, int column, int startIndex, int endIndex) {
        this(message, line, column, startIndex, endIndex, Severity.ERROR);
    }

    public Diagnostic(String message, int line, int column, int startIndex, int endIndex, Severity severity) {
        this.message = message;
        this.line = line;
        this.column = column;
        this.startIndex = startIndex;
        this.endIndex = endIndex;
        this.severity = severity != null ? severity : Severity.ERROR;
    }
}
