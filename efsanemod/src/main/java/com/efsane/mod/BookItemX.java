package com.efsane.mod;

import net.minecraft.entity.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class BookItemX extends Item {
    public BookItemX(Settings settings) { super(settings); }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        if (world.isClient) EfsaneMod.openBook.run();
        return TypedActionResult.success(user.getStackInHand(hand), world.isClient);
    }
}
