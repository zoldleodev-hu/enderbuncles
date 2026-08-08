package hu.zoldleo.enderbuncles.client;

import codechicken.enderstorage.api.Frequency;
import codechicken.enderstorage.init.EnderStorageModContent;
import com.hollingsworth.arsnouveau.client.renderer.entity.StarbuncleRenderer;
import com.hollingsworth.arsnouveau.setup.registry.ItemsRegistry;
import com.hollingsworth.arsnouveau.setup.registry.ModEntities;
import hu.zoldleo.enderbuncles.Enderbuncles;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

@Mod(value = Enderbuncles.MODID, dist = Dist.CLIENT)
public class EnderbunclesClient {

    public EnderbunclesClient(IEventBus modEventBus) {
        modEventBus.addListener(EnderbunclesClient::registerRenderLayers);
        modEventBus.addListener(EnderbunclesClient::registerColorProviders);
        ItemProperties.registerGeneric(ResourceLocation.fromNamespaceAndPath(Enderbuncles.MODID, "frequency"), (stack, level, entity, seed) -> stack.get(EnderStorageModContent.FREQUENCY_DATA_COMPONENT) != null ? 1 : 0);
    }

    public static void registerRenderLayers(EntityRenderersEvent.AddLayers event) {
        StarbuncleRenderer renderer = event.getRenderer(ModEntities.STARBUNCLE_TYPE.value());
        //noinspection DataFlowIssue -> Renderer should always be present
        renderer.addRenderLayer(new EnderbuncleRenderLayer(renderer));
    }

    public static void registerColorProviders(RegisterColorHandlersEvent.Item event) {
        event.register((itemStack, i) -> {
            if (i <= 0 || i > 3)
                return -1;
            Frequency frequency = itemStack.get(EnderStorageModContent.FREQUENCY_DATA_COMPONENT);
            if (frequency == null)
                return 0;
            return frequency.toArray()[i - 1].argb();
        }, ItemsRegistry.STARBUNCLE_CHARM);
    }
}