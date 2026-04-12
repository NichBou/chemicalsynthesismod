package com.nicholas.chemicalsynthesismod;

import com.nicholas.chemicalsynthesismod.distilling.DistillationScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = ChemicalSynthesisMod.MOD_ID)
@Mod(value = ChemicalSynthesisMod.MOD_ID, dist = Dist.CLIENT)
public class ChemicalSynthesisModClient {
    public ChemicalSynthesisModClient(ModContainer container) {
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenuTypes.DISTILLATION_MENU.get(), DistillationScreen::new);
    }
}
