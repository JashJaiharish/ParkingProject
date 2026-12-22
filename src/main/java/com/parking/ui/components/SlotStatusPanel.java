package com.parking.ui.components;

import com.parking.model.ParkingSlot;
import com.parking.service.SlotService;
import com.parking.util.Constants;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * SlotStatusPanel displays a visual grid of parking slots with their status
 */
public class SlotStatusPanel extends JPanel {
    private SlotService slotService;
    private Map<Integer, SlotButton> slotButtons;
    private static final int SLOT_SIZE = 60;
    private static final int PADDING = 5;

    public SlotStatusPanel() {
        this.slotService = new SlotService();
        this.slotButtons = new HashMap<>();
        initializeUI();
        try {
            updateSlots();
        } catch (SQLException ex) {
            // Show placeholder error label on failure to load slots initially
            removeAll();
            JLabel errorLabel = new JLabel("Error loading slots: " + ex.getMessage());
            errorLabel.setForeground(Color.RED);
            add(errorLabel);
        }
    }

    /**
     * Initializes the UI with slot grids for both zones
     */
    private void initializeUI() {
        setLayout(new GridLayout(2, 1, 10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setBackground(Color.WHITE);

        // Car Zone Panel (5 rows x 6 columns)
        JPanel carPanel = createZonePanel("CAR ZONE (5×6)", Constants.ZONE_CAR);
        add(carPanel);

        // Bike Zone Panel (4 rows x 5 columns)
        JPanel bikePanel = createZonePanel("BIKE ZONE (4×5)", Constants.ZONE_BIKE);
        add(bikePanel);
    }

    /**
     * Creates a zone panel with slot grid
     */
    private JPanel createZonePanel(String zoneName, String zone) {
        JPanel panel = new JPanel();
        panel.setBorder(BorderFactory.createTitledBorder(zoneName));
        panel.setLayout(new FlowLayout(FlowLayout.LEFT, PADDING, PADDING));

        try {
            List<ParkingSlot> slots = slotService.getAllSlotsByZone(zone);

            for (ParkingSlot slot : slots) {
                SlotButton button = new SlotButton(slot);
                slotButtons.put(slot.getSlotId(), button);
                panel.add(button);
            }
        } catch (SQLException ex) {
            JLabel errorLabel = new JLabel("Error loading slots: " + ex.getMessage());
            errorLabel.setForeground(Color.RED);
            panel.add(errorLabel);
        }

        return panel;
    }

    /**
     * Updates all slot statuses
     */
    public void updateSlots() throws SQLException {
        List<ParkingSlot> allSlots = slotService.getAllSlots();

        for (ParkingSlot slot : allSlots) {
            SlotButton button = slotButtons.get(slot.getSlotId());
            if (button != null) {
                button.updateStatus(slot.getStatus());
            }
        }
    }

    /**
     * Inner class for individual slot button
     */
    private static class SlotButton extends JButton {
        private ParkingSlot slot;
        private Color availableColor = new Color(76, 175, 80);  // Green
        private Color occupiedColor = new Color(244, 67, 54);   // Red
        private Color reservedColor = new Color(255, 193, 7);   // Yellow

        public SlotButton(ParkingSlot slot) {
            this.slot = slot;
            setPreferredSize(new Dimension(SLOT_SIZE, SLOT_SIZE));
            setText(slot.getSlotNumber());
            setFont(new Font("Arial", Font.BOLD, 12));
            setFocusPainted(false);
            updateStatus(slot.getStatus());

            // Add tooltip showing slot details
            setToolTipText(String.format("Slot: %s | Zone: %s | Status: %s",
                slot.getSlotNumber(), slot.getZone(), slot.getStatus()));
        }

        /**
         * Updates the button appearance based on slot status
         */
        public void updateStatus(String status) {
            slot.setStatus(status);

            switch (status) {
                case "AVAILABLE":
                    setBackground(availableColor);
                    setForeground(Color.WHITE);
                    setEnabled(true);
                    break;
                case "OCCUPIED":
                    setBackground(occupiedColor);
                    setForeground(Color.WHITE);
                    setEnabled(false);
                    break;
                case "RESERVED":
                    setBackground(reservedColor);
                    setForeground(Color.BLACK);
                    setEnabled(false);
                    break;
                default:
                    setBackground(availableColor);
                    setForeground(Color.WHITE);
            }

            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            // Draw border for visual separation
            g.setColor(Color.DARK_GRAY);
            g.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
        }
    }
}
