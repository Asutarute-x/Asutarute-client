package dev.asutarute.client.managers;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.asutarute.client.AsutaruteClient;
import dev.asutarute.client.ClientAccess;
import dev.asutarute.client.NamedFeature;
import dev.asutarute.client.events.EventHandler;
import dev.asutarute.client.events.InputPressEvent;
import dev.asutarute.client.events.MinecraftTickEvent;
import dev.asutarute.client.modules.Keybind;
import dev.asutarute.client.modules.Module;
import dev.asutarute.client.modules.ModuleCategory;
import dev.asutarute.client.modules.client.ClickGuiModule;
import dev.asutarute.client.modules.combat.AutoCrystalModule;
import dev.asutarute.client.modules.combat.AuraModule;
import dev.asutarute.client.modules.combat.BurrowModule;
import dev.asutarute.client.modules.combat.HoleFillerModule;
import dev.asutarute.client.modules.combat.SelfTrapModule;
import dev.asutarute.client.modules.combat.SurroundModule;
import dev.asutarute.client.modules.exploit.PacketMineModule;
import dev.asutarute.client.modules.exploit.PhaseModule;
import dev.asutarute.client.modules.hud.KeystrokesModule;
import dev.asutarute.client.modules.hud.TextRadarModule;
import dev.asutarute.client.modules.misc.AutoLogModule;
import dev.asutarute.client.modules.misc.AutoReconnectModule;
import dev.asutarute.client.modules.movement.NoFallModule;
import dev.asutarute.client.modules.movement.SpeedModule;
import dev.asutarute.client.modules.movement.StepModule;
import dev.asutarute.client.modules.player.AutoArmorModule;
import dev.asutarute.client.modules.player.AutoRegearModule;
import dev.asutarute.client.modules.player.AutoToolModule;
import dev.asutarute.client.modules.player.OffhandModule;
import dev.asutarute.client.modules.render.ChamsModule;
import dev.asutarute.client.modules.render.EspModule;
import dev.asutarute.client.modules.render.HoleEspModule;
import dev.asutarute.client.modules.render.TracersModule;
import dev.asutarute.client.settings.JsonConfigurable;
import dev.asutarute.client.utils.KeyUtils;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ModuleRegistry extends Registry<Module> implements ClientAccess, JsonConfigurable {
   private final Map<Class<?>, Module> modulesByClass = new HashMap<>();

   public ModuleRegistry() {
      ClientAccess.eventBus.subscribe(this);
      this.registerDefaults();
      this.entries.sort(Comparator.comparing(NamedFeature::getName));
   }

   private void registerDefaults() {
      this.registerModule(new ClickGuiModule());
      this.registerModule(new AutoCrystalModule());
      this.registerModule(new AuraModule());
      this.registerModule(new SurroundModule());
      this.registerModule(new SelfTrapModule());
      this.registerModule(new BurrowModule());
      this.registerModule(new HoleFillerModule());
      this.registerModule(new SpeedModule());
      this.registerModule(new StepModule());
      this.registerModule(new NoFallModule());
      this.registerModule(new AutoArmorModule());
      this.registerModule(new AutoToolModule());
      this.registerModule(new OffhandModule());
      this.registerModule(new AutoRegearModule());
      this.registerModule(new EspModule());
      this.registerModule(new TracersModule());
      this.registerModule(new HoleEspModule());
      this.registerModule(new ChamsModule());
      this.registerModule(new PacketMineModule());
      this.registerModule(new PhaseModule());
      this.registerModule(new AutoLogModule());
      this.registerModule(new AutoReconnectModule());
      this.registerModule(new KeystrokesModule());
      this.registerModule(new TextRadarModule());
   }

   public boolean registerModule(Module module) {
      if (module == null || !super.registerEntry(module)) {
         return false;
      }
      this.modulesByClass.put(module.getClass(), module);
      return true;
   }

   public <T extends Module> T getModule(Class<T> moduleType) {
      return moduleType.cast(this.modulesByClass.get(moduleType));
   }

   public Module getModuleByName(String name) {
      for (Module module : this.entries) {
         if (module.getName().equalsIgnoreCase(name)) {
            return module;
         }
      }
      return null;
   }

   public List<Module> getModulesByCategory(ModuleCategory category) {
      return this.entries.stream().filter(module -> module.getCategory() == category).toList();
   }

   @EventHandler
   private void onInputPress(InputPressEvent event) {
      for (Module module : this.entries) {
         Keybind keybind = module.getKeybind();
         if (keybind.isUnbound() || keybind.mouse() != event.isMouse() || keybind.code() != event.getCode()) {
            continue;
         }
         if (keybind.mode() == Keybind.Mode.TOGGLE) {
            module.toggle();
         }
      }
   }

   @EventHandler
   private void onMinecraftTick(MinecraftTickEvent event) {
      if (ClientAccess.minecraft().gui.screen() != null) {
         return;
      }
      for (Module module : this.entries) {
         Keybind keybind = module.getKeybind();
         if (keybind.isUnbound() || keybind.mode() == Keybind.Mode.TOGGLE) {
            continue;
         }
         boolean down = KeyUtils.isPhysicallyDown(keybind);
         boolean active = keybind.mode() == Keybind.Mode.HOLD ? down : !down;
         module.setToggled(active);
      }
   }

   @Override
   public void fromJson(JsonElement config) {
      if (!(config instanceof JsonObject object)) {
         return;
      }
      for (Module module : this.entries) {
         JsonElement moduleJson = object.get(module.getConfigName());
         if (moduleJson == null) {
            continue;
         }
         try {
            module.fromJson(moduleJson);
         } catch (Exception ignored) {
         }
      }
   }

   @Override
   public JsonElement toJson() {
      JsonObject config = new JsonObject();
      config.addProperty("client", AsutaruteClient.MOD_ID);
      for (Module module : this.entries) {
         try {
            config.add(module.getConfigName(), module.toJson());
         } catch (Exception ignored) {
         }
      }
      return config;
   }

   @Override
   public String getConfigName() {
      return "modules.json";
   }
}
