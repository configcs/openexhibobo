package net.minecraft.potion;

import client.minecraft.CustomColors;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import net.minecraft.src.Config;
import net.minecraft.util.IntegerCache;

public class PotionHelper {
   public static final String c;
   public static final String L;
   public static final String B;
   public static final String E;
   public static final String U;
   public static final String u;
   public static final String S;
   public static final String s;
   public static final String h;
   public static final String M;
   public static final String n;
   public static final String y;
   public static final String J;
   public static final String w;
   public static final Map potionRequirements;
   public static final Map potionAmplifiers;
   public static final Map DATAVALUE_COLORS;
   public static final String[] potionPrefixes;
   public static final long a;

   public static boolean checkFlag(int var0, int var1) {
      return (var0 & 1 << var1) != 0;
   }

   public static int m(int var0, int var1) {
      return checkFlag(var0, var1) ? 1 : 0;
   }

   public static int l(int var0, int var1) {
      return checkFlag(var0, var1) ? 0 : 1;
   }

   public static int getPotionPrefixIndex(int var0) {
      return getPotionPrefixIndexFlags(var0, 5, 4, 3, 2, 1);
   }

   public static int calcPotionLiquidColor(Collection var0) {
      int var2 = (int)a;
      if (var0 != null && !var0.isEmpty()) {
         float var3 = 0.0F;
         float var4 = 0.0F;
         float var5 = 0.0F;
         float var6 = 0.0F;

         for(PotionEffect var8 : client.util.DecompilerRuntime.<PotionEffect>asIterable(var0)) {
            if (var8.getIsShowParticles()) {
               int var9 = Potion.potionTypes[var8.getPotionID()].R();
               if (Config.isCustomColors()) {
                  var9 = CustomColors.getPotionColor(var8.getPotionID(), var9);
               }

               for(int var10 = 0; var10 <= var8.getAmplifier(); ++var10) {
                  var3 += (float)(var9 >> 16 & 255) / 255.0F;
                  var4 += (float)(var9 >> 8 & 255) / 255.0F;
                  var5 += (float)(var9 >> 0 & 255) / 255.0F;
                  ++var6;
               }
            }
         }

         if (var6 == 0.0F) {
            return 0;
         } else {
            var3 = var3 / var6 * 255.0F;
            var4 = var4 / var6 * 255.0F;
            var5 = var5 / var6 * 255.0F;
            return (int)var3 << 16 | (int)var4 << 8 | (int)var5;
         }
      } else {
         return Config.isCustomColors() ? CustomColors.getPotionColor(0, var2) : var2;
      }
   }

   public static boolean getAreAmbient(Collection var0) {
      for(PotionEffect var3 : client.util.DecompilerRuntime.<PotionEffect>asIterable(var0)) {
         if (!var3.getIsAmbient()) {
            return false;
         }
      }

      return true;
   }

   public static int getLiquidColor(int var0, boolean var1) {
      Integer var2 = IntegerCache.getInteger(var0);
      if (!var1) {
         if (DATAVALUE_COLORS.containsKey(var2)) {
            return (Integer)DATAVALUE_COLORS.get(var2);
         } else {
            int var3 = calcPotionLiquidColor(getPotionEffects(var2, false));
            DATAVALUE_COLORS.put(var2, var3);
            return var3;
         }
      } else {
         return calcPotionLiquidColor(getPotionEffects(var2, true));
      }
   }

   public static String getPotionPrefix(int var0) {
      int var1 = getPotionPrefixIndex(var0);
      return potionPrefixes[var1];
   }

   public static int getPotionEffect(boolean var0, boolean var1, boolean var2, int var3, int var4, int var5, int var6) {
      int var8 = 0;
      if (var0) {
         var8 = l(var6, var4);
      } else if (var3 != -1) {
         if (var3 == 0 && countSetFlags(var6) == var4) {
            var8 = 1;
         } else if (var3 == 1 && countSetFlags(var6) > var4) {
            var8 = 1;
         } else if (var3 == 2 && countSetFlags(var6) < var4) {
            var8 = 1;
         }
      } else {
         var8 = m(var6, var4);
      }

      if (var1) {
         var8 *= var5;
      }

      if (var2) {
         var8 *= -1;
      }

      return var8;
   }

