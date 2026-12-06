const form = document.getElementById('dateSearchForm');
const periodInput = document.getElementById('periodInput');
// 버튼 불러오기
const periodButtons = document.querySelectorAll('.period-btn');
// 달력 input 불러오기
const startDateInput = document.getElementById('startDate');
const endDateInput = document.getElementById('endDate');
// 날짜의 형태 지정 "2026-12-05"
function formatDate(date) {
    const year = date.getFullYear();
    const month = String(date.getMonth()+1).padStart(2,'0');
    const day = String(date.getDate()).padStart(2,'0');

    return `${year}-${month}-${day}`;
}
// 버튼 하나하나에 이벤트 걸기
periodButtons.forEach((periodBtn) => {
    periodBtn.addEventListener('click',() => {
        // dataset이 data-period의 값을 읽어 옴
        const period = periodBtn.dataset.period;
        // 어떤 버튼을 눌렀는지 hidden input에 저장
        periodInput.value = period;

        if (period === 'all'){
            // '전체' 버튼 클릭이면 달력 둘 다 비우기
            startDateInput.value = '';
            endDateInput.value = '';
        } else {
            // 시작일(1/3/6개월 전을 만들어줄 오늘 날짜)과 종료일(고정값인 오늘 날짜)
            const start = new Date();
            const today = new Date();

            if (period === '1m') {
                // start의 month를 get해서 -1 한 값을 start의 month에 set해라 (1개월 전)
                start.setMonth(start.getMonth()-1);
            } else if (period === '3m') {
                start.setMonth(start.getMonth()-3);
            } else if (period === '6m') {
                start.setMonth(start.getMonth()-6);
            }

            // 달력 칸에 formatDate(yyyy-MM-dd) 형식으로 채워넣기
            startDateInput.value = formatDate(start);
            endDateInput.value = formatDate(today);
        }

        // 버튼 누르자마자 바로 검색 실행
        form.submit();
    });
});

// periodInput.value = ''; 이면 전체를 눌렀을 때와 동일해서 periodInput.value = 'custom'; 으로 수정
startDateInput.addEventListener('change',() => { periodInput.value = 'custom'; });
endDateInput.addEventListener('change',() => { periodInput.value = 'custom'; });