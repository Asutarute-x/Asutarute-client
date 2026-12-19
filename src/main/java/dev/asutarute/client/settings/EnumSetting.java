package dev.asutarute.client.settings;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import dev.asutarute.client.config.EnumJsonConverter;
import java.util.function.Predicate;

public final class EnumSetting<E extends Enum<E> & NamedEntry> extends Setting<E> {
   private final EnumJsonConverter<E> converter;

   public EnumSetting(String name, E defaultValue) {
      this(name, defaultValue, null);
   }

   public EnumSetting(String name, E defaultValue, Predicate<? super E> visibilityPredicate) {
      super(name, defaultValue, visibilityPredicate);
      this.converter = new EnumJsonConverter<>(defaultValue.getDeclaringClass());
   }

   @Override
   public void fromJson(JsonElement json) {
      this.setValue(this.converter.fromJson(json, this.getDefaultValue()));
   }

   @Override
   public JsonElement toJson() {
      return this.converter.toJson(this.getValue());
   }

   @Override
   public void parseValue(String text) {
      this.fromJson(new JsonPrimitive(text));
   }
}
