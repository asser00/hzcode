package com.nox.hzcode.entities.ai.goal;

import com.nox.hzcode.entities.AbstractHordeMob;
import com.nox.hzcode.entities.EntityOrder;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;

/** STAY order: hold the current position. Self-defense still wins by releasing the MOVE flag. */
public class TamedStayGoal extends Goal {
    private final PathfinderMob mob;
    private BlockPos stayPosition;
    private int recalcCooldown;

    public TamedStayGoal(PathfinderMob mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private boolean isStayOrdered() {
        return mob instanceof AbstractHordeMob hordeMob
                && hordeMob.isTamed()
                && hordeMob.getOrder() == EntityOrder.STAY;
    }

    @Override
    public boolean canUse() {
        return isStayOrdered() && (mob.getTarget() == null || !mob.getTarget().isAlive());
    }

    @Override
    public boolean canContinueToUse() {
        return canUse();
    }

    @Override
    public void start() {
        this.stayPosition = mob.blockPosition();
        this.recalcCooldown = 0;
    }

    @Override
    public void stop() {
        this.stayPosition = null;
        this.mob.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (stayPosition == null) return;
        if (mob.distanceToSqr(stayPosition.getX() + 0.5, mob.getY(), stayPosition.getZ() + 0.5) > 2.25) {
            if (--recalcCooldown <= 0) {
                recalcCooldown = 10;
                mob.getNavigation().moveTo(stayPosition.getX() + 0.5, stayPosition.getY(), stayPosition.getZ() + 0.5, 1.0);
            }
        } else if (!mob.getNavigation().isDone()) {
            mob.getNavigation().stop();
        }
    }
}
