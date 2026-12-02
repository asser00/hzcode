package com.nox.hzcode.entities.ai.goal;

import com.nox.hzcode.config.ModConfig;
import com.nox.hzcode.entities.AbstractHordeMob;
import com.nox.hzcode.entities.EntityOrder;
import com.nox.hzcode.entities.MercenaryEntity;
import com.nox.hzcode.entities.MercenaryTactics;
import com.nox.hzcode.faction.FactionManager;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** DEFEND order targeting: engage only hostiles near the persisted defend anchor. */
public class TamedDefendGoal extends TargetGoal {
    private final PathfinderMob mob;
    private LivingEntity target;

    public TamedDefendGoal(PathfinderMob mob) {
        super(mob, false);
        this.mob = mob;
        this.setFlags(EnumSet.of(Goal.Flag.TARGET));
    }

    private boolean isDefendOrdered() {
        return mob instanceof AbstractHordeMob hordeMob
                && hordeMob.isTamed()
                && hordeMob.getOrder() == EntityOrder.DEFEND
                && hordeMob.getDefendAnchor() != null;
    }

    private double defendRadius() {
        return mob instanceof MercenaryEntity
                ? ModConfig.COMMON.mercenaryGuardRadius.get()
                : ModConfig.COMMON.orderDefendRadius.get();
    }

    private double defendReturnDistance() {
        return mob instanceof MercenaryEntity
                ? ModConfig.COMMON.mercenaryGuardReturnDistance.get()
                : ModConfig.COMMON.orderDefendReturnDistance.get();
    }

    @Override
    public boolean canUse() {
        if (!isDefendOrdered()) return false;
        BlockPos anchor = ((AbstractHordeMob) mob).getDefendAnchor();
        double radius = defendRadius();
        AABB box = AABB.ofSize(Vec3.atCenterOf(anchor), radius * 2.0, radius * 2.0, radius * 2.0);
        List<LivingEntity> candidates = mob.level().getEntitiesOfClass(LivingEntity.class, box, candidate ->
                candidate != mob
                        && candidate.isAlive()
                        && FactionManager.isHostileTo(mob, candidate)
                        && candidate.distanceToSqr(Vec3.atCenterOf(anchor)) <= radius * radius);
        LivingEntity owner = null;
        if (mob instanceof MercenaryEntity && mob instanceof AbstractHordeMob tameable && tameable.getOwnerUUID() != null) {
            owner = mob.level().getPlayerByUUID(tameable.getOwnerUUID());
        }
        LivingEntity nearest = null;
        double best = Double.MAX_VALUE;
        for (LivingEntity candidate : candidates) {
            double score = owner == null ? mob.distanceToSqr(candidate)
                    : MercenaryTactics.employerThreatScore(candidate.distanceToSqr(owner), mob.distanceToSqr(candidate));
            if (score < best) {
                best = score;
                nearest = candidate;
            }
        }
        if (nearest == null) return false;
        this.target = nearest;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        if (!isDefendOrdered() || target == null || !target.isAlive()) return false;
        if (!FactionManager.isHostileTo(mob, target)) return false;
        BlockPos anchor = ((AbstractHordeMob) mob).getDefendAnchor();
        double returnDistance = defendReturnDistance();
        return target.distanceToSqr(Vec3.atCenterOf(anchor)) <= returnDistance * returnDistance;
    }

    @Override
    public void start() {
        this.mob.setTarget(this.target);
        super.start();
    }

    @Override
    public void stop() {
        this.target = null;
        if (this.mob.getTarget() != null && !this.mob.getTarget().isAlive()) {
            this.mob.setTarget(null);
        }
        super.stop();
    }
}
