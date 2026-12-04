package com.voxelutopia.ultramarine.world.block.entity;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.voxelutopia.ultramarine.data.registry.BlockEntityRegistry;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class BottleGourdBlockEntity extends BlockEntity {
    public static final Codec<BottleGourdBlockEntity> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                BlockPos.CODEC.fieldOf("pos").forGetter(entity -> entity.worldPosition),
                BlockState.CODEC.fieldOf("blockState").forGetter(entity -> entity.getBlockState()),
                BuiltInRegistries.POTION.holderByNameCodec().fieldOf("potion").forGetter(entity -> entity.potion),
                Codec.INT.fieldOf("charges").forGetter(entity -> entity.charges),
                Codec.BOOL.fieldOf("filled").forGetter(entity -> entity.filled)
            )
            .apply(instance, (pos, state, potion, charges, filled) -> {
                BottleGourdBlockEntity entity = new BottleGourdBlockEntity(pos, state);
                entity.potion = potion;
                entity.charges = charges;
                entity.filled = filled;
                return entity;
            })
    );
    public static final int MAX_CHARGE = 6;
    private Holder<Potion> potion = Potions.WATER;
    private int charges;
    private boolean filled;

    public BottleGourdBlockEntity(BlockPos pos, BlockState state) {
        this(BlockEntityRegistry.BOTTLE_GOURD.get(), pos, state);
    }

    protected BottleGourdBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public boolean canAddPotionCharge(Holder<Potion> potion) {
        return !this.filled || potion.equals(this.potion) && this.charges < MAX_CHARGE;
    }

    public boolean addPotionCharge(Holder<Potion> potion) {
        if (this.level != null && this.level.isClientSide || !this.canAddPotionCharge(potion)) {
            return false;
        }
        if (!this.filled) {
            this.potion = potion;
            this.charges = 1;
            this.filled = true;
            this.syncChanges();
            return true;
        } else if (potion.equals(this.potion) && this.charges < MAX_CHARGE) {
            this.charges++;
            this.syncChanges();
            return true;
        } else {
            return false;
        }
    }

    public Optional<Holder<Potion>> takePotionCharge() {
        if ((this.level == null || !this.level.isClientSide) && this.hasCharges()) {
            Holder<Potion> charge = this.potion;
            this.charges--;
            if (this.charges <= 0) {
                this.filled = false;
                this.potion = Potions.WATER;
            }

            this.syncChanges();
            return Optional.of(charge);
        } else {
            return Optional.empty();
        }
    }

    public boolean hasCharges() {
        return this.filled && this.charges > 0;
    }

    public int getCharges() {
        return this.charges;
    }

    public Holder<Potion> getPotion() {
        return this.potion;
    }

    private void syncChanges() {
        this.setChanged();
        if (this.level != null && !this.level.isClientSide) {
            BlockState state = this.getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, state, state, Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider provider) {
        return this.saveWithoutMetadata(provider);
    }

    @Override
    protected void loadAdditional(CompoundTag pTag, HolderLookup.Provider provider) {
        super.loadAdditional(pTag, provider);
        ResourceLocation potionId = ResourceLocation.tryParse(pTag.getString("Potion"));
        this.potion = potionId == null ? Potions.WATER : BuiltInRegistries.POTION
                .getHolder(ResourceKey.create(Registries.POTION, potionId)).<Holder<Potion>>map(holder -> holder).orElse(Potions.WATER);
        this.charges = Mth.clamp(pTag.getInt("Charges"), 0, MAX_CHARGE);
        this.filled = pTag.getBoolean("Filled") && this.charges > 0;
        if (!this.filled) {
            this.potion = Potions.WATER;
            this.charges = 0;
        }
    }

    @Override
    protected void saveAdditional(CompoundTag pTag, HolderLookup.Provider provider) {
        super.saveAdditional(pTag, provider);
        pTag.putString("Potion", BuiltInRegistries.POTION.getKey(this.potion.value()).toString());
        pTag.putInt("Charges", this.charges);
        pTag.putBoolean("Filled", this.filled);
    }
}
