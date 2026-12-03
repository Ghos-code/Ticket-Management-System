package com.springboot.Controller;

import com.springboot.DTO.UserDTO;
import com.springboot.common.Result;
import com.springboot.entity.Ticket;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/tickets")
public class TicketController {
    private final List<Ticket> fakeList = new ArrayList<>();
    private long nextId;
    @PostMapping
    public Result<Ticket> addTicket(@RequestBody Ticket ticket){
       ticket.setId(nextId++);
       ticket.setStatus("OPEN");
       fakeList.add(ticket);
       return Result.success(ticket);
    }
    @GetMapping("/{id}")
    public Result<Ticket> serachTicket(@PathVariable long id){
        for( Ticket ticket:fakeList) {
            if (ticket.getId().equals(id)) {
                return Result.success(ticket);
            }
        }
        return Result.fail(404, "表单不存在");
    }
    @GetMapping
    public Result<List<Ticket>> getticket(
            @RequestParam(required = false) String status,//status也可以为null
            @RequestParam(defaultValue = "1") Integer nextId){
        List<Ticket> tickets = new ArrayList<>();
        for( Ticket ticket:fakeList) {
            if (status == null || status.equals(ticket.getStatus())) {
                tickets.add(ticket);
            }
        }
        return Result.success(tickets);
    }
   @PatchMapping("/{id}/status")
    public Result<Ticket> updateTicket(
            @PathVariable long id,
            @RequestParam String status
   ){for(Ticket ticket:fakeList) {
       if (ticket.getId().equals(id)) {
           ticket.setStatus(status);
           return Result.success(ticket);
       }
   }
   return Result.fail(404,"表未找到，修改失败");
   }
    @DeleteMapping("/{id}")
    public Result<Ticket> deleteTicket(@PathVariable long id){
        for( Ticket ticket:fakeList) {
            if(ticket.getId().equals(id)){
                fakeList.remove(ticket);
                return Result.success(ticket);
            }
        }
        return Result.fail(404,"对应问题未找到,删除失败");
    }
}
