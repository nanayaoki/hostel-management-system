package model;

public class Room {

    private int roomId;
    private String roomNo;
    private int capacity;

    // Constructor (without ID)
    public Room(String roomNo, int capacity) {
        this.roomNo = roomNo;
        this.capacity = capacity;
    }

    // Constructor (with ID)
    public Room(int roomId, String roomNo, int capacity) {
        this.roomId = roomId;
        this.roomNo = roomNo;
        this.capacity = capacity;
    }

    // Getters & Setters
    public int getRoomId() {
        return roomId;
    }

    public void setRoomId(int roomId) {
        this.roomId = roomId;
    }

    public String getRoomNo() {
        return roomNo;
    }

    public void setRoomNo(String roomNo) {
        this.roomNo = roomNo;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }
}