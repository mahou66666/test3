package edu.lab;

import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface UserMapper {
    @Select("SELECT id, username, nickname, email FROM sys_user ORDER BY id")
    List<User> findAll();

    @Select("SELECT id, username, nickname, email FROM sys_user WHERE id = #{id}")
    User findById(Long id);

    @Insert("INSERT INTO sys_user(username,nickname,email) VALUES(#{username},#{nickname},#{email})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    @Update("UPDATE sys_user SET username=#{username}, nickname=#{nickname}, email=#{email} WHERE id=#{id}")
    int update(User user);

    @Delete("DELETE FROM sys_user WHERE id=#{id}")
    int delete(Long id);
}
