package dev.asutarute.client.events.bus;

import dev.asutarute.client.events.EventHandler;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

public final class MethodEventListener implements EventListener {
   private final Class<?> eventType;
   private final boolean staticListener;
   private final int priority;
   private final MethodHandle handler;

   public MethodEventListener(Class<?> declaringClass, Object subscriber, Method method) {
      this.eventType = method.getParameterTypes()[0];
      this.staticListener = Modifier.isStatic(method.getModifiers());
      this.priority = method.getAnnotation(EventHandler.class).priority();
      try {
         MethodHandles.Lookup lookup = MethodHandles.privateLookupIn(declaringClass, MethodHandles.lookup());
         MethodHandle target = lookup.unreflect(method);
         this.handler = this.staticListener ? target : target.bindTo(subscriber);
      } catch (ReflectiveOperationException failure) {
         throw new IllegalStateException("Cannot bind event handler " + method, failure);
      }
   }

   @Override
   public Class<?> getEventType() {
      return this.eventType;
   }

   @Override
   public int getPriority() {
      return this.priority;
   }

   @Override
   public boolean isStatic() {
      return this.staticListener;
   }

   @Override
   public void call(Object event) {
      try {
         this.handler.invoke(event);
      } catch (Throwable failure) {
         throw new RuntimeException("Failed to dispatch event " + event.getClass().getName(), failure);
      }
   }
}
