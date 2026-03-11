package com.singer.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.singer.entity.User;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户Mapper
 *
 * @author Singer System
 * @date 2025-01-04
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    @Select("SELECT * FROM `user` WHERE id = #{id} LIMIT 1")
    User selectByIdAnyStatus(@Param("id") Long id);

    @Select("SELECT * FROM `user` WHERE username = #{username} LIMIT 1")
    User selectByUsernameAnyStatus(@Param("username") String username);

    @Select("SELECT * FROM `user` WHERE email = #{email} LIMIT 1")
    User selectByEmailAnyStatus(@Param("email") String email);

    @Select("SELECT * FROM `user` WHERE (username = #{identity} OR email = #{identity}) LIMIT 1")
    User selectByIdentityAnyStatus(@Param("identity") String identity);

    @Select({
            "<script>",
            "SELECT * FROM `user`",
            "<where>",
            "<if test='keyword != null and keyword != \"\"'>",
            "(username LIKE CONCAT('%', #{keyword}, '%') OR email LIKE CONCAT('%', #{keyword}, '%'))",
            "</if>",
            "</where>",
            "ORDER BY create_time DESC",
            "LIMIT #{limit} OFFSET #{offset}",
            "</script>"
    })
    List<User> listUsersAnyStatus(@Param("keyword") String keyword,
                                  @Param("limit") Long limit,
                                  @Param("offset") Long offset);

    @Select({
            "<script>",
            "SELECT COUNT(*) FROM `user`",
            "<where>",
            "<if test='keyword != null and keyword != \"\"'>",
            "(username LIKE CONCAT('%', #{keyword}, '%') OR email LIKE CONCAT('%', #{keyword}, '%'))",
            "</if>",
            "</where>",
            "</script>"
    })
    Long countUsersAnyStatus(@Param("keyword") String keyword);

    @Select("SELECT COUNT(*) FROM `user`")
    Long countAllUsers();

    @Select("SELECT COUNT(*) FROM `user` WHERE create_time >= #{start}")
    Long countUsersCreatedAfter(@Param("start") LocalDateTime start);

    @Update("UPDATE `user` SET status = #{status}, update_time = NOW() WHERE id = #{id}")
    int updateStatusDirect(@Param("id") Long id, @Param("status") Integer status);
}

