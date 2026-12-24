package com.qalaa.gunsmod.item;

import com.qalaa.gunsmod.GunsMod;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

import java.util.function.Function;

public class ModItems {
    public static final Item BULLET = register("bullet", Item::new, new Item.Properties().stacksTo(64));

    public static final Item PISTOL = register("pistol",
            props -> new GunItem(props, 6.0f, 3.2f, 10, 1, 1.0f, 1.6f),
            new Item.Properties().stacksTo(1));

    public static final Item ASSAULT_RIFLE = register("assault_rifle",
            props -> new GunItem(props, 5.5f, 3.6f, 4, 1, 2.0f, 1.3f),
            new Item.Properties().stacksTo(1));

    public static final Item SMG = register("smg",
            props -> new GunItem(props, 3.5f, 3.0f, 2, 1, 3.5f, 1.9f),
            new Item.Properties().stacksTo(1));

    public static final Item SHOTGUN = register("shotgun",
            props -> new GunItem(props, 3.5f, 2.8f, 22, 6, 8.5f, 0.8f),
            new Item.Properties().stacksTo(1));

    public static final Item SNIPER_RIFLE = register("sniper_rifle",
            props -> new GunItem(props, 22.0f, 5.0f, 32, 1, 0.1f, 0.6f),
            new Item.Properties().stacksTo(1));

    public static final Item TACTICAL_KNIFE = register("tactical_knife",
            Item::new,
            new Item.Properties().sword(ToolMaterial.DIAMOND, 4.0f, -1.8f));

    private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(GunsMod.MOD_ID, name));
        Item item = factory.apply(properties.setId(key));
        return Registry.register(BuiltInRegistries.ITEM, key, item);
    }

    public static void registerModItems() {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(entries -> {
            entries.accept(PISTOL);
            entries.accept(ASSAULT_RIFLE);
            entries.accept(SMG);
            entries.accept(SHOTGUN);
            entries.accept(SNIPER_RIFLE);
            entries.accept(TACTICAL_KNIFE);
            entries.accept(BULLET);
        });
    }
}
