package client.util;

import client.gui.component.SettingComparator;
import client.minecraft.CachedFloatArrayExpression;
import client.minecraft.CachedFloatExpression;
import client.minecraft.CustomShaderUniform;
import client.minecraft.FloatExpressionVariable;
import client.minecraft.ShaderExpressionException;
import client.minecraft.ShaderExpressionFloatArray;
import client.minecraft.ShaderExpressionSet;
import client.minecraft.ShaderExpressionValue;
import client.minecraft.ShaderMacros;
import client.minecraft.ShaderOption;
import client.minecraft.ShaderOptionConst;
import client.minecraft.ShaderOptionProfile;
import client.minecraft.ShaderOptionSwitch;
import client.minecraft.ShaderOptionValue;
import client.minecraft.ShaderOptionVariable;
import client.minecraft.ShaderProfile;
import client.minecraft.ShaderVariableMap;
import client.minecraft.Shaders;
import client.minecraft.ShadersLogger;
import client.minecraft.optifine.ShaderOptionMatcher;
import client.minecraft.optifine.TranslatedShaderOption;
import client.misc.FloatTriple;
import client.misc.ShaderUniformType;
import client.misc.ShaderValueType;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.CharArrayReader;
import java.io.CharArrayWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.src.Config;

public class ShaderPackParser {
   public static final Pattern PATTERN = Pattern.compile("^\\s*#version\\s+.*$");
   public static final Pattern PATTERN_2 = Pattern.compile("^\\s*#include\\s+\"([A-Za-z0-9_/\\.]+)\".*$");
   public static final Set validOptionNames = buildValidOptionNames();
   public static final Map compareFuncs = buildComparisonFuncMap();
   public static final Map blendFuncs = buildBlendFuncMap();

   public static ShaderOption[] computeShaderOptionArray(ShaderPackSource var0, String[] var1, List var2) {
      if (var0 == null) {
         return new ShaderOption[0];
      } else {
         HashMap var4 = new HashMap();
         loadShaderOptions(var0, "/shaders", var1, var4);

         for(int var6 : client.util.DecompilerRuntime.<Integer>asIterable(var2)) {
            String var7 = "/shaders/world" + var6;
            loadShaderOptions(var0, var7, var1, var4);
         }

         Collection var9 = var4.values();
         ShaderOption[] var10 = (ShaderOption[])var9.toArray(new ShaderOption[var9.size()]);
         SettingComparator var8 = new SettingComparator();
         Arrays.sort(var10, var8);
         return var10;
      }
   }

   public static void loadShaderOptions(ShaderPackSource var0, String var1, String[] var2, Map var3) {
      for(int var5 = 0; var5 < var2.length; ++var5) {
         String var6 = var2[var5];
         if (!var6.equals("")) {
            String var7 = var1 + "/" + var6 + ".vsh";
            String var8 = var1 + "/" + var6 + ".fsh";
            loadShaderOptions(var0, var7, var3);
            loadShaderOptions(var0, var8, var3);
         }
      }

   }

   public static void loadShaderOptions(ShaderPackSource var0, String var1, Map var2) {
      String[] var4 = computeTextArray(var0, var1);

      for(int var5 = 0; var5 < var4.length; ++var5) {
         String var6 = var4[var5];
         ShaderOption var7 = computeShaderOption(var6, var1);
         if (var7 != null && !var7.getText().startsWith(ShaderMacros.getText()) && (!var7.isSwitchOption() || isShaderOption(var7, var4))) {
            String var8 = var7.getText();
            ShaderOption var9 = (ShaderOption)var2.get(var8);
            if (var9 != null) {
               if (!Config.equals(var9.getText_4(), var7.getText_4())) {
                  Config.warn("Ambiguous shader option: " + var7.getText());
                  Config.warn(" - in " + Config.join(var9.getTextArray_2()) + ": " + var9.getText_4());
                  Config.warn(" - in " + Config.join(var7.getTextArray_2()) + ": " + var7.getText_4());
                  var9.setEnabled(false);
               }

               if (var9.getText_2() == null || var9.getText_2().length() <= 0) {
                  var9.setText_2(var7.getText_2());
               }

               var9.addPaths(var7.getTextArray_2());
            } else {
               var2.put(var8, var7);
            }
         }
      }

   }

