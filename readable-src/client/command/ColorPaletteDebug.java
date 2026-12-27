package client.command;

import client.util.ChatUtil;
import client.util.ColorPalette;
import client.util.ColorRGBA;
import exhibition.util.FileUtils;
import java.io.File;
import java.util.ArrayList;

public class ColorPaletteDebug extends Command {
   public static final File file = FileUtils.computeFile("Colors");

   public static void savePalette() {
      ArrayList var1 = new ArrayList();
      var1.add(String.format("%s:%s:%s:%s:%s", "friendlyVisible", ColorPalette.colorRGBA_3.getRed(), ColorPalette.colorRGBA_3.getGreen(), ColorPalette.colorRGBA_3.getBlue(), ColorPalette.colorRGBA_3.getAlpha()));
      var1.add(String.format("%s:%s:%s:%s:%s", "friendlyInvisible", ColorPalette.colorRGBA_4.getRed(), ColorPalette.colorRGBA_4.getGreen(), ColorPalette.colorRGBA_4.getBlue(), ColorPalette.colorRGBA_4.getAlpha()));
      var1.add(String.format("%s:%s:%s:%s:%s", "enemyVisible", ColorPalette.colorRGBA_5.getRed(), ColorPalette.colorRGBA_5.getGreen(), ColorPalette.colorRGBA_5.getBlue(), ColorPalette.colorRGBA_5.getAlpha()));
      var1.add(String.format("%s:%s:%s:%s:%s", "enemyInvisible", ColorPalette.colorRGBA_6.getRed(), ColorPalette.colorRGBA_6.getGreen(), ColorPalette.colorRGBA_6.getBlue(), ColorPalette.colorRGBA_6.getAlpha()));
      var1.add(String.format("%s:%s:%s:%s:%s", "friendlyTeam", ColorPalette.colorRGBA.getRed(), ColorPalette.colorRGBA.getGreen(), ColorPalette.colorRGBA.getBlue(), ColorPalette.colorRGBA.getAlpha()));
      var1.add(String.format("%s:%s:%s:%s:%s", "enemyTeam", ColorPalette.colorRGBA_2.getRed(), ColorPalette.colorRGBA_2.getGreen(), ColorPalette.colorRGBA_2.getBlue(), ColorPalette.colorRGBA_2.getAlpha()));
      var1.add(String.format("%s:%s:%s:%s:%s", "hudColor", ColorPalette.colorRGBA_7.getRed(), ColorPalette.colorRGBA_7.getGreen(), ColorPalette.colorRGBA_7.getBlue(), ColorPalette.colorRGBA_7.getAlpha()));
      var1.add(String.format("%s:%s:%s:%s:%s", "hudColor2", ColorPalette.colorRGBA_8.getRed(), ColorPalette.colorRGBA_8.getGreen(), ColorPalette.colorRGBA_8.getBlue(), ColorPalette.colorRGBA_8.getAlpha()));
      var1.add(String.format("%s:%s:%s:%s:%s", "xhair", ColorPalette.colorRGBA_9.getRed(), ColorPalette.colorRGBA_9.getGreen(), ColorPalette.colorRGBA_9.getBlue(), ColorPalette.colorRGBA_9.getAlpha()));
      ColorRGBA var2 = ColorPalette.colorRGBA_10;
      var1.add(String.format("%s:%s:%s:%s:%s", "chamsVis", var2.getRed(), var2.getGreen(), var2.getBlue(), var2.getAlpha()));
      var2 = ColorPalette.colorRGBA_11;
      var1.add(String.format("%s:%s:%s:%s:%s", "chamsInvis", var2.getRed(), var2.getGreen(), var2.getBlue(), var2.getAlpha()));
      var1.add(String.format("%s:%s:%s:%s:%s", "chestESP", (var2 = ColorPalette.colorRGBA_13).getRed(), var2.getGreen(), var2.getBlue(), var2.getAlpha()));
      var1.add(String.format("%s:%s:%s:%s:%s", "targetStrafe", (var2 = ColorPalette.colorRGBA_12).getRed(), var2.getGreen(), var2.getBlue(), var2.getAlpha()));
      var1.add(String.format("%s:%s:%s:%s:%s", "targetESP", (var2 = ColorPalette.colorRGBA_14).getRed(), var2.getGreen(), var2.getBlue(), var2.getAlpha()));
      FileUtils.processFile(file, var1, true);
   }

