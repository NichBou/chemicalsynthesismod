package com.nicholas.chemicalsynthesismod;

import com.nicholas.chemicalsynthesismod.grinding.MortarAndPestleBlockItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ChemicalSynthesisMod.MOD_ID);

    public static final DeferredItem<MortarAndPestleBlockItem> MORTAR_AND_PESTLE = ITEMS.registerItem("mortar_and_pestle", MortarAndPestleBlockItem::new);
}