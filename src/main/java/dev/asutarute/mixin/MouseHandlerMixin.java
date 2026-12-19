package dev.asutarute.mixin;

import dev.asutarute.client.ClientAccess;
import dev.asutarute.client.events.InputPressEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin {
   @Shadow
   @Final
   private Minecraft minecraft;

   @Inject(method = "onButton", at = @At("HEAD"), cancellable = true)
   private void asutarute$postMouseButton(long windowHandle, MouseButtonInfo buttonInfo, int action, CallbackInfo callback) {
      if (action != GLFW.GLFW_PRESS || this.minecraft.gui.screen() != null) {
         return;
      }
      InputPressEvent event = new InputPressEvent(buttonInfo.button(), true);
      ClientAccess.eventBus.post(event);
      if (event.isCancelled() || this.minecraft.gui.screen() != null) {
         callback.cancel();
      }
   }
}
