package org.kdvcs.canecraft.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.RandomSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.kdvcs.canecraft.container.menu.JuicerMenu;
import org.kdvcs.canecraft.init.CaneCraftBlockEntities;
import org.kdvcs.canecraft.init.CaneCraftMessages;
import org.kdvcs.canecraft.networking.packet.JuicerSyncS2CPacket;
import org.kdvcs.canecraft.recipe.JuicerRecipe;
import org.kdvcs.canecraft.util.container.InventoryDrops;

import java.util.Optional;

public class JuicerBlockEntity extends BlockEntity implements MenuProvider {

    // slots
    private static final int INPUT_SLOT = 0;
    private static final int CONTAINER_SLOT = 1;
    private static final int OUTPUT_CONTAINER_SLOT = 2;

    private boolean clientWasWorking = false;
    private float spinBase = 0f;
    private static final float SPIN_SPEED_DEG_PER_TICK = 18f;

    public float getClientSpin(float partialTick) {
        if (level == null) return spinBase;

        boolean working = getBlockState().getValue(org.kdvcs.canecraft.block.entity.JuicerBlock.WORKING);
        if (!working) return spinBase;

        float t = (float) (level.getGameTime() + partialTick);
        return spinBase + t * SPIN_SPEED_DEG_PER_TICK;
    }

    private final ItemStackHandler itemHandler = new ItemStackHandler(3) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            syncToClient();
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            if (slot == INPUT_SLOT) return true;

