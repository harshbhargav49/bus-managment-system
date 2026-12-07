import java.util.List;
import java.util.Scanner;

/**
 * Console menu for the Bus Management System.
 * Compile:  javac *.java
 * Run:      java Main
 */
public class Main {

    private static final Scanner in = new Scanner(System.in);
    private static final BusService service = new BusService();

    public static void main(String[] args) {
        loadSampleData();
        while (true) {
            printMenu();
            int choice = readInt("Enter choice: ");
            System.out.println();
            switch (choice) {
                case 1: addBus(); break;
                case 2: removeBus(); break;
                case 3: printBuses(service.allBuses()); break;
                case 4: searchRoute(); break;
                case 5: System.out.println("Sorted by departure time:"); printBuses(service.sortedByDeparture()); break;
                case 6: System.out.println("Sorted by fare:"); printBuses(service.sortedByFare()); break;
                case 7: searchDeparture(); break;
                case 8: bookTicket(); break;
                case 9: cancelTicket(); break;
                case 10: System.out.println(service.undoLast()); break;
                case 11: viewBookings(); break;
                case 12: viewWaitingList(); break;
                case 0: System.out.println("Thank you. Goodbye!"); return;
                default: System.out.println("Invalid choice, try again.");
            }
            System.out.println();
        }
    }

    private static void printMenu() {
        System.out.println("========== BUS MANAGEMENT SYSTEM ==========");
        System.out.println(" 1. Add bus                 8. Book ticket");
        System.out.println(" 2. Remove bus              9. Cancel ticket");
        System.out.println(" 3. View all buses         10. Undo last action");
        System.out.println(" 4. Search by route        11. View all bookings");
        System.out.println(" 5. Sort by departure      12. View waiting list");
        System.out.println(" 6. Sort by fare");
        System.out.println(" 7. Search by time (binary search)");
        System.out.println(" 0. Exit");
        System.out.println("===========================================");
    }

    // ------------------------------------------------------------ actions

    private static void addBus() {
        String id = readLine("Bus ID: ");
        String name = readLine("Bus name: ");
        String src = readLine("Source: ");
        String dst = readLine("Destination: ");
        String time = readTime("Departure (HH:mm): ");
        double fare = readInt("Fare (Rs): ");
        int seats = readInt("Total seats: ");
        if (seats <= 0) {
            System.out.println("Seats must be at least 1.");
            return;
        }
        boolean ok = service.addBus(new Bus(id, name, src, dst, time, fare, seats));
        System.out.println(ok ? "Bus added." : "A bus with this ID already exists.");
    }

    private static void removeBus() {
        String id = readLine("Bus ID to remove: ");
        System.out.println(service.removeBus(id) ? "Bus removed." : "Bus not found.");
    }

    private static void searchRoute() {
        String src = readLine("From: ");
        String dst = readLine("To: ");
        List<Bus> result = service.searchByRoute(src, dst);
        if (result.isEmpty()) System.out.println("No buses on this route.");
        else printBuses(result);
    }

    private static void searchDeparture() {
        String time = readTime("Departure time (HH:mm): ");
        List<Bus> result = service.searchByDeparture(time);
        if (result.isEmpty()) System.out.println("No bus leaves at " + time + ".");
        else printBuses(result);
    }

    private static void bookTicket() {
        String id = readLine("Bus ID: ");
        Bus bus = service.getBus(id);
        if (bus == null) {
            System.out.println("Bus not found.");
            return;
        }
        String name = readLine("Passenger name: ");
        Booking b = service.bookTicket(id, name);
        if (b != null) {
            System.out.println("Ticket confirmed! " + b + " | Fare Rs." + (int) bus.getFare());
        } else {
            System.out.println("Bus is full. " + name + " added to the waiting list (position "
                    + bus.getWaitingList().size() + ").");
        }
    }

    private static void cancelTicket() {
        int id = readInt("Booking ID to cancel: ");
        if (service.findBooking(id) == null) {
            System.out.println("Booking not found.");
            return;
        }
        String promoted = service.cancelTicket(id);
        System.out.println("Ticket cancelled.");
        if (promoted != null) System.out.println(promoted);
    }

    private static void viewBookings() {
        List<Booking> list = service.allBookings();
        if (list.isEmpty()) System.out.println("No bookings yet.");
        for (Booking b : list) System.out.println(b);
    }

    private static void viewWaitingList() {
        String id = readLine("Bus ID: ");
        Bus bus = service.getBus(id);
        if (bus == null) {
            System.out.println("Bus not found.");
            return;
        }
        if (bus.getWaitingList().isEmpty()) System.out.println("Waiting list is empty.");
        int pos = 1;
        for (String name : bus.getWaitingList()) System.out.println(pos++ + ". " + name);
    }

    private static void printBuses(List<Bus> list) {
        if (list.isEmpty()) {
            System.out.println("No buses available.");
            return;
        }
        for (Bus b : list) System.out.println(b);
    }

    // ------------------------------------------------------------ input helpers

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return in.nextLine().trim();
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = in.nextLine().trim();
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }

    private static String readTime(String prompt) {
        while (true) {
            String s = readLine(prompt);
            if (s.matches("([01]?\\d|2[0-3]):[0-5]\\d")) return s;
            System.out.println("Use 24-hour format, for example 06:30 or 21:15.");
        }
    }

    private static void loadSampleData() {
        service.addBus(new Bus("B101", "Express Travels", "Mumbai", "Pune", "06:30", 450, 4));
        service.addBus(new Bus("B102", "Night Rider", "Mumbai", "Pune", "22:00", 600, 4));
        service.addBus(new Bus("B103", "City Link", "Pune", "Nashik", "09:15", 350, 3));
        service.addBus(new Bus("B104", "Coastal Cruiser", "Mumbai", "Goa", "18:45", 1200, 5));
    }
}
