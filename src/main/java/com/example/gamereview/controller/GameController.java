package com.example.gamereview.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.gamereview.dto.GameDTO;
import com.example.gamereview.dto.GameSearchDTO;
import com.example.gamereview.dto.MemberDTO;
import com.example.gamereview.service.GameService;
import com.example.gamereview.service.ReviewService;

import jakarta.servlet.http.HttpSession;

@Controller
public class GameController {
	
	@Autowired
	private GameService gameService;
	
	@Autowired
	private ReviewService reviewService;
	
	@GetMapping("/")
	public String home() {
		return "redirect:/game/list";
	}
	
//	화면 01 게임 목록 (메인)
	@GetMapping("/game/list")
	public String list(@RequestParam(name = "keyword", defaultValue = "") String keyword,
			@RequestParam(name = "genreId", required = false) List<Integer> genreIds,
			@RequestParam(name = "platformId", required = false) List<Integer> platformIds,
			@RequestParam(name = "sort", defaultValue = "name") String sort,
			@RequestParam(name = "page", defaultValue = "1") int page,
			Model model){
	
	GameSearchDTO search = new GameSearchDTO();
	search.setKeyword(keyword.trim());
    search.setGenreIds(genreIds == null ? new ArrayList<>() : genreIds);
    search.setPlatformIds(platformIds == null ? new ArrayList<>() : platformIds);
    search.setSort("rating".equals(sort) ? "rating" : "name");
	
	int totalCount = gameService.getGameCount(search);
	int totalPage = (int)Math.ceil(totalCount / (double)GameSearchDTO.PAGE_SIZE);
	
	search.setPage(Math.max(1, Math.min(page, Math.max(totalPage, 1))));
//	int lastPage = Math.max(totalPage, 1);   // 결과가 없어도 최소 1페이지
//	if (page < 1) page = 1;
//	if (page > lastPage) page = lastPage;
//	search.setPage(page);
	
	
	model.addAttribute("gameList", gameService.getGameList(search));
    model.addAttribute("genreList", gameService.getGenreList());
    model.addAttribute("platformList", gameService.getPlatformList());
    model.addAttribute("selectedGenreIds", search.getGenreIds());
    model.addAttribute("selectedPlatformIds", search.getPlatformIds());
    model.addAttribute("keyword", search.getKeyword());
    model.addAttribute("sort", search.getSort());
    model.addAttribute("pageSize", GameSearchDTO.PAGE_SIZE);
    model.addAttribute("currentPage", search.getPage());
    model.addAttribute("totalPage", totalPage);
    model.addAttribute("totalCount", totalCount);
    return "game/list";
	}
	
	
//	화면 02 게임 상세 페이지
	@GetMapping("/game/detail/{gameId}")
	public String detail(@PathVariable("gameId") int gameId,
			@RequestParam(name = "page", defaultValue = "1") int page,
			HttpSession session,
			Model model) {

		GameDTO game = gameService.getGame(gameId);
		if (game == null) {
			return "redirect:/game/list";   // 없는 게임이면 목록으로
		}
		
		// 리뷰 수, 평균 별점, 페이지 수
		int reviewCount = reviewService.getReviewCount(gameId);
		int totalPage = reviewService.getTotalPage(reviewCount);
		page = Math.max(1, Math.min(page, Math.max(totalPage, 1)));   // 1 ~ 마지막 페이지 사이로

		// 로그인 회원이 이 게임에 리뷰를 썼는지 (비회원이면 false)
		// -> 화면에서 입력 폼 대신 "이미 리뷰를 작성했습니다" 표시
		MemberDTO loginMember = (MemberDTO) session.getAttribute("loginMember");
		boolean myReviewExists = loginMember != null
				&& reviewService.hasMyReview(gameId, loginMember.getMemberId());

			model.addAttribute("game", game);
			model.addAttribute("avgRating", reviewService.getAvgRating(gameId));
			model.addAttribute("reviewCount", reviewCount);
			model.addAttribute("myReviewExists", myReviewExists);
			model.addAttribute("reviewList", reviewService.getReviewList(gameId, page));
			model.addAttribute("currentPage", page);
			model.addAttribute("totalPage", totalPage);
			return "game/detail";
		}

}
