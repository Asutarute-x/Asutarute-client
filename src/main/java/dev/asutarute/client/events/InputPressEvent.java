package dev.asutarute.client.events;

public final class InputPressEvent extends CancellableEvent {
   private final int code;
   private final boolean mouse;

   public InputPressEvent(int code, boolean mouse) {
      this.code = code;
      this.mouse = mouse;
   }

   public int getCode() {
      return this.code;
   }

   public boolean isMouse() {
      return this.mouse;
   }
}