   public static int countSetFlags(int var0) {
      int var2;
      for(var2 = 0; var0 > 0; ++var2) {
         var0 &= var0 - 1;
      }

      return var2;
   }

   public static int parsePotionEffects(String var0, int var1, int var2, int var3) {
      if (var1 < var0.length() && var2 >= 0 && var1 < var2) {
         int var5 = var0.indexOf(124, var1);
         if (var5 >= 0 && var5 < var2) {
            int var18 = parsePotionEffects(var0, var1, var5 - 1, var3);
            if (var18 > 0) {
               return var18;
            } else {
               int var20 = parsePotionEffects(var0, var5 + 1, var2, var3);
               return var20 > 0 ? var20 : 0;
            }
         } else {
            int var6 = var0.indexOf(38, var1);
            if (var6 >= 0 && var6 < var2) {
               int var19 = parsePotionEffects(var0, var1, var6 - 1, var3);
               if (var19 <= 0) {
                  return 0;
               } else {
                  int var21 = parsePotionEffects(var0, var6 + 1, var2, var3);
                  return var21 <= 0 ? 0 : (var19 > var21 ? var19 : var21);
               }
            } else {
               boolean var7 = false;
               boolean var8 = false;
               boolean var9 = false;
               boolean var10 = false;
               boolean var11 = false;
               byte var12 = -1;
               int var13 = 0;
               int var14 = 0;
               int var15 = 0;

               for(int var16 = var1; var16 < var2; ++var16) {
                  char var17 = var0.charAt(var16);
                  if (var17 >= '0' && var17 <= '9') {
                     if (var7) {
                        var14 = var17 - 48;
                        var8 = true;
                     } else {
                        var13 *= 10;
                        var13 += var17 - 48;
                        var9 = true;
                     }
                  } else if (var17 == '*') {
                     var7 = true;
                  } else if (var17 == '!') {
                     if (var9) {
                        var15 += getPotionEffect(var10, var8, var11, var12, var13, var14, var3);
                        var10 = false;
                        var11 = false;
                        var7 = false;
                        var8 = false;
                        var9 = false;
                        var14 = 0;
                        var13 = 0;
                        var12 = -1;
                     }

                     var10 = true;
                  } else if (var17 == '-') {
                     if (var9) {
                        var15 += getPotionEffect(var10, var8, var11, var12, var13, var14, var3);
                        var10 = false;
                        var11 = false;
                        var7 = false;
                        var8 = false;
                        var9 = false;
                        var14 = 0;
                        var13 = 0;
                        var12 = -1;
                     }

                     var11 = true;
                  } else if (var17 != '=' && var17 != '<' && var17 != '>') {
                     if (var17 == '+' && var9) {
                        var15 += getPotionEffect(var10, var8, var11, var12, var13, var14, var3);
                        var10 = false;
                        var11 = false;
                        var7 = false;
                        var8 = false;
                        var9 = false;
                        var14 = 0;
                        var13 = 0;
                        var12 = -1;
                     }
                  } else {
                     if (var9) {
                        var15 += getPotionEffect(var10, var8, var11, var12, var13, var14, var3);
                        var10 = false;
                        var11 = false;
                        var7 = false;
                        var8 = false;
                        var9 = false;
                        var14 = 0;
                        var13 = 0;
                        var12 = -1;
                     }

                     if (var17 == '=') {
                        var12 = 0;
                     } else if (var17 == '<') {
                        var12 = 2;
                     } else if (var17 == '>') {
                        var12 = 1;
                     }
                  }
               }

               if (var9) {
                  var15 += getPotionEffect(var10, var8, var11, var12, var13, var14, var3);
               }

               return var15;
            }
         }
      } else {
         return 0;
      }
   }

