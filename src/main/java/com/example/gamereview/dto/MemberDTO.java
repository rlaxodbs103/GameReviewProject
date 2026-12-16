package com.example.gamereview.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class MemberDTO {

	private Integer memberId;
	private String memberLoginId;
	private String memberPwd;
	private String memberName;
	private String memberBirth;
	private String memberPhone;
	
}
