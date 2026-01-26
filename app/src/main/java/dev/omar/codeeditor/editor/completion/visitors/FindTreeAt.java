package dev.omar.codeeditor.editor.completion.visitors;


import omh.lang.lexer.OMHBaseVisitor;
import omh.lang.lexer.OMHParser;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.TerminalNode;

import java.util.ArrayList;
import java.util.List;

public class FindTreeAt extends OMHBaseVisitor<ParseTree> {

    private final OMHParser.ProgramContext tree;
    private final int cursor;
    private ParseTree bestMatch;
    private final List<ParseTree> allMatches = new ArrayList<>();
    private ParseTree parentMatch;

    public FindTreeAt(OMHParser.ProgramContext tree, int cursor) {
        this.tree = tree;
        this.cursor = cursor;
    }

    /**
     * البحث عن العقدة الحالية عند موقع المؤشر
     */
    public ParseTree find() {
        visit(tree);
        return bestMatch;
    }

    /**
     * الحصول على جميع العقد التي تحتوي على المؤشر (من الأعم إلى الأخص)
     */
    public List<ParseTree> findAll() {
        visit(tree);
        return new ArrayList<ParseTree>(allMatches);
    }

    /**
     * الحصول على العقدة الأصل للعقدة الحالية
     */
    public ParseTree getParent() {
        return parentMatch;
    }

    @Override
    public ParseTree visit(ParseTree node) {
        if (node instanceof ParserRuleContext) {
            ParserRuleContext ctx = (ParserRuleContext) node;

            if (isCursorInside(ctx)) {
                // حفظ العقدة الأصل قبل تحديث bestMatch
                if (bestMatch != null) {
                    parentMatch = bestMatch;
                }

                // تحديث أفضل تطابق
                bestMatch = ctx;
                allMatches.add(ctx);

                // استمرار البحث في العقد الفرعية
                return super.visit(ctx);
            }
        }
        return null;
    }

    @Override
    public ParseTree visitTerminal(TerminalNode node) {
        if (isCursorInside(node.getSymbol())) {
            if (bestMatch != null) {
                parentMatch = bestMatch;
            }
            bestMatch = node;
            allMatches.add(node);
        }
        return node;
    }

    /**
     * الحصول على النص الموجود تحت المؤشر
     */
    public String getTextAtCursor() {
        if (bestMatch instanceof ParserRuleContext) {
            return ((ParserRuleContext) bestMatch).getText();
        } else if (bestMatch instanceof TerminalNode) {
            return ((TerminalNode) bestMatch).getText();
        }
        return "";
    }

    /**
     * التحقق مما إذا كان المؤشر في بداية العقدة
     */
    public boolean isAtStart() {
        if (bestMatch instanceof ParserRuleContext) {
            ParserRuleContext ctx = (ParserRuleContext) bestMatch;
            return ctx.start != null && cursor == ctx.start.getStartIndex();
        } else if (bestMatch instanceof TerminalNode) {
            TerminalNode node = (TerminalNode) bestMatch;
            return cursor == node.getSymbol().getStartIndex();
        }
        return false;
    }

    /**
     * التحقق مما إذا كان المؤشر في نهاية العقدة
     */
    public boolean isAtEnd() {
        if (bestMatch instanceof ParserRuleContext) {
            ParserRuleContext ctx = (ParserRuleContext) bestMatch;
            return ctx.stop != null && cursor == ctx.stop.getStopIndex();
        } else if (bestMatch instanceof TerminalNode) {
            TerminalNode node = (TerminalNode) bestMatch;
            return cursor == node.getSymbol().getStopIndex();
        }
        return false;
    }

    private boolean isCursorInside(ParserRuleContext ctx) {
        if (ctx.start == null || ctx.stop == null) {
            return false;
        }

        int startIndex = ctx.start.getStartIndex();
        int stopIndex = ctx.stop.getStopIndex();

        return startIndex <= cursor && cursor <= stopIndex;
    }

    private boolean isCursorInside(org.antlr.v4.runtime.Token token) {
        if (token == null) {
            return false;
        }

        int startIndex = token.getStartIndex();
        int stopIndex = token.getStopIndex();

        return startIndex <= cursor && cursor <= stopIndex;
    }
}
