package client.minecraft;

import java.util.ArrayDeque;
import java.util.Deque;

public class ShaderProgramStack {
   public final Deque deque = new ArrayDeque();

   public void processShaderProgram(ShaderProgram var1) {
      this.deque.addLast(var1);
      if (this.deque.size() > 100) {
         throw new RuntimeException("Program stack overflow: " + this.deque.size());
      }
   }

   public ShaderProgram getShaderProgram() {
      if (this.deque.isEmpty()) {
         throw new RuntimeException("Program stack empty");
      } else {
         ShaderProgram var1 = (ShaderProgram)this.deque.pollLast();
         return var1;
      }
   }
}
