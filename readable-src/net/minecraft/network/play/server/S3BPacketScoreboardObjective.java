package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.scoreboard.IScoreObjectiveCriteria$EnumRenderType;
import net.minecraft.scoreboard.ScoreObjective;

public class S3BPacketScoreboardObjective implements Packet {
   public String objectiveName;
   public String objectiveValue;
   public IScoreObjectiveCriteria$EnumRenderType type;
   public int E;

   public S3BPacketScoreboardObjective() {
   }

   public S3BPacketScoreboardObjective(ScoreObjective var1, int var2) {
      this.objectiveName = var1.B();
      this.objectiveValue = var1.getDisplayName();
      this.type = var1.getCriteria().getRenderType();
      this.E = var2;
   }

   public void readPacketData(PacketBuffer var1) throws IOException {
      this.objectiveName = var1.readStringFromBuffer(16);
      this.E = var1.readByte();
      if (this.E == 0 || this.E == 2) {
         this.objectiveValue = var1.readStringFromBuffer(32);
         this.type = IScoreObjectiveCriteria$EnumRenderType.f(var1.readStringFromBuffer(16));
      }

   }

   public void writePacketData(PacketBuffer var1) throws IOException {
      var1.writeString(this.objectiveName);
      var1.writeByte(this.E);
      if (this.E == 0 || this.E == 2) {
         var1.writeString(this.objectiveValue);
         var1.writeString(this.type.R());
      }

   }

   public void processPacket(INetHandlerPlayClient var1) {
      var1.handleScoreboardObjective(this);
   }

   public String H() {
      return this.objectiveName;
   }

   public String G() {
      return this.objectiveValue;
   }

   public int S() {
      return this.E;
   }

   public IScoreObjectiveCriteria$EnumRenderType b() {
      return this.type;
   }

   public void processPacket(INetHandler var1) {
      this.processPacket((INetHandlerPlayClient)var1);
   }
}
