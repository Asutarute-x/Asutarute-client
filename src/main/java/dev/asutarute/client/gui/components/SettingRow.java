package dev.asutarute.client.gui.components;

import dev.asutarute.client.audio.GuiSounds;
import dev.asutarute.client.gui.screens.ClickGuiScreen;
import dev.asutarute.client.gui.theme.GuiTheme;
import dev.asutarute.client.render.ColorUtils;
import dev.asutarute.client.render.GuiDrawUtils;
import dev.asutarute.client.render.GuiFont;
import dev.asutarute.client.settings.BooleanSetting;
import dev.asutarute.client.settings.ColorSetting;
import dev.asutarute.client.settings.EnumSetting;
import dev.asutarute.client.settings.NamedEntry;
import dev.asutarute.client.settings.NumberSetting;
import dev.asutarute.client.settings.Setting;
import dev.asutarute.client.settings.StringSetting;
import dev.asutarute.client.utils.animation.FloatAnimation;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class SettingRow {
   public static final int ROW_HEIGHT = 14;

   private final Setting<?> setting;
   private final ClickGuiScreen screen;
   private final FloatAnimation hoverAnimation = new FloatAnimation(0.0F, 22.0F);
   private final FloatAnimation toggleAnimation;
   private boolean sliderDragging;
   private boolean wasHovered;

   public SettingRow(Setting<?> setting, ClickGuiScreen screen) {
      this.setting = setting;
      this.screen = screen;
      this.toggleAnimation = setting instanceof BooleanSetting booleanSetting
         ? new FloatAnimation(booleanSetting.getValue() ? 1.0F : 0.0F, 18.0F)
         : null;
   }

   public boolean isVisible() {
      return this.setting.isVisible();
   }

   public void render(GuiGraphicsExtractor graphics, Font font, int x, int y, int width, int mouseX, int mouseY, int accent, float deltaSeconds, boolean animated) {
      if (!this.setting.isVisible()) {
         return;
      }
      boolean hovered = mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + ROW_HEIGHT;
      if (hovered && !this.wasHovered) {
         GuiSounds.playHover();
      }
      this.wasHovered = hovered;
      this.hoverAnimation.setTarget(hovered ? 1.0F : 0.0F);
      float hover = this.hoverAnimation.update(deltaSeconds, animated);
      BooleanSetting booleanSetting = this.setting instanceof BooleanSetting setting ? setting : null;
      float toggle = 0.0F;
      if (booleanSetting != null && this.toggleAnimation != null) {
         this.toggleAnimation.setTarget(booleanSetting.getValue() ? 1.0F : 0.0F);
         toggle = this.toggleAnimation.update(deltaSeconds, animated);
      }
      if (hover > 0.01F) {
         GuiDrawUtils.fillRect(graphics, x, y, width, ROW_HEIGHT, ColorUtils.toArgb(255, 255, 255, (int)(20.0F * hover)));
      }
      int labelWidth = width - 6;
      String numberValue = null;
      String enumValue = null;
      String stringValue = null;
      if (this.setting instanceof BooleanSetting) {
         labelWidth = width - 22;
      } else if (this.setting instanceof NumberSetting<?> numberSetting) {
         numberValue = formatNumber(numberSetting.getValue()) + numberSetting.getUnit();
         labelWidth = width - GuiFont.width(font, numberValue) - 8;
      } else if (this.setting instanceof EnumSetting<?> enumSetting) {
         enumValue = ((NamedEntry)enumSetting.getValue()).getName();
         labelWidth = width - GuiFont.width(font, enumValue) - 8;
      } else if (this.setting instanceof ColorSetting) {
         labelWidth = width - 18;
      } else if (this.setting instanceof StringSetting stringSetting) {
         stringValue = GuiFont.fit(font, stringSetting.getValue(), Math.max(0, width / 2 - 3));
         labelWidth = width - GuiFont.width(font, stringValue) - 8;
      }
      String label = GuiFont.fit(font, this.setting.getName(), Math.max(0, labelWidth));
      GuiFont.draw(graphics, font, label, x + 3, y + 1, GuiTheme.textSecondary());
      int accentFill = ColorUtils.withAlpha(accent, 190);
      if (this.setting instanceof BooleanSetting) {
         int switchWidth = 14;
         int switchHeight = 8;
         int switchX = x + width - switchWidth - 3;
         int switchY = y + (ROW_HEIGHT - switchHeight) / 2;
         int trackColor = ColorUtils.lerpArgb(GuiTheme.track(), accentFill, toggle);
         GuiDrawUtils.fillRect(graphics, switchX, switchY, switchWidth, switchHeight, trackColor);
         int knobWidth = 4;
         int knobHeight = 6;
         int knobX = switchX + 1 + Math.round((switchWidth - 2 - knobWidth) * toggle);
         int knobColor = ColorUtils.lerpArgb(ColorUtils.withAlpha(0xFFFFFF, 150), 0xFFF4F5FA, toggle);
         GuiDrawUtils.fillRect(graphics, knobX, switchY + 1, knobWidth, knobHeight, knobColor);
      } else if (this.setting instanceof NumberSetting<?> numberSetting) {
         double minimum = numberSetting.getMinimumValue().doubleValue();
         double maximum = numberSetting.getMaximumValue().doubleValue();
         double fraction = maximum == minimum ? 0.0 : (numberSetting.getValue().doubleValue() - minimum) / (maximum - minimum);
         fraction = Math.max(0.0, Math.min(1.0, fraction));
         int textWidth = GuiFont.width(font, numberValue);
         GuiFont.draw(graphics, font, numberValue, x + width - textWidth - 3, y + 1, GuiTheme.textPrimary());
         int trackX = x + 3;
         int trackWidth = width - 6;
         int trackY = y + 12;
         GuiDrawUtils.fillRect(graphics, trackX, trackY, trackWidth, 2, GuiTheme.track());
         int fillWidth = (int)Math.round(trackWidth * fraction);
         if (fillWidth > 0) {
            GuiDrawUtils.fillRect(graphics, trackX, trackY, fillWidth, 2, accentFill);
         }
      } else if (this.setting instanceof EnumSetting<?>) {
         int textWidth = GuiFont.width(font, enumValue);
         GuiFont.draw(graphics, font, enumValue, x + width - textWidth - 3, y + 1, GuiTheme.textPrimary());
      } else if (this.setting instanceof ColorSetting colorSetting) {
         int swatchX = x + width - 13;
         GuiDrawUtils.fillRect(graphics, swatchX, y + 2, 10, 10, 0x33FFFFFF);
         GuiDrawUtils.fillRect(graphics, swatchX + 1, y + 3, 8, 8, colorSetting.getValue().getRGB());
      } else if (this.setting instanceof StringSetting) {
         int textWidth = GuiFont.width(font, stringValue);
         GuiFont.draw(graphics, font, stringValue, x + width - textWidth - 3, y + 1, GuiTheme.textPrimary());
      }
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button, int x, int y, int width) {
      if (!this.setting.isVisible()) {
         return false;
      }
      if (mouseX < x || mouseX >= x + width || mouseY < y || mouseY >= y + ROW_HEIGHT) {
         return false;
      }
      if (this.setting instanceof BooleanSetting booleanSetting) {
         if (button == 0) {
            GuiSounds.playClick();
            booleanSetting.setValue(!booleanSetting.getValue());
            return true;
         }
      } else if (this.setting instanceof NumberSetting<?> numberSetting) {
         if (button == 0) {
            GuiSounds.playClick();
            this.sliderDragging = true;
            this.updateNumber(numberSetting, mouseX, x, width);
            return true;
         }
      } else if (this.setting instanceof EnumSetting<?> enumSetting) {
         if (button == 0) {
            GuiSounds.playClick();
            this.cycleEnum(enumSetting, 1);
            return true;
         }
         if (button == 1) {
            GuiSounds.playRightClick();
            this.cycleEnum(enumSetting, -1);
            return true;
         }
      } else if (this.setting instanceof ColorSetting colorSetting) {
         if (button == 0) {
            GuiSounds.playClick();
            this.screen.openColorPicker(colorSetting, x, x + width, y);
            return true;
         }
         if (button == 1) {
            GuiSounds.playRightClick();
            colorSetting.reset();
            return true;
         }
      } else if (this.setting instanceof StringSetting) {
         if (button == 0) {
            GuiSounds.playClick();
            return true;
         }
      }
      return false;
   }

   public boolean mouseDragged(double mouseX, double mouseY, int x, int width) {
      if (this.sliderDragging && this.setting instanceof NumberSetting<?> numberSetting) {
         this.updateNumber(numberSetting, mouseX, x, width);
         return true;
      }
      return false;
   }

   public void mouseReleased() {
      this.sliderDragging = false;
   }

   private void updateNumber(NumberSetting<?> setting, double mouseX, int x, int width) {
      double minimum = setting.getMinimumValue().doubleValue();
      double maximum = setting.getMaximumValue().doubleValue();
      double fraction = (mouseX - (x + 3)) / (double)Math.max(1, width - 6);
      fraction = Math.max(0.0, Math.min(1.0, fraction));
      setting.setNumber(minimum + (maximum - minimum) * fraction);
   }

   @SuppressWarnings({"rawtypes", "unchecked"})
   private void cycleEnum(EnumSetting<?> setting, int direction) {
      Enum current = (Enum)setting.getValue();
      Object[] constants = current.getDeclaringClass().getEnumConstants();
      int next = (current.ordinal() + direction + constants.length) % constants.length;
      ((EnumSetting)setting).setValue((Enum)constants[next]);
   }

   private static String formatNumber(Number number) {
      if (number instanceof Integer || number instanceof Long) {
         return Long.toString(number.longValue());
      }
      long scaled = Math.round(number.doubleValue() * 10.0);
      boolean negative = scaled < 0;
      long absolute = Math.abs(scaled);
      String text = (absolute / 10) + "." + (absolute % 10);
      return negative ? "-" + text : text;
   }
}
