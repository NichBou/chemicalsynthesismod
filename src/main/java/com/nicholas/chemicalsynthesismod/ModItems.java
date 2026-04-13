package com.nicholas.chemicalsynthesismod;

import com.nicholas.chemicalsynthesismod.chemicals.calcium_carbonate.CalciumCarbonatePowderItem;
import com.nicholas.chemicalsynthesismod.distilling.SmallStillBlockItem;
import com.nicholas.chemicalsynthesismod.grinding.MortarAndPestleBlockItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ChemicalSynthesisMod.MOD_ID);

    public static final DeferredItem<CalciumCarbonatePowderItem> CALCIUM_CARBONATE_POWDER = ITEMS.registerItem("calcium_carbonate_powder", CalciumCarbonatePowderItem::new);

    // --- Block Items
    public static final DeferredItem<MortarAndPestleBlockItem> MORTAR_AND_PESTLE = ITEMS.registerItem("mortar_and_pestle", MortarAndPestleBlockItem::new);
    public static final DeferredItem<SmallStillBlockItem> SMALL_STILL_BLOCK_ITEM = ITEMS.registerItem("small_still", SmallStillBlockItem::new);


    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ChemicalSynthesisMod.MOD_ID);
    public static final Supplier<CreativeModeTab> CHEMICAL_SYNTHESIS_TAB = CREATIVE_MODE_TABS.register("chemical_synthesis_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup." + ChemicalSynthesisMod.MOD_ID + ".chemical_synthesis"))
            .icon(() -> new ItemStack(CALCIUM_CARBONATE_POWDER.get()))
            .displayItems((params, output) -> {
                output.accept(CALCIUM_CARBONATE_POWDER.get());
                output.accept(MORTAR_AND_PESTLE.get());
                output.accept(SMALL_STILL_BLOCK_ITEM.get());
                output.accept(ModFluids.DISTILLED_WATER_BUCKET.get());
            })
            .build());
}