package com.example.learningplatform.controller;

import com.example.learningplatform.entity.UserBehavior;
import com.example.learningplatform.mapper.UserBehaviorMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/test")
public class TestController {

    @Autowired
    private UserBehaviorMapper userBehaviorMapper;

    @GetMapping("/insert-test-data")
    public Map<String, Object> insertTestData() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 清空现有测试数据（保留user_id=1的数据）
            List<UserBehavior> existing = userBehaviorMapper.selectByUserId(1L);
            
            // 删除非user_id=1的数据
            userBehaviorMapper.delete(null);
            
            // 重新插入user_id=1的数据
            UserBehavior b1 = new UserBehavior();
            b1.setUserId(1L);
            b1.setResourceId(413L);
            b1.setBehaviorType("view");
            b1.setCreateTime(LocalDateTime.now().minusDays(5));
            userBehaviorMapper.insert(b1);
            
            UserBehavior b2 = new UserBehavior();
            b2.setUserId(1L);
            b2.setResourceId(414L);
            b2.setBehaviorType("view");
            b2.setCreateTime(LocalDateTime.now().minusDays(4));
            userBehaviorMapper.insert(b2);
            
            UserBehavior b3 = new UserBehavior();
            b3.setUserId(1L);
            b3.setResourceId(422L);
            b3.setBehaviorType("view");
            b3.setCreateTime(LocalDateTime.now().minusDays(3));
            userBehaviorMapper.insert(b3);
            
            UserBehavior b4 = new UserBehavior();
            b4.setUserId(1L);
            b4.setResourceId(437L);
            b4.setBehaviorType("view");
            b4.setCreateTime(LocalDateTime.now().minusDays(2));
            userBehaviorMapper.insert(b4);
            
            UserBehavior b5 = new UserBehavior();
            b5.setUserId(1L);
            b5.setResourceId(413L);
            b5.setBehaviorType("download");
            b5.setCreateTime(LocalDateTime.now().minusDays(1));
            userBehaviorMapper.insert(b5);
            
            // 用户2：偏好数学类资源（与用户1相似）
            long[][] user2Behaviors = {
                {2L, 413L, 1}, {2L, 414L, 1}, {2L, 415L, 1}, {2L, 422L, 1}, {2L, 413L, 3}, {2L, 414L, 4}
            };
            for (int i = 0; i < user2Behaviors.length; i++) {
                UserBehavior ub = new UserBehavior();
                ub.setUserId(user2Behaviors[i][0]);
                ub.setResourceId(user2Behaviors[i][1]);
                ub.setBehaviorType(getBehaviorType((int) user2Behaviors[i][2]));
                ub.setCreateTime(LocalDateTime.now().minusDays(10 - i));
                userBehaviorMapper.insert(ub);
            }
            
            // 用户3：偏好语文类资源
            long[][] user3Behaviors = {
                {3L, 430L, 1}, {3L, 431L, 1}, {3L, 432L, 1}, {3L, 433L, 1}, {3L, 430L, 3}, {3L, 431L, 4}
            };
            for (int i = 0; i < user3Behaviors.length; i++) {
                UserBehavior ub = new UserBehavior();
                ub.setUserId(user3Behaviors[i][0]);
                ub.setResourceId(user3Behaviors[i][1]);
                ub.setBehaviorType(getBehaviorType((int) user3Behaviors[i][2]));
                ub.setCreateTime(LocalDateTime.now().minusDays(10 - i));
                userBehaviorMapper.insert(ub);
            }
            
            // 用户4：偏好英语类资源
            long[][] user4Behaviors = {
                {4L, 434L, 1}, {4L, 435L, 1}, {4L, 436L, 1}, {4L, 437L, 1}, {4L, 434L, 3}, {4L, 435L, 4}
            };
            for (int i = 0; i < user4Behaviors.length; i++) {
                UserBehavior ub = new UserBehavior();
                ub.setUserId(user4Behaviors[i][0]);
                ub.setResourceId(user4Behaviors[i][1]);
                ub.setBehaviorType(getBehaviorType((int) user4Behaviors[i][2]));
                ub.setCreateTime(LocalDateTime.now().minusDays(10 - i));
                userBehaviorMapper.insert(ub);
            }
            
            // 用户5：偏好物理类资源
            long[][] user5Behaviors = {
                {5L, 417L, 1}, {5L, 418L, 1}, {5L, 419L, 1}, {5L, 420L, 1}, {5L, 417L, 3}, {5L, 418L, 4}
            };
            for (int i = 0; i < user5Behaviors.length; i++) {
                UserBehavior ub = new UserBehavior();
                ub.setUserId(user5Behaviors[i][0]);
                ub.setResourceId(user5Behaviors[i][1]);
                ub.setBehaviorType(getBehaviorType((int) user5Behaviors[i][2]));
                ub.setCreateTime(LocalDateTime.now().minusDays(10 - i));
                userBehaviorMapper.insert(ub);
            }
            
            List<UserBehavior> allBehaviors = userBehaviorMapper.selectByUserId(1L);
            
            result.put("success", true);
            result.put("message", "测试数据插入成功");
            result.put("user1_behavior_count", allBehaviors.size());
            result.put("total_test_users", 5);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "插入测试数据失败: " + e.getMessage());
            e.printStackTrace();
        }
        
        return result;
    }
    
    private String getBehaviorType(int type) {
        switch (type) {
            case 1: return "view";
            case 2: return "download";
            case 3: return "collect";
            case 4: return "comment";
            default: return "view";
        }
    }
}
