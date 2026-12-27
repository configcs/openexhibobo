package client.security;

import client.management.NotificationType;
import client.misc.DummyPredicate;
import client.misc.OperationResult;
import client.util.ShutdownThread;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import exhibition.Client;
import exhibition.gui.screen.LoginThread;
import exhibition.gui.screen.impl.mainmenu.GuiLoginMenu;
import exhibition.management.notifications.NotificationManager;
import exhibition.util.security.AESCipher;
import exhibition.util.security.AsymmetricalEncryptionUtils;
import exhibition.util.security.AuthenticatedUser;
import exhibition.util.security.BCrypt;
import exhibition.util.security.Connection;
import exhibition.util.security.Crypto;
import exhibition.util.security.HWIDCheck;
import exhibition.util.security.InstrumentationCheck;
import exhibition.util.security.LibraryIntegrityChecker;
import exhibition.util.security.LoginUtil;
import exhibition.util.security.SSLConnector;
import exhibition.util.security.SnitchReporter;
import exhibition.util.security.SystemUtil;
import exhibition.util.security.hwid.HardwareIdentification;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.Base64;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.client.Minecraft;

public class AuthenticationUtil {
   public static int value = 0;
   public static final Object obj = new byte[(int)Math.round((double)5.0F * Math.random())];
   public static Object hardwareIdentification;
   public static String processedUsername = null;

   public static int getMagicConstant() {
      return 32161752;
   }

   public static boolean matches(int var0) {
      return SnitchReporter.snitch(var0, new String[]{""});
   }

   public static String encryptString(String var0) {
      return AESCipher.computeAESCipher("Jkg5NZ4tVxs8CD0n", var0).getText();
   }

