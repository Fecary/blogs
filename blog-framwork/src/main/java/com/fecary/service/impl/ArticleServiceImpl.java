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
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public  class ArticleServiceImpl extends ServiceImpl<ArticleMapper, Article> implements ArticleService {
    private final ArticleMapper articleMapper;

    public ArticleServiceImpl(ArticleMapper articleMapper) {
        this.articleMapper = articleMapper;
    }

    @Override
    public ResponseResult hotArticleList() {
        LambdaQueryWrapper<Article> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Article::getStatus, SystemConstants.ARTICLE_STATUS_NORMAL);
        queryWrapper.orderByDesc(Article::getViewCount);
        Page<Article> page = new Page<>(1,10);
        page(page,queryWrapper);
        List<Article> articles = page.getRecords();
        //bean拷贝
//        List<HotArticleVo> articleVos = new ArrayList<>();
//        for (Article article : articles) {
//            HotArticleVo vo = new HotArticleVo();
//            BeanUtils.copyProperties(article,vo);
//            articleVos.add(vo);
//        }
        List<HotArticleVo> vs = BeanCopyUtils.copyBeanList(articles, HotArticleVo.class);
        return ResponseResult.okResult(vs);
    }
    @Override
    public ResponseResult articleList(Integer pageNum, Integer pageSize) {
        //查询条件
        LambdaQueryWrapper<Article> queryWrapper = new LambdaQueryWrapper<>();

        //状态正常
//        queryWrapper.eq(Article::getStatus, SystemConstants.ARTICLE_STATUS_NORMAL);
        //对isTop降序排序
        queryWrapper.orderByDesc(Article::getIsTop);
        //分页查询
        Page<Article> page = new Page<>(pageNum,pageSize);
        page(page, queryWrapper);
        //封装查询结果
        List<Article> articles = page.getRecords();
        List<ArticleListVo> articleListVos = BeanCopyUtils.copyBeanList(articles, ArticleListVo.class);
        PageVo pageVo = new PageVo(articleListVos,page.getTotal());
        return ResponseResult.okResult(pageVo);
    }

    @Override
    public ResponseResult getArticleDetail(Long id) {
        //根据id 查询文章
        Article article = getById(id);
        //转成VO
        ArticleDetailVo articleDetailVo = BeanCopyUtils.copyBean(article, ArticleDetailVo.class);
        //封装响应结果
        return ResponseResult.okResult(articleDetailVo);
    }

    @Override
    public ResponseResult writeArticle(Article article) {
        //判断非空条件
        if(StringUtils.isEmpty(article.getTitle())){
            throw new SystemException(AppHttpCodeEnum.ARTICLE_TITLE_NOT_NULL);
        }
        if(StringUtils.isEmpty(article.getContent())){
            throw new SystemException(AppHttpCodeEnum.ARTICLE_CONTENT_NOT_NULL);
        }
        articleMapper.insert(article);

        return ResponseResult.okResult();
    }

    @Override
    public ResponseResult updateArticle(Article article) {
        if(Objects.isNull(article.getId())){
            throw new SystemException(AppHttpCodeEnum.ARTICLE_ID_NOT_NULL);
        }

        articleMapper.updateById(article);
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
//        articleMapper.deleteById(id);
        return ResponseResult.okResult();
    }

}
