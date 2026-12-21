package com.mantodea.xteamy.ruleset.rules.action;

@FunctionalInterface
public interface ActionHandler {
    ActionResult execute(ActionDefinition action, ActionContext context);
}
