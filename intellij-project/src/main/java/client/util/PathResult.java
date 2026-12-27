package client.util;

import java.util.ArrayList;
import net.minecraft.util.Vec3;

public class PathResult {
   public ArrayList arrayList;
   public ArrayList arrayList_2;
   public ArrayList arrayList_3;
   public Vec3 vec3;
   public ArrayList arrayList_4;
   public boolean hasPath;

   public PathResult(ArrayList var1, ArrayList var2, ArrayList var3, ArrayList var4, Vec3 var5, boolean var6) {
      this.arrayList = var1;
      this.arrayList_2 = var2;
      this.arrayList_3 = var3;
      this.arrayList_4 = var4;
      this.hasPath = var6;
      this.vec3 = var5;
   }
}
