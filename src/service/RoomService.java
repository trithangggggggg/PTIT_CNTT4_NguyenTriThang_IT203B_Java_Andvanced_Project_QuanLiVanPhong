package service;

import dao.RoomDAO;
import model.Room;

import java.util.List;

public class RoomService {

    private RoomDAO roomDAO = new RoomDAO();

    public boolean addRoom(Room room) {
        // check trùng tên
        List<Room> list = roomDAO.getAllRooms();
        for (Room r : list) {
            if (r.getRoomName().equalsIgnoreCase(room.getRoomName())) {
                System.out.println("Ten phong da ton tai!");
                return false;
            }
        }

        return roomDAO.insertRoom(room);
    }

    public List<Room> getAllRooms() {
        return roomDAO.getAllRooms();
    }

    public Room findById(int id) {
        return roomDAO.findById(id);
    }

    public boolean updateRoom(Room room) {
        return roomDAO.updateRoom(room);
    }

    public boolean deleteRoom(int id) {
        return roomDAO.deleteRoom(id);
    }

    public List<Room> search(String keyword) {
        return roomDAO.searchByName(keyword);
    }
}