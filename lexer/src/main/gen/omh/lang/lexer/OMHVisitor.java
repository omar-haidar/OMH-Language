// Generated from D:\Workspace\IDE\IdeaProjects\OMH-Language\lexer\src\main\antlr\omh\lang\lexer\OMH.g4 by ANTLR 4.9.3
package omh.lang.lexer;
import org.antlr.v4.runtime.tree.ParseTreeVisitor;

/**
 * This interface defines a complete generic visitor for a parse tree produced
 * by {@link OMHParser}.
 *
 * @param <T> The return type of the visit operation. Use {@link Void} for
 * operations with no return type.
 */
public interface OMHVisitor<T> extends ParseTreeVisitor<T> {
	/**
	 * Visit a parse tree produced by {@link OMHParser#program}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitProgram(OMHParser.ProgramContext ctx);
	/**
	 * Visit a parse tree produced by {@link OMHParser#statement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitStatement(OMHParser.StatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link OMHParser#varDecl}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitVarDecl(OMHParser.VarDeclContext ctx);
	/**
	 * Visit a parse tree produced by {@link OMHParser#assignStmt}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAssignStmt(OMHParser.AssignStmtContext ctx);
	/**
	 * Visit a parse tree produced by {@link OMHParser#assignment}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAssignment(OMHParser.AssignmentContext ctx);
	/**
	 * Visit a parse tree produced by {@link OMHParser#printStmt}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPrintStmt(OMHParser.PrintStmtContext ctx);
	/**
	 * Visit a parse tree produced by {@link OMHParser#printMoj3sStmt}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPrintMoj3sStmt(OMHParser.PrintMoj3sStmtContext ctx);
	/**
	 * Visit a parse tree produced by {@link OMHParser#functionDecl}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFunctionDecl(OMHParser.FunctionDeclContext ctx);
	/**
	 * Visit a parse tree produced by {@link OMHParser#parameterList}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitParameterList(OMHParser.ParameterListContext ctx);
	/**
	 * Visit a parse tree produced by {@link OMHParser#parameter}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitParameter(OMHParser.ParameterContext ctx);
	/**
	 * Visit a parse tree produced by {@link OMHParser#returnStmt}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitReturnStmt(OMHParser.ReturnStmtContext ctx);
	/**
	 * Visit a parse tree produced by {@link OMHParser#exprStmt}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitExprStmt(OMHParser.ExprStmtContext ctx);
	/**
	 * Visit a parse tree produced by {@link OMHParser#type}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitType(OMHParser.TypeContext ctx);
	/**
	 * Visit a parse tree produced by the {@code DoubleExpr}
	 * labeled alternative in {@link OMHParser#expression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDoubleExpr(OMHParser.DoubleExprContext ctx);
	/**
	 * Visit a parse tree produced by the {@code StringExpr}
	 * labeled alternative in {@link OMHParser#expression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitStringExpr(OMHParser.StringExprContext ctx);
	/**
	 * Visit a parse tree produced by the {@code BoolExpr}
	 * labeled alternative in {@link OMHParser#expression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitBoolExpr(OMHParser.BoolExprContext ctx);
	/**
	 * Visit a parse tree produced by the {@code FunctionCallExpr}
	 * labeled alternative in {@link OMHParser#expression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFunctionCallExpr(OMHParser.FunctionCallExprContext ctx);
	/**
	 * Visit a parse tree produced by the {@code MulDivExpr}
	 * labeled alternative in {@link OMHParser#expression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMulDivExpr(OMHParser.MulDivExprContext ctx);
	/**
	 * Visit a parse tree produced by the {@code IdExpr}
	 * labeled alternative in {@link OMHParser#expression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitIdExpr(OMHParser.IdExprContext ctx);
	/**
	 * Visit a parse tree produced by the {@code IntExpr}
	 * labeled alternative in {@link OMHParser#expression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitIntExpr(OMHParser.IntExprContext ctx);
	/**
	 * Visit a parse tree produced by the {@code ParenExpr}
	 * labeled alternative in {@link OMHParser#expression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitParenExpr(OMHParser.ParenExprContext ctx);
	/**
	 * Visit a parse tree produced by the {@code AddSubExpr}
	 * labeled alternative in {@link OMHParser#expression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAddSubExpr(OMHParser.AddSubExprContext ctx);
	/**
	 * Visit a parse tree produced by {@link OMHParser#argumentList}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitArgumentList(OMHParser.ArgumentListContext ctx);
}