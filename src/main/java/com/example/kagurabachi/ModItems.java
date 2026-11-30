package com.example.kagurabachi;

import com.example.kagurabachi.item.EntenItem;
import com.example.kagurabachi.item.KuregumoItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, KagurabachiMod.MODID);

    public static final RegistryObject<Item> ENTEN = ITEMS.register("enten",
            () -> new EntenItem(Tiers.NETHERITE, 3, -2.0F,
                    new Item.Properties().fireResistant().rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> KUREGUMO = ITEMS.register("kuregumo",
            () -> new KuregumoItem(Tiers.NETHERITE, 3, -2.0F,
                    new Item.Properties().fireResistant().rarity(Rarity.EPIC)));
}
