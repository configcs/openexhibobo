package net.minecraft.client.renderer.block.model;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.util.vector.Vector3f;

public class ItemModelGenerator {
   public static final List LAYERS = Lists.newArrayList(new String[]{"layer0", "layer1", "layer2", "layer3", "layer4"});

   public ModelBlock makeItemModel(TextureMap var1, ModelBlock var2) {
      HashMap var4 = Maps.newHashMap();
      ArrayList var5 = Lists.newArrayList();

      for(int var6 = 0; var6 < LAYERS.size(); ++var6) {
         String var7 = (String)LAYERS.get(var6);
         if (!var2.isTexturePresent(var7)) {
            break;
         }

         String var8 = var2.resolveTextureName(var7);
         var4.put(var7, var8);
         TextureAtlasSprite var9 = var1.getAtlasSprite((new ResourceLocation(var8)).toString());
         var5.addAll(this.k(var6, var7, var9));
      }

      if (var5.isEmpty()) {
         return null;
      } else {
         var4.put("particle", var2.isTexturePresent("particle") ? var2.resolveTextureName("particle") : (String)var4.get("layer0"));
         return new ModelBlock(var5, var4, false, false, var2.getAllTransforms());
      }
   }

   public List k(int var1, String var2, TextureAtlasSprite var3) {
      HashMap var4 = Maps.newHashMap();
      var4.put(EnumFacing.SOUTH, new BlockPartFace((EnumFacing)null, var1, var2, new BlockFaceUV(new float[]{0.0F, 0.0F, 16.0F, 16.0F}, 0)));
      var4.put(EnumFacing.NORTH, new BlockPartFace((EnumFacing)null, var1, var2, new BlockFaceUV(new float[]{16.0F, 0.0F, 0.0F, 16.0F}, 0)));
      ArrayList var5 = Lists.newArrayList();
      var5.add(new BlockPart(new Vector3f(0.0F, 0.0F, 7.5F), new Vector3f(16.0F, 16.0F, 8.5F), var4, (BlockPartRotation)null, true));
      var5.addAll(this.A(var3, var2, var1));
      return var5;
   }

   public List A(TextureAtlasSprite var1, String var2, int var3) {
      float var5 = (float)var1.getIconWidth();
      float var6 = (float)var1.getIconHeight();
      ArrayList var7 = Lists.newArrayList();

      for(ItemModelGenerator$Span var9 : client.util.DecompilerRuntime.<ItemModelGenerator$Span>asIterable(this.C(var1))) {
         float var10 = 0.0F;
         float var11 = 0.0F;
         float var12 = 0.0F;
         float var13 = 0.0F;
         float var14 = 0.0F;
         float var15 = 0.0F;
         float var16 = 0.0F;
         float var17 = 0.0F;
         float var18 = 0.0F;
         float var19 = 0.0F;
         float var20 = (float)var9.a();
         float var21 = (float)var9.w();
         float var22 = (float)var9.C();
         ItemModelGenerator$SpanFacing var23 = var9.r();
         switch (var23.ordinal()) {
            case 0:
               var14 = var20;
               var10 = var20;
               var12 = var15 = var21 + 1.0F;
               var16 = var22;
               var11 = var22;
               var17 = var22;
               var13 = var22;
               var18 = 16.0F / var5;
               var19 = 16.0F / (var6 - 1.0F);
               break;
            case 1:
               var17 = var22;
               var16 = var22;
               var14 = var20;
               var10 = var20;
               var12 = var15 = var21 + 1.0F;
               var11 = var22 + 1.0F;
               var13 = var22 + 1.0F;
               var18 = 16.0F / var5;
               var19 = 16.0F / (var6 - 1.0F);
               break;
            case 2:
               var14 = var22;
               var10 = var22;
               var15 = var22;
               var12 = var22;
               var17 = var20;
               var11 = var20;
               var13 = var16 = var21 + 1.0F;
               var18 = 16.0F / (var5 - 1.0F);
               var19 = 16.0F / var6;
               break;
            case 3:
               var15 = var22;
               var14 = var22;
               var10 = var22 + 1.0F;
               var12 = var22 + 1.0F;
               var17 = var20;
               var11 = var20;
               var13 = var16 = var21 + 1.0F;
               var18 = 16.0F / (var5 - 1.0F);
               var19 = 16.0F / var6;
         }

         float var24 = 16.0F / var5;
         float var25 = 16.0F / var6;
         var10 *= var24;
         var12 *= var24;
         var11 *= var25;
         var13 *= var25;
         var11 = 16.0F - var11;
         var13 = 16.0F - var13;
         var14 *= var18;
         var15 *= var18;
         var16 *= var19;
         var17 *= var19;
         HashMap var26 = Maps.newHashMap();
         var26.put(var23.getFacing(), new BlockPartFace((EnumFacing)null, var3, var2, new BlockFaceUV(new float[]{var14, var16, var15, var17}, 0)));
         switch (var23.ordinal()) {
            case 0:
               var7.add(new BlockPart(new Vector3f(var10, var11, 7.5F), new Vector3f(var12, var11, 8.5F), var26, (BlockPartRotation)null, true));
               break;
            case 1:
               var7.add(new BlockPart(new Vector3f(var10, var13, 7.5F), new Vector3f(var12, var13, 8.5F), var26, (BlockPartRotation)null, true));
               break;
            case 2:
               var7.add(new BlockPart(new Vector3f(var10, var11, 7.5F), new Vector3f(var10, var13, 8.5F), var26, (BlockPartRotation)null, true));
               break;
            case 3:
               var7.add(new BlockPart(new Vector3f(var12, var11, 7.5F), new Vector3f(var12, var13, 8.5F), var26, (BlockPartRotation)null, true));
         }
      }

      return var7;
   }

