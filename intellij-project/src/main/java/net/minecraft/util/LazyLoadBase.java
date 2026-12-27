package net.minecraft.util;

public abstract class LazyLoadBase {
   public Object value;
   public boolean isLoaded = false;

   public Object getValue() {
      if (!this.isLoaded) {
         this.isLoaded = true;
         this.value = this.load();
      }

      return this.value;
   }

   public abstract Object load();
}
