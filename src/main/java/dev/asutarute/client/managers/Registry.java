package dev.asutarute.client.managers;

import dev.asutarute.client.settings.NamedEntry;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class Registry<T extends NamedEntry> {
   protected final List<T> entries = new ArrayList<>();

   public boolean registerEntry(T entry) {
      if (entry == null || entry.getName() == null) {
         return false;
      }
      for (T registered : this.entries) {
         if (registered != null && entry.getName().equals(registered.getName())) {
            return false;
         }
      }
      return this.entries.add(entry);
   }

   public boolean unregisterEntry(T entry) {
      return entry != null && this.entries.remove(entry);
   }

   public Collection<T> getRegistry() {
      return this.entries;
   }
}
