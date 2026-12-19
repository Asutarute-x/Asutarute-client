package dev.asutarute.client.modules;

import dev.asutarute.client.settings.NamedEntry;

public enum ModuleCategory implements NamedEntry {
   COMBAT("Combat"),
   MISC("Misc"),
   RENDER("Render"),
   MOVEMENT("Movement"),
   PLAYER("Player"),
   EXPLOIT("Exploit"),
   CLIENT("Client"),
   HUD("HUD");

   private final String displayName;

   ModuleCategory(String displayName) {
      this.displayName = displayName;
   }

   @Override
   public String getName() {
      return this.displayName;
   }
}
