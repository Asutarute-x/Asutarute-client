package dev.asutarute.client.settings;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.function.Predicate;

public final class NumberSetting<N extends Number> extends Setting<N> {
   private final N minimumValue;
   private final N maximumValue;
   private String unit = "";

   public NumberSetting(String name, N defaultValue, N minimumValue, N maximumValue) {
      this(name, defaultValue, minimumValue, maximumValue, null);
   }

   public NumberSetting(String name, N defaultValue, N minimumValue, N maximumValue, Predicate<? super N> visibilityPredicate) {
      super(name, defaultValue, visibilityPredicate);
      this.minimumValue = minimumValue;
      this.maximumValue = maximumValue;
   }

   @Override
   public void setValue(N newValue) {
      if (newValue.doubleValue() < this.minimumValue.doubleValue()) {
         newValue = this.minimumValue;
      } else if (newValue.doubleValue() > this.maximumValue.doubleValue()) {
         newValue = this.maximumValue;
      }
      super.setValue(newValue);
   }

   public void setNumber(Number number) {
      this.setValue(this.convert(number));
   }

   @SuppressWarnings("unchecked")
   private N convert(Number number) {
      Number converted;
      if (this.getValue() instanceof Double) {
         converted = number.doubleValue();
      } else if (this.getValue() instanceof Float) {
         converted = number.floatValue();
      } else if (this.getValue() instanceof Integer) {
         converted = number.intValue();
      } else if (this.getValue() instanceof Long) {
         converted = number.longValue();
      } else {
         converted = number;
      }
      return (N)converted;
   }

   @Override
   public void fromJson(JsonElement json) {
      this.setNumber(json.getAsNumber());
   }

   @Override
   public JsonElement toJson() {
      return new JsonPrimitive(this.getValue());
   }

   @Override
   public void parseValue(String text) {
      this.setNumber(Double.parseDouble(text));
   }

   public N getMinimumValue() {
      return this.minimumValue;
   }

   public N getMaximumValue() {
      return this.maximumValue;
   }

   public String getUnit() {
      return this.unit;
   }

   public NumberSetting<N> withUnit(String unit) {
      this.unit = unit;
      return this;
   }
}
