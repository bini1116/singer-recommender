package com.singer.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.time.LocalDate;

/**
 * 歌手DTO
 *
 * @author Singer System
 * @date 2025-01-04
 */
@Data
public class SingerDTO {
    
    @NotBlank(message = "歌手名称不能为空")
    private String name;
    
    private String avatar;
    
    private String photo;
    
    private String genre;
    
    private String country;
    
    private String description;
    
    private LocalDate birthDate;
    
    private String neteaseUrl;
    
    private String neteaseId;
    
    private String albums;
    
    private String songs;
    
}

