package com.efsane.mod;

import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class HouseSackItem extends Item {
    public HouseSackItem(Settings settings) { super(settings); }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();
        PlayerEntity player = context.getPlayer();
        if (player == null || !player.getAbilities().allowModifyWorld) return ActionResult.PASS;
        if (world.isClient) return ActionResult.SUCCESS;
        BlockPos origin = context.getBlockPos().up();
        ItemStack stack = context.getStack();
        NbtCompound nbt = stack.getOrCreateNbt();

        if (!nbt.contains("ev")) {
            NbtList list = new NbtList();
            for (BlockPos pos : BlockPos.iterate(origin.add(-3, 0, -3), origin.add(3, 5, 3))) {
                BlockState state = world.getBlockState(pos);
                // sandik gibi esyali bloklar yerinde kalir, esya kaybolmaz
                if (state.isAir() || state.getHardness(world, pos) < 0 || !world.canPlayerModifyAt(player, pos)
                        || (state.hasBlockEntity() && !(state.getBlock() instanceof BedBlock))) continue;
                NbtCompound entry = new NbtCompound();
                entry.putLong("p", pos.subtract(origin).asLong());
                entry.put("s", NbtHelper.fromBlockState(state));
                list.add(entry);
            }
            if (list.isEmpty()) return ActionResult.FAIL;
            for (int i = 0; i < list.size(); i++) {
                BlockPos pos = origin.add(BlockPos.fromLong(list.getCompound(i).getLong("p")));
                world.setBlockState(pos, Blocks.AIR.getDefaultState(), 50);
            }
            nbt.put("ev", list);
            player.sendMessage(Text.literal("Ev çuvalda! Koymak için boş bir yere sağ tıkla."), true);
        } else {
            NbtList list = nbt.getList("ev", NbtElement.COMPOUND_TYPE);
            for (int i = 0; i < list.size(); i++) {
                BlockPos pos = origin.add(BlockPos.fromLong(list.getCompound(i).getLong("p")));
                if (!world.getBlockState(pos).isReplaceable() || !world.canPlayerModifyAt(player, pos)
                        || world.isOutOfHeightLimit(pos)) {
                    player.sendMessage(Text.literal("Burada yeterli boş yer yok."), true);
                    return ActionResult.FAIL;
                }
            }
            for (int i = 0; i < list.size(); i++) {
                NbtCompound entry = list.getCompound(i);
                BlockPos pos = origin.add(BlockPos.fromLong(entry.getLong("p")));
                world.setBlockState(pos, NbtHelper.toBlockState(
                        world.createCommandRegistryWrapper(RegistryKeys.BLOCK), entry.getCompound("s")), 18);
            }
            nbt.remove("ev");
        }
        return ActionResult.SUCCESS;
    }
}
