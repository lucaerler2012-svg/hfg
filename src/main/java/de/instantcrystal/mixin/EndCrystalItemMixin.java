package de.instantcrystal.mixin;

import de.instantcrystal.PlacedCrystal;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.EndCrystalItem;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = {EndCrystalItem.class})
public class EndCrystalItemMixin {
    @Inject(method = {"useOn"}, at = {@At(value = "RETURN")})
    private void instantcrystal$rememberPlacement(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        if (!cir.getReturnValue().consumesAction()) {
            return;
        }
        if (!(context.getLevel() instanceof ClientLevel)) {
            return;
        }
        PlacedCrystal.remember(context.getClickedPos().above());
    }
}
