package hu.zoldleo.enderbuncles.storage;

import codechicken.enderstorage.api.EnderStoragePlugin;
import codechicken.enderstorage.api.Frequency;
import codechicken.enderstorage.api.StorageType;
import codechicken.enderstorage.manager.EnderStorageManager;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

public class EnderbunclePlugin implements EnderStoragePlugin<EnderbuncleStorage> {
    @Override
    public EnderbuncleStorage createEnderStorage(EnderStorageManager enderStorageManager, Frequency frequency) {
        return new EnderbuncleStorage(enderStorageManager, frequency);
    }

    @Override
    public StorageType<EnderbuncleStorage> identifier() {
        return EnderbuncleStorage.TYPE;
    }

    @Override
    public void sendClientInfo(ServerPlayer serverPlayer, List list) {

    }
}