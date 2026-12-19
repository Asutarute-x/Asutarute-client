package dev.asutarute.client.settings;

import dev.asutarute.client.NamedFeature;
import java.util.Objects;
import java.util.function.Predicate;

public abstract class Setting<T> extends NamedFeature implements JsonConfigurable {
   private final T defaultValue;
   private T value;
   private String configName;
   private Predicate<? super T> visibilityPredicate;
   private Runnable changeCallback;
   private boolean excludedFromConfig;

   public Setting(String name, T defaultValue) {
      this(name, defaultValue, null);
   }

   public Setting(String name, T defaultValue, Predicate<? super T> visibilityPredicate) {
      super(name);
      this.defaultValue = defaultValue;
      this.value = defaultValue;
      this.configName = name;
      this.visibilityPredicate = visibilityPredicate;
   }

   public T getValue() {
      return this.value;
   }

   public void setValue(T newValue) {
      if (Objects.equals(this.value, newValue)) {
         return;
      }
      this.value = newValue;
      this.runChangeCallback();
   }

   public T getDefaultValue() {
      return this.defaultValue;
   }

   public void reset() {
      this.setValue(this.defaultValue);
   }

   public boolean isVisible() {
      return this.visibilityPredicate == null || this.visibilityPredicate.test(this.value);
   }

   public Setting<T> setVisibleWhen(Predicate<? super T> predicate) {
      if (this.visibilityPredicate == null) {
         this.visibilityPredicate = predicate;
      } else {
         Predicate<? super T> previous = this.visibilityPredicate;
         this.visibilityPredicate = candidate -> previous.test(candidate) && predicate.test(candidate);
      }
      return this;
   }

   public Setting<T> onChange(Runnable callback) {
      this.changeCallback = callback;
      return this;
   }

   protected void runChangeCallback() {
      if (this.changeCallback != null) {
         this.changeCallback.run();
      }
   }

   public boolean isExcludedFromConfig() {
      return this.excludedFromConfig;
   }

   public void setExcludedFromConfig(boolean excluded) {
      this.excludedFromConfig = excluded;
   }

   @Override
   public String getConfigName() {
      return this.configName;
   }

   public void setConfigName(String configName) {
      this.configName = configName;
   }

   public abstract void parseValue(String text);
}
