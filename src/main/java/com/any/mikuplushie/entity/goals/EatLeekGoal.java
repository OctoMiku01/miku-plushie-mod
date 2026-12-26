package com.any.mikuplushie.entity.goals;

import com.any.mikuplushie.block.LeekCropBlock;
import com.any.mikuplushie.entity.MikuEntity;
import com.any.mikuplushie.registry.ModBlocks;
import com.any.mikuplushie.util.ModUtil;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.List;

//EAT LEEK GOAL
public class EatLeekGoal extends Goal {

    //SAME ENTITY EVENT ID THE SHEEP USES FOR EATING GRASS
    public static final byte EAT_LEEK_EVENT = 10;

    private static final int MAX_TIMER = 40;
    private final MikuEntity miku;
    private final Level world;
    private int timer;
    BlockState fullyGrownLeekCrop = ModBlocks.LEEK_CROP.getStateForAge(7);


    public EatLeekGoal(MikuEntity miku) {
        this.miku = miku;
        this.world = miku.level();
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
    }

    private static boolean isFullyGrownLeek(BlockState state) {
        return state.is(ModBlocks.LEEK_CROP) && state.getValue(LeekCropBlock.AGE) == 7;
    }

    private boolean canGrief() {
        return this.world instanceof ServerLevel serverLevel && serverLevel.getGameRules().get(GameRules.MOB_GRIEFING);
    }

    @Override
    public boolean canUse() {
        BlockPos blockPos = this.miku.blockPosition();
        boolean adjacentToLeek = !locateFullyGrownLeek(blockPos).equals(blockPos);
        boolean healthNotMaxed = this.miku.getHealth() < this.miku.getMaxHealth();
        return adjacentToLeek && healthNotMaxed;
    }

    @Override
    public void start() {
        this.timer = this.adjustedTickDelay(MAX_TIMER);
        this.miku.lookAt(EntityAnchorArgument.Anchor.FEET, Vec3.atCenterOf(locateFullyGrownLeek(this.miku.blockPosition())));
        this.world.broadcastEntityEvent(this.miku, EAT_LEEK_EVENT);
        this.miku.getNavigation().stop();
    }


    @Override
    public void stop() {
        this.timer = 0;
    }

    @Override
    public boolean canContinueToUse() {
        return this.timer > 0;
    }

    public int getTimer() {
        return this.timer;
    }

    @Override
    public void tick() {
        this.timer = Math.max(0, this.timer - 1);

        if (this.timer % 4 == 1 && this.timer > 4) {
            this.miku.playSound(ModUtil.sound(SoundEvents.GENERIC_EAT), 0.5F, 1);
            this.miku.playSound(ModUtil.getPlushSoundEvent("miku_plush", "eat"), 1, 1);
        }

        if (this.timer == this.adjustedTickDelay(4)) {
            BlockPos mobPos = this.miku.blockPosition();

            if (isFullyGrownLeek(this.world.getBlockState(mobPos))) {
                if (this.canGrief()) {
                    this.world.destroyBlock(mobPos, false);
                }
                this.miku.ate();

            } else {
                BlockPos blockPos2 = mobPos;

                if (!locateFullyGrownLeek(mobPos).equals(mobPos))
                    blockPos2 = locateFullyGrownLeek(mobPos);

                if (this.world.getBlockState(blockPos2).equals(fullyGrownLeekCrop)) {
                    if (this.canGrief()) {
                        this.world.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, blockPos2, Block.getId(ModBlocks.LEEK_CROP.defaultBlockState()));
                        this.world.setBlock(blockPos2, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                    }
                    //HEAL AND STOP EATING EVEN WHEN MOB_GRIEFING IS FALSE SO MIKU DOES NOT LOOP FOREVER
                    this.miku.setEatingLeek(false);
                    this.miku.heal(4);
                    this.miku.ate();
                }
            }
        }

    }

    public BlockPos locateFullyGrownLeek(BlockPos mobPos) {
        List<BlockPos> POSITION_CHECKS = List.of(
            //ALL CARDINAL DIRECTIONS ON SAME LEVEL
            mobPos.east(),
            mobPos.west(),
            mobPos.north(),
            mobPos.south(),
            //SAME AS BEFORE BUT ONE BLOCK UP
            mobPos.above(),
            mobPos.above().east(),
            mobPos.above().west(),
            mobPos.above().north(),
            mobPos.above().south()
        );
        for (BlockPos testPos : POSITION_CHECKS) {
            if (this.world.getBlockState(testPos).equals(fullyGrownLeekCrop))
                return testPos;
        }
        return mobPos;
    }
}
