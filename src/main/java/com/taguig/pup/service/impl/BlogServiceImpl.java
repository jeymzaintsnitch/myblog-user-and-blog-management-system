package com.taguig.pup.service.impl;

import com.taguig.pup.dto.common.PageResponse;
import com.taguig.pup.dto.request.BlogRequest;
import com.taguig.pup.dto.response.BlogListResponse;
import com.taguig.pup.dto.response.BlogResponse;
import com.taguig.pup.dto.response.CategoryResponse;
import com.taguig.pup.dto.response.TagResponse;
import com.taguig.pup.dto.response.UserSummaryResponse;
import com.taguig.pup.exception.InvalidReferenceException;
import com.taguig.pup.exception.NotFoundException;
import com.taguig.pup.mapper.BlogMapper;
import com.taguig.pup.mapper.CategoryMapper;
import com.taguig.pup.mapper.TagMapper;
import com.taguig.pup.mapper.UserMapper;
import com.taguig.pup.model.BlogDetailRow;
import com.taguig.pup.model.BlogListRow;
import com.taguig.pup.model.BlogWriteModel;
import com.taguig.pup.service.BlogService;
import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

@Service
public class BlogServiceImpl implements BlogService {
    private static final int PAGE_SIZE = 9;

    private final BlogMapper blogMapper;
    private final UserMapper userMapper;
    private final CategoryMapper categoryMapper;
    private final TagMapper tagMapper;

    public BlogServiceImpl(final BlogMapper blogMapper,
                           final UserMapper userMapper,
                           final CategoryMapper categoryMapper,
                           final TagMapper tagMapper) {
        this.blogMapper = blogMapper;
        this.userMapper = userMapper;
        this.categoryMapper = categoryMapper;
        this.tagMapper = tagMapper;
    }

    @Override
    public PageResponse<BlogListResponse> findBlogs(final String query,
                                                    final Long authorId,
                                                    final Long categoryId,
                                                    final Long tagId,
                                                    final int page) {
        final int currentPage = safePage(page);
        final String normalizedQuery = query == null ? null : query.trim();
        final long totalItems = blogMapper.countActive(normalizedQuery, authorId, categoryId, tagId);
        final List<BlogListResponse> items = blogMapper.findActivePage(
                        normalizedQuery,
                        authorId,
                        categoryId,
                        tagId,
                        PAGE_SIZE,
                        offset(currentPage))
                .stream()
                .map(this::toListResponse)
                .toList();

        return new PageResponse<>(items, currentPage, totalPages(totalItems), totalItems);
    }

    @Override
    public BlogResponse getBlog(final Long id) {
        return toResponse(requireActiveBlog(id));
    }

    @Override
    @Transactional
    public BlogResponse createBlog(final BlogRequest request) {
        validateReferences(request);
        final List<Long> tagIds = normalizeTagIds(request.tagIds());

        final BlogWriteModel blog = new BlogWriteModel(
                request.userId(),
                request.categoryId(),
                request.title().trim(),
                normalizeNullable(request.description()),
                cleanBody(request.body()));
        blogMapper.insert(blog);
        replaceTags(blog.getId(), tagIds);
        return getBlog(blog.getId());
    }

    @Override
    @Transactional
    public BlogResponse updateBlog(final Long id, final BlogRequest request) {
        requireActiveBlog(id);
        validateReferences(request);
        final List<Long> tagIds = normalizeTagIds(request.tagIds());

        final BlogWriteModel blog = new BlogWriteModel(
                request.userId(),
                request.categoryId(),
                request.title().trim(),
                normalizeNullable(request.description()),
                cleanBody(request.body()));
        blog.setId(id);
        if (blogMapper.update(blog) == 0) {
            throw new NotFoundException("Blog not found: " + id);
        }
        replaceTags(id, tagIds);
        return getBlog(id);
    }

    @Override
    @Transactional
    public void softDeleteBlog(final Long id) {
        requireActiveBlog(id);
        if (blogMapper.softDelete(id) == 0) {
            throw new NotFoundException("Blog not found: " + id);
        }
    }

    private BlogDetailRow requireActiveBlog(final Long id) {
        final BlogDetailRow blog = blogMapper.findActiveById(id);
        if (blog == null) {
            throw new NotFoundException("Blog not found: " + id);
        }
        return blog;
    }

    private void validateReferences(final BlogRequest request) {
        if (userMapper.findActiveById(request.userId()) == null) {
            throw new InvalidReferenceException("userId", "Active author not found: " + request.userId());
        }
        if (request.categoryId() != null && categoryMapper.findById(request.categoryId()) == null) {
            throw new InvalidReferenceException("categoryId", "Category not found: " + request.categoryId());
        }
        validateTags(request.tagIds());
    }

    private void validateTags(final List<Long> tagIds) {
        final List<Long> normalizedIds = normalizeTagIds(tagIds);
        if (!normalizedIds.isEmpty() && tagMapper.countExisting(normalizedIds) != normalizedIds.size()) {
            throw new InvalidReferenceException("tagIds", "One or more tags were not found");
        }
    }

    private void replaceTags(final Long blogId, final List<Long> tagIds) {
        tagMapper.deleteBlogTags(blogId);
        if (!tagIds.isEmpty()) {
            tagMapper.insertBlogTags(blogId, tagIds);
        }
    }

    private BlogListResponse toListResponse(final BlogListRow blog) {
        return new BlogListResponse(
                blog.id(),
                blog.title(),
                blog.description(),
                new UserSummaryResponse(blog.userId(), blog.authorName()),
                category(blog.categoryId(), blog.categoryName()),
                blog.createdAt());
    }

    private BlogResponse toResponse(final BlogDetailRow blog) {
        final List<TagResponse> tags = tagMapper.findByBlogId(blog.id())
                .stream()
                .map(tag -> new TagResponse(tag.id(), tag.name()))
                .toList();
        return new BlogResponse(
                blog.id(),
                blog.title(),
                blog.description(),
                cleanBody(blog.body()),
                new UserSummaryResponse(blog.userId(), blog.authorName()),
                category(blog.categoryId(), blog.categoryName()),
                tags,
                blog.createdAt());
    }

    private static CategoryResponse category(final Long id, final String name) {
        return id == null ? null : new CategoryResponse(id, name);
    }

    private static String cleanBody(final String body) {
        final Safelist safelist = Safelist.relaxed()
                .addTags("s", "h1", "h2", "h3")
                .addAttributes("a", "target")
                .addProtocols("a", "href", "http", "https", "mailto");
        return Jsoup.clean(body, safelist);
    }

    private static List<Long> normalizeTagIds(final List<Long> tagIds) {
        if (tagIds == null) {
            return List.of();
        }
        return new ArrayList<>(new LinkedHashSet<>(tagIds));
    }

    private static String normalizeNullable(final String value) {
        if (value == null) {
            return null;
        }
        final String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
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
