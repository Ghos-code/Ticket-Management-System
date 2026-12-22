package com.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor

@TableName("tickets")
public class Ticket {
    @TableId(type= IdType.AUTO)
    private Long id;
    private String ticketNum;
    private String category;
    private String title;
    private String content;
    private String status;
    private Integer version;
    private Long creatorId;
    private Long assigneeId;
    private LocalDateTime createdTime;
    private LocalDateTime updateTime;
}
