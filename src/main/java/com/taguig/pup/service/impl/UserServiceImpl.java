package com.taguig.pup.service.impl;

import com.taguig.pup.dto.common.PageResponse;
import com.taguig.pup.dto.request.UserRequest;
import com.taguig.pup.dto.response.StatusResponse;
import com.taguig.pup.dto.response.UserOptionResponse;
import com.taguig.pup.dto.response.UserResponse;
import com.taguig.pup.exception.DuplicateEmailException;
import com.taguig.pup.exception.InvalidReferenceException;
import com.taguig.pup.exception.NotFoundException;
import com.taguig.pup.mapper.StatusMapper;
import com.taguig.pup.mapper.UserMapper;
import com.taguig.pup.model.UserListRow;
import com.taguig.pup.model.UserRow;
import com.taguig.pup.model.UserWriteModel;
import com.taguig.pup.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class UserServiceImpl implements UserService {
    private static final int PAGE_SIZE = 10;

    private final UserMapper userMapper;
    private final StatusMapper statusMapper;

    public UserServiceImpl(final UserMapper userMapper, final StatusMapper statusMapper) {
        this.userMapper = userMapper;
        this.statusMapper = statusMapper;
    }

    @Override
    public PageResponse<UserResponse> findUsers(final String query, final Long statusId, final int page) {
        final int currentPage = safePage(page);
        final String normalizedQuery = normalizeOptional(query);
        final long totalItems = userMapper.countActive(normalizedQuery, statusId);
        final List<UserResponse> items = userMapper.findActivePage(
                        normalizedQuery,
                        statusId,
                        PAGE_SIZE,
                        offset(currentPage))
                .stream()
                .map(this::toResponse)
                .toList();

        return new PageResponse<>(items, currentPage, totalPages(totalItems), totalItems);
    }

    @Override
    public UserResponse getUser(final Long id) {
        return toResponse(requireActiveListRow(id));
    }

    @Override
    @Transactional
    public UserResponse createUser(final UserRequest request) {
        final String email = normalizeEmail(request.email());
        ensureEmailAvailable(email, null);
        validateStatus(request.statusId());

        final UserWriteModel user = new UserWriteModel(
                request.name().trim(),
                email,
                request.statusId());
        userMapper.insert(user);
        return getUser(user.getId());
    }

    @Override
    @Transactional
    public UserResponse updateUser(final Long id, final UserRequest request) {
        requireActiveListRow(id);
        final String email = normalizeEmail(request.email());
        ensureEmailAvailable(email, id);
        validateStatus(request.statusId());

        final UserWriteModel user = new UserWriteModel(
                request.name().trim(),
                email,
                request.statusId());
        user.setId(id);
        if (userMapper.update(user) == 0) {
            throw new NotFoundException("User not found: " + id);
        }
        return getUser(id);
    }

    @Override
    public List<UserOptionResponse> findActiveOptions() {
        return userMapper.findActiveOptions()
                .stream()
                .map(user -> new UserOptionResponse(user.id(), user.name()))
                .toList();
    }

    @Override
    @Transactional
    public void softDeleteUser(final Long id) {
        requireActiveListRow(id);
        if (userMapper.softDelete(id) == 0) {
            throw new NotFoundException("User not found: " + id);
        }
    }

    private UserListRow requireActiveListRow(final Long id) {
        final UserListRow user = userMapper.findActiveListRowById(id);
        if (user == null) {
            throw new NotFoundException("User not found: " + id);
        }
        return user;
    }

    private void ensureEmailAvailable(final String email, final Long currentUserId) {
        final UserRow existing = userMapper.findByEmail(email);
        if (existing != null && !existing.id().equals(currentUserId)) {
            throw new DuplicateEmailException();
        }
    }

    private void validateStatus(final Long statusId) {
        if (statusId != null && statusMapper.findById(statusId) == null) {
            throw new InvalidReferenceException("statusId", "Status not found: " + statusId);
        }
    }

    private UserResponse toResponse(final UserListRow user) {
        final StatusResponse status = user.statusId() == null
                ? null
                : new StatusResponse(user.statusId(), user.statusName());
        return new UserResponse(
                user.id(),
                user.name(),
                user.email(),
                status,
                user.blogCount() == null ? 0 : user.blogCount(),
                user.createdAt());
    }

    private static String normalizeEmail(final String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static String normalizeOptional(final String value) {
        return value == null ? null : value.trim();
    }

    private static int safePage(final int page) {
        return Math.max(page, 1);
    }

    private static int offset(final int page) {
        return (page - 1) * PAGE_SIZE;
    }

    private static int totalPages(final long totalItems) {
        return (int) Math.ceil((double) totalItems / PAGE_SIZE);
    }
}