   public List C(TextureAtlasSprite var1) {
      int var3 = var1.getIconWidth();
      int var4 = var1.getIconHeight();
      ArrayList var5 = Lists.newArrayList();

      for(int var6 = 0; var6 < var1.getFrameCount(); ++var6) {
         int[] var7 = var1.getFrameTextureData(var6)[0];

         for(int var8 = 0; var8 < var4; ++var8) {
            for(int var9 = 0; var9 < var3; ++var9) {
               boolean var10 = !this.r(var7, var9, var8, var3, var4);
               this.T(ItemModelGenerator$SpanFacing.UP, var5, var7, var9, var8, var3, var4, var10);
               this.T(ItemModelGenerator$SpanFacing.DOWN, var5, var7, var9, var8, var3, var4, var10);
               this.T(ItemModelGenerator$SpanFacing.LEFT, var5, var7, var9, var8, var3, var4, var10);
               this.T(ItemModelGenerator$SpanFacing.RIGHT, var5, var7, var9, var8, var3, var4, var10);
            }
         }
      }

      return var5;
   }

   public void T(ItemModelGenerator$SpanFacing var1, List var2, int[] var3, int var4, int var5, int var6, int var7, boolean var8) {
      boolean var9 = this.r(var3, var4 + var1.o(), var5 + var1.I(), var6, var7) && var8;
      if (var9) {
         this.U(var2, var1, var4, var5);
      }

   }

   public void U(List var1, ItemModelGenerator$SpanFacing var2, int var3, int var4) {
      ItemModelGenerator$Span var6 = null;

      for(ItemModelGenerator$Span var8 : client.util.DecompilerRuntime.<ItemModelGenerator$Span>asIterable(var1)) {
         if (var8.r() == var2) {
            int var9 = var2.z() ? var4 : var3;
            if (var8.C() == var9) {
               var6 = var8;
               break;
            }
         }
      }

      int var10 = var2.z() ? var4 : var3;
      int var11 = var2.z() ? var3 : var4;
      if (var6 == null) {
         var1.add(new ItemModelGenerator$Span(var2, var11, var10));
      } else {
         var6.j(var11);
      }

   }

   public boolean r(int[] var1, int var2, int var3, int var4, int var5) {
      return var2 >= 0 && var3 >= 0 && var2 < var4 && var3 < var5 ? (var1[var3 * var4 + var2] >> 24 & 255) == 0 : true;
   }
}
