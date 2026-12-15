package com.example.gamereview.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.gamereview.dto.GameDTO;
import com.example.gamereview.dto.GameSearchDTO;
import com.example.gamereview.dto.GenreDTO;
import com.example.gamereview.dto.PlatformDTO;

@Mapper
public interface GameMapper {
	
	List<GameDTO> selectGameList(GameSearchDTO search);
	
	int countGameList(GameSearchDTO search);
	
	GameDTO selectGameById(@Param("gameId") int gameId);
	
	List<GenreDTO> selectGenreList();
	
	List<PlatformDTO> selectPlatformList();
}
