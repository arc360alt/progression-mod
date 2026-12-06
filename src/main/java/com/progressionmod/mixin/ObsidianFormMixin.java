package com.progressionmod.mixin;

import com.progressionmod.quest.ModStats;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Credits nearby players when water turns a lava source into obsidian.
 *
 * The vanilla "Ice Bucket Challenge" advancement only triggers once obsidian is in the
 * player's inventory, which needs a diamond pickaxe; the Copper-age quest has to be
 * completable by just making the obsidian.
 */
@Mixin(LiquidBlock.class)
public class ObsidianFormMixin {

    private static final double CREDIT_RADIUS = 16.0;

    @Inject(method = "shouldSpreadLiquid", at = @At("RETURN"))
    private void progressionmod$onObsidianFormed(Level level, BlockPos pos, BlockState state, CallbackInfoReturnable<Boolean> cir) {
        // shouldSpreadLiquid returns false right after it replaced the lava with another block.
        if (cir.getReturnValueZ() || !(level instanceof ServerLevel serverLevel)) return;
        if (!level.getBlockState(pos).is(Blocks.OBSIDIAN)) return;

        double maxSq = CREDIT_RADIUS * CREDIT_RADIUS;
        for (ServerPlayer player : serverLevel.players()) {
            if (!player.isSpectator() && player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= maxSq) {
                player.awardStat(ModStats.OBSIDIAN_FORMED);
            }
        }
    }
}
