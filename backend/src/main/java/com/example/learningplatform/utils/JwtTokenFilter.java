package com.example.learningplatform.utils;

import com.example.learningplatform.entity.User;
import com.example.learningplatform.service.UserService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.security.Key;
import java.util.ArrayList;
import java.util.List;

public class JwtTokenFilter extends OncePerRequestFilter {
    // 配置JWT密钥
    @Value("${jwt.secret}")
    private String secretKey;
    
    @Autowired
    private UserService userService;
    
    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(secretKey.getBytes());
    }
    // 从请求头中获取token
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String token = getTokenFromRequest(request);
        
        if (token != null && validateToken(token)) {
            Claims claims = getClaimsFromToken(token);
            String username = claims.getSubject();
            
            // 从数据库获取用户角色
            User user = userService.getUserByUsername(username);
            List<SimpleGrantedAuthority> authorities = new ArrayList<>();
            if (user != null && user.getRole() != null) {
                authorities.add(new SimpleGrantedAuthority("ROLE_" + user.getRole()));
            }
            
            UserDetails userDetails = new org.springframework.security.core.userdetails.User(
                    username, "", authorities);
            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    userDetails, null, authorities);
            
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }
        
        filterChain.doFilter(request, response);
    }
    
    private String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
    // 验证token是否有效
    // 如果token有效，返回true
    // 如果token无效，返回false
    private boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    private Claims getClaimsFromToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())// 设置签名密钥
                .build()//构建解析器
                .parseClaimsJws(token)//解析token并验证签名
                .getBody();
    }
}