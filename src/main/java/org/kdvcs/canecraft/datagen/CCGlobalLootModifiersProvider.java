package org.kdvcs.canecraft.datagen;

import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.GlobalLootModifierProvider;
import org.kdvcs.canecraft.CaneCraft;

public class CCGlobalLootModifiersProvider extends GlobalLootModifierProvider {
    public CCGlobalLootModifiersProvider(PackOutput output) {
        super(output, CaneCraft.MODID);
    }

    @Override
    protected void start() {

    }
}
