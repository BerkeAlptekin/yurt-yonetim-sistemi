package room;

import dao.PlacementDAO;
import dao.RoomDAO;
import room.OzelOda;
import room.StandartOda;
import ui.RoomPlacementFrame;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            RoomDAO roomDAO = new RoomDAO();
            PlacementDAO placementDAO = new PlacementDAO();

            roomDAO.addRoom(new StandartOda("101", "A Blok", 2, "Ranza, Masa"));
            roomDAO.addRoom(new StandartOda("102", "A Blok", 4, "Ranza, Dolap"));
            roomDAO.addRoom(new OzelOda("205", "B Blok", 1, "Banyo, Klima"));

            RoomPlacementFrame frame = new RoomPlacementFrame(roomDAO, placementDAO);
            frame.setVisible(true);
        });
    }
}