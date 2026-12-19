package dev.asutarute.client.utils;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import dev.asutarute.client.ClientAccess;
import dev.asutarute.client.modules.Keybind;
import java.util.Locale;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.glfw.GLFW;

public final class KeyUtils implements ClientAccess {
   private KeyUtils() {
   }

   public static String getKeyName(Keybind binding) {
      return getKeyName(binding.code(), binding.mouse());
   }

   public static String getKeyName(int keyCode, boolean mouse) {
      if (keyCode < 0) {
         return "NONE";
      }
      if (mouse) {
         return "MOUSE" + keyCode;
      }
      InputConstants.Key key = InputConstants.getKey(new KeyEvent(keyCode, 0, 0));
      return key.getName().replace("key.keyboard.", "").replace(".", "_").toUpperCase(Locale.ROOT);
   }

   public static boolean isPhysicallyDown(Keybind binding) {
      return binding.mouse() ? isPhysicalMouseButtonDown(binding.code()) : isPhysicalKeyDown(binding.code());
   }

   public static boolean isPhysicalMouseButtonDown(int button) {
      Window window = ClientAccess.minecraft().getWindow();
      return GLFW.glfwGetMouseButton(window.handle(), button) == GLFW.GLFW_PRESS;
   }

   public static boolean isPhysicalKeyDown(int keyCode) {
      if (keyCode <= 7) {
         return false;
      }
      Window window = ClientAccess.minecraft().getWindow();
      return GLFW.glfwGetKey(window.handle(), keyCode) == GLFW.GLFW_PRESS;
   }

   public static boolean isShiftDown() {
      return isPhysicalKeyDown(GLFW.GLFW_KEY_LEFT_SHIFT);
   }

   public static boolean isControlDown() {
      return isPhysicalKeyDown(GLFW.GLFW_KEY_LEFT_CONTROL);
   }

   public static boolean isAltDown() {
      return isPhysicalKeyDown(GLFW.GLFW_KEY_LEFT_ALT);
   }
}
