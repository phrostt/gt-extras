package com.gtextras.mixin;

import com.gtextras.load.SearchIndexJobs;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "mezz.jei.common.search.LuceneSearchStorageBuilder", remap = false)
public class JeiLuceneBuilderMixin {
    @Redirect(method = "build", at = @At(value = "INVOKE", target = "Lmezz/jei/common/search/LuceneSearchStorage;refresh()V"), require = 0)
    private void gtextras$writeAside(@Coerce Object storage) {
        SearchIndexJobs.write((SearchIndexJobs.Index) storage);
    }
}
