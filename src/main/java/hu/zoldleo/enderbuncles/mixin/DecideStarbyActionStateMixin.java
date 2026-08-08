package hu.zoldleo.enderbuncles.mixin;

import codechicken.enderstorage.api.Frequency;
import codechicken.enderstorage.manager.EnderStorageManager;
import com.hollingsworth.arsnouveau.common.entity.goal.carbuncle.StarbyTransportBehavior;
import com.hollingsworth.arsnouveau.common.entity.statemachine.starbuncle.DecideStarbyActionState;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import hu.zoldleo.enderbuncles.Enderbuncles;
import hu.zoldleo.enderbuncles.storage.EnderbuncleStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

@Mixin(DecideStarbyActionState.class)
public class DecideStarbyActionStateMixin {
    @WrapOperation(method = "tick()Lcom/hollingsworth/arsnouveau/common/entity/statemachine/starbuncle/StarbyState;", at = @At(value = "INVOKE", target = "Lcom/hollingsworth/arsnouveau/common/entity/goal/carbuncle/StarbyTransportBehavior;getValidStorePos(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/core/BlockPos;", ordinal = 1))
    private BlockPos hasValidEnderStorePos(StarbyTransportBehavior instance, ItemStack stack, Operation<BlockPos> original) {
        DecideStarbyActionState self = (DecideStarbyActionState)(Object)this;
        if (!self.level.isClientSide()) {
            Optional<Frequency> frequency = self.starbuncle.getExistingData(Enderbuncles.ENDERBUNCLE_ATTACHMENT);
            if (frequency.isPresent())
                return EnderStorageManager.instance(false).getStorage(frequency.get(), EnderbuncleStorage.TYPE).hasValidStorePos(stack) ? BlockPos.ZERO : null;
        }
        return original.call(instance, stack);
    }
}