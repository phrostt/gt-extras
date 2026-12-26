package com.gtextras.gt.meteor;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeHandler;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;
import com.gtextras.gt.blood.OrbHolderHatchMachine;
import com.gtextras.gt.blood.OrbNetworks;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import wayoftime.bloodmagic.BloodMagic;
import wayoftime.bloodmagic.core.data.SoulNetwork;
import wayoftime.bloodmagic.core.data.SoulTicket;
import wayoftime.bloodmagic.entity.projectile.EntityMeteor;
import wayoftime.bloodmagic.recipe.RecipeMeteor;
import wayoftime.bloodmagic.ritual.Ritual;

import java.util.Collections;

/** Runs the meteor ritual for the platform: a catalyst from the input bus, paid for by the owner of the held orb. */
final class MeteorCall {

    private static final String KEY = "gtextras.meteor.call.";

    private MeteorCall() {}

    /** What starting the ritual by hand would cost; it is charged for every meteor. */
    private static int activation() {
        Ritual ritual = BloodMagic.RITUAL_MANAGER.getRitual("meteor");
        return ritual == null ? 250_000 : ritual.getActivationCost();
    }

    /** Calls a meteor, or returns what is missing. Null means one is on its way. */
    static Component attempt(MeteorPlatformMachine platform, ServerLevel level, BlockPos padTop, long energy, long needed) {
        ItemStack orb = null;
        for (IMultiPart part : platform.getParts()) {
            if (part.self() instanceof OrbHolderHatchMachine hatch && (orb == null || orb.isEmpty())) {
                orb = hatch.container().orb();
            }
        }
        if (orb == null) return Component.translatable(KEY + "no_hatch");
        if (orb.isEmpty()) return Component.translatable(KEY + "no_orb");
        SoulNetwork network = OrbNetworks.network(orb);
        if (network == null) return Component.translatable(KEY + "unbound");

        ItemStack catalyst = ItemStack.EMPTY;
        RecipeMeteor recipe = null;
        for (IRecipeHandler<?> handler : platform.getCapabilitiesFlat(IO.IN, ItemRecipeCapability.CAP)) {
            for (Object content : handler.getContents()) {
                if (!(content instanceof ItemStack stack) || stack.isEmpty()) continue;
                recipe = MeteorRecipes.find(level, stack);
                if (recipe == null) continue;
                catalyst = stack.copyWithCount(1);
                break;
            }
            if (recipe != null) break;
        }
        if (recipe == null) return Component.translatable(KEY + "no_catalyst");
        if (!platform.fits(level, MeteorRecipes.radius(recipe))) return Component.translatable(KEY + "too_high");

        int cost = (int) Math.min(Integer.MAX_VALUE, (long) recipe.getSyphon() + activation());
        if (network.getCurrentEssence() < cost) {
            return Component.translatable(KEY + "lp", String.format("%,d", network.getCurrentEssence()),
                    String.format("%,d", cost));
        }
        if (level.getHeight(Heightmap.Types.MOTION_BLOCKING, padTop.getX(), padTop.getZ()) > padTop.getY() + 1) {
            return Component.translatable(KEY + "sky");
        }
        if (energy < needed) return Component.translatable(KEY + "charging", energy * 100 / Math.max(1, needed));

        GTRecipe in = GTRecipeBuilder.ofRaw().inputItems(catalyst).buildRawRecipe();
        if (!RecipeHelper.handleRecipe(platform, in, IO.IN, in.inputs, Collections.emptyMap(), false, true).isSuccess() ||
                !RecipeHelper.handleRecipeIO(platform, in, IO.IN, Collections.emptyMap()).isSuccess()) {
            return Component.translatable(KEY + "no_catalyst");
        }
        network.syphon(new SoulTicket(cost));
        EntityMeteor meteor = new EntityMeteor(level, padTop.getX() + 0.5, level.getMaxBuildHeight() + 10, padTop.getZ() + 0.5);
        meteor.setDeltaMovement(new Vec3(0, -0.1, 0));
        meteor.setContainedStack(catalyst);
        level.addFreshEntity(meteor);
        return null;
    }
}
