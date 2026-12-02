package dev.omar.codeeditor.interpreter.analyzer;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import dev.omar.codeeditor.interpreter.analyzer.rules.AssignmentRule;
import dev.omar.codeeditor.interpreter.analyzer.rules.DivisionByZeroRule;
import dev.omar.codeeditor.interpreter.analyzer.rules.ExpressionRule;
import dev.omar.codeeditor.interpreter.analyzer.rules.FunctionCallRule;
import dev.omar.codeeditor.interpreter.analyzer.rules.FunctionDeclarationRule;
import dev.omar.codeeditor.interpreter.analyzer.rules.PrintStatementRule;
import dev.omar.codeeditor.interpreter.analyzer.rules.UnusedSymbolRule;
import dev.omar.codeeditor.interpreter.analyzer.rules.VariableDeclarationRule;

public class RuleRegistry {

    private final List<LintRule> rules = new ArrayList<>();

    public RuleRegistry() {
        registerDefaultRules();
    }

    public void registerDefaultRules() {
        rules.clear();
        registerRule(new VariableDeclarationRule());
        registerRule(new AssignmentRule());
        registerRule(new FunctionDeclarationRule());
        registerRule(new FunctionCallRule());
        registerRule(new ExpressionRule());
        registerRule(new DivisionByZeroRule());
        registerRule(new PrintStatementRule());
        registerRule(new UnusedSymbolRule());
    }

    public void registerRule(LintRule rule) {
        if (rule != null) {
            unregisterRule(rule.getRuleId());
            rules.add(rule);
        }
    }

    public void unregisterRule(String ruleId) {
        if (ruleId == null) return;
        Iterator<LintRule> iterator = rules.iterator();
        while (iterator.hasNext()) {
            LintRule rule = iterator.next();
            if (ruleId.equals(rule.getRuleId())) {
                iterator.remove();
            }
        }
    }

    public List<LintRule> getRules() {
        return rules;
    }
}
