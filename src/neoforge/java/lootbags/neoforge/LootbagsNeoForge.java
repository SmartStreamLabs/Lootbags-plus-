package lootbags.neoforge;

import lootbags.LootBundleItem;
import lootbags.Lootbags;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(Lootbags.MOD_ID)
public class LootbagsNeoForge {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Lootbags.MOD_ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Lootbags.MOD_ID);

    public static final DeferredItem<LootBundleItem> LOOT_BUNDLE = ITEMS.register("loot_bundle",
            location -> new LootBundleItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, location))));
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> LOOTBAGS_TAB = TABS.register("lootbags", () -> CreativeModeTab.builder()
            .title(Component.translatable("item_group.lootbags.lootbags"))
            .icon(() -> new ItemStack(LOOT_BUNDLE.get()))
            .displayItems((parameters, output) -> output.accept(LOOT_BUNDLE.get()))
            .build());

    public LootbagsNeoForge(IEventBus modBus) {
        ITEMS.register(modBus);
        TABS.register(modBus);
        NeoForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onLivingDrops(LivingDropsEvent event) {
        if (event.getEntity().level().getRandom().nextDouble() >= Lootbags.MOB_DROP_CHANCE) {
            return;
        }

        ItemEntity drop = new ItemEntity(event.getEntity().level(), event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(), new ItemStack(LOOT_BUNDLE.get()));
        drop.setPickUpDelay(10);
        event.getDrops().add(drop);
    }
}
