package dev.asutarute.client.utils;

public interface Toggleable {
   void enable();

   void disable();

   boolean isToggled();

   default void toggle() {
      if (this.isToggled()) {
         this.disable();
      } else {
         this.enable();
      }
   }

   default void setToggled(boolean toggled) {
      if (this.isToggled() != toggled) {
         this.toggle();
      }
   }
}
