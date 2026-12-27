package client.minecraft;

import java.util.Properties;
import net.minecraft.util.ResourceLocation;

public class CustomPanoramaProperties {
   public final String basePath;
   public final ResourceLocation[] resourceArray;
   public int weight = 1;
   public int blur1 = 64;
   public int blur2 = 3;
   public int blur3 = 3;
   public int overlay1Top = -2130706433;
   public int overlay1Bottom = 16777215;
   public int overlay2Top = 0;
   public int overlay2Bottom = Integer.MIN_VALUE;

   public CustomPanoramaProperties(String var1, Properties var2) {
      ConnectedParser var4 = new ConnectedParser("CustomPanorama");
      this.basePath = var1;
      this.resourceArray = new ResourceLocation[6];
      int var5 = 0;
      if (var5 < this.resourceArray.length) {
         this.resourceArray[var5] = new ResourceLocation(var1 + "/panorama_" + var5 + ".png");
         ++var5;
      }

      this.weight = var4.parseInt(var2.getProperty("weight"), 1);
      this.blur1 = var4.parseInt(var2.getProperty("blur1"), 64);
      this.blur2 = var4.parseInt(var2.getProperty("blur2"), 3);
      this.blur3 = var4.parseInt(var2.getProperty("blur3"), 3);
      this.overlay1Top = ConnectedParser.parseHexLong(var2.getProperty("overlay1.top"), -2130706433);
      this.overlay1Bottom = ConnectedParser.parseHexLong(var2.getProperty("overlay1.bottom"), 16777215);
      this.overlay2Top = ConnectedParser.parseHexLong(var2.getProperty("overlay2.top"), 0);
      this.overlay2Bottom = ConnectedParser.parseHexLong(var2.getProperty("overlay2.bottom"), Integer.MIN_VALUE);
   }

   public ResourceLocation[] getResourceArray() {
      return this.resourceArray;
   }

   public int getWeight() {
      return this.weight;
   }

   public int getBlur1() {
      return this.blur1;
   }

   public int getBlur2() {
      return this.blur2;
   }

   public int getBlur3() {
      return this.blur3;
   }

   public int getOverlay1Top() {
      return this.overlay1Top;
   }

   public int getOverlay1Bottom() {
      return this.overlay1Bottom;
   }

   public int getOverlay2Top() {
      return this.overlay2Top;
   }

   public int getOverlay2Bottom() {
      return this.overlay2Bottom;
   }

   public String toString() {
      int var1 = this.overlay2Bottom;
      int var2 = this.overlay2Top;
      int var3 = this.overlay1Bottom;
      int var4 = this.overlay1Top;
      int var5 = this.blur3;
      int var6 = this.blur2;
      int var7 = this.blur1;
      int var8 = this.weight;
      return this.basePath + ", weight: " + var8 + ", blur: " + var7 + " " + var6 + " " + var5 + ", overlay: " + var4 + " " + var3 + " " + var2 + " " + var1;
   }
}
