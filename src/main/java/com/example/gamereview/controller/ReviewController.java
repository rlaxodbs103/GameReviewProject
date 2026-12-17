package com.example.gamereview.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.gamereview.dto.MemberDTO;
import com.example.gamereview.dto.ReviewDTO;
import com.example.gamereview.service.ReviewService;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/review")
public class ReviewController {
	
	@Autowired
	private ReviewService reviewService;
	
//	리뷰 목록 페이지 이동 GET /review/list?gameId=3&page=2
	@GetMapping("/list")
	public Map<String, Object> list(@RequestParam("gameId") int gameId,
			@RequestParam(name = "page", defaultValue = "1") int page) {

		int reviewCount = reviewService.getReviewCount(gameId);
		int totalPage = reviewService.getTotalPage(reviewCount);
		page = Math.max(1, Math.min(page, Math.max(totalPage, 1)));

		Map<String, Object> result = new HashMap<>();
		result.put("success", true);
		result.put("reviews", reviewService.getReviewList(gameId, page));
		result.put("currentPage", page);
		result.put("totalPage", totalPage);
		result.put("reviewCount", reviewCount);
		result.put("avgRating", reviewService.getAvgRating(gameId));
		return result;
	}
	
//	리뷰 등록 POST /review/write
	@PostMapping("/write")
	public Map<String, Object> write(@RequestBody ReviewDTO reviewDTO, HttpSession session){
		MemberDTO loginMember = (MemberDTO)session.getAttribute("loginMember");
		
		// 로그인 확인
		if (loginMember == null) {
			return loginRequired();
		}
		
		// 입력값 확인
		if (reviewDTO.getGameId() == null || !reviewService.isValid(reviewDTO)) {
			return fail("플레이 시간(0~99999 사이 정수), 별점, 리뷰 내용(1000자 이내)을 모두 입력해 주세요.");
		}
		
		// 1인 1게임 1리뷰 확인
		if (reviewService.hasMyReview(reviewDTO.getGameId(), loginMember.getMemberId())) {
			return fail("이미 이 게임에 리뷰를 작성했습니다.");
		}
		
		reviewDTO.setMemberId(loginMember.getMemberId());
		
		ReviewDTO saved;
		try {
			saved = reviewService.write(reviewDTO);
		} catch (DuplicateKeyException e) {
			// 등록 버튼을 빠르게 두 번 누른 경우 (DB 의 UNIQUE(GAME_ID, MEMBER_ID) 제약)
			return fail("이미 이 게임에 리뷰를 작성했습니다.");
		}
		Map<String, Object> result = success("리뷰가 등록되었습니다.", saved.getGameId());
		result.put("review", saved);   // 화면 맨 위에 새 리뷰를 추가할 때 사용
		return result;
	}
	
//	리뷰 수정 POST /review/update/{reviewId}
	@PostMapping("/update/{reviewId}")
	public Map<String, Object> update(@PathVariable("reviewId") int reviewId,
			@RequestBody ReviewDTO reviewDTO, HttpSession session){
		MemberDTO loginMember = (MemberDTO) session.getAttribute("loginMember");
		
		// 로그인 확인
		if (loginMember == null) {
			return loginRequired();
		}

		// 작성자 본인 확인 (화면에서 버튼을 숨겨도 요청은 직접 보낼 수 있으므로 서버에서 확인)
		ReviewDTO saved = reviewService.getReview(reviewId);
		if (saved == null || !saved.getMemberId().equals(loginMember.getMemberId())) {
			return fail("본인 리뷰만 수정할 수 있습니다.");
		}
		if (!reviewService.isValid(reviewDTO)) {
			return fail("플레이 시간(0~99999 사이 정수), 별점, 리뷰 내용(1000자 이내)을 모두 입력해 주세요.");
		}
		
		reviewDTO.setReviewId(reviewId);
		reviewDTO.setMemberId(loginMember.getMemberId());
		ReviewDTO updated = reviewService.update(reviewDTO);

		Map<String, Object> result = success("리뷰가 수정되었습니다.", saved.getGameId());
		result.put("review", updated);   // 화면의 리뷰 내용을 바꿀 때 사용
		return result;
	}
	
//	리뷰 삭제 POST /review/delete/{reviewId}
	@PostMapping("/delete/{reviewId}")
	public Map<String, Object> delete(@PathVariable("reviewId") int reviewId, HttpSession session) {
		MemberDTO loginMember = (MemberDTO) session.getAttribute("loginMember");
		if (loginMember == null) {
			return loginRequired();
		}

		ReviewDTO saved = reviewService.getReview(reviewId);
		if (saved == null || !saved.getMemberId().equals(loginMember.getMemberId())) {
			return fail("본인 리뷰만 삭제할 수 있습니다.");
		}

		reviewService.delete(reviewId, loginMember.getMemberId());
		return success("리뷰가 삭제되었습니다.", saved.getGameId());
	}
	
//	응답 Map
//	success : 바뀐 리뷰 수와 평균 별점을 같이 보내서 위쪽 별점 통계 같이 고침
	private Map<String, Object> success(String message, int gameId) {
		Map<String, Object> result = new HashMap<>();
		result.put("success", true);
		result.put("message", message);
		result.put("reviewCount", reviewService.getReviewCount(gameId));
		result.put("avgRating", reviewService.getAvgRating(gameId));
		return result;
	}

	private Map<String, Object> fail(String message) {
		Map<String, Object> result = new HashMap<>();
		result.put("success", false);
		result.put("message", message);
		return result;
	}
	
	private Map<String, Object> loginRequired() {
		Map<String, Object> result = fail("로그인이 필요합니다.");
		result.put("loginRequired", true); // js가 로그인 화면으로 보냄
		return result;
	}
	
}
