package com.yhd.order_taking_system.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.pagehelper.PageHelper;
import com.yhd.order_taking_system.common.PageResult;
import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.mapper.ImageLibraryMapper;
import com.yhd.order_taking_system.mapper.OperationLocationMapper;
import com.yhd.order_taking_system.mapper.PostCommentMapper;
import com.yhd.order_taking_system.mapper.PostLikeMapper;
import com.yhd.order_taking_system.mapper.PostsMapper;
import com.yhd.order_taking_system.mapper.UserMapper;
import com.yhd.order_taking_system.pojo.dto.PostCommentCreateDto;
import com.yhd.order_taking_system.pojo.dto.UpLoadPostDto;
import com.yhd.order_taking_system.pojo.entity.ContentAudit;
import com.yhd.order_taking_system.pojo.entity.ImageLibrary;
import com.yhd.order_taking_system.pojo.entity.Post;
import com.yhd.order_taking_system.pojo.entity.PostComment;
import com.yhd.order_taking_system.pojo.entity.PostLike;
import com.yhd.order_taking_system.pojo.vo.PostCommentVo;
import com.yhd.order_taking_system.pojo.vo.PostDetailVo;
import com.yhd.order_taking_system.pojo.vo.PostItemVo;
import com.yhd.order_taking_system.pojo.vo.UploadImageFileVo;
import com.yhd.order_taking_system.service.PostService;
import com.yhd.order_taking_system.utils.UserContext;
import org.redisson.api.RBloomFilter;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.geo.Circle;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.Metrics;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.yhd.order_taking_system.utils.StaticUtil.CLIENT_USER_LOCATION_KEY;

@Service
public class PostServiceImpl implements PostService {
    private static final String POST_LIST_ID_PREFIX = "client:post:list:id";
    private static final String POST_HASH_PREFIX = "client:post:hash:";
    private static final String POST_DETAIL_ID_PREFIX = "client:post:detail:";
    private static final long CACHE_EXPIRE_TIME = 30L;
    private static final TypeReference<List<PostDetailVo.ImageInfo>> IMAGE_INFO_LIST_TYPE =
            new TypeReference<List<PostDetailVo.ImageInfo>>() {};

    @Autowired
    private PostsMapper postsMapper;

    @Autowired
    private ImageLibraryMapper imageLibraryMapper;

    @Autowired
    private PostLikeMapper postLikeMapper;

    @Autowired
    private PostCommentMapper postCommentMapper;

    @Autowired
    private RedissonClient redissonClient;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private RBloomFilter<String> postBloomFilter;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private OperationLocationMapper operationLocationMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public Result<PageResult<PostItemVo>> getPostList(Integer pageNum, Integer pageSize, Long operationLocationId) {
        String listKey = buildListKey(pageNum, pageSize, operationLocationId);
        List<Object> postIds = redisTemplate.opsForList().range(listKey, 0, -1);
        List<PostItemVo> postList = new ArrayList<>();
        long total;

        if (postIds == null || postIds.isEmpty()) {
            int offset = (pageNum - 1) * pageSize;
            postList = postsMapper.selectPostList(offset, pageSize, operationLocationId);
            total = postsMapper.countPosts(operationLocationId);
            cachePostList(listKey, postList);
        } else {
            for (Object idObj : postIds) {
                Long postId = Long.valueOf(String.valueOf(idObj));
                String hashKey = POST_HASH_PREFIX + postId;
                if (!Boolean.TRUE.equals(redisTemplate.hasKey(hashKey))) {
                    redisTemplate.delete(listKey);
                    return getPostList(pageNum, pageSize, operationLocationId);
                }
                postList.add(convertMapToPost(readStringMap(hashKey)));
            }
            Collections.reverse(postList);
            total = postsMapper.countPosts(operationLocationId);
        }

        fillLikedStatus(postList, UserContext.getUserId());
        return Result.success(PageResult.build(pageNum, pageSize, total, postList));
    }

