package com.gtextras.mixin;

import com.almostreliable.unified.config.DuplicationConfig;
import com.almostreliable.unified.recipe.RecipeLink;
import com.almostreliable.unified.utils.JsonCompare;
import com.google.gson.JsonObject;
import com.gtextras.RecipeFingerprint;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Almost Unified compares every unified recipe with every other recipe of its type to find duplicates. Two recipes can
 * only match when all compared fields are equal, so it is enough to compare the ones whose fields have the same hash.
 * The comparison itself, its order and its result stay Almost Unified's own.
 */
@Pseudo
@Mixin(targets = "com.almostreliable.unified.recipe.RecipeTransformer", remap = false)
public class UnifiedDuplicatesMixin {
    @Shadow
    @Final
    private DuplicationConfig duplicationConfig;

    @Inject(method = "handleDuplicates", at = @At("HEAD"), cancellable = true, require = 0)
    private void gtextras$compareLikely(Collection<RecipeLink> links, List<RecipeLink> all, CallbackInfoReturnable<Set<?>> cir) {
        if (!RecipeFingerprint.available()) return;
        Set<RecipeLink.DuplicateLink> duplicates = new HashSet<>();
        if (links.isEmpty() || all.isEmpty()) {
            cir.setReturnValue(duplicates);
            return;
        }
        JsonCompare.CompareSettings settings = duplicationConfig.getCompareSettings(all.get(0).getType());
        Map<Long, List<RecipeLink>> alike = new HashMap<>(all.size() * 2);
        Map<RecipeLink, Long> prints = new IdentityHashMap<>(all.size() * 2);
        for (RecipeLink link : all) {
            if (duplicationConfig.shouldIgnoreRecipe(link)) continue;
            JsonObject json = link.getActual();
            long print = RecipeFingerprint.of(json, settings.getIgnoredFields());
            prints.put(link, print);
            alike.computeIfAbsent(print, k -> new ArrayList<>(2)).add(link);
        }
        for (RecipeLink link : links) {
            Long print = prints.get(link);
            if (print == null) continue;
            List<RecipeLink> candidates = alike.get(print);
            if (candidates.size() < 2) continue;
            JsonCompare.CompareContext context = duplicationConfig.getCompareContext(link);
            boolean found = false;
            for (RecipeLink other : candidates) {
                if (other != link) found |= link.handleDuplicate(other, context);
            }
            if (found && link.getDuplicateLink() != null) duplicates.add(link.getDuplicateLink());
        }
        cir.setReturnValue(duplicates);
    }
}
