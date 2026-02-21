package org.kdvcs.canecraft.util.cap;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;
import java.util.function.Supplier;

public class FluidBottleCapProvider implements ICapabilityProvider {

    private final LazyOptional<IFluidHandlerItem> lazy;

    public FluidBottleCapProvider(ItemStack stack,
                                  int capacity,
                                  boolean isFilledBottle,
                                  @Nullable Supplier<FluidStack> defaultFluid,
                                  @Nullable java.util.function.Predicate<FluidStack> isFluidAllowed,
                                  Supplier<Item> emptyContainerItem) {
        this.lazy = LazyOptional.of(() -> new Handler(stack, capacity, isFilledBottle, defaultFluid, isFluidAllowed, emptyContainerItem));
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull net.minecraftforge.common.capabilities.Capability<T> cap,
                                                      @Nullable Direction side) {
        if (cap == ForgeCapabilities.FLUID_HANDLER_ITEM) return lazy.cast();
        return LazyOptional.empty();
    }

    private static class Handler implements IFluidHandlerItem {

        private static final String TAG = "Fluid";

        private final ItemStack container;
        private final int capacity;
        private final boolean isFilledBottle;
        private final Supplier<Item> emptyContainerItem;

        @Nullable
        private final Supplier<FluidStack> defaultFluid;

        @Nullable
        private final Predicate<FluidStack> isFluidAllowed;

        private Handler(ItemStack container,
                        int capacity,
                        boolean isFilledBottle,
                        @Nullable Supplier<FluidStack> defaultFluid,
                        @Nullable java.util.function.Predicate<FluidStack> isFluidAllowed,
                        Supplier<Item> emptyContainerItem) {
            this.container = container;
            this.capacity = capacity;
            this.isFilledBottle = isFilledBottle;
            this.defaultFluid = defaultFluid;
            this.isFluidAllowed = isFluidAllowed;
            this.emptyContainerItem = emptyContainerItem;

            if (isFilledBottle && defaultFluid != null) {
                CompoundTag tag = container.getOrCreateTag();
                if (!tag.contains(TAG)) {
                    FluidStack fs = defaultFluid.get();
                    if (!fs.isEmpty()) {
                        setFluid(new FluidStack(fs.getFluid(), capacity));
                    }
                }
            }
        }

        @Override
        public ItemStack getContainer() {
            if (isFilledBottle && getFluid().isEmpty()) {
                return new ItemStack(emptyContainerItem.get());
            }
            return container;
        }

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank == 0 ? getFluid() : FluidStack.EMPTY;
        }

        @Override
        public int getTankCapacity(int tank) {
            return capacity;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            if (tank != 0) return false;
            if (isFilledBottle) return false;
            if (stack.isEmpty()) return false;

            if (isFluidAllowed == null) return true;

            return isFluidAllowed.test(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (resource.isEmpty()) return 0;
            if (!isFluidValid(0, resource)) return 0;

            FluidStack cur = getFluid();
            if (!cur.isEmpty()) return 0;

            int accepted = Math.min(capacity, resource.getAmount());
            if (action.execute()) {
                setFluid(new FluidStack(resource.getFluid(), accepted));
            }
            return accepted;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            if (resource.isEmpty()) return FluidStack.EMPTY;

            FluidStack cur = getFluid();
            if (cur.isEmpty()) return FluidStack.EMPTY;
            if (!cur.getFluid().isSame(resource.getFluid())) return FluidStack.EMPTY;

            return drain(resource.getAmount(), action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            if (maxDrain <= 0) return FluidStack.EMPTY;

            FluidStack cur = getFluid();
            if (cur.isEmpty()) return FluidStack.EMPTY;

            int drained = Math.min(cur.getAmount(), maxDrain);
            FluidStack out = new FluidStack(cur.getFluid(), drained);

            if (action.execute()) {
                int left = cur.getAmount() - drained;
                if (left <= 0) {
                    setFluid(FluidStack.EMPTY);
                } else {
                    setFluid(new FluidStack(cur.getFluid(), left));
                }
            }
            return out;
        }

        private FluidStack getFluid() {
            CompoundTag tag = container.getTag();
            if (tag == null || !tag.contains(TAG)) return FluidStack.EMPTY;
            return FluidStack.loadFluidStackFromNBT(tag.getCompound(TAG));
        }

        private void setFluid(FluidStack fs) {
            if (fs.isEmpty()) {
                CompoundTag tag = container.getTag();
                if (tag != null) {
                    tag.remove(TAG);

                    if (tag.isEmpty()) {
                        container.setTag(null);
                    }
                }
                return;
            }

            CompoundTag tag = container.getOrCreateTag();
            tag.put(TAG, fs.writeToNBT(new CompoundTag()));
        }
    }
}