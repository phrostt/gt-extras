package com.gtextras.gt.build;

import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;

import com.gtextras.GTExtras;

import com.lowdragmc.lowdraglib.gui.modular.ModularUI;
import com.lowdragmc.lowdraglib.gui.widget.ComponentPanelWidget;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** Says on a controller's own screen what keeps it from forming. */
public final class StructureScreen {

    private static final String BUTTON = "gtextras_structure";
    private static final int LINES = 8;

    private record Known(long time, StructureCheck.Report report) {}

    private static final Map<IMultiController, Known> KNOWN = new WeakHashMap<>();

    private StructureScreen() {}

    private static IMultiController controller(ModularUI gui) {
        if (gui == null || !(gui.holder instanceof IMultiController controller) || !(gui.entityPlayer instanceof ServerPlayer)) return null;
        return controller.self().getLevel() == null || controller.isFormed() ? null : controller;
    }

    /** Looked at once a second at most, however many players have the screen open. */
    static StructureCheck.Report report(IMultiController controller) {
        long now = controller.self().getLevel().getGameTime();
        Known known = KNOWN.get(controller);
        if (known != null && now >= known.time && now - known.time < 20) return known.report;
        StructureCheck.Report report;
        try {
            report = StructureCheck.of(controller);
        } catch (RuntimeException e) {
            GTExtras.LOGGER.error("[{}] could not check the structure of {}", GTExtras.MOD_ID, controller.self().getDefinition().getId(), e);
            report = StructureCheck.NOTHING;
        }
        KNOWN.put(controller, new Known(now, report));
        return report;
    }

    public static void explain(ModularUI gui, List<Component> lines) {
        IMultiController controller = controller(gui);
        if (controller == null) return;
        int at = -1;
        for (int i = 0; i < lines.size() && at < 0; i++) {
            if (lines.get(i).getContents() instanceof TranslatableContents text && text.getKey().equals("gtceu.multiblock.invalid_structure")) at = i + 1;
        }
        if (at < 0) return;
        StructureCheck.Report report = report(controller);
        if (!report.places().isEmpty()) {
            boolean on = StructureFrames.shows((ServerPlayer) gui.entityPlayer, controller);
            Component button = Component.translatable(on ? "gtextras.structure.hide" : "gtextras.structure.show");
            lines.add(at++, ComponentPanelWidget.withButton(button, BUTTON));
        }
        int shown = 0;
        for (Component line : report.lines()) {
            if (shown++ == LINES) {
                lines.add(at, Component.translatable("gtextras.structure.more", report.lines().size() - LINES).withStyle(ChatFormatting.GRAY));
                break;
            }
            lines.add(at++, line.copy().withStyle(ChatFormatting.GRAY));
        }
    }

    /** Whether it was this button. */
    public static boolean click(ModularUI gui, String data) {
        if (!BUTTON.equals(data)) return false;
        IMultiController controller = controller(gui);
        if (controller == null) return true;
        ServerPlayer player = (ServerPlayer) gui.entityPlayer;
        if (StructureFrames.shows(player, controller)) StructureFrames.stop(player);
        else {
            StructureFrames.start(player, controller);
            player.server.tell(new TickTask(player.server.getTickCount() + 1, player::closeContainer));
        }
        return true;
    }
}
