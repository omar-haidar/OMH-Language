package dev.omar.codeeditor.editor;

import androidx.annotation.NonNull;

import io.github.rosemoe.sora.lang.analysis.AsyncIncrementalAnalyzeManager;
import io.github.rosemoe.sora.lang.analysis.IncrementalAnalyzeManager;
import io.github.rosemoe.sora.lang.styling.CodeBlock;
import io.github.rosemoe.sora.lang.styling.Span;
import io.github.rosemoe.sora.lang.styling.TextStyle;
import io.github.rosemoe.sora.text.Content;
import io.github.rosemoe.sora.widget.CodeEditor;
import io.github.rosemoe.sora.widget.schemes.EditorColorScheme;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import dev.omar.codeeditor.editor.scheme.SchemeMaterial3;
import omh.lang.lexer.OMHLexer;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.Token;

public class CodeAnalyzer extends AsyncIncrementalAnalyzeManager<CodeAnalyzer.State, Token> {

    private static final Pattern HEX_COLOR_PATTERN =
            Pattern.compile("(?i)(?:#|0x)(?:[0-9a-f]{8}|[0-9a-f]{6}|[0-9a-f]{3,4})\\b");

    private final State state = new State();
    private final CodeEditor editor;

    public CodeAnalyzer() {
        this.editor = null;
    }

    public CodeAnalyzer(CodeEditor editor) {
        this.editor = editor;
    }

    @Override
    public IncrementalAnalyzeManager.LineTokenizeResult<CodeAnalyzer.State, Token> tokenizeLine(@NonNull CharSequence lineContent, CodeAnalyzer.State state, int lineIndex) {
        List<Span> spans = new ArrayList<>();

        // Every line must start with a base Span at offset 0 to initialize rendering style
        spans.add(Span.obtain(0, TextStyle.makeStyle(EditorColorScheme.COMMENT)));
        List<Token> tokens = new ArrayList<>();
        OMHLexer lexer = new OMHLexer(CharStreams.fromString(lineContent.toString()));

        while (true) {
            Token token = lexer.nextToken();

            if (token.getType() == OMHLexer.EOF) break;

            tokens.add(token);
            long style;
            switch (token.getType()) {
                case OMHLexer.TYPE_BOOL,
                     OMHLexer.TYPE_DOUBLE,
                     OMHLexer.TYPE_INT,
                     OMHLexer.TYPE_STRING,
                     OMHLexer.PRINTLN,
                     OMHLexer.PRINT_MOJ3S:
                    style = TextStyle.makeStyle(EditorColorScheme.KEYWORD);
                    break;
                case OMHLexer.VAL:
                case OMHLexer.VAR:
                    style = TextStyle.makeStyle(EditorColorScheme.ANNOTATION);
                    break;
                case OMHLexer.COMMENT:
                    style = TextStyle.makeStyle(EditorColorScheme.COMMENT);
                    break;
                case OMHLexer.STRING:
                case OMHLexer.INT:
                case OMHLexer.DOUBLE:
                case OMHLexer.BOOL:
                    style = TextStyle.makeStyle(EditorColorScheme.LITERAL);
                    break;
                case OMHLexer.ID:
                    style = TextStyle.makeStyle(EditorColorScheme.IDENTIFIER_VAR);
                    break;
                case OMHLexer.MUL:
                case OMHLexer.COLON:
                case OMHLexer.DIV:
                case OMHLexer.ADD:
                case OMHLexer.SUB:
                case OMHLexer.ASSIGN:
                case OMHLexer.LPAREN:
                case OMHLexer.RPAREN:
                    style = TextStyle.makeStyle(EditorColorScheme.OPERATOR);
                    break;
                default:
                    style = TextStyle.makeStyle(EditorColorScheme.TEXT_NORMAL);
                    break;
            }
            spans.add(Span.obtain(token.getStartIndex(), style));
        }

        // Scan and highlight Hex Color values with Inlay Color Swatch Badge styling (exact foreground + translucent badge background)
        String lineStr = lineContent.toString();
        Matcher matcher = HEX_COLOR_PATTERN.matcher(lineStr);
        while (matcher.find()) {
            int start = matcher.start();
            int end = matcher.end();
            String hexStr = matcher.group();
            int argb = parseHexColor(hexStr);

            int fgId = SchemeMaterial3.COLOR_HEX_DEFAULT;
            int bgId = 0;
            if (editor != null && editor.getColorScheme() instanceof SchemeMaterial3) {
                int[] ids = ((SchemeMaterial3) editor.getColorScheme()).getOrCreateHexColorIds(argb);
                fgId = ids[0];
                bgId = ids[1];
            }

            // Inlay color swatch badge style: exact true color text + translucent color pill background + bold
            long hexStyle = TextStyle.makeStyle(fgId, bgId, true, false, false, false);
            spans.add(Span.obtain(start, hexStyle));
            spans.add(Span.obtain(end, TextStyle.makeStyle(EditorColorScheme.LITERAL)));
        }

        // Ensure spans are strictly sorted by column index
        Collections.sort(spans, (s1, s2) -> Integer.compare(s1.getColumn(), s2.getColumn()));

        return new LineTokenizeResult<>(getInitialState(), tokens, spans);
    }

    public static int parseHexColor(String hex) {
        if (hex == null) return 0xFFFFA726;
        String clean = hex.trim();
        if (clean.startsWith("#")) {
            clean = clean.substring(1);
        } else if (clean.toLowerCase().startsWith("0x")) {
            clean = clean.substring(2);
        }

        try {
            if (clean.length() == 3) { // #RGB -> RRGGBB
                char r = clean.charAt(0);
                char g = clean.charAt(1);
                char b = clean.charAt(2);
                clean = "" + r + r + g + g + b + b;
            } else if (clean.length() == 4) { // #RGBA -> RRGGBBAA
                char r = clean.charAt(0);
                char g = clean.charAt(1);
                char b = clean.charAt(2);
                char a = clean.charAt(3);
                clean = "" + a + a + r + r + g + g + b + b;
            }

            if (clean.length() == 6) { // RRGGBB -> AARRGGBB
                long val = Long.parseLong(clean, 16);
                return (int) (0xFF000000L | val);
            } else if (clean.length() == 8) { // AARRGGBB
                long val = Long.parseLong(clean, 16);
                return (int) val;
            }
        } catch (Exception ignored) {
        }
        return 0xFFFFA726;
    }

    @Override
    public List<CodeBlock> computeBlocks(Content content, AsyncIncrementalAnalyzeManager<CodeAnalyzer.State, Token>.CodeBlockAnalyzeDelegate asyncIncrementalAnalyzeManager) {
        return null;
    }

    @Override
    public List<Span> generateSpansForLine(LineTokenizeResult<CodeAnalyzer.State, Token> lineTokenizeResult) {
        return null;
    }

    @Override
    public CodeAnalyzer.State getInitialState() {
        return state;
    }

    @Override
    public boolean stateEquals(@NonNull CodeAnalyzer.State s, CodeAnalyzer.State s1) {
        return s.equals(s1);
    }

    public static class State {}
}
