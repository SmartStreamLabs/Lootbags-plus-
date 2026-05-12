package lootbags.fabric;

import lootbags.LootBundleItem;
import lootbags.Lootbags;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class LootbagsFabric implements ModInitializer {
    public static final Item LOOT_BUNDLE = registerItem("loot_bundle");
    public static final ResourceKey<CreativeModeTab> LOOTBAGS_TAB = ResourceKey.create(Registries.CREATIVE_MODE_TAB, Lootbags.id("lootbags"));

    @Override
    public void onInitialize() {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, LOOTBAGS_TAB, CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
                .title(Component.translatable("item_group.lootbags.lootbags"))
                .icon(() -> new ItemStack(LOOT_BUNDLE))
                .displayItems((parameters, output) -> output.accept(LOOT_BUNDLE))
                .build());

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            if (entity.level() instanceof ServerLevel level && level.getRandom().nextDouble() < Lootbags.MOB_DROP_CHANCE) {
                ItemEntity drop = new ItemEntity(level, entity.getX(), entity.getY(), entity.getZ(), new ItemStack(LOOT_BUNDLE));
                drop.setPickUpDelay(10);
                level.addFreshEntity(drop);
            }
        });
    }

    private static Item registerItem(String name) {
        ResourceLocation id = Lootbags.id(name);
        return Registry.register(BuiltInRegistries.ITEM, id, new LootBundleItem(new Item.Properties()));
    }
}
