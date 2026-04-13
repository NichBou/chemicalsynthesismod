package com.nicholas.chemicalsynthesismod.chemicals.fluids;

import com.nicholas.chemicalsynthesismod.ChemicalSynthesisMod;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;

public class DistilledWaterFluid {
    public static final IClientFluidTypeExtensions CLIENT_EXTENSIONS = new IClientFluidTypeExtensions() {
        private static final Identifier STILL_TEXTURE = Identifier.withDefaultNamespace("block/water_still");
        private static final Identifier FLOWING_TEXTURE = Identifier.withDefaultNamespace("block/water_flow");

        @Override
        public Identifier getStillTexture() {
            return STILL_TEXTURE;
        }

        @Override
        public Identifier getFlowingTexture() {
            return FLOWING_TEXTURE;
        }

        @Override
        public int getTintColor() {
            return 0xFFE0E8FF;
        }
    };
}
