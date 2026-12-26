package com.springboot.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.springboot.common.Result;
import com.springboot.dto.TicketCreateDTO;
import com.springboot.entity.Ticket;
import com.springboot.entity.TicketHistory;
import com.springboot.mapper.TicketDao;
import com.springboot.service.TicketService;
import com.springboot.vo.TicketVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/tickets")
@RequiredArgsConstructor
public class TicketController {
    private final TicketService ticketService;

    @PostMapping
    public Result<TicketVO> createTicket(@Valid @RequestBody TicketCreateDTO dto){
        return Result.success(ticketService.createTicket(dto));
    }
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStatusStats(){
        return Result.success(ticketService.getStatusStats());
    }
    @GetMapping("/{id}")
    public Result<TicketVO> getTicketById(@PathVariable Long id){
        TicketVO vo = ticketService.getTicketById(id);
        if(vo == null){
            return Result.fail(404,"工单不存在");
        }
        return Result.success(vo);
    }
    @GetMapping
    public Result<IPage<TicketVO>> listTickets(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {
        return Result.success(ticketService.listTickets(pageNum, pageSize, status, keyword));
    }
    @GetMapping("/{id}/history")
    public Result<List<TicketHistory>> getTicketHistory(@PathVariable Long id){
        return Result.success(ticketService.getTicketHistory(id));
    }
    @PatchMapping("{id}/status")
    public Result<TicketVO> updateTicket(
            @PathVariable Long id,
            @RequestParam String status){
        TicketVO vo = ticketService.updateTicketStatus(id,status);
        if(vo == null){
            return Result.fail(404,"工单不存在，修改失败");
        }
        return Result.success(vo);
    }
    @PatchMapping("{id}/assign")
    public Result<TicketVO> updateTicketStatus(
            @PathVariable Long id,
            @RequestParam Long assigneeId){
        return Result.success(ticketService.assignTicket(id, assigneeId));
    }
    @DeleteMapping("/{id}")
    public Result<Void> deleteTicket(@PathVariable Long id){
        boolean deleted = ticketService.deleteTicket(id);
        if(!deleted){
            return Result.fail(404,"工单不存在，删除失败");
        }
        return Result.success();
    }

}
