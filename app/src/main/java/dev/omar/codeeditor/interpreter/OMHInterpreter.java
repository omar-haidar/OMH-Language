package dev.omar.codeeditor.interpreter;

import omh.lang.lexer.*;
import java.util.HashMap;
import java.util.Map;

public class OMHInterpreter extends OMHBaseVisitor<Object> {

    public interface OutputListener {
        void onOutput(String output);
    }

    private OutputListener outputListener;

    public void setOutputListener(OutputListener listener) {
        this.outputListener = listener;
    }

    private void print(String text) {
        if (outputListener != null) {
            outputListener.onOutput(text);
        } else {
            System.out.println(text);
        }
    }

    // ذاكرة لتخزين قيم المتغيرات: Map<VariableName, Value>
    private final Map<String, Object> memory = new HashMap<>();

    // ذاكرة لتخزين حالة الثبات: Map<VariableName, isConstant>
    private final Map<String, Boolean> immutableVars = new HashMap<>();

    /**
     * تعريف المتغيرات
     * Syntax: (var/val)? ID : type = expr
     */
    @Override
    public Object visitVarDecl(OMHParser.VarDeclContext ctx) {
        String id = ctx.ID().getText();
        Object value = ctx.expression() != null ? visit(ctx.expression()) : null;

        boolean isImmutable = ctx.kind != null && ctx.kind.getType() == OMHParser.VAL;

        if (memory.containsKey(id)) {
            throw new RuntimeException("Error: Variable '" + id + "' is already defined.");
        }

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
            print(value.toString().replace("\"", ""));
        } else {
            print(String.valueOf(value));
        }
        return null;
    }

    @Override
    public Object visitPrintMoj3sStmt(OMHParser.PrintMoj3sStmtContext ctx) {
        print("تحية خاصة للسيد مجعص");
        return null;
    }

    @Override
    public Object visitFunctionDecl(OMHParser.FunctionDeclContext ctx) {
        return null;
    }

    @Override
    public Object visitFunctionCallExpr(OMHParser.FunctionCallExprContext ctx) {
        if (ctx.ID() != null) {
            String funcName = ctx.ID().getText();
            if ("println".equals(funcName)) {
                if (ctx.argumentList() != null && !ctx.argumentList().expression().isEmpty()) {
                    Object val = visit(ctx.argumentList().expression(0));
                    String text = (val instanceof String) ? val.toString().replace("\"", "") : String.valueOf(val);
                    print(text);
                } else {
                    print("");
                }
            } else if ("printMoj3s".equals(funcName)) {
                print("تحية خاصة للسيد مجعص");
            }
        }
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
    public Object visitParenExpr(OMHParser.ParenExprContext ctx) {
        return visit(ctx.expression());
    }
}
