package ui;

import dao.PlacementDAO;
import dao.RoomDAO;
import placement.PlacementFacade;
import placement.PlacementRecord;
import room.AbstractRoom;
import room.OzelOda;
import room.StandartOda;
import strategy.RoomSearchContext;
import strategy.SearchByBuildingStrategy;
import strategy.SearchByRoomNoStrategy;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class RoomPlacementFrame extends JFrame {
    private RoomDAO roomDAO;
    private PlacementDAO placementDAO;
    private PlacementFacade placementFacade;
    private RoomSearchContext searchContext;

    private DefaultTableModel roomTableModel;
    private JTextArea logArea;

    public RoomPlacementFrame(RoomDAO roomDAO, PlacementDAO placementDAO) {
        this.roomDAO = roomDAO;
        this.placementDAO = placementDAO;
        this.placementFacade = new PlacementFacade(roomDAO, placementDAO);
        this.searchContext = new RoomSearchContext();

        setTitle("Yurt Yonetimi - Oda ve Yerlestirme");
        setSize(900, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Personel (Oda & Yerlestirme)", createStaffPanel());
        tabbedPane.addTab("Ogrenci (Odam ve Oda Arkadaslarim)", createStudentPanel());

        add(tabbedPane);
        refreshRoomTable(roomDAO.getAllRooms());
    }

    private JPanel createStaffPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topForms = new JPanel(new GridLayout(1, 2, 10, 10));
        topForms.add(createAddRoomPanel());
        topForms.add(createPlacementPanel());

        JPanel centerPanel = new JPanel(new BorderLayout(5, 5));
        centerPanel.add(createSearchPanel(), BorderLayout.NORTH);

        roomTableModel = new DefaultTableModel(
                new String[]{"Oda No", "Tip", "Bina", "Kapasite", "Aktif Kisi", "Doluluk %", "Ozellikler"}, 0
        );
        JTable roomTable = new JTable(roomTableModel);
        centerPanel.add(new JScrollPane(roomTable), BorderLayout.CENTER);

        logArea = new JTextArea(5, 40);
        logArea.setEditable(false);
        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        bottomPanel.add(new JLabel("Islem Sonuclari / Mesajlar:"), BorderLayout.NORTH);
        bottomPanel.add(new JScrollPane(logArea), BorderLayout.CENTER);

        mainPanel.add(topForms, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        return mainPanel;
    }

    private JPanel createAddRoomPanel() {
        JPanel panel = new JPanel(new GridLayout(6, 2, 5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Yeni Oda Ekle"));

        JTextField txtOdaNo = new JTextField();
        JComboBox<String> cmbType = new JComboBox<>(new String[]{"Standart Oda", "Ozel Oda"});
        JTextField txtBina = new JTextField();
        JTextField txtKapasite = new JTextField();
        JTextField txtOzellik = new JTextField();
        JButton btnAdd = new JButton("Oda Ekle");

        panel.add(new JLabel("Oda No:"));
        panel.add(txtOdaNo);
        panel.add(new JLabel("Oda Tipi:"));
        panel.add(cmbType);
        panel.add(new JLabel("Bina:"));
        panel.add(txtBina);
        panel.add(new JLabel("Kapasite:"));
        panel.add(txtKapasite);
        panel.add(new JLabel("Ozellikler:"));
        panel.add(txtOzellik);
        panel.add(new JLabel(""));
        panel.add(btnAdd);

        btnAdd.addActionListener(e -> {
            try {
                String odaNo = txtOdaNo.getText().trim();
                String bina = txtBina.getText().trim();
                int kapasite = Integer.parseInt(txtKapasite.getText().trim());
                String ozellik = txtOzellik.getText().trim();
                String tip = (String) cmbType.getSelectedItem();

                if (odaNo.isEmpty() || bina.isEmpty() || kapasite <= 0) {
                    appendLog("Hata: Gecerli oda no, bina ve kapasite giriniz.");
                    return;
                }

                AbstractRoom room = "Ozel Oda".equals(tip)
                        ? new OzelOda(odaNo, bina, kapasite, ozellik)
                        : new StandartOda(odaNo, bina, kapasite, ozellik);

                roomDAO.addRoom(room);
                refreshRoomTable(roomDAO.getAllRooms());
                appendLog("Basarili: Oda eklendi -> " + odaNo);
                txtOdaNo.setText("");
                txtBina.setText("");
                txtKapasite.setText("");
                txtOzellik.setText("");
            } catch (NumberFormatException ex) {
                appendLog("Hata: Kapasite sayisal olmalidir.");
            } catch (IllegalArgumentException ex) {
                appendLog("Hata: " + ex.getMessage());
            }
        });

        return panel;
    }

    private JPanel createPlacementPanel() {
        JPanel panel = new JPanel(new GridLayout(6, 2, 5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Ogrenci Yerlestir / Oda Degistir"));

        JTextField txtStudentNo = new JTextField();
        JTextField txtStudentName = new JTextField();
        JTextField txtTargetRoomNo = new JTextField();
        JTextField txtStartDate = new JTextField("2026-10-01");
        JTextField txtEndDate = new JTextField("2027-06-30");

        JButton btnPlace = new JButton("Yerlestir");
        JButton btnChange = new JButton("Oda Degistir");

        panel.add(new JLabel("Ogrenci No:"));
        panel.add(txtStudentNo);
        panel.add(new JLabel("Ogrenci Ad Soyad:"));
        panel.add(txtStudentName);
        panel.add(new JLabel("Hedef Oda No:"));
        panel.add(txtTargetRoomNo);
        panel.add(new JLabel("Baslangic / Bitis:"));

        JPanel datePanel = new JPanel(new GridLayout(1, 2, 4, 0));
        datePanel.add(txtStartDate);
        datePanel.add(txtEndDate);
        panel.add(datePanel);

        panel.add(btnPlace);
        panel.add(btnChange);

        btnPlace.addActionListener(e -> {
            String msg = placementFacade.placeStudent(
                    txtStudentNo.getText().trim(),
                    txtStudentName.getText().trim(),
                    txtTargetRoomNo.getText().trim(),
                    txtStartDate.getText().trim(),
                    txtEndDate.getText().trim()
            );
            appendLog(msg);
            refreshRoomTable(roomDAO.getAllRooms());
        });

        btnChange.addActionListener(e -> {
            String msg = placementFacade.changeRoom(
                    txtStudentNo.getText().trim(),
                    txtTargetRoomNo.getText().trim(),
                    txtStartDate.getText().trim(),
                    txtEndDate.getText().trim()
            );
            appendLog(msg);
            refreshRoomTable(roomDAO.getAllRooms());
        });

        return panel;
    }

    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JComboBox<String> cmbCriteria = new JComboBox<>(new String[]{"Oda No", "Bina"});
        JTextField txtKeyword = new JTextField(15);
        JButton btnSearch = new JButton("Ara");
        JButton btnReset = new JButton("Tumunu Goster");

        panel.add(new JLabel("Arama Kriteri:"));
        panel.add(cmbCriteria);
        panel.add(txtKeyword);
        panel.add(btnSearch);
        panel.add(btnReset);

        btnSearch.addActionListener(e -> {
            String selected = (String) cmbCriteria.getSelectedItem();
            if ("Bina".equals(selected)) {
                searchContext.setStrategy(new SearchByBuildingStrategy());
            } else {
                searchContext.setStrategy(new SearchByRoomNoStrategy());
            }
            List<AbstractRoom> results = searchContext.executeSearch(roomDAO.getAllRooms(), txtKeyword.getText());
            refreshRoomTable(results);
        });

        btnReset.addActionListener(e -> {
            txtKeyword.setText("");
            refreshRoomTable(roomDAO.getAllRooms());
        });

        return panel;
    }

    private JPanel createStudentPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField txtRoomNo = new JTextField(12);
        JButton btnShow = new JButton("Odam ve Arkadaslarimi Getir");
        top.add(new JLabel("Oda Numaraniz:"));
        top.add(txtRoomNo);
        top.add(btnShow);

        JTextArea studentInfoArea = new JTextArea();
        studentInfoArea.setEditable(false);

        btnShow.addActionListener(e -> {
            String roomNo = txtRoomNo.getText().trim();
            AbstractRoom room = roomDAO.findByRoomNo(roomNo);
            if (room == null) {
                studentInfoArea.setText("Oda bulunamadi: " + roomNo);
                return;
            }

            List<PlacementRecord> mates = placementFacade.getRoommates(roomNo);
            StringBuilder sb = new StringBuilder();
            sb.append("Oda Bilgisi: ").append(room).append("\n");
            sb.append("Doluluk: %").append(placementFacade.getRoomOccupancyPercent(roomNo)).append("\n\n");
            sb.append("Oda Arkadaslari (Aktif Kalanlar):\n");

            if (mates.isEmpty()) {
                sb.append("- Su an odada aktif kalan ogrenci yok.\n");
            } else {
                for (PlacementRecord r : mates) {
                    sb.append("- ").append(r.getStudentName())
                            .append(" (No: ").append(r.getStudentNo()).append(")")
                            .append(" | Tarih: ").append(r.getStartDate()).append(" - ").append(r.getEndDate())
                            .append("\n");
                }
            }
            studentInfoArea.setText(sb.toString());
        });

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(studentInfoArea), BorderLayout.CENTER);
        return panel;
    }

    private void refreshRoomTable(List<AbstractRoom> rooms) {
        roomTableModel.setRowCount(0);
        for (AbstractRoom r : rooms) {
            int activeCount = placementFacade.getActiveOccupantCount(r);
            int percent = placementFacade.getRoomOccupancyPercent(r.getOdaNo());
            roomTableModel.addRow(new Object[]{
                    r.getOdaNo(),
                    r.getRoomType(),
                    r.getBina(),
                    r.getKapasite(),
                    activeCount,
                    "%" + percent,
                    r.getOzellikler()
            });
        }
    }

    private void appendLog(String msg) {
        logArea.append(msg + "\n");
    }
}