   public static boolean isShaderOption(ShaderOption var0, String[] var1) {
      for(int var3 = 0; var3 < var1.length; ++var3) {
         String var4 = var1[var3];
         if (var0.matchesConditionLine(var4)) {
            return true;
         }
      }

      return false;
   }

   public static String[] computeTextArray(ShaderPackSource var0, String var1) {
      try {
         ArrayList var2 = new ArrayList();
         String var3 = readSourceWithIncludes(var1, var0, 0, var2, 0);
         if (var3 == null) {
            return new String[0];
         } else {
            ByteArrayInputStream var4 = new ByteArrayInputStream(var3.getBytes());
            String[] var5 = Config.readLines((InputStream)var4);
            return var5;
         }
      } catch (IOException var6) {
         String var10000 = var6.getClass().getName();
         Config.info(var10000 + ": " + var6.getMessage());
         return new String[0];
      }
   }

   public static ShaderOption computeShaderOption(String var0, String var1) {
      ShaderOption var2 = null;
      if (var2 == null) {
         var2 = ShaderOptionSwitch.computeShaderOption(var0, var1);
      }

      if (var2 == null) {
         var2 = ShaderOptionVariable.computeShaderOption(var0, var1);
      }

      if (var2 != null) {
         return var2;
      } else {
         if (var2 == null) {
            var2 = ShaderOptionBoolean.computeShaderOption(var0, var1);
         }

         if (var2 == null) {
            var2 = ShaderOptionConst.computeShaderOption(var0, var1);
         }

         return var2 != null && validOptionNames.contains(var2.getText()) ? var2 : null;
      }
   }

   public static Set buildValidOptionNames() {
      HashSet var0 = new HashSet();
      var0.add("shadowMapResolution");
      var0.add("shadowMapFov");
      var0.add("shadowDistance");
      var0.add("shadowDistanceRenderMul");
      var0.add("shadowIntervalSize");
      var0.add("generateShadowMipmap");
      var0.add("generateShadowColorMipmap");
      var0.add("shadowHardwareFiltering");
      var0.add("shadowHardwareFiltering0");
      var0.add("shadowHardwareFiltering1");
      var0.add("shadowtex0Mipmap");
      var0.add("shadowtexMipmap");
      var0.add("shadowtex1Mipmap");
      var0.add("shadowcolor0Mipmap");
      var0.add("shadowColor0Mipmap");
      var0.add("shadowcolor1Mipmap");
      var0.add("shadowColor1Mipmap");
      var0.add("shadowtex0Nearest");
      var0.add("shadowtexNearest");
      var0.add("shadow0MinMagNearest");
      var0.add("shadowtex1Nearest");
      var0.add("shadow1MinMagNearest");
      var0.add("shadowcolor0Nearest");
      var0.add("shadowColor0Nearest");
      var0.add("shadowColor0MinMagNearest");
      var0.add("shadowcolor1Nearest");
      var0.add("shadowColor1Nearest");
      var0.add("shadowColor1MinMagNearest");
      var0.add("wetnessHalflife");
      var0.add("drynessHalflife");
      var0.add("eyeBrightnessHalflife");
      var0.add("centerDepthHalflife");
      var0.add("sunPathRotation");
      var0.add("ambientOcclusionLevel");
      var0.add("superSamplingLevel");
      var0.add("noiseTextureResolution");
      return var0;
   }

