package com.nox.hzcode.entities.ai.goal;

import com.nox.hzcode.config.ModConfig;
import com.nox.hzcode.entities.AbstractHordeMob;
import com.nox.hzcode.entities.EntityOrder;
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

    @Override
    public boolean canUse() {
        if (!isDefendOrdered()) return false;
        BlockPos anchor = ((AbstractHordeMob) mob).getDefendAnchor();
        double radius = ModConfig.COMMON.orderDefendRadius.get();
        AABB box = AABB.ofSize(Vec3.atCenterOf(anchor), radius * 2.0, radius * 2.0, radius * 2.0);
        List<LivingEntity> candidates = mob.level().getEntitiesOfClass(LivingEntity.class, box, candidate ->
                candidate != mob
                        && candidate.isAlive()
                        && FactionManager.isHostileTo(mob, candidate)
                        && candidate.distanceToSqr(Vec3.atCenterOf(anchor)) <= radius * radius);
        LivingEntity nearest = null;
        double best = Double.MAX_VALUE;
        for (LivingEntity candidate : candidates) {
            double distance = mob.distanceToSqr(candidate);
            if (distance < best) {
                best = distance;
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
        double returnDistance = ModConfig.COMMON.orderDefendReturnDistance.get();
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
