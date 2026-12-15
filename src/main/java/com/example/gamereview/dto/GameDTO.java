package com.example.gamereview.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class GameDTO {
	
	private int gameId;
    private String gameName;
    private String gameDesc;
    private String gameRelease;
    
//  GAME 테이블에는 없는 값
    private String mainImg;
    private String playImg;
	
    private String genres;
    private String platforms;
    private double avgRating; // 평균 별점
}
