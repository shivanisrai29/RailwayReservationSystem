import backend.RegisterService;
import java.util.Scanner;

public class TestRegister {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        RegisterService service =
            new RegisterService();

        System.out.println("===== RAILWAY REGISTRATION =====");

        System.out.print("Enter username: ");
        String username = sc.nextLine();

        System.out.print("Enter email: ");
        String email = sc.nextLine();

        System.out.print("Enter password: ");
        String password = sc.nextLine();

        boolean result = service.register(
            username, email, password
        );

        if (result) {
            System.out.println(
                "Passenger Registered Successfully!"
            );
        } else {
            System.out.println(
                "Registration Failed!"
            );
        }

        sc.close();
    }
}
