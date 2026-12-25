package com.springboot.enums;


import com.springboot.exception.BusinessException;
import com.springboot.exception.ErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TicketStatus {
     OPEN("待分配"),
     ASSIGNED("已指派"),
    IN_PROGRESS("处理中"),
    RESOLVED("已解决"),
    CLOSED("已关闭");
     private final String description;
     //状态校验是否允许状态流转
     public boolean canTransitTo(TicketStatus next) {
         if(next == null){
             return false;
         }
         return switch (this) {
             case OPEN -> next == ASSIGNED;
             case ASSIGNED -> next == IN_PROGRESS  || next == OPEN;
             case IN_PROGRESS -> next == RESOLVED  || next == ASSIGNED;
             case RESOLVED -> next == CLOSED || next == IN_PROGRESS;
             case CLOSED -> false;
         };
     }
     //将前端状态字符串安全转为枚举，避免非法值
     public static TicketStatus from(String status) {
         if(status==null  || status.isBlank()){
             throw new BusinessException(ErrorCode.INVALID_TICKET_STATUS);
         }
         try {
             return TicketStatus.valueOf(status.trim().toUpperCase());
         } catch (IllegalArgumentException e) {
             throw new BusinessException(ErrorCode.INVALID_TICKET_STATUS);
         }
     }
}
