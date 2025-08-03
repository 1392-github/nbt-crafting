package com.y1392;

import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.y1392.NbtCraftingRecipe;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.book.CraftingRecipeCategory;
import net.minecraft.util.Identifier;

public class NbtCraftingRecipeSerializer implements RecipeSerializer<NbtCraftingRecipe> {
    public NbtCraftingRecipeSerializer()
    {
        NBTCrafting.LOGGER.info("NbtCraftingRecipeSerializer created!");
    }
    @Override
    public Codec<NbtCraftingRecipe> codec() {
        return Codec.unit(new NbtCraftingRecipe(CraftingRecipeCategory.MISC));
    }

    @Override
    public NbtCraftingRecipe read(PacketByteBuf buf) {
        return new NbtCraftingRecipe(CraftingRecipeCategory.MISC);
    }

    @Override
    public void write(PacketByteBuf buf, NbtCraftingRecipe recipe) {}
}
