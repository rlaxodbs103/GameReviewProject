package com.example.gamereview.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.gamereview.dto.ReviewDTO;

@Mapper
public interface ReviewMapper {
	
//	게임의 리뷰 목록
	List<ReviewDTO> selectReviewList(@Param("gameId") int gameId,
			@Param("offset") int offset, @Param("size") int size);
	
//	게임의 리뷰 수
	int countReview(@Param("gameId") int gameId);
	
//	게임의 평균 별점
	double selectAvgRating(@Param("gameId") int gameId);
	
//	회원이 해당 게임 리뷰 작성 여부 확인
	int countMyReview(@Param("gameId") int gameId, @Param("memberId") int memberId);
	
//	리뷰 한 개 조회
	ReviewDTO selectReviewById(@Param("reviewId") int reviewId);
	
//	리뷰 등록
	void insertReview(ReviewDTO reviewDTO);
	
//	리뷰 수정
	void updateReview(ReviewDTO reviewDTO);
	
//	리뷰 삭제
	void deleteReview(@Param("reviewId") int reviewId, @Param("memberId") int memberId);
}
