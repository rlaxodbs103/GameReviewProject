/* 아이디 입력 폼 밑에 문구 내용 변경 및 타입에 따라 색상 변경 */
function showIdMsg(text, type){
	const msg = document.getElementById('checkIdMsg');
	msg.textContent = text;
	msg.className = 'field-msg ' + type;
}


async function checkLoginId(){
	const loginId = document.getElementById('memberLoginId').value.trim();
	
	/* 아이디를 입력하지 않은 경우 함수 종료 */
	if(!loginId){
		showIdMsg('아이디를 입력한 뒤 확인해주세요.', 'error');
		return;
	}
	
	try{
		const response = await fetch('/member/checkId?loginId=' + encodeURIComponent(loginId));
		const result = await response.json();
		
		if(result.available){
			checkLoginId = loginId;
			showIdMsg('가입 가능한 아이디입니다.', 'ok')
		}else{
			checkLoginId = null;
			showIdMsg('이미 사용중인 아이디입니다.', 'error')
		}
	}catch(error){
		/* 서버 오류 등 오류 발생*/
		checkLoginId = null;
		showIdMsg('중복 확인에 실패했습니다. 잠시 후 다시 시도해 주세요.', 'error');
		console.log(error);
	}
}