   public static Object authenticate(LoginThread var0, GuiLoginMenu var1, String var2, String var3, String var4, String var5) {
      Object var7 = null;

      try {
         String var8 = SystemUtil.getHardwareId();
         var1.setProgress(0.1);

         try {
            String var9 = "";
            if (((OperationResult)InstrumentationCheck.checkInstrumentation()).resultFlag) {
               matches(30303030);
            } else {
               String var10 = "";
               Connection var11 = new Connection("https://api2.minesense.pub/bruh", " E. " + Crypto.decryptWithKeyT(var2) + " U: " + Minecraft.getMinecraft().session.N());
               if (hardwareIdentification == null) {
                  hardwareIdentification = new HardwareIdentification(LibraryIntegrityChecker.getVerifiedSystemInfo());
               }

               var1.setProgress(0.2);
               Class.forName("GT").getDeclaredField("i").set((Object)null, Class.forName("java.lang.String").getMethod("hashCode").invoke(var11.getText()));
               byte[] var12 = new byte[Math.min(var8.getBytes().length, 501)];
               int var13 = 0;
               if (var13 < 501 && var13 < var8.getBytes().length) {
                  var12[var13] = var8.getBytes()[var13];
                  ++var13;
               }

               label166: {
                  String var41 = "";
                  String var16 = decodeBytes(var12);
                  var11.computeConnection_2(new String[]{"aooga", URLEncoder.encode(encryptString(new String(Base64.getEncoder().encode(AsymmetricalEncryptionUtils.computeByteValArray(var16.getBytes(), decodeBytes((byte[])obj))))), "UTF-8")});
                  processedUsername = Crypto.decryptWithKeyT(var2);
                  String var14;
                  var11.computeConnection_2(new String[]{"ooga", var14 = URLEncoder.encode(encryptString(Base64.getEncoder().encodeToString(AsymmetricalEncryptionUtils.computeByteValArray(Crypto.decryptWithKeyT(var2).getBytes(), decodeBytes((byte[])obj)))), "UTF-8")});
                  String var15;
                  var11.computeConnection_2(new String[]{"booga", var15 = URLEncoder.encode(encryptString(Base64.getEncoder().encodeToString(AsymmetricalEncryptionUtils.computeByteValArray(Crypto.decryptWithKeyT(var3).getBytes(), decodeBytes((byte[])obj)))), "UTF-8")});
                  var1.setProgress(0.3);
                  String var17 = ((HardwareIdentification)hardwareIdentification).toJson();
                  JsonObject var18 = new JsonObject();
                  var18.addProperty("username", URLDecoder.decode(var14, "UTF-8"));
                  var18.addProperty("password", URLDecoder.decode(var15, "UTF-8"));
                  var18.add("identifiers", JsonParser.parseString(var17));
                  var11.computeConnection_4(encryptString((new Gson()).toJson(var18)));
                  var1.setProgress(0.4);
                  String var19 = "";
                  SSLConnector.getStringForConnection_2(var11);
                  System.out.println(var11.getText_3());
                  boolean var20 = false;
                  String var21 = "";
                  var1.setProgress((double)0.5F);
                  int var22 = var11.getText_3().hashCode();
                  if (((JsonObject)AuthResponseParser.getObjectForConnection(var11)).has("response")) {
                     Iterator var23 = ((JsonObject)AuthResponseParser.getObjectForConnection(var11)).entrySet().iterator();
                     if (var23.hasNext()) {
                        Map.Entry var24 = (Map.Entry)var23.next();

                        try {
                           label184: {
                              String var25 = (String)var24.getKey();
                              String var26 = decodeBytes(AsymmetricalEncryptionUtils.computeByteValArray_2(Base64.getDecoder().decode(var25), decodeBytes((byte[])obj)));
                              byte var28 = -1;
                              switch (var26.hashCode()) {
                                 case -1551197206:
                                    if (!var26.equals("ciphered")) {
                                       break;
                                    }

                                    var28 = 0;
                                 case 3556498:
                                    if (!var26.equals("test")) {
                                       break;
                                    }

                                    var28 = 1;
                                 case 115792:
                                    if (!var26.equals("uid")) {
                                       break;
                                    }

                                    var28 = 2;
                                 case 3020272:
                                    if (var26.equals("beta")) {
                                       var28 = 3;
                                    }
                              }

                              switch (var28) {
                                 case 0:
                                    var19 = var25;
                                 case 1:
                                    var21 = var25;
                                    Iterator var29 = ((JsonElement)var24.getValue()).getAsJsonObject().entrySet().iterator();
                                    if (var29.hasNext()) {
                                       Map.Entry var30 = (Map.Entry)var29.next();
                                       String var31 = (String)var30.getKey();
                                       String var32 = decodeBytes(AsymmetricalEncryptionUtils.computeByteValArray_2(Base64.getDecoder().decode(var31), decodeBytes((byte[])obj)));
                                       byte var34 = -1;
                                       switch (var32.hashCode()) {
                                          case 3373707:
                                             if (!var32.equals("name")) {
                                                break;
                                             }

                                             var34 = 0;
                                          case 3076010:
                                             if (var32.equals("data")) {
                                                var34 = 1;
                                             }
                                       }

                                       switch (var34) {
                                          case 0:
                                             var9 = var31;
                                          case 1:
                                             var10 = var31;
                                       }
                                    }
                                 case 2:
                                    var41 = var25;
                                 case 3:
                                    break;
                                 default:
                                    break label184;
                              }

                              var20 = true;
                           }
                        } catch (Exception var37) {
                        }
                     }

                     switch (AESCipher.computeAESCipher_2("Jkg5NZ4tVxs8CD0n", ((JsonObject)AuthResponseParser.getObjectForConnection(var11)).get("response").getAsString()).getText().hashCode()) {
                        case -1867169789:
                           if (Client.isBetaBuild() && !var20) {
                              var1.onFrameUpdate();
                              var1.setProgress((double)0.0F);
                              NotificationManager.getInstance().postNotification("Unauthorized User", "Action logged. Client will be closing in {s}s.", 5000L, NotificationType.notificationType_2);
                              DummyPredicate.matches(77777, new String[]{Crypto.decryptWithKeyT(var2), Client.buildVersion, Client.latestVersion});
                              (new ShutdownThread()).start();
                              return var7;
                           }

                           if (((JsonObject)AuthResponseParser.getObjectForConnection(var11)).has(var19)) {
                              String var42 = ((JsonObject)AuthResponseParser.getObjectForConnection(var11)).get(var19).getAsString();
                              String var43 = AsymmetricalEncryptionUtils.decryptFromPublicKey(var42, decodeBytes((byte[])obj));
                              String[] var44 = var43.split(":");
                              boolean var45 = false;
                              boolean var27 = false;

                              try {
                                 if (Crypto.decryptWithKeyT(var2).trim().equalsIgnoreCase(AESCipher.computeAESCipher_2("Jkg5NZ4tVxs8CD0n", var44[0]).getText())) {
                                    var1.setProgress(0.6);
                                    if (!BCrypt.computeOperationResult(((HardwareIdentification)hardwareIdentification).getFingerprint(), var44[1].replace("$2y$", "$2a$")).resultFlag) {
                                       var1.setInvalidHwid();
                                       var1.setProgress((double)0.0F);
                                       return var7;
                                    }

                                    var1.setProgress(0.7);
                                    if (((JsonObject)AuthResponseParser.getObjectForConnection(var11)).has(var21)) {
                                       var7 = ((JsonObject)AuthResponseParser.getObjectForConnection(var11)).get(var21).getAsJsonObject();
                                    }

                                    var1.setProgress(0.8);
                                    Object[] var46 = new Object[]{var44[0], Crypto.decryptWithKeyT(var3), var2, var3, AESCipher.computeAESCipher_2("Jkg5NZ4tVxs8CD0n", var44[0]).getText(), value, var44[1].replace("$2y$", "$2a$"), AsymmetricalEncryptionUtils.decryptFromPublicKey(((JsonObject)AuthResponseParser.getObjectForConnection(var11)).get(var41).getAsString(), decodeBytes((byte[])obj)), var1, var20, var7, var9, var10, null, null, null, null, null, var16};
                                    var1.setProgress(0.9);
                                    if (LoginUtil.getUid() != var22) {
                                       try {
                                          var7 = AuthenticatedUser.create(var46);
                                       } catch (Exception var35) {
                                          var35.printStackTrace();
                                          SnitchReporter.snitch(4, new String[]{var35.getMessage()});
                                       }
                                    } else {
                                       SnitchReporter.snitch(60, new String[]{"" + LoginUtil.getUid(), "" + var22, AESCipher.computeAESCipher_2("Jkg5NZ4tVxs8CD0n", var44[0]).getText()});
                                    }
                                 }
                              } catch (Exception var36) {
                                 var36.printStackTrace();
                              }
                           }
                           break label166;
                        case -1470480413:
                           var1.setInvalidCredentials(true);
                           var1.setProgress((double)0.0F);
                           NotificationManager.getInstance().postNotification("Invalid Password", "Action logged. Reset your password on the forums.", 5000L, NotificationType.notificationType_2);
                           return var7;
                        case -545183277:
                           var1.onFrameUpdate();
                           var1.setProgress((double)0.0F);
                           NotificationManager.getInstance().postNotification("Login Failed", "Action logged. Request your HWID to be set on the forums.", 5000L, NotificationType.notificationType_2);
                           return var7;
                        case 526875570:
                           var1.setInvalidHwid();
                           var1.setProgress((double)0.0F);
                           NotificationManager.getInstance().postNotification("Invalid HWID", "Action logged. Please request a HWID reset on the forums.", 5000L, NotificationType.notificationType);
                           return var7;
                        case 527258899:
                           var1.onFrameUpdate();
                           var1.setProgress((double)0.0F);
                           NotificationManager.getInstance().postNotification("Invalid Username", "Action logged. You are not registered on the forums.", 5000L, NotificationType.notificationType_2);
                           return var7;
                        default:
                           DummyPredicate.matches(11, new String[]{((JsonObject)AuthResponseParser.getObjectForConnection(var11)).get("response").getAsString(), Crypto.decryptWithKeyT(var2), Crypto.decryptWithKeyT(var3), var8});
                     }
                  }

                  var1.setProgress(0.1);
                  var1.setLoginError();
               }

               if (var7 == null) {
                  var1.setProgress((double)0.0F);
                  var1.onFrameUpdate();
               }
            }
         } catch (Exception var38) {
            var38.printStackTrace();
            var7 = null;
            var1.setLoginError();
            var1.setProgress(0.2);
         }
      } catch (Exception var39) {
         var39.printStackTrace();
         var7 = null;
         var1.setLoginError();
         var1.setProgress(0.35);
      }

      return var7;
   }

   public static String decodeBytes(byte[] var0) {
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

   public static Object runHwidCheck(Object var0, boolean var1) {
      try {
         Object[] var2 = new Object[]{var0, var1};
         return HWIDCheck.verifyHardware(var2);
      } catch (Exception var3) {
         return null;
      }
   }
}
