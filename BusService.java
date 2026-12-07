import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Stack;

/**
 * All business logic of the Bus Management System.
 *
 * Data structures used:
 *   HashMap<String, Bus>      : bus ID -> bus            (O(1) lookup)
 *   HashMap<Integer, Booking> : booking ID -> booking    (O(1) lookup)
 *   ArrayList<Bus>            : sorted views of buses    (sorting + binary search)
 *   Queue (inside Bus)        : waiting list             (FIFO)
 *   Stack<Action>             : undo history             (LIFO)
 */
public class BusService {

    /** One entry on the undo stack. */
    private static class Action {
        final String type;        // "BOOK" or "CANCEL"
        final Booking booking;

        Action(String type, Booking booking) {
            this.type = type;
            this.booking = booking;
        }
    }

    private final Map<String, Bus> buses = new HashMap<>();
    private final Map<Integer, Booking> bookings = new HashMap<>();
    private final Stack<Action> undoStack = new Stack<>();
    private int nextBookingId = 1001;

    // ---------------------------------------------------------------- Admin

    public boolean addBus(Bus bus) {
        if (buses.containsKey(bus.getBusId())) return false;
        buses.put(bus.getBusId(), bus);
        return true;
    }

    public boolean removeBus(String busId) {
        Bus bus = buses.remove(busId);
        if (bus == null) return false;
        bookings.values().removeIf(b -> b.getBusId().equals(busId));
        return true;
    }

    public Bus getBus(String busId) {
        return buses.get(busId);
    }

    // ------------------------------------------------------ View / search / sort

    public List<Bus> allBuses() {
        List<Bus> list = new ArrayList<>(buses.values());
        list.sort(Comparator.comparing(Bus::getBusId));
        return list;
    }

    public List<Bus> sortedByDeparture() {
        List<Bus> list = new ArrayList<>(buses.values());
        list.sort(Comparator.comparingInt(Bus::getDepartureMinutes));
        return list;
    }

    public List<Bus> sortedByFare() {
        List<Bus> list = new ArrayList<>(buses.values());
        list.sort(Comparator.comparingDouble(Bus::getFare));
        return list;
    }

    /** Linear search on the bus list by source and destination (case-insensitive). */
    public List<Bus> searchByRoute(String source, String destination) {
        List<Bus> result = new ArrayList<>();
        for (Bus b : sortedByDeparture()) {
            if (b.getSource().equalsIgnoreCase(source)
                    && b.getDestination().equalsIgnoreCase(destination)) {
                result.add(b);
            }
        }
        return result;
    }

    /** Binary search on the departure-sorted list; returns all buses leaving at that time. */
    public List<Bus> searchByDeparture(String hhmm) {
        List<Bus> sorted = sortedByDeparture();
        int target = Bus.parseTime(hhmm);
        int low = 0, high = sorted.size() - 1, found = -1;
        while (low <= high) {
            int mid = (low + high) / 2;
            int value = sorted.get(mid).getDepartureMinutes();
            if (value == target) {
                found = mid;
                break;
            } else if (value < target) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        List<Bus> result = new ArrayList<>();
        if (found == -1) return result;
        int start = found;
        while (start > 0 && sorted.get(start - 1).getDepartureMinutes() == target) start--;
        for (int i = start; i < sorted.size() && sorted.get(i).getDepartureMinutes() == target; i++) {
            result.add(sorted.get(i));
        }
        return result;
    }

    // ------------------------------------------------------------- Booking

    /**
     * Books the lowest free seat. If the bus is full the passenger joins the waiting queue.
     * @return the booking, or null if the passenger was put on the waiting list
     */
    public Booking bookTicket(String busId, String passengerName) {
        Bus bus = buses.get(busId);
        if (bus == null) throw new IllegalArgumentException("No such bus: " + busId);

        int seat = bus.firstFreeSeat();
        if (seat == -1) {
            bus.getWaitingList().add(passengerName);
            return null;
        }
        Booking booking = createBooking(bus, passengerName, seat);
        undoStack.push(new Action("BOOK", booking));
        return booking;
    }

    /** Cancels a ticket, then gives the freed seat to the first waiting passenger (if any). */
    public String cancelTicket(int bookingId) {
        Booking booking = bookings.remove(bookingId);
        if (booking == null) return null;
        Bus bus = buses.get(booking.getBusId());
        bus.free(booking.getSeatNo());
        undoStack.push(new Action("CANCEL", booking));
        return promoteWaiting(bus);
    }

    /** Undoes the most recent booking or cancellation. */
    public String undoLast() {
        if (undoStack.isEmpty()) return "Nothing to undo.";
        Action action = undoStack.pop();
        Booking b = action.booking;
        Bus bus = buses.get(b.getBusId());
        if (bus == null) return "Cannot undo: bus no longer exists.";

        if (action.type.equals("BOOK")) {
            if (bookings.remove(b.getBookingId()) == null) return "Booking was already cancelled.";
            bus.free(b.getSeatNo());
            String promoted = promoteWaiting(bus);
            return "Undid booking #" + b.getBookingId() + "." + (promoted == null ? "" : " " + promoted);
        } else {
            if (!bus.isSeatFree(b.getSeatNo())) {
                return "Cannot undo cancellation: seat " + b.getSeatNo()
                        + " was already given to a waiting passenger.";
            }
            bookings.put(b.getBookingId(), b);
            bus.occupy(b);
            return "Restored booking #" + b.getBookingId() + " (seat " + b.getSeatNo() + ").";
        }
    }

    public Booking findBooking(int bookingId) {
        return bookings.get(bookingId);
    }

    public List<Booking> allBookings() {
        List<Booking> list = new ArrayList<>(bookings.values());
        list.sort(Comparator.comparingInt(Booking::getBookingId));
        return list;
    }

    // -------------------------------------------------------------- helpers

    private Booking createBooking(Bus bus, String passengerName, int seat) {
        Booking booking = new Booking(nextBookingId++, bus.getBusId(), passengerName, seat);
        bookings.put(booking.getBookingId(), booking);
        bus.occupy(booking);
        return booking;
    }

    /** Takes the first passenger from the waiting queue and books the free seat for them. */
    private String promoteWaiting(Bus bus) {
        if (bus.getWaitingList().isEmpty()) return null;
        int seat = bus.firstFreeSeat();
        if (seat == -1) return null;
        String name = bus.getWaitingList().poll();
        Booking b = createBooking(bus, name, seat);
        return "Waiting list: " + name + " now confirmed, " + b;
    }
}
