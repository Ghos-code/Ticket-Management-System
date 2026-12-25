package com.springboot.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.springboot.vo.TicketVO;
import org.springframework.stereotype.Service;
import com.springboot.dto.TicketCreateDTO;

import java.util.List;


public interface TicketService {
    TicketVO createTicket(TicketCreateDTO dto);
    TicketVO assignTicket(Long id,Long assigneeId);
    TicketVO updateTicketStatus(Long id,String status);
    TicketVO getTicketById(Long id);
    IPage<TicketVO> listTickets(int pageNum, int pageSize, String status, String keyword);
    boolean deleteTicket(Long id);
}
