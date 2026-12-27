package net.minecraft.tileentity;

import java.util.Random;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerEnchantment;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ITickable;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IInteractionObject;

public class TileEntityEnchantmentTable extends TileEntity implements ITickable, IInteractionObject {
   public int tickCount;
   public float G;
   public float p;
   public float R;
   public float M;
   public float z;
   public float C;
   public float c;
   public float e;
   public float v;
   public static Random rand = new Random();
   public String customName;

   public void writeToNBT(NBTTagCompound var1) {
      super.writeToNBT(var1);
      if (this.hasCustomName()) {
         var1.setString("CustomName", this.customName);
      }

   }

   public void readFromNBT(NBTTagCompound var1) {
      super.readFromNBT(var1);
      if (var1.hasKey("CustomName", 8)) {
         this.customName = var1.getString("CustomName");
      }

   }

   public void update() {
      this.C = this.z;
      this.e = this.c;
      EntityPlayer var2 = this.worldObj.getClosestPlayer((double)((float)this.pos.getX() + 0.5F), (double)((float)this.pos.getY() + 0.5F), (double)((float)this.pos.getZ() + 0.5F), (double)3.0F);
      if (var2 != null) {
         double var3 = var2.posX - (double)((float)this.pos.getX() + 0.5F);
         double var5 = var2.posZ - (double)((float)this.pos.getZ() + 0.5F);
         this.v = (float)MathHelper.atan2(var5, var3);
         this.z += 0.1F;
         if (this.z < 0.5F || rand.nextInt(40) == 0) {
            float var7 = this.R;

            do {
               this.R += (float)(rand.nextInt(4) - rand.nextInt(4));
            } while(var7 == this.R);
         }
      }

      this.v += 0.02F;
      this.z -= 0.1F;
      if (this.c >= (float)Math.PI) {
         this.c -= ((float)Math.PI * 2F);
      }

      if (this.c < -(float)Math.PI) {
         this.c += ((float)Math.PI * 2F);
      }

      if (this.v >= (float)Math.PI) {
         this.v -= ((float)Math.PI * 2F);
      }

      if (this.v < -(float)Math.PI) {
         this.v += ((float)Math.PI * 2F);
      }

      float var8 = this.v - this.c;
      if (var8 >= (float)Math.PI) {
         var8 -= ((float)Math.PI * 2F);
      }

      if (var8 < -(float)Math.PI) {
         var8 += ((float)Math.PI * 2F);
      }

      this.c += var8 * 0.4F;
      this.z = MathHelper.clamp_float(this.z, 0.0F, 1.0F);
      ++this.tickCount;
      this.p = this.G;
      float var4 = (this.R - this.G) * 0.4F;
      float var10 = 0.2F;
      var4 = MathHelper.clamp_float(var4, -var10, var10);
      this.M += (var4 - this.M) * 0.9F;
      this.G += this.M;
   }

   public String getName() {
      return this.hasCustomName() ? this.customName : "container.enchant";
   }

   public boolean hasCustomName() {
      return this.customName != null && this.customName.length() > 0;
   }

   public void setCustomName(String var1) {
      this.customName = var1;
   }

   public IChatComponent getDisplayName() {
      return (IChatComponent)(this.hasCustomName() ? new ChatComponentText(this.getName()) : new ChatComponentTranslation(this.getName(), new Object[0]));
   }

   public Container createContainer(InventoryPlayer var1, EntityPlayer var2) {
      return new ContainerEnchantment(var1, this.worldObj, this.pos);
   }

   public String getGuiID() {
      return "minecraft:enchanting_table";
   }
}
