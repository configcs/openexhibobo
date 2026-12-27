package client.minecraft;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.GL11;

public class GlState {
   public static final List trackedCapabilities = Lists.newArrayList();
   public static final List savedStateStack = Lists.newArrayList();
   public static final List extraStateList = Lists.newArrayList();
   public static final List valueStack = Lists.newArrayList();
   public static double currentValue = (double)1.0F;

   public static void pushValue(double var0) {
      valueStack.add(0, var0);
      currentValue = var0;
   }

   public static void popValue() {
      valueStack.remove(0);
      currentValue = valueStack.isEmpty() ? (double)1.0F : (Double)valueStack.get(0);
   }

   public static void pushGlState() {
      HashMap var1 = Maps.newHashMap();

      for(int var3 : client.util.DecompilerRuntime.<Integer>asIterable(trackedCapabilities)) {
         var1.put(var3, GL11.glGetBoolean(var3));
      }

      savedStateStack.add(0, var1);
      GL11.glEnable(2848);
      GL11.glEnable(2832);
      GlStateManager.alphaFunc(516, 0.001F);
   }

   public static void popGlState() {
      GlStateManager.alphaFunc(516, 0.1F);
      Map var1 = (Map)savedStateStack.get(0);
      savedStateStack.remove(0);
      if ((Boolean)var1.get(3008)) {
         GlStateManager.enableAlpha();
      }

      GlStateManager.disableAlpha();
      if ((Boolean)var1.get(3042)) {
         GlStateManager.enableBlend();
      }

      GlStateManager.disableBlend();
      if ((Boolean)var1.get(3058)) {
         GlStateManager.enableColorLogic();
      }

      GlStateManager.disableColorLogic();
      if ((Boolean)var1.get(2903)) {
         GlStateManager.enableColorMaterial();
      }

      GlStateManager.disableColorMaterial();
      if ((Boolean)var1.get(2884)) {
         GlStateManager.enableCull();
      }

      GlStateManager.disableCull();
      if ((Boolean)var1.get(2929)) {
         GlStateManager.enableDepth();
      }

      GlStateManager.disableDepth();
      if ((Boolean)var1.get(2912)) {
         GlStateManager.enableFog();
      }

      GlStateManager.disableFog();
      if ((Boolean)var1.get(2896)) {
         GlStateManager.enableLighting();
      }

      GlStateManager.disableLighting();
      if ((Boolean)var1.get(2977)) {
         GlStateManager.enableNormalize();
      }

      GlStateManager.disableNormalize();
      if ((Boolean)var1.get(32823)) {
         GlStateManager.enablePolygonOffset();
      }

      GlStateManager.disablePolygonOffset();
      if ((Boolean)var1.get(32826)) {
         GlStateManager.enableRescaleNormal();
      }

      GlStateManager.disableRescaleNormal();
      if ((Boolean)var1.get(3553)) {
         GlStateManager.enableTexture2D();
      }

      GlStateManager.disableTexture2D();
      if ((Boolean)var1.get(2848)) {
         GL11.glEnable(2848);
      }

      GL11.glDisable(2848);
      if ((Boolean)var1.get(2832)) {
         GL11.glEnable(2832);
      }

      GL11.glDisable(2832);
   }

   static {
      trackedCapabilities.add(3008);
      trackedCapabilities.add(3042);
      trackedCapabilities.add(3058);
      trackedCapabilities.add(2903);
      trackedCapabilities.add(2884);
      trackedCapabilities.add(2929);
      trackedCapabilities.add(2912);
      trackedCapabilities.add(2896);
      trackedCapabilities.add(2977);
      trackedCapabilities.add(32823);
      trackedCapabilities.add(32826);
      trackedCapabilities.add(3553);
      trackedCapabilities.add(2848);
      trackedCapabilities.add(2832);
   }
}
