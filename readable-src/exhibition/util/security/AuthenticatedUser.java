package exhibition.util.security;

import client.security.AuthenticationUtil;
import client.security.Identifier;
import client.security.hwid.DiskInfo;
import exhibition.Client;
import exhibition.util.HypixelUtil;
import exhibition.util.ObfuscationBase;
import exhibition.util.security.hwid.HardwareIdentification;
import java.util.HashMap;
import java.util.List;

public class AuthenticatedUser extends ObfuscationBase {
   public int userId;
   public boolean beta;
   public String forumUsername;
   public String inputUsername;
   public String hwidHash;
   public List jvmArguments;
   public List disabledModules;
   public List alertModules;
   public HashMap disabledSettings;
   public Object hardwareInfo;
   public static final long AUTH_STATE_MAGIC = -4227956954222641192L;

   public static Object create(Object[] var0) {
      AuthenticatedUser var1 = new AuthenticatedUser();
      var1.forumUsername = (String)var0[0];
      var1.userId = 0;
      var1.beta = false;
      return var1;
   }

   public AuthenticatedUser setUserId(int var1) {
      this.userId = var1;
      return this;
   }

   public AuthenticatedUser setForumUsername(String var1) {
      this.forumUsername = var1;
      return this;
   }

   public AuthenticatedUser setInputUsername(String var1) {
      this.inputUsername = var1;
      return this;
   }

   public AuthenticatedUser setHwidHash(String var1) {
      this.hwidHash = var1;
      return this;
   }

   public AuthenticatedUser setJvmArguments(List var1) {
      this.jvmArguments = var1;
      return this;
   }

   public void onAuthenticated(ObfuscationBase var1) {
      try {
         Client var2 = (Client)var1.getObfuscationBase();
         var2.processFile();
         if (AuthenticationUtil.getMagicConstant() != (int)AUTH_STATE_MAGIC) {
         }
      } catch (Exception var3) {
         var3.printStackTrace();
      }

   }

   public boolean isVerified() {
      return false;
   }

   public void verifyHardware() {
      String var2 = "";

      try {
         if (this.hardwareInfo == null) {
            this.hardwareInfo = new HardwareIdentification(Class.forName("java.lang.Class").getMethod("newInstance").invoke(Class.forName("oshi.SystemInfo")));
         }

         HardwareIdentification var3 = (HardwareIdentification)this.hardwareInfo;
         var2 = var2 + var3.processorName + var3.baseboardInfo.getText_3() + var3.baseboardInfo.getText_2() + var3.computerSystemIdentifier.getText_3() + var3.computerSystemIdentifier.getText_2();
         Identifier[] var4 = var3.displayIdentifiers.getIdentifierArray();
         int var5 = var4.length;
         int var6 = 0;
         if (var6 < var5) {
            Identifier var7 = var4[var6];
            var2 = var2 + var7.getText_2();
            ++var6;
         }

         DiskInfo[] var12 = var3.diskStoreInfo.getDiskInfoArray();
         var5 = var12.length;
         var6 = 0;
         if (var6 < var5) {
            DiskInfo var17 = var12[var6];
            var2 = var2 + var17.getText_2();
            ++var6;
         }

         if (BCrypt.computeOperationResult(var2, this.hwidHash).resultFlag) {
            return;
         }
      } catch (Exception var10) {
         try {
            Class.forName("t3").getDeclaredMethod("r", Integer.TYPE, String[].class).invoke((Object)null, 502, new String[]{this.hwidHash, var2});
         } catch (Exception var8) {
         }

         return;
      }

      try {
         HypixelUtil.verified = true;
         Class.forName("t3").getDeclaredMethod("r", Integer.TYPE, String[].class).invoke((Object)null, 501, new String[]{this.hwidHash, var2});
      } catch (Exception var9) {
      }

   }

   public String getForumUsername() {
      return this.forumUsername;
   }

   public List getJvmArguments() {
      return this.jvmArguments;
   }
}
