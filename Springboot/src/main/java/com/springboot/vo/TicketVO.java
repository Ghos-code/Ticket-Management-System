package com.springboot.vo;

import com.springboot.entity.Ticket;
import com.springboot.dto.TicketCreateDTO;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TicketVO {
    private Long id;
    private String ticketNum;
    private String category;
    private String title;
    private String content;
    private String status;
    private Integer version;
    private Long creatorId;
    private Long assigneeId;
    private String creatorName;
    private String assigneeName;
    private LocalDateTime createTime;


    public static TicketVO from(Ticket ticket) {
        TicketVO vo = new TicketVO();
        vo.setId(ticket.getId());
        vo.setTicketNum(ticket.getTicketNum());
        vo.setStatus(ticket.getStatus());
        vo.setVersion(ticket.getVersion());
        vo.setTitle(ticket.getTitle());
        vo.setCategory(ticket.getCategory());
        vo.setContent(ticket.getContent());
        vo.setCreatorId(ticket.getCreatorId());
        vo.setAssigneeId(ticket.getAssigneeId());
        vo.setCreateTime(ticket.getCreatedTime());
        return vo;
    }

}
