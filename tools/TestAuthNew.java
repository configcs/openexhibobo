import exhibition.util.security.AuthResult;
import exhibition.util.security.MineSenseAuthClient;

public class TestAuthNew {
    public static void main(String[] args) throws Exception {
        MineSenseAuthClient c = new MineSenseAuthClient();
        AuthResult r = c.authenticate("user", "pass");
        System.out.println("success=" + r.success + " uid=" + r.uid + " isSuccess=" + r.isSuccess() + " error=" + r.error + " message=" + r.message + " beta=" + r.beta);
        if (!r.success || r.uid != 1337 || !r.isSuccess()) throw new AssertionError("auth bypass broken");
    }
}
