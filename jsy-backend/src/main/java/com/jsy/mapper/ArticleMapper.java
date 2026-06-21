package com.jsy.mapper;

import org.apache.ibatis.annotations.*;
import java.util.*;

@Mapper
public interface ArticleMapper {
    @Select("SELECT id, title, author, synopsis, content, cover_image AS coverImage, visit, status, create_time AS createTime FROM eb_article ORDER BY id DESC")
    List<Map<String, Object>> findAll();

    @Select("SELECT * FROM eb_article WHERE id = #{id}")
    Map<String, Object> findById(@Param("id") Integer id);

    @Insert("INSERT INTO eb_article (title, author, synopsis, content, cover_image, status) VALUES (#{title}, #{author}, #{synopsis}, #{content}, #{coverImage}, #{status})")
    int insert(Map<String, Object> article);

    @Update("UPDATE eb_article SET title=#{title}, author=#{author}, synopsis=#{synopsis}, content=#{content}, cover_image=#{coverImage}, status=#{status} WHERE id=#{id}")
    int update(Map<String, Object> article);

    @Delete("DELETE FROM eb_article WHERE id=#{id}")
    int delete(@Param("id") Integer id);
}
