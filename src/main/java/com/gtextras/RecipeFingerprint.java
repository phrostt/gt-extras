package com.gtextras;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.util.Map;
import java.util.Set;

/** A hash of a recipe's compared fields: equal for every pair of recipes that Almost Unified would call duplicates. */
public final class RecipeFingerprint {
    private static final MethodHandle SANITIZE = findSanitize();

    private RecipeFingerprint() {}

    private static MethodHandle findSanitize() {
        try {
            var method = Class.forName("com.almostreliable.unified.utils.JsonCompare").getDeclaredMethod("sanitize", JsonElement.class);
            method.setAccessible(true);
            return MethodHandles.lookup().unreflect(method);
        } catch (ReflectiveOperationException | LinkageError e) {
            return null;
        }
    }

    public static boolean available() {
        return SANITIZE != null;
    }

    public static long of(JsonObject recipe, Set<String> ignored) {
        long hash = 0;
        for (Map.Entry<String, JsonElement> field : recipe.entrySet()) {
            if (ignored.contains(field.getKey())) continue;
            hash += mix(field.getKey().hashCode() * 31L + hash(sanitize(field.getValue())));
        }
        return hash;
    }

    private static JsonElement sanitize(JsonElement element) {
        try {
            return (JsonElement) SANITIZE.invokeExact(element);
        } catch (Throwable e) {
            throw new IllegalStateException(e);
        }
    }

    private static long hash(JsonElement element) {
        if (element instanceof JsonObject object) {
            long hash = 17;
            for (Map.Entry<String, JsonElement> field : object.entrySet()) {
                hash += mix(field.getKey().hashCode() * 31L + hash(field.getValue()));
            }
            return mix(hash);
        }
        if (element instanceof JsonArray array) {
            long hash = 23;
            for (JsonElement entry : array) hash = hash * 1000003 + hash(entry);
            return mix(hash);
        }
        if (element instanceof JsonPrimitive primitive) {
            if (primitive.isNumber()) return mix(Double.doubleToLongBits(primitive.getAsDouble() + 0.0));
            if (primitive.isBoolean()) return primitive.getAsBoolean() ? 1231 : 1237;
            return mix(primitive.getAsString().hashCode() + 41L);
        }
        return 7;
    }

    private static long mix(long value) {
        value = (value ^ (value >>> 30)) * 0xBF58476D1CE4E5B9L;
        value = (value ^ (value >>> 27)) * 0x94D049BB133111EBL;
        return value ^ (value >>> 31);
    }
}
