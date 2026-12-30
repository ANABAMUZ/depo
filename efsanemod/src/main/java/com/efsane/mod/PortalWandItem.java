package com.efsane.mod;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PortalWandItem extends Item {
    private record End(RegistryKey<World> world, Vec3d pos) {}
    private static final Map<UUID, End[]> PORTALS = new HashMap<>();
    private static final Map<UUID, Integer> NEXT = new HashMap<>();
    private static final Map<UUID, Integer> WAIT = new HashMap<>();

    public PortalWandItem(Settings settings) { super(settings); }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        PlayerEntity player = context.getPlayer();
        if (player == null) return ActionResult.PASS;
        if (context.getWorld().isClient) return ActionResult.SUCCESS;
        UUID id = player.getUuid();
        if (player.isSneaking()) {
            PORTALS.remove(id);
            NEXT.remove(id);
            player.sendMessage(Text.literal("Portallar kapatıldı."), true);
        } else {
            int index = NEXT.getOrDefault(id, 0);
            PORTALS.computeIfAbsent(id, k -> new End[2])[index] = new End(context.getWorld().getRegistryKey(),
                    Vec3d.ofBottomCenter(context.getBlockPos().up()));
            NEXT.put(id, 1 - index);
            player.sendMessage(Text.literal("Portal " + (index + 1) + " açıldı."), true);
        }
        return ActionResult.SUCCESS;
    }

    public static void register() {
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            PORTALS.clear();
            NEXT.clear();
            WAIT.clear();
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            WAIT.replaceAll((k, v) -> v - 1);
            WAIT.values().removeIf(v -> v <= 0);
            for (End[] pair : PORTALS.values()) {
                for (int i = 0; i < 2; i++) {
                    End end = pair[i];
                    if (end == null) continue;
                    ServerWorld world = server.getWorld(end.world());
                    if (world == null) continue;
                    double angle = server.getTicks() * 0.3;
                    for (int k = 0; k < 8; k++) {
                        double a = angle + k * Math.PI / 4;
                        world.spawnParticles(i == 0 ? ParticleTypes.PORTAL : ParticleTypes.END_ROD,
                                end.pos().x + Math.cos(a) * 0.7, end.pos().y + 1 + Math.sin(a), end.pos().z, 1, 0, 0, 0, 0);
                    }
                    End other = pair[1 - i];
                    if (other == null) continue;
                    ServerWorld target = server.getWorld(other.world());
                    if (target == null) continue;
                    for (ServerPlayerEntity p : world.getPlayers()) {
                        if (WAIT.containsKey(p.getUuid()) || p.getPos().squaredDistanceTo(end.pos()) > 1) continue;
                        WAIT.put(p.getUuid(), 60);
                        p.teleport(target, other.pos().x, other.pos().y, other.pos().z, p.getYaw(), p.getPitch());
                        target.playSound(null, p.getBlockPos(), SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 1f, 1f);
                    }
                }
            }
        });
    }
}
