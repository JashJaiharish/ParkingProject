import com.parking.util.PasswordHasher;

public class PasswordHashTool {
    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Usage: java PasswordHashTool <password>");
            System.exit(1);
        }
        String pass = args[0];
        String hash = PasswordHasher.hashPassword(pass);
        System.out.println(hash);
    }
}
