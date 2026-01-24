package dev.omar.codeeditor.interpreter;


import omh.lang.lexer.*; // استيراد الكلاسات المولدة من ANTLR
import java.util.HashMap;
import java.util.Map;
import omh.lang.lexer.OMHParser.PrintMoj3sStmtContext;

public class OMHInterpreter extends OMHBaseVisitor<Object> {

    // ذاكرة لتخزين قيم المتغيرات: Map<VariableName, Value>
    private final Map<String, Object> memory = new HashMap<>();

    // ذاكرة لتخزين حالة الثبات: Map<VariableName, isConstant>
    private final Map<String, Boolean> immutableVars = new HashMap<>();

    /**
     * تعريف المتغيرات
     * Syntax: (var/val)? ID : type = expr
     */
    @Override
    public Object visitDeclStmt(OMHParser.DeclStmtContext ctx) {
        String id = ctx.varDecl().ID().getText();
        Object value = visit(ctx.varDecl().expression());

        // تحديد هل هو ثابت أم متغير
        // إذا كان 'val' موجوداً فهو ثابت، وإلا فهو متغير (var هو الافتراضي)
        boolean isImmutable = ctx.varDecl().kind != null && ctx.varDecl().kind.getType() == OMHParser.VAL;

        if (memory.containsKey(id)) {
            throw new RuntimeException("Error: Variable '" + id + "' is already defined.");
        }

        // هنا يمكن إضافة تحقق من النوع (Type Checking) بناءً على ctx.type()
        // سأتجاوزه للتبسيط، لكن يمكننا إضافته إذا أردت.

        memory.put(id, value);
        immutableVars.put(id, isImmutable);

        return value;
    }

    /**
     * إعادة الإسناد
     * Syntax: ID = expr
     */
    @Override
    public Object visitAssignStmt(OMHParser.AssignStmtContext ctx) {
        String id = ctx.assignment().ID().getText();
        Object newValue = visit(ctx.assignment().expression());

        if (!memory.containsKey(id)) {
            throw new RuntimeException("Error: Variable '" + id + "' is not defined.");
        }

        // التحقق مما إذا كان المتغير معرف كـ val
        if (immutableVars.get(id)) {
            throw new RuntimeException("Error: Cannot reassign value to constant 'val' variable '" + id + "'.");
        }

        memory.put(id, newValue);
        return newValue;
    }

    /**
     * جملة الطباعة
     */
    @Override
    public Object visitPrintStmt(OMHParser.PrintStmtContext ctx) {
        Object value = visit(ctx.expression());
        // إزالة علامات التنصيص إذا كان نصاً
        if (value instanceof String) {
			System.out.println(value.toString().replace("\"", ""));
        } else {
			System.out.println(value);
        }
        return null;
    }

	@Override
	public Object visitPrintMoj3sStmt(OMHParser.PrintMoj3sStmtContext ctx) {
		System.out.println("تحية خاصة للسيد مجعص");
		return null;
	}
	
	

    /**
     * استرجاع قيمة متغير
     */
    @Override
    public Object visitIdExpr(OMHParser.IdExprContext ctx) {
        String id = ctx.ID().getText();
        if (memory.containsKey(id)) {
            return memory.get(id);
        }
        throw new RuntimeException("Error: Variable '" + id + "' not found.");
    }

    /**
     * التعامل مع الأرقام الصحيحة
     */
    @Override
    public Object visitIntExpr(OMHParser.IntExprContext ctx) {
        return Integer.parseInt(ctx.INT().getText());
    }

    /**
     * التعامل مع الأرقام العشرية
     */
    @Override
    public Object visitDoubleExpr(OMHParser.DoubleExprContext ctx) {
        return Double.parseDouble(ctx.DOUBLE().getText());
    }

    /**
     * التعامل مع النصوص
     */
    @Override
    public Object visitStringExpr(OMHParser.StringExprContext ctx) {
        return ctx.STRING().getText();
    }

	/**
     * التعامل مع البوليان
     */
    @Override
    public Object visitBoolExpr(OMHParser.BoolExprContext ctx) {
        return Boolean.parseBoolean(ctx.BOOL().getText());
    }

    /**
     * العمليات الحسابية: الضرب والقسمة
     */
    @Override
    public Object visitMulDivExpr(OMHParser.MulDivExprContext ctx) {
        Number left = (Number) visit(ctx.left);
        Number right = (Number) visit(ctx.right);

        boolean isDouble = left instanceof Double || right instanceof Double;

        if (ctx.op.getType() == OMHParser.MUL) {
            return isDouble ? left.doubleValue() * right.doubleValue() : left.intValue() * right.intValue();
        } else {
            return isDouble ? left.doubleValue() / right.doubleValue() : left.intValue() / right.intValue();
        }
    }

    /**
     * العمليات الحسابية: الجمع والطرح
     */
    @Override
    public Object visitAddSubExpr(OMHParser.AddSubExprContext ctx) {
        Object leftObj = visit(ctx.left);
        Object rightObj = visit(ctx.right);

        // إذا كان أحد الطرفين نصاً، نقوم بعملية Concatenation
        if (leftObj instanceof String || rightObj instanceof String) {
            return leftObj.toString().replace("\"", "") + rightObj.toString().replace("\"", "");
        }

        Number left = (Number) leftObj;
        Number right = (Number) rightObj;

        boolean isDouble = left instanceof Double || right instanceof Double;

        if (ctx.op.getType() == OMHParser.ADD) {
            return isDouble ? left.doubleValue() + right.doubleValue() : left.intValue() + right.intValue();
        } else {
            return isDouble ? left.doubleValue() - right.doubleValue() : left.intValue() - right.intValue();
        }
    }

    /**
     * الأقواس (Grouping)
     */
    @Override
    public Object visitParenthesesExpr(OMHParser.ParenthesesExprContext ctx) {
        return visit(ctx.expression());
    }
}

