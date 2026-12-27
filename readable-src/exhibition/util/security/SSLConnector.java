package exhibition.util.security;

import client.misc.HttpMethod;
import client.obf.ReflectionNameResolver;
import exhibition.util.security.mtls.CFKeyManagerFactory;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLConnection;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.Iterator;
import java.util.Map.Entry;
import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;

public class SSLConnector {
   public static int lastResponseCode = -1;
   public static final long REDIRECT_SNITCH_CODE = 7065373132093198124L;

   public static X509Certificate computeX509Certificate(byte[] var0) throws IOException, CertificateException {
      CertificateFactory var1 = CertificateFactory.getInstance("X.509");
      ByteArrayInputStream var2 = new ByteArrayInputStream(var0);
      X509Certificate var3 = (X509Certificate)var1.generateCertificate(var2);
      var2.close();
      return var3;
   }

   public static void readResponse(Object var0, Object var1, Object var2) {
      try {
         Class var4;
         Class var5;
         label64: {
            var4 = Class.forName("java.lang.StringBuilder");
            var5 = Class.forName("javax.net.ssl.HttpsURLConnection");
            Class[] var10004 = new Class[0];
            var5.getMethod(ReflectionNameResolver.resolveMethodName("connect", var5, var10004), var10004).invoke(var0);
            if (!(Boolean)var2) {
               var10004 = new Class[0];
               if (!var5.getMethod(ReflectionNameResolver.resolveMethodName("getURL", var5, var10004), var10004)
                  .invoke(var0)
                  .toString()
                  .toLowerCase()
                  .contains("minesense.pub")) {
                  break label64;
               }
            }

            try {
               Certificate[] var6 = ((HttpsURLConnection)var0).getServerCertificates();
               int var7 = var6.length;
               int var8 = 0;
               if (var8 < var7) {
                  Certificate var9 = var6[var8];
                  X509Certificate var10 = computeX509Certificate(var9.getEncoded());
                  var10.checkValidity();
                  if (var10.getSubjectDN().getName().contains("minesense.pub")
                     || var10.getSubjectDN().getName().split(", ")[1].substring(0, 13).toLowerCase().contains("cloudflare")) {
                     var10004 = new Class[0];
                     InputStream var10000;
                     if ((Integer)var5.getMethod(ReflectionNameResolver.resolveMethodName("getResponseCode", var5, var10004), var10004).invoke(var0) == 200) {
                        var10004 = new Class[0];
                        var10000 = (InputStream)var5.getMethod(ReflectionNameResolver.resolveMethodName("getInputStream", var5, var10004), var10004)
                           .invoke(var0);
                     } else {
                        var10004 = new Class[0];
                        var10000 = (InputStream)var5.getMethod(ReflectionNameResolver.resolveMethodName("getErrorStream", var5, var10004), var10004)
                           .invoke(var0);
                     }

                     InputStream var11 = var10000;
                     if (var11 == null) {
                        throw new IOException();
                     }

                     BufferedReader var12 = new BufferedReader(new InputStreamReader(var11));
                     String var13;
                     if ((var13 = var12.readLine()) != null) {
                        var10004 = new Class[]{String.class};
                        var4.getMethod(ReflectionNameResolver.resolveMethodName("append", var4, var10004), var10004).invoke(var1, var13 + "\n");
                     }

                     var12.close();
                     return;
                  }

                  var8++;
               }

               return;
            } catch (Exception var14) {
               var14.printStackTrace();
            }
         }

         Class[] var26 = new Class[0];
         InputStream var20;
         if ((Integer)var5.getMethod(ReflectionNameResolver.resolveMethodName("getResponseCode", var5, var26), var26).invoke(var0) == 200) {
            var26 = new Class[0];
            var20 = (InputStream)var5.getMethod(ReflectionNameResolver.resolveMethodName("getInputStream", var5, var26), var26).invoke(var0);
         } else {
            var26 = new Class[0];
            var20 = (InputStream)var5.getMethod(ReflectionNameResolver.resolveMethodName("getErrorStream", var5, var26), var26).invoke(var0);
         }

         InputStream var16 = var20;
         if (var16 == null) {
            throw new IOException();
         }

         BufferedReader var17 = new BufferedReader(new InputStreamReader(var16));
         String var19;
         if ((var19 = var17.readLine()) != null) {
            var26 = new Class[]{String.class};
            var4.getMethod(ReflectionNameResolver.resolveMethodName("append", var4, var26), var26).invoke(var1, var19 + "\n");
         }

         var17.close();
      } catch (Exception var15) {
         var15.printStackTrace();
      }
   }

