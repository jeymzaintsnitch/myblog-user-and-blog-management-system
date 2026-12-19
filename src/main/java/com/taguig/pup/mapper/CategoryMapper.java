package com.taguig.pup.mapper;

import com.taguig.pup.model.LookupRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CategoryMapper {
    List<LookupRow> findAll();

    LookupRow findById(@Param("id") Long id);
}
