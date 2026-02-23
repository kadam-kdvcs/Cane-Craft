package org.kdvcs.canecraft.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.kdvcs.canecraft.init.CaneCraftBlockEntities;
import org.kdvcs.canecraft.init.CaneCraftItems;

public class CanePeelingTableBlockEntity extends BlockEntity {

    private static final String TAG_TOP = "TopItem";
    private static final String TAG_HAS_TOP = "HasTop";

    private ItemStack topItem = ItemStack.EMPTY;

    public CanePeelingTableBlockEntity(BlockPos pos, BlockState state) {
        super(CaneCraftBlockEntities.CANE_PEELING_TABLE_BE.get(), pos, state);
    }

    public ItemStack getTopItem() {
        return topItem;
    }

    public boolean hasTopItem() {
        return !topItem.isEmpty();
    }

    public boolean onUse(Player player, InteractionHand hand) {
        if (level == null) return false;

        ItemStack held = player.getItemInHand(hand);

        if (held.is(Items.SUGAR_CANE)) {
            if (!topItem.isEmpty()) return false;

            if (!player.getAbilities().instabuild) held.shrink(1);
            topItem = new ItemStack(Items.SUGAR_CANE, 1);

            setChanged();
            syncToClient();
            return true;
        }

        if (held.is(Items.SHEARS)) {
            if (!topItem.is(Items.SUGAR_CANE)) return false;

            topItem = new ItemStack(CaneCraftItems.PEELED_SUGAR_CANE.get(), 1);

            if (!player.getAbilities().instabuild) {
                held.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
            }

            setChanged();
            syncToClient();
            return true;
        }

        if (held.isEmpty()) {
            if (topItem.isEmpty()) return false;

            ItemStack give = topItem.copy();
            topItem = ItemStack.EMPTY;

            if (!player.addItem(give)) player.drop(give, false);

            setChanged();
            syncToClient();
            return true;
        }

        return false;
    }

    private void syncToClient() {
        if (!(level instanceof ServerLevel sl)) return;

        BlockState st = getBlockState();

        sl.sendBlockUpdated(worldPosition, st, st, 3);
        sl.getChunkSource().blockChanged(worldPosition);

        var pkt = getUpdatePacket();
        if (pkt == null) return;

        ChunkPos cp = new ChunkPos(worldPosition);
        for (ServerPlayer sp : sl.getChunkSource().chunkMap.getPlayers(cp, false)) {
            sp.connection.send(pkt);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        tag.putBoolean(TAG_HAS_TOP, !topItem.isEmpty());
        if (!topItem.isEmpty()) {
            tag.put(TAG_TOP, topItem.save(new CompoundTag()));
        }
        super.saveAdditional(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        boolean hasTop = tag.getBoolean(TAG_HAS_TOP);
        topItem = (hasTop && tag.contains(TAG_TOP))
                ? ItemStack.of(tag.getCompound(TAG_TOP))
                : ItemStack.EMPTY;
    }

    public void dropTopItem() {
        if (level == null || level.isClientSide()) return;
        if (topItem.isEmpty()) return;

        Containers.dropItemStack(level,
                worldPosition.getX() + 0.5,
                worldPosition.getY() + 0.8,
                worldPosition.getZ() + 0.5,
                topItem.copy()
        );

        topItem = ItemStack.EMPTY;
        setChanged();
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
}