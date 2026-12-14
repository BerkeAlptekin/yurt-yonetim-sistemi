package com.yurt.model;

/**
 * Yurt binası / blok bilgilerini (buildings tablosu) temsil eden model sınıfı.
 */
public class Building {

    private int id;
    private String name;
    private String code;
    private String address;
    private int floorCount;

    public Building(int id, String name, String code, String address, int floorCount) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.address = address;
        this.floorCount = floorCount;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public int getFloorCount() {
        return floorCount;
    }

    public void setFloorCount(int floorCount) {
        this.floorCount = floorCount;
    }

    @Override
    public String toString() {
        return code + " - " + name;
    }
}
