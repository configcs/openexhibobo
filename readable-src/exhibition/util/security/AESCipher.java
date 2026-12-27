package exhibition.util.security;

import client.security.AuthenticationUtil;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class AESCipher {
   public static final int AES_BLOCK_SIZE = 16;
   public static final char[] chArray = new char[]{'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F'};
   public String cipherText;
   public String iv;
   public String errorMessage;

   public AESCipher(String var1, String var2, String var3) {
      this.iv = var1;
      this.cipherText = var2;
      this.errorMessage = var3;
   }

   public static AESCipher computeAESCipher(String var0, String var1) {
      String var2 = null;

      try {
         if (!isValidKeyLength(var0)) {
            throw new Exception("Secret key's length must be 128, 192 or 256 bits");
         } else {
            SecureRandom var3 = new SecureRandom();
            byte[] var4 = new byte[8];
            var3.nextBytes(var4);
            var2 = toHex(var4);
            var4 = var2.getBytes(StandardCharsets.UTF_8);
            IvParameterSpec var5 = new IvParameterSpec(var4);
            SecretKeySpec var6 = new SecretKeySpec(var0.getBytes(StandardCharsets.UTF_8), "AES");
            Cipher var7 = Cipher.getInstance("AES/CBC/PKCS5Padding");
            var7.init(1, var6, var5);
            byte[] var8 = var7.doFinal(var1.getBytes("UTF-8"));
            ByteBuffer var9 = ByteBuffer.allocate(var4.length + var8.length);
            var9.put(var4);
            var9.put(var8);
            String var10 = AuthenticationUtil.decodeBytes(Base64.getEncoder().encode(var9.array()));
            return new AESCipher(var2, var10, (String)null);
         }
      } catch (Throwable var11) {
         var11.printStackTrace();
         return new AESCipher(var2, (String)null, var11.getMessage());
      }
   }

   public static AESCipher computeAESCipher_2(String var0, String var1) {
      try {
         if (!isValidKeyLength(var0)) {
            throw new Exception("Secret key's length must be 128, 192 or 256 bits");
         } else {
            byte[] var2 = Base64.getDecoder().decode(var1.getBytes());
            IvParameterSpec var3 = new IvParameterSpec(var2, 0, 16);
            SecretKeySpec var4 = new SecretKeySpec(var0.getBytes(StandardCharsets.UTF_8), "AES");
            Cipher var5 = Cipher.getInstance("AES/CBC/PKCS5Padding");
            var5.init(2, var4, var3);
            String var6 = new String(var5.doFinal(var2, 16, var2.length - 16));
            return new AESCipher(toHex(var3.getIV()), var6, (String)null);
         }
      } catch (Throwable var7) {
         var7.printStackTrace();
         return new AESCipher((String)null, (String)null, var7.getMessage());
      }
   }

   public static byte[] computeByteValArray(String var0, String var1) {
      try {
         byte[] var3 = Base64.getDecoder().decode(var1.getBytes());
         IvParameterSpec var4 = new IvParameterSpec(var3, 0, 16);
         byte[] var5 = new byte[16];
         int var6 = 0;
         if (var6 < 16) {
            if (var6 == 0) {
               var5[var6] = HWIDCheck.getKeyFragment1().substring(0, 1).getBytes()[var6];
            }

            if (var6 <= 2) {
               var5[var6] = HWIDCheck.getKeyFragment7().substring(0, 1).getBytes()[0];
            }

            if (var6 == 3) {
               var5[var6] = 78;
            }

            if (var6 == 4) {
               var5[var6] = 121;
            }

            var5[var6] = var0.getBytes()[var6 - 5];
            ++var6;
         }

         SecretKeySpec var10 = new SecretKeySpec(var5, "AES");
         Cipher var7 = Cipher.getInstance("AES/CBC/PKCS5Padding");
         var7.init(2, var10, var4);
         return var7.doFinal(var3, 16, var3.length - 16);
      } catch (Throwable var8) {
         var8.printStackTrace();
         return null;
      }
   }

   public static boolean isValidKeyLength(String var0) {
      return var0.length() == 16 || var0.length() == 24 || var0.length() == 32;
   }

   public static String toHex(byte[] var0) {
      char[] var2 = new char[var0.length * 2];
      int var3 = 0;
      if (var3 < var0.length) {
         int var4 = var0[var3] & 255;
         var2[var3 * 2] = chArray[var4 >>> 4];
         var2[var3 * 2 + 1] = chArray[var4 & 15];
         ++var3;
      }

      return new String(var2);
   }

   public String getText() {
      return this.cipherText;
   }

   public String getText_2() {
      return this.iv;
   }

   public String getText_3() {
      return this.errorMessage;
   }

   public boolean hasError() {
      return this.errorMessage != null;
   }

   public String toString() {
      return this.getText();
   }
}
