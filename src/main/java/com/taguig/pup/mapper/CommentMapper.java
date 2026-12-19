package com.taguig.pup.mapper;

import com.taguig.pup.model.CommentRow;
import com.taguig.pup.model.CommentWriteModel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CommentMapper {
    List<CommentRow> findByBlogId(@Param("blogId") Long blogId);

    CommentRow findById(@Param("id") Long id);

    int insert(CommentWriteModel comment);

    int deleteById(@Param("id") Long id);
}
