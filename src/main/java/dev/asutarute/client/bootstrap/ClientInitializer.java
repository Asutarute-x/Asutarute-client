package dev.asutarute.client.bootstrap;

import dev.asutarute.client.AsutaruteClient;
import dev.asutarute.client.ClientAccess;
import dev.asutarute.client.ClientContext;
import dev.asutarute.client.audio.GuiSounds;
import dev.asutarute.client.events.ClientInitializationEvent;
import dev.asutarute.client.managers.ConfigurationManager;
import dev.asutarute.client.managers.ModuleRegistry;
import java.util.Locale;
import java.util.Locale.Category;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;

public final class ClientInitializer {
   private boolean managersInitialized;
   private boolean clientInitialized;

   public void initialize() {
      this.requireEnvironment();
      if (this.managersInitialized) {
         return;
      }
      Locale.setDefault(Category.FORMAT, Locale.US);
      ClientContext.moduleRegistry = new ModuleRegistry();
      this.managersInitialized = true;
      AsutaruteClient.LOGGER.info("Asutarute main initialization completed.");
   }

   public void initializeClient() {
      this.requireEnvironment();
      if (!this.managersInitialized) {
         throw new IllegalStateException("Asutarute client initialization requires the main phase.");
      }
      if (this.clientInitialized) {
         return;
      }
      GuiSounds.register();
      ClientAccess.eventBus.post(new ClientInitializationEvent());
      ClientContext.configurationManager = new ConfigurationManager();
      ClientContext.configurationManager.load();
      this.clientInitialized = true;
      AsutaruteClient.LOGGER.info("Asutarute client initialization completed.");
   }

   private void requireEnvironment() {
      FabricLoader fabric = FabricLoader.getInstance();
      if (fabric.getEnvironmentType() != EnvType.CLIENT || Runtime.version().feature() < 25) {
         throw new IllegalStateException("Asutarute requires the Fabric client environment and Java 25 or newer.");
      }
      String minecraft = fabric.getModContainer("minecraft")
         .orElseThrow(() -> new IllegalStateException("Minecraft mod container is missing."))
         .getMetadata().getVersion().getFriendlyString();
      if (!"26.2".equals(minecraft)) {
         throw new IllegalStateException("Asutarute requires Minecraft 26.2; found " + minecraft);
      }
   }
}
