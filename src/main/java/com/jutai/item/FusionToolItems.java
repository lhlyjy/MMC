package com.jutai.item;

import com.jutai.JutaiFusionMod;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;

public final class FusionToolItems {
    public static final Item SWORD = new FusionSwordItem(JutaiTier.INSTANCE, new Item.Properties().stacksTo(1));
    public static final Item PICKAXE = new PickaxeItem(JutaiTier.INSTANCE, 11, -2.8F, new Item.Properties().stacksTo(1));
    public static final Item AXE = new AxeItem(JutaiTier.INSTANCE, 19.0F, -3.0F, new Item.Properties().stacksTo(1));
    public static final Item SHOVEL = new ShovelItem(JutaiTier.INSTANCE, 12.0F, -3.0F, new Item.Properties().stacksTo(1));
    public static final Item HOE = new HoeItem(JutaiTier.INSTANCE, 1, 0.0F, new Item.Properties().stacksTo(1));

    private FusionToolItems() {
    }

    public static void register() {
        JutaiFusionMod.registerItem("fusion_sword", SWORD);
        JutaiFusionMod.registerItem("fusion_pickaxe", PICKAXE);
        JutaiFusionMod.registerItem("fusion_axe", AXE);
        JutaiFusionMod.registerItem("fusion_shovel", SHOVEL);
        JutaiFusionMod.registerItem("fusion_hoe", HOE);
    }
}
