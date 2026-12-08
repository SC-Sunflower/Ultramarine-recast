package com.voxelutopia.ultramarine.network;

import com.voxelutopia.ultramarine.Ultramarine;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public record WoodworkingRecipesS2CPayload(int menuId, long revision, ItemStack input, List<ItemStack> results, List<ResourceLocation> recipeIds)
        implements CustomPacketPayload {
    public static final Type<WoodworkingRecipesS2CPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(Ultramarine.MOD_ID, "woodworking_recipes"));

    public static final StreamCodec<RegistryFriendlyByteBuf, WoodworkingRecipesS2CPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, WoodworkingRecipesS2CPayload::menuId,
            ByteBufCodecs.VAR_LONG, WoodworkingRecipesS2CPayload::revision,
            ItemStack.OPTIONAL_STREAM_CODEC, WoodworkingRecipesS2CPayload::input,
            ItemStack.STREAM_CODEC.apply(ByteBufCodecs.list()), WoodworkingRecipesS2CPayload::results,
            ResourceLocation.STREAM_CODEC.apply(ByteBufCodecs.list()), WoodworkingRecipesS2CPayload::recipeIds,
            WoodworkingRecipesS2CPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
