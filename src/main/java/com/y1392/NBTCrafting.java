package com.y1392;

import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtString;
import net.minecraft.recipe.*;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class NBTCrafting implements ModInitializer {
	public static final String MOD_ID = "nbtcrafting";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static Item bit;
	public static Item byte_tag;
	public static Item compound_tag;
	public static Item double_tag;
	public static Item float_tag;
	public static Item int_tag;
	public static Item left_curly;
	public static Item left_square;
	public static Item list_tag;
	public static Item long_tag;
	public static Item name;
	public static Item right_curly;
	public static Item right_square;
	public static Item short_tag;
	public static Item string_tag;
	public static Item syntax_error;
	public static Item tag;
	public static Item[] disable_change_name;
	public static Item[] nbt_crafting_active;
	// bit byte_tag compound_tag double_tag float_tag int_tag left_curly left_square long_tag right_curly right_square short_tag string_tag syntax_error
	public static NbtCraftingRecipeSerializer recipe_serializer;
	@Override
	public void onInitialize() {
		Item.Settings normal = new Item.Settings();
		bit = new Item(normal);
		byte_tag = new Item(normal) {
			@Override
			public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
				NbtCompound nbt = stack.getNbt();
				if (nbt != null) {
					tooltip.add(Text.literal(String.valueOf(nbt.getByte("value")) + "b").formatted(Formatting.GREEN));
				}
			}
		};
		compound_tag = new Item(normal) {
			@Override
			public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
				NbtCompound nbt = stack.getNbt();
				if (nbt != null) {
					tooltip.add(Text.literal(nbt.toString()).formatted(Formatting.GREEN));
				}
			}
		};
		double_tag = new Item(normal) {
			@Override
			public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
				NbtCompound nbt = stack.getNbt();
				if (nbt != null) {
					tooltip.add(Text.literal(nbt.getDouble("value") + "d").formatted(Formatting.GREEN));
				}
			}
		};
		float_tag = new Item(normal) {
			@Override
			public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
				NbtCompound nbt = stack.getNbt();
				if (nbt != null) {
					tooltip.add(Text.literal(nbt.getFloat("value") + "f").formatted(Formatting.GREEN));
				}
			}
		};
		int_tag = new Item(normal) {
			@Override
			public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
				NbtCompound nbt = stack.getNbt();
				if (nbt != null) {
					tooltip.add(Text.literal(String.valueOf(nbt.getInt("value"))).formatted(Formatting.GREEN));
				}
			}
		};
		left_curly = new Item(normal);
		left_square = new Item(normal);
		list_tag = new Item(normal) {
			@Override
			public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
				NbtCompound nbt = stack.getNbt();
				if (nbt != null && nbt.contains("value", NbtElement.LIST_TYPE)) tooltip.add(Text.literal(Objects.requireNonNull(nbt.get("value")).toString()).formatted(Formatting.GREEN));
			}
		};
		long_tag = new Item(normal) {
			@Override
			public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
				NbtCompound nbt = stack.getNbt();
				if (nbt != null) {
					tooltip.add(Text.literal(nbt.getLong("value") + "L").formatted(Formatting.GREEN));
				}
			}
		};
		name = new Item(normal) {
			@Override
			public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
				NbtCompound nbt = stack.getNbt();
				if (nbt != null) {
					tooltip.add(Text.literal(nbt.getString("name")).formatted(Formatting.GREEN));
				}
			}
		};
		right_curly = new Item(normal);
		right_square = new Item(normal);
		short_tag = new Item(normal) {
			@Override
			public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
				NbtCompound nbt = stack.getNbt();
				if (nbt != null) {
					tooltip.add(Text.literal(String.valueOf(nbt.getShort("value")) + "s").formatted(Formatting.GREEN));
				}
			}
		};
		string_tag = new Item(normal) {
			@Override
			public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
				NbtCompound nbt = stack.getNbt();
				if (nbt != null) {
					tooltip.add(Text.literal(nbt.getString("value")).formatted(Formatting.GREEN));
				}
			}
		};
		syntax_error = new Item(normal);
		tag = new Item(normal);
		//disable_change_name = new Item[] {byte_tag, compound_tag, double_tag, float_tag, int_tag, long_tag, short_tag};
		disable_change_name = new Item[] {byte_tag, double_tag, float_tag, int_tag, long_tag, short_tag};
		nbt_crafting_active = new Item[] {byte_tag, compound_tag, double_tag, float_tag, int_tag, left_curly, left_square, long_tag, right_curly, right_square, short_tag, string_tag, tag};
		recipe_serializer = Registry.register(Registries.RECIPE_SERIALIZER, new Identifier("nbtcrafting:nbt_crafting"), new NbtCraftingRecipeSerializer());
		Registry.register(Registries.ITEM, Identifier.of(NBTCrafting.MOD_ID, "bit"), bit);
		Registry.register(Registries.ITEM, Identifier.of(NBTCrafting.MOD_ID, "byte_tag"), byte_tag);
		Registry.register(Registries.ITEM, Identifier.of(NBTCrafting.MOD_ID, "compound_tag"), compound_tag);
		Registry.register(Registries.ITEM, Identifier.of(NBTCrafting.MOD_ID, "double_tag"), double_tag);
		Registry.register(Registries.ITEM, Identifier.of(NBTCrafting.MOD_ID, "float_tag"), float_tag);
		Registry.register(Registries.ITEM, Identifier.of(NBTCrafting.MOD_ID, "int_tag"), int_tag);
		Registry.register(Registries.ITEM, Identifier.of(NBTCrafting.MOD_ID, "left_curly"), left_curly);
		Registry.register(Registries.ITEM, Identifier.of(NBTCrafting.MOD_ID, "left_square"), left_square);
		Registry.register(Registries.ITEM, Identifier.of(NBTCrafting.MOD_ID, "long_tag"), long_tag);
		Registry.register(Registries.ITEM, Identifier.of(NBTCrafting.MOD_ID, "list_tag"), list_tag);
		Registry.register(Registries.ITEM, Identifier.of(NBTCrafting.MOD_ID, "name"), name);
		Registry.register(Registries.ITEM, Identifier.of(NBTCrafting.MOD_ID, "right_curly"), right_curly);
		Registry.register(Registries.ITEM, Identifier.of(NBTCrafting.MOD_ID, "right_square"), right_square);
		Registry.register(Registries.ITEM, Identifier.of(NBTCrafting.MOD_ID, "short_tag"), short_tag);
		Registry.register(Registries.ITEM, Identifier.of(NBTCrafting.MOD_ID, "string_tag"), string_tag);
		Registry.register(Registries.ITEM, Identifier.of(NBTCrafting.MOD_ID, "syntax_error"), syntax_error);
		Registry.register(Registries.ITEM, Identifier.of(NBTCrafting.MOD_ID, "tag"), tag);
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.REDSTONE).register((g) -> {
			g.add(bit);
			g.add(byte_tag);
			g.add(compound_tag);
			g.add(double_tag);
			g.add(float_tag);
			g.add(int_tag);
			g.add(left_curly);
			g.add(left_square);
			g.add(list_tag);
			g.add(long_tag);
			g.add(name);
			g.add(right_curly);
			g.add(right_square);
			g.add(short_tag);
			g.add(string_tag);
			g.add(syntax_error);
			g.add(tag);
		});
	}
}