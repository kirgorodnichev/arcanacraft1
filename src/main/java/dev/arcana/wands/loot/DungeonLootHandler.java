package dev.arcana.wands.loot;

import dev.arcana.wands.ArcanaWands;
import dev.arcana.wands.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Adds Arcana items to selected vanilla structure chests without replacing their loot tables. */
@Mod.EventBusSubscriber(modid = ArcanaWands.MODID)
public final class DungeonLootHandler {
    private DungeonLootHandler() {}

    @SubscribeEvent
    public static void onLootTableLoad(LootTableLoadEvent event) {
        ResourceLocation id = event.getName();
        String path = id.getPath();
        if (!id.getNamespace().equals("minecraft")) return;

        boolean dungeon = path.equals("chests/simple_dungeon")
            || path.equals("chests/abandoned_mineshaft")
            || path.equals("chests/stronghold_corridor")
            || path.equals("chests/stronghold_library")
            || path.equals("chests/woodland_mansion")
            || path.equals("chests/ancient_city")
            || path.equals("chests/bastion_treasure")
            || path.equals("chests/buried_treasure");

        if (!dungeon) return;

        float dustChance = path.equals("chests/simple_dungeon") ? 0.22F : 0.14F;
        float scrollChance = path.equals("chests/stronghold_library") ? 0.20F : 0.08F;

        event.getTable().addPool(LootPool.lootPool().name("arcana_magic_dust")
            .setRolls(ConstantValue.exactly(1))
            .when(LootItemRandomChanceCondition.randomChance(dustChance))
            .add(LootItem.lootTableItem(ModItems.MAGIC_DUST.get())
                .setWeight(1).setQuality(0))
            .build());

        event.getTable().addPool(LootPool.lootPool().name("arcana_spell_scroll")
            .setRolls(ConstantValue.exactly(1))
            .when(LootItemRandomChanceCondition.randomChance(scrollChance))
            .add(LootItem.lootTableItem(ModItems.SPELL_SCROLL.get())
                .setWeight(1).setQuality(0))
            .build());
    }
}
