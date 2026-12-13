package dao;

import room.AbstractRoom;
import room.OzelOda;
import room.StandartOda;
import java.util.ArrayList;
import java.util.List;

public class RoomDAO {
    private List<AbstractRoom> rooms = new ArrayList<>();

    public void addRoom(AbstractRoom room) {
        if (findByRoomNo(room.getOdaNo()) != null) {
            throw new IllegalArgumentException("Bu oda numarasi zaten mevcut: " + room.getOdaNo());
        }
        rooms.add(room);
    }

    public List<AbstractRoom> getAllRooms() {
        return new ArrayList<>(rooms);
    }

    public AbstractRoom findByRoomNo(String roomNo) {
        for (AbstractRoom room : rooms) {
            if (room.getOdaNo().equalsIgnoreCase(roomNo.trim())) {
                return room;
            }
        }
        return null;
    }

    public boolean updateRoom(String roomNo, String newBina, int newKapasite, String newOzellikler) {
        AbstractRoom existing = findByRoomNo(roomNo);
        if (existing == null) {
            return false;
        }
        rooms.remove(existing);
        AbstractRoom updated;
        if ("Ozel Oda".equalsIgnoreCase(existing.getRoomType())) {
            updated = new OzelOda(existing.getOdaNo(), newBina, newKapasite, newOzellikler);
        } else {
            updated = new StandartOda(existing.getOdaNo(), newBina, newKapasite, newOzellikler);
        }
        rooms.add(updated);
        return true;
    }

    public boolean deleteRoom(String roomNo) {
        AbstractRoom existing = findByRoomNo(roomNo);
        if (existing == null) {
            return false;
        }
        return rooms.remove(existing);
    }
}