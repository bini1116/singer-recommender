package com.singer.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.singer.common.PageInfo;
import com.singer.common.Result;
import com.singer.dto.SingerDTO;
import com.singer.service.SingerService;
import com.singer.vo.SingerVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

/**
 * 歌手Controller
 *
 * @author Singer System
 * @date 2025-01-04
 */
@RestController
@RequestMapping("/api/singers")
public class SingerController {
    
    @Autowired
    private SingerService singerService;
    
    /**
     * 获取歌手列表
     */
    @GetMapping
    public Result<PageInfo<SingerVO>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "12") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String genre,
            @RequestParam(defaultValue = "rating") String sortBy
    ) {
        IPage<SingerVO> singerPage = singerService.listSingers(page, size, keyword, genre, sortBy);
        return Result.success(PageInfo.of(singerPage));
    }

    /**
     * 随机获取歌手卡片（用于偏好建立）
     */
    @GetMapping("/random")
    public Result<java.util.List<SingerVO>> random(
            @RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(singerService.listRandomSingers(limit));
    }
    
    /**
     * 获取歌手详情
     */
    @GetMapping("/{id}")
    public Result<SingerVO> detail(@PathVariable Long id, HttpServletRequest request) {
        // 尝试获取用户ID（可能未登录）
        Long userId = (Long) request.getAttribute("userId");
        SingerVO singerVO = singerService.getSingerDetail(id, userId);
        return Result.success(singerVO);
    }
    
    /**
     * 添加歌手（管理员）
     */
    @PostMapping
    public Result<Void> add(@RequestBody @Valid SingerDTO singerDTO, HttpServletRequest request) {
        // 检查管理员权限
        String role = (String) request.getAttribute("role");
        if (!"ADMIN".equals(role)) {
            return Result.forbidden("无权限操作");
        }
        
        singerService.addSinger(singerDTO);
        return Result.success("添加成功", null);
    }
    
    /**
     * 更新歌手（管理员）
     */
    @PutMapping("/{id}")
    public Result<Void> update(
            @PathVariable Long id,
            @RequestBody @Valid SingerDTO singerDTO,
            HttpServletRequest request
    ) {
        // 检查管理员权限
        String role = (String) request.getAttribute("role");
        if (!"ADMIN".equals(role)) {
            return Result.forbidden("无权限操作");
        }
        
        singerService.updateSinger(id, singerDTO);
        return Result.success("更新成功", null);
    }
    
    /**
     * 删除歌手（管理员）
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        // 检查管理员权限
        String role = (String) request.getAttribute("role");
        if (!"ADMIN".equals(role)) {
            return Result.forbidden("无权限操作");
        }
        
        singerService.deleteSinger(id);
        return Result.success("删除成功", null);
    }
    
}

