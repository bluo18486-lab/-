package com.example.learningplatform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.learningplatform.entity.Book;
import com.example.learningplatform.mapper.BookMapper;
import com.example.learningplatform.service.BookService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 图书Service实现类
 */
@Service
public class BookServiceImpl implements BookService {
    
    private static final Logger log = LoggerFactory.getLogger(BookServiceImpl.class);
    
    @Autowired
    private BookMapper bookMapper;
    
    @Autowired
    private RestTemplate restTemplate;
    
    private static final String OPEN_LIBRARY_API_URL = "https://openlibrary.org/search.json";
    
    @Override
    public IPage<Book> searchBooks(String keyword, int page, int pageSize) {
        Page<Book> pageParam = new Page<>(page, pageSize);
        if (keyword == null || keyword.trim().isEmpty()) {
            return bookMapper.selectPage(pageParam, new QueryWrapper<Book>()
                    .eq("deleted", 0)
                    .orderByDesc("create_time"));
        }
        return bookMapper.searchByKeyword(pageParam, keyword.trim());
    }
    
    @Override
    public Map<String, Object> searchFromOpenLibrary(String query, int limit, int offset) {
        try {
            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(OPEN_LIBRARY_API_URL)
                    .queryParam("q", query)
                    .queryParam("limit", limit)
                    .queryParam("offset", offset);
            
            ResponseEntity<Map> response = restTemplate.getForEntity(builder.toUriString(), Map.class);
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody();
            }
            
            log.error("Open Library API调用失败: {}", response.getStatusCode());
            return new HashMap<>();
        } catch (Exception e) {
            log.error("Open Library API调用异常", e);
            return new HashMap<>();
        }
    }
    
    @Override
    public Long importBook(Book book) {
        // 检查图书是否已存在
        if (isBookExists(book.getTitle(), book.getAuthor())) {
            log.warn("图书已存在: {} - {}", book.getTitle(), book.getAuthor());
            return null;
        }
        
        // 检查是否通过Open Library Key已存在
        if (book.getOpenLibraryKey() != null) {
            Book existingBook = bookMapper.selectByOpenLibraryKey(book.getOpenLibraryKey());
            if (existingBook != null) {
                log.warn("图书已通过Open Library Key存在: {}", book.getOpenLibraryKey());
                return existingBook.getId();
            }
        }
        
        // 设置默认值
        book.setCreateTime(LocalDateTime.now());
        book.setUpdateTime(LocalDateTime.now());
        book.setDeleted(0);
        
        bookMapper.insert(book);
        log.info("图书导入成功: {} - {}", book.getTitle(), book.getId());
        
        return book.getId();
    }
    
    @Override
    public int batchImportBooks(List<Book> books) {
        int importedCount = 0;
        
        for (Book book : books) {
            try {
                Long bookId = importBook(book);
                if (bookId != null) {
                    importedCount++;
                }
            } catch (Exception e) {
                log.error("批量导入图书失败: {}", book.getTitle(), e);
            }
        }
        
        log.info("批量导入完成，成功导入 {} 本图书", importedCount);
        return importedCount;
    }
    
    @Override
    public Book getBookById(Long id) {
        return bookMapper.selectById(id);
    }
    
    @Override
    public boolean updateBook(Book book) {
        book.setUpdateTime(LocalDateTime.now());
        return bookMapper.updateById(book) > 0;
    }
    
    @Override
    public boolean deleteBook(Long id) {
        Book book = new Book();
        book.setId(id);
        book.setDeleted(1);
        book.setUpdateTime(LocalDateTime.now());
        return bookMapper.updateById(book) > 0;
    }
    
    @Override
    public IPage<Book> getBookList(int page, int pageSize) {
        Page<Book> pageParam = new Page<>(page, pageSize);
        QueryWrapper<Book> wrapper = new QueryWrapper<>();
        wrapper.eq("deleted", 0);
        wrapper.orderByDesc("create_time");
        return bookMapper.selectPage(pageParam, wrapper);
    }
    
    @Override
    public boolean isBookExists(String title, String author) {
        return bookMapper.countByTitleAndAuthor(title, author) > 0;
    }
}
