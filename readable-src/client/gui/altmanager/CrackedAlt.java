package client.gui.altmanager;

import client.util.SessionData;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;

public final class CrackedAlt extends AbstractAltAccount {
   public String name = "Player";

   public CrackedAlt() {
      super("Cracked");
   }

   public String getText() {
      return this.name;
   }

   public void setUsername(String var1) {
      this.name = var1;
      this.loadHeadResource(var1);
   }

   public SessionData getSessionData() {
      byte[] var1 = this.getText().getBytes(StandardCharsets.UTF_8);
      String var2 = UUID.nameUUIDFromBytes(var1).toString();
      return new SessionData(this.getText(), var2, "-", "legacy");
   }

   public void refreshSession() {
   }

   public void serialize(Map var1) {
      var1.put("name", this.getText());
   }

   public void deserialize(Map var1) {
      this.setUsername((String)var1.get("name"));
   }
}
