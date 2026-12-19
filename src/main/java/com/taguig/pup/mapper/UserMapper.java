package com.taguig.pup.mapper;

import com.taguig.pup.model.TrashUserRow;
import com.taguig.pup.model.UserListRow;
import com.taguig.pup.model.UserRow;
import com.taguig.pup.model.UserWriteModel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserMapper {
    List<UserListRow> findActivePage(@Param("q") String q,
                                     @Param("statusId") Long statusId,
                                     @Param("limit") int limit,
                                     @Param("offset") int offset);

    long countActive(@Param("q") String q, @Param("statusId") Long statusId);

    UserListRow findActiveListRowById(@Param("id") Long id);

    UserRow findActiveById(@Param("id") Long id);

    UserRow findDeletedById(@Param("id") Long id);

    UserRow findByEmail(@Param("email") String email);

    List<UserRow> findActiveOptions();

    List<TrashUserRow> findDeletedUsers();

    int insert(UserWriteModel user);

    int update(UserWriteModel user);

    int softDelete(@Param("id") Long id);

    int restore(@Param("id") Long id);

    int deletePermanently(@Param("id") Long id);
}
