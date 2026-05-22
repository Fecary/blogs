package com.fecary.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fecary.domain.entity.Article;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ArticleMapper extends BaseMapper<Article> {
}
