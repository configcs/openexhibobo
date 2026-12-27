package client.util;

import java.lang.reflect.Constructor;
import java.util.concurrent.atomic.AtomicInteger;
import net.java.games.input.Controller;
import net.java.games.input.ControllerEnvironment;
import net.java.games.input.Mouse;
import net.java.games.input.Controller.Type;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.Util;
import net.minecraft.util.Util$EnumOS;

public class RawInputManager {
   public static volatile Mouse mouse;
   public static Controller[] controllerArray;
   public static final AtomicInteger counter;
   public static final AtomicInteger counter_2;
   public static volatile boolean running;
   public static final int OBFUSCATED_CONSTANT_1;
   public static final int OBFUSCATED_CONSTANT_2;
   public static final int OBFUSCATED_CONSTANT_3;
   public static final int OBFUSCATED_CONSTANT_4;

   public static ControllerEnvironment getControllerEnvironment() throws ReflectiveOperationException {
      Constructor var0 = Class.forName("net.java.games.input.DefaultControllerEnvironment").getDeclaredConstructors()[0];
      var0.setAccessible(true);
      return (ControllerEnvironment)var0.newInstance();
   }

   public static void resetCounters() {
      counter.set(0);
      counter_2.set(0);
   }

   public static void resetMouse() {
      mouse = null;
   }

   public void init() {
      if (Util.getOSType() != Util$EnumOS.WINDOWS) {
         String var3 = String.valueOf(EnumChatFormatting.RED);
         ChatUtil.sendClientMessage(var3 + "[RawInput] Unsupported OS, using default mouse handling.");
      } else if (!running) {
         try {
            controllerArray = getControllerEnvironment().getControllers();
         } catch (ReflectiveOperationException var2) {
            String var10000 = String.valueOf(EnumChatFormatting.RED);
            ChatUtil.sendClientMessage(var10000 + "[RawInput] Failed to initialize backend, using default mouse handling.");
            return;
         }

         running = true;
         Thread var1 = new Thread(RawInputManager::lambda$init$0);
         var1.setName("inputThread");
         var1.setDaemon(true);
         var1.start();
      }
   }

   public static void scanForMouse() {
      if (controllerArray == null || controllerArray.length == 0) {
         try {
            controllerArray = getControllerEnvironment().getControllers();
         } catch (ReflectiveOperationException var9) {
            sleepMillis(50);
            return;
         }
      }

      for(int var1 = 0; var1 < 3 && mouse == null; ++var1) {
         for(Controller var5 : controllerArray) {
            if (var5.getType() == Type.MOUSE) {
               var5.poll();
               Mouse var6 = (Mouse)var5;
               float var7 = var6.getX().getPollData();
               float var8 = var6.getY().getPollData();
               if (var7 != 0.0F || var8 != 0.0F) {
                  mouse = var6;
                  String var10000 = String.valueOf(EnumChatFormatting.GREEN);
                  ChatUtil.sendClientMessage(var10000 + "[RawInput] Found mouse device.");
                  break;
               }
            }
         }
      }

      sleepMillis(50);
   }

   public static void pollMouse() {
      Mouse var1 = mouse;
      if (var1 != null) {
         for(int var2 = 0; var2 < 5; ++var2) {
            var1.poll();
            counter.addAndGet((int)var1.getX().getPollData());
            counter_2.addAndGet((int)var1.getY().getPollData());
         }

         sleepMillis(5);
      }
   }

   public static void sleepMillis(int var0) {
      try {
         Thread.sleep((long)var0);
      } catch (InterruptedException var2) {
         Thread.currentThread().interrupt();
         running = false;
      }

   }

   public static void lambda$init$0() {
      while(running) {
         try {
            if (mouse == null) {
               scanForMouse();
            } else {
               pollMouse();
            }
         } catch (Throwable var2) {
            running = false;
            mouse = null;
            String var10000 = String.valueOf(EnumChatFormatting.RED);
            ChatUtil.sendClientMessage(var10000 + "[RawInput] Encountered an error and has been disabled.");
         }
      }

   }

   static {
      long[] var0 = new long[]{-1217015022392180731L, -6138011765000110030L, -6614497116150562813L};
      OBFUSCATED_CONSTANT_2 = (int)var0[0];
      OBFUSCATED_CONSTANT_3 = (int)var0[1];
      OBFUSCATED_CONSTANT_4 = (int)var0[2];
      OBFUSCATED_CONSTANT_1 = (int)var0[0];
      counter = new AtomicInteger(0);
      counter_2 = new AtomicInteger(0);
      running = false;
   }
}
