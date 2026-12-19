package dev.asutarute.client.events.bus;

public interface EventListener {
   Class<?> getEventType();

   int getPriority();

   boolean isStatic();

   void call(Object event);
}
