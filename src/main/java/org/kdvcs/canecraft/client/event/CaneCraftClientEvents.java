package org.kdvcs.canecraft.client.event;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.EntityRenderersEvent;
import org.kdvcs.canecraft.CaneCraft;
import org.kdvcs.canecraft.client.renderer.BoilingPotBlockEntityRenderer;
import org.kdvcs.canecraft.client.renderer.CanePeelingTableBlockEntityRenderer;
import org.kdvcs.canecraft.client.renderer.JuicerBlockEntityRenderer;
import org.kdvcs.canecraft.init.CaneCraftBlockEntities;

@Mod.EventBusSubscriber(modid = CaneCraft.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class CaneCraftClientEvents {

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(
                CaneCraftBlockEntities.JUICER_BE.get(),
                JuicerBlockEntityRenderer::new
        );
        event.registerBlockEntityRenderer(
                CaneCraftBlockEntities.BOILING_POT_BE.get(),
                BoilingPotBlockEntityRenderer::new
        );
        event.registerBlockEntityRenderer(
                CaneCraftBlockEntities.CANE_PEELING_TABLE_BE.get(),
                CanePeelingTableBlockEntityRenderer::new
        );
    }
}