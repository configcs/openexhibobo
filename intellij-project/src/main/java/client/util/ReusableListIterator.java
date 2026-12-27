package client.util;

import client.minecraft.IteratorPool;
import java.util.List;

public class ReusableListIterator implements ResettableIterator {
   public List elements;
   public int index;
   public boolean hasNextElement;

   public void reset(List var1) {
      if (this.hasNextElement) {
         throw new RuntimeException("Iterator still used, oldList: " + String.valueOf(this.elements) + ", newList: " + String.valueOf(var1));
      } else {
         this.elements = var1;
         this.index = 0;
         this.hasNextElement = var1 != null && this.index < var1.size();
      }
   }

   public Object next() {
      if (!this.hasNextElement) {
         return null;
      } else {
         Object var1 = this.elements.get(this.index);
         ++this.index;
         this.hasNextElement = this.index < this.elements.size();
         return var1;
      }
   }

   public boolean hasNext() {
      if (!this.hasNextElement) {
         IteratorPool.processResettableIterator(this);
         return false;
      } else {
         return this.hasNextElement;
      }
   }

   public void remove() {
      throw new UnsupportedOperationException("remove");
   }
}
