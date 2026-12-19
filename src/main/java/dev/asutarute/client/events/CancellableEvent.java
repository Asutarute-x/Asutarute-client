package dev.asutarute.client.events;

public class CancellableEvent implements Cancellable {
   private boolean cancelled;

   @Override
   public boolean isCancelled() {
      return this.cancelled;
   }

   @Override
   public void setCancelled(boolean cancelled) {
      this.cancelled = cancelled;
   }

   public void resetCancellation() {
      this.cancelled = false;
   }

   @Override
   public void cancel() {
      this.cancelled = true;
   }
}
