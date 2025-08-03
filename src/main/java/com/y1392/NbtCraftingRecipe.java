package com.y1392;

import net.minecraft.inventory.RecipeInputInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.*;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SpecialCraftingRecipe;
import net.minecraft.recipe.book.CraftingRecipeCategory;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Set;

public class NbtCraftingRecipe extends SpecialCraftingRecipe {
    enum CraftingType {
        INVALID,
        CREATE_COMPOUND_TAG,
        CREATE_LIST_TAG,
        ERR_WRONG_BRACE,
        CREATE_BYTE_TAG,
        CREATE_FLOAT_TAG,
        CREATE_DOUBLE_TAG,
        ERR_TOO_MANY_BOAT,
        ERR_WRONG_FLOAT_CASTING,
        ERR_WRONG_COMPOUND_TAG_ITEM,
        ERR_WRONG_LIST_TAG_ITEM,
        CONCATENATE_INTEGER,
        CONCATENATE_COMPOUND_TAG,
        CONCATENATE_LIST_TAG,
        CONCATENATE_STRING_TAG,
        DIVIDE_FLOAT,
        DIVIDE_DOUBLE,
        APPLY_COMPOUND_TAG
    }
    static Set<Item> ints_tag = Set.of(NBTCrafting.byte_tag, NBTCrafting.short_tag, NBTCrafting.int_tag, NBTCrafting.long_tag);
    static Set<Item> compound_tag_allow = Set.of(NBTCrafting.byte_tag, NBTCrafting.short_tag, NBTCrafting.int_tag, NBTCrafting.long_tag,
            NBTCrafting.float_tag, NBTCrafting.double_tag, NBTCrafting.string_tag, NBTCrafting.name, NBTCrafting.list_tag,
            NBTCrafting.compound_tag, NBTCrafting.right_curly);
    static Set<Item> list_tag_allow = Set.of(NBTCrafting.byte_tag, NBTCrafting.short_tag, NBTCrafting.int_tag, NBTCrafting.long_tag,
            NBTCrafting.float_tag, NBTCrafting.double_tag, NBTCrafting.string_tag, NBTCrafting.list_tag,
            NBTCrafting.compound_tag, NBTCrafting.right_square);
    static TagKey<Item> boatTag = TagKey.of(RegistryKeys.ITEM, new Identifier("minecraft", "boats"));
    ItemStack errItem(String msg) {
        ItemStack item = new ItemStack(NBTCrafting.syntax_error, 1);
        NbtCompound nc = new NbtCompound();
        NbtList l = new NbtList();
        l.add(NbtString.of(String.format("{\"text\":\"%s\"}", msg)));
        item.getOrCreateSubNbt("display").put("Lore", l);
        return item;
    }
    public NbtCraftingRecipe(CraftingRecipeCategory category) {
        super(category);
        NBTCrafting.LOGGER.info("NbtCraftingRecipe created!");
    }

