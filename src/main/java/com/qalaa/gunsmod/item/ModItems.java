package com.qalaa.gunsmod.item;

import com.qalaa.gunsmod.GunsMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

import java.util.function.Function;

public class ModItems {
    public static final Item BULLET = register("bullet", Item::new, new Item.Properties().stacksTo(64));

    public static final Item PISTOL = register("pistol",
            props -> new GunItem(props, 6.0f, 3.2f, 10, 1, 1.0f, 1.6f, 2.0f,
                    "Light tactical sidearm, reliable at medium range.",
                    "DMG: 3 Hearts | Fire Rate: Medium | Headshot: x1.75"),
            new Item.Properties().stacksTo(1));

    public static final Item ASSAULT_RIFLE = register("assault_rifle",
            props -> new GunItem(props, 5.5f, 3.6f, 4, 1, 2.0f, 1.3f, 2.5f,
                    "Balanced automatic rifle built for all ranges.",
                    "DMG: 2.75 Hearts | Fire Rate: Fast | Headshot: x1.75"),
            new Item.Properties().stacksTo(1));

    public static final Item SMG = register("smg",
            props -> new GunItem(props, 3.5f, 3.0f, 2, 1, 3.5f, 1.9f, 1.2f,
                    "Ultra-fast submachine gun with high spread.",
                    "DMG: 1.75 Hearts | Fire Rate: Extreme | Range: Close"),
            new Item.Properties().stacksTo(1));

    public static final Item SHOTGUN = register("shotgun",
            props -> new GunItem(props, 3.5f, 2.8f, 22, 6, 8.5f, 0.8f, 6.0f,
                    "Fires 6 pellets at once. Devastating up close.",
                    "DMG: Up to 10.5 Hearts | Fire Rate: Slow | Spread: Wide"),
            new Item.Properties().stacksTo(1));

    public static final Item SNIPER_RIFLE = register("sniper_rifle",
            props -> new GunItem(props, 22.0f, 5.0f, 32, 1, 0.1f, 0.6f, 8.0f,
                    "Long-range precision rifle with extreme stopping power.",
                    "DMG: 11 Hearts | Fire Rate: Very Slow | Accuracy: Pinpoint"),
            new Item.Properties().stacksTo(1));

    public static final Item TACTICAL_KNIFE = register("tactical_knife",
            Item::new,
            new Item.Properties().sword(ToolMaterial.DIAMOND, 4.0f, -1.8f));

    private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(GunsMod.MOD_ID, name));
        Item item = factory.apply(properties.setId(key));
        return Registry.register(BuiltInRegistries.ITEM, key, item);
    }

    public static void registerModItems() {
        GunsMod.LOGGER.info("Registered all Qalaa Arsenal v2.0 weapons!");
    }
}
