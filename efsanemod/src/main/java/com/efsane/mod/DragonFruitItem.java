package com.efsane.mod;

import net.minecraft.entity.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import net.minecraft.text.Text;

public class DragonFruitItem extends Item {
    public DragonFruitItem(Settings settings) { super(settings); }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        if (!world.isClient && user instanceof PlayerEntity p) {
            p.addCommandTag("efsane_ejder");
            p.sendMessage(Text.literal("Ejderha gücü aktif! R: ateş topu, G: ejder sıçrayışı"), false);
        }
        return super.finishUsing(stack, world, user);
    }
}
