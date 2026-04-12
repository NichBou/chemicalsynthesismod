package com.nicholas.chemicalsynthesismod.distilling;

import com.nicholas.chemicalsynthesismod.ModMenuTypes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;

public class DistillationMenu extends AbstractFurnaceMenu {
    public DistillationMenu(int containerId, Inventory playerInventory) {
        super(ModMenuTypes.DISTILLATION_MENU.get(), RecipeType.SMELTING, RecipePropertySet.FURNACE_INPUT, RecipeBookType.FURNACE, containerId, playerInventory);
    }

    public DistillationMenu(int id, Inventory playerInventory, AbstractFurnaceBlockEntity blockEntity, ContainerData data) {
        super(ModMenuTypes.DISTILLATION_MENU.get(), RecipeType.SMELTING, RecipePropertySet.FURNACE_INPUT, RecipeBookType.FURNACE, id, playerInventory, blockEntity, data);
    }
}
