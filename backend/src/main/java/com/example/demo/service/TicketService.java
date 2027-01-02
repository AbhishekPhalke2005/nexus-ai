
package com.example.demo.service;

import com.example.demo.entity.Ticket;
import com.example.demo.repository.TicketRepository;

import org.springframework.stereotype.Service;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final GeminiService geminiService;
    private final ObjectMapper objectMapper;

    public TicketService(
            TicketRepository ticketRepository,
            GeminiService geminiService) {

        this.ticketRepository = ticketRepository;
        this.geminiService = geminiService;
        this.objectMapper = new ObjectMapper();
    }

    public Ticket createTicket(Ticket ticket) {

        // Step 1: Send complaint to Gemini
        String result = geminiService.analyzeComplaint(
                ticket.getDescription()
        );

        try {
            // Step 2: Read Gemini's JSON response
            JsonNode analysis = objectMapper.readTree(result);

            // Step 3: Assign AI-generated information
            ticket.setCategory(
                    analysis.path("category").asText()
            );

            ticket.setPriority(
                    analysis.path("priority").asText()
            );

            ticket.setReason(
                    analysis.path("reason").asText()
            );

            ticket.setSuggestedReply(
                    analysis.path("suggestedReply").asText()
            );

        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to process AI ticket analysis", e
            );
        }

        // Step 4: Save ticket with AI analysis in PostgreSQL
        return ticketRepository.save(ticket);
    }

    public List<Ticket> getAllTickets() {
        return ticketRepository.findAll();
    }

    public Ticket getTicketById(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Ticket not found: " + id));
    }

    public Ticket updateTicket(Long id, Ticket updatedTicket) {
        Ticket existingTicket = getTicketById(id);

        existingTicket.setTitle(updatedTicket.getTitle());
        existingTicket.setDescription(updatedTicket.getDescription());
        existingTicket.setPriority(updatedTicket.getPriority());
        existingTicket.setStatus(updatedTicket.getStatus());

        return ticketRepository.save(existingTicket);
    }

    public void deleteTicket(Long id) {
        Ticket existingTicket = getTicketById(id);
        ticketRepository.delete(existingTicket);
    }
}
