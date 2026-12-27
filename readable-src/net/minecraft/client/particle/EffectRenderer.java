package net.minecraft.client.particle;

import client.minecraft.Reflector;
import client.module.misc.Performance;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import exhibition.Client;
import exhibition.module.impl.render.MoreParticles;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.src.Config;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ReportedException;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class EffectRenderer {
   public static final ResourceLocation particleTextures = new ResourceLocation("textures/particle/particles.png");
   public World worldObj;
   public List[][] fxLayers = new List[4][];
   public List particleEmitters = Lists.newArrayList();
   public TextureManager renderer;
   public Random rand = new Random();
   public Map particleTypes = Maps.newHashMap();
   public static final long c = 20L;

   public EffectRenderer(World var1, TextureManager var2) {
      this.worldObj = var1;
      this.renderer = var2;

      for(int var4 = 0; var4 < 4; ++var4) {
         this.fxLayers[var4] = new List[2];

         for(int var5 = 0; var5 < 2; ++var5) {
            this.fxLayers[var4][var5] = Lists.newArrayList();
         }
      }

      this.registerVanillaParticles();
   }

   public void registerVanillaParticles() {
      this.registerParticle(EnumParticleTypes.EXPLOSION_NORMAL.U(), new EntityExplodeFX$Factory());
      this.registerParticle(EnumParticleTypes.WATER_BUBBLE.U(), new EntityBubbleFX$Factory());
      this.registerParticle(EnumParticleTypes.WATER_SPLASH.U(), new EntitySplashFX$Factory());
      this.registerParticle(EnumParticleTypes.WATER_WAKE.U(), new EntityFishWakeFX$Factory());
      this.registerParticle(EnumParticleTypes.WATER_DROP.U(), new EntityRainFX$Factory());
      this.registerParticle(EnumParticleTypes.SUSPENDED.U(), new EntitySuspendFX$Factory());
      this.registerParticle(EnumParticleTypes.SUSPENDED_DEPTH.U(), new EntityAuraFX$Factory());
      this.registerParticle(EnumParticleTypes.CRIT.U(), new EntityCrit2FX$Factory());
      this.registerParticle(EnumParticleTypes.CRIT_MAGIC.U(), new EntityCrit2FX$MagicFactory());
      this.registerParticle(EnumParticleTypes.SMOKE_NORMAL.U(), new EntitySmokeFX$Factory());
      this.registerParticle(EnumParticleTypes.SMOKE_LARGE.U(), new EntityCritFX$Factory());
      this.registerParticle(EnumParticleTypes.SPELL.U(), new EntitySpellParticleFX$Factory());
      this.registerParticle(EnumParticleTypes.SPELL_INSTANT.U(), new EntitySpellParticleFX$InstantFactory());
      this.registerParticle(EnumParticleTypes.SPELL_MOB.U(), new EntitySpellParticleFX$MobFactory());
      this.registerParticle(EnumParticleTypes.SPELL_MOB_AMBIENT.U(), new EntitySpellParticleFX$AmbientMobFactory());
      this.registerParticle(EnumParticleTypes.SPELL_WITCH.U(), new EntitySpellParticleFX$WitchFactory());
      this.registerParticle(EnumParticleTypes.DRIP_WATER.U(), new EntityDropParticleFX$WaterFactory());
      this.registerParticle(EnumParticleTypes.DRIP_LAVA.U(), new EntityDropParticleFX$LavaFactory());
      this.registerParticle(EnumParticleTypes.VILLAGER_ANGRY.U(), new EntityHeartFX$AngryVillagerFactory());
      this.registerParticle(EnumParticleTypes.VILLAGER_HAPPY.U(), new EntityAuraFX$HappyVillagerFactory());
      this.registerParticle(EnumParticleTypes.TOWN_AURA.U(), new EntityAuraFX$Factory());
      this.registerParticle(EnumParticleTypes.NOTE.U(), new EntityNoteFX$Factory());
      this.registerParticle(EnumParticleTypes.PORTAL.U(), new EntityPortalFX$Factory());
      this.registerParticle(EnumParticleTypes.ENCHANTMENT_TABLE.U(), new EntityEnchantmentTableParticleFX$EnchantmentTable());
      this.registerParticle(EnumParticleTypes.FLAME.U(), new EntityFlameFX$Factory());
      this.registerParticle(EnumParticleTypes.LAVA.U(), new EntityLavaFX$Factory());
      this.registerParticle(EnumParticleTypes.FOOTSTEP.U(), new EntityFootStepFX$Factory());
      this.registerParticle(EnumParticleTypes.CLOUD.U(), new EntityCloudFX$Factory());
      this.registerParticle(EnumParticleTypes.REDSTONE.U(), new EntityReddustFX$Factory());
      this.registerParticle(EnumParticleTypes.SNOWBALL.U(), new EntityBreakingFX$SnowballFactory());
      this.registerParticle(EnumParticleTypes.SNOW_SHOVEL.U(), new EntitySnowShovelFX$Factory());
      this.registerParticle(EnumParticleTypes.SLIME.U(), new EntityBreakingFX$SlimeFactory());
      this.registerParticle(EnumParticleTypes.HEART.U(), new EntityHeartFX$Factory());
      this.registerParticle(EnumParticleTypes.BARRIER.U(), new Barrier$Factory());
      this.registerParticle(EnumParticleTypes.ITEM_CRACK.U(), new EntityBreakingFX$Factory());
      this.registerParticle(EnumParticleTypes.BLOCK_CRACK.U(), new EntityDiggingFX$Factory());
      this.registerParticle(EnumParticleTypes.BLOCK_DUST.U(), new EntityBlockDustFX$Factory());
      this.registerParticle(EnumParticleTypes.EXPLOSION_HUGE.U(), new EntityHugeExplodeFX$Factory());
      this.registerParticle(EnumParticleTypes.EXPLOSION_LARGE.U(), new EntityLargeExplodeFX$Factory());
      this.registerParticle(EnumParticleTypes.FIREWORKS_SPARK.U(), new EntityFirework$Factory());
      this.registerParticle(EnumParticleTypes.MOB_APPEARANCE.U(), new MobAppearance$Factory());
   }

   public void registerParticle(int var1, IParticleFactory var2) {
      this.particleTypes.put(var1, var2);
   }

   public void o(Entity var1, EnumParticleTypes var2) {
      int var4 = var2 == EnumParticleTypes.CRIT ? ((MoreParticles)Client.getModuleManager().getObjectForClass(MoreParticles.class)).getCritMultiplier() : (var2 == EnumParticleTypes.CRIT_MAGIC ? ((MoreParticles)Client.getModuleManager().getObjectForClass(MoreParticles.class)).getEnchantmentMultiplier() : 1);
      if (var1 == Minecraft.getMinecraft().thePlayer) {
         var4 = 1;
      }

      for(int var5 = 0; var5 < var4; ++var5) {
         if (Performance.enabled && this.particleEmitters.size() > ((Number)Performance.particleslimit.getValue()).intValue()) {
            this.particleEmitters.remove(0);
         }

         this.particleEmitters.add(new EntityParticleEmitter(this.worldObj, var1, var2));
      }

   }

   public EntityFX spawnEffectParticle(int var1, double var2, double var4, double var6, double var8, double var10, double var12, int[] var14) {
      IParticleFactory var15 = (IParticleFactory)this.particleTypes.get(var1);
      if (var15 != null) {
         EntityFX var16 = var15.getEntityFX(var1, this.worldObj, var2, var4, var6, var8, var10, var12, var14);
         if (var16 != null) {
            this.addEffect(var16);
            return var16;
         }
      }

      return null;
   }

   public void addEffect(EntityFX var1) {
      if (var1 != null && (!(var1 instanceof EntityFirework$SparkFX) || Config.isFireworkParticles())) {
         int var2 = var1.getFXLayer();
         int var3 = var1.getAlpha() != 1.0F ? 0 : 1;
         if (this.fxLayers[var2][var3].size() >= 4000) {
            this.fxLayers[var2][var3].remove(0);
         }

         this.fxLayers[var2][var3].add(var1);
      }

   }

   public void updateEffects() {
      for(int var2 = 0; var2 < 4; ++var2) {
         this.updateEffectLayer(var2);
      }

      ArrayList var5 = Lists.newArrayList();

      for(EntityParticleEmitter var4 : client.util.DecompilerRuntime.<EntityParticleEmitter>asIterable(this.particleEmitters)) {
         var4.onUpdate();
         if (var4.isDead) {
            var5.add(var4);
         }
      }

      this.particleEmitters.removeAll(var5);
   }

   public void updateEffectLayer(int var1) {
      for(int var3 = 0; var3 < 2; ++var3) {
         this.updateEffectAlphaLayer(this.fxLayers[var1][var3]);
      }

   }

   public void updateEffectAlphaLayer(List var1) {
      ArrayList var3 = Lists.newArrayList();
      long var4 = System.currentTimeMillis();
      int var6 = var1.size();

      for(int var7 = 0; var7 < var1.size(); ++var7) {
         EntityFX var8 = (EntityFX)var1.get(var7);
         this.tickParticle(var8);
         if (var8.isDead) {
            var3.add(var8);
         }

         --var6;
         if (System.currentTimeMillis() > var4 + c) {
            break;
         }
      }

      if (var6 > 0) {
         int var10 = var6;

         for(Iterator var11 = var1.iterator(); var11.hasNext() && var10 > 0; --var10) {
            EntityFX var9 = (EntityFX)var11.next();
            var9.setDead();
            var11.remove();
         }
      }

      var1.removeAll(var3);
   }

   public void tickParticle(EntityFX var1) {
      try {
         var1.onUpdate();
      } catch (Throwable var6) {
         CrashReport var3 = CrashReport.makeCrashReport(var6, "Ticking Particle");
         CrashReportCategory var4 = var3.makeCategory("Particle being ticked");
         int var5 = var1.getFXLayer();
         var4.addCrashSectionCallable("Particle", new EffectRenderer$1(this, var1));
         var4.addCrashSectionCallable("Particle Type", new EffectRenderer$2(this, var5));
         throw new ReportedException(var3);
      }
   }

   public void renderParticles(Entity var1, float var2) {
      float var4 = ActiveRenderInfo.getRotationX();
      float var5 = ActiveRenderInfo.getRotationZ();
      float var6 = ActiveRenderInfo.L();
      float var7 = ActiveRenderInfo.f();
      float var8 = ActiveRenderInfo.P();
      EntityFX.interpPosX = var1.lastTickPosX + (var1.posX - var1.lastTickPosX) * (double)var2;
      EntityFX.interpPosY = var1.lastTickPosY + (var1.posY - var1.lastTickPosY) * (double)var2;
      EntityFX.interpPosZ = var1.lastTickPosZ + (var1.posZ - var1.lastTickPosZ) * (double)var2;
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(770, 771);
      GlStateManager.alphaFunc(516, 0.003921569F);
      Block var9 = ActiveRenderInfo.getBlockAtEntityViewpoint(this.worldObj, var1, var2);
      boolean var10 = var9.getMaterial() == Material.water;

      for(int var11 = 0; var11 < 3; ++var11) {
         for(int var12 = 0; var12 < 2; ++var12) {
            if (!this.fxLayers[var11][var12].isEmpty()) {
               switch (var12) {
                  case 0 -> GlStateManager.depthMask(false);
                  case 1 -> GlStateManager.depthMask(true);
               }

               switch (var11) {
                  case 0:
                  default:
                     this.renderer.bindTexture(particleTextures);
                     break;
                  case 1:
                     this.renderer.bindTexture(TextureMap.locationBlocksTexture);
               }

               GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
               Tessellator var14 = Tessellator.getInstance();
               WorldRenderer var15 = var14.getWorldRenderer();
               var15.begin(7, DefaultVertexFormats.PARTICLE_POSITION_TEX_COLOR_LMAP);

               for(int var16 = 0; var16 < this.fxLayers[var11][var12].size(); ++var16) {
                  EntityFX var17 = (EntityFX)this.fxLayers[var11][var12].get(var16);

                  try {
                     if (var10 || !(var17 instanceof EntitySuspendFX)) {
                        var17.renderParticle(var15, var1, var2, var4, var8, var5, var6, var7);
                     }
                  } catch (Throwable var21) {
                     CrashReport var19 = CrashReport.makeCrashReport(var21, "Rendering Particle");
                     CrashReportCategory var20 = var19.makeCategory("Particle being rendered");
                     var20.addCrashSectionCallable("Particle", new EffectRenderer$3(this, var17));
                     var20.addCrashSectionCallable("Particle Type", new EffectRenderer$4(this, var11));
                     throw new ReportedException(var19);
                  }
               }

               var14.draw();
            }
         }
      }

      GlStateManager.depthMask(true);
      GlStateManager.disableBlend();
      GlStateManager.alphaFunc(516, 0.1F);
   }

   public void renderLitParticles(Entity var1, float var2) {
      float var4 = ((float)Math.PI / 180F);
      float var5 = MathHelper.cos(var1.rotationYaw * ((float)Math.PI / 180F));
      float var6 = MathHelper.sin(var1.rotationYaw * ((float)Math.PI / 180F));
      float var7 = -var6 * MathHelper.sin(var1.rotationPitch * ((float)Math.PI / 180F));
      float var8 = var5 * MathHelper.sin(var1.rotationPitch * ((float)Math.PI / 180F));
      float var9 = MathHelper.cos(var1.rotationPitch * ((float)Math.PI / 180F));

      for(int var10 = 0; var10 < 2; ++var10) {
         List var11 = this.fxLayers[3][var10];
         if (!var11.isEmpty()) {
            Tessellator var12 = Tessellator.getInstance();
            WorldRenderer var13 = var12.getWorldRenderer();

            for(int var14 = 0; var14 < var11.size(); ++var14) {
               EntityFX var15 = (EntityFX)var11.get(var14);
               var15.renderParticle(var13, var1, var2, var5, var9, var6, var7, var8);
            }
         }
      }

   }

   public void clearEffects(World var1) {
      this.worldObj = var1;

      for(int var3 = 0; var3 < 4; ++var3) {
         for(int var4 = 0; var4 < 2; ++var4) {
            this.fxLayers[var3][var4].clear();
         }
      }

      this.particleEmitters.clear();
   }

   public void addBlockDestroyEffects(BlockPos var1, IBlockState var2) {
      boolean var4;
      if (Reflector.reflectorMethod_19.exists() && Reflector.reflectorMethod_29.exists()) {
         Block var5 = var2.getBlock();
         var4 = !Reflector.invokeBoolean(var5, Reflector.reflectorMethod_29, new Object[]{this.worldObj, var1}) && !Reflector.invokeBoolean(var5, Reflector.reflectorMethod_19, new Object[]{this.worldObj, var1, this});
      } else {
         var4 = var2.getBlock().getMaterial() != Material.air;
      }

      if (var4) {
         var2 = var2.getBlock().getActualState(var2, this.worldObj, var1);
         byte var16 = 4;

         for(int var6 = 0; var6 < var16; ++var6) {
            for(int var7 = 0; var7 < var16; ++var7) {
               for(int var8 = 0; var8 < var16; ++var8) {
                  double var9 = (double)var1.getX() + ((double)var6 + (double)0.5F) / (double)var16;
                  double var11 = (double)var1.getY() + ((double)var7 + (double)0.5F) / (double)var16;
                  double var13 = (double)var1.getZ() + ((double)var8 + (double)0.5F) / (double)var16;
                  this.addEffect((new EntityDiggingFX(this.worldObj, var9, var11, var13, var9 - (double)var1.getX() - (double)0.5F, var11 - (double)var1.getY() - (double)0.5F, var13 - (double)var1.getZ() - (double)0.5F, var2)).setBlockPos(var1));
               }
            }
         }
      }

   }

   public void addBlockHitEffects(BlockPos var1, EnumFacing var2) {
      IBlockState var3 = this.worldObj.getBlockState(var1);
      Block var4 = var3.getBlock();
      if (var4.getRenderType() != -1) {
         int var5 = var1.getX();
         int var6 = var1.getY();
         int var7 = var1.getZ();
         float var8 = 0.1F;
         double var9 = (double)var5 + this.rand.nextDouble() * (var4.getBlockBoundsMaxX() - var4.getBlockBoundsMinX() - (double)(var8 * 2.0F)) + (double)var8 + var4.getBlockBoundsMinX();
         double var11 = (double)var6 + this.rand.nextDouble() * (var4.getBlockBoundsMaxY() - var4.getBlockBoundsMinY() - (double)(var8 * 2.0F)) + (double)var8 + var4.getBlockBoundsMinY();
         double var13 = (double)var7 + this.rand.nextDouble() * (var4.getBlockBoundsMaxZ() - var4.getBlockBoundsMinZ() - (double)(var8 * 2.0F)) + (double)var8 + var4.getBlockBoundsMinZ();
         if (var2 == EnumFacing.DOWN) {
            var11 = (double)var6 + var4.getBlockBoundsMinY() - (double)var8;
         }

         if (var2 == EnumFacing.UP) {
            var11 = (double)var6 + var4.getBlockBoundsMaxY() + (double)var8;
         }

         if (var2 == EnumFacing.NORTH) {
            var13 = (double)var7 + var4.getBlockBoundsMinZ() - (double)var8;
         }

         if (var2 == EnumFacing.SOUTH) {
            var13 = (double)var7 + var4.getBlockBoundsMaxZ() + (double)var8;
         }

         if (var2 == EnumFacing.WEST) {
            var9 = (double)var5 + var4.getBlockBoundsMinX() - (double)var8;
         }

         if (var2 == EnumFacing.EAST) {
            var9 = (double)var5 + var4.getBlockBoundsMaxX() + (double)var8;
         }

         this.addEffect((new EntityDiggingFX(this.worldObj, var9, var11, var13, (double)0.0F, (double)0.0F, (double)0.0F, var3)).setBlockPos(var1).multiplyVelocity(0.2F).multipleParticleScaleBy(0.6F));
      }

   }

   public void H(EntityFX var1) {
      this.moveToLayer(var1, 1, 0);
   }

   public void s(EntityFX var1) {
      this.moveToLayer(var1, 0, 1);
   }

   public void moveToLayer(EntityFX var1, int var2, int var3) {
      for(int var5 = 0; var5 < 4; ++var5) {
         if (this.fxLayers[var5][var2].contains(var1)) {
            this.fxLayers[var5][var2].remove(var1);
            this.fxLayers[var5][var3].add(var1);
         }
      }

   }

   public String getStatistics() {
      int var2 = 0;

      for(int var3 = 0; var3 < 4; ++var3) {
         for(int var4 = 0; var4 < 2; ++var4) {
            var2 += this.fxLayers[var3][var4].size();
         }
      }

      return "" + var2;
   }

   public void addBlockHitEffects(BlockPos var1, MovingObjectPosition var2) {
      IBlockState var3 = this.worldObj.getBlockState(var1);
      if (var3 != null) {
         boolean var4 = Reflector.invokeBoolean(var3.getBlock(), Reflector.reflectorMethod_20, new Object[]{this.worldObj, var2, this});
         if (var3 != null && !var4) {
            this.addBlockHitEffects(var1, var2.sideHit);
         }
      }

   }
}
