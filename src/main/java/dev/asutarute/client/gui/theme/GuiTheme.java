package dev.asutarute.client.gui.theme;

import dev.asutarute.client.modules.client.ClickGuiModule;
import dev.asutarute.client.render.ColorUtils;

public final class GuiTheme {
   private GuiTheme() {
   }

   public static int panelBackground(ClickGuiModule config) {
      return ColorUtils.toArgb(22, 22, 22, config.backgroundAlpha.getValue());
   }

   public static int headerBackground(ClickGuiModule config) {
      return ColorUtils.toArgb(22, 22, 22, config.backgroundAlpha.getValue());
   }

   public static int textPrimary() {
      return 0xFFF4F5FA;
   }

   public static int textSecondary() {
      return 0xFFB2B6C8;
   }

   public static int textMuted() {
      return 0xFF7B8096;
   }

   public static int track() {
      return ColorUtils.toArgb(255, 255, 255, 28);
   }
}
