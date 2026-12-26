package com.gtextras;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * JEI closes the game when a recipe on the page shows an item that is not in the item registry. Such items are treated
 * as empty, and the log names the recipes they come from. Items also go missing for a moment while a world closes.
 */
public final class UnregisteredItems {
    private static final Set<Item> REPORTED = ConcurrentHashMap.newKeySet();

    private UnregisteredItems() {
    }

    public static boolean is(ItemStack stack) {
        Item item = stack.getItem();
        if (ForgeRegistries.ITEMS.containsValue(item)) return false;
        if (!closingWorld() && REPORTED.add(item)) report(item);
        return true;
    }

    /** Forge rebuilds the registries when a singleplayer world closes, and items are missing from them meanwhile. */
    private static boolean closingWorld() {
        IntegratedServer server = Minecraft.getInstance().getSingleplayerServer();
        return server != null && !server.isRunning();
    }

    private static void report(Item item) {
        GTExtras.LOGGER.warn("[{}] JEI was given an item that is not registered: {} ({})", GTExtras.MOD_ID, item.getClass().getName(), item.getDescriptionId());
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        for (Recipe<?> recipe : level.getRecipeManager().getRecipes()) {
            try {
                if (uses(recipe, item, level)) GTExtras.LOGGER.warn("[{}]   used by recipe {} ({})", GTExtras.MOD_ID, recipe.getId(), recipe.getClass().getName());
            } catch (RuntimeException e) {
                GTExtras.LOGGER.debug("[{}] could not look into {}", GTExtras.MOD_ID, recipe.getId(), e);
            }
        }
    }

    private static boolean uses(Recipe<?> recipe, Item item, ClientLevel level) {
        ItemStack result = recipe.getResultItem(level.registryAccess());
        if (result != null && result.getItem() == item) return true;
        for (Ingredient ingredient : recipe.getIngredients()) {
            for (ItemStack stack : ingredient.getItems()) {
                if (stack.getItem() == item) return true;
            }
        }
        return false;
    }
}
