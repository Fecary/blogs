package com.fecary.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.fecary.domain.entity.Article;
import com.fecary.domain.ResponseResult;

public interface ArticleService extends IService<Article> {
    ResponseResult hotArticleList();

    ResponseResult articleList(Integer pageNum, Integer pageSize);

    ResponseResult getArticleDetail(Long id);

    ResponseResult writeArticle(Article article);

    ResponseResult updateArticle(Article article);

    ResponseResult deleteArticle(Long id);
}
