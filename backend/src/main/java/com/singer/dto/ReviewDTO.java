package com.singer.dto;

import lombok.Data;

import javax.validation.constraints.*;

/**
 * 评价DTO
 */
@Data
public class ReviewDTO {
    
    @NotNull(message = "歌手ID不能为空")
    private Long singerId;
    
    @NotNull(message = "评分不能为空")
    @Min(value = 1, message = "评分最低为1分")
    @Max(value = 5, message = "评分最高为5分")
    private Integer rating;
    
    @NotBlank(message = "评论内容不能为空")
    @Size(min = 5, max = 500, message = "评论内容长度必须在5-500字之间")
    private String content;
}

