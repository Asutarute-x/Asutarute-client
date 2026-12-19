package dev.asutarute.client.modules.client;

import dev.asutarute.client.ClientAccess;
import dev.asutarute.client.events.EventHandler;
import dev.asutarute.client.events.MinecraftTickEvent;
import dev.asutarute.client.gui.screens.ClickGuiScreen;
import dev.asutarute.client.modules.Keybind;
import dev.asutarute.client.modules.Module;
import dev.asutarute.client.modules.ModuleCategory;
import dev.asutarute.client.settings.BooleanSetting;
import dev.asutarute.client.settings.ColorSetting;
import dev.asutarute.client.settings.NumberSetting;
import java.awt.Color;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public final class ClickGuiModule extends Module {
   private static ClickGuiModule instance;
   public final ColorSetting accent = this.add(new ColorSetting("Accent", new Color(0x00DECB)));
   public final NumberSetting<Integer> backgroundAlpha = this.add(new NumberSetting<>("BgAlpha", 80, 80, 255));
   public final NumberSetting<Integer> panelWidth = this.add(new NumberSetting<>("Width", 80, 72, 160));
   public final NumberSetting<Float> uiScale = this.add(new NumberSetting<>("Scale", 1.0F, 0.5F, 2.0F));
   public final BooleanSetting autoScale = this.add(new BooleanSetting("AutoScale", true));
   public final BooleanSetting blur = this.add(new BooleanSetting("Blur", true));
   public final BooleanSetting animations = this.add(new BooleanSetting("Animations", true));
   public final BooleanSetting sound = this.add(new BooleanSetting("Sound", true));
   private boolean changingScreen;

   public ClickGuiModule() {
      super("ClickGui", "Client ClickGui", ModuleCategory.CLIENT);
      this.setKeybind(Keybind.toggle(GLFW.GLFW_KEY_RIGHT_SHIFT, false));
      instance = this;
   }

   public static ClickGuiModule getInstance() {
      return instance;
   }

   @Override
   public void onEnable() {
      if (this.changingScreen) {
         return;
      }
      Minecraft minecraft = ClientAccess.minecraft();
      if (minecraft == null || minecraft.player == null || minecraft.level == null || minecraft.gui == null) {
         this.disable();
         return;
      }
      this.changingScreen = true;
      try {
         if (!(minecraft.gui.screen() instanceof ClickGuiScreen)) {
            minecraft.gui.setScreen(new ClickGuiScreen(this));
         }
      } finally {
         this.changingScreen = false;
      }
   }

   @Override
   public void onDisable() {
      if (this.changingScreen) {
         return;
      }
      Minecraft minecraft = ClientAccess.minecraft();
      if (minecraft == null || minecraft.gui == null) {
         return;
      }
      this.changingScreen = true;
      try {
         if (minecraft.gui.screen() instanceof ClickGuiScreen) {
            minecraft.gui.setScreen(null);
         }
      } finally {
         this.changingScreen = false;
      }
   }

   @EventHandler
   private void onTick(MinecraftTickEvent event) {
      Minecraft minecraft = ClientAccess.minecraft();
      if (minecraft == null || minecraft.gui == null) {
         return;
      }
      if (this.isToggled() && !(minecraft.gui.screen() instanceof ClickGuiScreen)) {
         this.setToggled(false);
      }
   }
}
