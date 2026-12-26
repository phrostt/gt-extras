package com.gtextras.mixin;

import com.gtextras.load.LoadTimes;

import dev.latvian.mods.kubejs.event.EventHandlerContainer;
import dev.latvian.mods.kubejs.event.EventJS;
import dev.latvian.mods.kubejs.event.IEventHandler;
import dev.latvian.mods.kubejs.recipe.RecipesEventJS;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Measures how long each script's recipe event takes. */
@Mixin(value = EventHandlerContainer.class, remap = false)
public class KubeScriptTimeMixin {
    @Unique
    private static final ThreadLocal<EventHandlerContainer> GTEXTRAS$CURRENT = new ThreadLocal<>();

    @Redirect(method = "handle", at = @At(value = "FIELD", target = "Ldev/latvian/mods/kubejs/event/EventHandlerContainer;handler:Ldev/latvian/mods/kubejs/event/IEventHandler;", opcode = Opcodes.GETFIELD), require = 0)
    private IEventHandler gtextras$remember(EventHandlerContainer container) {
        GTEXTRAS$CURRENT.set(container);
        return container.handler;
    }

    @Redirect(method = "handle", at = @At(value = "INVOKE", target = "Ldev/latvian/mods/kubejs/event/IEventHandler;onEvent(Ldev/latvian/mods/kubejs/event/EventJS;)Ljava/lang/Object;"), require = 0)
    private Object gtextras$time(IEventHandler handler, EventJS event) throws Throwable {
        EventHandlerContainer container = GTEXTRAS$CURRENT.get();
        if (container == null || !(event instanceof RecipesEventJS)) return handler.onEvent(event);
        long start = System.nanoTime();
        try {
            return handler.onEvent(event);
        } finally {
            LoadTimes.add(container.source + ":" + container.line, System.nanoTime() - start);
        }
    }
}
