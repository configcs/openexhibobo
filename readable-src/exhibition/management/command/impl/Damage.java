package exhibition.management.command.impl;

import client.command.Command;
import client.network.PacketUtil;
import exhibition.util.HypixelUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.network.play.client.C03PacketPlayer$C04PacketPlayerPosition;

public class Damage extends Command {
   static Minecraft mc = Minecraft.getMinecraft();
   public static final String CAPTURE_THE_WOOL = "CAPTURE THE WOOL";

   public Damage(String[] var1, String var2) {
      super(var1, var2);
   }

   public void execute(String[] var1) {
      applyDamage();
   }

   public static void applyDamage() {
      if (mc.thePlayer.onGround && mc.thePlayer.isCollidedVertically) {
         double var1 = (double)0.0F;
         double var3 = HypixelUtil.isScoreboardTitleContaining("CAPTURE THE WOOL") ? (double)10.0F : (double)3.0F;
         PacketUtil.processPacket(new C03PacketPlayer$C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY + 5.3424E-4, mc.thePlayer.posZ, false));

         for(int var5 = 0; var1 < var3; ++var5) {
            double var6 = (double)(0.0629F + 1.2E-6F * (float)var5);
            double var8 = (double)(0.00134F + 1.2E-6F * (float)var5);
            double var10 = var6 - var8;
            var1 += var10;
            PacketUtil.processPacket(new C03PacketPlayer$C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY + var6, mc.thePlayer.posZ, false));
            PacketUtil.processPacket(new C03PacketPlayer$C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY + var8, mc.thePlayer.posZ, false));
            PacketUtil.processPacket(new C03PacketPlayer$C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY + 5.3424E-4, mc.thePlayer.posZ, false));
            if (var1 >= var3) {
               break;
            }
         }

         PacketUtil.processPacket(new C03PacketPlayer$C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ, true));
      }
   }

   public String getHow() {
      return null;
   }
}
