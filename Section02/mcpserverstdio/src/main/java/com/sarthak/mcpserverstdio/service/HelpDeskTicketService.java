package com.sarthak.mcpserverstdio.service;

import com.sarthak.mcpserverstdio.entity.HelpDeskTicket;
import com.sarthak.mcpserverstdio.model.TicketRequest;
import com.sarthak.mcpserverstdio.repository.HelpDeskTicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HelpDeskTicketService {
    private final HelpDeskTicketRepository helpDeskTicketRepository;

    public HelpDeskTicket createTicket(TicketRequest ticketInput){
        HelpDeskTicket ticket = HelpDeskTicket.builder()
                .issue(ticketInput.issue())
                .username(ticketInput.username())
                .status("OPEN")
                .createdAt(LocalDateTime.now())
                .eta(LocalDateTime.now().plusDays(7))
                .build();
        return helpDeskTicketRepository.save(ticket);
    }
    public List<HelpDeskTicket> getTicketsByUsername(String username){
        return helpDeskTicketRepository.findByUsername(username);
    }

}
