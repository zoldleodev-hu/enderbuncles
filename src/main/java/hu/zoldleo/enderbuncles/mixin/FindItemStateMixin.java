package hu.zoldleo.enderbuncles.mixin;

import codechicken.enderstorage.api.Frequency;
import codechicken.enderstorage.manager.EnderStorageManager;
import com.hollingsworth.arsnouveau.common.entity.Starbuncle;
import com.hollingsworth.arsnouveau.common.entity.goal.carbuncle.StarbyTransportBehavior;
import com.hollingsworth.arsnouveau.common.entity.statemachine.starbuncle.FindItemState;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import hu.zoldleo.enderbuncles.Enderbuncles;
import hu.zoldleo.enderbuncles.storage.EnderbuncleStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

@Mixin(FindItemState.class)
public class FindItemStateMixin {
    @Shadow
    Starbuncle starbyWithSpace;

    @WrapOperation(method = "onStart", at = @At(value = "INVOKE", target = "Lcom/hollingsworth/arsnouveau/common/entity/goal/carbuncle/StarbyTransportBehavior;getValidStorePos(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/core/BlockPos;"))
    private BlockPos getEnderStorePos(StarbyTransportBehavior instance, ItemStack stack, Operation<BlockPos> original, @Local(name = "validDestinations") List<ItemEntity> validDestinations, @Local(name = "entity") ItemEntity entity) {
        if (!starbyWithSpace.level().isClientSide()) {
            Optional<Frequency> frequency = starbyWithSpace.getExistingData(Enderbuncles.ENDERBUNCLE_ATTACHMENT);
            if (frequency.isPresent()) {
                if (EnderStorageManager.instance(false).getStorage(frequency.get(), EnderbuncleStorage.TYPE).hasValidStorePos(stack))
                    validDestinations.add(entity);
                return null;
            }
        }
        return original.call(instance, stack);
    }

    @WrapOperation(method = "nearbyItems", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getEntitiesOfClass(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;"))
    private static List<?> filterEnderStorePos(Level instance, Class<ItemEntity> aClass, AABB aabb, Predicate<ItemEntity> predicate, Operation<List<?>> original, @Local(argsOnly = true) Starbuncle buncle) {
        if (instance instanceof ServerLevel level) {
            Optional<Frequency> frequency = buncle.getExistingData(Enderbuncles.ENDERBUNCLE_ATTACHMENT);
            if (frequency.isPresent()) {
                EnderbuncleStorage storage = EnderStorageManager.instance(false).getStorage(frequency.get(), EnderbuncleStorage.TYPE);
                return level.getEntitiesOfClass(aClass, aabb, (entity) -> !entity.hasPickUpDelay() && entity.isAlive() && storage.hasValidStorePos(entity.getItem()));
            }
        }
        return original.call(instance, aClass, aabb, predicate);
    }
}