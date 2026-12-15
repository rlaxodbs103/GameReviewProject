package com.example.gamereview.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.gamereview.dto.MemberDTO;
import com.example.gamereview.service.MemberService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/member")
public class MemberController {

	@Autowired
	private MemberService memberService;
	
//	회원가입 폼으로 이동 GET /member/join
	@GetMapping("/join")
	public String joinForm() {
		return "member/join";
	}
	
//	아이디 중복 확인 (비동기) GET /member/checkId?loginId=아이디
//	사용가능한 아이디면 세션에 등록, 가입할 때 같은 아이디인지 다시 확인
	@GetMapping("/checkId")
	@ResponseBody
	public Map<String, Boolean> checkId(@RequestParam("loginId") String loginId,
			HttpSession session){
		String id = loginId.trim();
		boolean available = !id.isEmpty() && !memberService.isLoginIdDuplicated(id); 
	
		if(available) {
			session.setAttribute("checkedLoginId", id);
		}else {
			session.removeAttribute("checkedLoginId");
		}
		return Map.of("available", available);
	}
	
//	회원가입 처리 POST /member/join
	@PostMapping("/join")
	public String join(MemberDTO memberDTO, HttpSession session, RedirectAttributes redirectAttributes) {
		// 중복확인을 했는지 확인
		String checkedLoginId = (String)session.getAttribute("checkedLoginId");
		String loginId = memberDTO.getMemberLoginId() == null ? "" : memberDTO.getMemberLoginId().trim();
		if (checkedLoginId == null || !checkedLoginId.equals(loginId)) {
			redirectAttributes.addFlashAttribute("errorMsg", "아이디 중복 확인을 해 주세요.");
			return "redirect:/member/join";
		}
		memberDTO.setMemberLoginId(loginId);
		
		// 모든 입력값이 채워졌는지 확인
		if (!memberService.isJoinInputValid(memberDTO)) {
			redirectAttributes.addFlashAttribute("errorMsg", "모든 항목을 입력해 주세요.");
			return "redirect:/member/join";
		}

		// 3) 아이디 중복확인 - DB에 이미 같은 아이디가 있으면 가입 불가
		if (memberService.isLoginIdDuplicated(loginId)) {
			session.removeAttribute("checkedLoginId");
			redirectAttributes.addFlashAttribute("errorMsg", "이미 사용 중인 아이디입니다. 다른 아이디를 입력해 주세요.");
			return "redirect:/member/join";
		}
		
		// 회원 정보에 중복확인 여부는 필요없으므로 세션에서 지운다
		memberService.join(memberDTO);
		session.removeAttribute("checkedLoginId");
		return "redirect:/member/login";
		
	}
	
//	로그인 폼으로 이동 GET /member/login
	@GetMapping("/login")
	public String loginForm() {
		return "member/login";
	}
	
//	로그인 처리 POST /member/login
	@PostMapping("/login")
	public String login(@RequestParam("loginId") String loginId,
						@RequestParam("pwd") String pwd,
						HttpSession session,
						RedirectAttributes redirectAttributes) {
		MemberDTO loginMember = memberService.login(loginId, pwd);
		
		if(loginMember == null) {
			redirectAttributes.addFlashAttribute("error", "아이디 또는 비밀번호가 올바르지 않습니다.");
			return "redirect:/member/login";
		}
		
		session.setAttribute("loginMember", loginMember);
		return "redirect:/game/list";
	}
	
//	로그아웃 GET /member/logout
	@GetMapping("/logout")
	public String logout(HttpSession session) {
		session.removeAttribute("loginMember");
		return "redirect:/game/list";
	}
}
