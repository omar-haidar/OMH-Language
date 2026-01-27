package dev.omar.codeeditor.interpreter;

import omh.lang.lexer.OMHLexer;
import omh.lang.lexer.OMHParser;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;

public class OMHCompiler {

    private static String cacheCode;
	private static ParseTree cacheTree;
	
    public static ParseTree compile(String code) {
		if (code == cacheCode && cacheTree != null) {
			return cacheTree;
		}
		cacheCode = code;
		CharStream charStream = CharStreams.fromString(code);
		OMHLexer lexer = new OMHLexer(charStream);
		CommonTokenStream tokens = new CommonTokenStream(lexer);
		OMHParser parser = new OMHParser(tokens);
		parser.removeErrorListeners();
		parser.addErrorListener(new OMHSyntaxErrorListener(new OMHAnalyzer()));
		ParseTree tree = parser.program();
		cacheTree = tree;
		return tree;
	}

}
