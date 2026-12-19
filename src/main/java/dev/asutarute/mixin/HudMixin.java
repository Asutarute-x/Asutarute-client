package dev.asutarute.mixin;

import dev.asutarute.client.ClientAccess;
import dev.asutarute.client.events.HudRenderEvent;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public class HudMixin {
   @Inject(method = "extractRenderState", at = @At("TAIL"))
   private void asutarute$postHudRender(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo callback) {
      ClientAccess.eventBus.post(HudRenderEvent.create(graphics, deltaTracker));
   }
}
