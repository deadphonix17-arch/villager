package org.villagerpickup.util;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.EntityHitResult;
import org.jetbrains.annotations.Nullable;
import org.villagerpickup.VillagerPickup;
import org.villagerpickup.mixin.VillagerInvoker;

import java.util.List;
import java.util.Optional;

public final class VillagerUtil {
    public static final String VILLAGER_KEY = "Villager";

    private VillagerUtil() {}

    /** Sneak + right-click (main hand) on a villager picks it up. */
    public static InteractionResult onUseEntity(Player player, Level level, InteractionHand hand,
                                                Entity entity, @Nullable EntityHitResult hitResult) {
        if (hand != InteractionHand.MAIN_HAND
                || player.isSpectator()
                || !player.isShiftKeyDown()
                || !(entity instanceof Villager villager)) {
            return InteractionResult.PASS;
        }

        // Client: swallow the click (no trade screen); the packet still reaches the server.
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.SUCCESS;
        }

        int slot = serverPlayer.getInventory().getFreeSlot();
        if (slot == -1) {
            serverPlayer.displayClientMessage(Component.translatable("message.villagerpickup.inventory_full"), true);
            return InteractionResult.FAIL;
        }

        ItemStack stack = saveVillager(villager);
        serverPlayer.getInventory().setItem(slot, stack);
        villager.discard();
        return InteractionResult.SUCCESS;
    }

    /** Serialises the villager into a new item stack. */
    public static ItemStack saveVillager(Villager villager) {
        // Give back bed / workstation / meeting point, then forget them so the
        // villager doesn't try to walk back to its old village after being placed.
        ((VillagerInvoker) villager).villagerpickup$releaseAllPois();
        var brain = villager.getBrain();
        brain.eraseMemory(MemoryModuleType.HOME);
        brain.eraseMemory(MemoryModuleType.JOB_SITE);
        brain.eraseMemory(MemoryModuleType.POTENTIAL_JOB_SITE);
        brain.eraseMemory(MemoryModuleType.MEETING_POINT);

        TagValueOutput out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, villager.level().registryAccess());
        villager.saveWithoutId(out);
        CompoundTag tag = out.buildResult();
        tag.remove("Passengers");
        tag.remove("leash");
        tag.remove("Leash");

        CompoundTag root = new CompoundTag();
        root.put(VILLAGER_KEY, tag);

        ItemStack stack = new ItemStack(VillagerPickup.VILLAGER_ITEM);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(root));

        if (villager.hasCustomName() && villager.getCustomName() != null) {
            stack.set(DataComponents.ITEM_NAME, villager.getCustomName());
        }

        // Lore: profession, level, baby
        String profession = villager.getVillagerData().profession().getRegisteredName(); // e.g. "minecraft:farmer"
        int colon = profession.indexOf(':');
        String path = colon >= 0 ? profession.substring(colon + 1) : profession;
        Style lore = Style.EMPTY.withItalic(false).withColor(ChatFormatting.GRAY);

        Component profLine = Component.translatable("entity.minecraft.villager." + path)
                .append(Component.literal(" (Lv. " + villager.getVillagerData().level() + ")"))
                .withStyle(lore);
        if (villager.isBaby()) {
            stack.set(DataComponents.LORE, new ItemLore(List.of(profLine, Component.literal("Baby").withStyle(lore))));
        } else {
            stack.set(DataComponents.LORE, new ItemLore(List.of(profLine)));
        }
        return stack;
    }

    public static Optional<CompoundTag> getVillagerTag(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return Optional.empty();
        }
        return data.copyTag().getCompound(VILLAGER_KEY);
    }
}