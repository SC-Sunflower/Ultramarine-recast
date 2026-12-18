package com.voxelutopia.ultramarine.data.registry;

import com.voxelutopia.ultramarine.Ultramarine;
import com.voxelutopia.ultramarine.data.ModCreativeTab;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;

import java.util.Collection;

import static com.voxelutopia.ultramarine.Ultramarine.MOD_ID;

public class CreativeTabRegistry {

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Ultramarine.MOD_ID);

    public static DeferredHolder<CreativeModeTab,CreativeModeTab> MATERIALS = CREATIVE_TABS.register("materials",
            () -> FabricCreativeModeTab.builder()
                    .title(itemGroupName("materials"))
                    .icon(ItemRegistry.CYAN_BRICK.get()::getDefaultInstance)
                    .displayItems((displayParameters, output) -> getItemsFromTab(ModCreativeTab.MATERIALS).forEach(output::accept))
                    .build());
    public static DeferredHolder<CreativeModeTab,CreativeModeTab> TOOLS = CREATIVE_TABS.register("tools",
            () -> FabricCreativeModeTab.builder()
                    .title(itemGroupName("tools"))
                    .icon(ItemRegistry.WOODEN_MALLET.get()::getDefaultInstance)
                    .displayItems((displayParameters, output) -> getItemsFromTab(ModCreativeTab.TOOLS).forEach(output::accept))
                    .build());
    public static DeferredHolder<CreativeModeTab,CreativeModeTab> BUILDING_BLOCKS = CREATIVE_TABS.register("building_blocks",
            () -> FabricCreativeModeTab.builder()
                    .title(itemGroupName("building_blocks"))
                    .icon(ItemRegistry.CYAN_BRICKS.get()::getDefaultInstance)
                    .displayItems((displayParameters, output) -> getItemsFromTab(ModCreativeTab.BUILDING_BLOCKS).forEach(output::accept))
                    .build());
    public static DeferredHolder<CreativeModeTab,CreativeModeTab> DECORATIVE_BLOCKS = CREATIVE_TABS.register("decorative_blocks",
            () -> FabricCreativeModeTab.builder()
                    .title(itemGroupName("decorative_blocks"))
                    .icon(ItemRegistry.CARVED_RED_PILLAR_BASE.get()::getDefaultInstance)
                    .displayItems((displayParameters, output) -> getItemsFromTab(ModCreativeTab.DECORATIVE_BLOCKS).forEach(output::accept))
                    .build());
    public static DeferredHolder<CreativeModeTab,CreativeModeTab> DECORATIONS = CREATIVE_TABS.register("decorations",
            () -> FabricCreativeModeTab.builder()
                    .title(itemGroupName("decorations"))
                    .icon(ItemRegistry.LARGE_BLUE_AND_WHITE_PORCELAIN_VASE.get()::getDefaultInstance)
                    .displayItems((displayParameters, output) -> getItemsFromTab(ModCreativeTab.DECORATIONS).forEach(output::accept))
                    .build());
    public static DeferredHolder<CreativeModeTab,CreativeModeTab> FURNITURE = CREATIVE_TABS.register("furniture",
            () -> FabricCreativeModeTab.builder()
                    .title(itemGroupName("furniture"))
                    .icon(ItemRegistry.OAK_CABINET.get()::getDefaultInstance)
                    .displayItems((displayParameters, output) -> getItemsFromTab(ModCreativeTab.FURNITURE).forEach(output::accept))
                    .build());
    public static DeferredHolder<CreativeModeTab,CreativeModeTab> WINDOWS_AND_DOORS = CREATIVE_TABS.register("windows_and_doors",
            () -> FabricCreativeModeTab.builder()
                    .title(itemGroupName("windows_and_doors"))
                    .icon(ItemRegistry.CARVED_WOODEN_DOOR.get()::getDefaultInstance)
                    .displayItems((displayParameters, output) -> getItemsFromTab(ModCreativeTab.WINDOWS_AND_DOORS).forEach(output::accept))
                    .build());
    public static DeferredHolder<CreativeModeTab,CreativeModeTab> LAMPS = CREATIVE_TABS.register("lamps",
            () -> FabricCreativeModeTab.builder()
                    .title(itemGroupName("lamps"))
                    .icon(ItemRegistry.OCTAGONAL_PALACE_LANTERN.get()::getDefaultInstance)
                    .displayItems((displayParameters, output) -> getItemsFromTab(ModCreativeTab.LAMPS).forEach(output::accept))
                    .build());
    public static DeferredHolder<CreativeModeTab,CreativeModeTab> PLANTS = CREATIVE_TABS.register("plants",
            () -> FabricCreativeModeTab.builder()
                    .title(itemGroupName("plants"))
                    .icon(ItemRegistry.MEDIUM_LOTUS.get()::getDefaultInstance)
                    .displayItems((displayParameters, output) -> getItemsFromTab(ModCreativeTab.PLANTS).forEach(output::accept))
                    .build());

    private static Component itemGroupName(String name){
        return Component.translatable("item_group." + MOD_ID + "." + name);
    }

    private static Collection<ItemStack> getItemsFromTab(ModCreativeTab tab){
        return ModCreativeTab.getItemsFromSet(tab).stream().map(DeferredHolder::get).map(Item::getDefaultInstance).toList();
    }
}
