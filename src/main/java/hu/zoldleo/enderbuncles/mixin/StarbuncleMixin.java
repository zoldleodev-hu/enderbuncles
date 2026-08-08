package hu.zoldleo.enderbuncles.mixin;

import codechicken.enderstorage.api.Frequency;
import codechicken.enderstorage.init.EnderStorageModContent;
import codechicken.enderstorage.manager.EnderStorageManager;
import com.hollingsworth.arsnouveau.common.entity.Starbuncle;
import com.llamalad7.mixinextras.sugar.Local;
import hu.zoldleo.enderbuncles.Enderbuncles;
import hu.zoldleo.enderbuncles.storage.EnderbuncleStorage;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(Starbuncle.class)
public class StarbuncleMixin {
    @Inject(method = "dropData", at = @At(value = "INVOKE_ASSIGN", target = "Lnet/minecraft/world/item/ItemStack;set(Ljava/util/function/Supplier;Ljava/lang/Object;)Ljava/lang/Object;"))
    private void storeFrequencyToCharm(CallbackInfo ci, @Local(name = "stack") ItemStack stack) {
        Optional<Frequency> frequency = ((Starbuncle)(Object)this).getExistingData(Enderbuncles.ENDERBUNCLE_ATTACHMENT);
        if (frequency.isEmpty())
            return;
        stack.set(EnderStorageModContent.FREQUENCY_DATA_COMPONENT, frequency.get());
    }

    @Inject(method = "setHeldStack", at = @At("HEAD"), cancellable = true)
    private void setEnderbuncleStorage(ItemStack stack, CallbackInfo ci) {
        Starbuncle self = (Starbuncle)(Object)this;
        Optional<Frequency> frequency = self.getExistingData(Enderbuncles.ENDERBUNCLE_ATTACHMENT);
        if (frequency.isEmpty())
            return;
        EnderStorageManager.instance(self.level().isClientSide).getStorage(frequency.get(), EnderbuncleStorage.TYPE).setItem(stack);
        ci.cancel();
    }

    @Inject(method = "getHeldStack", at = @At("HEAD"), cancellable = true)
    private void getEnderbuncleStorage(CallbackInfoReturnable<ItemStack> cir) {
        Starbuncle self = (Starbuncle)(Object)this;
        Optional<Frequency> frequency = self.getExistingData(Enderbuncles.ENDERBUNCLE_ATTACHMENT);
        if (frequency.isEmpty())
            return;
        cir.setReturnValue(EnderStorageManager.instance(self.level().isClientSide).getStorage(frequency.get(), EnderbuncleStorage.TYPE).getItem());
    }
}