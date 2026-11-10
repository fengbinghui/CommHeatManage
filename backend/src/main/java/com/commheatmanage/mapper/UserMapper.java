package com.commheatmanage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.commheatmanage.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserMapper extends BaseMapper<User> {
	User findByUsername(@Param("username") String username);

	User findByPhone(@Param("phone") String phone);

	User findByIdCard(@Param("idCard") String idCard);

	int updateActiveStatus(@Param("id") Long id, @Param("active") Boolean active);

	int updateLastLoginTime(@Param("id") Long id, @Param("lastLoginAt") java.time.LocalDateTime lastLoginAt);

	int updateEmailVerified(@Param("id") Long id, @Param("emailVerified") Boolean emailVerified);

	int updatePassword(@Param("id") Long id, @Param("password") String password);
}