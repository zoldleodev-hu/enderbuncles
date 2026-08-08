package hu.zoldleo.enderbuncles.mixin;

import codechicken.enderstorage.api.Frequency;
import codechicken.enderstorage.manager.EnderStorageManager;
import com.hollingsworth.arsnouveau.common.entity.goal.carbuncle.StarbyTransportBehavior;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import hu.zoldleo.enderbuncles.Enderbuncles;
import hu.zoldleo.enderbuncles.storage.EnderbuncleStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

@Mixin(StarbyTransportBehavior.class)
public class StarbyTransportBehaviorMixin {
    @WrapOperation(method = "pickUpItem", at = @At(value = "INVOKE", target = "Lcom/hollingsworth/arsnouveau/common/entity/goal/carbuncle/StarbyTransportBehavior;getValidStorePos(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/core/BlockPos;"))
    private BlockPos hasValidEnderStorePosForPickup(StarbyTransportBehavior instance, ItemStack stack, Operation<BlockPos> original) {
        StarbyTransportBehavior self = (StarbyTransportBehavior)(Object)this;
        if (!self.level.isClientSide()) {
            Optional<Frequency> frequency = self.starbuncle.getExistingData(Enderbuncles.ENDERBUNCLE_ATTACHMENT);
            if (frequency.isPresent()) {
                if (EnderStorageManager.instance(false).getStorage(frequency.get(), EnderbuncleStorage.TYPE).hasValidStorePos(stack))
                    return BlockPos.ZERO;
                return null;
            }
        }
        return original.call(instance, stack);
    }

    @WrapOperation(method = "isPositionValidTake", at = @At(value = "INVOKE", target = "Lcom/hollingsworth/arsnouveau/common/entity/goal/carbuncle/StarbyTransportBehavior;getValidStorePos(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/core/BlockPos;"))
    private BlockPos hasValidEnderStorePosForTake(StarbyTransportBehavior instance, ItemStack stack, Operation<BlockPos> original) {
        StarbyTransportBehavior self = (StarbyTransportBehavior)(Object)this;
        if (!self.level.isClientSide()) {
            Optional<Frequency> frequency = self.starbuncle.getExistingData(Enderbuncles.ENDERBUNCLE_ATTACHMENT);
            if (frequency.isPresent()) {
                if (EnderStorageManager.instance(false).getStorage(frequency.get(), EnderbuncleStorage.TYPE).hasValidStorePos(stack))
                    return BlockPos.ZERO;
                return null;
            }
        }
        return original.call(instance, stack);
    }

    @WrapOperation(method = "getMaxTake", at = @At(value = "INVOKE", target = "Lcom/hollingsworth/arsnouveau/common/entity/goal/carbuncle/StarbyTransportBehavior;getValidStorePos(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/core/BlockPos;", ordinal = 0))
    private BlockPos hasValidEnderStorePosForMaxTake(StarbyTransportBehavior instance, ItemStack stack, Operation<BlockPos> original) {
        StarbyTransportBehavior self = (StarbyTransportBehavior)(Object)this;
        if (!self.level.isClientSide()) {
            Optional<Frequency> frequency = self.starbuncle.getExistingData(Enderbuncles.ENDERBUNCLE_ATTACHMENT);
            if (frequency.isPresent()) {
                if (EnderStorageManager.instance(false).getStorage(frequency.get(), EnderbuncleStorage.TYPE).hasValidStorePos(stack))
                    return BlockPos.ZERO;
                return null;
            }
        }
        return original.call(instance, stack);
    }

    @WrapOperation(method = "getMaxTake", at = @At(value = "INVOKE", target = "Lcom/hollingsworth/arsnouveau/common/entity/goal/carbuncle/StarbyTransportBehavior;getValidStorePos(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/core/BlockPos;", ordinal = 1))
    private BlockPos getValidEnderStorePosForMaxTake(StarbyTransportBehavior instance, ItemStack stack, Operation<BlockPos> original) {
        StarbyTransportBehavior self = (StarbyTransportBehavior)(Object)this;
        if (!self.level.isClientSide()) {
            Optional<Frequency> frequency = self.starbuncle.getExistingData(Enderbuncles.ENDERBUNCLE_ATTACHMENT);
            if (frequency.isPresent())
                return EnderStorageManager.instance(false).getStorage(frequency.get(), EnderbuncleStorage.TYPE).getValidStorePos(stack);
        }
        return original.call(instance, stack);
    }
}