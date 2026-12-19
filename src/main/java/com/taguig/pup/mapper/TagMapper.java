package com.taguig.pup.mapper;

import com.taguig.pup.model.LookupRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TagMapper {
    List<LookupRow> findAll();

    List<LookupRow> findByBlogId(@Param("blogId") Long blogId);

    long countExisting(@Param("tagIds") List<Long> tagIds);

    void insertBlogTags(@Param("blogId") Long blogId, @Param("tagIds") List<Long> tagIds);

    void deleteBlogTags(@Param("blogId") Long blogId);
}
