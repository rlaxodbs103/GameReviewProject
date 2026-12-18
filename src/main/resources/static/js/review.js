// 지금 보고 있는 페이지
let currentPage = 1;

// 상단 평균 별점, 리뷰 총 개수 갱신 
function updateSummary(reviewCount, avgRating){
	document.getElementById('avgRating').textContent = Number(avgRating).toFixed(1);
	document.getElementById('reviewCountTop').textContent = reviewCount;
	document.getElementById('reviewCount').textContent = reviewCount;
}

// 수정 버튼 - 리뷰 내용을 숨기고 수정 폼 출력
function editReview(btn){
	const card = btn.closest('.review-card');
	
	card.querySelector('.edit-playtime').value = card.querySelector('.review-playtime').textContent;
	card.querySelector('.edit-rating').value = card.querySelector('.review-rating').textContent;
	card.querySelector('.edit-content').value = card.querySelector('.review-content').textContent;
	
	card.querySelector('.edit-form').hidden = false;
	card.querySelector('.review-actions').hidden = true;
	card.querySelector('.review-content').hidden = true;
}

// 수정 취소 버튼 - 수정 폼을 숨기고 다시 원래 내용 출력
function cancelEdit(btn){
	const card = btn.closest('.review-card');
	
	card.querySelector('.edit-form').hidden = true;
	card.querySelector('.review-actions').hidden = false;
	card.querySelector('.review-content').hidden = false;
}

// 리뷰 카드 DOM 요소 만들기
function makeReviewCard(review){
	const loginMemberId = parseInt(document.getElementById('loginMemberId').value);
	const mine = (review.memberId === loginMemberId);
	
	// 새 article 요소 만들기
	const card = document.createElement('article');
	card.className = mine ? 'review-card mine' : 'review-card';
	card.dataset.reviewId = review.reviewId; // 수정, 삭제할때 리뷰 번호를 읽음
	
	// 별 개수에 따라 별점에 별 색깔 노란색으로 채우기
	const stars = '<span class="on">' + '★'.repeat(review.reviewRating) + '</span>'
	+ '<span class="off">' + '★'.repeat(5 - review.reviewRating) + '</span>';
	
	// 내 리뷰면 '내 리뷰' 표기 + 수정, 삭제 버튼 추가
	const badge = mine ? '<span class="badge-mine">내 리뷰</span>' : '';
	const editArea = mine ?
		`<div class="edit-form" hidden>
			<div class="form-inline">
				<label class="inline-label">플레이 시간
					<input type="number" class="field w-110 edit-playtime" min="0" max="99999"> 시간
				</label>
				<label class="inline-label">별점
					<select class="field w-120 edit-rating">
						<option value="5">5점</option>
						<option value="4">4점</option>
						<option value="3">3점</option>
						<option value="2">2점</option>
						<option value="1">1점</option>
					</select>
				</label>
			</div>
			<textarea class="field area edit-content" maxlength="1000"></textarea>
			<div class="edit-buttons">
				<button type="button" class="btn btn-outline" onclick="cancelEdit(this)">취소</button>
				<button type="button" class="btn btn-primary" onclick="updateReview(this)">저장</button>
			</div>
		</div>
		<div class="review-actions">
			<button type="button" class="btn btn-outline btn-sm" onclick="editReview(this)">수정</button>
			<button type="button" class="btn btn-danger-outline btn-sm" onclick="deleteReview(this)">삭제</button>
		</div>` : '';
		
	// 위에 만든 article요소에 내용 넣기
	card.innerHTML =
		`<div class="review-top">
			<div class="review-writer">
				<strong class="review-author"></strong>${badge}
				<span class="review-date muted small">${review.reviewDate}</span>
			</div>
			<div class="review-score">
				<span>플레이 시간 <b class="review-playtime">${review.reviewPlaytime}</b>시간</span>
				<span class="stars">${stars}</span>
				<b><span class="review-rating">${review.reviewRating}</span>점</b>
				</div>
			</div>
		<p class="review-content"></p>` + editArea;
	
	// 작성자와 리뷰 내용은 사용자가 입력한 글 -> textContent
	card.querySelector('.review-author').textContent = review.memberLoginId;
	card.querySelector('.review-content').textContent = review.reviewContent;
	
	return card;
}

// 페이지 번호 버튼 출력
function renderPaging(page, totalPage){
	const paging = document.getElementById('reviewPaging');
	currentPage = page;
	
	// 페이지가 1개 이하면 버튼 없음
	if(totalPage <= 1){
		paging.innerHTML = '';
		return;
	}

	const startPage = Math.floor((page - 1) / 5) * 5 + 1;
	const endPage = Math.min(startPage + 4, totalPage);

	// 이전 버튼 (1페이지면 disabled)
	let html = `<button type="button" class="page-btn" onclick="loadReviews(${page - 1})"
		        ${page <= 1 ? 'disabled' : ''}>&lsaquo;</button>`;

	// 번호 버튼 (지금 페이지는 active로 버튼 강조)
	for(let i = startPage; i <= endPage; i++){
		html += `<button type="button" class="page-btn ${i === page ? 'active' : ''}"
		         onclick="loadReviews(${i})">${i}</button>`;
		}

	// 다음 버튼 (마지막 페이지면 disabled)
	html += `<button type="button" class="page-btn" onclick="loadReviews(${page + 1})"
	         ${page >= totalPage ? 'disabled' : ''}>&rsaquo;</button>`;

	paging.innerHTML = html;
}

