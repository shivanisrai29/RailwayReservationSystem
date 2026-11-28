import backend.LoginService;
import java.util.Scanner;

public class TestLogin {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        LoginService service = new LoginService();

        System.out.println("===== RAILWAY LOGIN =====");

        System.out.print("Enter username: ");
        String username = sc.nextLine();

        System.out.print("Enter password: ");
        String password = sc.nextLine();

        boolean result = service.login(
                username, password);

        if (result) {
            System.out.println(
                "Welcome to Railway Reservation!");
        } else {
            System.out.println("Login Failed!");
        }

        sc.close();
    }
}