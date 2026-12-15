package com.example.gamereview.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.gamereview.dto.GameDTO;
import com.example.gamereview.dto.GameSearchDTO;
import com.example.gamereview.dto.GenreDTO;
import com.example.gamereview.dto.PlatformDTO;
import com.example.gamereview.mapper.GameMapper;

@Service
public class GameService {
	
	@Autowired
	private GameMapper gameMapper;
	
	public List<GameDTO> getGameList(GameSearchDTO search){
		return gameMapper.selectGameList(search);
	}
	
	public int getGameCount(GameSearchDTO search) {
		return gameMapper.countGameList(search);
	}
	
	public GameDTO getGame(int gameId){
		return gameMapper.selectGameById(gameId);
	}
	
	public List<GenreDTO> getGenreList(){
		return gameMapper.selectGenreList();
	}
	
	public List<PlatformDTO> getPlatformList(){
		return gameMapper.selectPlatformList();
	}
	
}
