package com.gtextras;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.village.VillagerTradesEvent;
import net.minecraftforge.event.village.WandererTradesEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

public final class TradeFilter {

    /** What a new config file blocks. Entries of mods that are not installed match nothing. */
    private static final List<String> BLOCKED = List.of(
            "#productivebees:advanced_beehives",
            "#productivebees:expansion_boxes",
            "productivebees:honey_treat",
            "#pneumaticcraft:basic_drones",
            "pneumaticcraft:printed_circuit_board",
            "forestry:frame_proven",
            "minecraft:ender_eye");
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> ITEMS;
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> PROFESSIONS;
    private static final ForgeConfigSpec.BooleanValue WANDERER;
    /** Raise this when {@link #BLOCKED} grows, so files that already exist get the new entries once. */
    private static final int LIST = 1;
    private static final ForgeConfigSpec.IntValue UPDATED;
    public static final ForgeConfigSpec SPEC;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.comment("Items that villager and wandering trader trades must not involve. A trade is dropped when the item it sells or either item it asks for matches an entry.",
                "Each entry is an item id (modid:name) or an item tag written with a leading # (#minecraft:beds). Applies to trades generated after the change; villagers that already rolled their trades keep them.");
        ITEMS = builder.defineListAllowEmpty("ignoreItems", BLOCKED, o -> o instanceof String);
        builder.comment("Villager professions that get no trades at all, as profession ids (minecraft:librarian, productivebees:beekeeper).");
        PROFESSIONS = builder.defineListAllowEmpty("ignoreProfessions", List.of(), o -> o instanceof String);
        builder.comment("Also apply ignoreItems to the wandering trader.");
        WANDERER = builder.define("applyToWanderingTrader", true);
        builder.comment("Which version of the mod's own list this file has. New entries are added to ignoreItems once, and ones you take out after that stay out. Set it to 0 to get the whole list again.");
        UPDATED = builder.defineInRange("listVersion", 0, 0, Integer.MAX_VALUE);
        SPEC = builder.build();
    }

    private TradeFilter() {}

    public static void register() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener((ModConfigEvent.Loading event) -> {
            if (event.getConfig().getSpec() == SPEC) update();
        });
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, SPEC, "gtextras-trades.toml");
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, TradeFilter::onVillagerTrades);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, TradeFilter::onWandererTrades);
    }

    /** Adds the entries a file from an older version does not have yet, and keeps the ones it has. */
    static void update() {
        if (UPDATED.get() >= LIST) return;
        List<String> entries = new ArrayList<>(ITEMS.get());
        for (String entry : BLOCKED) if (!entries.contains(entry)) entries.add(entry);
        ITEMS.set(entries);
        UPDATED.set(LIST);
        SPEC.save();
    }

    private static List<String> read(ForgeConfigSpec.ConfigValue<List<? extends String>> value) {
        try {
            return new ArrayList<>(value.get());
        } catch (IllegalStateException e) {
            return List.of();
        }
    }

    private static boolean matches(ItemStack stack, List<String> entries) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        Item item = stack.getItem();
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
        for (String raw : entries) {
            String entry = raw.trim();
            if (entry.isEmpty()) {
                continue;
            }
            if (entry.startsWith("#")) {
                ResourceLocation tag = ResourceLocation.tryParse(entry.substring(1));
                if (tag != null && stack.is(TagKey.create(net.minecraft.core.registries.Registries.ITEM, tag))) {
                    return true;
                }
            } else if (id != null && id.toString().equals(entry)) {
                return true;
            }
        }
        return false;
    }

    private static boolean blocked(MerchantOffer offer, List<String> entries) {
        return matches(offer.getResult(), entries) || matches(offer.getBaseCostA(), entries)
                || matches(offer.getCostB(), entries);
    }

    private static VillagerTrades.ItemListing wrap(VillagerTrades.ItemListing listing) {
        return (trader, random) -> {
            MerchantOffer offer = listing.getOffer(trader, random);
            if (offer == null) {
                return null;
            }
            List<String> entries = read(ITEMS);
            return !entries.isEmpty() && blocked(offer, entries) ? null : offer;
        };
    }

    private static void wrapAll(it.unimi.dsi.fastutil.ints.Int2ObjectMap<List<VillagerTrades.ItemListing>> trades) {
        for (List<VillagerTrades.ItemListing> listings : trades.values()) {
            listings.replaceAll(TradeFilter::wrap);
        }
    }

    private static void onVillagerTrades(VillagerTradesEvent event) {
        VillagerProfession profession = event.getType();
        ResourceLocation id = ForgeRegistries.VILLAGER_PROFESSIONS.getKey(profession);
        if (id != null && read(PROFESSIONS).contains(id.toString())) {
            for (List<VillagerTrades.ItemListing> listings : event.getTrades().values()) {
                listings.clear();
            }
            return;
        }
        wrapAll(event.getTrades());
    }

    private static void onWandererTrades(WandererTradesEvent event) {
        if (!WANDERER.get()) {
            return;
        }
        event.getGenericTrades().replaceAll(TradeFilter::wrap);
        event.getRareTrades().replaceAll(TradeFilter::wrap);
    }
}
