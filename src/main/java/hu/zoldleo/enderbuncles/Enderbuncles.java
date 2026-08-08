package hu.zoldleo.enderbuncles;

import codechicken.enderstorage.api.Frequency;
import codechicken.enderstorage.init.EnderStorageModContent;
import codechicken.enderstorage.item.ItemEnderPouch;
import codechicken.enderstorage.item.ItemEnderStorage;
import codechicken.enderstorage.manager.EnderStorageManager;
import com.hollingsworth.arsnouveau.common.entity.Starbuncle;
import com.hollingsworth.arsnouveau.setup.registry.ItemsRegistry;
import hu.zoldleo.enderbuncles.storage.EnderbunclePlugin;
import hu.zoldleo.enderbuncles.storage.EnderbuncleStorage;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.Optional;

@Mod(Enderbuncles.MODID)
public class Enderbuncles {
    public static final String MODID = "enderbuncles";

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MODID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Frequency>> ENDERBUNCLE_ATTACHMENT = ATTACHMENTS.register("enderbuncle_frequency", () -> AttachmentType.builder(() -> new Frequency()).serialize(Frequency.CODEC).sync(Frequency.STREAM_CODEC).build());

    public Enderbuncles(IEventBus modEventBus) {
        ATTACHMENTS.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(Enderbuncles::setEnderbuncleFrequency);
        NeoForge.EVENT_BUS.addListener(Enderbuncles::addBuncleToStorageOnJoinLevel);
        NeoForge.EVENT_BUS.addListener(Enderbuncles::removeBuncleFromStorageOnLeaveLevel);
        NeoForge.EVENT_BUS.addListener(Enderbuncles::appendEnderCharmTooltip);
        EnderStorageManager.registerPlugin(new EnderbunclePlugin());
    }

    public static void setEnderbuncleFrequency(PlayerInteractEvent.EntityInteract event) {
        if (event.getSide().isClient())
            return;
        if (!event.getEntity().isCrouching())
            return;
        if (!(event.getTarget() instanceof Starbuncle buncle))
            return;
        if (!buncle.isTamed())
            return;
        Frequency frequency = event.getItemStack().get(EnderStorageModContent.FREQUENCY_DATA_COMPONENT);
        if (frequency == null) {
            if (event.getItemStack().getItem() instanceof ItemEnderPouch || event.getItemStack().getItem() instanceof ItemEnderStorage)
                frequency = new Frequency();
            if (frequency == null)
                return;
        }
        Optional<Frequency> existing = buncle.getExistingData(ENDERBUNCLE_ATTACHMENT);
        if (existing.isPresent() && existing.get().equals(frequency)) {
            buncle.removeData(ENDERBUNCLE_ATTACHMENT);
            EnderStorageManager.instance(false).getStorage(frequency, EnderbuncleStorage.TYPE).removeBuncle(buncle);
        }
        else {
            buncle.setData(ENDERBUNCLE_ATTACHMENT, frequency);
            EnderStorageManager.instance(false).getStorage(frequency, EnderbuncleStorage.TYPE).addBuncle(buncle);
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    public static void addBuncleToStorageOnJoinLevel(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof Starbuncle starbuncle))
            return;
        if (starbuncle.level().isClientSide())
            return;
        Optional<Frequency> frequency = starbuncle.getExistingData(ENDERBUNCLE_ATTACHMENT);
        if (frequency.isEmpty())
            return;
        EnderStorageManager.instance(false).getStorage(frequency.get(), EnderbuncleStorage.TYPE).addBuncle(starbuncle);
    }

    public static void removeBuncleFromStorageOnLeaveLevel(EntityLeaveLevelEvent event) {
        if (!(event.getEntity() instanceof Starbuncle starbuncle))
            return;
        if (starbuncle.level().isClientSide())
            return;
        if (!starbuncle.isRemoved())
            return;
        if (starbuncle.getRemovalReason() != Entity.RemovalReason.DISCARDED && starbuncle.getRemovalReason() != Entity.RemovalReason.KILLED)
            return;
        Optional<Frequency> frequency = starbuncle.getExistingData(ENDERBUNCLE_ATTACHMENT);
        if (frequency.isEmpty())
            return;
        EnderStorageManager.instance(false).getStorage(frequency.get(), EnderbuncleStorage.TYPE).removeBuncle(starbuncle);
    }

    public static void appendEnderCharmTooltip(ItemTooltipEvent event) {
        if (!event.getItemStack().is(ItemsRegistry.STARBUNCLE_CHARM.get()))
            return;
        Frequency frequency = event.getItemStack().get(EnderStorageModContent.FREQUENCY_DATA_COMPONENT);
        if (frequency == null)
            return;
        frequency.ownerName().ifPresent(x -> event.getToolTip().add(x));
        event.getToolTip().add(frequency.getTooltip());
    }
}