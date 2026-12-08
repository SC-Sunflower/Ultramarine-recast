package com.voxelutopia.ultramarine.world.item;

import com.voxelutopia.ultramarine.data.registry.ItemIdContext;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.Consumable;

public class BaseFood extends Item {

    public BaseFood(FoodProperties food) {
        super(ItemIdContext.properties().food(food));
    }

    public BaseFood(FoodProperties food, Consumable consumable) {
        super(ItemIdContext.properties().food(food, consumable));
    }
}
