import java.util.Scanner;
import backend.TrainService;

public class TestTrainSearch {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.println("===== RAILWAY TRAIN SEARCH =====");

        System.out.print("Enter source: ");
        String source = sc.nextLine();

        System.out.print("Enter destination: ");
        String destination = sc.nextLine();

        TrainService service = new TrainService();

        service.searchTrains(source, destination);

        sc.close();
    }
}