   public static void loadPalette() {
      try {
         for(String var3 : client.util.DecompilerRuntime.<String>asIterable(FileUtils.getListForFile(file))) {
            String[] var4 = var3.split(":");
            String var5 = var4[0];
            int var6 = Integer.parseInt(var4[1]);
            int var7 = Integer.parseInt(var4[2]);
            int var8 = Integer.parseInt(var4[3]);
            int var9 = Integer.parseInt(var4[4]);
            switch (var5) {
               case "friendlyVisible":
                  ColorPalette.colorRGBA_3.set(var6, var7, var8, var9);
                  break;
               case "friendlyInvisible":
                  ColorPalette.colorRGBA_4.set(var6, var7, var8, var9);
                  break;
               case "enemyVisible":
                  ColorPalette.colorRGBA_5.set(var6, var7, var8, var9);
                  break;
               case "enemyInvisible":
                  ColorPalette.colorRGBA_6.set(var6, var7, var8, var9);
                  break;
               case "friendlyTeam":
                  ColorPalette.colorRGBA.set(var6, var7, var8, var9);
                  break;
               case "enemyTeam":
                  ColorPalette.colorRGBA_2.set(var6, var7, var8, var9);
                  break;
               case "hudColor":
                  ColorPalette.colorRGBA_7.set(var6, var7, var8, var9);
                  break;
               case "hudColor2":
                  ColorPalette.colorRGBA_8.set(var6, var7, var8, var9);
                  break;
               case "xhair":
                  ColorPalette.colorRGBA_9.set(var6, var7, var8, var9);
                  break;
               case "chamsVis":
                  ColorPalette.colorRGBA_10.set(var6, var7, var8, var9);
                  break;
               case "chamsInvis":
                  ColorPalette.colorRGBA_11.set(var6, var7, var8, var9);
                  break;
               case "chestESP":
                  ColorPalette.colorRGBA_13.set(var6, var7, var8, var9);
                  break;
               case "targetStrafe":
                  ColorPalette.colorRGBA_12.set(var6, var7, var8, var9);
                  break;
               case "targetESP":
                  ColorPalette.colorRGBA_14.set(var6, var7, var8, var9);
            }
         }
      } catch (Exception var12) {
         var12.printStackTrace();
      }

   }

   public ColorPaletteDebug(String[] var1, String var2) {
      super(var1, var2);
      loadPalette();
   }

   public void execute(String[] var1) {
      if (var1 == null) {
         this.showUsage();
      } else if (var1.length < 2) {
         this.showUsage();
      } else {
         String[] var3 = var1[1].split(":");
         if (var3.length < 4) {
            this.showUsage();
         } else {
            int var4 = Integer.parseInt(var3[0]);
            int var5 = Integer.parseInt(var3[1]);
            int var6 = Integer.parseInt(var3[2]);
            int var7 = Integer.parseInt(var3[3]);
            switch (var1[0]) {
               case "fv":
                  ColorPalette.colorRGBA_3.set(var4, var5, var6, var7);
                  break;
               case "fi":
                  ColorPalette.colorRGBA_4.set(var4, var5, var6, var7);
                  break;
               case "ev":
                  ColorPalette.colorRGBA_5.set(var4, var5, var6, var7);
                  break;
               case "ei":
                  ColorPalette.colorRGBA_6.set(var4, var5, var6, var7);
                  break;
               case "et":
                  ColorPalette.colorRGBA_2.set(var4, var5, var6, var7);
                  break;
               case "ft":
                  ColorPalette.colorRGBA.set(var4, var5, var6, var7);
                  break;
               case "hc":
                  ColorPalette.colorRGBA_7.set(var4, var5, var6, var7);
                  break;
               case "ce":
                  ColorPalette.colorRGBA_13.set(var4, var5, var6, var7);
                  break;
               default:
                  this.showUsage();
                  return;
            }

            ChatUtil.sendClientMessage("§4[§cE§4]§7 Color set: §c" + var4 + "  §a" + var5 + "  §b" + var6 + "  §f" + var7);
            savePalette();
         }
      }
   }

   public String getHow() {
      return "object <fv | ev | fi | ei | hd | et | ft> color <r:g:b:a>";
   }
}
