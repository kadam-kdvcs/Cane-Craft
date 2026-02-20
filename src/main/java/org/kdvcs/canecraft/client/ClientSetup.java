package org.kdvcs.canecraft.client;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.kdvcs.canecraft.CaneCraft;
import org.kdvcs.canecraft.container.screen.JuicerScreen;
import org.kdvcs.canecraft.init.CaneCraftBlocks;
import org.kdvcs.canecraft.init.CaneCraftMenuTypes;

@Mod.EventBusSubscriber(modid = CaneCraft.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {

        //register screens / keybindings here..
        registerScreens();

        event.enqueueWork(() -> {
            //custom renders
            ItemBlockRenderTypes.setRenderLayer(
                    CaneCraftBlocks.JUICER.get(),
                    RenderType.cutout()
            );
        });
    }

    private static void registerScreens() {
        MenuScreens.register(CaneCraftMenuTypes.JUICER_MENU.get(), JuicerScreen::new);
    }
}
