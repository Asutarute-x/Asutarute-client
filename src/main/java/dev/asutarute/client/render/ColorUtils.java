package dev.asutarute.client.render;

import java.awt.Color;

public final class ColorUtils {
   private ColorUtils() {
   }

   public static int toArgb(int red, int green, int blue, int alpha) {
      return (alpha & 255) << 24 | (red & 255) << 16 | (green & 255) << 8 | blue & 255;
   }

   public static int withAlpha(Color color, int alpha) {
      return toArgb(color.getRed(), color.getGreen(), color.getBlue(), alpha);
   }

   public static int withAlpha(int argb, int alpha) {
      return (alpha & 255) << 24 | argb & 0x00FFFFFF;
   }

   public static int scaleAlpha(int argb, float factor) {
      int alpha = Math.max(0, Math.min(255, (int)((argb >>> 24) * factor)));
      return (argb & 0x00FFFFFF) | alpha << 24;
   }

   public static int lerpArgb(int from, int to, float progress) {
      float t = Math.max(0.0F, Math.min(1.0F, progress));
      int alpha = (int)((from >>> 24) + ((to >>> 24) - (from >>> 24)) * t);
      int red = (int)(((from >> 16) & 255) + (((to >> 16) & 255) - ((from >> 16) & 255)) * t);
      int green = (int)(((from >> 8) & 255) + (((to >> 8) & 255) - ((from >> 8) & 255)) * t);
      int blue = (int)((from & 255) + ((to & 255) - (from & 255)) * t);
      return toArgb(red, green, blue, alpha);
   }

   public static int brighten(Color color, float amount) {
      return lerpArgb(color.getRGB(), 0xFFFFFFFF, amount);
   }
}
