package dev.asutarute.client.render;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class GuiDrawUtils {
   private GuiDrawUtils() {
   }

   public static void fillRect(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int color) {
      if (width <= 0 || height <= 0 || (color >>> 24) == 0) {
         return;
      }
      graphics.fill(x, y, x + width, y + height, color);
   }
}
