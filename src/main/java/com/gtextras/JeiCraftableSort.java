package com.gtextras;

import java.lang.reflect.Method;

/** Decides which JEI recipe lists are too long to sort by what can be crafted right now. */
public final class JeiCraftableSort {
    private static Method size;
    private static boolean failed;

    private JeiCraftableSort() {
    }

    public static boolean tooLong(Object recipeList) {
        int limit = CoilConfig.get().jeiCraftableSortLimit;
        if (limit <= 0 || failed) return false;
        try {
            if (size == null) size = recipeList.getClass().getMethod("size");
            return (int) size.invoke(recipeList) > limit;
        } catch (ReflectiveOperationException | RuntimeException e) {
            failed = true;
            GTExtras.LOGGER.warn("[{}] could not read the size of a JEI recipe list, long lists stay sorted", GTExtras.MOD_ID, e);
            return false;
        }
    }
}
