# Bus Management System (Java DSA Mini Project)

A bus management system built to show how core data structures solve a real problem.

| Data structure | Used for |
| --- | --- |
| HashMap | Bus ID to bus, booking ID to booking (O(1) lookup) |
| ArrayList | Sorted views of buses |
| Queue | Waiting list when a bus is full (first come, first served) |
| Stack | Undo the last booking or cancellation |
| Sorting + Binary Search | Buses by departure time or fare |

## Features
- Add, remove and view buses
- Search by route, sort by time or fare, binary search by departure time
- Book a ticket with automatic seat allocation
- Waiting list: a cancelled seat goes to the first waiting passenger
- Undo the last action

## Run the Java console app
```
javac *.java
java Main
```
Requires JDK 17 or later.

## Web demo (Safar)
`index.html` is a responsive website that runs the same logic in the browser (mobile and desktop).

**Passenger:** search with filters (route, time of day, bus type, highest fare, "leaving after" using binary search), choose seats on a bus floor plan, join a waiting list when a bus is full, view and print tickets, cancel tickets and undo the last action.

**Admin (demo PIN 1234):** overview with revenue and seat occupancy, add / edit / remove buses, search and cancel any booking, manage waiting lists, passenger list, activity log, CSV export and demo data reset.

## Files
- `Booking.java`, `Bus.java`, `BusService.java`, `Main.java`: the Java project
- `index.html`: web demo
