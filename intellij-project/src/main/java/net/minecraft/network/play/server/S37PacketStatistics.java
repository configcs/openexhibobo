package net.minecraft.network.play.server;

import com.google.common.collect.Maps;
import java.io.IOException;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatList;

public class S37PacketStatistics implements Packet {
   public Map P;

   public S37PacketStatistics() {
   }

   public S37PacketStatistics(Map var1) {
      this.P = var1;
   }

   public void processPacket(INetHandlerPlayClient var1) {
      var1.handleStatistics(this);
   }

   public void readPacketData(PacketBuffer var1) throws IOException {
      int var3 = var1.readVarIntFromBuffer();
      this.P = Maps.newHashMap();
      int var4 = 0;
      if (var4 < var3) {
         StatBase var5 = StatList.getOneShotStat(var1.readStringFromBuffer(32767));
         int var6 = var1.readVarIntFromBuffer();
         if (var5 != null) {
            this.P.put(var5, var6);
         }

         ++var4;
      }

   }

   public void writePacketData(PacketBuffer var1) throws IOException {
      var1.writeVarIntToBuffer(this.P.size());
      Iterator var3 = this.P.entrySet().iterator();
      if (var3.hasNext()) {
         Map.Entry var4 = (Map.Entry)var3.next();
         var1.writeString(((StatBase)var4.getKey()).statId);
         var1.writeVarIntToBuffer((Integer)var4.getValue());
      }

   }

   public Map J() {
      return this.P;
   }

   public void processPacket(INetHandler var1) {
      this.processPacket((INetHandlerPlayClient)var1);
   }
}
