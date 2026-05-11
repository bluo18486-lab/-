package com.example.learningplatform.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.learningplatform.entity.Book;

import java.util.List;
import java.util.Map;

/**
 * 图书Service接口
 */
public interface BookService {
    
    /**
     * 搜索图书（本地数据库）
     * @param keyword 关键词
     * @param page 页码
     * @param pageSize 每页大小
     * @return 图书分页列表
     */
    IPage<Book> searchBooks(String keyword, int page, int pageSize);
    
    /**
     * 从Open Library API搜索图书
     * @param query 查询参数
     * @param limit 限制数量
     * @param offset 偏移量
     * @return Open Library API返回的数据
     */
    Map<String, Object> searchFromOpenLibrary(String query, int limit, int offset);
    
    /**
     * 导入单本图书
     * @param book 图书信息
     * @return 导入后的图书ID
     */
    Long importBook(Book book);
    
    /**
     * 批量导入图书
     * @param books 图书列表
     * @return 导入成功的数量
     */
    int batchImportBooks(List<Book> books);
    
    /**
     * 根据ID获取图书详情
     * @param id 图书ID
     * @return 图书信息
     */
    Book getBookById(Long id);
    
    /**
     * 更新图书信息
     * @param book 图书信息
     * @return 是否更新成功
     */
    boolean updateBook(Book book);
    
    /**
     * 删除图书
     * @param id 图书ID
     * @return 是否删除成功
     */
    boolean deleteBook(Long id);
    
    /**
     * 获取图书列表
     * @param page 页码
     * @param pageSize 每页大小
     * @return 图书分页列表
     */
    IPage<Book> getBookList(int page, int pageSize);
    
    /**
     * 检查图书是否已存在
     * @param title 图书标题
     * @param author 作者
     * @return 是否存在
     */
    boolean isBookExists(String title, String author);
}
