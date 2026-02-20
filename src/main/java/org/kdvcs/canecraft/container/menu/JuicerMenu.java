package org.kdvcs.canecraft.container.menu;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;
import org.kdvcs.canecraft.blockentity.JuicerBlockEntity;
import org.kdvcs.canecraft.init.CaneCraftBlocks;
import org.kdvcs.canecraft.init.CaneCraftMenuTypes;

public class JuicerMenu extends AbstractContainerMenu {

    public final JuicerBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    // ===== TE slots (must match BE) =====
    private static final int INPUT_SLOT = 0;
    private static final int CONTAINER_SLOT = 1;
    private static final int OUTPUT_CONTAINER_SLOT = 2;

    private static final int TE_SLOT_COUNT = 3;

    private FluidStack fluidStack;

    public JuicerMenu(int id, Inventory inv, FriendlyByteBuf extraData) {
        this(id, inv, inv.player.level().getBlockEntity(extraData.readBlockPos()), new SimpleContainerData(2));
    }

    public JuicerMenu(int id, Inventory inv, BlockEntity entity, ContainerData data) {
        super(CaneCraftMenuTypes.JUICER_MENU.get(), id);

        this.blockEntity = (JuicerBlockEntity) entity;
        this.level = inv.player.level();
        this.data = data;
        this.fluidStack = blockEntity.getFluidStack();

        // machine slots
        this.blockEntity.getCapability(ForgeCapabilities.ITEM_HANDLER).ifPresent(this::addMachineSlots);

        // player inventory
        addPlayerInventory(inv, 8, 92);
        addPlayerHotbar(inv, 8, 150);

        addDataSlots(data);
    }

    private void addMachineSlots(IItemHandler handler) {
        // input
        this.addSlot(new SlotItemHandler(handler, INPUT_SLOT, 26, 39));

        // container in
        this.addSlot(new SlotItemHandler(handler, CONTAINER_SLOT, 134, 19) {
            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });

        // container out (returned filled container)
        this.addSlot(new SlotItemHandler(handler, OUTPUT_CONTAINER_SLOT, 134, 58) {
            @Override
            public int getMaxStackSize() {
                return 1;
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
    }

    // ===== progress helpers =====
    public boolean isCrafting() {
        return data.get(0) > 0;
    }

    public int getScaledProgress() {
        int progress = data.get(0);
        int maxProgress = data.get(1);
        int arrowPixels = 30;
        return (maxProgress > 0 && progress > 0) ? progress * arrowPixels / maxProgress : 0;
    }

    // ===== vanilla slots =====
    private void addPlayerInventory(Inventory inv, int leftCol, int topRow) {
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlot(new Slot(inv, col + row * 9 + 9, leftCol + col * 18, topRow + row * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory inv, int leftCol, int topRow) {
        for (int col = 0; col < 9; ++col) {
            this.addSlot(new Slot(inv, col, leftCol + col * 18, topRow));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (slot == null || !slot.hasItem()) return ItemStack.EMPTY;

        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();

        final int TE_START = 0;
        final int TE_END = TE_START + TE_SLOT_COUNT; // now 3
        final int PLAYER_START = TE_END;
        final int PLAYER_END = PLAYER_START + 36;

        boolean isFluidContainer = stack.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM).isPresent()
                || stack.is(net.minecraft.world.item.Items.BUCKET);

        if (index < TE_END) {
            if (!this.moveItemStackTo(stack, PLAYER_START, PLAYER_END, true)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (isFluidContainer) {
                if (!this.moveItemStackTo(stack, CONTAINER_SLOT, CONTAINER_SLOT + 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (!this.moveItemStackTo(stack, INPUT_SLOT, INPUT_SLOT + 1, false)) {
                    return ItemStack.EMPTY;
                }
            }
        }

        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }

        slot.onTake(player, stack);
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()),
                player, CaneCraftBlocks.JUICER.get());
    }

    public JuicerBlockEntity getBlockEntity() {
        return this.blockEntity;
    }

    public void setFluid(FluidStack fluidStack) {
        this.fluidStack = fluidStack;
    }

    public FluidStack getFluidStack() {
        return blockEntity.getFluidStack();
    }
}