   public static ShaderProfile[] computeShaderProfileArray(Properties var0, ShaderOption[] var1) {
      String var3 = "profile.";
      ArrayList var4 = new ArrayList();

      for(Object var6 : var0.keySet()) {
         String var7 = (String)var6;
         if (var7.startsWith(var3)) {
            String var8 = var7.substring(var3.length());
            var0.getProperty(var7);
            HashSet var9 = new HashSet();
            ShaderProfile var10 = computeShaderProfile(var8, var0, var9, var1);
            if (var10 != null) {
               var4.add(var10);
            }
         }
      }

      if (var4.size() <= 0) {
         return null;
      } else {
         ShaderProfile[] var11 = (ShaderProfile[])var4.toArray(new ShaderProfile[var4.size()]);
         return var11;
      }
   }

   public static Map parseProgramConditions(Properties var0, ShaderOption[] var1) {
      String var3 = "program.";
      Pattern var4 = Pattern.compile("program\\.([^.]+)\\.enabled");
      HashMap var5 = new HashMap();

      for(Object var7 : var0.keySet()) {
         String var8 = (String)var7;
         Matcher var9 = var4.matcher(var8);
         if (var9.matches()) {
            String var10 = var9.group(1);
            String var11 = var0.getProperty(var8).trim();
            BooleanExpression var12 = computeBooleanExpression(var11, var1);
            if (var12 == null) {
               ShadersLogger.error("Error parsing program condition: " + var8);
            } else {
               var5.put(var10, var12);
            }
         }
      }

      return var5;
   }

   public static BooleanExpression computeBooleanExpression(String var0, ShaderOption[] var1) {
      try {
         ShaderVariableMap var2 = new ShaderVariableMap(var1);
         ExpressionParser var3 = new ExpressionParser(var2);
         BooleanExpression var4 = var3.computeBooleanExpression(var0);
         return var4;
      } catch (ShaderExpressionException var5) {
         String var10000 = var5.getClass().getName();
         ShadersLogger.warn(var10000 + ": " + var5.getMessage());
         return null;
      }
   }

   public static Set parseSliders(Properties var0, ShaderOption[] var1) {
      HashSet var3 = new HashSet();
      String var4 = var0.getProperty("sliders");
      if (var4 == null) {
         return var3;
      } else {
         String[] var5 = Config.tokenize(var4, " ");

         for(int var6 = 0; var6 < var5.length; ++var6) {
            String var7 = var5[var6];
            ShaderOption var8 = ShaderOptionMatcher.computeShaderOption(var7, var1);
            if (var8 == null) {
               Config.warn("Invalid shader option: " + var7);
            } else {
               var3.add(var7);
            }
         }

         return var3;
      }
   }

   public static ShaderProfile computeShaderProfile(String var0, Properties var1, Set var2, ShaderOption[] var3) {
      String var5 = "profile.";
      String var6 = var5 + var0;
      if (var2.contains(var6)) {
         Config.warn("[Shaders] Profile already parsed: " + var0);
         return null;
      } else {
         var2.add(var0);
         ShaderProfile var7 = new ShaderProfile(var0);
         String var8 = var1.getProperty(var6);
         String[] var9 = Config.tokenize(var8, " ");

         for(int var10 = 0; var10 < var9.length; ++var10) {
            String var11 = var9[var10];
            if (var11.startsWith(var5)) {
               String var12 = var11.substring(var5.length());
               ShaderProfile var13 = computeShaderProfile(var12, var1, var2, var3);
               if (var7 != null) {
                  var7.processShaderProfile(var13);
                  var7.processCollection(var13.getCollection());
               }
            } else {
               String[] var17 = Config.tokenize(var11, ":=");
               if (var17.length == 1) {
                  String var18 = var17[0];
                  boolean var14 = true;
                  if (var18.startsWith("!")) {
                     var14 = false;
                     var18 = var18.substring(1);
                  }

                  String var15 = "program.";
                  if (var18.startsWith(var15)) {
                     String var16 = var18.substring(var15.length());
                     if (!Shaders.isProgramPath(var16)) {
                        Config.warn("Invalid program: " + var16 + " in profile: " + var7.getText());
                     } else if (var14) {
                        var7.enableProgram(var16);
                     } else {
                        var7.disableProgram(var16);
                     }
                  } else {
                     ShaderOption var22 = ShaderOptionMatcher.computeShaderOption(var18, var3);
                     if (!(var22 instanceof ShaderOptionSwitch)) {
                        Config.warn("[Shaders] Invalid option: " + var18);
                     } else {
                        var7.setOptionValue(var18, String.valueOf(var14));
                        var22.setVisible(true);
                     }
                  }
               } else if (var17.length != 2) {
                  Config.warn("[Shaders] Invalid option value: " + var11);
               } else {
                  String var19 = var17[0];
                  String var20 = var17[1];
                  ShaderOption var21 = ShaderOptionMatcher.computeShaderOption(var19, var3);
                  if (var21 == null) {
                     Config.warn("[Shaders] Invalid option: " + var11);
                  } else if (!var21.isValidValue(var20)) {
                     Config.warn("[Shaders] Invalid value: " + var11);
                  } else {
                     var21.setVisible(true);
                     var7.setOptionValue(var19, var20);
                  }
               }
            }
         }

         return var7;
      }
   }

