package com.springboot.service.impl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.springboot.dto.TicketCreateDTO;
import com.springboot.entity.Ticket;
import com.springboot.exception.BusinessException;
import com.springboot.exception.ErrorCode;
import com.springboot.mapper.TicketMapper;
import com.springboot.service.TicketService;
import com.springboot.vo.TicketVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@Service
@RequiredArgsConstructor
public class TicketServiceImpl implements TicketService {

    private final TicketMapper ticketMapper;

    @Override
    public IPage<TicketVO> listTickets(int pageNum, int pageSize, String status, String keyword) {
        Page<TicketVO> page = new Page<>(pageNum, pageSize);
        return ticketMapper.selectTicketPage(page, status, keyword);
    }

    @Override
    public TicketVO createTicket(TicketCreateDTO dto) {
        String date = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE); // 例如 20261221
        int random = ThreadLocalRandom.current().nextInt(1000, 10000);
        Ticket ticket = new Ticket();
        ticket.setTitle(dto.getTitle());
        ticket.setTicketNum("TK-" + date + "-" + random);
        ticket.setContent(dto.getContent());
        ticket.setCategory(dto.getCategory());
        ticket.setCreatorId(dto.getCreatorId());
        ticket.setStatus("OPEN");
        ticket.setCreatedTime(LocalDateTime.now());
        ticket.setVersion(0);

        ticketMapper.insert(ticket);
        log.info("创建工单成功, id={}, ticketNum={}", ticket.getId(), ticket.getTicketNum());
        return TicketVO.from(ticket);
    }

    @Override
    public TicketVO getTicketById(Long id) {
        Ticket ticket = ticketMapper.selectById(id);
        if (ticket == null) {
            throw new BusinessException(ErrorCode.TICKET_NOT_FOUND);
        }
        return TicketVO.from(ticket);
    }

    @Override
    public TicketVO updateTicketStatus(Long id, String status) {
        Ticket ticket = ticketMapper.selectById(id);
        if (ticket == null) {
            throw new BusinessException(ErrorCode.TICKET_NOT_FOUND);
        }
        ticket.setStatus(status);
        ticketMapper.updateById(ticket);
        log.info("更新工单状态成功, id={}, status={}", id, status);
        return TicketVO.from(ticket);
    }
    @Override
    public boolean deleteTicket(Long id) {
        int rows = ticketMapper.deleteById(id);
        if (rows == 0) {
            throw new BusinessException(ErrorCode.TICKET_NOT_FOUND);
        }
        log.info("删除工单成功, id={}", id);
        return true;
    }
}