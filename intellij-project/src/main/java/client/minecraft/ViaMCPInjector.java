package client.minecraft;

import com.viaversion.viaversion.api.platform.ViaInjector;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import com.viaversion.viaversion.libs.fastutil.objects.ObjectLinkedOpenHashSet;
import com.viaversion.viaversion.libs.gson.JsonObject;
import java.util.SortedSet;

public class ViaMCPInjector implements ViaInjector {
   public void inject() {
   }

   public void uninject() {
   }

   public String getDecoderName() {
      return "via-decoder";
   }

   public String getEncoderName() {
      return "via-encoder";
   }

   public SortedSet getServerProtocolVersions() {
      ObjectLinkedOpenHashSet var2 = new ObjectLinkedOpenHashSet();
      var2.addAll(ProtocolVersion.getProtocols());
      return var2;
   }

   public ProtocolVersion getServerProtocolVersion() {
      return (ProtocolVersion)this.getServerProtocolVersions().first();
   }

   public JsonObject getDump() {
      return new JsonObject();
   }
}
