package client.minecraft.optifine;

public enum CustomRenderType {
   HORSE,
   DONKEY,
   MULE,
   LLAMA,
   DISPENSER,
   DROPPER;

   public static final CustomRenderType[] customRenderTypeArray = getCustomRenderTypeArray();

   public static CustomRenderType[] getCustomRenderTypeArray() {
      return new CustomRenderType[]{HORSE, DONKEY, MULE, LLAMA, DISPENSER, DROPPER};
   }
}
