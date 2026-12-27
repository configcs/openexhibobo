package client.util;

public enum TrigFunction {
   SIN,
   COS,
   ASIN,
   ACOS;

   public static final TrigFunction[] trigFunctionArray = getTrigFunctionArray();

   public static TrigFunction[] getTrigFunctionArray() {
      return new TrigFunction[]{SIN, COS, ASIN, ACOS};
   }
}
