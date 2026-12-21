package com.mantodea.minecrpg.engine.action;

@FunctionalInterface
public interface ActionHandler {
    ActionResult execute(ActionDefinition action, ActionContext context);
}
