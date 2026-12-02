package dev.omar.codeeditor.editor;

import androidx.annotation.NonNull;

import dev.omar.codeeditor.editor.CodeAnalyzer;
import io.github.rosemoe.sora.lang.analysis.AsyncIncrementalAnalyzeManager;
import io.github.rosemoe.sora.lang.analysis.IncrementalAnalyzeManager;
import io.github.rosemoe.sora.lang.styling.CodeBlock;
import io.github.rosemoe.sora.lang.styling.Span;
import io.github.rosemoe.sora.lang.styling.TextStyle;
import io.github.rosemoe.sora.text.Content;
import io.github.rosemoe.sora.widget.schemes.EditorColorScheme;
import java.util.ArrayList;
import java.util.List;
import omh.lang.lexer.OMHLexer;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.Token;


public class CodeAnalyzer extends AsyncIncrementalAnalyzeManager<CodeAnalyzer.State,Token> {
	
	private State state = new State();
	
	@Override
	public IncrementalAnalyzeManager.LineTokenizeResult<CodeAnalyzer.State, Token> tokenizeLine(@NonNull CharSequence lineContent, CodeAnalyzer.State state, int lineIndex) {
		List<Span> spans = new ArrayList<>();
		spans.add(Span.obtain(0, TextStyle.makeStyle(EditorColorScheme.COMMENT)));
		List<Token> tokens = new ArrayList<>();
		OMHLexer lexer = new OMHLexer(CharStreams.fromString(lineContent.toString()));

		while (true) {
			Token token = lexer.nextToken();

			if (token.getType() == OMHLexer.EOF)break;

			switch (token.getType()) {
				case OMHLexer.TYPE_BOOL:
				case OMHLexer.TYPE_DOUBLE:
				case OMHLexer.TYPE_INT:
				case OMHLexer.TYPE_STRING:
					spans.add(Span.obtain(token.getStartIndex(), TextStyle.makeStyle(EditorColorScheme.KEYWORD)));
					break;
				case OMHLexer.VAL:
				case OMHLexer.VAR:
					spans.add(Span.obtain(token.getStartIndex(), TextStyle.makeStyle(EditorColorScheme.ANNOTATION)));
					break;
				case OMHLexer.COMMENT:
					spans.add(Span.obtain(token.getStartIndex(), TextStyle.makeStyle(EditorColorScheme.COMMENT)));
					break;
				case OMHLexer.STRING:
				case OMHLexer.INT:
				case OMHLexer.DOUBLE:
				case OMHLexer.BOOL:
					spans.add(Span.obtain(token.getStartIndex(), TextStyle.makeStyle(EditorColorScheme.LITERAL)));
					break;
				case OMHLexer.ID:
					spans.add(Span.obtain(token.getStartIndex(), TextStyle.makeStyle(EditorColorScheme.IDENTIFIER_VAR)));
					break;
				case OMHLexer.MUL:
				case OMHLexer.COLON:
				case OMHLexer.DIV:
				case OMHLexer.ADD:
				case OMHLexer.SUB:
				case OMHLexer.ASSIGN:
				case OMHLexer.LPAREN:
				case OMHLexer.RPAREN:
					spans.add(Span.obtain(token.getStartIndex(), TextStyle.makeStyle(EditorColorScheme.OPERATOR)));
					break;
				case OMHLexer.PRINTLN:
				case OMHLexer.PRINT_MOJ3S:
					spans.add(Span.obtain(token.getStartIndex(), TextStyle.makeStyle(EditorColorScheme.KEYWORD)));
					break;

				default:
					spans.add(Span.obtain(token.getStartIndex(), TextStyle.makeStyle(EditorColorScheme.TEXT_NORMAL)));
					break;
			}
		}
		return new LineTokenizeResult<State,Token>(getInitialState(), tokens, spans);
		
	}

	@Override
	public List<CodeBlock> computeBlocks(Content content, AsyncIncrementalAnalyzeManager<CodeAnalyzer.State, Token>.CodeBlockAnalyzeDelegate asyncIncrementalAnalyzeManager) {return null;}

	@Override
	public List<Span> generateSpansForLine(LineTokenizeResult<CodeAnalyzer.State, Token> lineTokenizeResult) {return null;}

	@Override
	public CodeAnalyzer.State getInitialState() {return state;}

	@Override
	public boolean stateEquals(@NonNull CodeAnalyzer.State s, CodeAnalyzer.State s1) {return s.equals(s1);}

    public static class State {}
}
