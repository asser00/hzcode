package com.nox.hzcode.entities.ai.goal;

import com.nox.hzcode.entities.AbstractHordeMob;
import com.nox.hzcode.entities.EntityOrder;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;

/** DEFEND order movement: return to the anchor when there is no active target. */
public class TamedDefendAnchorGoal extends Goal {
    private final PathfinderMob mob;
    private int recalcCooldown;

    public TamedDefendAnchorGoal(PathfinderMob mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    private boolean shouldHoldAnchor() {
        return mob instanceof AbstractHordeMob hordeMob
                && hordeMob.isTamed()
                && hordeMob.getOrder() == EntityOrder.DEFEND
                && hordeMob.getDefendAnchor() != null
                && (mob.getTarget() == null || !mob.getTarget().isAlive());
    }

    @Override
    public boolean canUse() {
        return shouldHoldAnchor();
    }

    @Override
    public boolean canContinueToUse() {
        return shouldHoldAnchor();
    }

    @Override
    public void start() {
        this.recalcCooldown = 0;
    }

    @Override
    public void stop() {
        this.mob.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (!(mob instanceof AbstractHordeMob hordeMob)) return;
        BlockPos anchor = hordeMob.getDefendAnchor();
        if (anchor == null) return;
        if (mob.distanceToSqr(anchor.getX() + 0.5, mob.getY(), anchor.getZ() + 0.5) > 2.25) {
            if (--recalcCooldown <= 0) {
                recalcCooldown = 10;
                mob.getNavigation().moveTo(anchor.getX() + 0.5, anchor.getY(), anchor.getZ() + 0.5, 1.0);
            }
        } else if (!mob.getNavigation().isDone()) {
            mob.getNavigation().stop();
        }
    }
}
