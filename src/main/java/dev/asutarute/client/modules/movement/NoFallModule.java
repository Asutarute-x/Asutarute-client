package dev.asutarute.client.modules.movement;

import dev.asutarute.client.modules.Module;
import dev.asutarute.client.modules.ModuleCategory;

public final class NoFallModule extends Module {
   public NoFallModule() {
      super("NoFall", "Prevents fall damage", ModuleCategory.MOVEMENT);
   }
}
