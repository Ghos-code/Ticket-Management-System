package com.springboot.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class TicketCreateDTO {
    @NotBlank(message = "工单标题不能为空")
    @Size(min = 2,max = 50,message = "标题长度需在2~50字之间")
    private String title;

    @NotBlank(message = "故障内容不能为空")
    private String content;
    @NotBlank(message = "种类不能为空")
    private String category;

    @Positive(message = "创建人ID必须大于零")
    @NotNull(message = "创建人ID不能为空")
    private Long creatorId;
}
