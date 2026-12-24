package com.mantodea.minecrpg.engine.ai.combat;

import com.mantodea.minecrpg.engine.content.ContentCatalog;
import com.mantodea.minecrpg.engine.npc.NpcEntity;

public final class NpcCombatAi {
    private final NpcEntity npc;

    private NpcCombatProfile profile;

    private NpcCombatModule activeModule;

    private boolean active;

    private boolean turnDone;

    public NpcCombatAi(NpcEntity npc) {
        this.npc = npc;
    }

    public NpcEntity npc() {
        return npc;
    }

    public NpcCombatProfile profile() {
        if (profile == null && npc.getRootTemplateGuid() != null) {
            var template = ContentCatalog.template(npc.getRootTemplateGuid()).orElse(null);

            if (template != null && template.scriptGuid() != null)
                profile = NpcCombatAiRegistry.get(template.scriptGuid());
        }

        return profile;
    }

    public void setProfile(NpcCombatProfile profile) {
        stopActiveModule(null);
        this.profile = profile;
        this.active = false;
        this.turnDone = false;
    }

    public void beginTurn(NpcCombatContext context) {
        if (profile() == null) {
            turnDone = true;
            return;
        }

        active = true;
        turnDone = false;

        if (activeModule != null
            && (!activeModule.canContinue(context) || activeModule.failed(context)))
            stopActiveModule(context);
    }

    public void tick(NpcCombatContext context) {
        if (!active || turnDone || profile() == null)
            return;

        if (activeModule == null) {
            activeModule = selectModule(context);

            if (activeModule == null) {
                turnDone = true;
                return;
            }

            activeModule.start(context);
        }

        if (!activeModule.canContinue(context) || activeModule.failed(context)) {
            stopActiveModule(context);
            turnDone = true;
            return;
        }

        if (!activeModule.tick(context))
            return;

        stopActiveModule(context);
        turnDone = true;
    }

    public void endCombat(NpcCombatContext context) {
        stopActiveModule(context);
        active = false;
        turnDone = false;
    }

    public boolean turnDone() {
        return turnDone;
    }

    public boolean active() {
        return active;
    }

    private NpcCombatModule selectModule(NpcCombatContext context) {
        NpcCombatModule selected = null;

        for (var factory : profile().modules()) {
            var candidate = factory.get();

            if (candidate == null || !candidate.canStart(context))
                continue;

            if (selected == null || candidate.priority() > selected.priority())
                selected = candidate;
        }

        return selected;
    }

    private void stopActiveModule(NpcCombatContext context) {
        if (activeModule == null)
            return;

        activeModule.stop(context);
        activeModule = null;
    }

    public String debugState() {
        var current = profile();
        var profileText = current == null ? "none" : current.id().toString();
        var moduleText = activeModule == null ? "none" : activeModule.debugName();

        return "combatProfile=" + profileText
            + " active=" + active
            + " module=" + moduleText
            + " turnDone=" + turnDone;
    }
}
