package dev.omar.codeeditor.interpreter.diagnostic;
import io.github.rosemoe.sora.lang.diagnostic.DiagnosticRegion;

public class Diagnostic {
    
    public String message;
	public int line,column,startIndex,endIndex;

	public Diagnostic(String message, int line, int column, int startIndex, int endIndex) {
		this.message = message;
		this.line = line;
		this.column = column;
		this.startIndex = startIndex;
		this.endIndex = endIndex;
	}
	
    
}
