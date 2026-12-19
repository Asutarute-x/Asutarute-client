package dev.asutarute.client.modules;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.asutarute.client.ClientAccess;
import dev.asutarute.client.NamedFeature;
import dev.asutarute.client.events.ModuleToggleEvent;
import dev.asutarute.client.settings.JsonConfigurable;
import dev.asutarute.client.settings.Setting;
import dev.asutarute.client.utils.Toggleable;
import java.util.ArrayList;
import java.util.List;

public class Module extends NamedFeature implements Toggleable, ClientAccess, JsonConfigurable {
   private final ModuleCategory category;
   private final List<Setting<?>> settings = new ArrayList<>();
   private Keybind keybind = Keybind.UNBOUND;
   private boolean enabled;
   private boolean drawn = true;

   public Module(String name, ModuleCategory category) {
      this(name, "", category);
   }

   public Module(String name, String description, ModuleCategory category) {
      super(name);
      this.setDescription(description);
      this.category = category;
   }

   public <S extends Setting<?>> S add(S setting) {
      this.settings.add(setting);
      return setting;
   }

   @Override
   public void enable() {
      if (this.enabled) {
         return;
      }
      this.enabled = true;
      ClientAccess.eventBus.subscribe(this);
      ClientAccess.eventBus.post(new ModuleToggleEvent(this));
      this.onToggle();
      this.onEnable();
   }

   @Override
   public void disable() {
      if (!this.enabled) {
         return;
      }
      ClientAccess.eventBus.unsubscribe(this);
      this.enabled = false;
      ClientAccess.eventBus.post(new ModuleToggleEvent(this));
      this.onToggle();
      this.onDisable();
   }

   public void onEnable() {
   }

   public void onDisable() {
   }

   public void onToggle() {
   }

   public String getInfo() {
      return null;
   }

   public ModuleCategory getCategory() {
      return this.category;
   }

   public Keybind getKeybind() {
      return this.keybind;
   }

   public void setKeybind(Keybind keybind) {
      this.keybind = keybind;
   }

   public List<Setting<?>> getSettings() {
      return this.settings;
   }

   public boolean isDrawn() {
      return this.drawn;
   }

   public void setDrawn(boolean drawn) {
      this.drawn = drawn;
   }

   @Override
   public boolean isToggled() {
      return this.enabled;
   }

   @Override
   public String getConfigName() {
      return this.getName();
   }

   @Override
   public JsonElement toJson() {
      JsonObject json = new JsonObject();
      json.addProperty("enabled", this.enabled);
      json.addProperty("key", this.keybind.code());
      json.addProperty("state", this.keybind.mode().getSerializedName());
      json.addProperty("mouse", this.keybind.mouse());
      json.addProperty("drawn", this.drawn);
      JsonObject settingsJson = new JsonObject();
      for (Setting<?> setting : this.settings) {
         if (!setting.isExcludedFromConfig()) {
            settingsJson.add(setting.getConfigName(), setting.toJson());
         }
      }
      json.add("settings", settingsJson);
      return json;
   }

   @Override
   public void fromJson(JsonElement json) {
      if (!(json instanceof JsonObject moduleJson)) {
         return;
      }
      if (moduleJson.has("settings") && moduleJson.get("settings") instanceof JsonObject settingsJson) {
         for (Setting<?> setting : this.settings) {
            if (setting.isExcludedFromConfig() || !settingsJson.has(setting.getConfigName())) {
               continue;
            }
            try {
               setting.fromJson(settingsJson.get(setting.getConfigName()));
            } catch (Exception ignored) {
            }
         }
      }
      if (moduleJson.has("drawn")) {
         this.setDrawn(moduleJson.get("drawn").getAsBoolean());
      }
      if (moduleJson.has("key")) {
         int code = moduleJson.get("key").getAsInt();
         Keybind.Mode mode = moduleJson.has("state")
            ? Keybind.Mode.fromSerializedName(moduleJson.get("state").getAsString())
            : Keybind.Mode.TOGGLE;
         this.keybind = this.keybind.withCode(code).withMode(mode);
      }
      if (moduleJson.has("mouse")) {
         this.keybind = this.keybind.withMouse(moduleJson.get("mouse").getAsBoolean());
      }
      if (moduleJson.has("enabled")) {
         this.setToggled(moduleJson.get("enabled").getAsBoolean());
      }
   }
}
