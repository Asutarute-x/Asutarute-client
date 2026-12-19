package dev.asutarute.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.asutarute.client.events.bus.EventBus;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public interface ClientAccess {
   Logger logger = LoggerFactory.getLogger(AsutaruteClient.NAME);
   Gson gson = new GsonBuilder().setPrettyPrinting().create();
   EventBus eventBus = new EventBus();
   ExecutorService executorService = Executors.newCachedThreadPool();

   static Minecraft minecraft() {
      return Minecraft.getInstance();
   }

   default boolean isWorldUnavailable() {
      Minecraft minecraft = minecraft();
      return minecraft.player == null || minecraft.level == null;
   }

   static String getVersion() {
      return AsutaruteClient.VERSION;
   }

   static boolean isLocalPlayer(Object candidate) {
      return minecraft().player == candidate;
   }
}
