package net.minecraft.client.stream;

public enum IngestServerTester$IngestTestState {
   Uninitalized,
   Starting,
   ConnectingToServer,
   TestingServer,
   DoneTestingServer,
   Finished,
   Cancelling,
   Cancelled,
   Failed;

   public static final IngestServerTester$IngestTestState[] $VALUES = e();

   public static IngestServerTester$IngestTestState[] e() {
      return new IngestServerTester$IngestTestState[]{
         Uninitalized, Starting, ConnectingToServer, TestingServer, DoneTestingServer, Finished, Cancelling, Cancelled, Failed
      };
   }
}