   public static List getPotionEffects(int var0, boolean var1) {
      ArrayList var3 = null;

      for(Potion var7 : Potion.potionTypes) {
         if (var7 != null && (!var7.E() || var1)) {
            String var8 = (String)potionRequirements.get(var7.getId());
            if (var8 != null) {
               int var9 = parsePotionEffects(var8, 0, var8.length(), var0);
               if (var9 > 0) {
                  int var10 = 0;
                  String var11 = (String)potionAmplifiers.get(var7.getId());
                  if (var11 != null) {
                     var10 = parsePotionEffects(var11, 0, var11.length(), var0);
                     if (var10 < 0) {
                        var10 = 0;
                     }
                  }

                  if (var7.isInstant()) {
                     var9 = 1;
                  } else {
                     var9 = 1200 * (var9 * 3 + (var9 - 1) * 2);
                     var9 >>= var10;
                     var9 = (int)Math.round((double)var9 * var7.getEffectiveness());
                     if ((var0 & 16384) != 0) {
                        var9 = (int)Math.round((double)var9 * (double)0.75F + (double)0.5F);
                     }
                  }

                  if (var3 == null) {
                     var3 = Lists.newArrayList();
                  }

                  PotionEffect var12 = new PotionEffect(var7.getId(), var9, var10);
                  if ((var0 & 16384) != 0) {
                     var12.setSplashPotion(true);
                  }

                  var3.add(var12);
               }
            }
         }
      }

      return var3;
   }

   public static int brewBitOperations(int var0, int var1, boolean var2, boolean var3, boolean var4) {
      if (var4) {
         if (!checkFlag(var0, var1)) {
            return 0;
         }
      } else if (var2) {
         var0 &= ~(1 << var1);
      } else if (var3) {
         if ((var0 & 1 << var1) == 0) {
            var0 |= 1 << var1;
         } else {
            var0 &= ~(1 << var1);
         }
      } else {
         var0 |= 1 << var1;
      }

      return var0;
   }

   public static int applyIngredient(int var0, String var1) {
      byte var3 = 0;
      int var4 = var1.length();
      boolean var5 = false;
      boolean var6 = false;
      boolean var7 = false;
      boolean var8 = false;
      int var9 = 0;

      for(int var10 = var3; var10 < var4; ++var10) {
         char var11 = var1.charAt(var10);
         if (var11 >= '0' && var11 <= '9') {
            var9 *= 10;
            var9 += var11 - 48;
            var5 = true;
         } else if (var11 == '!') {
            if (var5) {
               var0 = brewBitOperations(var0, var9, var7, var6, var8);
               var8 = false;
               var6 = false;
               var7 = false;
               var5 = false;
               var9 = 0;
            }

            var6 = true;
         } else if (var11 == '-') {
            if (var5) {
               var0 = brewBitOperations(var0, var9, var7, var6, var8);
               var8 = false;
               var6 = false;
               var7 = false;
               var5 = false;
               var9 = 0;
            }

            var7 = true;
         } else if (var11 == '+') {
            if (var5) {
               var0 = brewBitOperations(var0, var9, var7, var6, var8);
               var8 = false;
               var6 = false;
               var7 = false;
               var5 = false;
               var9 = 0;
            }
         } else if (var11 == '&') {
            if (var5) {
               var0 = brewBitOperations(var0, var9, var7, var6, var8);
               var8 = false;
               var6 = false;
               var7 = false;
               var5 = false;
               var9 = 0;
            }

            var8 = true;
         }
      }

      if (var5) {
         var0 = brewBitOperations(var0, var9, var7, var6, var8);
      }

      return var0 & 32767;
   }

   public static int getPotionPrefixIndexFlags(int var0, int var1, int var2, int var3, int var4, int var5) {
      return (checkFlag(var0, var1) ? 16 : 0) | (checkFlag(var0, var2) ? 8 : 0) | (checkFlag(var0, var3) ? 4 : 0) | (checkFlag(var0, var4) ? 2 : 0) | (checkFlag(var0, var5) ? 1 : 0);
   }

