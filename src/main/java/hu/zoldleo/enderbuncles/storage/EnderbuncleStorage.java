package hu.zoldleo.enderbuncles.storage;

import codechicken.enderstorage.api.AbstractEnderStorage;
import codechicken.enderstorage.api.Frequency;
import codechicken.enderstorage.api.StorageType;
import codechicken.enderstorage.manager.EnderStorageManager;
import com.hollingsworth.arsnouveau.common.entity.Starbuncle;
import com.hollingsworth.arsnouveau.common.entity.goal.carbuncle.StarbyTransportBehavior;
import com.hollingsworth.arsnouveau.common.items.ItemScroll;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

import java.util.HashSet;
import java.util.Set;

public class EnderbuncleStorage extends AbstractEnderStorage {
    public static final StorageType<EnderbuncleStorage> TYPE = new StorageType<>("enderbuncle");
    private final Set<Starbuncle> enderbuncles = new HashSet<>();
    private ItemStack item = ItemStack.EMPTY;

    public EnderbuncleStorage(EnderStorageManager manager, Frequency freq) {
        super(manager, freq);
    }

    @Override
    public void clearStorage() {
        synchronized (this) {
            item = ItemStack.EMPTY;
            enderbuncles.clear();
            setDirty();
        }
    }

    @Override
    public String type() {
        return "enderbuncle";
    }

    @Override
    public CompoundTag saveToTag(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag(1);
        tag.put("ItemStack", item.saveOptional(provider));
        return tag;
    }

    @Override
    public void loadFromTag(CompoundTag compoundTag, HolderLookup.Provider provider) {
        enderbuncles.clear();
        item = ItemStack.parseOptional(provider, compoundTag.getCompound("ItemStack"));
    }

    public void setItem(ItemStack stack) {
        synchronized (this) {
            item = stack;
            setDirty();
        }
    }

    public ItemStack getItem() {
        synchronized (this) {
            return item;
        }
    }

    public void addBuncle(Starbuncle starbuncle) {
        synchronized (this) {
            enderbuncles.add(starbuncle);
            setDirty();
        }
    }

    public void removeBuncle(Starbuncle starbuncle) {
        synchronized (this) {
            enderbuncles.remove(starbuncle);
            setDirty();
        }
    }

    public BlockPos getValidStorePos(ItemStack stack) {
        if (stack.isEmpty())
            return null;
        BlockPos returnPos = null;
        ItemScroll.SortPref foundPref = ItemScroll.SortPref.INVALID;
        for (Starbuncle buncle : enderbuncles) {
            if (buncle.dynamicBehavior instanceof StarbyTransportBehavior behavior) {
                BlockPos b = behavior.getValidStorePos(stack);
                ItemScroll.SortPref pref = behavior.sortPrefForStack(b, stack);
                if (pref.ordinal() > foundPref.ordinal()) {
                    foundPref = pref;
                    returnPos = b;
                    if (pref == ItemScroll.SortPref.HIGHEST)
                        return b;
                }
            }
        }
        return returnPos;
    }

    public boolean hasValidStorePos(ItemStack stack) {
        if (stack.isEmpty())
            return false;
        for (Starbuncle buncle : enderbuncles)
            if (buncle.dynamicBehavior instanceof StarbyTransportBehavior behavior &&
                    behavior.getValidStorePos(stack) != null)
                return true;
        return false;
    }
}