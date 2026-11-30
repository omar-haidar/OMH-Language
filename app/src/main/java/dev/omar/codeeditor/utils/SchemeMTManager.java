package dev.omar.codeeditor.utils;

import io.github.rosemoe.sora.widget.schemes.EditorColorScheme;

/**
 * MT Manager inspired dark color scheme for Sora CodeEditor.
 */
public class SchemeMTManager extends EditorColorScheme {

    public SchemeMTManager() {
        super(true);
    }

    @Override
    public void applyDefault() {
        super.applyDefault();
        // Editor background & structure
        setColor(WHOLE_BACKGROUND, 0xff1f2228);
        setColor(LINE_NUMBER_BACKGROUND, 0xff191a1e);
        setColor(LINE_NUMBER, 0xff5c6370);
        setColor(LINE_NUMBER_CURRENT, 0xff00e5ff);
        setColor(LINE_DIVIDER, 0xff2c313c);
        setColor(CURRENT_LINE, 0x402d3139);

        // Text & Selection
        setColor(TEXT_NORMAL, 0xffabb2bf);
        setColor(TEXT_SELECTED, 0xffffffff);
        setColor(SELECTED_TEXT_BACKGROUND, 0xff264f78);
        setColor(SELECTION_INSERT, 0xff00e5ff);
        setColor(SELECTION_HANDLE, 0xff00e5ff);

        // Syntax Highlighting (MT Manager Style)
        setColor(KEYWORD, 0xff00e5ff);          // Vibrant Cyan (var, val, int, string, etc.)
        setColor(ANNOTATION, 0xffc678dd);       // Soft Purple
        setColor(LITERAL, 0xff98c379);          // Soft Green (Strings and numbers)
        setColor(IDENTIFIER_VAR, 0xffe5c07b);   // Warm Yellow (Variables / Identifiers)
        setColor(FUNCTION_NAME, 0xff61afef);    // Bright Blue
        setColor(COMMENT, 0xff5c6370);          // Muted Gray Comments
        setColor(OPERATOR, 0xff56b6c2);         // Teal Operators

        // Auto-completion Popup Window
        setColor(COMPLETION_WND_BACKGROUND, 0xff212328);
        setColor(COMPLETION_WND_CORNER, 0xff00e5ff);
        setColor(COMPLETION_WND_ITEM_CURRENT, 0xff2c313c);
        setColor(COMPLETION_WND_TEXT_PRIMARY, 0xff00e5ff);
        setColor(COMPLETION_WND_TEXT_SECONDARY, 0xff5c6370);

        // Scrollbar
        setColor(SCROLL_BAR_THUMB, 0xff3e4451);
        setColor(SCROLL_BAR_THUMB_PRESSED, 0xff00e5ff);

        // Delimiters & Block lines
        setColor(HIGHLIGHTED_DELIMITERS_FOREGROUND, 0xff00e5ff);
        setColor(BLOCK_LINE, 0xff2c313c);
        setColor(BLOCK_LINE_CURRENT, 0xff00e5ff);
    }
}
