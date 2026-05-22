package com.fecary.controller;

import com.fecary.domain.ResponseResult;
import com.fecary.domain.entity.Article;
import com.fecary.service.ArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/article")
public class ArticleController {
    @Autowired
    private ArticleService articleService;

//    @GetMapping("/test")
//    public List<Article> test(){
//        return articleService.list();
//    }
    @GetMapping("/list")
    public ResponseResult hotArticleList(){
        ResponseResult res =  articleService.hotArticleList();
        return res;
    }
    @GetMapping("/articleList")
    public ResponseResult articleList(Integer pageNum,Integer pageSize){
        return  articleService.articleList(pageNum,pageSize);
    }
    @GetMapping("/{id}")
    public ResponseResult getArticleDetail(@PathVariable Long id){
        return  articleService.getArticleDetail(id);
    }
    @PostMapping("/writeArticle")
    public ResponseResult writeArticle(@RequestBody Article article){
        return  articleService.writeArticle(article);
    }
    @PutMapping("/updateArticle")
    public ResponseResult updateArticle(@RequestBody Article article){
        return  articleService.updateArticle(article);
    }
    @DeleteMapping("/deleteArticle/{id}")
    public ResponseResult deleteArticle(@PathVariable Long id){
        return  articleService.deleteArticle(id);
    }
}
