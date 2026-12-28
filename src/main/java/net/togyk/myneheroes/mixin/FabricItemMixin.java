package net.togyk.myneheroes.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.item.v1.EnchantingContext;
import net.fabricmc.fabric.api.item.v1.FabricItem;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.togyk.myneheroes.util.ModTags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Environment(EnvType.CLIENT)
@Mixin(FabricItem.class)
public interface FabricItemMixin {
    @ModifyReturnValue(method = "canBeEnchantedWith", at = @At("RETURN"))
    private boolean canBeEnchantedWithLoyalty(boolean original, ItemStack stack, RegistryEntry<Enchantment> enchantment, EnchantingContext context) {
        return original || (stack.isIn(ModTags.Items.LOYALTY) && enchantment.matchesKey(Enchantments.LOYALTY));
    }
}
