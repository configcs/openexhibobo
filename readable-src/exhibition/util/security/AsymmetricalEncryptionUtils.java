package exhibition.util.security;

import java.security.Key;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.KeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import javax.crypto.Cipher;

public class AsymmetricalEncryptionUtils {
   public static String algorithm = "RSA";

   public static byte[] computeByteValArray(byte[] var0, String var1) throws Exception {
      Class var3 = Class.forName("javax.crypto.Cipher");
      Class var4 = Class.forName("java.security.KeyFactory");
      byte[] var5 = (byte[])Class.forName("com.sun.org.apache.xerces.internal.impl.dv.util.Base64").getMethod("decode", String.class).invoke((Object)null, var1);
      Object var6 = Class.forName("java.security.spec.X509EncodedKeySpec").getConstructor(byte[].class).newInstance(var5);
      Object var7 = var4.getMethod("generatePublic", KeySpec.class).invoke(var4.getMethod("getInstance", String.class).invoke((Object)null, algorithm), var6);
      Object var8 = var3.getMethod("getInstance", String.class).invoke((Object)null, algorithm);
      var3.getMethod("init", Integer.TYPE, Key.class).invoke(var8, 1, var7);
      return (byte[])var3.getMethod("doFinal", byte[].class, Integer.TYPE, Integer.TYPE).invoke(var8, var0, 0, var0.length);
   }

   public static String decryptToString(byte[] var0, PublicKey var1) throws Exception {
      Cipher var2 = Cipher.getInstance(algorithm);
      var2.init(2, var1);
      byte[] var3 = var2.doFinal(var0, 0, var0.length);
      return bytesToString(var3);
   }

   public static String bytesToString(byte[] var0) {
      String var2 = "";
      int var4 = var0.length;
      int var5 = 0;
      if (var5 < var4) {
         byte var6 = var0[var5];
         var2 = var2 + (char)(var6 & 255);
         ++var5;
      }

      return var2;
   }

   public static String decryptFromPublicKey(String var0, String var1) throws Exception {
      byte[] var2 = Base64.getDecoder().decode(var1);
      X509EncodedKeySpec var3 = new X509EncodedKeySpec(var2);
      KeyFactory var4 = KeyFactory.getInstance(algorithm);
      PublicKey var5 = var4.generatePublic(var3);
      return decryptToString(Base64.getDecoder().decode(var0), var5);
   }

   public static byte[] computeByteValArray_2(byte[] var0, String var1) throws Exception {
      byte[] var2 = Base64.getDecoder().decode(var1);
      X509EncodedKeySpec var3 = new X509EncodedKeySpec(var2);
      KeyFactory var4 = KeyFactory.getInstance(algorithm);
      PublicKey var5 = var4.generatePublic(var3);
      return computeByteValArray(var0, var5);
   }

   public static byte[] computeByteValArray(byte[] var0, PublicKey var1) throws Exception {
      Cipher var2 = Cipher.getInstance(algorithm);
      var2.init(2, var1);
      return var2.doFinal(var0);
   }
}
