package dev.omar.codeeditor.interpreter;

import dev.omar.codeeditor.interpreter.diagnostic.Diagnostic;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import omh.lang.lexer.OMHBaseVisitor;
import omh.lang.lexer.OMHParser;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.ErrorNode;
import dev.omar.codeeditor.editor.SymbolTable;
import dev.omar.codeeditor.editor.DataContext;
import omh.lang.lexer.OMHParser.PrintMoj3sStmtContext;
import java.util.Arrays;

// غيرنا Void إلى Object لنتمكن من إرجاع أنواع البيانات من التعبيرات
public class OMHAnalyzer extends OMHBaseVisitor<Object> {

    private final List<Diagnostic> diagnostics = new ArrayList<>();
    public final Set<String> definedVariables = new HashSet<>();
    public final Set<String> immutableVariables = new HashSet<>();
	public final Set<Variable> vars = new HashSet<>();
	
	public class Variable {
		public String name,type;
		public boolean isMutable;

		public Variable(String name, String type, boolean isMutable) {
			this.name = name;
			this.type = type;
			this.isMutable = isMutable;
		}
	}
	
	
    // خريطة لتخزين نوع كل متغير تم تعريفه
    private final Map<String, String> variableTypes = new HashMap<>();

    private DiagnosticReporter reporter;

    public interface DiagnosticReporter {
        void report(Diagnostic d);
    }

    public void setReporter(DiagnosticReporter reporter) {
        this.reporter = reporter;
    }

    public List<Diagnostic> getDiagnostics() {
        return diagnostics;
    }

    public void report(String message, int line, int col, int start, int end) {
        Diagnostic d = new Diagnostic(message, line, col, start, end);
        diagnostics.add(d);
        if (reporter != null) {
            reporter.report(d);
        }

    }

    public void clear() {
		vars.clear();
        diagnostics.clear();
        definedVariables.clear();
        immutableVariables.clear();
        variableTypes.clear();
    }

	// --- تحليل التعريفات والإسناد المعدل ---

    @Override
    public Object visitDeclStmt(OMHParser.DeclStmtContext ctx) {
        if (ctx.varDecl() != null) {
            OMHParser.VarDeclContext varCtx = ctx.varDecl();

            String id = varCtx.ID().getSymbol().getText();
            String declaredType = varCtx.type().getStart().getText();
            Token idToken = varCtx.ID().getSymbol();
			if (declaredType != null && !Arrays.asList(DATA_TYPES).contains(declaredType)) {
				report("Not supported data type '" + declaredType + "'",
					   varCtx.type().getStart().getLine(), varCtx.type().getStart().getCharPositionInLine(),
					   varCtx.type().getStart().getStartIndex(),
					   varCtx.type().getStart().getStopIndex());
			}

            if (definedVariables.contains(id)) {
                report("Variable '" + id + "' is already defined.", 
                       idToken.getLine(), idToken.getCharPositionInLine(),
                       idToken.getStartIndex(), idToken.getStopIndex());
            } else {
                // التحقق مما إذا كان المستخدم كتب '=' ولم يكتب قيمة
                if (varCtx.expression() == null) {
                    Token assignToken = varCtx.ASSIGN() != null ? varCtx.ASSIGN().getSymbol() : idToken;
                    report("Expected value after '=' for variable '" + id + "'", 
                           assignToken.getLine(), assignToken.getCharPositionInLine() + 1,
                           assignToken.getStartIndex(), assignToken.getStopIndex());
                } else {
                    // استنتاج نوع القيمة المسندة
                    String valueType = (String) visit(varCtx.expression());

                    if (valueType != null && !isCompatible(declaredType, valueType)) {
                        Token exprToken = varCtx.expression().getStart();
                        report("Type mismatch: Cannot assign " + valueType + " to " + declaredType,
                               exprToken.getLine(), exprToken.getCharPositionInLine(),
                               varCtx.expression().getStart().getStartIndex(),
                               varCtx.expression().getStop().getStopIndex());
                    }

                    // نسجل المتغير حتى لو القيمة بها خطأ نوع، لتجنب أخطاء "غير معرف" لاحقاً
                    definedVariables.add(id);
					vars.add(new Variable(id,declaredType,varCtx.kind != null && varCtx.kind.getType() == OMHParser.VAL));
                    variableTypes.put(id, declaredType);
                    if (varCtx.kind != null && varCtx.kind.getType() == OMHParser.VAL) {
                        immutableVariables.add(id);
                    }
                }
            }
        }
        return null;
    }

