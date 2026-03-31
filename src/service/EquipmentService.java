package service;

import dao.EquipmentDAO;
import model.Equipment;

import java.util.List;

public class EquipmentService {

    private EquipmentDAO dao = new EquipmentDAO();

    public boolean add(Equipment e) {
        if (e.getAvailableQuantity() > e.getTotalQuantity()) {
            System.out.println("Available > Total!");
            return false;
        }
        return dao.insert(e);
    }

    public List<Equipment> getAll() {
        return dao.getAll();
    }

    public Equipment find(int id) {
        return dao.findById(id);
    }

    public boolean update(Equipment e) {
        if (e.getAvailableQuantity() > e.getTotalQuantity()) {
            System.out.println("Invalid quantity!");
            return false;
        }
        return dao.update(e);
    }

    public boolean delete(int id) {
        return dao.delete(id);
    }

    public List<Equipment> search(String key) {
        return dao.search(key);
    }

    public boolean updateAvailableQuantity(int id, int newAvailableQuantity) {
        Equipment e = dao.findById(id);

        if (e == null) {
            System.out.println("Equipment not found!");
            return false;
        }

        if (newAvailableQuantity < 0 || newAvailableQuantity > e.getTotalQuantity()) {
            System.out.println("Available quantity is invalid!");
            return false;
        }

        e.setAvailableQuantity(newAvailableQuantity);
        return dao.update(e);
    }
}