package lootbags;

import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public final class Lootbags {
    public static final String MOD_ID = "lootbags";
    public static final String MOD_NAME = "LootBags+";
    public static final double MOB_DROP_CHANCE = 0.4D;
    public static final double OPEN_ROLL_CHANCE = 0.4D;

    private static final LootRoll[] LOOT_ROLLS = {
            new LootRoll("minecraft:chests/village/village_shepherd", 0.6D),
            new LootRoll("minecraft:chests/village/village_toolsmith", 0.7D),
            new LootRoll("minecraft:chests/simple_dungeon", 0.2D),
            new LootRoll("minecraft:chests/desert_pyramid", 0.5D),
            new LootRoll("minecraft:chests/jungle_temple", 0.4D),
            new LootRoll("minecraft:chests/end_city_treasure", 0.1D),
            new LootRoll("minecraft:chests/ancient_city", 0.2D),
            new LootRoll("minecraft:chests/pillager_outpost", 0.5D),
            new LootRoll("minecraft:chests/ruined_portal", 0.5D),
            new LootRoll("minecraft:chests/shipwreck_treasure", 0.2D)
    };

    private Lootbags() {
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }

    public static void openBundle(ServerLevel level, Player player, ItemStack stack) {
        stack.shrink(1);

        level.playSound(null, BlockPos.containing(player.position()), BuiltInRegistries.SOUND_EVENT.get(new ResourceLocation("item.bundle.insert")), SoundSource.PLAYERS, 1.0F, 1.0F);

        if (level.getRandom().nextDouble() >= OPEN_ROLL_CHANCE) {
            return;
        }

        for (LootRoll roll : LOOT_ROLLS) {
            if (level.getRandom().nextDouble() < roll.chance()) {
                spawnLoot(level, player.position(), roll.table());
            }
        }
    }

    private static void spawnLoot(ServerLevel level, Vec3 position, String lootTable) {
        CommandSourceStack source = new CommandSourceStack(
                CommandSource.NULL,
                position,
                Vec2.ZERO,
                level,
                4,
                MOD_NAME,
                Component.literal(MOD_NAME),
                level.getServer(),
                null
        ).withSuppressedOutput();

        level.getServer().getCommands().performPrefixedCommand(source, "loot spawn ~ ~ ~ loot " + lootTable);
    }

    private record LootRoll(String table, double chance) {
    }
}
