package com.jutai.block;

import com.jutai.item.FusionToolItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import java.util.List;

public class CondensedOreBlock extends Block {
    public CondensedOreBlock(Properties properties) {
        super(properties);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
        ItemStack tool = builder.getParameter(LootContextParams.TOOL);
        if (tool.getItem() != Items.NETHERITE_PICKAXE && tool.getItem() != FusionToolItems.PICKAXE) {
            return List.of();
        }
        return super.getDrops(state, builder);
    }
}
