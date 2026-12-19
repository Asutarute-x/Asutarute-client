package dev.asutarute.client.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import dev.asutarute.client.settings.NamedEntry;

public final class EnumJsonConverter<E extends Enum<E>> {
   private final Class<E> enumClass;

   public EnumJsonConverter(Class<E> enumClass) {
      this.enumClass = enumClass;
   }

   public JsonElement toJson(E value) {
      if (value instanceof NamedEntry named) {
         return new JsonPrimitive(named.getName());
      }
      return new JsonPrimitive(value.name());
   }

   public E fromJson(JsonElement json, E fallback) {
      String name = json.getAsString();
      for (E candidate : this.enumClass.getEnumConstants()) {
         String candidateName = candidate instanceof NamedEntry named ? named.getName() : candidate.name();
         if (candidateName.equalsIgnoreCase(name) || candidate.name().equalsIgnoreCase(name)) {
            return candidate;
         }
      }
      return fallback;
   }
}
