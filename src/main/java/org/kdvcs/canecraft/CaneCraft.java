package org.kdvcs.canecraft;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.kdvcs.canecraft.fluid.CaneCraftFluidTypes;
import org.kdvcs.canecraft.fluid.CaneCraftFluids;
import org.kdvcs.canecraft.init.*;
import org.slf4j.Logger;

@Mod(CaneCraft.MODID)
public class CaneCraft {

    public static final String MODID = "canecraft";
    private static final Logger LOGGER = LogUtils.getLogger();

    public CaneCraft() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        //registration area
        CaneCraftBlocks.register(modEventBus);
        CaneCraftBlockEntities.register(modEventBus);
        CaneCraftItems.register(modEventBus);
        CaneCraftCreativeModeTabs.register(modEventBus);
        CaneCraftMenuTypes.register(modEventBus);
        CaneCraftRecipes.register(modEventBus);

        CaneCraftFluids.register(modEventBus);
        CaneCraftFluidTypes.register(modEventBus);

        CaneCraftMessages.register();

        //end region

        modEventBus.addListener(this::commonSetup);
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {

        });
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {}
}
