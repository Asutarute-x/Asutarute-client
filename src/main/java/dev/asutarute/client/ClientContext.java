package dev.asutarute.client;

import dev.asutarute.client.managers.ConfigurationManager;
import dev.asutarute.client.managers.ModuleRegistry;
import dev.asutarute.client.modules.Module;
import java.util.Objects;

public final class ClientContext {
   public static ModuleRegistry moduleRegistry;
   public static ConfigurationManager configurationManager;

   private ClientContext() {
   }

   public static <T extends Module> T getModule(Class<T> moduleType) {
      Objects.requireNonNull(moduleType, "Module type");
      ModuleRegistry registry = moduleRegistry;
      return registry == null ? null : moduleType.cast(registry.getModule(moduleType));
   }
}
