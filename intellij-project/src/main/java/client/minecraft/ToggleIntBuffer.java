package client.minecraft;

import java.nio.IntBuffer;
import java.util.Arrays;

public class ToggleIntBuffer {
   public final IntBuffer intBuffer;
   public final int alternateOffset;
   public final boolean[] flagArray;
   public final boolean[] flagArray_2;

   public ToggleIntBuffer(IntBuffer var1, int var2) {
      this.intBuffer = var1;
      this.alternateOffset = var2;
      this.flagArray = new boolean[var1.capacity()];
      this.flagArray_2 = new boolean[var1.capacity()];
   }

   public int getCurrentValue(int var1) {
      return this.getValue(var1, this.flagArray[var1]);
   }

   public int getAlternateValue(int var1) {
      return this.getValue(var1, !this.flagArray[var1]);
   }

   public int getValue(int var1, boolean var2) {
      int var3 = var2 ? this.alternateOffset : 0;
      return this.intBuffer.get(var3 + var1);
   }

   public void toggle(int var1) {
      this.flagArray[var1] = !this.flagArray[var1];
      this.flagArray_2[var1] = true;
   }

   public boolean matches(int var1) {
      return this.flagArray_2[var1];
   }

   public void reset() {
      Arrays.fill(this.flagArray, false);
      Arrays.fill(this.flagArray_2, false);
   }
}
