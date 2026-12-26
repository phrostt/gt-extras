package com.gtextras.gt.basin;

import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;

/** Runs on what lies in the basins. Nothing is used up, so there is no recipe to look for. */
final class BasinLogic extends RecipeLogic {

    private final BasinGeneratorMachine basins;

    BasinLogic(BasinGeneratorMachine machine) {
        super(machine);
        this.basins = machine;
    }

    @Override
    public void findAndHandleRecipe() {
        lastFailedMatches = null;
        lastRecipe = null;
        lastOriginRecipe = null;
        recipeDirty = false;
        GTRecipe next = basins.nextRecipe();
        if (next != null) setupRecipe(next);
    }

    @Override
    public void onRecipeFinish() {
        machine.afterWorking();
        GTRecipe next = suspendAfterFinish ? null : basins.nextRecipe();
        if (next != null) {
            setupRecipe(next);
            return;
        }
        setStatus(suspendAfterFinish ? Status.SUSPEND : Status.IDLE);
        suspendAfterFinish = false;
        lastRecipe = null;
        progress = 0;
        duration = 0;
        isActive = false;
    }
}
