package com.nox.hzcode.entities.ai.goal;

import com.nox.hzcode.config.ModConfig;
import com.nox.hzcode.entities.AbstractHordeMob;
import com.nox.hzcode.entities.EntityOrder;
import com.nox.hzcode.entities.MercenaryEntity;
import com.nox.hzcode.entities.MercenaryTactics;
import com.nox.hzcode.faction.FactionManager;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.player.Player;

/** Escort protection: prioritize hostiles threatening the employer, not just the mercenary. */
public class MercenaryEmployerDefenseGoal extends TargetGoal {
    private final PathfinderMob mob;
    private LivingEntity owner;
    private LivingEntity target;
    private int scanCooldown;

    public MercenaryEmployerDefenseGoal(PathfinderMob mob) {
        super(mob, false);
        this.mob = mob;
        this.setFlags(EnumSet.of(Goal.Flag.TARGET));
    }

    private LivingEntity owner() {
        if (!(mob instanceof AbstractHordeMob tameable) || !tameable.isTamed()) return null;
        UUID ownerId = tameable.getOwnerUUID();
        if (ownerId == null) return null;
        Player player = mob.level().getPlayerByUUID(ownerId);
        if (player != null) return player;
        if (mob.level() instanceof ServerLevel serverLevel && serverLevel.getEntity(ownerId) instanceof LivingEntity living) {
            return living;
        }
        return null;
    }

    @Override
    public boolean canUse() {
        if (!(mob instanceof MercenaryEntity) || !(mob.level() instanceof ServerLevel)) return false;
        if (!(mob instanceof AbstractHordeMob hordeMob) || hordeMob.getOrder() != EntityOrder.FOLLOW) return false;
        if (--scanCooldown > 0) return false;
        scanCooldown = 10;
        this.owner = owner();
        if (owner == null || !owner.isAlive() || owner.isSpectator()) return false;
        double radius = ModConfig.COMMON.mercenaryProtectRadius.get();
        List<LivingEntity> candidates = mob.level().getEntitiesOfClass(LivingEntity.class,
                owner.getBoundingBox().inflate(radius), candidate -> candidate != mob
                        && candidate != owner
                        && candidate.isAlive()
                        && FactionManager.isHostileTo(mob, candidate));
        LivingEntity bestTarget = null;
        double bestScore = Double.MAX_VALUE;
        for (LivingEntity candidate : candidates) {
            double ownerDistance = candidate.distanceToSqr(owner);
            if (ownerDistance > radius * radius) continue;
            double score = MercenaryTactics.employerThreatScore(ownerDistance, mob.distanceToSqr(candidate));
            if (score < bestScore) {
                bestScore = score;
                bestTarget = candidate;
            }
        }
        if (bestTarget == null) return false;
        this.target = bestTarget;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        if (!(mob instanceof AbstractHordeMob hordeMob) || hordeMob.getOrder() != EntityOrder.FOLLOW) return false;
        if (owner == null || target == null || !owner.isAlive() || !target.isAlive()) return false;
        if (!FactionManager.isHostileTo(mob, target)) return false;
        double radius = ModConfig.COMMON.mercenaryProtectRadius.get() * 1.5;
        return target.distanceToSqr(owner) <= radius * radius;
    }

    @Override
    public void start() {
        this.mob.setTarget(this.target);
        super.start();
    }

    @Override
    public void stop() {
        this.target = null;
        this.owner = null;
        super.stop();
    }
}
