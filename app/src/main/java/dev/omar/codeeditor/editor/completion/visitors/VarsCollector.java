package dev.omar.codeeditor.editor.completion.visitors;

import omh.lang.lexer.OMHBaseVisitor;
import omh.lang.lexer.OMHParser;
import dev.omar.codeeditor.editor.completion.CompletionList;
import dev.omar.codeeditor.editor.completion.CompletionItem;
import dev.omar.codeeditor.editor.completion.CompletionKind;

public class VarsCollector extends OMHBaseVisitor<Object> {

	private CompletionList list;

	public VarsCollector(CompletionList list) {
		this.list = list;
	}

	@Override
	public Object visitVarDecl(OMHParser.VarDeclContext ctx) {
		list.addItem(new CompletionItem(ctx.ID().getSymbol().getText(),
										ctx.type().getText(),
										ctx.ID().getSymbol().getText(), 
										CompletionKind.VARIABLE));

		return super.visitVarDecl(ctx);
	}

}
