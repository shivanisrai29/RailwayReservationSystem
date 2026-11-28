import backend.TrainService;
import java.util.Scanner;

public class Banglore{

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        TrainService service = new TrainService();

        System.out.println("===== RAILWAY TRAIN SEARCH =====");

        System.out.print("Enter source: ");
        String source = sc.nextLine();

        System.out.print("Enter destination: ");
        String destination = sc.nextLine();

        service.searchTrains(source, destination);

        sc.close();
    }
}