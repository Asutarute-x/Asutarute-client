package dev.asutarute.client.events;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class HudRenderEvent extends CancellableEvent {
   private static final HudRenderEvent INSTANCE = new HudRenderEvent();
   private GuiGraphicsExtractor graphics;
   private DeltaTracker deltaTracker;
   private float partialTick;

   private HudRenderEvent() {
   }

   public static HudRenderEvent create(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
      INSTANCE.graphics = graphics;
      INSTANCE.deltaTracker = deltaTracker;
      INSTANCE.partialTick = deltaTracker.getGameTimeDeltaPartialTick(false);
      INSTANCE.resetCancellation();
      return INSTANCE;
   }

   public GuiGraphicsExtractor getGraphics() {
      return this.graphics;
   }

   public DeltaTracker getDeltaTracker() {
      return this.deltaTracker;
   }

   public float getPartialTick() {
      return this.partialTick;
   }
}
