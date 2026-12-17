package com.example.gamereview.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ReviewDTO {

	private Integer reviewId;
	private int reviewPlaytime;
	private int reviewRating;
	private String reviewContent;
	private String reviewDate;
	
	private Integer gameId;
	private Integer memberId;
	
	private String memberLoginId;
}