   public static Map parseScreens(Properties var0, ShaderProfile[] var1, ShaderOption[] var2) {
      HashMap var3 = new HashMap();
      parseScreen("screen", var0, var3, var1, var2);
      return var3.isEmpty() ? null : var3;
   }

   public static boolean parseScreen(String var0, Properties var1, Map var2, ShaderProfile[] var3, ShaderOption[] var4) {
      String var6 = var1.getProperty(var0);
      if (var6 == null) {
         return false;
      } else {
         ArrayList var7 = new ArrayList();
         HashSet var8 = new HashSet();
         String[] var9 = Config.tokenize(var6, " ");

         for(int var10 = 0; var10 < var9.length; ++var10) {
            String var11 = var9[var10];
            if (var11.equals("<empty>")) {
               var7.add((ShaderOption)null);
            } else if (var8.contains(var11)) {
               Config.warn("[Shaders] Duplicate option: " + var11 + ", key: " + var0);
            } else {
               var8.add(var11);
               if (var11.equals("<profile>")) {
                  if (var3 == null) {
                     Config.warn("[Shaders] Option profile can not be used, no profiles defined: " + var11 + ", key: " + var0);
                  } else {
                     ShaderOptionProfile var12 = new ShaderOptionProfile(var3, var4);
                     var7.add(var12);
                  }
               } else if (var11.equals("*")) {
                  ShaderOptionValue var16 = new ShaderOptionValue("<rest>");
                  var7.add(var16);
               } else if (var11.startsWith("[") && var11.endsWith("]")) {
                  String var18 = StringPathUtils.stripPrefixAndSuffix(var11, "[", "]");
                  if (!var18.matches("^[a-zA-Z0-9_]+$")) {
                     Config.warn("[Shaders] Invalid screen: " + var11 + ", key: " + var0);
                  } else if (!parseScreen("screen." + var18, var1, var2, var3, var4)) {
                     Config.warn("[Shaders] Invalid screen: " + var11 + ", key: " + var0);
                  } else {
                     TranslatedShaderOption var13 = new TranslatedShaderOption(var18);
                     var7.add(var13);
                  }
               } else {
                  ShaderOption var17 = ShaderOptionMatcher.computeShaderOption(var11, var4);
                  if (var17 == null) {
                     Config.warn("[Shaders] Invalid option: " + var11 + ", key: " + var0);
                     var7.add((ShaderOption)null);
                  } else {
                     var17.setVisible(true);
                     var7.add(var17);
                  }
               }
            }
         }

         ShaderOption[] var14 = (ShaderOption[])var7.toArray(new ShaderOption[var7.size()]);
         String var15 = var1.getProperty(var0 + ".columns");
         int var19 = Config.parseInt(var15, 2);
         ShaderPackProfile var20 = new ShaderPackProfile(var0, var14, var19);
         var2.put(var0, var20);
         return true;
      }
   }

