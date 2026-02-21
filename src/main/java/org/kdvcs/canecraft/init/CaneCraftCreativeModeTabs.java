package org.kdvcs.canecraft.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import org.kdvcs.canecraft.CaneCraft;

public class CaneCraftCreativeModeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CaneCraft.MODID);

    public static final RegistryObject<CreativeModeTab> CANE_CRAFT = CREATIVE_MODE_TABS.register("cane_craft",
            () -> CreativeModeTab.builder().icon(() -> new ItemStack(CaneCraftItems.MOLASSES.get()))
                    .title(Component.translatable("tab.cane_craft"))
                    .displayItems((itemDisplayParameters, output) -> {

                        output.accept(CaneCraftItems.FLUID_BOTTLE.get());
                        output.accept(CaneCraftItems.MOLASSES.get());
                        output.accept(CaneCraftItems.BAGASSE.get());
                        output.accept(CaneCraftItems.BROWN_SUGAR.get());
                        output.accept(CaneCraftBlocks.JUICER.get());
                        output.accept(CaneCraftBlocks.BOILING_POT.get());

                    })
                    .build());


    public static void register(IEventBus eventBus){
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
