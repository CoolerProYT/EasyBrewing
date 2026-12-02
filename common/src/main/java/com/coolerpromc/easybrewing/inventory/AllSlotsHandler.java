package com.coolerpromc.easybrewing.inventory;

import net.minecraft.core.Direction;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.stream.IntStream;

/**
 * Exposes several single-slot handlers through one side. Insertion tries the handlers in order,
 * extraction is only allowed from the output so ingredients aren't pulled back out.
 */
public class AllSlotsHandler implements WorldlyContainer {
    private final SimpleItemHandler[] handlers;
    private final int[] slots;

    public AllSlotsHandler(SimpleItemHandler... handlers) {
        this.handlers = handlers;
        this.slots = IntStream.range(0, handlers.length).toArray();
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return slots;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
        return canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return handlers[slot] instanceof OutputItemStackHandler;
    }

    @Override
    public int getContainerSize() {
        return handlers.length;
    }

    @Override
    public boolean isEmpty() {
        for (SimpleItemHandler handler : handlers) {
            if (!handler.isEmpty()) return false;
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return handlers[slot].getItem(0);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        return handlers[slot].removeItem(0, amount);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return handlers[slot].removeItemNoUpdate(0);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        handlers[slot].setItem(0, stack);
    }

    @Override
    public void setChanged() {}

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return handlers[slot].canPlaceItem(0, stack);
    }

    @Override
    public void clearContent() {
        for (SimpleItemHandler handler : handlers) {
            handler.clearContent();
        }
    }
}
