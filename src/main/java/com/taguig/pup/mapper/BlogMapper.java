package com.taguig.pup.mapper;

import com.taguig.pup.model.BlogDetailRow;
import com.taguig.pup.model.BlogListRow;
import com.taguig.pup.model.BlogWriteModel;
import com.taguig.pup.model.TrashBlogRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface BlogMapper {
    List<BlogListRow> findActivePage(@Param("q") String q,
                                     @Param("authorId") Long authorId,
                                     @Param("categoryId") Long categoryId,
                                     @Param("tagId") Long tagId,
                                     @Param("limit") int limit,
                                     @Param("offset") int offset);

    long countActive(@Param("q") String q,
                     @Param("authorId") Long authorId,
                     @Param("categoryId") Long categoryId,
                     @Param("tagId") Long tagId);

    BlogDetailRow findActiveById(@Param("id") Long id);

    BlogDetailRow findDeletedById(@Param("id") Long id);

    List<TrashBlogRow> findDeletedBlogs();

    int insert(BlogWriteModel blog);

    int update(BlogWriteModel blog);

    int softDelete(@Param("id") Long id);

    int restore(@Param("id") Long id);

    int deletePermanently(@Param("id") Long id);
}