   static {
      String[] var2 = new String[]{"potion.prefix.gross", "!0 & 1 & !2 & !3 & 1+6", "0 & !1 & !2 & !3 & 0+6", "!0 & 1 & 2 & 3 & 2+6", "+0-1-2-3&4-4+13", "potion.prefix.clear", "potion.prefix.charming", "!0 & 1 & 2 & !3 & 2+6", "potion.prefix.refined", "-0+1-2-3&4-4+13", "+0-1+2+3+13&4-4", "potion.prefix.bungling", "potion.prefix.acrid", "!0 & 1 & !2 & 3 & 3+6", "+14&13-13", "potion.prefix.uninteresting", "potion.prefix.flat", "-5+6-7", "potion.prefix.harsh", "potion.prefix.suave", "+0-1+2-3&4-4+13", "!0 & !1 & 2 & 3", "0 & !1 & 2 & 3 & 2+6", "-0-1+2-3&4-4+13", "potion.prefix.smooth", "potion.prefix.foul", "0 & 1 & !2 & 3 & 3+6", "potion.prefix.elegant", "!0 & !1 & !2 & 3 & 3+6", "potion.prefix.diffuse", "potion.prefix.awkward", "0 & 1 & !2 & !3 & 0+6", "potion.prefix.fancy", "0 & !1 & !2 & 3 & 3+6", "potion.prefix.potent", "potion.prefix.rank", "-0+3-4+13", "potion.prefix.mundane", "potion.prefix.bulky", "potion.prefix.thick", "+5-6-7", "+0+1-2+3&4-4+13", "potion.prefix.artless", "potion.prefix.buttered", "+0+1-2-3&4-4+13", "-0+1+2-3+13&4-4", "potion.prefix.dashing", "potion.prefix.stinky", "0 & !1 & 2 & !3", "potion.prefix.milky", "potion.prefix.thin", "potion.prefix.debonair", "potion.prefix.cordial", "!0 & !1 & 2 & !3 & 2+6", "potion.prefix.bland", "potion.prefix.odorless", "+0-1-2+3&4-4+13", "potion.prefix.sparkling"};
      y = var2[45];
      M = var2[40];
      S = var2[56];
      B = var2[4];
      E = var2[23];
      U = var2[36];
      h = var2[17];
      s = var2[44];
      J = var2[10];
      w = var2[41];
      L = var2[9];
      u = var2[20];
      n = var2[14];
      a = -4020756049581023802L;
      c = null;
      potionRequirements = Maps.newHashMap();
      potionAmplifiers = Maps.newHashMap();
      DATAVALUE_COLORS = Maps.newHashMap();
      potionPrefixes = new String[]{var2[37], var2[15], var2[54], var2[5], var2[49], var2[29], var2[42], var2[50], var2[30], var2[16], var2[38], var2[11], var2[43], var2[24], var2[19], var2[51], var2[39], var2[27], var2[32], var2[6], var2[46], var2[8], var2[52], var2[57], var2[34], var2[25], var2[55], var2[35], var2[18], var2[12], var2[0], var2[47]};
      potionRequirements.put(Potion.regeneration.getId(), var2[2]);
      potionRequirements.put(Potion.moveSpeed.getId(), var2[1]);
      potionRequirements.put(Potion.fireResistance.getId(), var2[31]);
      potionRequirements.put(Potion.heal.getId(), var2[48]);
      potionRequirements.put(Potion.poison.getId(), var2[53]);
      potionRequirements.put(Potion.weakness.getId(), var2[28]);
      potionRequirements.put(Potion.harm.getId(), var2[21]);
      potionRequirements.put(Potion.moveSlowdown.getId(), var2[13]);
      potionRequirements.put(Potion.damageBoost.getId(), var2[33]);
      potionRequirements.put(Potion.nightVision.getId(), var2[7]);
      potionRequirements.put(Potion.invisibility.getId(), var2[3]);
      potionRequirements.put(Potion.waterBreathing.getId(), var2[22]);
      potionRequirements.put(Potion.jump.getId(), var2[26]);
      potionAmplifiers.put(Potion.moveSpeed.getId(), "5");
      potionAmplifiers.put(Potion.digSpeed.getId(), "5");
      potionAmplifiers.put(Potion.damageBoost.getId(), "5");
      potionAmplifiers.put(Potion.regeneration.getId(), "5");
      potionAmplifiers.put(Potion.harm.getId(), "5");
      potionAmplifiers.put(Potion.heal.getId(), "5");
      potionAmplifiers.put(Potion.resistance.getId(), "5");
      potionAmplifiers.put(Potion.poison.getId(), "5");
      potionAmplifiers.put(Potion.jump.getId(), "5");
   }
}