    ArrayList<ItemStack> getInventory(RecipeInputInventory iv) {
        ArrayList<ItemStack> r = new ArrayList<>();
        for (int i = 0; i < iv.size(); i++) {
            ItemStack s = iv.getStack(i);
            if (!s.isEmpty()) {
                r.add(s);
            }
        }
        return r;
    }
    CraftingType getType(RecipeInputInventory inventory) {
        ArrayList<ItemStack> iv = getInventory(inventory);
        if (iv.isEmpty()) return CraftingType.INVALID;
        Item firstItem = iv.get(0).getItem();
        if (Util.stackCount(inventory, NBTCrafting.tag) == 1) {
            boolean success = true;
            for (ItemStack i : iv) {
                if (i.getItem() != NBTCrafting.tag && i.getItem() != Items.STICK) {
                    success = false;
                    break;
                }
            }
            return success ? CraftingType.CREATE_BYTE_TAG : CraftingType.INVALID;
        }
        if (firstItem == NBTCrafting.left_curly) {
            if (iv.size() == 1) return CraftingType.INVALID;
            for (int id = 1; id < iv.size(); id++) if (!compound_tag_allow.contains(iv.get(id).getItem())) return CraftingType.ERR_WRONG_COMPOUND_TAG_ITEM;
            return CraftingType.CREATE_COMPOUND_TAG;
        }
        if (firstItem == NBTCrafting.left_square)  {
            for (int id = 1; id < iv.size(); id++) {
                if (!list_tag_allow.contains(iv.get(id).getItem())) return CraftingType.ERR_WRONG_LIST_TAG_ITEM;
            }
            return CraftingType.CREATE_LIST_TAG;
        };
        if (firstItem == NBTCrafting.right_curly || firstItem == NBTCrafting.right_square) return CraftingType.ERR_WRONG_BRACE;
        int boat = 0;
        boolean hasNotBoat = false;
        int intTags = 0;
        boolean onlyIntTags = true;
        for (ItemStack is : iv) {
            Item i = is.getItem();
            if (ints_tag.contains(i)) intTags++;
            else onlyIntTags = false;
        }
        if (intTags == 1) {
            for (ItemStack is : iv) {
                Item i = is.getItem();
                if (ints_tag.contains(i)) continue;
                if (Registries.ITEM.getEntry(i).isIn(boatTag)) boat++;
                else hasNotBoat = true;
            }
            if (boat > 0) {
                if (hasNotBoat) {
                    return CraftingType.ERR_WRONG_FLOAT_CASTING;
                }
                else return switch (boat) {
                    case 1 -> CraftingType.CREATE_FLOAT_TAG;
                    case 2 -> CraftingType.CREATE_DOUBLE_TAG;
                    default -> CraftingType.ERR_TOO_MANY_BOAT; // 3~ boats
                };
            }
        }
        if (intTags > 0 && onlyIntTags) {
            return CraftingType.CONCATENATE_INTEGER;
        }
        if (iv.size() == 2) {
            if (iv.get(0).getItem() == NBTCrafting.float_tag && iv.get(1).getItem() == NBTCrafting.float_tag) return CraftingType.DIVIDE_FLOAT;
            if (iv.get(0).getItem() == NBTCrafting.double_tag && iv.get(1).getItem() == NBTCrafting.double_tag) return CraftingType.DIVIDE_DOUBLE;
        }
        boolean success = true;
        for (ItemStack is : iv) {
            Item i = is.getItem();
            if (i != NBTCrafting.compound_tag) {
                success = false;
                break;
            }
        }
        if (success) return CraftingType.CONCATENATE_COMPOUND_TAG;
        success = true;
        for (ItemStack is : iv) {
            Item i = is.getItem();
            if (i != NBTCrafting.list_tag) {
                success = false;
                break;
            }
        }
        if (success) return CraftingType.CONCATENATE_LIST_TAG;
        success = true;
        for (ItemStack is : iv) {
            Item i = is.getItem();
            if (i != NBTCrafting.string_tag) {
                success = false;
                break;
            }
        }
        if (success) return CraftingType.CONCATENATE_STRING_TAG;
        if (iv.size() == 2 && (iv.get(0).getItem() == NBTCrafting.compound_tag || iv.get(1).getItem() == NBTCrafting.compound_tag)) return CraftingType.APPLY_COMPOUND_TAG;
        return CraftingType.INVALID;
    }
    @Override
    public boolean matches(RecipeInputInventory inventory, World world) {
        NBTCrafting.LOGGER.info(String.format("%s : %s", getInventory(inventory), getType(inventory)));
        return getType(inventory) != CraftingType.INVALID;
    }
    @Override
    public ItemStack craft(RecipeInputInventory inventory, DynamicRegistryManager registryManager) {
        ArrayList<ItemStack> iv = getInventory(inventory);
        switch (getType(inventory)) {
            case CREATE_COMPOUND_TAG -> {
                NbtCompound result = new NbtCompound();
                String name = "";
                int last = iv.size() - 1;
                for (int id = 1; id < iv.size(); id++) { // 0번은 Left Curly
                    ItemStack is = iv.get(id);
                    Item i = is.getItem();
                    if (id % 2 == 1) { // 1, 3, 5, 7 번째 = Name이나 Right Curly 가능
                        if (id == last) {
                            if (i == NBTCrafting.right_curly) {
                                ItemStack r = new ItemStack(NBTCrafting.compound_tag, 1);
                                r.setNbt(result);
                                return r;
                            }
                            else return errItem("Expected closing bracket");
                        }
                        else {
                            if (i == NBTCrafting.name) {
                                NbtCompound nbt = is.getNbt();
                                if (nbt == null) {
                                    return errItem("Expected name");
                                }
                                name = nbt.getString("name");
                            } else if (i == NBTCrafting.right_curly) {
                                return errItem("Unexpected value after closing bracket");
                            }
                            else return errItem("Expected name");
                        }
                    } else { // 2, 4, 6, 8 번째 = XXX Tag 가능
                        NbtCompound nbt = is.getNbt();
                        if (i == NBTCrafting.byte_tag) {
                            if (nbt == null) {
                                return errItem("INTERNAL ERROR OH NO");
                            }
                            result.putByte(name, nbt.getByte("value"));
                        }
                        else if (i == NBTCrafting.short_tag) {
                            if (nbt == null) {
                                return errItem("INTERNAL ERROR OH NO");
                            }
                            result.putShort(name, nbt.getShort("value"));
                        }
                        else if (i == NBTCrafting.int_tag) {
                            if (nbt == null) {
                                return errItem("INTERNAL ERROR OH NO");
                            }
                            result.putInt(name, nbt.getInt("value"));
                        }
                        else if (i == NBTCrafting.long_tag) {
                            if (nbt == null) {
                                return errItem("INTERNAL ERROR OH NO");
                            }
                            result.putLong(name, nbt.getLong("value"));
                        }
                        else if (i == NBTCrafting.float_tag) {
                            if (nbt == null) {
                                return errItem("INTERNAL ERROR OH NO");
                            }
                            result.putFloat(name, nbt.getFloat("value"));
                        }
                        else if (i == NBTCrafting.double_tag) {
                            if (nbt == null) {
                                return errItem("INTERNAL ERROR OH NO");
                            }
                            result.putDouble(name, nbt.getDouble("value"));
                        }
                        else if (i == NBTCrafting.string_tag) {
                            if (nbt == null) {
                                return errItem("INTERNAL ERROR OH NO");
                            }
                            result.putString(name, nbt.getString("value"));
                        }
                        else if (i == NBTCrafting.list_tag) {
                            if (nbt == null || !nbt.contains("value", NbtElement.LIST_TYPE)) {
                                return errItem("INTERNAL ERROR OH NO");
                            }
                            result.put(name, nbt.get("value"));
                        }
                        else if (i == NBTCrafting.compound_tag) {
                            if (nbt == null) {
                                return errItem("INTERNAL ERROR OH NO");
                            }
                            result.put(name, nbt);
                        }
                        else return errItem("Excepted tag after name");
                    }
                }
            }
            case CREATE_LIST_TAG -> {
                NbtList result = new NbtList();
                int last = iv.size() - 1;
                Item type = null;
                for (int id = 1; id < iv.size(); id++) { // 0번은 Left Square
                    ItemStack is = iv.get(id);
                    Item i = is.getItem();
                    if (id == last) {
                        if (i == NBTCrafting.right_square) {
                            ItemStack r = new ItemStack(NBTCrafting.list_tag, 1);
                            r.getOrCreateNbt().put("value", result);
                            return r;
                        }
                        else return errItem("Expected closing bracket");
                    }
                    else {
                        if (i == NBTCrafting.right_square) {
                            return errItem("Unexpected value after closing bracket");
                        }
                        NbtCompound nbt = is.getNbt();
                        if (id == 1) {
                            type = i;
                        }
                        else {
                            if (type != i) {
                                return errItem(String.format("Can't add element of type %s to list %s", i == NBTCrafting.compound_tag ? nbt : nbt.get("value"), result));
                            }
                        }
                        if (i == NBTCrafting.byte_tag) {
                            if (nbt == null) {
                                return errItem("INTERNAL ERROR OH NO");
                            }
                            result.add(NbtByte.of(nbt.getByte("value")));
                        }
                        if (i == NBTCrafting.short_tag) {
                            if (nbt == null) {
                                return errItem("INTERNAL ERROR OH NO");
                            }
                            result.add(NbtShort.of(nbt.getShort("value")));
                        }
                        if (i == NBTCrafting.int_tag) {
                            if (nbt == null) {
                                return errItem("INTERNAL ERROR OH NO");
                            }
                            result.add(NbtInt.of(nbt.getInt("value")));
                        }
                        if (i == NBTCrafting.long_tag) {
                            if (nbt == null) {
                                return errItem("INTERNAL ERROR OH NO");
                            }
                            result.add(NbtLong.of(nbt.getLong("value")));
                        }
                        if (i == NBTCrafting.float_tag) {
                            if (nbt == null) {
                                return errItem("INTERNAL ERROR OH NO");
                            }
                            result.add(NbtFloat.of(nbt.getFloat("value")));
                        }
                        if (i == NBTCrafting.double_tag) {
                            if (nbt == null) {
                                return errItem("INTERNAL ERROR OH NO");
                            }
                            result.add(NbtDouble.of(nbt.getDouble("value")));
                        }
                        if (i == NBTCrafting.string_tag) {
                            if (nbt == null) {
                                return errItem("INTERNAL ERROR OH NO");
                            }
                            result.add(NbtString.of(nbt.getString("value")));
                        }
                        if (i == NBTCrafting.compound_tag) {
                            if (nbt == null) {
                                return errItem("INTERNAL ERROR OH NO");
                            }
                            result.add(nbt);
                        }
                        if (i == NBTCrafting.list_tag) {
                            if (nbt == null) {
                                return errItem("INTERNAL ERROR OH NO");
                            }
                            result.add(nbt.get("value"));
                        }
                    }
                }
            }
            case ERR_WRONG_BRACE -> {
                return errItem("Expected { or [");
            }
            case CREATE_BYTE_TAG -> {
                ItemStack r = new ItemStack(NBTCrafting.byte_tag);
                r.getOrCreateNbt().putByte("value", (byte)inventory.count(Items.STICK));
                return r;
            }
            case CREATE_FLOAT_TAG -> {
                for (ItemStack i : iv) {
                    if (ints_tag.contains(i.getItem())) {
                        NbtCompound nbt = i.getNbt();
                        if (nbt == null) {
                            return errItem("OH NO INTERNAL ERROR");
                        }
                        else {
                            ItemStack r = new ItemStack(NBTCrafting.float_tag);
                            r.getOrCreateNbt().putFloat("value", nbt.getLong("value"));
                            return r;
                        }
                    }
                }
            }
            case CREATE_DOUBLE_TAG -> {
                for (ItemStack i : iv) {
                    if (ints_tag.contains(i.getItem())) {
                        NbtCompound nbt = i.getNbt();
                        if (nbt == null) {
                            return errItem("OH NO INTERNAL ERROR");
                        }
                        else {
                            ItemStack r = new ItemStack(NBTCrafting.double_tag);
                            r.getOrCreateNbt().putDouble("value", nbt.getLong("value"));
                            return r;
                        }
                    }
                }

            }
            case ERR_TOO_MANY_BOAT -> {
                return errItem("Expected either single or double");
            }
            case ERR_WRONG_FLOAT_CASTING -> {
                return errItem("Unexpected entries in when casting to float");
            }
            case ERR_WRONG_COMPOUND_TAG_ITEM -> {
                return errItem("Unexpected value in compound tag: expected either name, tag or closing bracket");
            }
            case ERR_WRONG_LIST_TAG_ITEM -> {
                return errItem("Unexpected value in list: expected either tag or closing bracket");
            }
            case CONCATENATE_INTEGER -> {
                long result = 0;
                int bytes = 0;
                for (ItemStack is : iv) {
                    Item i = is.getItem();
                    NbtCompound nbt = is.getNbt();
                    if (nbt == null) {
                        return errItem("OH NO INTERNAL ERROR");
                    }
                    if (i == NBTCrafting.byte_tag) {
                        bytes += 1;
                        result *= 256;
                        result += (short)is.getNbt().getByte("value") & 255;
                    }
                    else if (i == NBTCrafting.short_tag) {
                        bytes += 2;
                        result *= 65536;
                        result += (int)is.getNbt().getShort("value") & 65535;
                    }
                    else if (i == NBTCrafting.int_tag) {
                        bytes += 4;
                        result *= 4294967296L;
                        result += (long)is.getNbt().getInt("value") & 4294967295L;
                    }
                    else if (i == NBTCrafting.long_tag) {
                        bytes += 8;
                        result = is.getNbt().getLong("value");
                    }
                }
                if (bytes > 8) {
                    return errItem(String.format("Total number of bytes (%d) exceeds 8", bytes));
                }
                switch (bytes) {
                    case 1 -> {
                        ItemStack r = new ItemStack(NBTCrafting.byte_tag, 1);
                        r.getOrCreateNbt().putByte("value", (byte)result);
                        return r;
                    }
                    case 2 -> {
                        ItemStack r = new ItemStack(NBTCrafting.short_tag, 1);
                        r.getOrCreateNbt().putShort("value", (short)result);
                        return r;
                    }
                    case 4 -> {
                        ItemStack r = new ItemStack(NBTCrafting.int_tag, 1);
                        r.getOrCreateNbt().putInt("value", (int)result);
                        return r;
                    }
                    case 8 -> {
                        ItemStack r = new ItemStack(NBTCrafting.long_tag, 1);
                        r.getOrCreateNbt().putLong("value", result);
                        return r;
                    }
                    default -> {
                        return errItem(String.format("Number of bytes (%d) is not power of 2", bytes));
                    }
                }
            }
            case CONCATENATE_COMPOUND_TAG -> {
                NbtCompound result = new NbtCompound();
                for (ItemStack is : iv) {
                    NbtCompound nbt = is.getNbt();
                    if (nbt == null) return errItem("OH NO INTERNAL ERROR");
                    for (String k : nbt.getKeys()) {
                        result.put(k, nbt.get(k));
                    }
                }
                ItemStack r = new ItemStack(NBTCrafting.compound_tag, 1);
                r.setNbt(result);
                return r;
            }
            case CONCATENATE_LIST_TAG -> {
                NbtList result = new NbtList();
                for (ItemStack is : iv) {
                    NbtCompound nbt = is.getNbt();
                    if (nbt == null) return errItem("OH NO INTERNAL ERROR");
                    NbtList l = (NbtList)nbt.get("value");
                    if (l == null) return errItem("OH NO INTERNAL ERROR");
                    result.addAll(l);
                }
                ItemStack r = new ItemStack(NBTCrafting.list_tag, 1);
                r.getOrCreateNbt().put("value", result);
                return r;
            }
            case CONCATENATE_STRING_TAG -> {
                StringBuilder result = new StringBuilder();
                for (ItemStack is : iv) {
                    NbtCompound nbt = is.getNbt();
                    if (nbt == null) return errItem("OH NO INTERNAL ERROR");
                    result.append(nbt.getString("value"));
                }
                ItemStack r = new ItemStack(NBTCrafting.string_tag, 1);
                r.getOrCreateNbt().putString("value", result.toString());
                return r;
            }
            case DIVIDE_FLOAT -> {
                NbtCompound nbt1 = iv.get(0).getNbt();
                NbtCompound nbt2 = iv.get(1).getNbt();
                if (nbt1 == null || nbt2 == null) {
                    return errItem("OH NO INTERNAL ERROR");
                }
                ItemStack r = new ItemStack(NBTCrafting.float_tag, 1);
                r.getOrCreateNbt().putFloat("value", nbt1.getFloat("value") / nbt2.getFloat("value"));
                return r;
            }
            case DIVIDE_DOUBLE -> {
                NbtCompound nbt1 = iv.get(0).getNbt();
                NbtCompound nbt2 = iv.get(1).getNbt();
                if (nbt1 == null || nbt2 == null) {
                    return errItem("OH NO INTERNAL ERROR");
                }
                ItemStack r = new ItemStack(NBTCrafting.double_tag, 1);
                r.getOrCreateNbt().putDouble("value", nbt1.getDouble("value") / nbt2.getDouble("value"));
                return r;
            }
            case APPLY_COMPOUND_TAG -> {
                ItemStack a = iv.get(0);
                ItemStack b = iv.get(1);
                if (a.getItem() == NBTCrafting.compound_tag) {
                    NbtCompound nbt = a.getNbt();
                    if (nbt == null) return errItem("OH NO INTERNAL ERROR");
                    ItemStack r = new ItemStack(b.getItem(), 1);
                    r.setNbt(nbt);
                    return r;
                }
                else {
                    NbtCompound nbt = b.getNbt();
                    if (nbt == null) return errItem("OH NO INTERNAL ERROR");
                    ItemStack r = new ItemStack(a.getItem(), 1);
                    r.setNbt(nbt);
                    return r;
                }
            }
        }
        return errItem("OH NO INTERNAL ERROR");
    }

    @Override
    public boolean fits(int width, int height) {
        return true;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return NBTCrafting.recipe_serializer;
    }
}
