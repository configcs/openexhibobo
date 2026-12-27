package client.network.via;

import client.network.ViaChannelTransformer;
import com.viaversion.viaversion.api.connection.UserConnection;

public class CompressionNames extends ViaChannelTransformer {
   public CompressionNames(UserConnection var1) {
      super(var1);
   }

   public String getDecoderName() {
      return "decoder";
   }

   public String getEncoderName() {
      return "encoder";
   }

   public String getDecompressName() {
      return "decompress";
   }

   public String getCompressName() {
      return "compress";
   }
}
