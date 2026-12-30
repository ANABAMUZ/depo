package com.efsane.mod;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public class FatihEntity extends PathAwareEntity {
    private long nextGift;

    public FatihEntity(EntityType<? extends PathAwareEntity> type, World world) {
        super(type, world);
        setCustomName(Text.literal("Fatih Bey (Baldibaxk)"));
        setCustomNameVisible(true);
        setPersistent();
    }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        goalSelector.add(1, new WanderAroundFarGoal(this, 0.8));
        goalSelector.add(2, new LookAtEntityGoal(this, PlayerEntity.class, 8f));
        goalSelector.add(3, new LookAroundGoal(this));
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
        if (!getWorld().isClient) {
            swingHand(Hand.MAIN_HAND);
            if (getWorld().getTime() >= nextGift) {
                nextGift = getWorld().getTime() + 6000;
                player.getInventory().offerOrDrop(new ItemStack(Items.DIAMOND, 3));
                player.sendMessage(Text.literal("Fatih Bey sana 3 elmas hediye etti!"), true);
            } else {
                player.sendMessage(Text.literal("Fatih Bey sana el salladı."), true);
            }
        }
        return ActionResult.success(getWorld().isClient);
    }
}
