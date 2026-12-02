package com.nox.hzcode.entities;

import com.nox.hzcode.horde.HordeType;
import com.nox.hzcode.entities.ai.goal.MercenaryEmployerDefenseGoal;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.nbt.CompoundTag;

/** Thin mercenary subtype of the soldier: same architecture, forced mercenary flag and horde type. */
public class MercenaryEntity extends SoldierEntity {
    public MercenaryEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        setMercenary(true);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.targetSelector.addGoal(1, new MercenaryEmployerDefenseGoal(this));
    }

    @Override
    public net.minecraft.world.entity.SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                                                    MobSpawnType spawnType, net.minecraft.world.entity.SpawnGroupData groupData,
                                                                    CompoundTag tag) {
        net.minecraft.world.entity.SpawnGroupData result = super.finalizeSpawn(level, difficulty, spawnType, groupData, tag);
        setMercenary(true);
        return result;
    }

    @Override
    public HordeType getHordeType() {
        return HordeType.MERCENARY;
    }
}
