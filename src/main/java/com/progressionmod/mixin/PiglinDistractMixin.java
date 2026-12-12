package com.progressionmod.mixin;

import com.progressionmod.quest.ModStats;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Credits a player whenever an adult piglin takes gold from them, thrown or handed over.
 *
 * The vanilla "Oh Shiny" advancement only counts when the player wears no golden armor,
 * but the Gold-age quests have the player craft and wear it first, so the quest uses this
 * stat instead.
 */
@Mixin(PiglinAi.class)
public class PiglinDistractMixin {

    @Inject(method = "pickUpItem", at = @At("HEAD"))
    private static void progressionmod$onPickUpThrownGold(ServerLevel level, Piglin piglin, ItemEntity item, CallbackInfo ci) {
        if (piglin.isBaby() || !item.getItem().is(ItemTags.PIGLIN_LOVED)) return;
        if (item.getOwner() instanceof ServerPlayer player) {
            player.awardStat(ModStats.PIGLINS_DISTRACTED);
        }
    }

    @Inject(method = "mobInteract", at = @At("RETURN"))
    private static void progressionmod$onHandedGold(ServerLevel level, Piglin piglin, Player player, InteractionHand hand,
                                                    CallbackInfoReturnable<InteractionResult> cir) {
        if (!piglin.isBaby() && cir.getReturnValue().consumesAction() && player instanceof ServerPlayer serverPlayer) {
            serverPlayer.awardStat(ModStats.PIGLINS_DISTRACTED);
        }
    }
}
