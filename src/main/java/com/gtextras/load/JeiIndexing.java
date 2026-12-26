package com.gtextras.load;

/** True while JEI builds a recipe page only to read its ingredients. Such a page is thrown away without being shown. */
public final class JeiIndexing {
    private static final ThreadLocal<Boolean> ACTIVE = ThreadLocal.withInitial(() -> false);

    private JeiIndexing() {
    }

    public static boolean active() {
        return ACTIVE.get();
    }

    public static void begin(Object builder) {
        ACTIVE.set(builder.getClass().getSimpleName().equals("IngredientSupplierBuilder"));
    }

    public static void end() {
        ACTIVE.set(false);
    }
}
