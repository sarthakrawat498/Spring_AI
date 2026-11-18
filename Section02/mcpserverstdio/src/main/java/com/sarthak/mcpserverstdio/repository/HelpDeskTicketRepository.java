package com.sarthak.mcpserverstdio.repository;

import com.sarthak.mcpserverstdio.entity.HelpDeskTicket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HelpDeskTicketRepository extends JpaRepository<HelpDeskTicket,Long> {
    List<HelpDeskTicket> findByUsername(String username);
}
