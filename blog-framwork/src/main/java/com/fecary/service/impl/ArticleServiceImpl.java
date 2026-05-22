package com.fecary.service.impl;

import com.alibaba.excel.util.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fecary.constants.SystemConstants;
import com.fecary.domain.entity.Article;
import com.fecary.domain.ResponseResult;
import com.fecary.domain.vo.ArticleDetailVo;
import com.fecary.domain.vo.ArticleListVo;
import com.fecary.domain.vo.HotArticleVo;
import com.fecary.domain.vo.PageVo;
import com.fecary.enums.AppHttpCodeEnum;
import com.fecary.exception.SystemException;
import com.fecary.mapper.ArticleMapper;
import com.fecary.service.ArticleService;
import com.fecary.utils.BeanCopyUtils;
import com.fecary.utils.RedisCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public  class ArticleServiceImpl extends ServiceImpl<ArticleMapper, Article> implements ArticleService {
    private final ArticleMapper articleMapper;
    
    @Autowired
    private RedisCache redisCache;

    public ArticleServiceImpl(ArticleMapper articleMapper) {
        this.articleMapper = articleMapper;
    }
    
    @PostConstruct
    public void initViewCountToRedis() {
        List<Article> articles = list();
        for (Article article : articles) {
            String key = "article:viewCount:" + article.getId();
            if (redisCache.getCacheObject(key) == null) {
                redisCache.setCacheObject(key, article.getViewCount().longValue());
            }
        }
    }

    @Override
    public ResponseResult hotArticleList() {
        String cacheKey = "article:hotList";
        
        List<HotArticleVo> cachedResult = redisCache.getCacheObject(cacheKey);
        
        if (cachedResult != null && !cachedResult.isEmpty()) {
            return ResponseResult.okResult(cachedResult);
        }
        
        LambdaQueryWrapper<Article> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Article::getStatus, SystemConstants.ARTICLE_STATUS_NORMAL);
        queryWrapper.orderByDesc(Article::getViewCount);
        Page<Article> page = new Page<>(1, 10);
        page(page, queryWrapper);
        List<Article> articles = page.getRecords();
        List<HotArticleVo> vs = BeanCopyUtils.copyBeanList(articles, HotArticleVo.class);
        
        redisCache.setCacheObject(cacheKey, vs, 10, TimeUnit.MINUTES);
        
        return ResponseResult.okResult(vs);
    }
    @Override
    public ResponseResult articleList(Integer pageNum, Integer pageSize) {
        LambdaQueryWrapper<Article> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Article::getIsTop);
        Page<Article> page = new Page<>(pageNum,pageSize);
        page(page, queryWrapper);
        List<Article> articles = page.getRecords();
        List<ArticleListVo> articleListVos = BeanCopyUtils.copyBeanList(articles, ArticleListVo.class);
        PageVo pageVo = new PageVo(articleListVos,page.getTotal());
        return ResponseResult.okResult(pageVo);
    }

    @Override
    public ResponseResult getArticleDetail(Long id) {
        Article article = getById(id);
        
        incrementViewCount(id);
        
        Long viewCount = getViewCount(id);
        
        ArticleDetailVo articleDetailVo = BeanCopyUtils.copyBean(article, ArticleDetailVo.class);
        articleDetailVo.setViewCount(viewCount);
        
        return ResponseResult.okResult(articleDetailVo);
    }
    
    private void incrementViewCount(Long articleId) {
        String key = "article:viewCount:" + articleId;
        redisCache.incrementCacheMapValue("article:viewCount", articleId.toString(), 1);
        
        redisCache.expire(key, 7, TimeUnit.DAYS);
    }
    
    private Long getViewCount(Long articleId) {
        String key = "article:viewCount:" + articleId;
        Long viewCount = redisCache.getCacheObject(key);
        return viewCount != null ? viewCount : 0L;
    }
    
    @Scheduled(cron = "0 0/5 * * * ?")
    public void syncViewCountToDB() {
        Map<String, Long> viewCountMap = redisCache.getCacheMap("article:viewCount");
        
        if (viewCountMap == null || viewCountMap.isEmpty()) {
            return;
        }
        
        for (Map.Entry<String, Long> entry : viewCountMap.entrySet()) {
            try {
                Long articleId = Long.parseLong(entry.getKey());
                Long viewCount = entry.getValue();
                
                Article article = new Article();
                article.setId(articleId);
                article.setViewCount(viewCount);
                
                articleMapper.updateById(article);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public ResponseResult writeArticle(Article article) {
        if(StringUtils.isEmpty(article.getTitle())){
            throw new SystemException(AppHttpCodeEnum.ARTICLE_TITLE_NOT_NULL);
        }
        if(StringUtils.isEmpty(article.getContent())){
            throw new SystemException(AppHttpCodeEnum.ARTICLE_CONTENT_NOT_NULL);
        }
        articleMapper.insert(article);
        
        if (article.getId() != null) {
            String key = "article:viewCount:" + article.getId();
            redisCache.setCacheObject(key, article.getViewCount() != null ? article.getViewCount().longValue() : 0L);
        }
        
        clearArticleCache();

        return ResponseResult.okResult();
    }

    @Override
    public ResponseResult updateArticle(Article article) {
        if(Objects.isNull(article.getId())){
            throw new SystemException(AppHttpCodeEnum.ARTICLE_ID_NOT_NULL);
        }

        articleMapper.updateById(article);
        
        clearArticleCache();
        
        return ResponseResult.okResult();
    }

    @Override
    public ResponseResult deleteArticle(Long id) {
        if (Objects.isNull(id)){
            throw new SystemException(AppHttpCodeEnum.ARTICLE_ID_NOT_NULL);
        }
        LambdaQueryWrapper<Article> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Article::getId, id);
        Article article = articleMapper.selectOne(queryWrapper);
        if (Objects.isNull(article)){
            throw new SystemException(AppHttpCodeEnum.ARTICLE_NOT_EXIST);
        }
        article.setDelFlag(1);
        articleMapper.updateById(article);
        
        redisCache.deleteObject("article:viewCount:" + id);
        redisCache.delCacheMapValue("article:viewCount", id.toString());
        
        clearArticleCache();
        
        return ResponseResult.okResult();
    }
    
    private void clearArticleCache() {
        redisCache.deleteObject("article:hotList");
        
        Collection<String> listKeys = redisCache.keys("article:list:*");
        if (listKeys != null && !listKeys.isEmpty()) {
            redisCache.deleteObject(listKeys);
        }
    }

}
