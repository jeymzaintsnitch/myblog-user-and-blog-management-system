package com.taguig.pup.service;

import com.taguig.pup.dto.common.PageResponse;
import com.taguig.pup.dto.request.UserRequest;
import com.taguig.pup.dto.response.UserOptionResponse;
import com.taguig.pup.dto.response.UserResponse;

import java.util.List;

public interface UserService {
    PageResponse<UserResponse> findUsers(String query, Long statusId, int page);

    UserResponse getUser(Long id);

    UserResponse createUser(UserRequest request);

    UserResponse updateUser(Long id, UserRequest request);

    List<UserOptionResponse> findActiveOptions();

    void softDeleteUser(Long id);
}
