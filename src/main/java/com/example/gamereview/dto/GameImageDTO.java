package com.example.gamereview.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class GameImageDTO {
	
	private int imageId;
    private int gameId;
    private String imageType;
    private String imageFile;
}
