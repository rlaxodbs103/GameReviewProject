package com.example.gamereview.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.gamereview.dto.MemberDTO;
import com.example.gamereview.mapper.MemberMapper;

@Service
public class MemberService {
	
	@Autowired
	private MemberMapper memberMapper;
	
	
//	회원가입
	public void join(MemberDTO memberDTO) {
		memberMapper.insertMember(memberDTO);
	}
	
//	아이디 중복확인
	public boolean isLoginIdDuplicated(String loginId) {
		return memberMapper.countByLoginId(loginId) > 0;
	}
	
//	로그인	
	public MemberDTO login(String loginId, String pwd) {
		return memberMapper.selectByLoginIdAndPwd(loginId, pwd);
	}	
	
//	null 이거나 공백만 있는 문자열이면 true
	private boolean isBlank(String value) {
		return value == null || value.isBlank();
	}
	
//	필수 입력 확인
	public boolean isJoinInputValid(MemberDTO memberDTO) {
		return !isBlank(memberDTO.getMemberLoginId())
			&& !isBlank(memberDTO.getMemberPwd())
			&& !isBlank(memberDTO.getMemberName())
			&& memberDTO.getMemberBirth() != null
			&& !isBlank(memberDTO.getMemberPhone());
	
	}
}
