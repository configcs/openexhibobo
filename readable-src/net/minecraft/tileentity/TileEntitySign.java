package net.minecraft.tileentity;

import com.google.gson.JsonParseException;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandResultStats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.ClickEvent$Action;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S33PacketUpdateSign;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentProcessor;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.IChatComponent$Serializer;

public class TileEntitySign extends TileEntity {
   public final IChatComponent[] signText = new IChatComponent[]{new ChatComponentText(""), new ChatComponentText(""), new ChatComponentText(""), new ChatComponentText("")};
   public int lineBeingEdited = -1;
   public boolean isEditable = true;
   public EntityPlayer player;
   public final CommandResultStats stats = new CommandResultStats();

   public void writeToNBT(NBTTagCompound var1) {
      super.writeToNBT(var1);
      int var3 = 0;
      if (var3 < 4) {
         String var4 = IChatComponent$Serializer.componentToJson(this.signText[var3]);
         var1.setString("Text" + (var3 + 1), var4);
         ++var3;
      }

      this.stats.writeStatsToNBT(var1);
   }

   public void readFromNBT(NBTTagCompound var1) {
      this.isEditable = false;
      super.readFromNBT(var1);
      TileEntitySign$1 var3 = new TileEntitySign$1(this);
      int var4 = 0;
      if (var4 < 4) {
         String var5 = var1.getString("Text" + (var4 + 1));

         try {
            IChatComponent var6 = IChatComponent$Serializer.jsonToComponent(var5);

            try {
               this.signText[var4] = ChatComponentProcessor.processComponent(var3, var6, (Entity)null);
            } catch (CommandException var8) {
               this.signText[var4] = var6;
            }
         } catch (JsonParseException var9) {
            this.signText[var4] = new ChatComponentText(var5);
         }

         ++var4;
      }

      this.stats.readStatsFromNBT(var1);
   }

   public Packet getDescriptionPacket() {
      IChatComponent[] var1 = new IChatComponent[4];
      System.arraycopy(this.signText, 0, var1, 0, 4);
      return new S33PacketUpdateSign(this.worldObj, this.pos, var1);
   }

   public boolean M() {
      return true;
   }

   public boolean getIsEditable() {
      return this.isEditable;
   }

   public void setEditable(boolean var1) {
      this.isEditable = var1;
      if (!var1) {
         this.player = null;
      }

   }

   public void setPlayer(EntityPlayer var1) {
      this.player = var1;
   }

   public EntityPlayer getPlayer() {
      return this.player;
   }

   public boolean executeCommand(EntityPlayer var1) {
      TileEntitySign$2 var3 = new TileEntitySign$2(this, var1);
      int var4 = 0;
      if (var4 < this.signText.length) {
         ChatStyle var5 = this.signText[var4] == null ? null : this.signText[var4].getChatStyle();
         if (var5 != null && var5.getChatClickEvent() != null) {
            ClickEvent var6 = var5.getChatClickEvent();
            if (var6.getAction() == ClickEvent$Action.RUN_COMMAND) {
               MinecraftServer.getServer().getCommandManager().executeCommand(var3, var6.getValue());
            }
         }

         ++var4;
      }

      return true;
   }

   public CommandResultStats getStats() {
      return this.stats;
   }
}
