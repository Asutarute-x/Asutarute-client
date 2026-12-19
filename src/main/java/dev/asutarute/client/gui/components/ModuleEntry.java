package dev.asutarute.client.gui.components;

import dev.asutarute.client.audio.GuiSounds;
import dev.asutarute.client.gui.panels.CategoryPanel;
import dev.asutarute.client.gui.screens.ClickGuiScreen;
import dev.asutarute.client.gui.theme.GuiTheme;
import dev.asutarute.client.modules.Keybind;
import dev.asutarute.client.modules.Module;
import dev.asutarute.client.modules.client.ClickGuiModule;
import dev.asutarute.client.render.ColorUtils;
import dev.asutarute.client.render.GuiDrawUtils;
import dev.asutarute.client.render.GuiFont;
import dev.asutarute.client.settings.Setting;
import dev.asutarute.client.utils.animation.FloatAnimation;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.lwjgl.glfw.GLFW;

public final class ModuleEntry {
   public static final int ROW_HEIGHT = 12;
   private static final int CONTENT_INDENT = 4;

   private final Module module;
   private final CategoryPanel panel;
   private final ClickGuiScreen screen;
   private final ClickGuiModule config;
   private final List<SettingRow> settingRows = new ArrayList<>();
   private final FloatAnimation expandAnimation = new FloatAnimation(0.0F, 16.0F);
   private final FloatAnimation hoverAnimation = new FloatAnimation(0.0F, 22.0F);
   private final FloatAnimation activeAnimation;
   private final FloatAnimation keybindHoverAnimation = new FloatAnimation(0.0F, 22.0F);
   private boolean expanded;
   private boolean listening;
   private boolean wasHovered;
   private boolean wasKeybindHovered;

   public ModuleEntry(Module module, CategoryPanel panel, ClickGuiScreen screen, ClickGuiModule config) {
      this.module = module;
      this.panel = panel;
      this.screen = screen;
      this.config = config;
      this.activeAnimation = new FloatAnimation(module.isToggled() ? 1.0F : 0.0F, 16.0F);
      for (Setting<?> setting : module.getSettings()) {
         this.settingRows.add(new SettingRow(setting, this.screen));
      }
   }

   public Module getModule() {
      return this.module;
   }

   private int getExtraHeight() {
      int visibleSettings = 0;
      for (SettingRow row : this.settingRows) {
         if (row.isVisible()) {
            visibleSettings++;
         }
      }
      return (visibleSettings + 1) * SettingRow.ROW_HEIGHT;
   }

   public int getHeight() {
      int height = ROW_HEIGHT;
      float progress = this.expandAnimation.get();
      if (progress > 0.001F) {
         height += Math.round(this.getExtraHeight() * progress);
      }
      return height;
   }

   public void render(GuiGraphicsExtractor graphics, Font font, int x, int y, int width, int mouseX, int mouseY, float deltaSeconds) {
      Color accentColor = this.config.accent.getValue();
      int accent = accentColor.getRGB();
      boolean animated = this.config.animations.getValue();
      boolean hovered = mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + ROW_HEIGHT;
      if (hovered && !this.wasHovered) {
         GuiSounds.playHover();
      }
      this.wasHovered = hovered;
      this.hoverAnimation.setTarget(hovered ? 1.0F : 0.0F);
      float hover = this.hoverAnimation.update(deltaSeconds, animated);
      this.activeAnimation.setTarget(this.module.isToggled() ? 1.0F : 0.0F);
      float active = this.activeAnimation.update(deltaSeconds, animated);
      this.expandAnimation.setTarget(this.expanded ? 1.0F : 0.0F);
      float expand = this.expandAnimation.update(deltaSeconds, animated);
      int extraHeight = this.getExtraHeight();
      int animatedExtra = Math.round(extraHeight * expand);
      if (active > 0.01F) {
         int alpha = (int)(active * 54.0F + hover * 14.0F);
         GuiDrawUtils.fillRect(graphics, x, y, width, ROW_HEIGHT, ColorUtils.withAlpha(accentColor, Math.min(80, alpha)));
      } else if (hover > 0.01F) {
         GuiDrawUtils.fillRect(graphics, x, y, width, ROW_HEIGHT, ColorUtils.toArgb(255, 255, 255, (int)(18.0F * hover)));
      }
      int textColor = ColorUtils.lerpArgb(GuiTheme.textSecondary(), GuiTheme.textPrimary(), active);
      String indicator = this.expanded ? "-" : "+";
      int slotWidth = Math.max(GuiFont.width(font, "+"), GuiFont.width(font, "-"));
      int slotX = x + width - slotWidth - 3;
      int indicatorWidth = GuiFont.width(font, indicator);
      int indicatorX = slotX + (slotWidth - indicatorWidth) / 2;
      String name = GuiFont.fit(font, this.module.getName(), Math.max(0, slotX - x - 6 - 3));
      GuiFont.draw(graphics, font, name, x + 6, y + 1, textColor);
      int indicatorColor = ColorUtils.lerpArgb(GuiTheme.textMuted(), accent, Math.max(hover, expand));
      GuiFont.draw(graphics, font, indicator, indicatorX, y + 1, indicatorColor);
      if (animatedExtra > 0) {
         int contentX = x + CONTENT_INDENT;
         int contentWidth = width - CONTENT_INDENT - 2;
         graphics.enableScissor(x, y + ROW_HEIGHT, x + width, y + ROW_HEIGHT + animatedExtra);
         int rowY = y + ROW_HEIGHT;
         for (SettingRow row : this.settingRows) {
            if (!row.isVisible()) {
               continue;
            }
            row.render(graphics, font, contentX, rowY, contentWidth, mouseX, mouseY, accent, deltaSeconds, animated);
            rowY += SettingRow.ROW_HEIGHT;
         }
         this.renderKeybindRow(graphics, font, contentX, rowY, contentWidth, mouseX, mouseY, accent, deltaSeconds, animated);
         graphics.disableScissor();
      }
   }

