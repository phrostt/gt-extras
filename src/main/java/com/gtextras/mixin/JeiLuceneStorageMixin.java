package com.gtextras.mixin;

import com.gtextras.load.SearchIndexJobs;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = "mezz.jei.common.search.LuceneSearchStorage", remap = false)
public abstract class JeiLuceneStorageMixin implements SearchIndexJobs.Index {
    @Shadow
    abstract void refresh();

    @Override
    public void gtextras$write() {
        refresh();
    }
}
