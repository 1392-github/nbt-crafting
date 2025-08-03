package com.y1392.mixin.client;

import com.y1392.NBTCrafting;
import net.minecraft.client.gui.screen.ingame.AnvilScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.screen.ScreenHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilScreen.class)
public abstract class AnvilScreenMixin {
    @Shadow
    private TextFieldWidget nameField;
    @Inject(at = @At("HEAD"), method = "onSlotUpdate", cancellable = true)
    void onSlotUpdate(ScreenHandler handler, int slotId, ItemStack stack, CallbackInfo ci) {
        AnvilScreen th = (AnvilScreen)(Object)this;
        if (slotId == 0 && (stack.getItem() == NBTCrafting.name || stack.getItem() == NBTCrafting.string_tag))
        {
            NbtCompound nbt = stack.getNbt();
            nameField.setText(nbt == null ? "" : nbt.getString(stack.getItem() == NBTCrafting.string_tag ? "value" : "name"));
            nameField.setEditable(!stack.isEmpty());
            th.setFocused(nameField);
            ci.cancel();
        }
    }
}