    @Override
    public Result<PageResult<PostItemVo>> getPublisherPosts(Long userId, Integer pageNum, Integer pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<PostItemVo> list = postsMapper.selectPostListByUserId(userId, offset, pageSize);
        fillLikedStatus(list, UserContext.getUserId());
        long total = postsMapper.countPostsByUserId(userId);
        return Result.success(PageResult.build(pageNum, pageSize, total, list));
    }

    @Override
    public Result<PageResult<PostItemVo>> getMyPosts(Integer pageNum, Integer pageSize) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error(401, "用户未登录");
        }
        int offset = (pageNum - 1) * pageSize;
        List<PostItemVo> list = postsMapper.selectMyPosts(userId, offset, pageSize);
        fillLikedStatus(list, userId);
        long total = postsMapper.countMyPosts(userId);
        return Result.success(PageResult.build(pageNum, pageSize, total, list));
    }

    @Override
    public Result<PostDetailVo> getPostDetail(Long id) {
        if (!postBloomFilter.contains(String.valueOf(id))) {
            return Result.error(404, "帖子不存在或未发布");
        }

        String redisKey = POST_DETAIL_ID_PREFIX + id;
        Map<String, String> cachedMap = readStringMap(redisKey);
        if (!cachedMap.isEmpty()) {
            if ("true".equals(cachedMap.get("empty"))) {
                return Result.error(404, "帖子不存在或未发布");
            }
            if (isLegacyImageCache(cachedMap.get("images"))) {
                redisTemplate.delete(redisKey);
            } else {
                PostDetailVo cached = new PostDetailVo();
                setPostDetailFromRedis(cachedMap, cached);
                cached.setLikedByCurrentUser(isPostLikedByCurrentUser(id, UserContext.getUserId()));
                return Result.success(cached);
            }
        }

        RLock lock = redissonClient.getLock("lock:post:detail:" + id);
        try {
            if (!lock.tryLock(1, 10, TimeUnit.SECONDS)) {
                Map<String, String> retryCache = readStringMap(redisKey);
                if (!retryCache.isEmpty()) {
                    if ("true".equals(retryCache.get("empty"))) {
                        return Result.error(404, "帖子不存在或未发布");
                    }
                    if (isLegacyImageCache(retryCache.get("images"))) {
                        redisTemplate.delete(redisKey);
                    } else {
                        PostDetailVo cached = new PostDetailVo();
                        setPostDetailFromRedis(retryCache, cached);
                        cached.setLikedByCurrentUser(isPostLikedByCurrentUser(id, UserContext.getUserId()));
                        return Result.success(cached);
                    }
                }
                return Result.error(500, "系统繁忙，请稍后再试");
            }

            Map<String, String> secondRead = readStringMap(redisKey);
            if (!secondRead.isEmpty()) {
                if ("true".equals(secondRead.get("empty"))) {
                    return Result.error(404, "帖子不存在或未发布");
                }
                if (isLegacyImageCache(secondRead.get("images"))) {
                    redisTemplate.delete(redisKey);
                } else {
                    PostDetailVo cached = new PostDetailVo();
                    setPostDetailFromRedis(secondRead, cached);
                    cached.setLikedByCurrentUser(isPostLikedByCurrentUser(id, UserContext.getUserId()));
                    return Result.success(cached);
                }
            }

            PostDetailVo postDetail = postsMapper.selectPostById(id);
            if (postDetail == null) {
                redisTemplate.opsForHash().put(redisKey, "empty", "true");
                redisTemplate.expire(redisKey, CACHE_EXPIRE_TIME, TimeUnit.MINUTES);
                return Result.error(404, "帖子不存在或未发布");
            }

            List<PostDetailVo.ImageInfo> imageInfoList = postsMapper.selectPostImages(id);
            postDetail.setImageInfoList(imageInfoList);
            postDetail.setLikedByCurrentUser(isPostLikedByCurrentUser(id, UserContext.getUserId()));
            setPostDetailToRedis(redisKey, imageInfoList, postDetail);
            return Result.success(postDetail);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return Result.error(500, "系统错误");
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    @Override
    @Transactional
    public Result<String> uploadPost(UpLoadPostDto upLoadPostDto) {
        if (upLoadPostDto.getOperationLocationId() == null) {
            return Result.error(400, "请选择所属运营位置");
        }
        if (operationLocationMapper.countEnabledById(upLoadPostDto.getOperationLocationId()) == 0) {
            return Result.error(400, "所选运营位置不可用");
        }
        Post post = new Post();
        BeanUtils.copyProperties(upLoadPostDto, post);
        post.setUserId(UserContext.getUserId());
        post.setStatus((byte) 1);
        post.setViewCount(0);
        post.setLikeCount(0);
        post.setCommentCount(0);
        post.setShareCount(0);
        post.setCreateTime(LocalDateTime.now());
        post.setUpdateTime(LocalDateTime.now());
        savePost(post);

        UploadImageFileVo coverImage = upLoadPostDto.getCoverImage();
        ImageLibrary coverImageLibrary = null;
        if (coverImage != null) {
            coverImageLibrary = new ImageLibrary();
            BeanUtils.copyProperties(coverImage, coverImageLibrary);
            coverImageLibrary.setUserId(UserContext.getUserId());
            coverImageLibrary.setPostId(post.getId());
            coverImageLibrary.setRelatedId(post.getId());
            coverImageLibrary.setRelatedStyle(6);
            coverImageLibrary.setOrderNum(0);
            coverImageLibrary.setStatus((byte) 0);
            coverImageLibrary.setUploadTime(LocalDateTime.now());
            saveImage(coverImageLibrary);
        }

        List<UploadImageFileVo> imageList = upLoadPostDto.getImageList();
        List<ImageLibrary> contentImages = new ArrayList<>();
        if (imageList != null && !imageList.isEmpty()) {
            for (int i = 0; i < imageList.size(); i++) {
                UploadImageFileVo imageVo = imageList.get(i);
                ImageLibrary imageLibrary = new ImageLibrary();
                BeanUtils.copyProperties(imageVo, imageLibrary);
                imageLibrary.setUserId(UserContext.getUserId());
                imageLibrary.setPostId(post.getId());
                imageLibrary.setRelatedId(post.getId());
                imageLibrary.setRelatedStyle(1);
                imageLibrary.setOrderNum(i);
                imageLibrary.setStatus((byte) 0);
                imageLibrary.setUploadTime(LocalDateTime.now());
                saveImage(imageLibrary);
                contentImages.add(imageLibrary);
            }
        }

        ContentAudit contentAudit = new ContentAudit();
        contentAudit.setPostId(post.getId());
        contentAudit.setRelatedImageIds(buildAuditImageIds(coverImageLibrary, contentImages));
        contentAudit.setAuditStatus((byte) 0);
        contentAudit.setCreateTime(LocalDateTime.now());
        contentAudit.setExtInfo(null);
        saveContentAudit(contentAudit);
        return Result.success("帖子上传成功");
    }

    @Override
    public void savePost(Post post) {
        postsMapper.insertPost(post);
    }

    @Override
    public void saveImage(ImageLibrary imageLibrary) {
        imageLibraryMapper.insertImage(imageLibrary);
    }

    @Override
    public Result<PageResult<PostItemVo>> getLocalUserPostList(Integer pageNum, Integer pageSize, Double x) {
        Long currentUserId = UserContext.getUserId();
        Double longitude = userMapper.getLongitude(currentUserId);
        Double latitude = userMapper.getLatitude(currentUserId);
        if (longitude == null || latitude == null) {
            return Result.error(401, "当前用户未设置地理位置");
        }
        if (x == null || x <= 0) {
            return Result.error(401, "请输入有效的查询半径");
        }

        Circle circle = new Circle(new Point(longitude, latitude), new Distance(x, Metrics.KILOMETERS));
        RedisGeoCommands.GeoRadiusCommandArgs args = RedisGeoCommands.GeoRadiusCommandArgs.newGeoRadiusArgs()
                .includeDistance()
                .sortAscending();

        var geoResults = redisTemplate.opsForGeo().radius(CLIENT_USER_LOCATION_KEY, circle, args);
        if (geoResults == null || geoResults.getContent() == null) {
            return Result.success(new PageResult<>(0, pageSize, 0L, new ArrayList<>()));
        }

        List<Long> nearbyUserIds = geoResults.getContent()
                .stream()
                .map(geoResult -> String.valueOf(geoResult.getContent().getName()))
                .map(Long::parseLong)
                .collect(Collectors.toList());

        if (nearbyUserIds.isEmpty()) {
            return Result.success(new PageResult<>(0, pageSize, 0L, new ArrayList<>()));
        }

        Long total = postsMapper.countByUserIds(nearbyUserIds);
        if (total == 0) {
            return Result.success(new PageResult<>(pageNum, pageSize, 0L, new ArrayList<>()));
        }

        PageHelper.startPage(pageNum, pageSize);
        List<PostItemVo> postList = postsMapper.selectByUserIds(nearbyUserIds, pageSize);
        fillLikedStatus(postList, currentUserId);
        return Result.success(PageResult.build(pageNum, pageSize, total, postList));
    }

    @Override
    @Transactional
    public Result<String> likePost(Long postId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error(401, "用户未登录");
        }
        if (postsMapper.countPublishedById(postId) == 0) {
            return Result.error(404, "帖子不存在");
        }
        if (postLikeMapper.countByPostIdAndUserId(postId, userId) > 0) {
            return Result.error(400, "已经点过赞了");
        }

        PostLike postLike = new PostLike();
        postLike.setPostId(postId);
        postLike.setUserId(userId);
        postLike.setCreateTime(LocalDateTime.now());
        postLikeMapper.insert(postLike);
        postsMapper.updateLikeCount(postId, 1);
        evictPostCaches(postId);
        return Result.success("点赞成功");
    }

    @Override
    @Transactional
    public Result<String> unlikePost(Long postId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error(401, "用户未登录");
        }
        if (postsMapper.countPublishedById(postId) == 0) {
            return Result.error(404, "帖子不存在");
        }
        if (postLikeMapper.countByPostIdAndUserId(postId, userId) == 0) {
            return Result.error(400, "当前帖子尚未点赞");
        }

        postLikeMapper.delete(postId, userId);
        postsMapper.updateLikeCount(postId, -1);
        evictPostCaches(postId);
        return Result.success("取消点赞成功");
    }

    @Override
    public Result<List<PostCommentVo>> getPostComments(Long postId) {
        if (postsMapper.countPublishedById(postId) == 0) {
            return Result.error(404, "帖子不存在");
        }
        Long userId = UserContext.getUserId();
        List<PostCommentVo> comments = postCommentMapper.selectTopLevelComments(postId, 0, 200);
        if (comments == null) {
            comments = new ArrayList<>();
        }
        for (PostCommentVo comment : comments) {
            comment.setMine(userId != null && Objects.equals(comment.getUserId(), userId));
            comment.setLikedByCurrentUser(false);
        }
        return Result.success(comments);
    }

    @Override
    @Transactional
    public Result<PostCommentVo> createPostComment(Long postId, PostCommentCreateDto dto) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error(401, "用户未登录");
        }
        if (postsMapper.countPublishedById(postId) == 0) {
            return Result.error(404, "帖子不存在");
        }

        String content = dto.getContent() == null ? "" : dto.getContent().trim();
        if (content.isEmpty()) {
            return Result.error(400, "评论内容不能为空");
        }
        if (content.length() > 500) {
            return Result.error(400, "评论内容不能超过500字");
        }

        PostComment comment = new PostComment();
        comment.setPostId(postId);
        comment.setUserId(userId);
        comment.setParentCommentId(null);
        comment.setReplyToUserId(null);
        comment.setContent(content);
        comment.setLikeCount(0);
        comment.setReplyCount(0);
        comment.setStatus((byte) 1);
        comment.setCreateTime(LocalDateTime.now());
        comment.setUpdateTime(LocalDateTime.now());
        postCommentMapper.insert(comment);
        postsMapper.updateCommentCount(postId, 1);
        evictPostCaches(postId);

        PostCommentVo created = postCommentMapper.selectTopLevelComments(postId, 0, 1)
                .stream()
                .filter(item -> Objects.equals(item.getId(), comment.getId()))
                .findFirst()
                .orElseGet(PostCommentVo::new);
        if (created.getId() == null) {
            created.setId(comment.getId());
            created.setPostId(postId);
            created.setUserId(userId);
            created.setContent(content);
            created.setLikeCount(0);
            created.setReplyCount(0);
            created.setCreateTime(comment.getCreateTime());
        }
        created.setMine(true);
        created.setLikedByCurrentUser(false);
        return Result.success(created);
    }

    private String buildListKey(Integer pageNum, Integer pageSize, Long operationLocationId) {
        long locationId = operationLocationId == null ? 0L : operationLocationId;
        return POST_LIST_ID_PREFIX + ":location:" + locationId + ":pageNum:" + pageNum + ":pageSize:" + pageSize;
    }

    private void cachePostList(String listKey, List<PostItemVo> postList) {
        if (postList == null || postList.isEmpty()) {
            return;
        }
        List<String> ids = postList.stream().map(post -> String.valueOf(post.getId())).collect(Collectors.toList());
        redisTemplate.opsForList().leftPushAll(listKey, ids.toArray(new String[0]));
        redisTemplate.expire(listKey, CACHE_EXPIRE_TIME, TimeUnit.MINUTES);
        for (PostItemVo post : postList) {
            String hashKey = POST_HASH_PREFIX + post.getId();
            redisTemplate.opsForHash().putAll(hashKey, convertPostToMap(post));
            redisTemplate.expire(hashKey, CACHE_EXPIRE_TIME, TimeUnit.MINUTES);
        }
    }

    private Map<String, String> convertPostToMap(PostItemVo post) {
        Map<String, String> map = new HashMap<>();
        map.put("id", post.getId() != null ? String.valueOf(post.getId()) : "");
        map.put("userAvatar", post.getUserAvatar() != null ? post.getUserAvatar() : "");
        map.put("coverImage", post.getCoverImage() != null ? post.getCoverImage() : "");
        map.put("wxNickName", post.getWxNickName() != null ? post.getWxNickName() : "");
        map.put("title", post.getTitle() != null ? post.getTitle() : "");
        map.put("likeCount", post.getLikeCount() != null ? String.valueOf(post.getLikeCount()) : "0");
        map.put("commentCount", post.getCommentCount() != null ? String.valueOf(post.getCommentCount()) : "0");
        return map;
    }

    private PostItemVo convertMapToPost(Map<String, String> map) {
        PostItemVo post = new PostItemVo();
        post.setId(parseLong(map.get("id")));
        post.setUserAvatar(emptyToNull(map.get("userAvatar")));
        post.setCoverImage(emptyToNull(map.get("coverImage")));
        post.setWxNickName(emptyToNull(map.get("wxNickName")));
        post.setTitle(emptyToNull(map.get("title")));
        post.setLikeCount(parseInteger(map.get("likeCount"), 0));
        post.setCommentCount(parseInteger(map.get("commentCount"), 0));
        return post;
    }

    private void setPostDetailFromRedis(Map<String, String> map, PostDetailVo postDetailVo) {
        postDetailVo.setUserId(parseLong(map.get("userId")));
        postDetailVo.setTitle(map.get("title"));
        postDetailVo.setUserWxNickname(map.get("userWxNickname"));
        postDetailVo.setUserWxAvatar(map.get("userWxAvatar"));
        postDetailVo.setDescription(map.get("description"));
        postDetailVo.setTags(map.get("tags"));
        postDetailVo.setLocation(map.get("location"));
        postDetailVo.setPackageId(parseLong(map.get("packageId")));
        postDetailVo.setViewCount(parseInteger(map.get("viewCount"), 0));
        postDetailVo.setLikeCount(parseInteger(map.get("likeCount"), 0));
        postDetailVo.setCommentCount(parseInteger(map.get("commentCount"), 0));
        postDetailVo.setShareCount(parseInteger(map.get("shareCount"), 0));

        String publishTime = map.get("publishTime");
        if (publishTime != null && !publishTime.isEmpty()) {
            postDetailVo.setPublishTime(LocalDateTime.parse(publishTime));
        }

        postDetailVo.setImageInfoList(parseImageInfoList(map.get("images")));
    }

    private void setPostDetailToRedis(String key, List<PostDetailVo.ImageInfo> imageInfoList, PostDetailVo postDetail) {
        redisTemplate.opsForHash().put(key, "userId", postDetail.getUserId() != null ? postDetail.getUserId().toString() : "");
        redisTemplate.opsForHash().put(key, "title", valueOrEmpty(postDetail.getTitle()));
        redisTemplate.opsForHash().put(key, "userWxNickname", valueOrEmpty(postDetail.getUserWxNickname()));
        redisTemplate.opsForHash().put(key, "userWxAvatar", valueOrEmpty(postDetail.getUserWxAvatar()));
        redisTemplate.opsForHash().put(key, "description", valueOrEmpty(postDetail.getDescription()));
        redisTemplate.opsForHash().put(key, "tags", valueOrEmpty(postDetail.getTags()));
        redisTemplate.opsForHash().put(key, "location", valueOrEmpty(postDetail.getLocation()));
        redisTemplate.opsForHash().put(key, "viewCount", String.valueOf(postDetail.getViewCount() == null ? 0 : postDetail.getViewCount()));
        redisTemplate.opsForHash().put(key, "likeCount", String.valueOf(postDetail.getLikeCount() == null ? 0 : postDetail.getLikeCount()));
        redisTemplate.opsForHash().put(key, "commentCount", String.valueOf(postDetail.getCommentCount() == null ? 0 : postDetail.getCommentCount()));
        redisTemplate.opsForHash().put(key, "shareCount", String.valueOf(postDetail.getShareCount() == null ? 0 : postDetail.getShareCount()));
        redisTemplate.opsForHash().put(key, "publishTime", postDetail.getPublishTime() != null ? postDetail.getPublishTime().toString() : "");
        redisTemplate.opsForHash().put(key, "packageId", postDetail.getPackageId() != null ? postDetail.getPackageId().toString() : "");
        redisTemplate.opsForHash().put(key, "images", serializeImageInfoList(imageInfoList));
        redisTemplate.expire(key, CACHE_EXPIRE_TIME, TimeUnit.MINUTES);
    }

    private String serializeImageInfoList(List<PostDetailVo.ImageInfo> imageInfoList) {
        if (imageInfoList == null || imageInfoList.isEmpty()) {
            return "[]";
        }
        try {
            return objectMapper.writeValueAsString(imageInfoList);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize post images", e);
        }
    }

    private List<PostDetailVo.ImageInfo> parseImageInfoList(String images) {
        if (images == null || images.isEmpty()) {
            return new ArrayList<>();
        }
        String trimmed = images.trim();
        if (trimmed.startsWith("[")) {
            try {
                List<PostDetailVo.ImageInfo> imageInfos = objectMapper.readValue(trimmed, IMAGE_INFO_LIST_TYPE);
                return imageInfos == null ? new ArrayList<>() : imageInfos;
            } catch (JsonProcessingException e) {
                return new ArrayList<>();
            }
        }

        List<PostDetailVo.ImageInfo> imageInfos = new ArrayList<>();
        for (String item : trimmed.split(",")) {
            if (item.isEmpty()) {
                continue;
            }
            String[] parts = item.split("~", 2);
            if (parts.length == 2) {
                PostDetailVo.ImageInfo imageInfo = new PostDetailVo.ImageInfo();
                imageInfo.setOrderNum(parseInteger(parts[0], 0));
                imageInfo.setStoragePath(parts[1]);
                imageInfos.add(imageInfo);
            }
        }
        return imageInfos;
    }

    private String buildAuditImageIds(ImageLibrary coverImageLibrary, List<ImageLibrary> contentImages) {
        List<String> ids = new ArrayList<>();
        if (coverImageLibrary != null && coverImageLibrary.getId() != null) {
            ids.add(String.valueOf(coverImageLibrary.getId()));
        }
        if (contentImages != null) {
            ids.addAll(contentImages.stream()
                    .filter(image -> image.getId() != null)
                    .map(image -> String.valueOf(image.getId()))
                    .collect(Collectors.toList()));
        }
        return String.join(",", ids);
    }

    private boolean isLegacyImageCache(String images) {
        return images != null && !images.trim().isEmpty() && !images.trim().startsWith("[");
    }

    private void saveContentAudit(ContentAudit contentAudit) {
        imageLibraryMapper.insertContentAudit(contentAudit);
    }

    private void fillLikedStatus(List<PostItemVo> postList, Long userId) {
        if (postList == null || postList.isEmpty()) {
            return;
        }
        if (userId == null) {
            postList.forEach(post -> post.setLikedByCurrentUser(false));
            return;
        }
        List<Long> postIds = postList.stream().map(PostItemVo::getId).filter(Objects::nonNull).collect(Collectors.toList());
        if (postIds.isEmpty()) {
            return;
        }
        Set<Long> likedPostIds = new HashSet<>(postLikeMapper.selectLikedPostIds(userId, postIds));
        postList.forEach(post -> post.setLikedByCurrentUser(likedPostIds.contains(post.getId())));
    }

    private Boolean isPostLikedByCurrentUser(Long postId, Long userId) {
        if (postId == null || userId == null) {
            return false;
        }
        return postLikeMapper.countByPostIdAndUserId(postId, userId) > 0;
    }

    private void evictPostCaches(Long postId) {
        redisTemplate.delete(POST_HASH_PREFIX + postId);
        redisTemplate.delete(POST_DETAIL_ID_PREFIX + postId);
        Set<String> listKeys = redisTemplate.keys(POST_LIST_ID_PREFIX + "*");
        if (listKeys != null && !listKeys.isEmpty()) {
            redisTemplate.delete(listKeys);
        }
    }

    private Map<String, String> readStringMap(String key) {
        Map<Object, Object> rawMap = redisTemplate.opsForHash().entries(key);
        Map<String, String> result = new HashMap<>();
        for (Map.Entry<Object, Object> entry : rawMap.entrySet()) {
            result.put(String.valueOf(entry.getKey()), entry.getValue() == null ? "" : String.valueOf(entry.getValue()));
        }
        return result;
    }

    private String valueOrEmpty(String value) {
        return value == null ? "" : value;
    }

    private String emptyToNull(String value) {
        return value == null || value.isEmpty() ? null : value;
    }

    private Long parseLong(String value) {
        if (value == null || value.isEmpty() || "0".equals(value)) {
            return null;
        }
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Integer parseInteger(String value, Integer defaultValue) {
        if (value == null || value.isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.valueOf(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
