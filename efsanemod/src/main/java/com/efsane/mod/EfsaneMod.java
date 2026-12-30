package com.efsane.mod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.enums.BedPart;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.item.*;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class EfsaneMod implements ModInitializer {
    public static Runnable openBook = () -> {};

    public static final EntityType<FatihEntity> FATIH = Registry.register(Registries.ENTITY_TYPE, id("fatih"),
            FabricEntityTypeBuilder.create(SpawnGroup.CREATURE, FatihEntity::new)
                    .dimensions(EntityDimensions.fixed(0.6f, 1.95f)).build());

    public static Identifier id(String path) { return new Identifier("efsane", path); }

    private static Item reg(String name, Item item) { return Registry.register(Registries.ITEM, id(name), item); }

    @Override
    public void onInitialize() {
        Item book = reg("kitap", new BookItemX(new Item.Settings().maxCount(1)));
        Item cat = reg("kedi", new CatHatItem(new Item.Settings().maxCount(1)));
        Item fruit = reg("ejder_meyvesi", new DragonFruitItem(new Item.Settings().food(
                new FoodComponent.Builder().hunger(6).saturationModifier(0.8f).alwaysEdible().build())));
        Item sack = reg("ev_cuvali", new HouseSackItem(new Item.Settings().maxCount(1)));
        Item wand = reg("portal_asasi", new PortalWandItem(new Item.Settings().maxCount(1)));
        Item egg = reg("fatih_yumurtasi", new SpawnEggItem(FATIH, 0x1e63d6, 0xf2c29b, new Item.Settings()));
        FabricDefaultAttributeRegistry.register(FATIH, FatihEntity.createMobAttributes());

        Registry.register(Registries.ITEM_GROUP, id("grup"), FabricItemGroup.builder()
                .icon(() -> new ItemStack(fruit))
                .displayName(Text.literal("Efsane Mod"))
                .entries((context, entries) -> {
                    for (Item item : new Item[]{book, cat, fruit, sack, wand, egg}) entries.add(item);
                }).build());

        Powers.register();
        PortalWandItem.register();

        // Egil + bos el + sag tik: yatagi cal
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            BlockPos pos = hit.getBlockPos();
            BlockState state = world.getBlockState(pos);
            if (hand != Hand.MAIN_HAND || player.isSpectator() || !player.isSneaking()
                    || !player.getMainHandStack().isEmpty() || !(state.getBlock() instanceof BedBlock)
                    || !world.canPlayerModifyAt(player, pos)) return ActionResult.PASS;
            if (!world.isClient) {
                Direction facing = state.get(BedBlock.FACING);
                BlockPos other = pos.offset(state.get(BedBlock.PART) == BedPart.FOOT ? facing : facing.getOpposite());
                world.setBlockState(pos, Blocks.AIR.getDefaultState(), 50);
                world.setBlockState(other, Blocks.AIR.getDefaultState(), 50);
                player.getInventory().offerOrDrop(new ItemStack(state.getBlock()));
                for (IronGolemEntity golem : world.getEntitiesByClass(IronGolemEntity.class,
                        player.getBoundingBox().expand(24), g -> true)) golem.setTarget(player);
                player.sendMessage(Text.literal("Yatağı çaldın! Demir golemlere dikkat!"), true);
            }
            return ActionResult.success(world.isClient);
        });

        // Egil + bos el + sag tik: hayvani ye
        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (hand != Hand.MAIN_HAND || player.isSpectator() || !player.isSneaking()
                    || !player.getMainHandStack().isEmpty() || !(entity instanceof AnimalEntity animal)
                    || animal.isBaby() || (animal instanceof TameableEntity pet && pet.isTamed()))
                return ActionResult.PASS;
            if (world instanceof ServerWorld server) {
                server.spawnParticles(ParticleTypes.POOF, animal.getX(), animal.getBodyY(0.5), animal.getZ(), 20, 0.3, 0.3, 0.3, 0.02);
                world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_PLAYER_BURP, SoundCategory.PLAYERS, 1f, 1f);
                player.getHungerManager().add(8, 0.6f);
                animal.discard();
            }
            return ActionResult.success(world.isClient);
        });
    }
}
