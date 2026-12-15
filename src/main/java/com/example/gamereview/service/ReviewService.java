package com.example.gamereview.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.gamereview.dto.ReviewDTO;
import com.example.gamereview.mapper.ReviewMapper;

@Service
public class ReviewService {
	
	public static final int PAGE_SIZE = 5;
	
	@Autowired
	private ReviewMapper reviewMapper;
	
//	리뷰 목록
	public List<ReviewDTO> getReviewList(int gameId, int page){
		return reviewMapper.selectReviewList(gameId, (page-1) * PAGE_SIZE, PAGE_SIZE);
	}
	
//	전체 페이지 수
	public int getTotalPage(int reviewCount) {
		return (int)Math.ceil((double)reviewCount / PAGE_SIZE);
	}
	
//	리뷰 수
	public int getReviewCount(int gameId) {
		return reviewMapper.countReview(gameId);
	}
	
//	평균 별점
	public double getAvgRating(int gameId) {
		return reviewMapper.selectAvgRating(gameId);
	}
	
//	회원이 해당 게임 리뷰 작성 여부 확인
	public boolean hasMyReview(int gameId, int memberId) {
		return reviewMapper.countMyReview(gameId, memberId) > 0;
	}
	
//	리뷰 한 개 조회
	public ReviewDTO getReview(int reviewId) {
		return reviewMapper.selectReviewById(reviewId);
	}
	
//	입력값 확인(내용, 플레이 시간, 별점)
	public boolean isValid(ReviewDTO reviewDTO) {
		String content = reviewDTO.getReviewContent();
		Integer playtime = reviewDTO.getReviewPlaytime();
		Integer rating = reviewDTO.getReviewRating();
		
		return content != null && !content.isBlank() && content.trim().length() <= 1000
				&& playtime != null && playtime >= 0 && playtime <= 99999
				&& rating != null && rating >= 1 && rating <= 5;
	}
	
//	리뷰 등록 -> 방금 등록한 리뷰를 돌려줌
	@Transactional
	public ReviewDTO write(ReviewDTO reviewDTO) {
		reviewDTO.setReviewContent(reviewDTO.getReviewContent().trim());
		reviewMapper.insertReview(reviewDTO);
		
		return reviewMapper.selectReviewById(reviewDTO.getReviewId());
	}
	
//	리뷰 수정 -> 수정된 리뷰를 돌려줌
	@Transactional
	public ReviewDTO update(ReviewDTO reviewDTO) {
		reviewDTO.setReviewContent(reviewDTO.getReviewContent().trim());
		reviewMapper.updateReview(reviewDTO);
		
		return reviewMapper.selectReviewById(reviewDTO.getReviewId());
	}
	
//	리뷰 삭제
	@Transactional
	public void delete(int reviewId, int memberId) {
		reviewMapper.deleteReview(reviewId, memberId);
	}
}