   private void renderKeybindRow(GuiGraphicsExtractor graphics, Font font, int x, int y, int width, int mouseX, int mouseY, int accent, float deltaSeconds, boolean animated) {
      boolean hovered = mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + SettingRow.ROW_HEIGHT;
      if (hovered && !this.wasKeybindHovered) {
         GuiSounds.playHover();
      }
      this.wasKeybindHovered = hovered;
      this.keybindHoverAnimation.setTarget(hovered ? 1.0F : 0.0F);
      float hover = this.keybindHoverAnimation.update(deltaSeconds, animated);
      if (this.listening) {
         GuiDrawUtils.fillRect(graphics, x, y, width, SettingRow.ROW_HEIGHT, ColorUtils.scaleAlpha(accent, 0.28F));
      } else if (hover > 0.01F) {
         GuiDrawUtils.fillRect(graphics, x, y, width, SettingRow.ROW_HEIGHT, ColorUtils.toArgb(255, 255, 255, (int)(18.0F * hover)));
      }
      String value = this.listening ? "..." : this.module.getKeybind().getDisplayName();
      int keyLabelWidth = GuiFont.width(font, "Key");
      boolean showLabel = GuiFont.width(font, value) + keyLabelWidth + 8 <= width;
      if (showLabel) {
         GuiFont.draw(graphics, font, "Key", x + 3, y + 2, GuiTheme.textSecondary());
         value = GuiFont.fit(font, value, Math.max(0, width - keyLabelWidth - 6));
      } else {
         value = GuiFont.fit(font, value, Math.max(0, width - 6));
      }
      int textWidth = GuiFont.width(font, value);
      int valueColor = this.listening ? accent : ColorUtils.lerpArgb(GuiTheme.textMuted(), GuiTheme.textPrimary(), hover);
      GuiFont.draw(graphics, font, value, x + width - textWidth - 3, y + 2, valueColor);
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button, int x, int y, int width) {
      if (mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + ROW_HEIGHT) {
         if (button == 0) {
            GuiSounds.playClick();
            this.module.toggle();
            return true;
         }
         if (button == 1) {
            GuiSounds.playRightClick();
            this.expanded = !this.expanded;
            this.expandAnimation.setTarget(this.expanded ? 1.0F : 0.0F);
            return true;
         }
      }
      if (!this.expanded) {
         return false;
      }
      int contentX = x + CONTENT_INDENT;
      int contentWidth = width - CONTENT_INDENT - 2;
      int rowY = y + ROW_HEIGHT;
      for (SettingRow row : this.settingRows) {
         if (!row.isVisible()) {
            continue;
         }
         if (row.mouseClicked(mouseX, mouseY, button, contentX, rowY, contentWidth)) {
            return true;
         }
         rowY += SettingRow.ROW_HEIGHT;
      }
      if (mouseX >= contentX && mouseX < contentX + contentWidth && mouseY >= rowY && mouseY < rowY + SettingRow.ROW_HEIGHT) {
         if (button == 0) {
            GuiSounds.playClick();
            this.startListening();
            return true;
         }
         if (button == 1) {
            GuiSounds.playRightClick();
            this.module.setKeybind(Keybind.UNBOUND);
            return true;
         }
      }
      return false;
   }

   public boolean mouseDragged(double mouseX, double mouseY, int x, int y, int width) {
      if (!this.expanded) {
         return false;
      }
      int contentX = x + CONTENT_INDENT;
      int contentWidth = width - CONTENT_INDENT - 2;
      int rowY = y + ROW_HEIGHT;
      for (SettingRow row : this.settingRows) {
         if (!row.isVisible()) {
            continue;
         }
         if (row.mouseDragged(mouseX, mouseY, contentX, contentWidth)) {
            return true;
         }
         rowY += SettingRow.ROW_HEIGHT;
      }
      return false;
   }

   public void mouseReleased() {
      for (SettingRow row : this.settingRows) {
         row.mouseReleased();
      }
   }

   private void startListening() {
      this.listening = true;
      this.screen.setListeningEntry(this);
   }

   public void setListening(boolean listening) {
      this.listening = listening;
   }

   public boolean isListening() {
      return this.listening;
   }

   public void handleKey(int key) {
      if (!this.listening) {
         return;
      }
      if (key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_DELETE || key == GLFW.GLFW_KEY_BACKSPACE) {
         this.module.setKeybind(this.module.getKeybind().withCode(-1));
      } else {
         this.module.setKeybind(this.module.getKeybind().withCode(key).withMouse(false));
      }
      GuiSounds.playClick();
      this.finishListening();
   }

   public void handleMouse(int button) {
      if (!this.listening) {
         return;
      }
      this.module.setKeybind(this.module.getKeybind().withCode(button).withMouse(true));
      GuiSounds.playClick();
      this.finishListening();
   }

   private void finishListening() {
      this.listening = false;
      this.screen.clearListening(this);
   }
}
