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

import jakarta.servlet.http.HttpSession;

@Controller
public class GameController {
	
	@Autowired
	private GameService gameService;
	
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
		
		MemberDTO loginMember = (MemberDTO)session.getAttribute("loginMember");
		model.addAttribute("game", game);
		
		return "game/detail";
	}
	
	
	
}
