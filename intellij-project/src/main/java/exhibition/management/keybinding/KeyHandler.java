package exhibition.management.keybinding;

import client.misc.KeyHandlerModifierSwitchMap;
import client.misc.MouseDebug;
import client.module.Toggleable;
import client.util.KeyModifier;
import client.util.Keybind;
import exhibition.Client;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class KeyHandler {
   public static final HashMap hashMap = new HashMap();
   public static final List activeKeyModifiers = new ArrayList();

   public static void handleKeyboardInput(boolean var0) {
      if (Client.INSTANCE != null && !Client.isVanillaMainMenu()) {
         boolean var2 = Keyboard.getEventKeyState();
         int var3 = Keyboard.getEventKey();
         updateKeyModifierState(var3, var2);
         if (var0) {
         }

         if (var3 != 0) {
            if (var3 == 1) {
               activeKeyModifiers.clear();
            }

            if (matches(var3)) {
               ArrayList var4 = new ArrayList();
               var4.addAll((Collection)hashMap.get(var3));
               Iterator var5 = var4.iterator();
               if (var5.hasNext()) {
                  Keybind var6 = (Keybind)var5.next();
                  if (isKeyModifier(var6.getKeyModifier())) {
                     if (var2) {
                        if (var0) {
                           return;
                        }

                        var6.onKeyPressed();
                     }

                     var6.onKeyReleased();
                  }
               }
            }
         }
      }
   }

   public static void handleMouseInput(boolean var0) {
      if (!Client.isVanillaMainMenu()) {
         int var2 = Mouse.getEventButton();
         boolean var3 = Mouse.getEventButtonState();
         if (var2 != -1) {
            if (var2 == 3 || var2 == 4) {
               boolean var4 = Keyboard.isKeyDown(42) || Keyboard.isKeyDown(54) || Mouse.isButtonDown(0) || Mouse.isButtonDown(1) || Mouse.isButtonDown(2);
               if (var4) {
                  if (var2 == 3) {
                     var2 = 4;
                  }

                  int var10000 = Mouse.getEventButton();
                  boolean var10 = var4;
                  int var11 = var2;
                  int var12 = var10000;
                  MouseDebug.logMouseState("FIXED - Original: " + var12 + ", Corrected: " + var11 + ", HasModifier: " + var10);
               }
            }

            MouseDebug.logMouseState("updateMouse - Button: " + var2 + ", Pressed: " + var3);
            if (!var0) {
               if (var2 != 0 && var2 != 1) {
                  int var13 = var2 - 100;
                  if (matches(var13)) {
                     ArrayList var5 = new ArrayList();
                     var5.addAll((Collection)hashMap.get(var13));

                     for (Keybind var7 : client.util.DecompilerRuntime.<Keybind>asIterable(var5)) {
                        if (var7.isMouse()) {
                           boolean var8 = true;
                           KeyModifier var9 = var7.getKeyModifier();
                           if (var9 != null && var9 != KeyModifier.None) {
                              switch (KeyHandlerModifierSwitchMap.valueArray[var9.ordinal()]) {
                                 case 1:
                                    var8 = Keyboard.isKeyDown(42) || Keyboard.isKeyDown(54);
                                    break;
                                 case 2:
                                    var8 = Keyboard.isKeyDown(29) || Keyboard.isKeyDown(157);
                                    break;
                                 case 3:
                                    var8 = Keyboard.isKeyDown(56) || Keyboard.isKeyDown(184);
                              }
                           }

                           if (var8) {
                              if (var3) {
                                 MouseDebug.logKeybind("Mouse" + var2, var2, true);
                                 var7.onKeyPressed();
                              } else {
                                 MouseDebug.logKeybind("Mouse" + var2, var2, false);
                                 var7.onKeyReleased();
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static void updateKeyModifierState(int var0, boolean var1) {
      if (var0 < 0 || var0 > 4) {
         for (KeyModifier var6 : KeyModifier.values()) {
            if (!var6.equals(KeyModifier.None)) {
               int[] var7 = var6.getValueArray();
               if (var7 != null) {
                  for (int var11 : var7) {
                     if (var11 == var0) {
                        boolean var12 = activeKeyModifiers.contains(var6);
                        if (var1) {
                           if (!var12) {
                              activeKeyModifiers.add(var6);
                           }
                        } else if (var12) {
                           activeKeyModifiers.remove(var6);
                        }

                        return;
                     }
                  }
               }
            }
         }
      }
   }

   public static boolean isKeybind(Keybind var0) {
      int var1 = var0.getKeyCode();
      boolean var2 = matches(var1);
      return var2 && ((ArrayList)hashMap.get(var1)).contains(var0);
   }

   public static void processKeybind(Keybind var0) {
      int var2 = var0.getKeyCode();
      boolean var3 = matches(var2);
      if (var3) {
         if (!((ArrayList)hashMap.get(var2)).contains(var0)) {
            ((ArrayList)hashMap.get(var2)).add(var0);
         }
      } else {
         ArrayList var4 = new ArrayList();
         var4.add(var0);
         hashMap.put(var2, var4);
      }
   }

   public static void replaceKeybind(Toggleable var0, Keybind var1, Keybind var2) {
      int var4 = var1.getKeyCode();
      boolean var5 = matches(var4);
      if (var5) {
         Iterator var6 = ((ArrayList)hashMap.get(var4)).iterator();
         if (var6.hasNext()) {
            Keybind var7 = (Keybind)var6.next();
            if (var7.getToggleable().equals(var0)) {
               var7.processKeybind(var2);
               return;
            }
         }
      }
   }

   public static void removeKeybind(Toggleable var0, Keybind var1) {
      int var3 = var1.getKeyCode();
      boolean var4 = matches(var3);
      if (var4) {
         ArrayList var5 = (ArrayList)hashMap.get(var3);
         int var6 = -1;
         int var7 = 0;
         Iterator var8 = var5.iterator();
         if (var8.hasNext()) {
            Keybind var9 = (Keybind)var8.next();
            if (var9.getToggleable().equals(var0)) {
               var6 = var7;
            }

            var7++;
         }

         if (var6 >= 0) {
            var5.remove(var6);
         }
      }
   }

   public static boolean matches(int var0) {
      return hashMap.containsKey(var0);
   }

   static boolean isKeyModifier(KeyModifier var0) {
      return var0 == null || var0 == KeyModifier.None || activeKeyModifiers.contains(var0);
   }
}
