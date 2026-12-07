/**
 * One confirmed ticket: who booked, which bus, which seat.
 */
public class Booking {
    private final int bookingId;
    private final String busId;
    private final String passengerName;
    private final int seatNo;

    public Booking(int bookingId, String busId, String passengerName, int seatNo) {
        this.bookingId = bookingId;
        this.busId = busId;
        this.passengerName = passengerName;
        this.seatNo = seatNo;
    }

    public int getBookingId() { return bookingId; }
    public String getBusId() { return busId; }
    public String getPassengerName() { return passengerName; }
    public int getSeatNo() { return seatNo; }

    @Override
    public String toString() {
        return "Booking#" + bookingId + " | Bus " + busId + " | " + passengerName + " | Seat " + seatNo;
    }
}
