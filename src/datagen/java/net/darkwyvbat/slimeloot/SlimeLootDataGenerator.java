package net.darkwyvbat.slimeloot;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.provider.SimpleFabricLootTableSubProvider;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.advancements.predicates.entity.CubeMobPredicate;
import net.minecraft.advancements.predicates.entity.EntityPredicate;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.EmptyTagLookupWrapper;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.minecraft.world.level.storage.loot.entries.TagEntry;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemDamageFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

import java.util.function.BiConsumer;

public class SlimeLootDataGenerator implements DataGeneratorEntrypoint {
    //TODO
    private static Holder<LootTable> fakeLootTable(HolderLookup.RegistryLookup<LootTable> registries, ResourceKey<LootTable> lootTable) {
        return Holder.Reference.createStandAlone(
                registries instanceof EmptyTagLookupWrapper<LootTable>(HolderLookup.RegistryLookup<LootTable> parent) ? parent : registries,
                lootTable
        );
    }

    @Override
    public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
        FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();
        pack.addProvider((output, registriesFuture) -> new SimpleFabricLootTableSubProvider(output, registriesFuture, LootContextParamSets.ENTITY) {
                    @Override
                    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
                        HolderGetter<Item> items = registriesFuture.join().lookupOrThrow(Registries.ITEM);
                        HolderLookup.RegistryLookup<LootTable> lootTables = registriesFuture.join().lookupOrThrow(Registries.LOOT_TABLE);

                        LootItemConditionalFunction.Builder<?> damage = SetItemDamageFunction.setDamage(ContextFloatProviders.between(0.05F, 0.1F));
                        //region generic
                        output.accept(
                                SlimeLoot.GENERIC_LOOT,
                                LootTable.lootTable()
                                        .withPool(
                                                LootPool.lootPool()
                                                        .add(LootItem.lootTableItem(Items.STICK).setWeight(20))
                                                        .add(LootItem.lootTableItem(Items.BONE).setWeight(20))
                                                        .add(LootItem.lootTableItem(Items.ROTTEN_FLESH).setWeight(20))
                                                        .add(LootItem.lootTableItem(Items.RABBIT_FOOT).setWeight(20))
                                                        .add(LootItem.lootTableItem(Items.ARROW).setWeight(20))
                                                        .add(LootItem.lootTableItem(Items.LEATHER).setWeight(15))
                                                        .add(LootItem.lootTableItem(Items.FEATHER).setWeight(15))
                                                        .add(LootItem.lootTableItem(Items.COBBLESTONE).setWeight(15))
                                                        .add(LootItem.lootTableItem(Items.DIRT).setWeight(15))
                                                        .add(LootItem.lootTableItem(Items.SAND).setWeight(15))
                                                        .add(LootItem.lootTableItem(Items.COAL).setWeight(15))
                                                        .add(TagEntry.expandTag(items.getOrThrow(ConventionalItemTags.WHEAT_SEEDS)).setWeight(15))
                                                        .add(TagEntry.expandTag(items.getOrThrow(ConventionalItemTags.CARROT_CROPS)).setWeight(15))
                                                        .add(TagEntry.expandTag(items.getOrThrow(ConventionalItemTags.POTATO_CROPS)).setWeight(15))
                                                        .add(TagEntry.expandTag(items.getOrThrow(ConventionalItemTags.BEETROOT_CROPS)).setWeight(15))
                                                        .add(TagEntry.expandTag(items.getOrThrow(ConventionalItemTags.COPPER_NUGGETS)).setWeight(15))
                                                        .add(TagEntry.expandTag(items.getOrThrow(ConventionalItemTags.IRON_NUGGETS)).setWeight(15))
                                                        .add(TagEntry.expandTag(items.getOrThrow(ConventionalItemTags.GOLD_NUGGETS)).setWeight(15))
                                                        .add(LootItem.lootTableItem(Items.SWEET_BERRIES).setWeight(10))
                                                        .add(LootItem.lootTableItem(Items.APPLE).setWeight(10))
                                                        .add(LootItem.lootTableItem(Items.DANDELION).setWeight(10))
                                                        .add(LootItem.lootTableItem(Items.OXEYE_DAISY).setWeight(10))
                                                        .add(TagEntry.expandTag(items.getOrThrow(ItemTags.EGGS)).setWeight(10))
                                                        .add(LootItem.lootTableItem(Items.HONEYCOMB).setWeight(10))
                                                        .add(LootItem.lootTableItem(Items.FLINT).setWeight(10))
                                                        .add(LootItem.lootTableItem(Items.GLOW_BERRIES).setWeight(5))
                                                        .add(LootItem.lootTableItem(Items.LILY_PAD).setWeight(5))
                                                        .add(LootItem.lootTableItem(Items.BROWN_MUSHROOM).setWeight(5))
                                                        .add(LootItem.lootTableItem(Items.LEATHER_BOOTS).setWeight(5).apply(damage))
                                                        .add(LootItem.lootTableItem(Items.STONE_SWORD).setWeight(5).apply(damage))
                                                        .add(LootItem.lootTableItem(Items.WOODEN_SWORD).setWeight(5).apply(damage))
                                                        .add(LootItem.lootTableItem(Items.WOODEN_SPEAR).setWeight(4).apply(damage))
                                                        .add(LootItem.lootTableItem(Items.STONE_SPEAR).setWeight(4).apply(damage))
                                                        .add(LootItem.lootTableItem(Items.COPPER_SPEAR).setWeight(4).apply(damage))
                                                        .add(LootItem.lootTableItem(Items.IRON_SPEAR).setWeight(4).apply(damage))
                                                        .add(LootItem.lootTableItem(Items.IRON_ORE).setWeight(5))
                                                        .add(LootItem.lootTableItem(Items.RAW_IRON).setWeight(5))
                                                        .add(LootItem.lootTableItem(Items.RAW_GOLD).setWeight(5))
                                                        .add(LootItem.lootTableItem(Items.NAME_TAG))
                                                        .add(TagEntry.expandTag(items.getOrThrow(ConventionalItemTags.EMERALD_GEMS)))
                                                        .add(TagEntry.expandTag(items.getOrThrow(ConventionalItemTags.DIAMOND_GEMS)))
                                                        .add(TagEntry.expandTag(items.getOrThrow(ConventionalItemTags.COPPER_INGOTS)))
                                                        .add(TagEntry.expandTag(items.getOrThrow(ConventionalItemTags.IRON_INGOTS)))
                                                        .add(TagEntry.expandTag(items.getOrThrow(ConventionalItemTags.GOLD_INGOTS)))
                                                        .add(TagEntry.expandTag(items.getOrThrow(ConventionalItemTags.RESIN_CLUMPS)))
                                                        .add(LootItem.lootTableItem(Items.SADDLE))
                                                        .add(LootItem.lootTableItem(Items.CAKE))
                                                        .add(LootItem.lootTableItem(Items.PUMPKIN))
                                                        .add(LootItem.lootTableItem(Items.IRON_HOE).apply(damage))

                                        )
                        );
                        //endregion
                        output.accept(
                                SlimeLoot.BIG_SLIME_LOOT,
                                LootTable.lootTable()
                                        .withPool(
                                                LootPool.lootPool()
                                                        .when(LootItemRandomChanceCondition.randomChance(0.2F))
                                                        .add(NestedLootTable.lootTableReference(fakeLootTable(lootTables, SlimeLoot.GENERIC_LOOT)))
                                                        .setRolls(ContextIntProviders.between(1, 2))
                                        )
                                        .withPool(
                                                LootPool.lootPool()
                                                        .add(NestedLootTable.inlineLootTable(
                                                                LootTable.lootTable()
                                                                        .withPool(LootPool.lootPool().add(LootItem.lootTableItem(Items.FISHING_ROD).apply(damage)))
                                                                        .withPool(LootPool.lootPool().add(LootItem.lootTableItem(Items.LEATHER_BOOTS).apply(damage)))
                                                                        .withPool(LootPool.lootPool()
                                                                                .add(TagEntry.expandTag(items.getOrThrow(ItemTags.FISHES)))
                                                                                .setRolls(ContextIntProviders.between(0, 3)))
                                                                        .withPool(LootPool.lootPool()
                                                                                .add(TagEntry.expandTag(items.getOrThrow(ItemTags.BOATS)))
                                                                                .when(LootItemRandomChanceCondition.randomChance(0.3F)))
                                                                        .build()
                                                        ))
                                                        .add(NestedLootTable.inlineLootTable(
                                                                LootTable.lootTable()
                                                                        .withPool(LootPool.lootPool().add(LootItem.lootTableItem(Items.IRON_HELMET).apply(damage)))
                                                                        .withPool(LootPool.lootPool().add(LootItem.lootTableItem(Items.IRON_CHESTPLATE).apply(damage)))
                                                                        .withPool(LootPool.lootPool().add(LootItem.lootTableItem(Items.IRON_LEGGINGS).apply(damage)))
                                                                        .withPool(LootPool.lootPool().add(LootItem.lootTableItem(Items.IRON_BOOTS).apply(damage)))
                                                                        .withPool(LootPool.lootPool().add(LootItem.lootTableItem(Items.IRON_SWORD).apply(damage)))
                                                                        .withPool(LootPool.lootPool()
                                                                                .add(LootItem.lootTableItem(Items.ARROW))
                                                                                .setRolls(ContextIntProviders.between(0, 4)))
                                                                        .withPool(LootPool.lootPool().add(LootItem.lootTableItem(Items.BONE)))
                                                                        .build()
                                                        ))
                                                        .add(NestedLootTable.inlineLootTable(
                                                                LootTable.lootTable()
                                                                        .withPool(LootPool.lootPool().add(LootItem.lootTableItem(Items.BOW).apply(damage)))
                                                                        .withPool(LootPool.lootPool().setRolls(ContextIntProviders.between(3, 6)).add(LootItem.lootTableItem(Items.ARROW)))
                                                                        .withPool(LootPool.lootPool().setRolls(ContextIntProviders.between(1, 3)).add(LootItem.lootTableItem(Items.BONE)))
                                                                        .withPool(LootPool.lootPool()
                                                                                .add(LootItem.lootTableItem(Items.LEATHER_HELMET).apply(damage))
                                                                                .when(LootItemRandomChanceCondition.randomChance(0.4F)))
                                                                        .build()
                                                        ))
                                                        .add(NestedLootTable.inlineLootTable(
                                                                LootTable.lootTable()
                                                                        .withPool(LootPool.lootPool().add(LootItem.lootTableItem(Items.IRON_PICKAXE).apply(damage)))
                                                                        .withPool(LootPool.lootPool()
                                                                                .add(LootItem.lootTableItem(Items.TORCH))
                                                                                .setRolls(ContextIntProviders.between(0, 3)))
                                                                        .withPool(LootPool.lootPool()
                                                                                .add(LootItem.lootTableItem(Items.COAL))
                                                                                .setRolls(ContextIntProviders.between(0, 3)))
                                                                        .withPool(LootPool.lootPool()
                                                                                .add(LootItem.lootTableItem(Items.IRON_INGOT))
                                                                                .setRolls(ContextIntProviders.between(0, 2)))
                                                                        .withPool(LootPool.lootPool()
                                                                                .add(LootItem.lootTableItem(Items.RAW_IRON))
                                                                                .setRolls(ContextIntProviders.between(1, 3)))
                                                                        .withPool(LootPool.lootPool()
                                                                                .add(LootItem.lootTableItem(Items.BREAD))
                                                                                .when(LootItemRandomChanceCondition.randomChance(0.5F)))
                                                                        .build()
                                                        ))
                                                        .add(NestedLootTable.inlineLootTable(
                                                                LootTable.lootTable()
                                                                        .withPool(LootPool.lootPool().add(LootItem.lootTableItem(Items.LEAD)))
                                                                        .withPool(LootPool.lootPool()
                                                                                .add(LootItem.lootTableItem(Items.LEATHER))
                                                                                .setRolls(ContextIntProviders.between(0, 1)))
                                                                        .withPool(LootPool.lootPool()
                                                                                .add(LootItem.lootTableItem(Items.MELON_SLICE))
                                                                                .setRolls(ContextIntProviders.between(1, 3)))
                                                                        .withPool(LootPool.lootPool()
                                                                                .add(LootItem.lootTableItem(Items.MELON_SEEDS))
                                                                                .setRolls(ContextIntProviders.between(1, 2)))
                                                                        .withPool(LootPool.lootPool()
                                                                                .add(LootItem.lootTableItem(Items.MELON))
                                                                                .when(LootItemRandomChanceCondition.randomChance(0.3F)))
                                                                        .withPool(LootPool.lootPool().add(LootItem.lootTableItem(Items.GLASS_BOTTLE)))
                                                                        .withPool(LootPool.lootPool()
                                                                                .add(TagEntry.expandTag(items.getOrThrow(ItemTags.WOOL_CARPETS)))
                                                                                .setRolls(ContextIntProviders.between(0, 1)))
                                                                        .withPool(LootPool.lootPool()
                                                                                .add(TagEntry.expandTag(items.getOrThrow(ConventionalItemTags.EMERALD_GEMS)))
                                                                                .setRolls(ContextIntProviders.between(0, 1)))
                                                                        .build()
                                                        ))
                                                        .add(NestedLootTable.inlineLootTable(
                                                                LootTable.lootTable()
                                                                        .withPool(LootPool.lootPool()
                                                                                .add(LootItem.lootTableItem(Items.BREAD))
                                                                                .setRolls(ContextIntProviders.between(1, 3)))
                                                                        .withPool(LootPool.lootPool().add(LootItem.lootTableItem(Items.LEATHER_BOOTS).apply(damage)))
                                                                        .withPool(LootPool.lootPool().add(LootItem.lootTableItem(Items.LEATHER_LEGGINGS).apply(damage)))
                                                                        .withPool(LootPool.lootPool()
                                                                                .add(TagEntry.expandTag(items.getOrThrow(ConventionalItemTags.EMERALD_GEMS)))
                                                                                .setRolls(ContextIntProviders.between(0, 3)))
                                                                        .build()
                                                        ))
                                                        .add(NestedLootTable.inlineLootTable(
                                                                LootTable.lootTable()
                                                                        .withPool(LootPool.lootPool().add(LootItem.lootTableItem(Items.COMPASS)))
                                                                        .withPool(LootPool.lootPool().add(LootItem.lootTableItem(Items.LEATHER_BOOTS).apply(damage)))
                                                                        .withPool(LootPool.lootPool().add(LootItem.lootTableItem(Items.PAPER)))
                                                                        .withPool(LootPool.lootPool()
                                                                                .add(LootItem.lootTableItem(Items.MAP).when(LootItemRandomChanceCondition.randomChance(0.2F))))
                                                                        .build()
                                                        ))
                                                        .add(NestedLootTable.inlineLootTable(
                                                                LootTable.lootTable()
                                                                        .withPool(LootPool.lootPool().add(LootItem.lootTableItem(Items.SADDLE)))
                                                                        .withPool(LootPool.lootPool().add(LootItem.lootTableItem(Items.IRON_HORSE_ARMOR)))
                                                                        .withPool(LootPool.lootPool().add(LootItem.lootTableItem(Items.IRON_SPEAR).apply(damage)))
                                                                        .build()
                                                        ))
                                        )
                        );
                        output.accept(
                                SlimeLoot.MEDIUM_SLIME_LOOT,
                                LootTable.lootTable().withPool(LootPool.lootPool().add(NestedLootTable.lootTableReference(fakeLootTable(lootTables, SlimeLoot.GENERIC_LOOT))))
                        );
                        output.accept(
                                SlimeLoot.SMALL_SLIME_LOOT,
                                LootTable.lootTable()
                                        .withPool(
                                                LootPool.lootPool()
                                                        .add(LootItem.lootTableItem(Items.STICK).setWeight(8))
                                                        .add(TagEntry.expandTag(items.getOrThrow(ConventionalItemTags.WHEAT_SEEDS)).setWeight(5))
                                                        .add(TagEntry.expandTag(items.getOrThrow(ConventionalItemTags.CARROT_CROPS)).setWeight(5))
                                                        .add(TagEntry.expandTag(items.getOrThrow(ConventionalItemTags.POTATO_CROPS)).setWeight(5))
                                                        .add(TagEntry.expandTag(items.getOrThrow(ConventionalItemTags.BEETROOT_CROPS)).setWeight(5))
                                                        .add(TagEntry.expandTag(items.getOrThrow(ConventionalItemTags.COPPER_NUGGETS)).setWeight(5))
                                                        .add(LootItem.lootTableItem(Items.SWEET_BERRIES).setWeight(4))
                                                        .add(TagEntry.expandTag(items.getOrThrow(ConventionalItemTags.IRON_NUGGETS)).setWeight(4))
                                                        .add(TagEntry.expandTag(items.getOrThrow(ConventionalItemTags.GOLD_NUGGETS)).setWeight(3))
                                                        .add(LootItem.lootTableItem(Items.FLINT).setWeight(3))
                                        )
                        );
                        output.accept(
                                SlimeLoot.SLIME_LOOT,
                                LootTable.lootTable()
                                        .withPool(
                                                LootPool.lootPool()
                                                        .when(LootItemRandomChanceCondition.randomChance(0.1F))
                                                        .when(LootItemEntityPropertyCondition.hasProperties(
                                                                LootContext.EntityTarget.THIS,
                                                                EntityPredicate.Builder.entity().cubeMob(CubeMobPredicate.sized(MinMaxBounds.Ints.atMost(1)))
                                                        ))
                                                        .setRolls(ContextIntProviders.between(1, 2))
                                                        .add(NestedLootTable.lootTableReference(fakeLootTable(lootTables, SlimeLoot.SMALL_SLIME_LOOT)))
                                        )
                                        .withPool(
                                                LootPool.lootPool()
                                                        .when(LootItemRandomChanceCondition.randomChance(0.2F))
                                                        .when(LootItemEntityPropertyCondition.hasProperties(
                                                                LootContext.EntityTarget.THIS,
                                                                EntityPredicate.Builder.entity().cubeMob(CubeMobPredicate.sized(MinMaxBounds.Ints.between(2, 3)))
                                                        ))
                                                        .setRolls(ContextIntProviders.between(1, 3))
                                                        .add(NestedLootTable.lootTableReference(fakeLootTable(lootTables, SlimeLoot.GENERIC_LOOT)))
                                        )
                                        .withPool(
                                                LootPool.lootPool()
                                                        .when(LootItemRandomChanceCondition.randomChance(0.3F))
                                                        .when(LootItemEntityPropertyCondition.hasProperties(
                                                                LootContext.EntityTarget.THIS,
                                                                EntityPredicate.Builder.entity().cubeMob(CubeMobPredicate.sized(MinMaxBounds.Ints.atLeast(4)))
                                                        ))
                                                        .add(NestedLootTable.inlineLootTable(LootTable.lootTable()
                                                                        .withPool(LootPool.lootPool()
                                                                                .setRolls(ContextIntProviders.between(1, 5))
                                                                                .add(NestedLootTable.lootTableReference(fakeLootTable(lootTables, SlimeLoot.GENERIC_LOOT)))).build())
                                                                .setWeight(4))
                                                        .add(NestedLootTable.lootTableReference(fakeLootTable(lootTables, SlimeLoot.BIG_SLIME_LOOT)).setWeight(1))
                                        )
                        );
                    }
                }
        );
    }
}