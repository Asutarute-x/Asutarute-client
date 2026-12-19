package dev.asutarute.client.gui.screens;

import dev.asutarute.client.AsutaruteClient;
import dev.asutarute.client.ClientAccess;
import dev.asutarute.client.ClientContext;
import dev.asutarute.client.audio.GuiSounds;
import dev.asutarute.client.gui.components.ColorPicker;
import dev.asutarute.client.gui.components.ModuleEntry;
import dev.asutarute.client.gui.panels.CategoryPanel;
import dev.asutarute.client.modules.Keybind;
import dev.asutarute.client.modules.ModuleCategory;
import dev.asutarute.client.modules.client.ClickGuiModule;
import dev.asutarute.client.render.GuiScaleUtils;
import dev.asutarute.client.settings.ColorSetting;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class ClickGuiScreen extends Screen {
   private final ClickGuiModule config;
   private final List<CategoryPanel> panels = new ArrayList<>();
   private final ColorPicker colorPicker;
   private ModuleEntry listeningEntry;
   private float uiScale = 1.0F;
   private boolean pointerDown;
   private long lastFrameNanos;

   public ClickGuiScreen(ClickGuiModule config) {
      super(Component.literal(AsutaruteClient.NAME));
      this.config = config;
      for (ModuleCategory category : ModuleCategory.values()) {
         this.panels.add(new CategoryPanel(category, this, config));
      }
      this.colorPicker = new ColorPicker(this);
   }

   public void openColorPicker(ColorSetting setting, int rowX, int rowRight, int rowY) {
      this.colorPicker.open(setting, rowX, rowRight, rowY);
   }

   @Override
   protected void init() {
      super.init();
      this.uiScale = GuiScaleUtils.computeScale(this.config, ClientAccess.minecraft().getWindow().getGuiScale());
      this.layoutPanels();
   }

   public float getUiScale() {
      return this.uiScale;
   }

   public int getUiWidth() {
      return Math.max(1, Math.round(this.width / this.uiScale));
   }

   public int getUiHeight() {
      return Math.max(1, Math.round(this.height / this.uiScale));
   }

   private void updateScale() {
      float newScale = GuiScaleUtils.computeScale(this.config, ClientAccess.minecraft().getWindow().getGuiScale());
      if (Math.abs(newScale - this.uiScale) <= 0.001F) {
         return;
      }
      this.uiScale = newScale;
      int uiWidth = this.getUiWidth();
      int uiHeight = this.getUiHeight();
      for (CategoryPanel panel : this.panels) {
         panel.clampToBounds(uiWidth, uiHeight);
      }
   }

   private void layoutPanels() {
      int uiWidth = this.getUiWidth();
      int x = 1;
      int y = 1;
      int rowHeight = 0;
      for (CategoryPanel panel : this.panels) {
         int panelWidth = panel.getWidth();
         if (x + panelWidth > uiWidth - 1 && x > 1) {
            x = 1;
            y += rowHeight + 1;
            rowHeight = 0;
         }
         panel.setPosition(x, y);
         x += panelWidth + 1;
         rowHeight = Math.max(rowHeight, panel.getHeight());
      }
   }

   @Override
   public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
      if (this.config.blur.getValue() && this.minecraft.options.getMenuBackgroundBlurriness() >= 1) {
         graphics.blurBeforeThisStratum();
      }
   }

   @Override
   public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
      long now = System.nanoTime();
      float deltaSeconds = this.lastFrameNanos == 0L ? 0.016F : (now - this.lastFrameNanos) / 1_000_000_000.0F;
      this.lastFrameNanos = now;
      if (!this.pointerDown) {
         this.updateScale();
      }
      GuiSounds.setEnabled(this.config.sound.getValue());
      graphics.fill(0, 0, this.width, this.height, 0xAA000000);
      int mouseUiX = (int)(mouseX / this.uiScale);
      int mouseUiY = (int)(mouseY / this.uiScale);
      graphics.pose().pushMatrix();
      graphics.pose().scale(this.uiScale, this.uiScale);
      for (CategoryPanel panel : this.panels) {
         panel.render(graphics, this.font, mouseUiX, mouseUiY, deltaSeconds);
      }
      this.colorPicker.render(graphics, this.font, mouseUiX, mouseUiY);
      graphics.pose().popMatrix();
   }

   @Override
   public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
      this.pointerDown = true;
      double mouseX = event.x() / this.uiScale;
      double mouseY = event.y() / this.uiScale;
      if (this.colorPicker.mouseClicked(mouseX, mouseY, event.button())) {
         return true;
      }
      if (this.listeningEntry != null) {
         this.listeningEntry.handleMouse(event.button());
         return true;
      }
      for (int i = this.panels.size() - 1; i >= 0; i--) {
         if (this.panels.get(i).mouseClicked(mouseX, mouseY, event.button())) {
            return true;
         }
      }
      return super.mouseClicked(event, doubleClick);
   }

   @Override
   public boolean mouseReleased(MouseButtonEvent event) {
      this.colorPicker.mouseReleased();
      for (CategoryPanel panel : this.panels) {
         panel.mouseReleased();
      }
      this.pointerDown = false;
      this.updateScale();
      return super.mouseReleased(event);
   }

   @Override
   public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
      double mouseX = event.x() / this.uiScale;
      double mouseY = event.y() / this.uiScale;
      if (this.colorPicker.mouseDragged(mouseX, mouseY)) {
         return true;
      }
      for (CategoryPanel panel : this.panels) {
         if (panel.mouseDragged(mouseX, mouseY)) {
            return true;
         }
      }
      return super.mouseDragged(event, dragX, dragY);
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
      double uiMouseX = mouseX / this.uiScale;
      double uiMouseY = mouseY / this.uiScale;
      for (CategoryPanel panel : this.panels) {
         if (panel.mouseScrolled(uiMouseX, uiMouseY, scrollY)) {
            return true;
         }
      }
      return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
   }

   @Override
   public boolean keyPressed(KeyEvent event) {
      if (this.listeningEntry != null) {
         this.listeningEntry.handleKey(event.key());
         return true;
      }
      int key = event.key();
      if (key == GLFW.GLFW_KEY_ESCAPE && this.colorPicker.isOpen()) {
         this.colorPicker.close();
         return true;
      }
      if (key == GLFW.GLFW_KEY_ESCAPE) {
         this.onClose();
         return true;
      }
      Keybind keybind = this.config.getKeybind();
      if (!keybind.isUnbound() && !keybind.mouse() && keybind.code() == key) {
         this.onClose();
         return true;
      }
      return super.keyPressed(event);
   }

   @Override
   public void onClose() {
      this.listeningEntry = null;
      this.colorPicker.close();
      if (this.config.isToggled()) {
         this.config.setToggled(false);
      } else {
         ClientAccess.minecraft().gui.setScreen(null);
      }
      if (ClientContext.configurationManager != null) {
         ClientContext.configurationManager.save();
      }
   }

   @Override
   public void removed() {
      super.removed();
      this.listeningEntry = null;
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   public void setListeningEntry(ModuleEntry entry) {
      if (this.listeningEntry != null && this.listeningEntry != entry) {
         this.listeningEntry.setListening(false);
      }
      this.listeningEntry = entry;
      if (entry != null) {
         entry.setListening(true);
      }
   }

   public void clearListening(ModuleEntry entry) {
      if (this.listeningEntry == entry) {
         this.listeningEntry = null;
      }
   }

   public void bringToFront(CategoryPanel panel) {
      if (this.panels.remove(panel)) {
         this.panels.add(panel);
      }
   }
}
