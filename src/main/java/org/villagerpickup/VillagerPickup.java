package org.villagerpickup;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import org.villagerpickup.item.VillagerItem;
import org.villagerpickup.util.VillagerUtil;

public class VillagerPickup implements ModInitializer {
    public static final String MOD_ID = "villagerpickup";
    public static Item VILLAGER_ITEM;

    @Override
    public void onInitialize() {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, "villager_item"));
        VILLAGER_ITEM = Registry.register(
                BuiltInRegistries.ITEM,
                key,
                new VillagerItem(new Item.Properties().stacksTo(1).setId(key))
        );

        UseEntityCallback.EVENT.register(VillagerUtil::onUseEntity);
    }
}
