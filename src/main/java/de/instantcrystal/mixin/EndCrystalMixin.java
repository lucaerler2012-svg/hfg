package de.instantcrystal.mixin;

import de.instantcrystal.PlacedCrystal;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {EndCrystal.class})
public class EndCrystalMixin {
    @Inject(method = {"tick"}, at = {@At(value = "HEAD")})
    private void instantcrystal$hitPlacedCrystal(CallbackInfo ci) {
        EndCrystal self = (EndCrystal) (Object) this;
        if (!(self.level() instanceof ClientLevel)) {
            return;
        }
        if (self.isRemoved()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.gameMode == null) {
            return;
        }
        // take() gibt nur true, wenn der Kristall in der Warteschlange ist
        // UND der Mindestabstand zum letzten Schlag vorbei ist.
        // Sonst bleibt er in der Schlange und wird im naechsten Tick erneut geprueft.
        if (!PlacedCrystal.take(self.blockPosition())) {
            return;
        }
        minecraft.gameMode.attack((Player) minecraft.player, (Entity) self);
    }
}
