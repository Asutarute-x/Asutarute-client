package dev.asutarute.client.utils.animation;

public final class FloatAnimation {
   private final float speed;
   private float value;
   private float target;

   public FloatAnimation(float initialValue, float speed) {
      this.value = initialValue;
      this.target = initialValue;
      this.speed = speed;
   }

   public void setTarget(float target) {
      this.target = target;
   }

   public float update(float deltaSeconds, boolean animated) {
      if (!animated) {
         this.value = this.target;
         return this.value;
      }
      float delta = Math.max(0.0F, Math.min(0.05F, deltaSeconds));
      float factor = 1.0F - (float)Math.exp(-this.speed * delta);
      this.value += (this.target - this.value) * factor;
      if (Math.abs(this.target - this.value) < 0.001F) {
         this.value = this.target;
      }
      return this.value;
   }

   public float get() {
      return this.value;
   }

   public float getTarget() {
      return this.target;
   }
}
