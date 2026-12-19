package dev.asutarute.client.gui.components;

import dev.asutarute.client.gui.screens.ClickGuiScreen;
import dev.asutarute.client.render.GuiDrawUtils;
import dev.asutarute.client.render.GuiFont;
import dev.asutarute.client.settings.ColorSetting;
import java.awt.Color;
import java.util.Locale;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class ColorPicker {
   private static final int WIDTH = 132;
   private static final int PADDING = 6;
   private static final int SV_WIDTH = 120;
   private static final int SV_HEIGHT = 72;
   private static final int HUE_HEIGHT = 8;
   private static final int HEIGHT = 114;
   private static final int COLUMNS = 60;

   private final ClickGuiScreen screen;
   private ColorSetting setting;
   private int x;
   private int y;
   private boolean open;
   private float hue;
   private float saturation;
   private float brightness;
   private int dragMode;

   public ColorPicker(ClickGuiScreen screen) {
      this.screen = screen;
   }

   public boolean isOpen() {
      return this.open && this.setting != null && this.setting.isVisible();
   }

   public void open(ColorSetting setting, int rowX, int rowRight, int rowY) {
      this.setting = setting;
      Color color = setting.getValue();
      float[] hsb = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), null);
      this.hue = hsb[0];
      this.saturation = hsb[1];
      this.brightness = hsb[2];
      this.dragMode = 0;
      this.open = true;
      int uiWidth = this.screen.getUiWidth();
      int uiHeight = this.screen.getUiHeight();
      int candidateRight = rowRight + 6;
      if (candidateRight + WIDTH <= uiWidth - 2) {
         this.x = candidateRight;
      } else {
         int candidateLeft = rowX - WIDTH - 6;
         this.x = candidateLeft >= 2 ? candidateLeft : Math.max(2, uiWidth - WIDTH - 2);
      }
      this.y = Math.max(2, Math.min(uiHeight - HEIGHT - 2, rowY - 4));
   }

   public void close() {
      this.open = false;
      this.dragMode = 0;
   }

   private int svX() {
      return this.x + PADDING;
   }

   private int svY() {
      return this.y + PADDING;
   }

   private int hueY() {
      return this.svY() + SV_HEIGHT + 6;
   }

   private int previewY() {
      return this.hueY() + HUE_HEIGHT + 6;
   }

   public void render(GuiGraphicsExtractor graphics, Font font, int mouseX, int mouseY) {
      if (!this.isOpen()) {
         return;
      }
      int svX = this.svX();
      int svY = this.svY();
      int hueY = this.hueY();
      int previewY = this.previewY();
      Color current = this.setting.getValue();
      GuiDrawUtils.fillRect(graphics, this.x, this.y, WIDTH, HEIGHT, 0xFF161616);
      for (int i = 0; i < COLUMNS; i++) {
         int x1 = svX + i * SV_WIDTH / COLUMNS;
         int x2 = svX + (i + 1) * SV_WIDTH / COLUMNS;
         if (x2 <= x1) {
            x2 = x1 + 1;
         }
         float saturationAt = (i + 0.5F) / COLUMNS;
         int top = Color.HSBtoRGB(this.hue, Math.min(1.0F, saturationAt), 1.0F);
         graphics.fillGradient(x1, svY, x2, svY + SV_HEIGHT, top | 0xFF000000, 0xFF000000);
      }
      for (int i = 0; i < COLUMNS; i++) {
         int x1 = svX + i * SV_WIDTH / COLUMNS;
         int x2 = svX + (i + 1) * SV_WIDTH / COLUMNS;
         if (x2 <= x1) {
            x2 = x1 + 1;
         }
         int color = Color.HSBtoRGB(i / (float)COLUMNS, 1.0F, 1.0F);
         GuiDrawUtils.fillRect(graphics, x1, hueY, x2 - x1, HUE_HEIGHT, color | 0xFF000000);
      }
      GuiDrawUtils.fillRect(graphics, svX, previewY, 12, 12, current.getRGB());
      String hex = String.format(Locale.ROOT, "#%06X", current.getRGB() & 0xFFFFFF);
      GuiFont.draw(graphics, font, hex, svX + 18, previewY + 2, 0xFFF4F5FA);
      int cursorX = svX + Math.round(this.saturation * (SV_WIDTH - 1));
      int cursorY = svY + Math.round((1.0F - this.brightness) * (SV_HEIGHT - 1));
      GuiDrawUtils.fillRect(graphics, cursorX - 4, cursorY - 4, 8, 8, 0x80000000);
      GuiDrawUtils.fillRect(graphics, cursorX - 3, cursorY - 3, 6, 6, 0xFFFFFFFF);
      GuiDrawUtils.fillRect(graphics, cursorX - 2, cursorY - 2, 4, 4, current.getRGB());
      int hueCursorX = svX + Math.round(this.hue * (SV_WIDTH - 1));
      GuiDrawUtils.fillRect(graphics, hueCursorX - 2, hueY - 1, 4, HUE_HEIGHT + 2, 0xFF000000);
      GuiDrawUtils.fillRect(graphics, hueCursorX - 1, hueY, 2, HUE_HEIGHT, 0xFFFFFFFF);
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (!this.isOpen()) {
         return false;
      }
      boolean inside = mouseX >= this.x && mouseX < this.x + WIDTH && mouseY >= this.y && mouseY < this.y + HEIGHT;
      if (!inside) {
         this.close();
         return false;
      }
      if (button == 1) {
         this.close();
         return true;
      }
      if (button != 0) {
         return true;
      }
      int svX = this.svX();
      int svY = this.svY();
      if (mouseX >= svX && mouseX < svX + SV_WIDTH && mouseY >= svY && mouseY < svY + SV_HEIGHT) {
         this.dragMode = 1;
         this.updateSV(mouseX, mouseY);
         return true;
      }
      int hueY = this.hueY();
      if (mouseX >= svX && mouseX < svX + SV_WIDTH && mouseY >= hueY && mouseY < hueY + HUE_HEIGHT) {
         this.dragMode = 2;
         this.updateHue(mouseX);
         return true;
      }
      return true;
   }

   public boolean mouseDragged(double mouseX, double mouseY) {
      if (!this.isOpen() || this.dragMode == 0) {
         return false;
      }
      if (this.dragMode == 1) {
         this.updateSV(mouseX, mouseY);
      } else if (this.dragMode == 2) {
         this.updateHue(mouseX);
      }
      return true;
   }

   public void mouseReleased() {
      this.dragMode = 0;
   }

   private void updateSV(double mouseX, double mouseY) {
      int svX = this.svX();
      int svY = this.svY();
      this.saturation = clamp((float)((mouseX - svX) / (SV_WIDTH - 1)));
      this.brightness = clamp(1.0F - (float)((mouseY - svY) / (SV_HEIGHT - 1)));
      this.applyColor();
   }

   private void updateHue(double mouseX) {
      this.hue = clamp((float)((mouseX - this.svX()) / (SV_WIDTH - 1)));
      this.applyColor();
   }

   private void applyColor() {
      int rgb = Color.HSBtoRGB(this.hue, this.saturation, this.brightness);
      int alpha = this.setting.getValue().getAlpha();
      this.setting.setValue(new Color(alpha << 24 | rgb & 0xFFFFFF, true));
   }

   private static float clamp(float value) {
      return Math.max(0.0F, Math.min(1.0F, value));
   }
}
