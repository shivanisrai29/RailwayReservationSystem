import backend.TrainAvailabilityService;

public class TestTrainAvailability {

    public static void main(String[] args) {

        TrainAvailabilityService service =
                new TrainAvailabilityService();

        // Check availability for Train ID 3
        service.checkAvailability(3);
    }
}