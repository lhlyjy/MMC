package com.jutai;

import com.jutai.block.CondensedOreBlock;
import com.jutai.item.FusionToolItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.registry.FuelRegistry;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.loot.v2.LootTableEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.OreConfiguration;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.List;

public class JutaiFusionMod implements ModInitializer {
    public static final String MOD_ID = "jutaifusion";

    public static final Block CONDENSED_ORE = registerBlock("condensed_ore",
            new CondensedOreBlock(BlockBehaviour.Properties.copy(Blocks.DIAMOND_ORE)
                    .strength(4.5F, 3.0F).requiresCorrectToolForDrops()));
    public static final Block BLACK_LOG = registerBlock("black_log",
            new RotatedPillarBlock(BlockBehaviour.Properties.copy(Blocks.OAK_LOG)));
    public static final Block STRIPPED_BLACK_LOG = registerBlock("stripped_black_log",
            new RotatedPillarBlock(BlockBehaviour.Properties.copy(Blocks.STRIPPED_OAK_LOG)));
    public static final Block BLACK_PLANKS = registerBlock("black_planks",
            new Block(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)));

    public static final Item BLUE_FIBER = registerItem("blue_fiber", new Item(new Item.Properties()));
    public static final Item RED_FIBER = registerItem("red_fiber", new Item(new Item.Properties()));
    public static final Item BLUE_INGOT = registerItem("blue_ingot", new Item(new Item.Properties()));
    public static final Item RED_INGOT = registerItem("red_ingot", new Item(new Item.Properties()));
    public static final Item FUSION_CORE = registerItem("fusion_core", new Item(new Item.Properties()));

    private static final ResourceKey<ConfiguredFeature<?, ?>> ORE_CONFIGURED_KEY =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, id("condensed_ore"));
    private static final ResourceKey<PlacedFeature> ORE_PLACED_KEY =
            ResourceKey.create(Registries.PLACED_FEATURE, id("condensed_ore_placed"));

    @Override
    public void onInitialize() {
        registerBlockItem("condensed_ore", CONDENSED_ORE);
        registerBlockItem("black_log", BLACK_LOG);
        registerBlockItem("stripped_black_log", STRIPPED_BLACK_LOG);
        registerBlockItem("black_planks", BLACK_PLANKS);
        FusionToolItems.register();

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.NATURAL_BLOCKS).register(entries -> {
            entries.accept(CONDENSED_ORE);
            entries.accept(BLACK_LOG);
            entries.accept(STRIPPED_BLACK_LOG);
            entries.accept(BLACK_PLANKS);
        });
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS).register(entries -> {
            entries.accept(BLUE_FIBER);
            entries.accept(RED_FIBER);
            entries.accept(BLUE_INGOT);
            entries.accept(RED_INGOT);
            entries.accept(FUSION_CORE);
        });
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(entries ->
                entries.accept(FusionToolItems.SWORD));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries -> {
            entries.accept(FusionToolItems.PICKAXE);
            entries.accept(FusionToolItems.AXE);
            entries.accept(FusionToolItems.SHOVEL);
            entries.accept(FusionToolItems.HOE);
        });

        FuelRegistry.INSTANCE.add(BLACK_LOG, 20_000);
        FuelRegistry.INSTANCE.add(STRIPPED_BLACK_LOG, 20_000);
        FuelRegistry.INSTANCE.add(BLACK_PLANKS, 300);
        FlammableBlockRegistry.getDefaultInstance().add(BLACK_LOG, 5, 5);
        FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_BLACK_LOG, 5, 5);
        FlammableBlockRegistry.getDefaultInstance().add(BLACK_PLANKS, 5, 20);

        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            BlockState state = world.getBlockState(hit.getBlockPos());
            if (!(player.getItemInHand(hand).getItem() instanceof AxeItem)) {
                return InteractionResult.PASS;
            }
            if (!state.is(BLACK_LOG)) {
                return InteractionResult.PASS;
            }
            if (!world.isClientSide) {
                world.setBlock(hit.getBlockPos(), STRIPPED_BLACK_LOG.defaultBlockState()
                        .setValue(RotatedPillarBlock.AXIS, state.getValue(RotatedPillarBlock.AXIS)), 11);
                if (!player.getAbilities().instabuild) {
                    player.getItemInHand(hand).hurtAndBreak(1, player, entity -> entity.broadcastBreakEvent(hand));
                }
            }
            return InteractionResult.sidedSuccess(world.isClientSide);
        });

        LootTableEvents.MODIFY.register((resourceManager, lootManager, tableId, tableBuilder, source) -> {
            if (tableId.equals(new ResourceLocation("minecraft", "chests/village/village_armorer"))
                    || tableId.equals(new ResourceLocation("minecraft", "chests/village/village_toolsmith"))
                    || tableId.equals(new ResourceLocation("minecraft", "chests/village/village_weaponsmith"))) {
                tableBuilder.withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(BLACK_LOG)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 6.0F)))));
            }
        });

        registerOreFeature();
    }

    private static void registerOreFeature() {
        ConfiguredFeature<?, ?> configured = new ConfiguredFeature<>(Feature.ORE,
                new OreConfiguration(List.of(
                        OreConfiguration.target(new BlockMatchTest(Blocks.STONE), CONDENSED_ORE.defaultBlockState()),
                        OreConfiguration.target(new BlockMatchTest(Blocks.DEEPSLATE), CONDENSED_ORE.defaultBlockState())
                ), 4));
        Registry.register(BuiltInRegistries.CONFIGURED_FEATURE, ORE_CONFIGURED_KEY.location(), configured);

        PlacedFeature placed = new PlacedFeature(Holder.direct(configured), List.of(
                CountPlacement.of(7),
                InSquarePlacement.spread(),
                HeightRangePlacement.uniform(VerticalAnchor.absolute(-64), VerticalAnchor.absolute(-54)),
                BiomeFilter.biome()
        ));
        Registry.register(BuiltInRegistries.PLACED_FEATURE, ORE_PLACED_KEY.location(), placed);
        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.UNDERGROUND_ORES,
                ORE_PLACED_KEY);
    }

    private static Block registerBlock(String path, Block block) {
        return Registry.register(BuiltInRegistries.BLOCK, id(path), block);
    }

    private static void registerBlockItem(String path, Block block) {
        Registry.register(BuiltInRegistries.ITEM, id(path), new BlockItem(block, new Item.Properties()));
    }

    public static Item registerItem(String path, Item item) {
        return Registry.register(BuiltInRegistries.ITEM, id(path), item);
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