    @Override
    public Object visitAssignStmt(OMHParser.AssignStmtContext ctx) {
        if (ctx.assignment() != null) {
            String id = ctx.assignment().ID().getText();
            Token idToken = ctx.assignment().ID().getSymbol();

            if (!definedVariables.contains(id)) {
                report("Variable '" + id + "' is not defined.", 
                       idToken.getLine(), idToken.getCharPositionInLine(),
                       idToken.getStartIndex(), idToken.getStopIndex());
            } else if (immutableVariables.contains(id)) {
                report("Cannot reassign value to constant 'val' variable '" + id + "'.", 
                       idToken.getLine(), idToken.getCharPositionInLine(),
                       idToken.getStartIndex(), idToken.getStopIndex());
            } else {
                // التحقق مما إذا كان الإسناد فارغاً: x = 
                if (ctx.assignment().expression() == null) {
                    Token assignToken = ctx.assignment().ASSIGN().getSymbol();
                    report("Assignment expected a value for '" + id + "'", 
                           assignToken.getLine(), assignToken.getCharPositionInLine() + 1,
                           assignToken.getStartIndex(), assignToken.getStopIndex() + 2);
                } else {
                    String existingType = variableTypes.get(id);
                    String newValueType = (String) visit(ctx.assignment().expression());

                    if (newValueType != null && !isCompatible(existingType, newValueType)) {
                        report("Type mismatch: Variable '" + id + "' is " + existingType + " but you assigned " + newValueType,
                               idToken.getLine(), idToken.getCharPositionInLine(),
                               ctx.assignment().expression().getStart().getStartIndex(),
                               ctx.assignment().expression().getStop().getStopIndex());
                    }
                }
            }
        }
        return null;
    }





    // --- استنتاج الأنواع من التعبيرات ---
	private final String[] DATA_TYPES = {"int","double","bool","string"};
    @Override
    public Object visitIntExpr(OMHParser.IntExprContext ctx) {
        return "int";
    }

    @Override
    public Object visitDoubleExpr(OMHParser.DoubleExprContext ctx) {
        return "double";
    }

    @Override
    public Object visitStringExpr(OMHParser.StringExprContext ctx) {
        return "string";
    }

    @Override
    public Object visitBoolExpr(OMHParser.BoolExprContext ctx) {
        return "bool";
    }

    @Override
    public Object visitIdExpr(OMHParser.IdExprContext ctx) {
        String id = ctx.ID().getText();
        if (!definedVariables.contains(id)) {
            Token token = ctx.ID().getSymbol();
            report("Variable '" + id + "' is not defined.", 
                   token.getLine(), token.getCharPositionInLine(),
                   token.getStartIndex(), token.getStopIndex());
            return "unknown";
        }
        return variableTypes.get(id);
    }

    @Override
    public Object visitAddSubExpr(OMHParser.AddSubExprContext ctx) {
        String left = (String) visit(ctx.left);
        String right = (String) visit(ctx.right);

        // إذا كان أحدهما double فالنتيجة double، وإلا int
        if ("double".equals(left) || "double".equals(right)) return "double";
        if ("string".equals(left) || "string".equals(right)) return "string"; // دعم دمج النصوص
        return "int";
    }

    // --- تطوير تحليل Print Statement ---

    @Override
    public Object visitPrintStmt(OMHParser.PrintStmtContext ctx) {
        Token token = ctx.getStart();
        if (ctx.expression() == null) {

            report("Error: println() requires an argument to print.", 
                   token.getLine(), token.getCharPositionInLine(),
                   ctx.getStart().getStartIndex(), ctx.getStop().getStopIndex());
        } else if (ctx.LPAREN() == null) {
			report("Error: '(' expected.", 
				   token.getLine(), token.getCharPositionInLine(),
				   ctx.getStart().getStartIndex(), ctx.getStart().getStopIndex() + 2);
        } else if (ctx.RPAREN() == null) {
			Token LPAREN = ctx.LPAREN().getSymbol();
			report("Error: ')' expected.", 
				   LPAREN.getLine(), LPAREN.getCharPositionInLine(),
				   LPAREN.getStartIndex(), LPAREN.getStopIndex() + 2);

		} else {
			visit(ctx.expression());

        }
        return null;
    }

	@Override
	public Object visitPrintMoj3sStmt(OMHParser.PrintMoj3sStmtContext ctx) {
		if (ctx.LPAREN() == null) {
            Token token = ctx.getStart();
            report("Error: '(' expected.", 
                   token.getLine(), token.getCharPositionInLine(),
                   ctx.getStart().getStartIndex(), ctx.getStop().getStopIndex() + 2);
        } else if (ctx.RPAREN() == null) {
			Token token = ctx.LPAREN().getSymbol();
            report("Error: ')' expected.", 
                   token.getLine(), token.getCharPositionInLine(),
                   ctx.LPAREN().getSymbol().getStartIndex(), ctx.LPAREN().getSymbol().getStopIndex() + 2);
		} else {

		}
		return null;
	}



    // --- دوال مساعدة ---

    /**
     * التحقق هل النوعان متوافقان؟
     * مثلاً: يمكن وضع int داخل double، لكن لا يمكن وضع string داخل int.
     */
    private boolean isCompatible(String declared, String actual) {
        if (declared.equals(actual)) return true;
        if (declared.equals("double") && actual.equals("int")) return true; // الرفع التلقائي
        return false;
    }

    @Override
    public Object visitErrorNode(ErrorNode node) {
        Token token = node.getSymbol();
        // تحسين رسالة خطأ النحو للمستخدم
        report("Syntax Error: Unexpected token '" + node.getText() + "'", 
               token.getLine(), token.getCharPositionInLine(),
               token.getStartIndex(), token.getStopIndex());
        return null;
    }
}

