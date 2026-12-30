package com.efsane.mod;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.projectile.FireballEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

public class Powers {
    private static final Map<String, Long> COOLDOWNS = new HashMap<>();
    private static final Set<UUID> DANCERS = new HashSet<>();

    private static void on(String name, int cooldown, Consumer<ServerPlayerEntity> action) {
        ServerPlayNetworking.registerGlobalReceiver(EfsaneMod.id(name), (server, player, handler, buf, sender) ->
                server.execute(() -> {
                    String key = name + player.getUuid();
                    long now = server.getTicks();
                    Long last = COOLDOWNS.get(key);
                    if (player.isSpectator() || (last != null && now >= last && now - last < cooldown)) return;
                    COOLDOWNS.put(key, now);
                    action.accept(player);
                }));
    }

    public static void register() {
        on("ates", 30, p -> {
            if (!p.getCommandTags().contains("efsane_ejder")) return;
            Vec3d look = p.getRotationVector();
            FireballEntity ball = new FireballEntity(p.getWorld(), p, look.x, look.y, look.z, 2);
            ball.setPosition(p.getX() + look.x * 1.5, p.getEyeY() + look.y * 1.5, p.getZ() + look.z * 1.5);
            p.getWorld().spawnEntity(ball);
        });
        on("sicra", 40, p -> {
            if (!p.getCommandTags().contains("efsane_ejder")) return;
            Vec3d look = p.getRotationVector();
            p.addVelocity(look.x * 1.6, 1.1, look.z * 1.6);
            p.velocityModified = true;
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 160));
            p.getServerWorld().spawnParticles(ParticleTypes.DRAGON_BREATH, p.getX(), p.getY(), p.getZ(), 60, 0.6, 0.2, 0.6, 0.05);
        });
        on("goz", 20, p -> {
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 600));
            for (LivingEntity e : p.getWorld().getEntitiesByClass(LivingEntity.class,
                    p.getBoundingBox().expand(32), e -> e != p)) {
                e.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 200));
            }
        });
        on("lazer", 15, p -> {
            Vec3d start = p.getEyePos();
            HitResult block = p.raycast(40, 1f, false);
            Vec3d end = block.getPos();
            Box box = new Box(start, end).expand(1);
            EntityHitResult hit = ProjectileUtil.raycast(p, start, end, box,
                    e -> e instanceof LivingEntity && e.isAlive(), start.squaredDistanceTo(end));
            if (hit != null) {
                end = hit.getPos();
                hit.getEntity().damage(p.getDamageSources().playerAttack(p), 8f);
                hit.getEntity().setOnFireFor(3);
            }
            Vec3d step = end.subtract(start);
            int count = (int) (step.length() * 3);
            for (int i = 3; i < count; i++) {
                Vec3d at = start.add(step.multiply((double) i / count));
                p.getServerWorld().spawnParticles(ParticleTypes.FLAME, at.x, at.y - 0.1, at.z, 1, 0, 0, 0, 0);
            }
        });
        on("dans", 10, p -> {
            boolean dancing = !DANCERS.remove(p.getUuid());
            if (dancing) DANCERS.add(p.getUuid());
            Set<ServerPlayerEntity> viewers = new HashSet<>(PlayerLookup.tracking(p));
            viewers.add(p);
            for (ServerPlayerEntity viewer : viewers) {
                PacketByteBuf out = PacketByteBufs.create();
                out.writeUuid(p.getUuid());
                out.writeBoolean(dancing);
                ServerPlayNetworking.send(viewer, EfsaneMod.id("dans_durum"), out);
            }
        });
    }
}