// 리뷰 목록 불러오기(Ajax) -> 페이지 번호를 누르거나 리뷰 등록, 수정, 삭제 후 실행
// GET /review/list?gameId=3&page=2
async function loadReviews(page){
	const gameId = document.getElementById('gameId').value;
	
	try{
		const response = await fetch('/review/list?gameId=' + gameId + '&page=' + page);
		const result = await response.json();
		
		if(result.success){
			const list = document.getElementById('reviewList');
			const empty = document.getElementById('reviewEmpty');
			
			// 기존 리뷰 카드들 모두 삭제(1개밖에 없던 리뷰가 삭제되면 empty 문구 사용해야하므로 문구는 남겨둠)
			list.querySelectorAll('.review-card').forEach(card => card.remove());
			
			// 받아온 리뷰들 문구 앞에 차례대로 추가
			result.reviews.forEach(review => list.insertBefore(makeReviewCard(review), empty));
			
			// 받아온 리뷰가 하나도 없을때만 '리뷰 없음' 문구 표시(있을때는 hidden으로 문구 숨김)
			empty.hidden = result.reviews.length > 0;
			
			updateSummary(result.reviewCount, result.avgRating); // 리뷰 개수, 별점 갱신
			renderPaging(result.currentPage, result.totalPage); // 페이지 번호 갱신
		}
		
	}catch(error){
		alert("리뷰 목록을 불러오지 못했습니다.")
		console.log(error);
	}
}	
// 리뷰 등록(Ajax) -> 등록 버튼을 누르면 submit
// POST /review/write
async function submitReview(){
	
	const gameId = document.getElementById('gameId').value;
	const playtimeInput = document.getElementById('reviewPlaytime');
	const ratingInput = document.getElementById('reviewRating');
	const contentInput = document.getElementById('reviewContent');
	const content = contentInput.value.trim();
	
	// 입력하지 않으면 함수 종료
	if(!playtimeInput.value || !ratingInput.value || !content){
		alert('플레이 시간, 별점, 리뷰 내용을 모두 입력해주세요.');
		return;		
	}
	
	try{
		const response = await fetch('/review/write',{
			method : 'POST',
			headers : {'Content-Type' : 'application/json'},
			body : JSON.stringify({
				gameId : parseInt(gameId),
				reviewPlaytime : parseInt(playtimeInput.value),
				reviewRating : parseInt(ratingInput.value),
				reviewContent : content
			})	
		});
		
		const result = await response.json();
		
		// 등록 성공 시, 입력 폼을 숨기고 이미 리뷰를 작성했습니다 표시
		if(result.success){
			document.getElementById('reviewForm').hidden = true;
			document.getElementById('writtenBox').hidden = false;
			
			// 입력창 초기화
			playtimeInput.value = '';
			ratingInput.value = '';
			contentInput.value = '';
			
			// 1페이지 다시 불러오기
			loadReviews(1);
		}else{
			// 등록 실패 (로그인 필요, 이미 작성함 등)
			alert(result.message || '리뷰 등록에 실패했습니다.')
			if(result.loginRequired) location.href = '/member/login';
		}
	}catch(error){
		// 네트워크 오류 등 예외 상황 처리
		alert('오류가 발생했습니다.')
		console.log(error);
	}
}

// 리뷰 수정(Ajax) - 수정 폼에서 저장 버튼을 누르면 submit
// POST /review/update/{reviewId}
async function updateReview(btn){
	const card = btn.closest('.review-card');
	const reviewId = card.dataset.reviewId;
	
	const playtime = card.querySelector('.edit-playtime').value;
	const rating = card.querySelector('.edit-rating').value;
	const content = card.querySelector('.edit-content').value.trim();
	
	if(!playtime || !rating || !content){
		alert('플레이 시간, 별점, 리뷰 내용을 모두 입력해주세요.');
		return;
	}
	
	try{
		const response = await fetch('/review/update/' + reviewId,{
			method : 'POST',
			headers : {'Content-Type' : 'application/json'},
			body : JSON.stringify({
				reviewPlaytime : parseInt(playtime),
				reviewRating : parseInt(rating),
				reviewContent : content
			})
		});
		
		const result = await response.json();
		
		if(result.success){
			loadReviews(currentPage);
		}else{
			alert(result.message || '리뷰 수정에 실패했습니다.')
			if(result.loginRequired) location.href = '/member/login';
		}
		
	}catch(error){
		alert('오류가 발생했습니다.')
		console.log(error);
	}
}

// 리뷰 삭제(Ajax) - 삭제 버튼을 누르면 confirm 후 삭제
async function deleteReview(btn){
	if(!confirm('리뷰를 삭제하시겠습니까?')){
		return;
	}
	
	const reviewId = btn.closest('.review-card').dataset.reviewId;
	
	try{
		const response = await fetch('/review/delete/' + reviewId,{
			method : 'POST'
		});
		
		const result = await response.json();
		
		// 삭제 성공 시, 다시 리뷰 입력 폼 표시
		if(result.success){
			document.getElementById('reviewForm').hidden = false;
			document.getElementById('writtenBox').hidden = true;
			
			loadReviews(currentPage);
		}else{
			alert(result.message || '리뷰 삭제에 실패했습니다.');
			if(result.loginRequired) location.href = '/member/login';
		}
		
	}catch(error){
		alert('오류가 발생했습니다.')
		console.log(error);
	}
}

renderPaging(parseInt(document.getElementById('currentPage').value),
			 parseInt(document.getElementById('totalPage').value));

