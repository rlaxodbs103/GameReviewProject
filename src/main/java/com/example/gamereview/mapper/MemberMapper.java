package com.example.gamereview.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.gamereview.dto.MemberDTO;

@Mapper
public interface MemberMapper {
	
	
//	회원가입
	void insertMember(MemberDTO memberDTO);
	
//	중복확인
	int countByLoginId(@Param("loginId") String loginId);
	
//	로그인
	MemberDTO selectByLoginIdAndPwd(@Param("loginId") String loginId,
			@Param("pwd") String pwd);
}
