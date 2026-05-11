package com.example.learningplatform.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.learningplatform.entity.Book;
import com.example.learningplatform.service.BookService;
import com.example.learningplatform.common.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 图书Controller
 */
@RestController
@RequestMapping("/books")
public class BookController {
    
    private static final Logger log = LoggerFactory.getLogger(BookController.class);
    
    @Autowired
    private BookService bookService;
    
    /**
     * 搜索图书（本地数据库）
     */
    @GetMapping("/search")
    public Result searchBooks(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int pageSize) {
        
        log.info("搜索图书，关键词: {}, 页码: {}, 每页大小: {}", keyword, page, pageSize);
        
        try {
            IPage<Book> bookPage = bookService.searchBooks(keyword, page, pageSize);
            
            Map<String, Object> result = new HashMap<>();
            result.put("list", bookPage.getRecords());
            result.put("total", bookPage.getTotal());
            result.put("page", bookPage.getCurrent());
            result.put("pageSize", bookPage.getSize());
            result.put("pages", bookPage.getPages());
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("搜索图书失败", e);
            return Result.error("搜索图书失败: " + e.getMessage());
        }
    }
    
    /**
     * 从Open Library API搜索图书
     */
    @GetMapping("/openlibrary/search")
    public Result searchFromOpenLibrary(
            @RequestParam String q,
            @RequestParam(defaultValue = "12") int limit,
            @RequestParam(defaultValue = "0") int offset) {
        
        log.info("从Open Library搜索图书，查询: {}, 限制: {}, 偏移: {}", q, limit, offset);
        
        try {
            Map<String, Object> result = bookService.searchFromOpenLibrary(q, limit, offset);
            return Result.success(result);
        } catch (Exception e) {
            log.error("Open Library搜索失败", e);
            return Result.error("Open Library搜索失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取图书列表
     */
    @GetMapping
    public Result getBookList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int pageSize) {
        
        log.info("获取图书列表，页码: {}, 每页大小: {}", page, pageSize);
        
        try {
            IPage<Book> bookPage = bookService.getBookList(page, pageSize);
            
            Map<String, Object> result = new HashMap<>();
            result.put("list", bookPage.getRecords());
            result.put("total", bookPage.getTotal());
            result.put("page", bookPage.getCurrent());
            result.put("pageSize", bookPage.getSize());
            result.put("pages", bookPage.getPages());
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取图书列表失败", e);
            return Result.error("获取图书列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取图书详情
     */
    @GetMapping("/{id}")
    public Result getBookById(@PathVariable Long id) {
        log.info("获取图书详情，ID: {}", id);
        
        try {
            Book book = bookService.getBookById(id);
            if (book == null) {
                return Result.error("图书不存在");
            }
            return Result.success(book);
        } catch (Exception e) {
            log.error("获取图书详情失败", e);
            return Result.error("获取图书详情失败: " + e.getMessage());
        }
    }
    
    /**
     * 导入单本图书
     */
    @PostMapping("/import")
    public Result importBook(@RequestBody Book book) {
        log.info("导入图书: {}", book.getTitle());
        
        try {
            // 检查图书是否已存在
            if (bookService.isBookExists(book.getTitle(), book.getAuthor())) {
                return Result.error("图书已存在");
            }
            
            Long bookId = bookService.importBook(book);
            if (bookId == null) {
                return Result.error("导入图书失败");
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("bookId", bookId);
            result.put("message", "图书导入成功");
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("导入图书失败", e);
            return Result.error("导入图书失败: " + e.getMessage());
        }
    }
    
    /**
     * 批量导入图书
     */
    @PostMapping("/batch-import")
    public Result batchImportBooks(@RequestBody Map<String, List<Book>> request) {
        List<Book> books = request.get("books");
        
        if (books == null || books.isEmpty()) {
            return Result.error("图书列表不能为空");
        }
        
        log.info("批量导入图书，数量: {}", books.size());
        
        try {
            int importedCount = bookService.batchImportBooks(books);
            
            Map<String, Object> result = new HashMap<>();
            result.put("importedCount", importedCount);
            result.put("totalCount", books.size());
            result.put("message", "成功导入 " + importedCount + " 本图书");
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("批量导入图书失败", e);
            return Result.error("批量导入图书失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新图书信息
     */
    @PutMapping("/{id}")
    public Result updateBook(@PathVariable Long id, @RequestBody Book book) {
        log.info("更新图书，ID: {}", id);
        
        try {
            book.setId(id);
            boolean success = bookService.updateBook(book);
            if (!success) {
                return Result.error("更新图书失败");
            }
            return Result.success("更新图书成功");
        } catch (Exception e) {
            log.error("更新图书失败", e);
            return Result.error("更新图书失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除图书
     */
    @DeleteMapping("/{id}")
    public Result deleteBook(@PathVariable Long id) {
        log.info("删除图书，ID: {}", id);
        
        try {
            boolean success = bookService.deleteBook(id);
            if (!success) {
                return Result.error("删除图书失败");
            }
            return Result.success("删除图书成功");
        } catch (Exception e) {
            log.error("删除图书失败", e);
            return Result.error("删除图书失败: " + e.getMessage());
        }
    }
    
    /**
     * 检查图书是否已存在
     */
    @GetMapping("/check-exists")
    public Result checkBookExists(
            @RequestParam String title,
            @RequestParam String author) {
        
        boolean exists = bookService.isBookExists(title, author);
        
        Map<String, Object> result = new HashMap<>();
        result.put("exists", exists);
        
        return Result.success(result);
    }
}
