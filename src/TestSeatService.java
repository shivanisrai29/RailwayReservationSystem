import backend.SeatService;

public class TestSeatService {
    public static void main(String[] args) {

        SeatService service = new SeatService();

        System.out.println("Before Cancellation:");
        service.displaySeats(1);

        boolean cancelled = service.cancelSeat(4);

        if (cancelled) {
            System.out.println("Seat cancelled successfully!");
        } else {
            System.out.println("Seat cancellation failed!");
        }

        System.out.println("After Cancellation:");
        service.displaySeats(1);
    }
}