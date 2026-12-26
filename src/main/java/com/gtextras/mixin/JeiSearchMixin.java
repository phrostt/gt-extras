package com.gtextras.mixin;

import com.gtextras.load.SearchIndexJobs;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * JEI writes its search indexes (names, tooltips, tags, mods and so on) one after another. None needs another one, so
 * each is written on its own thread while the texts of the next are collected. JEI still waits for all of them.
 */
@Pseudo
@Mixin(targets = "mezz.jei.gui.search.ElementSearch", remap = false)
public class JeiSearchMixin {
    @Inject(method = "createSearchable", at = @At("HEAD"), require = 0)
    private static void gtextras$begin(CallbackInfoReturnable<Object> cir) {
        SearchIndexJobs.collecting(true);
    }

    @Inject(method = "createSearchable", at = @At("RETURN"), require = 0)
    private static void gtextras$end(CallbackInfoReturnable<Object> cir) {
        SearchIndexJobs.collecting(false);
    }

    @Inject(method = {"<init>", "rebuildSearchIndexes"}, at = @At("RETURN"), require = 0)
    private void gtextras$waitForAll(CallbackInfo ci) {
        SearchIndexJobs.await();
    }
}