   public static BufferedReader computeBufferedReader(BufferedReader var0, String var1, ShaderPackSource var2, int var3, List var4, int var5) throws IOException {
      String var7 = "/";
      int var8 = var1.lastIndexOf("/");
      if (var8 >= 0) {
         var7 = var1.substring(0, var8);
      }

      CharArrayWriter var9 = new CharArrayWriter();
      int var10 = -1;
      LinkedHashSet var11 = new LinkedHashSet();
      int var12 = 1;

      while(true) {
         String var13 = var0.readLine();
         if (var13 == null) {
            char[] var22 = var9.toCharArray();
            if (var10 >= 0 && var11.size() > 0) {
               StringBuilder var25 = new StringBuilder();

               for(ShaderMacro var33 : client.util.DecompilerRuntime.<ShaderMacro>asIterable(var11)) {
                  var25.append("#define ");
                  var25.append(var33.getText());
                  var25.append(" ");
                  var25.append(var33.getText_2());
                  var25.append("\n");
               }

               String var30 = var25.toString();
               StringBuilder var34 = new StringBuilder(new String(var22));
               var34.insert(var10, var30);
               String var35 = var34.toString();
               var22 = var35.toCharArray();
            }

            CharArrayReader var26 = new CharArrayReader(var22);
            return new BufferedReader(var26);
         }

         if (var10 < 0) {
            Matcher var14 = PATTERN.matcher(var13);
            if (var14.matches()) {
               String var10000 = ShaderMacros.getSystemMacros();
               String var15 = var10000 + ShaderMacros.getConfigMacros();
               String var16 = var13 + "\n" + var15;
               String var17 = "#line " + (var12 + 1) + " " + var3;
               var13 = var16 + var17;
               var10 = var9.size() + var16.length();
            }
         }

         Matcher var21 = PATTERN_2.matcher(var13);
         if (var21.matches()) {
            String var23 = var21.group(1);
            boolean var27 = var23.startsWith("/");
            String var31 = var27 ? "/shaders" + var23 : var7 + "/" + var23;
            if (!var4.contains(var31)) {
               var4.add(var31);
            }

            int var18 = var4.indexOf(var31) + 1;
            var13 = readSourceWithIncludes(var31, var2, var18, var4, var5);
            if (var13 == null) {
               throw new IOException("Included file not found: " + var1);
            }

            if (var13.endsWith("\n")) {
               var13 = var13.substring(0, var13.length() - 1);
            }

            String var19 = "#line 1 " + var18 + "\n";
            if (var13.startsWith("#version ")) {
               var19 = "";
            }

            var13 = var19 + var13 + "\n#line " + (var12 + 1) + " " + var3;
         }

         if (var10 >= 0 && var13.contains(ShaderMacros.getText())) {
            ShaderMacro[] var24 = computeShaderMacroArray(var13, ShaderMacros.getShaderMacroArray());

            for(int var28 = 0; var28 < var24.length; ++var28) {
               ShaderMacro var32 = var24[var28];
               var11.add(var32);
            }
         }

         var9.write(var13);
         var9.write("\n");
         ++var12;
      }
   }

   public static ShaderMacro[] computeShaderMacroArray(String var0, ShaderMacro[] var1) {
      ArrayList var3 = new ArrayList();

      for(int var4 = 0; var4 < var1.length; ++var4) {
         ShaderMacro var5 = var1[var4];
         if (var0.contains(var5.getText())) {
            var3.add(var5);
         }
      }

      ShaderMacro[] var6 = (ShaderMacro[])var3.toArray(new ShaderMacro[var3.size()]);
      return var6;
   }

