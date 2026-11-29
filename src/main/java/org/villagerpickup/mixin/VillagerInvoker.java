package org.villagerpickup.mixin;

import net.minecraft.world.entity.npc.villager.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Exposes Villager#releaseAllPois (private in vanilla) so a picked-up villager
 * gives its bed / workstation / meeting point back to other villagers.
 */
@Mixin(Villager.class)
public interface VillagerInvoker {
    @Invoker("releaseAllPois")
    void villagerpickup$releaseAllPois();
}