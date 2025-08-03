package com.y1392.mixin;

import com.y1392.NBTCrafting;
import com.y1392.Util;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Inject(at = @At("HEAD"), method = "setCustomName", cancellable = true)
    void setCustomName(Text name, CallbackInfoReturnable<ItemStack> cir)
    {
        ItemStack th = (ItemStack)(Object)this;
        Item it = th.getItem();
        if (Util.contains(it, NBTCrafting.disable_change_name))
        {
            cir.setReturnValue(th);
            return;
        }
        if (it == NBTCrafting.name || it == NBTCrafting.string_tag) {
            th.getOrCreateNbt().putString(it == NBTCrafting.string_tag ? "value" : "name", name.getString());
            cir.setReturnValue(th);
        }
    }
}
