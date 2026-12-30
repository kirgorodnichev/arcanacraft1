package dev.arcana.wands;

import dev.arcana.wands.registry.ModItems;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(ArcanaWands.MODID)
public class ArcanaWands {
    public static final String MODID = "arcana_wands";
    public ArcanaWands() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.ITEMS.register(bus);
    }
}
