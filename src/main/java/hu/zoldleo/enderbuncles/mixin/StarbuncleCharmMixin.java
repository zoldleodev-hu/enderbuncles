package hu.zoldleo.enderbuncles.mixin;

import codechicken.enderstorage.api.Frequency;
import codechicken.enderstorage.init.EnderStorageModContent;
import com.hollingsworth.arsnouveau.common.entity.Starbuncle;
import com.hollingsworth.arsnouveau.common.items.summon_charms.StarbuncleCharm;
import com.llamalad7.mixinextras.sugar.Local;
import hu.zoldleo.enderbuncles.Enderbuncles;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(StarbuncleCharm.class)
public class StarbuncleCharmMixin {
    @Inject(method = "useOnBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private void setFrequencyFromCharm(UseOnContext context, Level world, BlockPos pos, CallbackInfoReturnable<InteractionResult> cir, @Local(name = "carbuncle") Starbuncle carbuncle) {
        Frequency frequency = context.getItemInHand().get(EnderStorageModContent.FREQUENCY_DATA_COMPONENT);
        if (frequency == null)
            return;
        carbuncle.setData(Enderbuncles.ENDERBUNCLE_ATTACHMENT, frequency);
    }
}