package com.springboot.service;

import com.springboot.vo.TicketVO;
import org.springframework.stereotype.Service;
import com.springboot.dto.TicketCreateDTO;

import java.util.List;

public interface TicketService {
    TicketVO createTicket(TicketCreateDTO dto);
    TicketVO updateTicketStatus(Long id,String status);
    TicketVO getTicketById(Long id);
    List<TicketVO> listTickets(String status,Integer page);
    boolean deleteTicket(Long id);
}
