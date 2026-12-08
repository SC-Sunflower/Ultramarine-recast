package com.voxelutopia.ultramarine.world.block.entity;

import com.voxelutopia.ultramarine.data.registry.BlockEntityRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class BottleGourdBlockEntity extends BlockEntity {

    public static final int MAX_CHARGE = 6;

    private Potion potion;
    private int charges;

    public BottleGourdBlockEntity(BlockPos pos, BlockState state) {
        super(BlockEntityRegistry.BOTTLE_GOURD.get(), pos, state);
    }

    public void addCharge() {
        this.charges += 1;
        this.charges = Math.min(MAX_CHARGE, this.charges);
        syncChanges();
    }

    public void shrinkCharge() {
        this.charges -= 1;
        if (charges <= 0) {
            this.charges = 0;
            this.potion = Potions.WATER.value();
        }
        syncChanges();
    }

    public boolean canAddCharge(Potion potion) {
        if (potion == null || this.charges >= MAX_CHARGE) return false;
        return !hasCharges() || this.potion.equals(Potions.WATER.value()) || potion.equals(this.potion);
    }

    public boolean hasCharges() {
        return charges > 0 && potion != null;
    }

    public int getCharges() {
        return this.charges;
    }

    public Potion getPotion() {
        return potion == null ? Potions.WATER.value() : potion;
    }

    public void setPotion(Potion potion) {
        Potion nextPotion = potion == null ? Potions.WATER.value() : potion;
        if (potion == null || !nextPotion.equals(this.potion)) this.charges = 0;
        this.potion = nextPotion;
    }

    private void syncChanges() {
        setChanged();
        if (level != null && !level.isClientSide()) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.@NotNull Provider provider) {
        return saveWithoutMetadata(provider);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ResourceLocation potionId = ResourceLocation.tryParse(input.getStringOr("Potion", ""));
        this.potion = potionId == null ? Potions.WATER.value()
                : BuiltInRegistries.POTION.getOptional(potionId).orElse(Potions.WATER.value());
        this.charges = Math.max(0, Math.min(MAX_CHARGE, input.getIntOr("Charges", 0)));
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ResourceLocation potionId = BuiltInRegistries.POTION.getKey(this.potion);
        if (potionId != null) output.putString("Potion", potionId.toString());
        output.putInt("Charges", this.charges);
    }
}
