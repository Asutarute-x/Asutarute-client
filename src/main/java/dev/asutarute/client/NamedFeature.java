package dev.asutarute.client;

import dev.asutarute.client.settings.NamedEntry;
import java.util.Objects;

public class NamedFeature implements NamedEntry {
   private final String name;
   private String description = "";

   public NamedFeature(String name) {
      this.name = name;
   }

   @Override
   public String getName() {
      return this.name;
   }

   public String getDescription() {
      return this.description;
   }

   public void setDescription(String description) {
      this.description = description;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      }
      if (other == null || this.getClass() != other.getClass()) {
         return false;
      }
      NamedFeature feature = (NamedFeature)other;
      return Objects.equals(this.name, feature.name);
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.name);
   }
}
