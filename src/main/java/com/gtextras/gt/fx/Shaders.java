package com.gtextras.gt.fx;

import java.lang.reflect.Method;
import java.util.function.BooleanSupplier;

/** Oculus and its forks share one API; without it there are no shaders. */
public final class Shaders {

    private static final BooleanSupplier IN_USE = find();

    private Shaders() {}

    public static boolean inUse() {
        return IN_USE.getAsBoolean();
    }

    private static BooleanSupplier find() {
        try {
            Class<?> type = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            Object api = type.getMethod("getInstance").invoke(null);
            Method inUse = type.getMethod("isShaderPackInUse");
            return () -> {
                try {
                    return (Boolean) inUse.invoke(api);
                } catch (ReflectiveOperationException e) {
                    return false;
                }
            };
        } catch (ReflectiveOperationException | LinkageError e) {
            return () -> false;
        }
    }
}
