package com.nicholas.chemicalsynthesismod;

import com.nicholas.chemicalsynthesismod.distilling.DistillationMenu;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENU_TYPES = DeferredRegister.create(Registries.MENU, ChemicalSynthesisMod.MOD_ID);

    public static final Supplier<MenuType<DistillationMenu>> DISTILLATION_MENU = MENU_TYPES.register("distillation_menu", () -> new MenuType<>(DistillationMenu::new, FeatureFlags.DEFAULT_FLAGS));
}
