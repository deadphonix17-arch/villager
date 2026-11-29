package org.villagerpickup.item;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.phys.Vec3;
import org.villagerpickup.util.VillagerUtil;

import java.util.Optional;
import java.util.UUID;

/** Holds a picked-up villager. Right-click a block to place it back. */
public class VillagerItem extends Item {
    public VillagerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }

        ItemStack stack = context.getItemInHand();
        Optional<CompoundTag> tag = VillagerUtil.getVillagerTag(stack);
        if (tag.isEmpty()) {
            return InteractionResult.PASS;
        }

        BlockPos clicked = context.getClickedPos();
        BlockState state = level.getBlockState(clicked);
        BlockPos spawnPos = state.getCollisionShape(level, clicked).isEmpty()
                ? clicked
                : clicked.relative(context.getClickedFace());

        Villager villager = EntityType.VILLAGER.create(serverLevel, EntitySpawnReason.SPAWN_ITEM_USE);
        if (villager == null) {
            return InteractionResult.FAIL;
        }

        villager.load(TagValueInput.create(ProblemReporter.DISCARDING, serverLevel.registryAccess(), tag.get()));
        villager.setUUID(UUID.randomUUID()); // fresh UUID so copies of the item never clash

        Player player = context.getPlayer();
        Vec3 pos = Vec3.atBottomCenterOf(spawnPos);
        villager.setPos(pos.x, pos.y, pos.z);
        villager.setDeltaMovement(Vec3.ZERO);
        villager.setYRot(player != null ? player.getYRot() + 180.0F : 0.0F);

        if (!serverLevel.addFreshEntity(villager)) {
            return InteractionResult.FAIL;
        }

        if (player == null || !player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        serverLevel.gameEvent(player, GameEvent.ENTITY_PLACE, spawnPos);
        return InteractionResult.SUCCESS;
    }
}