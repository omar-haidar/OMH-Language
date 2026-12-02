package dev.omar.codeeditor.interpreter.analyzer;

import org.antlr.v4.runtime.tree.ErrorNode;
import omh.lang.lexer.OMHParser;

public interface LintRule {

    String getRuleId();

    default void visitVarDecl(OMHParser.VarDeclContext ctx, AnalysisContext context) {}

    default void visitAssignStmt(OMHParser.AssignStmtContext ctx, AnalysisContext context) {}

    default void visitFunctionDecl(OMHParser.FunctionDeclContext ctx, AnalysisContext context) {}

    default void visitFunctionCallExpr(OMHParser.FunctionCallExprContext ctx, AnalysisContext context) {}

    default void visitMulDivExpr(OMHParser.MulDivExprContext ctx, AnalysisContext context) {}

    default void visitAddSubExpr(OMHParser.AddSubExprContext ctx, AnalysisContext context) {}

    default void visitIdExpr(OMHParser.IdExprContext ctx, AnalysisContext context) {}

    default void visitPrintStmt(OMHParser.PrintStmtContext ctx, AnalysisContext context) {}

    default void visitPrintMoj3sStmt(OMHParser.PrintMoj3sStmtContext ctx, AnalysisContext context) {}

    default void visitErrorNode(ErrorNode node, AnalysisContext context) {}

    default void postAnalysis(AnalysisContext context) {}
}
