package com.springboot.service.impl;

import com.springboot.dto.TicketCreateDTO;
import com.springboot.entity.Ticket;
import com.springboot.exception.BusinessException;
import com.springboot.exception.ErrorCode;
import com.springboot.mapper.TicketDao;
import com.springboot.service.TicketService;
import com.springboot.vo.TicketVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Slf4j
@Service
@RequiredArgsConstructor
public class TicketServiceImpl implements TicketService {
    private final TicketDao ticketDao;
    @Override
    public TicketVO createTicket(TicketCreateDTO dto) {

        Ticket ticket = new Ticket();
        ticket.setTitle(dto.getTitle());
        ticket.setTicketNum("TK-" + System.currentTimeMillis());
        ticket.setContent(dto.getContent());
        ticket.setCategory(dto.getCategory());
        ticket.setCreatorId(dto.getCreatorId());
        ticket.setStatus("OPEN");
        ticket.setCreateTime(LocalDateTime.now());
        ticket.setUpdateTime(LocalDateTime.now());

        Ticket saved = ticketDao.save(ticket);
        log.info("创建工单成功, id={}, ticketNum={}", saved.getId(), saved.getTicketNum());
        return TicketVO.from(saved);
    }

    @Override
    public TicketVO getTicketById(Long id) {
        Ticket ticket = ticketDao.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.TICKET_NOT_FOUND));
        return TicketVO.from(ticket);
    }

    @Override
    public List<TicketVO> listTickets(String status, Integer page) {
        List<TicketVO> result = new ArrayList<>();
        for (Ticket ticket : ticketDao.findAll()) {
            if (status == null || status.equals(ticket.getStatus())) {
                result.add(TicketVO.from(ticket));
            }
        }
        return result;
    }

    @Override
    public TicketVO updateTicketStatus(Long id, String status) {
        Ticket ticket = ticketDao.findById(id).orElse(null);
        if (ticket == null) {
            return null;
        }
        ticket.setStatus(status);
        ticket.setUpdateTime(LocalDateTime.now());
        ticketDao.save(ticket);
        log.info("更新工单状态成功, id={}, status={}", id, status);
        return TicketVO.from(ticket);
    }

    @Override
    public boolean deleteTicket(Long id) {
        return ticketDao.deleteById(id);
    }
}