            if (slot == CONTAINER_SLOT) {
                return stack.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM).isPresent()
                        || stack.is(Items.BUCKET);
            }

            if (slot == OUTPUT_CONTAINER_SLOT) return false;

            return false;
        }

        @Override
        public int getSlotLimit(int slot) {
            if (slot == CONTAINER_SLOT || slot == OUTPUT_CONTAINER_SLOT) return 1;
            return super.getSlotLimit(slot);
        }
    };

    private LazyOptional<IItemHandler> lazyItemHandler = LazyOptional.empty();
    private LazyOptional<IFluidHandler> lazyFluidHandler = LazyOptional.empty();

    // tank
    private final FluidTank TANK = new FluidTank(4000) {
        @Override
        protected void onContentsChanged() {
            setChanged();
            if (level != null && !level.isClientSide()) {
                CaneCraftMessages.sendToClients(new JuicerSyncS2CPacket(getFluid(), worldPosition));
            }
        }

        @Override
        public boolean isFluidValid(FluidStack stack) {
            return true;
        }
    };

    private int progress = 0;
    private int maxProgress = 78;

    private int lastInputHash = 0;
    private boolean hasLastInputHash = false;

    protected final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> progress;
                case 1 -> maxProgress;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            if (index == 0) progress = value;
            if (index == 1) maxProgress = value;
        }

        @Override
        public int getCount() {
            return 2;
        }
    };

    public JuicerBlockEntity(BlockPos pos, BlockState state) {
        super(CaneCraftBlockEntities.JUICER_BE.get(), pos, state);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.canecraft.juicer");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        if (level != null && !level.isClientSide()) {
            CaneCraftMessages.sendToClients(new JuicerSyncS2CPacket(getFluidStack(), worldPosition));
        }
        return new JuicerMenu(id, inventory, this, data);
    }

    public void drops() {
        InventoryDrops.dropAll(this.level, this.worldPosition, this.itemHandler);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        lazyItemHandler = LazyOptional.of(() -> itemHandler);
        lazyFluidHandler = LazyOptional.of(() -> TANK);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        lazyItemHandler.invalidate();
        lazyFluidHandler.invalidate();
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) return lazyItemHandler.cast();
        if (cap == ForgeCapabilities.FLUID_HANDLER) return lazyFluidHandler.cast();
        return super.getCapability(cap, side);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        tag.put("inventory", itemHandler.serializeNBT());
        tag.put("tank", TANK.writeToNBT(new CompoundTag()));

        tag.putInt("progress", progress);
        tag.putInt("maxProgress", maxProgress);
        tag.putInt("lastInputHash", lastInputHash);
        tag.putBoolean("hasLastInputHash", hasLastInputHash);

        super.saveAdditional(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        itemHandler.deserializeNBT(tag.getCompound("inventory"));
        TANK.readFromNBT(tag.getCompound("tank"));

        progress = tag.getInt("progress");
        maxProgress = tag.getInt("maxProgress");
        lastInputHash = tag.getInt("lastInputHash");
        hasLastInputHash = tag.getBoolean("hasLastInputHash");
    }

    public void tick(Level level, BlockPos pos, BlockState state) {

        if (level.isClientSide()) {
            boolean working = state.getValue(org.kdvcs.canecraft.block.entity.JuicerBlock.WORKING);

            if (working && !clientWasWorking) {
                float t = (float) level.getGameTime();
                float currentAngle = spinBase;
                spinBase = currentAngle - t * SPIN_SPEED_DEG_PER_TICK;
            } else if (!working && clientWasWorking) {
                float t = (float) level.getGameTime();
                spinBase = spinBase + t * SPIN_SPEED_DEG_PER_TICK;
            }

            clientWasWorking = working;

            if (working) spawnItemCrushParticlesClient();
            return;
        }

        Optional<JuicerRecipe> recipeOpt = getCurrentRecipe();
        boolean workingNow = false;

        if (recipeOpt.isEmpty()) {
            hasLastInputHash = false;
            if (progress != 0) progress = 0;

            tankToContainer(CONTAINER_SLOT, OUTPUT_CONTAINER_SLOT, 1000);
            setChanged(level, pos, state);
        } else {
            JuicerRecipe recipe = recipeOpt.get();

            int h = computeInputHash();
            if (!hasLastInputHash || h != lastInputHash) {
                hasLastInputHash = true;
                lastInputHash = h;
                progress = 0;
            }

            maxProgress = Math.max(1, recipe.getMaxProgress());

            if (canProceed(recipe)) {
                workingNow = true;
                progress++;

                if (progress >= maxProgress) {
                    craft(recipe);
                    progress = 0;
                    hasLastInputHash = false;
                    syncToClient();
                }
            }

            tankToContainer(CONTAINER_SLOT, OUTPUT_CONTAINER_SLOT, 1000);
            setChanged(level, pos, state);
        }

        boolean workingOld = state.getValue(org.kdvcs.canecraft.block.entity.JuicerBlock.WORKING);
        if (workingOld != workingNow) {
            level.setBlock(pos, state.setValue(org.kdvcs.canecraft.block.entity.JuicerBlock.WORKING, workingNow), 3);
        }
    }

    private Optional<JuicerRecipe> getCurrentRecipe() {
        if (level == null) return Optional.empty();

        ItemStack in = itemHandler.getStackInSlot(INPUT_SLOT);
        if (in.isEmpty()) return Optional.empty();

        SimpleContainer c = new SimpleContainer(1);
        c.setItem(0, in);

        return level.getRecipeManager().getRecipeFor(JuicerRecipe.Type.INSTANCE, c, level);
    }

    private int computeInputHash() {
        ItemStack in = itemHandler.getStackInSlot(INPUT_SLOT);
        if (in.isEmpty()) return 0;

        int itemId = Item.getId(in.getItem());
        int nbt = in.hasTag() ? in.getTag().hashCode() : 0;

        return 31 * itemId + nbt;
    }

    private boolean canProceed(JuicerRecipe recipe) {
        ItemStack input = itemHandler.getStackInSlot(INPUT_SLOT);
        if (input.getCount() < recipe.ingredient.count) return false;

        FluidStack out = recipe.getFluid();
        if (out.isEmpty()) return false;
        if (TANK.getSpace() < out.getAmount()) return false;

        FluidStack cur = TANK.getFluid();
        return cur.isEmpty() || cur.getFluid().isSame(out.getFluid());
    }

    private void craft(JuicerRecipe recipe) {
        itemHandler.extractItem(INPUT_SLOT, recipe.ingredient.count, false);
        TANK.fill(recipe.getFluid(), IFluidHandler.FluidAction.EXECUTE);
    }

    private void tankToContainer(int containerSlot, int outputSlot, int perOp) {
        ItemStack inContainer = itemHandler.getStackInSlot(containerSlot);
        if (inContainer.isEmpty()) return;

        ItemStack outSlotStack = itemHandler.getStackInSlot(outputSlot);
        if (!outSlotStack.isEmpty()) {
            return;
        }

        inContainer.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM).ifPresent(handler -> {
            FluidStack available = TANK.getFluid();
            if (available.isEmpty()) return;

            FluidStack toFill = new FluidStack(available, Math.min(perOp, available.getAmount()));
            int accepted = handler.fill(toFill, IFluidHandler.FluidAction.SIMULATE);
            if (accepted <= 0) return;

            FluidStack drained = TANK.drain(accepted, IFluidHandler.FluidAction.EXECUTE);
            if (drained.isEmpty()) return;

            int filled = handler.fill(drained, IFluidHandler.FluidAction.EXECUTE);
            if (filled <= 0) {
                TANK.fill(drained, IFluidHandler.FluidAction.EXECUTE);
                return;
            }

            ItemStack resultContainer = handler.getContainer();

            ItemStack remainderSim = itemHandler.insertItem(outputSlot, resultContainer.copy(), true);
            if (!remainderSim.isEmpty()) {
                TANK.fill(new FluidStack(drained.getFluid(), filled), IFluidHandler.FluidAction.EXECUTE);
                return;
            }

            itemHandler.insertItem(outputSlot, resultContainer.copy(), false);
            itemHandler.setStackInSlot(containerSlot, ItemStack.EMPTY);
        });
    }

    public ItemStackHandler getItemHandler() {
        return itemHandler;
    }

    public FluidStack getFluidStack() {
        return TANK.getFluid();
    }

    public void setFluid(FluidStack stack) {
        TANK.setFluid(stack);
    }

    private void syncToClient() {
        if (level == null || level.isClientSide()) return;
        BlockState st = getBlockState();
        level.sendBlockUpdated(worldPosition, st, st, 3);
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag);
        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        load(tag);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt) {
        CompoundTag tag = pkt.getTag();
        if (tag != null) load(tag);
    }

    private void spawnItemCrushParticlesClient() {
        if (level == null) return;

        ItemStack stack = itemHandler.getStackInSlot(INPUT_SLOT);
        if (stack.isEmpty()) return;

        if ((level.getGameTime() % 3) != 0) return;

        RandomSource r = level.getRandom();

        double x = worldPosition.getX() + 0.5;
        double y = worldPosition.getY() + (15.0 / 16.0);
        double z = worldPosition.getZ() + 0.5;

        double vx = (r.nextDouble() - 0.5) * 0.10;
        double vy = r.nextDouble() * 0.06;
        double vz = (r.nextDouble() - 0.5) * 0.10;

        level.addParticle(new ItemParticleOption(ParticleTypes.ITEM, stack), x, y, z, vx, vy, vz);
    }
}