   public static String readSourceWithIncludes(String var0, ShaderPackSource var1, int var2, List var3, int var4) throws IOException {
      if (var4 >= 10) {
         throw new IOException("#include depth exceeded: " + var4 + ", file: " + var0);
      } else {
         ++var4;
         InputStream var5 = var1.computeInputStream(var0);
         if (var5 == null) {
            return null;
         } else {
            InputStreamReader var6 = new InputStreamReader(var5, "ASCII");
            BufferedReader var7 = new BufferedReader(var6);
            var7 = computeBufferedReader(var7, var0, var1, var2, var3, var4);
            CharArrayWriter var8 = new CharArrayWriter();

            while(true) {
               String var9 = var7.readLine();
               if (var9 == null) {
                  return var8.toString();
               }

               var8.write(var9);
               var8.write("\n");
            }
         }
      }
   }

   public static ShaderExpressionSet getShaderExpressionSetForProperties(Properties var0) {
      String var2 = "uniform";
      String var3 = "variable";
      String var4 = var2 + ".";
      String var5 = var3 + ".";
      HashMap var6 = new HashMap();
      ArrayList var7 = new ArrayList();

      for(Object var9 : var0.keySet()) {
         String var10 = (String)var9;
         String[] var11 = Config.tokenize(var10, ".");
         if (var11.length == 3) {
            String var12 = var11[0];
            String var13 = var11[1];
            String var14 = var11[2];
            String var15 = var0.getProperty(var10).trim();
            if (var6.containsKey(var14)) {
               ShadersLogger.warn("Expression already defined: " + var14);
            } else if (var12.equals(var2) || var12.equals(var3)) {
               ShadersLogger.info("Custom " + var12 + ": " + var14);
               CustomShaderUniform var16 = computeCustomShaderUniform(var12, var14, var13, var15, var6);
               if (var16 != null) {
                  var6.put(var14, var16.getShaderExpressionValue());
                  if (!var12.equals(var3)) {
                     var7.add(var16);
                  }
               }
            }
         }
      }

      if (var7.size() <= 0) {
         return null;
      } else {
         CustomShaderUniform[] var17 = (CustomShaderUniform[])var7.toArray(new CustomShaderUniform[var7.size()]);
         ShaderExpressionSet var18 = new ShaderExpressionSet(var17, var6);
         return var18;
      }
   }

   public static CustomShaderUniform computeCustomShaderUniform(String var0, String var1, String var2, String var3, Map var4) {
      try {
         ShaderUniformType var5 = ShaderUniformType.computeShaderUniformType(var2);
         if (var5 == null) {
            ShadersLogger.warn("Unknown " + var0 + " type: " + String.valueOf(var5));
            return null;
         } else {
            client.minecraft.ExpressionResolver var6 = new client.minecraft.ExpressionResolver(var4);
            ExpressionParser var7 = new ExpressionParser(var6);
            ShaderExpressionValue var8 = var7.computeShaderExpressionValue(var3);
            ShaderValueType var9 = var8.getShaderValueType();
            if (!var5.isShaderValueType(var9)) {
               String var10001 = String.valueOf(var9);
               String var12 = String.valueOf(var5);
               String var14 = var10001;
               ShadersLogger.warn("Expression type does not match " + var0 + " type, expression: " + var14 + ", " + var0 + ": " + var12 + " " + var1);
               return null;
            } else {
               var8 = computeShaderExpressionValue(var8);
               CustomShaderUniform var10 = new CustomShaderUniform(var1, var5, var8);
               return var10;
            }
         }
      } catch (ShaderExpressionException var16) {
         String var10000 = var16.getClass().getName();
         ShadersLogger.warn(var10000 + ": " + var16.getMessage());
         return null;
      }
   }

   public static ShaderExpressionValue computeShaderExpressionValue(ShaderExpressionValue var0) {
      return (ShaderExpressionValue)(var0 instanceof FloatExpressionVariable ? new CachedFloatExpression((FloatExpressionVariable)var0) : (var0 instanceof ShaderExpressionFloatArray ? new CachedFloatArrayExpression((ShaderExpressionFloatArray)var0) : var0));
   }

