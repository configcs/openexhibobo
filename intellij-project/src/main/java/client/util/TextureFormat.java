package client.util;

public enum TextureFormat {
   RED(6403),
   INSTANCE((int)-2315354905780387289L),
   RGB(6407),
   BGR((int)-5995437520995712800L),
   RGBA(6408),
   BGRA((int)-2489484991768002335L),
   RED_INTEGER((int)-8442012563956265580L),
   RG_INTEGER((int)7429938786630402600L),
   RGB_INTEGER((int)-4939338327431017064L),
   BGR_INTEGER((int)587023945195097498L),
   RGBA_INTEGER((int)-6713924170238882407L),
   BGRA_INTEGER((int)2872710131722784155L);

   public int glFormat;

   TextureFormat(int arg2) {
      this.glFormat = arg2;
   }

   public int getGlFormat() {
      return this.glFormat;
   }
}
