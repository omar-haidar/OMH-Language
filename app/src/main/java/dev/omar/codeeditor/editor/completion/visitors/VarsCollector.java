package dev.omar.codeeditor.editor.completion.visitors;

import dev.omar.codeeditor.editor.completion.CompletionItem;
import dev.omar.codeeditor.editor.completion.CompletionKind;
import dev.omar.codeeditor.editor.completion.CompletionList;
import io.github.rosemoe.sora.text.CharPosition;
import omh.lang.lexer.OMHBaseVisitor;
import omh.lang.lexer.OMHParser;

public class VarsCollector extends OMHBaseVisitor<Object> {

	private CompletionList list;
	private CharPosition position;

	public VarsCollector(CompletionList list, CharPosition position) {
		this.list = list;
		this.position = position;
	}


	@Override
	public Object visitVarDecl(OMHParser.VarDeclContext ctx) {
		if (position.index >= ctx.ID().getSymbol().getStopIndex()) {
			list.addItem(
				new CompletionItem(ctx.ID().getSymbol().getText(),
								   ctx.type().getText(),
								   ctx.ID().getSymbol().getText(), 
								   CompletionKind.VARIABLE));
		}

		return super.visitVarDecl(ctx);
	}

}
