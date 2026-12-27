package net.minecraft.client.model;

import client.minecraft.ModelConditionList;
import client.minecraft.Shaders;
import client.util.TexturedQuadRenderer;
import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class ModelRenderer {
   public float e;
   public float F;
   public int textureOffsetX;
   public int textureOffsetY;
   public float rotationPointX;
   public float rotationPointY;
   public float rotationPointZ;
   public float rotateAngleX;
   public float rotateAngleY;
   public float rotateAngleZ;
   public boolean compiled;
   public int displayList;
   public boolean mirror;
   public boolean showModel;
   public boolean isHidden;
   public List cubeList;
   public List childModels;
   public final String boxName;
   public ModelBase baseModel;
   public float c;
   public float u;
   public float X;
   public List p;
   public boolean t;
   public float G;
   public float z;
   public float o;
   public int I;
   public ResourceLocation d;
   public String M;
   public ModelConditionList T;
   public RenderGlobal v;

   public ModelRenderer(ModelBase var1, String var2) {
      this.p = new ArrayList();
      this.t = false;
      this.G = 1.0F;
      this.z = 1.0F;
      this.o = 1.0F;
      this.d = null;
      this.M = null;
      this.v = Config.getRenderGlobal();
      this.e = 64.0F;
      this.F = 32.0F;
      this.showModel = true;
      this.cubeList = Lists.newArrayList();
      this.baseModel = var1;
      var1.boxList.add(this);
      this.boxName = var2;
      this.C(var1.textureWidth, var1.textureHeight);
   }

   public ModelRenderer(ModelBase var1) {
      this(var1, (String)null);
   }

   public ModelRenderer(ModelBase var1, int var2, int var3) {
      this(var1);
      this.setTextureOffset(var2, var3);
   }

   public void addChild(ModelRenderer var1) {
      if (this.childModels == null) {
         this.childModels = Lists.newArrayList();
      }

      this.childModels.add(var1);
   }

   public ModelRenderer setTextureOffset(int var1, int var2) {
      this.textureOffsetX = var1;
      this.textureOffsetY = var2;
      return this;
   }

   public ModelRenderer addBox(String var1, float var2, float var3, float var4, int var5, int var6, int var7) {
      var1 = this.boxName + "." + var1;
      TextureOffset var8 = this.baseModel.getTextureOffset(var1);
      this.setTextureOffset(var8.textureOffsetX, var8.textureOffsetY);
      this.cubeList.add((new ModelBox(this, this.textureOffsetX, this.textureOffsetY, var2, var3, var4, var5, var6, var7, 0.0F)).setBoxName(var1));
      return this;
   }

   public ModelRenderer addBox(float var1, float var2, float var3, int var4, int var5, int var6) {
      this.cubeList.add(new ModelBox(this, this.textureOffsetX, this.textureOffsetY, var1, var2, var3, var4, var5, var6, 0.0F));
      return this;
   }

   public ModelRenderer addBox(float var1, float var2, float var3, int var4, int var5, int var6, boolean var7) {
      this.cubeList.add(new ModelBox(this, this.textureOffsetX, this.textureOffsetY, var1, var2, var3, var4, var5, var6, 0.0F, var7));
      return this;
   }

   public void addBox(float var1, float var2, float var3, int var4, int var5, int var6, float var7) {
      this.cubeList.add(new ModelBox(this, this.textureOffsetX, this.textureOffsetY, var1, var2, var3, var4, var5, var6, var7));
   }

   public void setRotationPoint(float var1, float var2, float var3) {
      this.rotationPointX = var1;
      this.rotationPointY = var2;
      this.rotationPointZ = var3;
   }

   public void Y(float var1) {
      if (!this.isHidden && this.showModel) {
         this.f();
         if (!this.compiled) {
            this.compileDisplayList(var1);
         }

         int var3 = 0;
         if (this.d != null && !this.v.renderingBlockDamage) {
            if (this.v.n4) {
               return;
            }

            var3 = GlStateManager.getBoundTexture();
            Config.getTextureManager().bindTexture(this.d);
         }

         if (this.T != null) {
            this.T.updateExpressions();
         }

         boolean var4 = this.G != 1.0F || this.z != 1.0F || this.o != 1.0F;
         GlStateManager.translate(this.c, this.u, this.X);
         if (this.rotateAngleX == 0.0F && this.rotateAngleY == 0.0F && this.rotateAngleZ == 0.0F) {
            if (this.rotationPointX == 0.0F && this.rotationPointY == 0.0F && this.rotationPointZ == 0.0F) {
               if (var4) {
                  GlStateManager.scale(this.G, this.z, this.o);
               }

               GlStateManager.callList(this.displayList);
               if (this.childModels != null) {
                  for(int var7 = 0; var7 < this.childModels.size(); ++var7) {
                     ((ModelRenderer)this.childModels.get(var7)).Y(var1);
                  }
               }

               if (var4) {
                  GlStateManager.scale(1.0F / this.G, 1.0F / this.z, 1.0F / this.o);
               }
            } else {
               GlStateManager.translate(this.rotationPointX * var1, this.rotationPointY * var1, this.rotationPointZ * var1);
               if (var4) {
                  GlStateManager.scale(this.G, this.z, this.o);
               }

               GlStateManager.callList(this.displayList);
               if (this.childModels != null) {
                  for(int var6 = 0; var6 < this.childModels.size(); ++var6) {
                     ((ModelRenderer)this.childModels.get(var6)).Y(var1);
                  }
               }

               if (var4) {
                  GlStateManager.scale(1.0F / this.G, 1.0F / this.z, 1.0F / this.o);
               }

               GlStateManager.translate(-this.rotationPointX * var1, -this.rotationPointY * var1, -this.rotationPointZ * var1);
            }
         } else {
            GlStateManager.pushMatrix();
            GlStateManager.translate(this.rotationPointX * var1, this.rotationPointY * var1, this.rotationPointZ * var1);
            if (this.rotateAngleZ != 0.0F) {
               GlStateManager.rotate(this.rotateAngleZ * (180F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
            }

            if (this.rotateAngleY != 0.0F) {
               GlStateManager.rotate(this.rotateAngleY * (180F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
            }

            if (this.rotateAngleX != 0.0F) {
               GlStateManager.rotate(this.rotateAngleX * (180F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
            }

            if (var4) {
               GlStateManager.scale(this.G, this.z, this.o);
            }

            GlStateManager.callList(this.displayList);
            if (this.childModels != null) {
               for(int var5 = 0; var5 < this.childModels.size(); ++var5) {
                  ((ModelRenderer)this.childModels.get(var5)).Y(var1);
               }
            }

            GlStateManager.popMatrix();
         }

         GlStateManager.translate(-this.c, -this.u, -this.X);
         if (var3 != 0) {
            GlStateManager.bindTexture(var3);
         }
      }

   }

   public void render(float var1) {
      if (!this.isHidden && this.showModel) {
         this.f();
         if (!this.compiled) {
            this.compileDisplayList(var1);
         }

         int var3 = 0;
         if (this.d != null && !this.v.renderingBlockDamage) {
            if (this.v.n4) {
               return;
            }

            var3 = GlStateManager.getBoundTexture();
            Config.getTextureManager().bindTexture(this.d);
         }

         if (this.T != null) {
            this.T.updateExpressions();
         }

         boolean var4 = this.G != 1.0F || this.z != 1.0F || this.o != 1.0F;
         GlStateManager.pushMatrix();
         GlStateManager.translate(this.rotationPointX * var1, this.rotationPointY * var1, this.rotationPointZ * var1);
         if (this.rotateAngleY != 0.0F) {
            GlStateManager.rotate(this.rotateAngleY * (180F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
         }

         if (this.rotateAngleX != 0.0F) {
            GlStateManager.rotate(this.rotateAngleX * (180F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
         }

         if (this.rotateAngleZ != 0.0F) {
            GlStateManager.rotate(this.rotateAngleZ * (180F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
         }

         if (var4) {
            GlStateManager.scale(this.G, this.z, this.o);
         }

         GlStateManager.callList(this.displayList);
         if (this.childModels != null) {
            for(int var5 = 0; var5 < this.childModels.size(); ++var5) {
               ((ModelRenderer)this.childModels.get(var5)).Y(var1);
            }
         }

         GlStateManager.popMatrix();
         if (var3 != 0) {
            GlStateManager.bindTexture(var3);
         }
      }

   }

   public void postRender(float var1) {
      if (!this.isHidden && this.showModel) {
         this.f();
         if (!this.compiled) {
            this.compileDisplayList(var1);
         }

         if (this.rotateAngleX == 0.0F && this.rotateAngleY == 0.0F && this.rotateAngleZ == 0.0F) {
            if (this.rotationPointX != 0.0F || this.rotationPointY != 0.0F || this.rotationPointZ != 0.0F) {
               GlStateManager.translate(this.rotationPointX * var1, this.rotationPointY * var1, this.rotationPointZ * var1);
            }
         } else {
            GlStateManager.translate(this.rotationPointX * var1, this.rotationPointY * var1, this.rotationPointZ * var1);
            if (this.rotateAngleZ != 0.0F) {
               GlStateManager.rotate(this.rotateAngleZ * (180F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
            }

            if (this.rotateAngleY != 0.0F) {
               GlStateManager.rotate(this.rotateAngleY * (180F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
            }

            if (this.rotateAngleX != 0.0F) {
               GlStateManager.rotate(this.rotateAngleX * (180F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
            }
         }
      }

   }

   public void compileDisplayList(float var1) {
      if (this.displayList == 0) {
         this.displayList = GLAllocation.generateDisplayLists(1);
      }

      GL11.glNewList(this.displayList, 4864);
      WorldRenderer var3 = Tessellator.getInstance().getWorldRenderer();

      for(int var4 = 0; var4 < this.cubeList.size(); ++var4) {
         ((ModelBox)this.cubeList.get(var4)).render(var3, var1);
      }

      for(int var6 = 0; var6 < this.p.size(); ++var6) {
         TexturedQuadRenderer var5 = (TexturedQuadRenderer)this.p.get(var6);
         var5.render(Tessellator.getInstance(), var1);
      }

      GL11.glEndList();
      this.compiled = true;
   }

   public ModelRenderer C(int var1, int var2) {
      this.e = (float)var1;
      this.F = (float)var2;
      return this;
   }

   public void G(float var1, float var2, float var3, int var4, int var5, int var6, float var7) {
      this.p.add(new TexturedQuadRenderer(this, this.textureOffsetX, this.textureOffsetY, var1, var2, var3, var4, var5, var6, var7));
   }

   public boolean C() {
      return this.compiled;
   }

   public int o() {
      return this.displayList;
   }

   public void f() {
      if (this.I != Shaders.countResetDisplayLists) {
         this.compiled = false;
         this.I = Shaders.countResetDisplayLists;
      }

   }

   public ResourceLocation p() {
      return this.d;
   }

   public void y(ResourceLocation var1) {
      this.d = var1;
   }

   public String C2() {
      return this.M;
   }

   public void O(String var1) {
      this.M = var1;
   }

   public void i(int[][] var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      this.cubeList.add(new ModelBox(this, var1, var2, var3, var4, var5, var6, var7, var8, this.mirror));
   }

   public ModelRenderer a(String var1) {
      if (var1 == null) {
         return null;
      } else {
         if (this.childModels != null) {
            for(int var3 = 0; var3 < this.childModels.size(); ++var3) {
               ModelRenderer var4 = (ModelRenderer)this.childModels.get(var3);
               if (var1.equals(var4.C2())) {
                  return var4;
               }
            }
         }

         return null;
      }
   }

   public ModelRenderer M(String var1) {
      if (var1 == null) {
         return null;
      } else {
         ModelRenderer var3 = this.a(var1);
         if (var3 != null) {
            return var3;
         } else {
            if (this.childModels != null) {
               for(int var4 = 0; var4 < this.childModels.size(); ++var4) {
                  ModelRenderer var5 = (ModelRenderer)this.childModels.get(var4);
                  ModelRenderer var6 = var5.M(var1);
                  if (var6 != null) {
                     return var6;
                  }
               }
            }

            return null;
         }
      }
   }

   public void Y(ModelConditionList var1) {
      this.T = var1;
   }

   public String toString() {
      StringBuffer var1 = new StringBuffer();
      Integer var10002 = this.cubeList != null ? this.cubeList.size() : null;
      Integer var2 = this.childModels != null ? this.childModels.size() : null;
      Integer var3 = var10002;
      String var4 = this.M;
      var1.append("id: " + var4 + ", boxes: " + var3 + ", submodels: " + var2);
      return var1.toString();
   }
}
