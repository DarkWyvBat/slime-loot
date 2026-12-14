package net.darkwyvbat.slimeloot.mixin;

import net.darkwyvbat.slimeloot.SlimeItemsHolder;
import net.darkwyvbat.slimeloot.SlimeLoot;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(Slime.class)
public abstract class SlimeMixin extends AbstractCubeMob implements SlimeItemsHolder {
    @Unique
    private static final EntityDataAccessor<List<ItemStack>> DATA_ITEMS = SynchedEntityData.defineId(Slime.class, SlimeLoot.SLIME_ITEMS_LIST);

    protected SlimeMixin(EntityType<? extends AbstractCubeMob> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_ITEMS, List.of());
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        List<ItemStack> items = slimeloot_getItems();
        if (items != null && !items.isEmpty())
            output.store("slime_items", ItemStack.CODEC.listOf(), items);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        input.read("slime_items", ItemStack.CODEC.listOf()).ifPresent(l -> slimeloot_setItems(new ArrayList<>(l)));
    }

    @Override
    public void slimeloot_setItems(List<ItemStack> items) {
        entityData.set(DATA_ITEMS, items);
    }

    @Override
    public void slimeloot_addItem(ItemStack itemStack) {
        List<ItemStack> items = new ArrayList<>(slimeloot_getItems());
        items.add(itemStack);
        slimeloot_setItems(items);
    }

    @Override
    public List<ItemStack> slimeloot_getItems() {
        return entityData.get(DATA_ITEMS);
    }

    @Inject(method = "finalizeSpawn", at = @At("TAIL"))
    private void slimeloot_finalizeSpawn(
            ServerLevelAccessor level,
            DifficultyInstance difficulty,
            EntitySpawnReason spawnReason,
            SpawnGroupData groupData,
            CallbackInfoReturnable<SpawnGroupData> cir
    ) {
        slimeloot_setItems(level.getServer().reloadableRegistries().getLootTable(SlimeLoot.SLIME_LOOT).getRandomItems(
                new LootParams.Builder((ServerLevel) level)
                        .withParameter(LootContextParams.THIS_ENTITY, this)
                        .withParameter(LootContextParams.ORIGIN, position())
                        .create(LootContextParamSets.CHEST))
        );
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean killedByPlayer) {
        super.dropCustomDeathLoot(level, source, killedByPlayer);
        List<ItemStack> savedItems = new ArrayList<>();
        for (ItemStack itemStack : slimeloot_getItems()) {
            if (!itemStack.isEmpty()) {
                int size = getSize();
                if (getRandom().nextFloat() < (size < 2 ? 1.0F : 0.4F / size))
                    spawnAtLocation(level, itemStack);
                else
                    savedItems.add(itemStack);
            }
        }
        slimeloot_setItems(savedItems);
    }

    @Override
    public @Nullable <T extends Mob> T convertTo(
            EntityType<T> entityType,
            ConversionParams params,
            EntitySpawnReason spawnReason,
            ConversionParams.AfterConversion<T> afterConversion
    ) {
        T child = super.convertTo(entityType, params, spawnReason, afterConversion);
        if (child instanceof SlimeItemsHolder itemsHolder) {
            List<ItemStack> savedItems = new ArrayList<>();
            for (ItemStack itemStack : slimeloot_getItems())
                if (!itemStack.isEmpty()) {
                    if (getRandom().nextFloat() < 0.5F)
                        itemsHolder.slimeloot_addItem(itemStack);
                    else
                        savedItems.add(itemStack);
                }
            slimeloot_setItems(savedItems);
        }
        return child;
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        if (level() instanceof ServerLevel serverLevel && reason == RemovalReason.KILLED) {
            for (ItemStack itemStack : slimeloot_getItems())
                if (!itemStack.isEmpty()) spawnAtLocation(serverLevel, itemStack);
            slimeloot_setItems(List.of());
        }
    }
}