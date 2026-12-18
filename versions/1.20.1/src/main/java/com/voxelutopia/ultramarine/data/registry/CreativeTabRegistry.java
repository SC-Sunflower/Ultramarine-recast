package com.voxelutopia.ultramarine.data.registry;

import com.voxelutopia.ultramarine.data.ModCreativeTab;
import static com.voxelutopia.ultramarine.Ultramarine.MOD_ID;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class CreativeTabRegistry {
    public static final Registered<CreativeModeTab> MATERIALS = register("materials", ModCreativeTab.MATERIALS, ItemRegistry.CYAN_BRICK.get());
    public static final Registered<CreativeModeTab> TOOLS = register("tools", ModCreativeTab.TOOLS, ItemRegistry.WOODEN_MALLET.get());
    public static final Registered<CreativeModeTab> BUILDING_BLOCKS = register("building_blocks", ModCreativeTab.BUILDING_BLOCKS, ItemRegistry.CYAN_BRICKS.get());
    public static final Registered<CreativeModeTab> DECORATIVE_BLOCKS = register("decorative_blocks", ModCreativeTab.DECORATIVE_BLOCKS, ItemRegistry.CARVED_RED_PILLAR_BASE.get());
    public static final Registered<CreativeModeTab> DECORATIONS = register("decorations", ModCreativeTab.DECORATIONS, ItemRegistry.LARGE_BLUE_AND_WHITE_PORCELAIN_VASE.get());
    public static final Registered<CreativeModeTab> FURNITURE = register("furniture", ModCreativeTab.FURNITURE, ItemRegistry.OAK_CABINET.get());
    public static final Registered<CreativeModeTab> WINDOWS_AND_DOORS = register("windows_and_doors", ModCreativeTab.WINDOWS_AND_DOORS, ItemRegistry.CARVED_WOODEN_DOOR.get());
    public static final Registered<CreativeModeTab> LAMPS = register("lamps", ModCreativeTab.LAMPS, ItemRegistry.OCTAGONAL_PALACE_LANTERN.get());
    public static final Registered<CreativeModeTab> PLANTS = register("plants", ModCreativeTab.PLANTS, ItemRegistry.MEDIUM_LOTUS.get());

    private CreativeTabRegistry() {
    }

    private static Registered<CreativeModeTab> register(String name, ModCreativeTab tab, Item icon) {
        CreativeModeTab group = FabricItemGroup.builder()
                .title(Component.translatable("item_group." + MOD_ID + "." + name))
                .icon(() -> new ItemStack(icon))
                .displayItems((parameters, output) -> ModCreativeTab.getItemsFromSet(tab).forEach(output::accept))
                .build();
        return RegistrySupport.register(BuiltInRegistries.CREATIVE_MODE_TAB, name, () -> group);
    }
}
