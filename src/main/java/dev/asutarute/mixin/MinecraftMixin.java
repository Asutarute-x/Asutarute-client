package dev.asutarute.mixin;

import dev.asutarute.client.AsutaruteClient;
import dev.asutarute.client.ClientAccess;
import dev.asutarute.client.ClientContext;
import dev.asutarute.client.events.MinecraftTickEvent;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public class MinecraftMixin {
   @Unique
   private boolean asutarute$shutdownSaveStarted;

   @Inject(method = "tick", at = @At("HEAD"))
   private void asutarute$postTick(CallbackInfo callback) {
      ClientAccess.eventBus.post(MinecraftTickEvent.INSTANCE);
   }

   @Inject(method = "createTitle", at = @At("HEAD"), cancellable = true)
   private void asutarute$customTitle(CallbackInfoReturnable<String> callback) {
      callback.setReturnValue(AsutaruteClient.NAME);
   }

   @Inject(method = "close", at = @At("HEAD"))
   private void asutarute$saveOnClose(CallbackInfo callback) {
      if (this.asutarute$shutdownSaveStarted || ClientContext.configurationManager == null) {
         return;
      }
      this.asutarute$shutdownSaveStarted = true;
      ClientContext.configurationManager.save();
   }
}
