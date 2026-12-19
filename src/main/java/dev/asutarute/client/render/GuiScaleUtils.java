package dev.asutarute.client.render;

import dev.asutarute.client.modules.client.ClickGuiModule;

public final class GuiScaleUtils {
   public static final float BASE_PHYSICAL_SCALE = 2.0F;
   public static final float MIN_SCALE = 0.25F;
   public static final float MAX_SCALE = 4.0F;

   private GuiScaleUtils() {
   }

   public static float computeScale(ClickGuiModule config, int guiScale) {
      float base = config.autoScale.getValue() ? BASE_PHYSICAL_SCALE / Math.max(1, guiScale) : 1.0F;
      return clamp(base * config.uiScale.getValue(), MIN_SCALE, MAX_SCALE);
   }

   public static float clamp(float value, float minimum, float maximum) {
      return Math.max(minimum, Math.min(maximum, value));
   }
}
