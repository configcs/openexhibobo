package client.minecraft.optifine;

import client.minecraft.FloatExpressionVariable;
import client.minecraft.ShaderExpressionException;
import client.minecraft.ShaderExpressionValue;
import client.minecraft.ShaderMacroResolver;
import client.misc.ShaderValueType;
import client.util.BooleanExpression;
import client.util.ExpressionParser;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.src.Config;

public class ShaderPreprocessor {
   public boolean isEnabled = true;
   public Deque deque = new ArrayDeque();
   public Deque deque_2 = new ArrayDeque();
   public Map macros = new HashMap();
   public static final Pattern PATTERN = Pattern.compile("\\s*#\\s*(\\w+)\\s*(.*)");
   public static final Pattern PATTERN_2 = Pattern.compile("defined\\s+(\\w+)");
   public static final Pattern PATTERN_3 = Pattern.compile("defined\\s*\\(\\s*(\\w+)\\s*\\)");
   public static final Pattern PATTERN_4 = Pattern.compile("(\\w+)");
   public static final String DEFINE = "define";
   public static final String UNDEF = "undef";
   public static final String IFDEF = "ifdef";
   public static final String IFNDEF = "ifndef";
   public static final String IF = "if";
   public static final String ELSE = "else";
   public static final String ELIF = "elif";
   public static final String ENDIF = "endif";
   public static final List directives = Arrays.asList("define", "undef", "ifdef", "ifndef", "if", "else", "elif", "endif");

   public boolean processLine(String var1) {
      Matcher var2 = PATTERN.matcher(var1);
      if (!var2.matches()) {
         return this.isEnabled;
      } else {
         String var3 = var2.group(1);
         String var4 = var2.group(2);
         int var5 = var4.indexOf("//");
         if (var5 >= 0) {
            var4 = var4.substring(0, var5);
         }

         boolean var6 = this.isEnabled;
         this.processDirective(var3, var4);
         this.isEnabled = !this.deque.contains(Boolean.FALSE);
         return this.isEnabled || var6;
      }
   }

   public static boolean isDirective(String var0) {
      Matcher var1 = PATTERN.matcher(var0);
      if (!var1.matches()) {
         return false;
      } else {
         String var2 = var1.group(1);
         return directives.contains(var2);
      }
   }

   public void processDirective(String var1, String var2) {
      StringTokenizer var4 = new StringTokenizer(var2, " \t");
      String var5 = var4.hasMoreTokens() ? var4.nextToken() : "";
      String var6 = var4.hasMoreTokens() ? var4.nextToken("").trim() : "";
      if (var1.equals("define")) {
         this.macros.put(var5, var6);
      } else if (var1.equals("undef")) {
         this.macros.remove(var5);
      } else if (var1.equals("ifdef")) {
         boolean var7 = this.macros.containsKey(var5);
         this.deque.add(var7);
         this.deque_2.add(var7);
      } else if (var1.equals("ifndef")) {
         boolean var10 = !this.macros.containsKey(var5);
         this.deque.add(var10);
         this.deque_2.add(var10);
      } else if (var1.equals("if")) {
         boolean var11 = this.evaluateExpression(var2);
         this.deque.add(var11);
         this.deque_2.add(var11);
      } else if (!this.deque.isEmpty()) {
         if (var1.equals("elif")) {
            boolean var12 = (Boolean)this.deque.removeLast();
            boolean var8 = (Boolean)this.deque_2.removeLast();
            if (var8) {
               this.deque.add(false);
               this.deque_2.add(var8);
            } else {
               boolean var9 = this.evaluateExpression(var2);
               this.deque.add(var9);
               this.deque_2.add(var9);
            }
         } else if (var1.equals("else")) {
            boolean var13 = (Boolean)this.deque.removeLast();
            boolean var14 = (Boolean)this.deque_2.removeLast();
            boolean var15 = !var14;
            this.deque.add(var15);
            this.deque_2.add(true);
         } else if (var1.equals("endif")) {
            this.deque.removeLast();
            this.deque_2.removeLast();
         }
      }

   }

   public boolean evaluateExpression(String var1) {
      Matcher var3 = PATTERN_2.matcher(var1);
      var1 = var3.replaceAll("defined_$1");
      Matcher var4 = PATTERN_3.matcher(var1);
      var1 = var4.replaceAll("defined_$1");
      boolean var5 = false;
      int var6 = 0;

      do {
         var5 = false;
         Matcher var7 = PATTERN_4.matcher(var1);

         while(var7.find()) {
            String var8 = var7.group();
            if (var8.length() > 0) {
               char var9 = var8.charAt(0);
               if ((Character.isLetter(var9) || var9 == '_') && this.macros.containsKey(var8)) {
                  String var10 = (String)this.macros.get(var8);
                  if (var10 == null) {
                     var10 = "1";
                  }

                  int var11 = var7.start();
                  int var12 = var7.end();
                  var1 = var1.substring(0, var11) + " " + var10 + " " + var1.substring(var12);
                  var5 = true;
                  ++var6;
                  break;
               }
            }
         }
      } while(var5 && var6 < 100);

      if (var6 >= 100) {
         Config.warn("Too many iterations: " + var6 + ", when resolving: " + var1);
         return true;
      } else {
         try {
            ShaderMacroResolver var17 = new ShaderMacroResolver(this.macros);
            ExpressionParser var18 = new ExpressionParser(var17);
            ShaderExpressionValue var19 = var18.computeShaderExpressionValue(var1);
            if (var19.getShaderValueType() == ShaderValueType.BOOL) {
               BooleanExpression var21 = (BooleanExpression)var19;
               boolean var23 = var21.evaluate();
               return var23;
            } else if (var19.getShaderValueType() == ShaderValueType.FLOAT) {
               FloatExpressionVariable var20 = (FloatExpressionVariable)var19;
               float var22 = var20.getAmount();
               boolean var24 = var22 != 0.0F;
               return var24;
            } else {
               throw new ShaderExpressionException("Not a boolean or float expression: " + String.valueOf(var19.getShaderValueType()));
            }
         } catch (ShaderExpressionException var13) {
            Config.warn("Invalid macro expression: " + var1);
            Config.warn("Error: " + var13.getMessage());
            return false;
         }
      }
   }
}
