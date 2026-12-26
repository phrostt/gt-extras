package com.gtextras.gt.build;

import com.gregtechceu.gtceu.api.pattern.predicates.SimplePredicate;

import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;

import java.util.HashMap;
import java.util.Map;

/** How often each rule of a pattern is used, altogether and in each layer. */
final class Counts {

    private final Reference2IntOpenHashMap<SimplePredicate> all = new Reference2IntOpenHashMap<>();
    private final Map<Integer, Reference2IntOpenHashMap<SimplePredicate>> layers = new HashMap<>();

    void add(SimplePredicate rule, int layer) {
        all.addTo(rule, 1);
        layers.computeIfAbsent(layer, k -> new Reference2IntOpenHashMap<>()).addTo(rule, 1);
    }

    int all(SimplePredicate rule) {
        return all.getInt(rule);
    }

    int layer(SimplePredicate rule, int layer) {
        Reference2IntOpenHashMap<SimplePredicate> counts = layers.get(layer);
        return counts == null ? 0 : counts.getInt(rule);
    }

    boolean full(SimplePredicate rule, int layer) {
        return rule.maxCount != -1 && all(rule) >= rule.maxCount || rule.maxLayerCount != -1 && layer(rule, layer) >= rule.maxLayerCount;
    }
}
