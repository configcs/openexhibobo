package client.util;

public enum KeyModifier {
   None(null),
   Shift(new int[]{42, 54}),
   Control(new int[]{29, 157}),
   Alt(new int[]{56, 184});

   public final int[] valueArray;

   KeyModifier(int[] arg2) {
      this.valueArray = arg2;
   }

   public int[] getValueArray() {
      return this.valueArray;
   }

   public static KeyModifier computeKeyModifier(String var0) {
      for (KeyModifier var5 : values()) {
         if (var5.name().toLowerCase().startsWith(var0.toLowerCase())) {
            return var5;
         }
      }

      return None;
   }
}
