import java.io.*;
import java.util.*;

class Room {
    int roomId;
    String category; // Standard, Deluxe, Suite
    double price;
    boolean isAvailable;

    public Room(int roomId, String category, double price) {
        this.roomId = roomId;
        this.category = category;
        this.price = price;
        this.isAvailable = true;
    }
}

class Reservation {
    int reservationId;
    String customerName;
    Room room;
    boolean paymentStatus;

    public Reservation(int reservationId, String customerName, Room room) {
        this.reservationId = reservationId;
        this.customerName = customerName;
        this.room = room;
        this.paymentStatus = false;
    }
}

class Hotel {
    String name;
    List<Room> rooms;
    List<Reservation> reservations;

    public Hotel(String name) {
        this.name = name;
        this.rooms = new ArrayList<>();
        this.reservations = new ArrayList<>();
    }

    public void addRoom(Room room) {
        rooms.add(room);
    }

    public List<Room> searchRooms(String category) {
        List<Room> availableRooms = new ArrayList<>();
        for (Room room : rooms) {
            if (room.isAvailable && (category == null || room.category.equalsIgnoreCase(category))) {
                availableRooms.add(room);
            }
        }
        return availableRooms;
    }

    public Reservation bookRoom(String customerName, int roomId) {
        for (Room room : rooms) {
            if (room.roomId == roomId && room.isAvailable) {
                Reservation reservation = new Reservation(reservations.size() + 1, customerName, room);
                room.isAvailable = false;
                reservations.add(reservation);
                saveData();
                return reservation;
            }
        }
        return null;
    }

    public boolean cancelReservation(int reservationId) {
        for (Reservation res : reservations) {
            if (res.reservationId == reservationId) {
                res.room.isAvailable = true;
                reservations.remove(res);
                saveData();
                return true;
            }
        }
        return false;
    }

    public boolean simulatePayment(int reservationId) {
        for (Reservation res : reservations) {
            if (res.reservationId == reservationId) {
                res.paymentStatus = true;
                saveData();
                return true;
            }
        }
        return false;
    }

    public void viewBookingDetails(int reservationId) {
        for (Reservation res : reservations) {
            if (res.reservationId == reservationId) {
                System.out.println("Reservation ID: " + res.reservationId);
                System.out.println("Customer: " + res.customerName);
                System.out.println("Room ID: " + res.room.roomId);
                System.out.println("Category: " + res.room.category);
                System.out.println("Price: " + res.room.price);
                System.out.println("Payment Status: " + (res.paymentStatus ? "Paid" : "Pending"));
                return;
            }
        }
        System.out.println("Reservation not found.");
    }

    public void saveData() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("hotel_data.ser"))) {
            out.writeObject(rooms);
            out.writeObject(reservations);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    public void loadData() {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("hotel_data.ser"))) {
            rooms = (List<Room>) in.readObject();
            reservations = (List<Reservation>) in.readObject();
        } catch (Exception e) {
            rooms = new ArrayList<>();
            reservations = new ArrayList<>();
        }
    }
}

public class HotelReservationSystem {
    public static void main(String[] args) {
        Hotel hotel = new Hotel("Grand Palace");
        hotel.loadData();

        
        hotel.addRoom(new Room(101, "Standard", 1000));
        hotel.addRoom(new Room(102, "Deluxe", 2000));
        hotel.addRoom(new Room(103, "Suite", 5000));

        
        System.out.println("Available Deluxe Rooms:");
        for (Room r : hotel.searchRooms("Deluxe")) {
            System.out.println("Room ID: " + r.roomId + " Price: " + r.price);
        }

        
        Reservation res = hotel.bookRoom("Asineth", 102);
        if (res != null) {
            System.out.println("Booked Reservation ID: " + res.reservationId);
            hotel.viewBookingDetails(res.reservationId);
        }

        
        hotel.simulatePayment(res.reservationId);
        hotel.viewBookingDetails(res.reservationId);

        
        hotel.cancelReservation(res.reservationId);
        System.out.println("Reservation cancelled.");
    }
}