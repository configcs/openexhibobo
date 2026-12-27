package client.misc;

import client.util.TrigFunction;
import net.minecraft.util.MathHelper;

public class TrigTest {
   public static void main(String[] var0) throws Exception {
      TrigFunction[] var2 = TrigFunction.values();
      int var3 = 0;
      if (var3 < var2.length) {
         TrigFunction var4 = var2[var3];
         log("******** " + String.valueOf(var4) + " ***********");
         testTrigFunction(var4, false);
         ++var3;
      }

   }

   public static void testTrigFunction(TrigFunction var0, boolean var1) {
      MathHelper.fastMath = var1;
      switch (var0.ordinal()) {
         case 0:
         case 1:
            double var3 = (double)(-MathHelper.PI);
            double var5 = (double)MathHelper.PI;
         case 2:
         case 3:
            double var7 = (double)-1.0F;
            double var8 = (double)1.0F;
         default:
      }
   }

   public static void log(String var0) {
      System.out.println(var0);
   }
}
