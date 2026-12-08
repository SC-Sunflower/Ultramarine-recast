package com.voxelutopia.ultramarine.world.item;

import com.voxelutopia.ultramarine.data.ModFoods;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.Consumable;

public class BaseFood extends Item {

    public BaseFood(FoodProperties food) {
        this(food, ModFoods.consumableFor(food));
    }

    public BaseFood(FoodProperties food, Consumable consumable) {
        super(consumable == null ? new Item.Properties().food(food) : new Item.Properties().food(food, consumable));
    }
}
