package dev.arcana.wands.registry;

import dev.arcana.wands.ArcanaWands;
import dev.arcana.wands.item.MagicWandItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
        DeferredRegister.create(ForgeRegistries.ITEMS, ArcanaWands.MODID);

    public static final RegistryObject<Item> MAGIC_DUST = ITEMS.register("magic_dust",
        () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> SPELL_SCROLL = ITEMS.register("spell_scroll",
        () -> new Item(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> WAND = ITEMS.register("wand",
        () -> new MagicWandItem(new Item.Properties().stacksTo(1).durability(480)));
    public static final RegistryObject<Item> ENHANCED_WAND = ITEMS.register("enhanced_wand",
        () -> new MagicWandItem(new Item.Properties().stacksTo(1).durability(900)));
    public static final RegistryObject<Item> ANCIENT_WAND = ITEMS.register("ancient_wand",
        () -> new MagicWandItem(new Item.Properties().stacksTo(1).durability(1600)));
    public static final RegistryObject<Item> ELDER_WAND = ITEMS.register("elder_wand",
        () -> new MagicWandItem(new Item.Properties().stacksTo(1)));
}
