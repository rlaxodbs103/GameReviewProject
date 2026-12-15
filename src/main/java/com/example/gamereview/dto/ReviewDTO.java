package com.example.gamereview.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ReviewDTO {

	private int reviewId;
	private int reviewPlaytime;
	private int reviewRating;
	private String reviewContent;
	private String reviewDate;
	
	private int gameId;
	private int memberId;
}
