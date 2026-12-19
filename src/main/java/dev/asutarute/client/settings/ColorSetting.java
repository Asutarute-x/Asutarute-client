package dev.asutarute.client.settings;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.awt.Color;
import java.util.function.Predicate;

public final class ColorSetting extends Setting<Color> {
   public ColorSetting(String name, Color defaultValue) {
      super(name, defaultValue);
   }

   public ColorSetting(String name, Color defaultValue, Predicate<? super Color> visibilityPredicate) {
      super(name, defaultValue, visibilityPredicate);
   }

   @Override
   public void fromJson(JsonElement json) {
      if (json.isJsonPrimitive()) {
         this.setValue(new Color(json.getAsInt(), true));
      } else if (json.isJsonArray() && json.getAsJsonArray().size() >= 3) {
         JsonArray array = json.getAsJsonArray();
         int red = array.get(0).getAsInt();
         int green = array.get(1).getAsInt();
         int blue = array.get(2).getAsInt();
         int alpha = array.size() > 3 ? array.get(3).getAsInt() : 255;
         this.setValue(new Color(red, green, blue, alpha));
      }
   }

   @Override
   public JsonElement toJson() {
      return new JsonPrimitive(this.getValue().getRGB());
   }

   @Override
   public void parseValue(String text) {
      try {
         String hex = text.startsWith("#") ? text.substring(1) : text;
         if (hex.length() == 6) {
            hex = "FF" + hex;
         }
         if (hex.length() == 8) {
            this.setValue(new Color((int)Long.parseLong(hex, 16), true));
         }
      } catch (NumberFormatException ignored) {
      }
   }
}
