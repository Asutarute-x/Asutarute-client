package dev.asutarute.client.audio;

import dev.asutarute.client.AsutaruteClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public final class GuiSounds {
   public static final SoundEvent HOVER = register("gui.hover");
   public static final SoundEvent CLICK = register("gui.click");
   public static final SoundEvent RCLICK = register("gui.rclick");

   private static boolean enabled = true;

   private GuiSounds() {
   }

   public static void register() {
   }

   public static void setEnabled(boolean value) {
      enabled = value;
   }

   public static void playHover() {
      play(HOVER, 0.35F, 1.0F);
   }

   public static void playClick() {
      play(CLICK, 0.5F, 1.0F);
   }

   public static void playRightClick() {
      play(RCLICK, 0.5F, 1.0F);
   }

   private static void play(SoundEvent sound, float volume, float pitch) {
      if (!enabled) {
         return;
      }
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft == null || minecraft.getSoundManager() == null) {
         return;
      }
      minecraft.getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch, volume));
   }

   private static SoundEvent register(String path) {
      Identifier id = Identifier.fromNamespaceAndPath(AsutaruteClient.MOD_ID, path);
      return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
   }
}
