package client.misc;

import java.util.List;

public class OperationResult {
   List resultList;
   public boolean resultFlag;

   public OperationResult(List var1, boolean var2) {
      this.resultList = var1;
      this.resultFlag = var2;
   }

   public Object getResultList() {
      return this.resultList;
   }

   public boolean isResultFlag() {
      return this.resultFlag;
   }
}
