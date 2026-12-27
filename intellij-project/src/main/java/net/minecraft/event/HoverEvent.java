package net.minecraft.event;

import net.minecraft.util.IChatComponent;

public class HoverEvent {
   public final HoverEvent$Action action;
   public final IChatComponent value;

   public HoverEvent(HoverEvent$Action var1, IChatComponent var2) {
      this.action = var1;
      this.value = var2;
   }

   public HoverEvent$Action getAction() {
      return this.action;
   }

   public IChatComponent getValue() {
      return this.value;
   }

   public boolean equals(Object var1) {
      if (this == var1) {
         return true;
      } else if (var1 != null && this.getClass() == var1.getClass()) {
         HoverEvent var2 = (HoverEvent)var1;
         if (this.action != var2.action) {
            return false;
         } else {
            if (this.value != null) {
               if (!this.value.equals(var2.value)) {
                  return false;
               }
            } else if (var2.value != null) {
               return false;
            }

            return true;
         }
      } else {
         return false;
      }
   }

   public String toString() {
      return "HoverEvent{action=" + String.valueOf(this.action) + ", value='" + String.valueOf(this.value) + "'}";
   }

   public int hashCode() {
      int var2 = this.action.hashCode();
      var2 = 31 * var2 + (this.value != null ? this.value.hashCode() : 0);
      return var2;
   }
}
