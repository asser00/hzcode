package com.nox.hzcode.sound;

import com.nox.hzcode.entities.AbstractHordeMob;
import com.nox.hzcode.entities.MedicEntity;
import com.nox.hzcode.entities.SoldierEntity;
import com.nox.hzcode.entities.Variant;
import com.nox.hzcode.entities.ZombieEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.PathfinderMob;

/** Server-side voice cues with anti-spam cooldowns and vanilla fallbacks until owner audio lands. */
public final class SoundCues {
    public enum Cue { AMBIENT, HURT, DEATH, COMBAT, COMMAND }

    private SoundCues() {}

    public static void play(PathfinderMob mob, Cue cue) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        long now = mob.tickCount;
        String key = cooldownKey(cue);
        if (now < mob.getPersistentData().getLong(key)) return;
        mob.getPersistentData().putLong(key, now + cooldownTicks(cue));
        boolean forceFemale = mob instanceof MedicEntity;
        boolean female = Variant.isFemale(mob.getUUID(), forceFemale);
        float pitch = VoicePitch.forVariant(female, mob.getUUID().getLeastSignificantBits());
        level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), fallback(mob, cue), SoundSource.NEUTRAL, volume(cue), pitch);
    }

    public static void tickAmbient(PathfinderMob mob) {
        if (mob.tickCount % 80 == 0 && mob.getRandom().nextFloat() < 0.35f) play(mob, Cue.AMBIENT);
    }

    public static void onTargetAcquired(PathfinderMob mob) {
        play(mob, Cue.COMBAT);
    }

    public static void command(PathfinderMob mob) {
        play(mob, Cue.COMMAND);
    }

    private static String cooldownKey(Cue cue) {
        return "VoiceCooldown_" + cue.name();
    }

    private static long cooldownTicks(Cue cue) {
        if (cue == Cue.AMBIENT) return 240L;
        if (cue == Cue.HURT) return 40L;
        if (cue == Cue.COMBAT) return 80L;
        if (cue == Cue.COMMAND) return 20L;
        return 0L;
    }

    private static float volume(Cue cue) {
        if (cue == Cue.AMBIENT) return 0.7f;
        if (cue == Cue.COMBAT || cue == Cue.COMMAND) return 0.8f;
        return 1.0f;
    }

    private static SoundEvent fallback(PathfinderMob mob, Cue cue) {
        boolean mercenary = mob instanceof SoldierEntity soldier && soldier.isMercenary();
        boolean zombie = mob instanceof ZombieEntity || mob instanceof net.minecraft.world.entity.monster.Zombie;
        if (cue == Cue.COMMAND) return SoundEvents.NOTE_BLOCK_PLING.value();
        if (cue == Cue.AMBIENT) return zombie ? SoundEvents.ZOMBIE_AMBIENT : mercenary ? SoundEvents.PILLAGER_AMBIENT : SoundEvents.VILLAGER_AMBIENT;
        if (cue == Cue.HURT) return zombie ? SoundEvents.ZOMBIE_HURT : mercenary ? SoundEvents.PILLAGER_HURT : SoundEvents.VILLAGER_HURT;
        if (cue == Cue.DEATH) return zombie ? SoundEvents.ZOMBIE_DEATH : mercenary ? SoundEvents.PILLAGER_DEATH : SoundEvents.VILLAGER_DEATH;
        return zombie ? SoundEvents.ZOMBIE_AMBIENT : mercenary ? SoundEvents.RAID_HORN.value() : SoundEvents.WOLF_GROWL;
    }
}
