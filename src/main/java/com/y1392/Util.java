package com.y1392;

import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;

public class Util {
    public static <T> boolean contains(T item, T[] list) {
        for (T i : list) if (i.equals(item)) return true;
        return false;
    }
    public static <T extends Inventory> int stackCount(T inventory, Item item) {
        int r = 0;
        for (int i = 0; i < inventory.size(); i++) if (inventory.getStack(i).getItem() == item) r++;
        return r;
    }
}
