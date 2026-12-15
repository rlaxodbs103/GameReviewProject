package com.example.gamereview.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class GameSearchDTO {
	public static final int PAGE_SIZE = 5;

    private String keyword = "";
    private List<Integer> genreIds = new ArrayList<>();      // AND 조건
    private List<Integer> platformIds = new ArrayList<>();   // OR 조건
    private String sort = "name";                            // name | rating
    private int page = 1;

    public int getSize() {
        return PAGE_SIZE;
    }

    public int getOffset() {
        return (page - 1) * PAGE_SIZE;
    }

    /* 선택한 장르 개수 */
    public int getGenreCount() {
        return genreIds == null ? 0 : genreIds.size();
    }
}
