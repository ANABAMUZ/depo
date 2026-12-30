package com.efsane.mod;

import net.minecraft.entity.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;

public class CatHatItem extends Item implements Equipment {
    public CatHatItem(Settings settings) { super(settings); }

    @Override
    public EquipmentSlot getSlotType() { return EquipmentSlot.HEAD; }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        return equipAndSwap(this, world, user, hand);
    }

    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        if (!(world instanceof ServerWorld server) || !(entity instanceof PlayerEntity p)
                || p.getEquippedStack(EquipmentSlot.HEAD) != stack) return;
        if (p.age % 30 == 0) server.spawnParticles(ParticleTypes.NOTE, p.getX(), p.getEyeY() + 0.8, p.getZ(), 1, 0.2, 0.1, 0.2, 0);
        if (p.age % 120 == 0) world.playSound(null, p.getBlockPos(), SoundEvents.ENTITY_CAT_PURR, SoundCategory.PLAYERS, 0.6f, 1f);
    }
}
