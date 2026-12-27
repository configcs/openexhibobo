package net.minecraft.client.stream;

public enum BroadcastController$BroadcastState {
   Uninitialized,
   Initialized,
   Authenticating,
   Authenticated,
   LoggingIn,
   LoggedIn,
   FindingIngestServer,
   ReceivedIngestServers,
   ReadyToBroadcast,
   Starting,
   Broadcasting,
   Stopping,
   Paused,
   IngestTesting;

   public static final BroadcastController$BroadcastState[] $VALUES = t();

   public static BroadcastController$BroadcastState[] t() {
      return new BroadcastController$BroadcastState[]{
         Uninitialized,
         Initialized,
         Authenticating,
         Authenticated,
         LoggingIn,
         LoggedIn,
         FindingIngestServer,
         ReceivedIngestServers,
         ReadyToBroadcast,
         Starting,
         Broadcasting,
         Stopping,
         Paused,
         IngestTesting
      };
   }
}
