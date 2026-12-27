package net.minecraft.block.material;

public class MapColor {
   public static final MapColor[] mapColorArray = new MapColor[64];
   public static final MapColor airColor = new MapColor(0, 0);
   public static final MapColor grassColor = new MapColor(1, 8368696);
   public static final MapColor sandColor = new MapColor(2, 16247203);
   public static final MapColor v = new MapColor(3, 13092807);
   public static final MapColor tntColor = new MapColor(4, 16711680);
   public static final MapColor P = new MapColor(5, 10526975);
   public static final MapColor G = new MapColor(6, 10987431);
   public static final MapColor o = new MapColor(7, 31744);
   public static final MapColor p = new MapColor(8, 16777215);
   public static final MapColor l = new MapColor(9, 10791096);
   public static final MapColor dirtColor = new MapColor(10, 9923917);
   public static final MapColor stoneColor = new MapColor(11, 7368816);
   public static final MapColor d = new MapColor(12, 4210943);
   public static final MapColor woodColor = new MapColor(13, 9402184);
   public static final MapColor quartzColor = new MapColor(14, 16776437);
   public static final MapColor adobeColor = new MapColor(15, 14188339);
   public static final MapColor Q = new MapColor(16, 11685080);
   public static final MapColor H = new MapColor(17, 6724056);
   public static final MapColor yellowColor = new MapColor(18, 15066419);
   public static final MapColor limeColor = new MapColor(19, 8375321);
   public static final MapColor a = new MapColor(20, 15892389);
   public static final MapColor U = new MapColor(21, 5000268);
   public static final MapColor L = new MapColor(22, 10066329);
   public static final MapColor y = new MapColor(23, 5013401);
   public static final MapColor purpleColor = new MapColor(24, 8339378);
   public static final MapColor s = new MapColor(25, 3361970);
   public static final MapColor brownColor = new MapColor(26, 6704179);
   public static final MapColor greenColor = new MapColor(27, 6717235);
   public static final MapColor redColor = new MapColor(28, 10040115);
   public static final MapColor blackColor = new MapColor(29, 1644825);
   public static final MapColor u = new MapColor(30, 16445005);
   public static final MapColor diamondColor = new MapColor(31, 6085589);
   public static final MapColor r = new MapColor(32, 4882687);
   public static final MapColor b = new MapColor(33, 55610);
   public static final MapColor obsidianColor = new MapColor(34, 8476209);
   public static final MapColor J = new MapColor(35, 7340544);
   public int colorValue;
   public final int colorIndex;
   public static final String f = "Map colour ID must be between 0 and 63 (inclusive)";

   public MapColor(int var1, int var2) {
      if (var1 >= 0 && var1 <= 63) {
         this.colorIndex = var1;
         this.colorValue = var2;
         mapColorArray[var1] = this;
      } else {
         throw new IndexOutOfBoundsException("Map colour ID must be between 0 and 63 (inclusive)");
      }
   }

   public int getMapColor(int var1) {
      short var3 = 220;
      if (var1 == 3) {
         var3 = 135;
      }

      if (var1 == 2) {
         var3 = 255;
      }

      if (var1 == 1) {
         var3 = 220;
      }

      if (var1 == 0) {
         var3 = 180;
      }

      int var4 = (this.colorValue >> 16 & 255) * var3 / 255;
      int var5 = (this.colorValue >> 8 & 255) * var3 / 255;
      int var6 = (this.colorValue & 255) * var3 / 255;
      return -16777216 | var4 << 16 | var5 << 8 | var6;
   }
}
