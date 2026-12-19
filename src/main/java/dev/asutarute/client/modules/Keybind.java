package dev.asutarute.client.modules;

import dev.asutarute.client.settings.NamedEntry;
import dev.asutarute.client.utils.KeyUtils;

public record Keybind(int code, Keybind.Mode mode, boolean mouse) {
   public static final Keybind UNBOUND = new Keybind(-1, Keybind.Mode.TOGGLE, false);

   public boolean isUnbound() {
      return this.code < 0;
   }

   public static Keybind toggle(int code, boolean mouse) {
      return new Keybind(code, Keybind.Mode.TOGGLE, mouse);
   }

   public Keybind withCode(int code) {
      return new Keybind(code, this.mode, this.mouse);
   }

   public Keybind withMode(Keybind.Mode mode) {
      return new Keybind(this.code, mode, this.mouse);
   }

   public Keybind withMouse(boolean mouse) {
      return new Keybind(this.code, this.mode, mouse);
   }

   public String getDisplayName() {
      return KeyUtils.getKeyName(this);
   }

   public enum Mode implements NamedEntry {
      TOGGLE("Toggle", "toggle"),
      HOLD("Hold", "hold"),
      HOLD_REVERSE("ReverseHold", "hold_reverse");

      private final String displayName;
      private final String serializedName;

      Mode(String displayName, String serializedName) {
         this.displayName = displayName;
         this.serializedName = serializedName;
      }

      @Override
      public String getName() {
         return this.displayName;
      }

      public String getSerializedName() {
         return this.serializedName;
      }

      public static Mode fromSerializedName(String value) {
         return switch (value.trim().toLowerCase()) {
            case "hold" -> HOLD;
            case "hold_reverse" -> HOLD_REVERSE;
            default -> TOGGLE;
         };
      }
   }
}
