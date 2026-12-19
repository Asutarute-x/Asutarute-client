package dev.asutarute.mixin;

import dev.asutarute.client.ClientAccess;
import dev.asutarute.client.events.InputPressEvent;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public class KeyboardHandlerMixin {
   @Shadow
   @Final
   private Minecraft minecraft;

   @Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
   private void asutarute$postKeyPress(long windowHandle, int action, KeyEvent keyEvent, CallbackInfo callback) {
      if (action != GLFW.GLFW_PRESS || keyEvent.key() < 0 || this.minecraft.gui.screen() != null) {
         return;
      }
      InputPressEvent event = new InputPressEvent(keyEvent.key(), false);
      ClientAccess.eventBus.post(event);
      if (event.isCancelled() || this.minecraft.gui.screen() != null) {
         callback.cancel();
      }
   }
}
