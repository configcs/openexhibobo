package client.util;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.GL11;

public class ScissorUtil {
   public static final List depthFuncStack = Lists.newArrayList();

   public static void clearDepthIfEmpty() {
      if (depthFuncStack.isEmpty()) {
         GlStateManager.clearDepth((double)1.0F);
         GlStateManager.clear(256);
      }

   }

   public static void beginScissor() {
      depthFuncStack.add(0, GL11.glGetInteger(2932));
      GlStateManager.enableDepth();
      GlStateManager.depthMask(true);
      GlStateManager.depthFunc(513);
      GlStateManager.colorMask(false, false, false, true);
   }

   public static void applyEqualDepth() {
      applyDepthFunc(514);
   }

   public static void applyDepthFunc(int var0) {
      GlStateManager.depthFunc(var0);
      GlStateManager.colorMask(true, true, true, true);
   }

   public static void endScissor() {
      GlStateManager.depthFunc((Integer)depthFuncStack.get(0));
      depthFuncStack.remove(0);
   }
}
