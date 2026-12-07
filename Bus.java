import java.util.LinkedList;
import java.util.Queue;

/**
 * A bus with its route, timing, fare, seat map and waiting list.
 * Data structures used here:
 *   - Booking[]  : seat map (index = seat number - 1)
 *   - Queue      : waiting list (first come, first served)
 */
public class Bus {
    private final String busId;
    private final String name;
    private final String source;
    private final String destination;
    private final int departureMinutes;   // minutes after midnight, easy to sort
    private final double fare;
    private final Booking[] seats;
    private final Queue<String> waitingList = new LinkedList<>();

    public Bus(String busId, String name, String source, String destination,
               String departure, double fare, int totalSeats) {
        this.busId = busId;
        this.name = name;
        this.source = source;
        this.destination = destination;
        this.departureMinutes = parseTime(departure);
        this.fare = fare;
        this.seats = new Booking[totalSeats];
    }

    /** Converts "HH:mm" to minutes after midnight. */
    public static int parseTime(String hhmm) {
        String[] p = hhmm.trim().split(":");
        return Integer.parseInt(p[0]) * 60 + Integer.parseInt(p[1]);
    }

    public String getBusId() { return busId; }
    public String getName() { return name; }
    public String getSource() { return source; }
    public String getDestination() { return destination; }
    public int getDepartureMinutes() { return departureMinutes; }
    public double getFare() { return fare; }
    public int getTotalSeats() { return seats.length; }
    public Queue<String> getWaitingList() { return waitingList; }

    public String getDeparture() {
        return String.format("%02d:%02d", departureMinutes / 60, departureMinutes % 60);
    }

    public int availableSeats() {
        int count = 0;
        for (Booking b : seats) {
            if (b == null) count++;
        }
        return count;
    }

    /** Lowest free seat number (1-based), or -1 if the bus is full. */
    public int firstFreeSeat() {
        for (int i = 0; i < seats.length; i++) {
            if (seats[i] == null) return i + 1;
        }
        return -1;
    }

    public boolean isSeatFree(int seatNo) {
        return seatNo >= 1 && seatNo <= seats.length && seats[seatNo - 1] == null;
    }

    public void occupy(Booking b) { seats[b.getSeatNo() - 1] = b; }

    public void free(int seatNo) { seats[seatNo - 1] = null; }

    @Override
    public String toString() {
        return String.format("%-6s %-16s %-10s -> %-10s %s  Rs.%-7.0f Seats free: %d/%d  Waiting: %d",
                busId, name, source, destination, getDeparture(), fare,
                availableSeats(), seats.length, waitingList.size());
    }
}