   public static void processProperties(Properties var0) {
      for(Object var3 : var0.keySet()) {
         String var4 = (String)var3;
         String[] var5 = Config.tokenize(var4, ".");
         if (var5.length == 2) {
            String var6 = var5[0];
            String var7 = var5[1];
            if (var6.equals("alphaTest")) {
               client.minecraft.ShaderProgram var8 = Shaders.computeShaderProgram(var7);
               if (var8 == null) {
                  ShadersLogger.error("Invalid program name: " + var7);
               } else {
                  String var9 = var0.getProperty(var4).trim();
                  AlphaTestState var10 = computeAlphaTestState(var9);
                  if (var10 != null) {
                     var8.setAlphaTestState(var10);
                  }
               }
            }
         }
      }

   }

   public static AlphaTestState computeAlphaTestState(String var0) {
      String[] var2 = Config.tokenize(var0, " ");
      if (var2.length == 1) {
         String var3 = var2[0];
         if (var3.equals("off") || var3.equals("false")) {
            return new AlphaTestState(false);
         }
      } else if (var2.length == 2) {
         String var7 = var2[0];
         String var4 = var2[1];
         Integer var5 = (Integer)compareFuncs.get(var7);
         float var6 = Config.parseFloat(var4, -1.0F);
         if (var5 != null && var6 >= 0.0F) {
            return new AlphaTestState(true, var5, var6);
         }
      }

      ShadersLogger.error("Invalid alpha test: " + var0);
      return null;
   }

   public static void processProperties_2(Properties var0) {
      for(Object var3 : var0.keySet()) {
         String var4 = (String)var3;
         String[] var5 = Config.tokenize(var4, ".");
         if (var5.length == 2) {
            String var6 = var5[0];
            String var7 = var5[1];
            if (var6.equals("blend")) {
               client.minecraft.ShaderProgram var8 = Shaders.computeShaderProgram(var7);
               if (var8 == null) {
                  ShadersLogger.error("Invalid program name: " + var7);
               } else {
                  String var9 = var0.getProperty(var4).trim();
                  BlendState var10 = computeBlendState(var9);
                  if (var10 != null) {
                     var8.setBlendState(var10);
                  }
               }
            }
         }
      }

   }

   public static BlendState computeBlendState(String var0) {
      String[] var2 = Config.tokenize(var0, " ");
      if (var2.length == 1) {
         String var3 = var2[0];
         if (var3.equals("off") || var3.equals("false")) {
            return new BlendState(false);
         }
      } else if (var2.length == 2 || var2.length == 4) {
         String var11 = var2[0];
         String var4 = var2[1];
         String var5 = var11;
         String var6 = var4;
         if (var2.length == 4) {
            var5 = var2[2];
            var6 = var2[3];
         }

         Integer var7 = (Integer)blendFuncs.get(var11);
         Integer var8 = (Integer)blendFuncs.get(var4);
         Integer var9 = (Integer)blendFuncs.get(var5);
         Integer var10 = (Integer)blendFuncs.get(var6);
         if (var7 != null && var8 != null && var9 != null && var10 != null) {
            return new BlendState(true, var7, var8, var9, var10);
         }
      }

      ShadersLogger.error("Invalid blend mode: " + var0);
      return null;
   }

   public static void processProperties_3(Properties var0) {
      for(Object var3 : var0.keySet()) {
         String var4 = (String)var3;
         String[] var5 = Config.tokenize(var4, ".");
         if (var5.length == 2) {
            String var6 = var5[0];
            String var7 = var5[1];
            if (var6.equals("scale")) {
               client.minecraft.ShaderProgram var8 = Shaders.computeShaderProgram(var7);
               if (var8 == null) {
                  ShadersLogger.error("Invalid program name: " + var7);
               } else {
                  String var9 = var0.getProperty(var4).trim();
                  FloatTriple var10 = computeFloatTriple(var9);
                  if (var10 != null) {
                     var8.setFloatTriple(var10);
                  }
               }
            }
         }
      }

   }