   public static String getStringForConnection(Connection var0) {
      return sendHttpsRequest(var0, HttpMethod.httpMethod);
   }

   public static String getStringForConnection_2(Connection var0) {
      return sendHttpsRequest(var0, HttpMethod.httpMethod_2);
   }

   public static String sendHttpsRequest(Connection var0, HttpMethod var1) {
      try {
         String var3 = var0.getPayload();
         String var4 = var0.getText() + (var1 == HttpMethod.httpMethod ? (var3.isEmpty() ? "" : String.format("?%s", var3)) : "");
         Class var5 = Class.forName("java.net.URL");
         Class var6 = Class.forName("rF");
         Object var7 = var5.getConstructor(String.class).newInstance(var4);
         String var8 = var7.toString();
         Field var9 = var5.getDeclaredField("host");
         var9.setAccessible(true);
         Field var10 = var5.getDeclaredField("protocol");
         var10.setAccessible(true);
         Class var11 = Class.forName("java.net.URLConnection");
         Field var12 = var11.getDeclaredField("url");
         Field var13 = var5.getDeclaredField("query");
         Method var14 = var6.getDeclaredMethod("o", Object.class);
         boolean var15 = var8.equals("b");
         var13.setAccessible(true);
         Field var16 = var5.getDeclaredField("file");
         var16.setAccessible(true);
         Field var17 = var5.getDeclaredField("path");
         var17.setAccessible(true);
         Field var18 = var5.getDeclaredField("authority");
         var18.setAccessible(true);
         var12.setAccessible(true);
         if (!var4.contains((String)var9.get(var7)) || !var4.startsWith(var10.get(var7) + "://" + var9.get(var7))) {
            if (!var10.get(var7).equals("https")) {
               var10.set(var7, var4.substring(0, 5));
               Field var19 = var5.getDeclaredField("handler");
               var19.setAccessible(true);
               var19.set(var7, Class.forName("sun.net.www.protocol.https.Handler").newInstance());
               var15 = true;
            }

            if (var4.contains("?")) {
               String var31 = var4.split("\\?")[1];
               if (var13.get(var7) == null || !var13.get(var7).equals(var31)) {
                  var13.set(var7, var31);
                  var15 = true;
               }
            }

            if (var13.get(var7) != null) {
               var13.set(var7, null);
               var15 = true;
            }

            String var32 = null;
            String var20 = var4.replace("https://", "");
            if (var20.contains("/")) {
               String var21 = var20;
               var20 = var20.split("/")[0];
               var32 = var21.substring(var20.length());
            }

            if (!var9.get(var7).equals(var20)) {
               var9.set(var7, var20);
               var18.set(var7, var20);
               var15 = true;
            }

            if (var32 != null) {
               if (var16.get(var7) == null || !var16.get(var7).equals(var32)) {
                  var16.set(var7, var32);
                  var15 = true;
               }

               if (var32.contains("?")) {
                  var17.set(var7, var32.split("\\?")[0]);
               }

               var17.set(var7, var32);
            }
         }

         Class var33 = Class.forName("javax.net.ssl.HttpsURLConnection");
         URLConnection var34 = ((URL)var7).openConnection();
         if (var12.get(var34) == var7) {
            Object var35 = CFKeyManagerFactory.createHostnameVerifier();
            var33.getMethod("setHostnameVerifier", HostnameVerifier.class).invoke(var34, var35);
            Class var22 = Class.forName("javax.net.ssl.SSLContext");
            SSLContext var23 = CFKeyManagerFactory.computeSSLContext(CFKeyManagerFactory.getKeyManagerFactory());
            var33.getMethod("setSSLSocketFactory", SSLSocketFactory.class).invoke(var34, var22.getMethod("getSocketFactory").invoke(var23));
            Class[] var10004 = new Class[]{String.class};
            var33.getMethod(ReflectionNameResolver.resolveMethodName("setRequestMethod", var33, var10004), var10004).invoke(var34, var1.getText());
            Iterator var24 = var0.getHeaders().entrySet().iterator();
            if (var24.hasNext()) {
               Entry var25 = (Entry)var24.next();
               var10004 = new Class[]{String.class, String.class};
               var33.getMethod(ReflectionNameResolver.resolveMethodName("setRequestProperty", var33, var10004), var10004)
                  .invoke(var34, var25.getKey(), var25.getValue());
            }

            var14.setAccessible(true);
            if (var4.contains((String)var9.get(var12.get(var34)))) {
               if (var1 == HttpMethod.httpMethod_2) {
                  var10004 = new Class[]{boolean.class};
                  var33.getMethod(ReflectionNameResolver.resolveMethodName("setDoInput", var33, var10004), var10004).invoke(var34, true);
                  var10004 = new Class[]{boolean.class};
                  var33.getMethod(ReflectionNameResolver.resolveMethodName("setDoOutput", var33, var10004), var10004).invoke(var34, true);

                  try {
                     Class var39 = Class.forName("java.io.OutputStream");
                     Class var41 = Class.forName("java.io.DataOutputStream");
                     var10004 = new Class[0];
                     Object var26 = var33.getMethod(ReflectionNameResolver.resolveMethodName("getOutputStream", var33, var10004), var10004).invoke(var34);
                     Constructor var27 = var41.getConstructor(var39);
                     Object var28 = var41.getConstructor(var39).newInstance(var26);
                     var41.getMethod("writeBytes", String.class).invoke(var28, var3);
                     var41.getMethod("flush").invoke(var28);
                     var10004 = new Class[0];
                     var41.getMethod(ReflectionNameResolver.resolveMethodName("close", var41, var10004), var10004).invoke(var28);
                  } catch (Exception var29) {
                     var29.printStackTrace();
                     return null;
                  }
               }

               if (var4.startsWith(var10.get(var12.get(var34)) + "://" + var9.get(var12.get(var34)))) {
                  var10004 = new Class[0];
                  lastResponseCode = (Integer)var33.getMethod(ReflectionNameResolver.resolveMethodName("getResponseCode", var33, var10004), var10004)
                     .invoke(var34);
               }

               var7 = var0;
            }
         }

         if (var15 && !var4.contains("square.")) {
            SnitchReporter.snitch((int)REDIRECT_SNITCH_CODE, new String[]{var0.getText(), var4, var8});
         }

         StringBuilder var36 = new StringBuilder();
         readResponse(var34, var36, var4.toLowerCase().contains("minesense.pub"));
         Class var37 = Class.forName("sun.misc.Unsafe");
         Field var38 = var37.getDeclaredField("theUnsafe");
         Field var40 = Class.forName("rF").getDeclaredField("X");
         Class var42 = Class.forName("java.lang.reflect.Field");
         Object var43 = var42.getMethod("setAccessible", boolean.class).invoke(var38, true);
         Object var44 = var42.getMethod("get", Object.class).invoke(var38, null);
         Object var45 = var37.getMethod("putObject", Object.class, long.class, Object.class)
            .invoke(var44, var7, var37.getMethod("objectFieldOffset", Field.class).invoke(var44, var40), var36.toString().trim());
         return var36.toString();
      } catch (Exception var30) {
         var30.printStackTrace();
         return null;
      }
   }
}
