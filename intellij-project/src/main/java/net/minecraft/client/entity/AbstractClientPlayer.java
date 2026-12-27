package net.minecraft.client.entity;

import client.event.AimEvent;
import client.gui.GuiTheme;
import client.gui.click.ClickGuiSettings;
import client.management.FriendManager;
import client.minecraft.MinecraftHolder;
import client.minecraft.PlayerConfigurations;
import client.minecraft.Reflector;
import client.util.CapeUtils;
import com.mojang.authlib.GameProfile;
import exhibition.Client;
import exhibition.module.impl.hud.HUD;
import exhibition.module.impl.other.StreamerMode;
import java.io.File;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.ImageBufferDownload;
import net.minecraft.client.renderer.ThreadDownloadImageData;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StringUtils;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings$GameType;

public abstract class AbstractClientPlayer extends EntityPlayer {
   public NetworkPlayerInfo playerInfo;
   public ResourceLocation pG = null;
   public long pb = 0L;
   public boolean pV = false;
   public String pk = null;
   public static final ResourceLocation p5 = new ResourceLocation("textures/entity/elytra.png");

   public AbstractClientPlayer(World var1, GameProfile var2) {
      super(var1, var2);
      this.pk = var2.getName();
      if (this.pk != null && !this.pk.isEmpty()) {
         this.pk = StringUtils.stripControlCodes(this.pk);
      }

      CapeUtils.processAbstractClientPlayer(this);
      PlayerConfigurations.computePlayerLayerRenderer(this);
   }

   public boolean isSpectator() {
      NetworkPlayerInfo var1 = Minecraft.getMinecraft().getNetHandler().getPlayerInfo(this.getGameProfile().getId());
      return var1 != null && var1.getGameType() == WorldSettings$GameType.SPECTATOR;
   }

   public boolean hasPlayerInfo() {
      return this.getPlayerInfo() != null;
   }

   public NetworkPlayerInfo getPlayerInfo() {
      if (this.playerInfo == null) {
         this.playerInfo = Minecraft.getMinecraft().getNetHandler().getPlayerInfo(this.getUniqueID());
      }

      return this.playerInfo;
   }

   public boolean hasSkin() {
      NetworkPlayerInfo var1 = this.getPlayerInfo();
      return var1 != null && var1.hasLocationSkin();
   }

   public ResourceLocation getLocationSkin() {
      NetworkPlayerInfo var1 = this.getPlayerInfo();
      return var1 != null && (!Client.getModuleManager().isClass(StreamerMode.class) || !StreamerMode.spoofSkins) ? var1.getLocationSkin() : DefaultPlayerSkin.getDefaultSkin(this.getUniqueID());
   }

   public ResourceLocation getLocationCape() {
      if ((!(this instanceof EntityPlayerSP) || !(Boolean)ClickGuiSettings.showCape.getValue()) && (this instanceof EntityPlayerSP || !FriendManager.isFriend(this.getName()))) {
         if (!Config.isShowCapes()) {
            return null;
         } else {
            if (this.pb != 0L && System.currentTimeMillis() > this.pb) {
               CapeUtils.processAbstractClientPlayer_2(this);
               this.pb = 0L;
            }

            if (this.pG != null) {
               return this.pG;
            } else {
               NetworkPlayerInfo var1 = this.getPlayerInfo();
               return var1 == null ? null : var1.getLocationCape();
            }
         }
      } else {
         return HUD.getGuiTheme() == GuiTheme.REMIX ? Client.resource_3 : Client.resource_2;
      }
   }

   public static ThreadDownloadImageData getDownloadImageSkin(ResourceLocation var0, String var1) {
      TextureManager var2 = Minecraft.getMinecraft().getTextureManager();
      Object var3 = var2.getTexture(var0);
      if (var3 == null) {
         var3 = new ThreadDownloadImageData((File)null, String.format("http://skins.minecraft.net/MinecraftSkins/%s.png", StringUtils.stripControlCodes(var1)), DefaultPlayerSkin.getDefaultSkin(getOfflineUUID(var1)), new ImageBufferDownload());
         var2.loadTexture(var0, (ITextureObject)var3);
      }

      return (ThreadDownloadImageData)var3;
   }

   public static ResourceLocation getLocationSkin(String var0) {
      return new ResourceLocation("skins/" + StringUtils.stripControlCodes(var0));
   }

   public String getSkinType() {
      NetworkPlayerInfo var1 = this.getPlayerInfo();
      return var1 == null ? DefaultPlayerSkin.getSkinType(this.getUniqueID()) : var1.getSkinType();
   }

   public float getFovModifier() {
      float var2 = 1.0F;
      if (this.capabilities.isFlying) {
         var2 *= 1.1F;
      }

      IAttributeInstance var3 = this.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
      var2 = (float)((double)var2 * ((var3.getAttributeValue() / (double)this.capabilities.getWalkSpeed() + (double)1.0F) / (double)2.0F));
      if (this.capabilities.getWalkSpeed() == 0.0F || Float.isNaN(var2) || Float.isInfinite(var2)) {
         var2 = 1.0F;
      }

      if (this.isUsingItem() && this.getItemInUse().getItem() == Items.bow) {
         int var4 = this.getItemInUseDuration();
         float var5 = (float)var4 / 20.0F;
         if (var5 > 1.0F) {
            var5 = 1.0F;
         }

         var5 *= var5;
         var2 *= 1.0F - var5 * 0.15F;
      }

      return Reflector.reflectorMethod_62.exists() ? Reflector.invokeStaticFloat(Reflector.reflectorMethod_62, new Object[]{this, var2}) : var2;
   }

   public String e() {
      return this.pk;
   }

   public ResourceLocation R() {
      return this.pG;
   }

   public void e(ResourceLocation var1) {
      this.pG = var1;
   }

   public boolean xAlt() {
      ResourceLocation var1 = this.getLocationCape();
      return var1 == null ? false : (var1 == this.pG ? this.pV : true);
   }

   public void W(boolean var1) {
      this.pV = var1;
   }

   public boolean n() {
      return this.pV;
   }

   public long M() {
      return this.pb;
   }

   public void M(long var1) {
      this.pb = var1;
   }

   public Vec3 getLook(float var1) {
      if (this == MinecraftHolder.mc.thePlayer) {
         AimEvent var2 = new AimEvent();
         var2.fire(this.rotationYaw, this.rotationPitch, this.prevRotationYaw, this.prevRotationPitch);
         return this.getVectorForRotation(var2.getAmount_2(), var2.getAmount());
      } else {
         return this.getVectorForRotation(this.rotationPitch, this.rotationYaw);
      }
   }
}