   public static FloatTriple computeFloatTriple(String var0) {
      String[] var1 = Config.tokenize(var0, " ");
      float var2 = Config.parseFloat(var1[0], -1.0F);
      float var3 = 0.0F;
      float var4 = 0.0F;
      if (var1.length > 1) {
         if (var1.length != 3) {
            ShadersLogger.error("Invalid render scale: " + var0);
            return null;
         }

         var3 = Config.parseFloat(var1[1], -1.0F);
         var4 = Config.parseFloat(var1[2], -1.0F);
      }

      if (Config.isInRange(var2, 0.0F, 1.0F) && Config.isInRange(var3, 0.0F, 1.0F) && Config.isInRange(var4, 0.0F, 1.0F)) {
         return new FloatTriple(var2, var3, var4);
      } else {
         ShadersLogger.error("Invalid render scale: " + var0);
         return null;
      }
   }

   public static void processProperties_4(Properties var0) {
      for(Object var3 : var0.keySet()) {
         String var4 = (String)var3;
         String[] var5 = Config.tokenize(var4, ".");
         if (var5.length == 3) {
            String var6 = var5[0];
            String var7 = var5[1];
            String var8 = var5[2];
            if (var6.equals("flip")) {
               client.minecraft.ShaderProgram var9 = Shaders.computeShaderProgram(var7);
               if (var9 == null) {
                  ShadersLogger.error("Invalid program name: " + var7);
               } else {
                  Boolean[] var10 = var9.getBoolValArray();
                  int var11 = Shaders.getBufferIndexFromString(var8);
                  if (var11 >= 0 && var11 < var10.length) {
                     String var12 = var0.getProperty(var4).trim();
                     Boolean var13 = Config.parseBoolean(var12, (Boolean)null);
                     if (var13 == null) {
                        ShadersLogger.error("Invalid boolean value: " + var12);
                     } else {
                        var10[var11] = var13;
                     }
                  } else {
                     ShadersLogger.error("Invalid buffer name: " + var8);
                  }
               }
            }
         }
      }

   }

   public static Map buildComparisonFuncMap() {
      HashMap var0 = new HashMap();
      var0.put("NEVER", new Integer(512));
      var0.put("LESS", new Integer(513));
      var0.put("EQUAL", new Integer(514));
      var0.put("LEQUAL", new Integer(515));
      var0.put("GREATER", new Integer(516));
      var0.put("NOTEQUAL", new Integer(517));
      var0.put("GEQUAL", new Integer(518));
      var0.put("ALWAYS", new Integer(519));
      return Collections.unmodifiableMap(var0);
   }

   public static Map buildBlendFuncMap() {
      HashMap var0 = new HashMap();
      var0.put("ZERO", new Integer(0));
      var0.put("ONE", new Integer(1));
      var0.put("SRC_COLOR", new Integer(768));
      var0.put("ONE_MINUS_SRC_COLOR", new Integer(769));
      var0.put("DST_COLOR", new Integer(774));
      var0.put("ONE_MINUS_DST_COLOR", new Integer(775));
      var0.put("SRC_ALPHA", new Integer(770));
      var0.put("ONE_MINUS_SRC_ALPHA", new Integer(771));
      var0.put("DST_ALPHA", new Integer(772));
      var0.put("ONE_MINUS_DST_ALPHA", new Integer(773));
      var0.put("CONSTANT_COLOR", new Integer(32769));
      var0.put("ONE_MINUS_CONSTANT_COLOR", new Integer(32770));
      var0.put("CONSTANT_ALPHA", new Integer(32771));
      var0.put("ONE_MINUS_CONSTANT_ALPHA", new Integer(32772));
      var0.put("SRC_ALPHA_SATURATE", new Integer(776));
      return Collections.unmodifiableMap(var0);
   }
}
