package client.util;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;

public class SilentPrintStream extends PrintStream {
   public SilentPrintStream(OutputStream var1) {
      super(var1);
   }

   public void write(int var1) {
   }

   public void write(byte[] var1) throws IOException {
   }

   public void write(byte[] var1, int var2, int var3) {
   }
}
