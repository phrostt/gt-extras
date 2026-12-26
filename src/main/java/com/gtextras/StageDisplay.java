package com.gtextras;

import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gtextras.gt.stage.StageData;
import com.gtextras.gt.stage.StageRuntime;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

public final class StageDisplay {

    private StageDisplay() {
    }

    public static int linesFor(GTRecipe recipe) {
        if (recipe == null || !StageData.has(recipe.data)) {
            return 0;
        }
        ListTag stages = StageData.list(recipe.data);
        return StageRuntime.lines(stages).size() + (showsTotal(recipe, stages) ? 1 : 0);
    }

    private static boolean showsTotal(GTRecipe recipe, ListTag stages) {
        return !recipe.data.getBoolean("hide_duration") && StageRuntime.averageTries(stages) > 1.0;
    }

    public static void addTotals(GTRecipe recipe, int duration, long eu, List<Component> texts) {
        if (recipe == null || texts.isEmpty() || !StageData.has(recipe.data)) {
            return;
        }
        ListTag stages = StageData.list(recipe.data);
        if (!showsTotal(recipe, stages)) {
            return;
        }
        double tries = StageRuntime.averageTries(stages);
        boolean exact = true;
        for (int i = 0; i < stages.size(); i++) {
            exact &= stages.getCompound(i).getDouble("chance") >= 100;
        }
        String about = exact ? "" : "~";
        double seconds = duration * tries / 20.0;
        texts.set(0, Component.translatable("gtextras.text.try_time", one(duration / 20.0)));
        texts.add(1, seconds < 100
                ? Component.translatable("gtextras.text.full_secs", about + one(seconds), one(tries))
                : Component.translatable("gtextras.text.full_mins", about + one(seconds / 60), one(tries)));
        if (eu > 0 && texts.size() > 2) {
            texts.set(2, Component.translatable("gtceu.recipe.total",
                    about + String.format("%,d", Math.round((double) eu * duration * tries))));
        }
    }

    private static String one(double value) {
        double rounded = Math.round(value * 10) / 10.0;
        return rounded == Math.rint(rounded) ? String.format("%,d", (long) rounded) : String.format("%,.1f", rounded);
    }

    public static int shift(Object recipe) {
        int lines = recipe instanceof GTRecipe gt ? linesFor(gt) : 0;
        return lines > 0 ? (lines - 1) * 10 : 0;
    }

    public static void add(Object widget) {
        try {
            Object recipeObj = field(widget, "recipe");
            if (!(recipeObj instanceof GTRecipe recipe) || !StageData.has(recipe.data)) {
                return;
            }
            Object group = widget;
            Object children = field(widget, "widgets");
            if (!(children instanceof List<?> list)) {
                return;
            }
            int xOffset = (Integer) field(widget, "xOffset");
            int textX = 3 - xOffset;
            int best = 0;
            for (Object child : list) {
                if (child == null || !child.getClass().getSimpleName().equals("LabelWidget")) {
                    continue;
                }
                int[] pos = posOf(child);
                if (pos != null && pos[0] == textX) {
                    best = Math.max(best, pos[1]);
                }
            }
            ListTag stages = StageData.list(recipe.data);
            Class<?> label = Class.forName("com.lowdragmc.lowdraglib.gui.widget.LabelWidget");
            Method addWidget = null;
            for (Class<?> c = group.getClass(); c != null && addWidget == null; c = c.getSuperclass()) {
                for (Method m : c.getDeclaredMethods()) {
                    if (m.getName().equals("addWidget") && m.getParameterCount() == 1) {
                        addWidget = m;
                        break;
                    }
                }
            }
            if (addWidget == null) {
                return;
            }
            addWidget.setAccessible(true);
            int y = best + 10;
            for (String line : StageRuntime.lines(stages)) {
                Object w = label.getConstructor(int.class, int.class, String.class)
                        .newInstance(textX, y, line);
                addWidget.invoke(group, w);
                y += 10;
            }
        } catch (Throwable t) {
            GTExtras.LOGGER.warn("[{}] stage lines failed: {}", GTExtras.MOD_ID, t.toString());
        }
    }

    private static int[] posOf(Object widget) throws ReflectiveOperationException {
        for (String name : new String[]{"getSelfPosition", "getPosition"}) {
            try {
                Object p = widget.getClass().getMethod(name).invoke(widget);
                if (p != null) {
                    return new int[]{p.getClass().getField("x").getInt(p), p.getClass().getField("y").getInt(p)};
                }
            } catch (NoSuchMethodException ignored) {
            }
        }
        return null;
    }

    private static Object field(Object target, String name) throws ReflectiveOperationException {
        for (Class<?> c = target.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(target);
            } catch (NoSuchFieldException ignored) {
            }
        }
        return null;
    }
}
