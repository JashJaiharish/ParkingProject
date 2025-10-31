package com.parking.service;

import com.parking.model.Ticket;
import com.parking.repository.TicketRepository;
import com.parking.util.Constants;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * TicketService handles ticket generation and management
 */
public class TicketService {
    private final TicketRepository ticketRepository;
    private static final AtomicInteger ticketSequence = new AtomicInteger(1);

    public TicketService() {
        this.ticketRepository = new TicketRepository();
    }

    /**
     * Generates a unique ticket number
     * Format: TKT-YYYYMMDD-{sequence}
     * @return Generated ticket number
     */
    public String generateTicketNumber() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(Constants.TICKET_DATE_FORMAT);
        String datePart = now.format(formatter);

        int sequence = ticketSequence.getAndIncrement();
        // Reset sequence daily
        if (sequence > 99999) {
            ticketSequence.set(1);
            sequence = 1;
        }

        return String.format("%s-%s-%05d", Constants.TICKET_PREFIX, datePart, sequence);
    }

    /**
     * Creates a ticket for a vehicle
     * @param vehicleId Vehicle ID
     * @return Ticket number if successful, null otherwise
     */
    public String createTicket(int vehicleId) throws SQLException {
        String ticketNumber = generateTicketNumber();
        Ticket ticket = new Ticket(ticketNumber, vehicleId, LocalDateTime.now());

        int ticketId = ticketRepository.create(ticket);
        if (ticketId > 0) {
            return ticketNumber;
        }
        return null;
    }

    /**
     * Finds a ticket by ticket number
     * @param ticketNumber Ticket number to search for
     * @return Ticket object if found, null otherwise
     */
    public Ticket findByTicketNumber(String ticketNumber) throws SQLException {
        if (ticketNumber == null || ticketNumber.trim().isEmpty()) {
            return null;
        }
        return ticketRepository.findByTicketNumber(ticketNumber);
    }

    /**
     * Finds a ticket by vehicle ID
     * @param vehicleId Vehicle ID
     * @return Ticket object if found, null otherwise
     */
    public Ticket findByVehicleId(int vehicleId) throws SQLException {
        return ticketRepository.findByVehicleId(vehicleId);
    }

    /**
     * Marks a ticket as lost
     * @param ticketId Ticket ID
     * @return true if successful, false otherwise
     */
    public boolean markTicketAsLost(int ticketId) throws SQLException {
        Ticket ticket = ticketRepository.findById(ticketId);
        if (ticket == null) {
            return false;
        }
        ticket.setLost(true);
        return ticketRepository.update(ticket);
    }

    /**
     * Validates ticket format
     */
    public boolean isValidTicketFormat(String ticketNumber) {
        if (ticketNumber == null || ticketNumber.trim().isEmpty()) {
            return false;
        }
        // Format: TKT-YYYYMMDD-{sequence}
        return ticketNumber.matches("^TKT-\\d{8}-\\d{5}$");
    }
}
