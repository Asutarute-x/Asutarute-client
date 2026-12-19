package dev.asutarute.client.events;

public interface Cancellable {
   boolean isCancelled();

   void setCancelled(boolean cancelled);

   default void cancel() {
      this.setCancelled(true);
   }
}
