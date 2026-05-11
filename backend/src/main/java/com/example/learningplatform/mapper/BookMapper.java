package com.example.learningplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.learningplatform.entity.Book;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 图书Mapper接口
 */
@Mapper
public interface BookMapper extends BaseMapper<Book> {
    
    /**
     * 根据关键词搜索图书
     * @param page 分页参数
     * @param keyword 关键词
     * @return 图书分页列表
     */
    @Select("SELECT * FROM book WHERE deleted = 0 AND " +
            "(title LIKE CONCAT('%', #{keyword}, '%') OR " +
            "author LIKE CONCAT('%', #{keyword}, '%') OR " +
            "isbn LIKE CONCAT('%', #{keyword}, '%')) " +
            "ORDER BY create_time DESC")
    IPage<Book> searchByKeyword(Page<Book> page, @Param("keyword") String keyword);
    
    /**
     * 根据Open Library Key查询图书
     * @param openLibraryKey Open Library唯一标识
     * @return 图书信息
     */
    @Select("SELECT * FROM book WHERE open_library_key = #{openLibraryKey} AND deleted = 0 LIMIT 1")
    Book selectByOpenLibraryKey(@Param("openLibraryKey") String openLibraryKey);
    
    /**
     * 检查图书是否已存在
     * @param title 图书标题
     * @param author 作者
     * @return 图书数量
     */
    @Select("SELECT COUNT(*) FROM book WHERE title = #{title} AND author = #{author} AND deleted = 0")
    int countByTitleAndAuthor(@Param("title") String title, @Param("author") String author);
}
