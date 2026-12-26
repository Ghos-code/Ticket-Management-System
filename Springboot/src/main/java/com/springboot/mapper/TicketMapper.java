package com.springboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.springboot.entity.Ticket;
import com.springboot.vo.TicketVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface TicketMapper extends BaseMapper<Ticket> {

    IPage<TicketVO> selectTicketPage(Page<TicketVO> page,
                                     @Param("status") String status,
                                     @Param("keyword") String keyword);

    List<Map<String, Object>> countByStatus();
}