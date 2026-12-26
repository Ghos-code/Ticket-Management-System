package com.springboot.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.springboot.entity.TicketHistory;
import com.springboot.vo.TicketVO;
import org.springframework.stereotype.Service;
import com.springboot.dto.TicketCreateDTO;

import java.util.List;
import java.util.Map;


public interface TicketService {
    TicketVO createTicket(TicketCreateDTO dto);
    TicketVO assignTicket(Long id,Long assigneeId);
    TicketVO updateTicketStatus(Long id,String status);
    TicketVO getTicketById(Long id);
    IPage<TicketVO> listTickets(int pageNum, int pageSize, String status, String keyword);
    Map<String, Object> getStatusStats();
    List<TicketHistory> getTicketHistory(Long id);
    boolean deleteTicket(Long id);
}
