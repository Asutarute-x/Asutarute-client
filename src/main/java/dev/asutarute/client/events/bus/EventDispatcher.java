package dev.asutarute.client.events.bus;

import dev.asutarute.client.events.Cancellable;

public interface EventDispatcher {
   void subscribe(Object subscriber);

   void unsubscribe(Object subscriber);

   void subscribeStatic(Class<?> listenerClass);

   void unsubscribeStatic(Class<?> listenerClass);

   void subscribeListener(EventListener listener);

   void unsubscribeListener(EventListener listener);

   <T> T post(T event);

   <T extends Cancellable> T postCancellable(T event);
}
