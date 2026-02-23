package org.kdvcs.canecraft.client.color;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import org.kdvcs.canecraft.CaneCraft;
import org.kdvcs.canecraft.fluid.CaneCraftFluidTypes;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.ConcurrentHashMap;

@Mod.EventBusSubscriber(modid = CaneCraft.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class FluidTintCache {

    private static final Map<ResourceLocation, Integer> BY_STILL_TEXTURE = new ConcurrentHashMap<>();

    public static int getTintFromStill(ResourceLocation stillTextureRl) {
        return BY_STILL_TEXTURE.getOrDefault(stillTextureRl, 0xFFFFFFFF);
    }

    @SubscribeEvent
    public static void onRegisterReload(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(new PreparableReloadListener() {

            @Override
            public CompletableFuture<Void> reload(PreparationBarrier barrier,
                                                  ResourceManager rm,
                                                  ProfilerFiller prepProfiler,
                                                  ProfilerFiller applyProfiler,
                                                  Executor backgroundExecutor,
                                                  Executor gameExecutor) {

                return CompletableFuture.runAsync(() -> {
                    BY_STILL_TEXTURE.clear();

                    put(rm, CaneCraftFluidTypes.CANE_JUICE_STILL_RL);
                    put(rm, CaneCraftFluidTypes.CANE_SYRUP_STILL_RL);
                    put(rm, CaneCraftFluidTypes.MOLASSES_STILL_RL);

                }, backgroundExecutor).thenCompose(barrier::wait);
            }

            private void put(ResourceManager rm, ResourceLocation stillRl) {
                int argb = TextureAverageColor.computeAverageColor(rm, stillRl);
                BY_STILL_TEXTURE.put(stillRl, argb);
            }
        });
    }
}