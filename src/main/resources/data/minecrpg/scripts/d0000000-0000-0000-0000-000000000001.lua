function on_trigger_enter(ctx)
    local npc = ctx.spawn_npc(ctx.template("bandit"), ctx.self)

    if npc ~= nil then
        ctx.start_combat(ctx.actor, npc)
    end
end
