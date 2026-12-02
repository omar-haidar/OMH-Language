package dev.omar.codeeditor.interpreter;

import org.antlr.v4.runtime.tree.ErrorNode;
import org.antlr.v4.runtime.tree.ParseTree;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import dev.omar.codeeditor.interpreter.analyzer.AnalysisContext;
import dev.omar.codeeditor.interpreter.analyzer.LintRule;
import dev.omar.codeeditor.interpreter.analyzer.RuleRegistry;
import dev.omar.codeeditor.interpreter.analyzer.symbols.VariableSymbol;
import dev.omar.codeeditor.interpreter.diagnostic.Diagnostic;
import omh.lang.lexer.OMHBaseVisitor;
import omh.lang.lexer.OMHParser;

public class OMHAnalyzer extends OMHBaseVisitor<Object> {

    private final RuleRegistry ruleRegistry;
    private final AnalysisContext context;

    public final Set<String> definedVariables = new HashSet<>();
    public final Set<String> immutableVariables = new HashSet<>();
    public final Map<String, String> variableTypes = new HashMap<>();
    public final Set<Variable> vars = new HashSet<>();

    private DiagnosticReporter reporter;

    public class Variable {
        public String name;
        public String type;
        public boolean isMutable;

        public Variable(String name, String type, boolean isMutable) {
            this.name = name;
            this.type = type;
            this.isMutable = isMutable;
        }
    }

    public interface DiagnosticReporter {
        void report(Diagnostic d);
    }

    public OMHAnalyzer() {
        this(new RuleRegistry());
    }

    public OMHAnalyzer(RuleRegistry ruleRegistry) {
        this.ruleRegistry = ruleRegistry != null ? ruleRegistry : new RuleRegistry();
        this.context = new AnalysisContext();
    }

    public RuleRegistry getRuleRegistry() {
        return ruleRegistry;
    }

    public void setReporter(DiagnosticReporter reporter) {
        this.reporter = reporter;
    }

    public List<Diagnostic> getDiagnostics() {
        return context.getDiagnostics();
    }

    public void report(String message, int line, int col, int start, int end) {
        report(message, line, col, start, end, Diagnostic.Severity.ERROR);
    }

    public void report(String message, int line, int col, int start, int end, Diagnostic.Severity severity) {
        context.reportError(message, line, col, start, end);
        if (reporter != null) {
            reporter.report(new Diagnostic(message, line, col, start, end, severity));
        }
    }

    public void clear() {
        vars.clear();
        definedVariables.clear();
        immutableVariables.clear();
        variableTypes.clear();
        context.clear();
    }

    public List<Diagnostic> analyze(ParseTree tree, List<Diagnostic> initialSyntaxDiagnostics) {
        clear();
        if (initialSyntaxDiagnostics != null) {
            context.getDiagnostics().addAll(initialSyntaxDiagnostics);
        }
        if (tree != null) {
            visit(tree);
            for (LintRule rule : ruleRegistry.getRules()) {
                rule.postAnalysis(context);
            }
        }
        syncLegacyFields();
        return context.getDiagnostics();
    }

    private void syncLegacyFields() {
        for (Map.Entry<String, VariableSymbol> entry : context.getVariableSymbols().entrySet()) {
            String name = entry.getKey();
            VariableSymbol sym = entry.getValue();
            definedVariables.add(name);
            variableTypes.put(name, sym.type);
            vars.add(new Variable(name, sym.type, !sym.isImmutable));
            if (sym.isImmutable) {
                immutableVariables.add(name);
            }
        }
    }

    @Override
    public Object visitVarDecl(OMHParser.VarDeclContext ctx) {
        for (LintRule rule : ruleRegistry.getRules()) {
            rule.visitVarDecl(ctx, context);
        }
        return super.visitVarDecl(ctx);
    }

    @Override
    public Object visitAssignStmt(OMHParser.AssignStmtContext ctx) {
        for (LintRule rule : ruleRegistry.getRules()) {
            rule.visitAssignStmt(ctx, context);
        }
        return super.visitAssignStmt(ctx);
    }

    @Override
    public Object visitFunctionDecl(OMHParser.FunctionDeclContext ctx) {
        for (LintRule rule : ruleRegistry.getRules()) {
            rule.visitFunctionDecl(ctx, context);
        }
        return super.visitFunctionDecl(ctx);
    }

    @Override
    public Object visitFunctionCallExpr(OMHParser.FunctionCallExprContext ctx) {
        for (LintRule rule : ruleRegistry.getRules()) {
            rule.visitFunctionCallExpr(ctx, context);
        }
        return super.visitFunctionCallExpr(ctx);
    }

    @Override
    public Object visitMulDivExpr(OMHParser.MulDivExprContext ctx) {
        for (LintRule rule : ruleRegistry.getRules()) {
            rule.visitMulDivExpr(ctx, context);
        }
        return super.visitMulDivExpr(ctx);
    }

    @Override
    public Object visitAddSubExpr(OMHParser.AddSubExprContext ctx) {
        for (LintRule rule : ruleRegistry.getRules()) {
            rule.visitAddSubExpr(ctx, context);
        }
        return super.visitAddSubExpr(ctx);
    }

    @Override
    public Object visitIdExpr(OMHParser.IdExprContext ctx) {
        for (LintRule rule : ruleRegistry.getRules()) {
            rule.visitIdExpr(ctx, context);
        }
        return super.visitIdExpr(ctx);
    }

    @Override
    public Object visitPrintStmt(OMHParser.PrintStmtContext ctx) {
        for (LintRule rule : ruleRegistry.getRules()) {
            rule.visitPrintStmt(ctx, context);
        }
        return super.visitPrintStmt(ctx);
    }

    @Override
    public Object visitPrintMoj3sStmt(OMHParser.PrintMoj3sStmtContext ctx) {
        for (LintRule rule : ruleRegistry.getRules()) {
            rule.visitPrintMoj3sStmt(ctx, context);
        }
        return super.visitPrintMoj3sStmt(ctx);
    }

    @Override
    public Object visitErrorNode(ErrorNode node) {
        for (LintRule rule : ruleRegistry.getRules()) {
            rule.visitErrorNode(node, context);
        }
        return super.visitErrorNode(node);
    }
}
