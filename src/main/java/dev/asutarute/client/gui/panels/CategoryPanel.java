package dev.asutarute.client.gui.panels;

import dev.asutarute.client.ClientContext;
import dev.asutarute.client.audio.GuiSounds;
import dev.asutarute.client.gui.components.ModuleEntry;
import dev.asutarute.client.gui.screens.ClickGuiScreen;
import dev.asutarute.client.gui.theme.GuiTheme;
import dev.asutarute.client.modules.Module;
import dev.asutarute.client.modules.ModuleCategory;
import dev.asutarute.client.modules.client.ClickGuiModule;
import dev.asutarute.client.render.ColorUtils;
import dev.asutarute.client.render.GuiDrawUtils;
import dev.asutarute.client.render.GuiFont;
import dev.asutarute.client.utils.animation.FloatAnimation;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class CategoryPanel {
   private static final int HEADER_HEIGHT = 14;
   private static final int BODY_PADDING = 2;
   private static final int EMPTY_HEIGHT = 16;
   private static final int MODULE_INSET = 2;

   private final ModuleCategory category;
   private final ClickGuiScreen screen;
   private final ClickGuiModule config;
   private final List<ModuleEntry> entries = new ArrayList<>();
   private final FloatAnimation expandAnimation = new FloatAnimation(1.0F, 16.0F);
   private final FloatAnimation headerHoverAnimation = new FloatAnimation(0.0F, 22.0F);
   private int x;
   private int y;
   private boolean expanded = true;
   private boolean dragging;
   private int dragOffsetX;
   private int dragOffsetY;
   private boolean wasHeaderHovered;
   private int scrollOffset;

   public CategoryPanel(ModuleCategory category, ClickGuiScreen screen, ClickGuiModule config) {
      this.category = category;
      this.screen = screen;
      this.config = config;
      ClientContext.moduleRegistry.getModulesByCategory(category).stream()
         .sorted(Comparator.comparing(Module::getName))
         .forEach(module -> this.entries.add(new ModuleEntry(module, this, screen, config)));
   }

   public int getWidth() {
      return this.config.panelWidth.getValue();
   }

   public int getHeight() {
      return HEADER_HEIGHT + this.getAnimatedBodyHeight();
   }

   public void setPosition(int x, int y) {
      this.x = x;
      this.y = y;
   }

   public void clampToBounds(int uiWidth, int uiHeight) {
      int maxX = Math.max(0, uiWidth - this.getWidth());
      int maxY = Math.max(0, uiHeight - HEADER_HEIGHT);
      this.x = Math.max(0, Math.min(maxX, this.x));
      this.y = Math.max(0, Math.min(maxY, this.y));
   }

   private int getRawContentHeight() {
      if (this.entries.isEmpty()) {
         return EMPTY_HEIGHT;
      }
      int height = 0;
      for (ModuleEntry entry : this.entries) {
         height += entry.getHeight();
      }
      return height;
   }

   private int getMaxBodyHeight() {
      return Math.max(32, this.screen.getUiHeight() - this.y - 1);
   }

   private int getTargetBodyHeight() {
      return Math.min(this.getRawContentHeight() + BODY_PADDING * 2, this.getMaxBodyHeight());
   }

   private int getAnimatedBodyHeight() {
      return Math.round(this.getTargetBodyHeight() * this.expandAnimation.get());
   }

   private int getMaxScroll() {
      return Math.max(0, this.getRawContentHeight() + BODY_PADDING * 2 - this.getTargetBodyHeight());
   }

   private boolean isHeaderHovered(double mouseX, double mouseY) {
      return mouseX >= this.x && mouseX < this.x + this.getWidth() && mouseY >= this.y && mouseY < this.y + HEADER_HEIGHT;
   }

   private boolean isBodyHovered(double mouseX, double mouseY) {
      int bodyHeight = this.getAnimatedBodyHeight();
      return bodyHeight > 0
         && mouseX >= this.x
         && mouseX < this.x + this.getWidth()
         && mouseY >= this.y + HEADER_HEIGHT
         && mouseY < this.y + HEADER_HEIGHT + bodyHeight;
   }

   public void render(GuiGraphicsExtractor graphics, Font font, int mouseX, int mouseY, float deltaSeconds) {
      boolean animated = this.config.animations.getValue();
      this.expandAnimation.setTarget(this.expanded ? 1.0F : 0.0F);
      this.expandAnimation.update(deltaSeconds, animated);
      boolean headerHovered = this.isHeaderHovered(mouseX, mouseY);
      if (headerHovered && !this.wasHeaderHovered) {
         GuiSounds.playHover();
      }
      this.wasHeaderHovered = headerHovered;
      this.headerHoverAnimation.setTarget(headerHovered ? 1.0F : 0.0F);
      float headerHover = this.headerHoverAnimation.update(deltaSeconds, animated);
      int width = this.getWidth();
      int rawContentHeight = this.getRawContentHeight();
      int maxBodyHeight = Math.max(32, this.screen.getUiHeight() - this.y - 1);
      int targetBodyHeight = Math.min(rawContentHeight + BODY_PADDING * 2, maxBodyHeight);
      int bodyHeight = Math.round(targetBodyHeight * this.expandAnimation.get());
      int height = HEADER_HEIGHT + bodyHeight;
      Color accentColor = this.config.accent.getValue();
      int accent = accentColor.getRGB();
      boolean hasBody = bodyHeight > 0;
      GuiDrawUtils.fillRect(graphics, this.x, this.y, width, height, GuiTheme.panelBackground(this.config));
      GuiDrawUtils.fillRect(graphics, this.x, this.y, width, HEADER_HEIGHT, GuiTheme.headerBackground(this.config));
      if (headerHover > 0.01F) {
         GuiDrawUtils.fillRect(graphics, this.x, this.y, width, HEADER_HEIGHT, ColorUtils.toArgb(255, 255, 255, (int)(14.0F * headerHover)));
      }
      int lineColor = ColorUtils.withAlpha(accentColor, (int)(120.0F + 110.0F * headerHover));
      graphics.fill(this.x + 1, this.y + HEADER_HEIGHT - 1, this.x + width - 1, this.y + HEADER_HEIGHT, lineColor);
      String indicator = this.expanded ? "-" : "+";
      int slotWidth = Math.max(GuiFont.width(font, "+"), GuiFont.width(font, "-"));
      int slotX = this.x + width - slotWidth - 5;
      int indicatorWidth = GuiFont.width(font, indicator);
      int indicatorX = slotX + (slotWidth - indicatorWidth) / 2;
      String title = GuiFont.fit(font, this.category.getName(), Math.max(0, slotX - this.x - 6 - 3));
      GuiFont.draw(graphics, font, title, this.x + 6, this.y + 2, GuiTheme.textPrimary());
      int indicatorColor = ColorUtils.lerpArgb(GuiTheme.textMuted(), accent, Math.max(headerHover, this.expandAnimation.get()));
      GuiFont.draw(graphics, font, indicator, indicatorX, this.y + 2, indicatorColor);
      if (!hasBody) {
         return;
      }
      int bodyTop = this.y + HEADER_HEIGHT;
      graphics.enableScissor(this.x, bodyTop, this.x + width, bodyTop + bodyHeight);
      int rowY = bodyTop + BODY_PADDING - this.scrollOffset;
      if (this.entries.isEmpty()) {
         String empty = "Empty";
         int textWidth = GuiFont.width(font, empty);
         GuiFont.draw(graphics, font, empty, this.x + (width - textWidth) / 2, rowY + 2, GuiTheme.textMuted());
      } else {
         for (ModuleEntry entry : this.entries) {
            entry.render(graphics, font, this.x + MODULE_INSET, rowY, width - MODULE_INSET * 2, mouseX, mouseY, deltaSeconds);
            rowY += entry.getHeight();
         }
      }
      graphics.disableScissor();
      int content = rawContentHeight + BODY_PADDING * 2;
      int maxScroll = Math.max(0, content - targetBodyHeight);
      if (maxScroll > 0) {
         int trackX = this.x + width - 4;
         int trackY = bodyTop + 2;
         int trackHeight = Math.max(6, bodyHeight - 4);
         graphics.fill(trackX, trackY, trackX + 2, trackY + trackHeight, 0x24FFFFFF);
         int thumbHeight = Math.max(8, trackHeight * bodyHeight / content);
         float progress = -this.scrollOffset / (float)maxScroll;
         int thumbY = trackY + (int)((trackHeight - thumbHeight) * Math.max(0.0F, Math.min(1.0F, progress)));
         GuiDrawUtils.fillRect(graphics, trackX, thumbY, 2, thumbHeight, accent);
      }
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (this.isHeaderHovered(mouseX, mouseY)) {
         if (button == 0) {
            GuiSounds.playClick();
            this.dragging = true;
            this.dragOffsetX = (int)(mouseX - this.x);
            this.dragOffsetY = (int)(mouseY - this.y);
            this.screen.bringToFront(this);
            return true;
         }
         if (button == 1) {
            GuiSounds.playRightClick();
            this.expanded = !this.expanded;
            this.expandAnimation.setTarget(this.expanded ? 1.0F : 0.0F);
            this.scrollOffset = 0;
            return true;
         }
      }
      if (!this.isBodyHovered(mouseX, mouseY)) {
         return false;
      }
      int width = this.getWidth();
      int rowY = this.y + HEADER_HEIGHT + BODY_PADDING - this.scrollOffset;
      for (ModuleEntry entry : this.entries) {
         if (entry.mouseClicked(mouseX, mouseY, button, this.x + MODULE_INSET, rowY, width - MODULE_INSET * 2)) {
            return true;
         }
         rowY += entry.getHeight();
      }
      return false;
   }

   public void mouseReleased() {
      this.dragging = false;
      for (ModuleEntry entry : this.entries) {
         entry.mouseReleased();
      }
   }

   public boolean mouseDragged(double mouseX, double mouseY) {
      if (this.dragging) {
         int maxX = Math.max(0, this.screen.getUiWidth() - this.getWidth());
         int maxY = Math.max(0, this.screen.getUiHeight() - HEADER_HEIGHT);
         this.x = (int)Math.max(0, Math.min(maxX, mouseX - this.dragOffsetX));
         this.y = (int)Math.max(0, Math.min(maxY, mouseY - this.dragOffsetY));
         return true;
      }
      int width = this.getWidth();
      int rowY = this.y + HEADER_HEIGHT + BODY_PADDING - this.scrollOffset;
      for (ModuleEntry entry : this.entries) {
         if (entry.mouseDragged(mouseX, mouseY, this.x + MODULE_INSET, rowY, width - MODULE_INSET * 2)) {
            return true;
         }
         rowY += entry.getHeight();
      }
      return false;
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double scrollY) {
      if (!this.isBodyHovered(mouseX, mouseY)) {
         return false;
      }
      int maxScroll = this.getMaxScroll();
      if (maxScroll <= 0) {
         return false;
      }
      this.scrollOffset = Math.max(-maxScroll, Math.min(0, this.scrollOffset + (int)Math.round(scrollY * 10.0)));
      return true;
   }
}
