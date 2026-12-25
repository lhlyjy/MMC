package com.jutai.item;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.ai.attributes.Attribute;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;

import java.util.UUID;

public class FusionSwordItem extends SwordItem {
    private static final UUID DAMAGE_UUID = UUID.fromString("c0be7610-a2ed-4d76-a81a-f9d0c160aff1");
    private static final UUID SPEED_UUID = UUID.fromString("eb775fc3-b86f-4f36-a1ed-4430cc38e2f4");
    private final Multimap<Attribute, AttributeModifier> attributes;

    public FusionSwordItem(Tier tier, Item.Properties properties) {
        super(tier, 24, 100.0F, properties);
        ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
        builder.put(Attributes.ATTACK_DAMAGE,
                new AttributeModifier(DAMAGE_UUID, "Fusion sword damage", 24.0D, AttributeModifier.Operation.ADDITION));
        builder.put(Attributes.ATTACK_SPEED,
                new AttributeModifier(SPEED_UUID, "Fusion sword speed", 100.0D, AttributeModifier.Operation.ADDITION));
        this.attributes = builder.build();
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
        return slot == EquipmentSlot.MAINHAND ? attributes : super.getDefaultAttributeModifiers(slot);
    }
}
