package com.voxelutopia.ultramarine.world.item;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.Consumable;

public class BaseFood extends Item {

    public BaseFood(FoodProperties food, Consumable consumable) {
        super(new Item.Properties().food(food, consumable));
    }
}
