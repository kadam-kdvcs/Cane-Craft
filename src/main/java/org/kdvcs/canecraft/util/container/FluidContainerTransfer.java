package org.kdvcs.canecraft.util.container;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.ItemStackHandler;

public final class FluidContainerTransfer {

    private FluidContainerTransfer() {}

    public static int containerToTankMove(
            ItemStackHandler inv,
            int inputSlot,
            int outputSlot,
            IFluidHandler tank,
            int maxPerTick
    ) {
        ItemStack stack = inv.getStackInSlot(inputSlot);
        if (stack.isEmpty()) return 0;

        if (!inv.getStackInSlot(outputSlot).isEmpty()) return 0;

        return stack.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM).map(handler -> {

            int space = getSpace(tank);
            if (space <= 0) return 0;

            int tryDrain = Math.min(space, maxPerTick);

            FluidStack sim = handler.drain(tryDrain, IFluidHandler.FluidAction.SIMULATE);
            if (sim.isEmpty() || !tank.isFluidValid(0, sim)) return 0;

            FluidStack drained = handler.drain(tryDrain, IFluidHandler.FluidAction.EXECUTE);
            if (drained.isEmpty()) return 0;

            int filled = tank.fill(drained, IFluidHandler.FluidAction.EXECUTE);
            if (filled <= 0) return 0;

            ItemStack newContainer = handler.getContainer().copy();

            inv.extractItem(inputSlot, 1, false);
            inv.setStackInSlot(outputSlot, newContainer);

            return filled;
        }).orElse(0);
    }

    public static int tankToContainerMove(
            ItemStackHandler inv,
            int inputSlot,
            int outputSlot,
            IFluidHandler tank,
            int maxPerTick
    ) {
        ItemStack stack = inv.getStackInSlot(inputSlot);
        if (stack.isEmpty()) return 0;

        if (!inv.getStackInSlot(outputSlot).isEmpty()) return 0;

        FluidStack tankFluid = tank.getFluidInTank(0);
        if (tankFluid.isEmpty()) return 0;

        return stack.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM).map(handler -> {

            int cap = handler.getTankCapacity(0);
            if (cap <= 0) return 0;

            int amount = Math.min(Math.min(cap, maxPerTick), tankFluid.getAmount());
            if (amount <= 0) return 0;

            FluidStack toFillSim = new FluidStack(tankFluid, amount);

            int acceptedSim = handler.fill(toFillSim, IFluidHandler.FluidAction.SIMULATE);
            if (acceptedSim <= 0) return 0;

            amount = acceptedSim;

            FluidStack canDrain = tank.drain(amount, IFluidHandler.FluidAction.SIMULATE);
            if (canDrain.isEmpty() || canDrain.getAmount() < amount) return 0;

            int filled = handler.fill(new FluidStack(tankFluid, amount), IFluidHandler.FluidAction.EXECUTE);
            if (filled < amount) return 0;

            FluidStack drained = tank.drain(amount, IFluidHandler.FluidAction.EXECUTE);
            if (drained.isEmpty() || drained.getAmount() < amount) return 0;

            ItemStack resultContainer = handler.getContainer().copy();

            inv.extractItem(inputSlot, 1, false);
            inv.setStackInSlot(outputSlot, resultContainer);

            return amount;
        }).orElse(0);
    }

    private static int getSpace(IFluidHandler tank) {
        int cap = tank.getTankCapacity(0);
        FluidStack cur = tank.getFluidInTank(0);
        int amt = cur.isEmpty() ? 0 : cur.getAmount();
        return Math.max(0, cap - amt);
    }
}