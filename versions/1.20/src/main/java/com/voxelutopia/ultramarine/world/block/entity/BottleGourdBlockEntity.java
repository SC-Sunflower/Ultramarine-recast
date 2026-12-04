package com.voxelutopia.ultramarine.world.block.entity;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.voxelutopia.ultramarine.data.registry.BlockEntityRegistry;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class BottleGourdBlockEntity extends BlockEntity {
    public static final Codec<BottleGourdBlockEntity> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                BlockPos.CODEC.fieldOf("pos").forGetter(entity -> entity.worldPosition),
                BlockState.CODEC.fieldOf("blockState").forGetter(entity -> entity.getBlockState()),
                BuiltInRegistries.POTION.byNameCodec().fieldOf("potion").forGetter(entity -> entity.potion),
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
    private Potion potion = Potions.EMPTY;
    private int charges;
    private boolean filled;

    public BottleGourdBlockEntity(BlockPos pos, BlockState state) {
        this(BlockEntityRegistry.BOTTLE_GOURD.get(), pos, state);
    }

    protected BottleGourdBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public boolean canAddPotionCharge(Potion potion) {
        return potion != Potions.EMPTY && (!this.filled || potion == this.potion && this.charges < MAX_CHARGE);
    }

    public boolean addPotionCharge(Potion potion) {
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

    public Optional<Potion> takePotionCharge() {
        if ((this.level == null || !this.level.isClientSide) && this.hasCharges()) {
            Potion charge = this.potion;
            this.charges--;
            if (this.charges <= 0) {
                this.filled = false;
                this.potion = Potions.EMPTY;
            }

            this.syncChanges();
            return Optional.of(charge);
        } else {
            return Optional.empty();
        }
    }

    public boolean hasCharges() {
        return this.filled && this.charges > 0 && this.potion != Potions.EMPTY;
    }

    public int getCharges() {
        return this.charges;
    }

    public Potion getPotion() {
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
    public CompoundTag getUpdateTag() {
        return this.saveWithoutMetadata();
    }

    @Override
    public void load(CompoundTag pTag) {
        super.load(pTag);
        ResourceLocation potionId = ResourceLocation.tryParse(pTag.getString("Potion"));
        this.potion = potionId == null ? Potions.EMPTY : BuiltInRegistries.POTION.get(potionId);
        this.charges = Mth.clamp(pTag.getInt("Charges"), 0, MAX_CHARGE);
        this.filled = pTag.getBoolean("Filled") && this.charges > 0 && this.potion != Potions.EMPTY;
        if (!this.filled) {
            this.potion = Potions.EMPTY;
            this.charges = 0;
        }
    }

    @Override
    protected void saveAdditional(CompoundTag pTag) {
        super.saveAdditional(pTag);
        if (this.potion != null) {
            pTag.putString("Potion", BuiltInRegistries.POTION.getKey(this.potion).toString());
        }
        pTag.putInt("Charges", this.charges);
        pTag.putBoolean("Filled", this.filled);
    }
}
