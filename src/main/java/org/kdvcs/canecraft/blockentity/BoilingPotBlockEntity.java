package org.kdvcs.canecraft.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.kdvcs.canecraft.init.CaneCraftBlockEntities;
import org.kdvcs.canecraft.recipe.BoilingPotRecipe;
import org.kdvcs.canecraft.util.container.InventoryDrops;

public class BoilingPotBlockEntity extends BlockEntity {

    public static final int OUTPUT_SLOT = 0;

    private ItemStack processingItem = ItemStack.EMPTY;
    private ItemStack clientItem = ItemStack.EMPTY;

    private boolean processing = false;
    private boolean processingPaused = false;
    private BoilingPotRecipe.HeatType processingHeat = BoilingPotRecipe.HeatType.NONE;

    private int progress = 0;
    private int maxProgress = 200;

    private FluidStack processingFrom = FluidStack.EMPTY;
    private FluidStack processingTo = FluidStack.EMPTY;

    private FluidStack clientFrom = FluidStack.EMPTY;
    private FluidStack clientTo = FluidStack.EMPTY;

    private long clientAnimStartTime = 0L;
    private long clientPausedAtTime = 0L;
    private long clientTotalPausedTicks = 0L;

    public static final int TANK_CAPACITY = 1000;

    private final ItemStackHandler items = new ItemStackHandler(1) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            syncToClient();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return false;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 64;
        }
    };

    private LazyOptional<IItemHandler> lazyItems = LazyOptional.empty();

    private final FluidTank INPUT = new FluidTank(TANK_CAPACITY) {
        @Override
        protected void onContentsChanged() {
            setChanged();
            syncToClient();
        }

        @Override
        public boolean isFluidValid(FluidStack stack) {
            return true;
        }
    };

    private final FluidTank OUTPUT = new FluidTank(TANK_CAPACITY) {
        @Override
        protected void onContentsChanged() {
            setChanged();
            syncToClient();
        }

        @Override
        public boolean isFluidValid(FluidStack stack) {
            return true;
        }
    };

    private LazyOptional<IFluidHandler> lazyFluid = LazyOptional.empty();

    public BoilingPotBlockEntity(BlockPos pos, BlockState state) {
        super(CaneCraftBlockEntities.BOILING_POT_BE.get(), pos, state);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        lazyFluid = LazyOptional.of(() -> handler);
        lazyItems = LazyOptional.of(() -> items);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        lazyFluid.invalidate();
        lazyItems.invalidate();
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.FLUID_HANDLER) return lazyFluid.cast();
        if (cap == ForgeCapabilities.ITEM_HANDLER) return lazyItems.cast();
        return super.getCapability(cap, side);
    }

    private final IFluidHandler handler = new IFluidHandler() {
        @Override
        public int getTanks() {
            return 2;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank == 0 ? INPUT.getFluid() : OUTPUT.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return TANK_CAPACITY;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 0 && INPUT.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (resource.isEmpty()) return 0;

            if (processing) return 0;
            if (!OUTPUT.isEmpty()) return 0;

            return INPUT.fill(resource, action);
        }

        private boolean canDrainInputNow() {
            if (level == null) return false;

            if (processing) return false;

            if (!OUTPUT.isEmpty()) return false;
            if (INPUT.isEmpty()) return false;

            BoilingPotRecipe.HeatType heat = getHeatType(level, worldPosition);
            if (heat == BoilingPotRecipe.HeatType.NONE) return true;

            if (INPUT.getFluidAmount() != TANK_CAPACITY) return true;

            BoilingPotRecipe recipe = findRecipe(INPUT.getFluid(), heat);
            return recipe == null;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            if (resource.isEmpty()) return FluidStack.EMPTY;

            FluidStack out = OUTPUT.drain(resource, action);
            if (!out.isEmpty()) return out;

            if (canDrainInputNow()) {
                return INPUT.drain(resource, action);
            }

            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            if (maxDrain <= 0) return FluidStack.EMPTY;

            FluidStack out = OUTPUT.drain(maxDrain, action);
            if (!out.isEmpty()) return out;

            if (canDrainInputNow()) {
                return INPUT.drain(maxDrain, action);
            }

            return FluidStack.EMPTY;
        }
    };

    public void drops() {
        InventoryDrops.dropAll(this.level, this.worldPosition, this.items);
    }

    public int getTankCapacity() {
        return TANK_CAPACITY;
    }

    public FluidStack getInputFluid() {
        return INPUT.getFluid();
    }

    public FluidStack getOutputFluid() {
        return OUTPUT.getFluid();
    }

    public FluidStack getClientRenderFrom() {
        return processing ? clientFrom : (OUTPUT.isEmpty() ? INPUT.getFluid() : OUTPUT.getFluid());
    }

    public FluidStack getClientRenderTo() {
        return processing ? clientTo : FluidStack.EMPTY;
    }

    public float getClientBlend(float partialTick) {
        if (!processing) return 0f;
        if (maxProgress <= 0) return 0f;
        if (level == null) return 0f;

        long now = level.getGameTime();

        long pausedExtra = 0L;
        if (processingPaused) {
            pausedExtra = Math.max(0L, now - clientPausedAtTime);
        }

        float elapsed = (float) ((now - clientAnimStartTime) - clientTotalPausedTicks - pausedExtra);
        if (!processingPaused) elapsed += partialTick;

        float t = elapsed / (float) maxProgress;
        if (t < 0f) t = 0f;
        if (t > 1f) t = 1f;
        return t;
    }

    public boolean interactFluid(PlayerLike player, ItemStack held) {
        if (level == null) return false;
        return FluidUtil.interactWithFluidHandler(player.asPlayer(), player.asHand(), level, worldPosition, null);
    }

    public interface PlayerLike {
        Player asPlayer();
        InteractionHand asHand();
    }

    public void tick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide()) return;

        BoilingPotRecipe.HeatType heat = getHeatType(level, pos);

        if (!processing) {
            if (heat != BoilingPotRecipe.HeatType.NONE
                    && OUTPUT.isEmpty()
                    && INPUT.getFluidAmount() == TANK_CAPACITY) {

                BoilingPotRecipe recipe = findRecipe(INPUT.getFluid(), heat);
                if (recipe != null) {
                    startProcessing(recipe, heat);
                    setChanged(level, pos, state);
                    syncToClient();
                }
            }
            return;
        }

        boolean canRunNow = true;
        if (heat == BoilingPotRecipe.HeatType.NONE) canRunNow = false;
        if (heat != processingHeat) canRunNow = false;
        if (!canInsertOutputItem(processingItem)) canRunNow = false;

        if (!canRunNow) {
            if (!processingPaused) {
                processingPaused = true;
                setChanged(level, pos, state);
                syncToClient();
            }
            return;
        }

        if (processingPaused) {
            processingPaused = false;
            setChanged(level, pos, state);
            syncToClient();
        }

        progress++;
        if (progress >= maxProgress) {
            finishProcessing();
            syncToClient();
        }

        setChanged(level, pos, state);
    }

    private void startProcessing(BoilingPotRecipe recipe, BoilingPotRecipe.HeatType heat) {
        processing = true;
        processingPaused = false;
        processingHeat = heat;

        progress = 0;
        maxProgress = Math.max(1, recipe.getMaxProgress());

        processingFrom = recipe.getFrom().copy();
        processingTo = recipe.getTo().copy();
        processingItem = recipe.getOutputItem().copy();

        clientFrom = processingFrom.copy();
        clientTo = processingTo.copy();
        clientItem = processingItem.copy();
    }

    private void finishProcessing() {
        INPUT.setFluid(FluidStack.EMPTY);
        OUTPUT.setFluid(processingTo.copy());

        insertOutputItem(processingItem);

        processing = false;
        processingPaused = false;
        processingHeat = BoilingPotRecipe.HeatType.NONE;

        progress = 0;

        processingFrom = FluidStack.EMPTY;
        processingTo = FluidStack.EMPTY;
        processingItem = ItemStack.EMPTY;

        clientFrom = FluidStack.EMPTY;
        clientTo = FluidStack.EMPTY;
        clientItem = ItemStack.EMPTY;
    }

    private static BoilingPotRecipe.HeatType getHeatType(Level level, BlockPos pos) {
        BlockPos below = pos.below();
        BlockState bs = level.getBlockState(below);

        if (bs.is(Blocks.CAMPFIRE)) {
            return bs.getValue(CampfireBlock.LIT) ? BoilingPotRecipe.HeatType.CAMPFIRE : BoilingPotRecipe.HeatType.NONE;
        }
        if (bs.is(Blocks.SOUL_CAMPFIRE)) {
            return bs.getValue(CampfireBlock.LIT) ? BoilingPotRecipe.HeatType.SOUL_CAMPFIRE : BoilingPotRecipe.HeatType.NONE;
        }
        return BoilingPotRecipe.HeatType.NONE;
    }

    private @Nullable BoilingPotRecipe findRecipe(FluidStack inputFull, BoilingPotRecipe.HeatType heat) {
        if (level == null) return null;
        if (inputFull.isEmpty()) return null;
        if (inputFull.getAmount() != TANK_CAPACITY) return null;

        RecipeManager rm = level.getRecipeManager();
        for (BoilingPotRecipe r : rm.getAllRecipesFor(BoilingPotRecipe.Type.INSTANCE)) {
            if (r.matches(inputFull, heat)) return r;
        }
        return null;
    }

    private void syncToClient() {
        if (level == null || level.isClientSide()) return;
        BlockState st = getBlockState();
        level.sendBlockUpdated(worldPosition, st, st, 3);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        tag.put("input", INPUT.writeToNBT(new CompoundTag()));
        tag.put("output", OUTPUT.writeToNBT(new CompoundTag()));
        tag.put("items", items.serializeNBT());

        tag.putBoolean("processing", processing);
        tag.putBoolean("processingPaused", processingPaused);
        tag.putInt("processingHeat", processingHeat.ordinal());

        tag.putInt("progress", progress);
        tag.putInt("maxProgress", maxProgress);

        if (!processingItem.isEmpty()) tag.put("processingItem", processingItem.save(new CompoundTag()));
        if (!clientItem.isEmpty()) tag.put("clientItem", clientItem.save(new CompoundTag()));

        if (!processingFrom.isEmpty()) tag.put("processingFrom", processingFrom.writeToNBT(new CompoundTag()));
        if (!processingTo.isEmpty()) tag.put("processingTo", processingTo.writeToNBT(new CompoundTag()));

        if (!clientFrom.isEmpty()) tag.put("clientFrom", clientFrom.writeToNBT(new CompoundTag()));
        if (!clientTo.isEmpty()) tag.put("clientTo", clientTo.writeToNBT(new CompoundTag()));

        super.saveAdditional(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        INPUT.readFromNBT(tag.getCompound("input"));
        OUTPUT.readFromNBT(tag.getCompound("output"));
        if (tag.contains("items")) items.deserializeNBT(tag.getCompound("items"));

        processing = tag.getBoolean("processing");
        processingPaused = tag.getBoolean("processingPaused");

        int h = tag.getInt("processingHeat");
        processingHeat = (h >= 0 && h < BoilingPotRecipe.HeatType.values().length)
                ? BoilingPotRecipe.HeatType.values()[h]
                : BoilingPotRecipe.HeatType.NONE;

        progress = tag.getInt("progress");
        maxProgress = tag.getInt("maxProgress");

        processingItem = tag.contains("processingItem") ? ItemStack.of(tag.getCompound("processingItem")) : ItemStack.EMPTY;
        clientItem = tag.contains("clientItem") ? ItemStack.of(tag.getCompound("clientItem")) : ItemStack.EMPTY;

        processingFrom = tag.contains("processingFrom") ? FluidStack.loadFluidStackFromNBT(tag.getCompound("processingFrom")) : FluidStack.EMPTY;
        processingTo = tag.contains("processingTo") ? FluidStack.loadFluidStackFromNBT(tag.getCompound("processingTo")) : FluidStack.EMPTY;

        clientFrom = tag.contains("clientFrom") ? FluidStack.loadFluidStackFromNBT(tag.getCompound("clientFrom")) : FluidStack.EMPTY;
        clientTo = tag.contains("clientTo") ? FluidStack.loadFluidStackFromNBT(tag.getCompound("clientTo")) : FluidStack.EMPTY;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        boolean prevProcessing = this.processing;
        boolean prevPaused = this.processingPaused;

        load(tag);

        if (level != null && level.isClientSide()) {
            long now = level.getGameTime();

            if (!prevProcessing && this.processing) {
                clientAnimStartTime = now;
                clientTotalPausedTicks = 0L;
                clientPausedAtTime = 0L;
            }

            if (prevProcessing && !this.processing) {
                clientAnimStartTime = 0L;
                clientTotalPausedTicks = 0L;
                clientPausedAtTime = 0L;
            }

            if (!prevPaused && this.processingPaused) {
                clientPausedAtTime = now;
            }

            if (prevPaused && !this.processingPaused) {
                clientTotalPausedTicks += Math.max(0L, now - clientPausedAtTime);
                clientPausedAtTime = 0L;
            }
        }
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt) {
        CompoundTag tag = pkt.getTag();
        if (tag != null) {
            handleUpdateTag(tag);
        }
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag);
        return tag;
    }

    public FluidStack getClientPreviewTo() {
        if (processing) return FluidStack.EMPTY;
        if (!OUTPUT.isEmpty()) return FluidStack.EMPTY;
        if (INPUT.getFluidAmount() != TANK_CAPACITY) return FluidStack.EMPTY;
        if (level == null) return FluidStack.EMPTY;

        BoilingPotRecipe.HeatType heat = getHeatType(level, worldPosition);
        if (heat == BoilingPotRecipe.HeatType.NONE) return FluidStack.EMPTY;

        BoilingPotRecipe recipe = findRecipe(INPUT.getFluid(), heat);
        return recipe == null ? FluidStack.EMPTY : recipe.getTo().copy();
    }

    private boolean canInsertOutputItem(ItemStack stack) {
        if (stack.isEmpty()) return true;
        ItemStack cur = items.getStackInSlot(OUTPUT_SLOT);
        if (cur.isEmpty()) return true;
        if (!ItemStack.isSameItemSameTags(cur, stack)) return false;
        int max = Math.min(cur.getMaxStackSize(), items.getSlotLimit(OUTPUT_SLOT));
        return cur.getCount() + stack.getCount() <= max;
    }

    private void insertOutputItem(ItemStack stack) {
        if (stack.isEmpty()) return;
        ItemStack cur = items.getStackInSlot(OUTPUT_SLOT);
        if (cur.isEmpty()) {
            items.setStackInSlot(OUTPUT_SLOT, stack.copy());
        } else {
            ItemStack merged = cur.copy();
            merged.grow(stack.getCount());
            items.setStackInSlot(OUTPUT_SLOT, merged);
        }
    }

    public ItemStack getOutputItem() {
        return items.getStackInSlot(OUTPUT_SLOT);
    }

    public ItemStack getClientRenderItem() {
        if (processing) return clientItem;
        return getOutputItem();
    }

    public boolean onUse(Player player, InteractionHand hand) {
        if (level == null) return false;

        ItemStack held = player.getItemInHand(hand);

        if (!held.isEmpty()) {
            return FluidUtil.interactWithFluidHandler(player, hand, level, worldPosition, null);
        }

        ItemStack out = items.getStackInSlot(OUTPUT_SLOT);
        if (!out.isEmpty()) {
            ItemStack give = out.copy();
            items.setStackInSlot(OUTPUT_SLOT, ItemStack.EMPTY);

            if (!player.addItem(give)) {
                player.drop(give, false);
            }
            setChanged();
            syncToClient();
            return true;
        }

        return false;
    }
}