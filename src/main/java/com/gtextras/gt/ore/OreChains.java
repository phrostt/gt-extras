package com.gtextras.gt.ore;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/** Follows an ore through several machines, using the recipes those machines have, and adds up what comes out. */
final class OreChains {

    /** Something a recipe makes. {@code keys} are its id and tags, any of which another recipe may ask for. */
    record Product(Object thing, List<String> keys, long amount, int chance, int most, int boost) {

        boolean certain() {
            return chance >= most;
        }

        String same() {
            return keys.get(0) + '|' + chance + '/' + most + '+' + boost;
        }

        Product times(long factor) {
            return new Product(thing, keys, amount * factor, chance, most, boost);
        }
    }

    record Liquid(Object thing, String name, long amount) {}

    /** One recipe of one machine: a single kind of item goes in, together with any liquids. */
    record Step(String id, List<String> wants, long needs, List<Liquid> liquids, List<Product> products) {}

    record Result(List<Step> starts, List<Liquid> liquids, List<Product> products) {}

    private OreChains() {}

    /** Recipes of one machine by what they take. */
    static Map<String, List<Step>> index(Collection<Step> steps) {
        Map<String, List<Step>> index = new HashMap<>();
        for (Step step : steps) for (String key : step.wants()) index.computeIfAbsent(key, k -> new ArrayList<>()).add(step);
        return index;
    }

    /**
     * @param starts recipes of the first machine that begin with an ore
     * @param later  the recipes of every machine after it, by what they take
     */
    static List<Result> follow(Collection<Step> starts, List<Map<String, List<Step>>> later) {
        Map<String, List<Step>> alike = new LinkedHashMap<>();
        for (Step start : starts) {
            Product main = main(start, later.get(0));
            if (main != null) alike.computeIfAbsent(main.keys().get(0) + 'x' + main.amount() + '/' + start.needs(), k -> new ArrayList<>()).add(start);
        }
        List<Result> results = new ArrayList<>();
        for (List<Step> same : alike.values()) {
            Result result = follow(same, common(same), later);
            if (result != null) results.add(result);
        }
        return results;
    }

    /** What all of these recipes make. An ore in granite also gives granite dust, which the same ore in marble does not. */
    private static List<Product> common(List<Step> steps) {
        List<Product> common = new ArrayList<>(steps.get(0).products());
        for (Step step : steps) common.removeIf(product -> step.products().stream().noneMatch(other -> other.same().equals(product.same()) && other.amount() == product.amount()));
        return common;
    }

    private static Result follow(List<Step> starts, List<Product> products, List<Map<String, List<Step>>> later) {
        if (starts.get(0).needs() != 1) return null;
        Map<String, Product> made = new LinkedHashMap<>();
        Map<String, Liquid> liquids = new LinkedHashMap<>();
        for (Liquid liquid : starts.get(0).liquids()) add(liquids, liquid, 1);
        long times = 1;
        for (Map<String, List<Step>> machine : later) {
            Product main = null;
            for (Product product : products) {
                if (main == null && product.certain() && step(product, machine) != null) main = product;
                else add(made, product.times(times));
            }
            if (main == null) return null;
            Step step = step(main, machine);
            long all = main.amount() * times;
            if (all % step.needs() != 0) return null;
            times = all / step.needs();
            for (Liquid liquid : step.liquids()) add(liquids, liquid, times);
            products = step.products();
        }
        for (Product product : products) add(made, product.times(times));
        return new Result(starts, new ArrayList<>(liquids.values()), new ArrayList<>(made.values()));
    }

    private static void add(Map<String, Product> made, Product product) {
        made.merge(product.same(), product, (a, b) -> new Product(a.thing(), a.keys(), a.amount() + b.amount(), a.chance(), a.most(), a.boost()));
    }

    private static void add(Map<String, Liquid> liquids, Liquid liquid, long times) {
        liquids.merge(liquid.name(), new Liquid(liquid.thing(), liquid.name(), liquid.amount() * times),
                (a, b) -> new Liquid(a.thing(), a.name(), a.amount() + b.amount()));
    }

    private static Product main(Step step, Map<String, List<Step>> next) {
        for (Product product : step.products()) if (product.certain() && step(product, next) != null) return product;
        return null;
    }

    /** The recipe that gets the most out of an item. Of those that are equally good it takes the one that runs on water. */
    private static Step step(Product product, Map<String, List<Step>> machine) {
        Step best = null;
        for (String key : product.keys()) {
            for (Step step : machine.getOrDefault(key, List.of())) if (best == null || better(step, best)) best = step;
        }
        return best;
    }

    private static boolean better(Step step, Step best) {
        if (step.products().size() != best.products().size()) return step.products().size() > best.products().size();
        Predicate<Step> water = s -> s.liquids().stream().allMatch(liquid -> liquid.name().equals("minecraft:water") || liquid.name().equals("forge:water"));
        if (water.test(step) != water.test(best)) return water.test(step);
        return step.id().compareTo(best.id()) < 0;
    }
}
