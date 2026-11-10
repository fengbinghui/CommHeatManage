package com.commheatmanage.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class JwtAuthenticationFilter extends OncePerRequestFilter {
	private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
	private final JwtUtil jwtUtil;

	public JwtAuthenticationFilter(JwtUtil jwtUtil) {
		this.jwtUtil = jwtUtil;
	}

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
		String path = request.getRequestURI();
		// 跳过公开端点，不执行JWT验证
		return path.startsWith("/user/login") ||
				path.startsWith("/user/register") ||
				path.startsWith("/user/send-verification-code") ||
				path.startsWith("/user/verify-code") ||
				path.startsWith("/actuator/");
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
		logger.debug("[JWT Filter] Processing request for path: {}, Authorization header present: {}",
				request.getRequestURI(), authHeader != null);

		if (authHeader != null && authHeader.startsWith("Bearer ")) {
			String token = authHeader.substring(7);
			logger.debug("[JWT Filter] Validating token...");

			if (jwtUtil.validateToken(token)) {
				String username = jwtUtil.getUsernameFromToken(token);
				String role = jwtUtil.getRoleFromToken(token);

				logger.info("[JWT Filter] Token validated - username: {}, role: {}", username, role);

				List<GrantedAuthority> authorities = new ArrayList<>();
				if (role != null && !role.isEmpty()) {
					authorities.add(new SimpleGrantedAuthority(role));
					// 超级管理员继承普通管理员的所有权限
					if ("ROLE_SUPER_ADMIN".equals(role)) {
						authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
						logger.debug("[JWT Filter] Super admin granted admin authority as well");
					}
					logger.debug("[JWT Filter] Added authority: {}", role);
				}

				UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(username,
						null, authorities);
				SecurityContextHolder.getContext().setAuthentication(authentication);
				logger.debug("[JWT Filter] Authentication set for user: {}", username);
			} else {
				logger.warn("[JWT Filter] Token validation failed");
			}
		} else {
			logger.debug("[JWT Filter] No Bearer token found in Authorization header");
		}

		filterChain.doFilter(request, response);
	}
}
