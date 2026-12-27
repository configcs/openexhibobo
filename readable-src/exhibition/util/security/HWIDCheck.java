package exhibition.util.security;

import client.misc.OperationResult;
import client.security.AuthenticationUtil;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;

public class HWIDCheck {
   public static final Object BYTE_ARRAY_CLASS;

   public static Object verifyHardware(Object[] var0) {
      OperationResult var1 = new OperationResult(new ArrayList(), false);

      try {
         if (!((OperationResult)InstrumentationCheck.checkInstrumentation()).resultFlag) {
            Object var2 = null;
            String var3 = SystemUtil.getHardwareId();
            Object var4 = null;

            for(Field var8 : AuthenticationUtil.class.getFields()) {
               boolean var9 = Boolean.parseBoolean(Class.forName("java.lang.reflect.Modifier").getMethod("isFinal", Integer.TYPE).invoke((Object)null, var8.getModifiers()).toString());
               if (var8.getType().equals(var0.getClass().getComponentType()) && var9) {
                  break;
               }
            }

            Field var13 = Class.forName("GT").getDeclaredField("e");
            Class var14 = Class.forName("sun.misc.Unsafe");
            Field var15 = var14.getDeclaredField("theUnsafe");
            Class var16 = Class.forName("java.lang.reflect.Field");
            var16.getMethod("setAccessible", Boolean.TYPE).invoke(var15, true);
            Object var17 = var16.getMethod("get", Object.class).invoke(var15, null);
            String var18 = "";
            String var10 = "-";
            String var11 = "getAndSetObject";
            Method var10000 = var14.getMethod(var11, Object.class, Long.TYPE, Object.class);
            Object[] var10002 = new Object[]{var14.getMethod("staticFieldBase", Field.class).invoke(var17, var13), var14.getMethod("staticFieldOffset", Field.class).invoke(var17, var13), null};
            String var10005 = var11.charAt(0) + "H68s" + var11.charAt(14) + "Z" + var11.charAt(3) + "84Q";
            String var10006 = BruhKeyPartB.getM0FBMDI3MTQ2RDlDM0NB();
            var10002[2] = AESCipher.computeByteValArray(var10005, var10006 + getKeyFragment5() + BruhKeyPartA.getKT1k6W200ziak3qxnl6U() + BruhKeyPartA.getKeyFragment4() + BruhClass.getKeyFragment5() + BruhKeyPartA.getIgiWl6dh1K2C8OQkkljX() + getObPMQLfSKbrRJabxaU83() + BruhClass.getNqS395WkTr8lYRu3ksoi() + getKeyFragment8() + BruhClass.getKeyFragment4() + BruhKeyPartB.getKeyFragment3() + BruhKeyPartA.getQOxQIVkTQBvPfW7iunBo() + BruhClass.getAlxyMsog8wvQ3Bc0ksyS() + BruhKeyPartB.getKeyFragment1() + BruhKeyPartA.getKeyFragment3() + getHuNPMkqbld4afGNxfHUj() + getKeyFragment7() + getKeyFragment3() + BruhClass.getSgRt23X3FfL9lx65olpt() + BruhKeyPartB.getNy8AiAD2D3fmyuOHU25y() + BruhClass.getYhB9fLhpUC9f9Ki3jBaB() + getKeyFragment2() + BruhKeyPartB.getKDbltAg2dpsQHqQr1knB() + BruhKeyPartB.getKeyFragment6() + BruhKeyPartA.getFCTGRsaV7L2mn1QtXhue() + BruhClass.getKeyFragment3() + BruhKeyPartB.getKeyFragment4() + getKeyFragment4() + BruhKeyPartA.getKeyFragment2() + BruhClass.getKeyFragment1() + BruhClass.getKeyFragment7() + BruhKeyPartA.getKeyFragment1() + BruhKeyPartA.getW5aWl4drMJU1hpFLFJgI() + getOWXrCRwQT4VTnRFBJbH8() + BruhKeyPartB.getVal7ijHEZMk64cDOlh0QBkp() + BruhClass.getRKVrAZaAnAASqJR0MDqK() + BruhKeyPartB.getPrbDyPmRv2oHbkhXvytU() + BruhClass.getKeyFragment6() + BruhKeyPartA.getN45hoeUDQnBWMpbMnOb8() + getNkcoS75R2Er8L6wPcFgw() + BruhClass.getKeyFragment2() + getAb64cvlVXQguoBU6Hdea() + getKeyFragment1() + BruhKeyPartA.getVal1wuEn8Wzj3SGYTDv5H7X() + BruhKeyPartB.getKeyFragment2() + BruhKeyPartB.getNW7dChQIxbW30p5StoIL() + BruhKeyPartA.getKeyFragment5() + BruhClass.getVal4VXGrzDEmpcp2sdKJmcK() + BruhKeyPartA.getKDlFO10Qw3Cco0gBSZx3() + BruhKeyPartB.getKeyFragment5() + BruhKeyPartB.getVal7Zv2NWg0xbBd80A9Z8WF() + getKeyFragment6());
            var10000.invoke(var17, var10002);
            if (var15 != null) {
               return var1.equals(var0[1]);
            }
         }
      } catch (Exception var12) {
      }

      return var1;
   }

   public static String getObPMQLfSKbrRJabxaU83() {
      return "ObPMQLfSKbrRJabxaU83";
   }

   public static String getKeyFragment1() {
      return "EIFk+yTtdMCL7TnysvKe";
   }

   public static String getKeyFragment2() {
      return "Ssk5bE9wCeuP74UG+u2O";
   }

   public static String getHuNPMkqbld4afGNxfHUj() {
      return "huNPMkqbld4afGNxfHUj";
   }

   public static String getKeyFragment3() {
      return "vGQ4JaSn93c+65ujlYxZ";
   }

   public static String getAb64cvlVXQguoBU6Hdea() {
      return "ab64cvlVXQguoBU6Hdea";
   }

   public static String getKeyFragment4() {
      return "LV1mP/A82pBU3A+N8lCR";
   }

   public static String getKeyFragment5() {
      return "MpCnn2SzmlY5/eqQjG9e";
   }

   public static String getOWXrCRwQT4VTnRFBJbH8() {
      return "OWXrCRwQT4VTnRFBJbH8";
   }

   public static String getKeyFragment6() {
      return "/kjF";
   }

   public static String getKeyFragment7() {
      return "Cvybdx+JTeq1/PhIMR7j";
   }

   public static String getNkcoS75R2Er8L6wPcFgw() {
      return "NkcoS75R2Er8L6wPcFgw";
   }

   public static String getKeyFragment8() {
      return "pk6Q9MZx8Cphm+mHwpmM";
   }

   static {
      Class var6 = null;

      try {
         var6 = Class.forName("java.lang.String").getMethod("getBytes").getReturnType();
      } catch (Exception var8) {
      }

      BYTE_ARRAY_CLASS = var6;
   }
}
