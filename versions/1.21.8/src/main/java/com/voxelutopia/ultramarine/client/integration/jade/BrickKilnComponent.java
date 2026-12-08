package com.voxelutopia.ultramarine.client.integration.jade;

import com.voxelutopia.ultramarine.Ultramarine;
import com.voxelutopia.ultramarine.world.block.entity.BrickKilnBlockEntity;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.StreamServerDataProvider;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.JadeUI;
import snownee.jade.api.ui.BoxStyle;
import snownee.jade.api.view.ProgressView;

import java.util.List;

public enum BrickKilnComponent implements IBlockComponentProvider, StreamServerDataProvider<BlockAccessor, BrickKilnComponent.Data> {
    INSTANCE;

    public static final ResourceLocation BRICK_KILN = ResourceLocation.fromNamespaceAndPath(Ultramarine.MOD_ID, "brick_kiln");

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        BrickKilnComponent.Data data = this.decodeFromData(accessor).orElse(null);
        if (data != null) {
            tooltip.add(JadeUI.item(data.inventory.get(0)));
            tooltip.append(JadeUI.item(data.inventory.get(1)));
            tooltip.append(JadeUI.spacer(4, 0));
            float progress = data.total > 0 ? (float) data.progress / data.total : 0.0F;
            ProgressView progressView = new ProgressView(ProgressView.Part.of(progress), Component.empty(),
                    JadeUI.progressStyle(), BoxStyle.DEFAULT_VIEW_GROUP);
            tooltip.append(JadeUI.progress(progressView).offset(-2, 0));
            tooltip.append(JadeUI.item(data.inventory.get(2)));
        }
    }

    @Override
    public BrickKilnComponent.Data streamData(BlockAccessor accessor) {
        BrickKilnBlockEntity kiln = (BrickKilnBlockEntity) accessor.getBlockEntity();
        return new Data(
                kiln.getCookingProgress(),
                kiln.getCookingTotalTime(),
                List.of(kiln.getStackInSlot(BrickKilnBlockEntity.SLOT_INPUT_PRIMARY),
                        kiln.getStackInSlot(BrickKilnBlockEntity.SLOT_INPUT_SECONDARY),
                        kiln.getStackInSlot(BrickKilnBlockEntity.SLOT_RESULT)));
    }

    @Override
    public ResourceLocation getUid() {
        return BRICK_KILN;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, BrickKilnComponent.Data> streamCodec() {
        return BrickKilnComponent.Data.STREAM_CODEC;
    }

    public record Data(int progress, int total, List<ItemStack> inventory) {
        public static final StreamCodec<RegistryFriendlyByteBuf, BrickKilnComponent.Data> STREAM_CODEC;

        static {
            STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, BrickKilnComponent.Data::progress,
                    ByteBufCodecs.VAR_INT, BrickKilnComponent.Data::total,
                    ItemStack.OPTIONAL_LIST_STREAM_CODEC, BrickKilnComponent.Data::inventory,
                    BrickKilnComponent.Data::new);
        }
    }
}
