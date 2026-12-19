package dev.asutarute.client.modules.misc;

import dev.asutarute.client.modules.Module;
import dev.asutarute.client.modules.ModuleCategory;

public final class AutoReconnectModule extends Module {
   public AutoReconnectModule() {
      super("AutoReconnect", "Reconnects after disconnects", ModuleCategory.MISC);
   }
}
