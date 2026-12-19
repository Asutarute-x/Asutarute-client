package dev.asutarute.client.managers;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import dev.asutarute.client.AsutaruteClient;
import dev.asutarute.client.ClientAccess;
import dev.asutarute.client.ClientContext;
import dev.asutarute.client.settings.JsonConfigurable;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;

public final class ConfigurationManager implements ClientAccess {
   public static final Path ROOT_DIRECTORY = FabricLoader.getInstance().getGameDir().resolve(AsutaruteClient.MOD_ID);
   private final List<JsonConfigurable> configurables = List.of(ClientContext.moduleRegistry);

   public ConfigurationManager() {
      this.prepareDirectories();
   }

   public void load() {
      for (JsonConfigurable configurable : this.configurables) {
         try {
            Path path = ROOT_DIRECTORY.resolve(configurable.getConfigName());
            if (!Files.exists(path)) {
               continue;
            }
            JsonElement json = JsonParser.parseString(Files.readString(path, StandardCharsets.UTF_8));
            configurable.fromJson(json);
         } catch (Throwable failure) {
            logger.warn("Failed to load config {}", configurable.getConfigName(), failure);
         }
      }
   }

   public void save() {
      for (JsonConfigurable configurable : this.configurables) {
         try {
            Path path = ROOT_DIRECTORY.resolve(configurable.getConfigName());
            Files.createDirectories(path.getParent());
            Files.writeString(path, gson.toJson(configurable.toJson()), StandardCharsets.UTF_8);
         } catch (Throwable failure) {
            logger.warn("Failed to save config {}", configurable.getConfigName(), failure);
         }
      }
   }

   private void prepareDirectories() {
      try {
         Files.createDirectories(ROOT_DIRECTORY);
      } catch (IOException failure) {
         logger.warn("Could not create configuration directory {}", ROOT_DIRECTORY, failure);
      }
   }
}
