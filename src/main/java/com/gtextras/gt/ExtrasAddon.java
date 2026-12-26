package com.gtextras.gt;

import com.gregtechceu.gtceu.api.addon.GTAddon;
import com.gregtechceu.gtceu.api.addon.IGTAddon;
import com.gregtechceu.gtceu.api.addon.events.KJSRecipeKeyEvent;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.integration.kjs.recipe.components.ContentJS;

import com.gtextras.GTExtras;
import com.gtextras.gt.energy.ForgeEnergyCapability;

import com.mojang.datafixers.util.Pair;

import dev.latvian.mods.kubejs.recipe.component.NumberComponent;
import dev.latvian.mods.kubejs.recipe.component.StringComponent;

@GTAddon
public class ExtrasAddon implements IGTAddon {

    @Override
    public GTRegistrate getRegistrate() {
        return GTExtrasGT.REGISTRATE;
    }

    @Override
    public void initializeAddon() {}

    @Override
    public String addonModId() {
        return GTExtras.MOD_ID;
    }

    @Override
    public void addRecipes(java.util.function.Consumer<net.minecraft.data.recipes.FinishedRecipe> provider) {
        if (net.minecraftforge.fml.ModList.get().isLoaded("bloodmagic")) {
            com.gtextras.gt.meteor.MeteorCrafting.add(provider);
        }
    }

    @Override
    public void registerRecipeCapabilities() {
        GTRegistries.RECIPE_CAPABILITIES.register(ExtrasCapabilities.MANA.name, ExtrasCapabilities.MANA);
        GTRegistries.RECIPE_CAPABILITIES.register(ExtrasCapabilities.SOURCE.name, ExtrasCapabilities.SOURCE);
        GTRegistries.RECIPE_CAPABILITIES.register(ExtrasCapabilities.BLOOD.name, ExtrasCapabilities.BLOOD);
        for (AmountRecipeCapability will : ExtrasCapabilities.WILL) {
            GTRegistries.RECIPE_CAPABILITIES.register(will.name, will);
        }
        GTRegistries.RECIPE_CAPABILITIES.register(ForgeEnergyCapability.CAP.name, ForgeEnergyCapability.CAP);
        GTRegistries.RECIPE_CAPABILITIES.register(com.gtextras.gt.bridge.BridgeCapability.CAP.name,
                com.gtextras.gt.bridge.BridgeCapability.CAP);
    }

    @Override
    public void registerRecipeKeys(KJSRecipeKeyEvent event) {
        register(event, ExtrasCapabilities.MANA);
        register(event, ExtrasCapabilities.SOURCE);
        register(event, ExtrasCapabilities.BLOOD);
        for (AmountRecipeCapability will : ExtrasCapabilities.WILL) {
            register(event, will);
        }
        event.registerKey(ForgeEnergyCapability.CAP, Pair.<ContentJS<?>, ContentJS<?>>of(
                new ContentJS<>(NumberComponent.LONG, ForgeEnergyCapability.CAP, false), new ContentJS<>(NumberComponent.LONG, ForgeEnergyCapability.CAP, true)));
        ContentJS<String> bridgeIn = new ContentJS<>(StringComponent.ANY, com.gtextras.gt.bridge.BridgeCapability.CAP, false);
        ContentJS<String> bridgeOut = new ContentJS<>(StringComponent.ANY, com.gtextras.gt.bridge.BridgeCapability.CAP, true);
        event.registerKey(com.gtextras.gt.bridge.BridgeCapability.CAP,
                Pair.<ContentJS<?>, ContentJS<?>>of(bridgeIn, bridgeOut));
    }

    private static void register(KJSRecipeKeyEvent event, AmountRecipeCapability capability) {
        ContentJS<Integer> in = new ContentJS<>(NumberComponent.INT, capability, false);
        ContentJS<Integer> out = new ContentJS<>(NumberComponent.INT, capability, true);
        event.registerKey(capability, Pair.<ContentJS<?>, ContentJS<?>>of(in, out));
    }
}
