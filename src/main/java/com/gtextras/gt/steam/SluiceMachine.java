package com.gtextras.gt.steam;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableFluidTank;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.ingredient.FluidIngredient;

import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;

import java.util.List;

/** Washes with the water in its own basin, which never runs out, so it needs no fluid hatch. */
public class SluiceMachine extends SteamMultiMachine {

    private final Basin basin;

    public SluiceMachine(IMachineBlockEntity holder) {
        super(holder);
        basin = new Basin(this);
    }

    private static final class Basin extends NotifiableFluidTank {

        private static final int WATER = 64000;

        private Basin(SluiceMachine machine) {
            super(machine, 1, WATER, IO.IN, IO.NONE);
            storages[0].setFluid(new FluidStack(Fluids.WATER, WATER));
        }

        @Override
        public List<FluidIngredient> handleRecipeInner(IO io, GTRecipe recipe, List<FluidIngredient> left, boolean simulate) {
            if (storages[0].getFluidAmount() < WATER) storages[0].setFluid(new FluidStack(Fluids.WATER, WATER));
            return super.handleRecipeInner(io, recipe, left, true);
        }
    }
}
