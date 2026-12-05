/*
 * 대여 신청(borrowerRequest.html) 및 신청 수정(borrowerRequestEdit.html) 공통 스크립트
 * - 선택 가능한 최소 날짜(내일 또는 물품 대여 가능 시작일) 제한
 * - 시작일 변경 시 종료일 최소값(+1일) 자동 보정
 * - 기존 예약 기간과의 중복 안내(#dateError)
 * - 예상 대여 금액 실시간 계산(1일 대여료 × 양 끝 날짜 포함 일수)
 * - 폼 제출 시 hidden input에 서버 형식(T00:00 / T23:59) 전달
 */
document.addEventListener('DOMContentLoaded', () => {
    const form = document.querySelector('.rental-form');
    const startInput = document.getElementById('rentalStartDateInput');
    const endInput = document.getElementById('rentalEndDateInput');
    const startHiddenInput = document.getElementById('rentalStartDate');
    const endHiddenInput = document.getElementById('rentalEndDate');
    const reservedPeriods = Array.from(document.querySelectorAll('#reservedPeriods span'));
    const dateError = document.getElementById('dateError');
    const priceEstimate = document.getElementById('priceEstimate');
    const estimatedPriceText = document.getElementById('estimatedPriceText');
    const estimatedPriceDetail = document.getElementById('estimatedPriceDetail');

    if (!form || !startInput || !endInput) {
        return;
    }

    const MAX_INT_AMOUNT = 2147483647;

    function formatLocalDate(date) {
        return [
            date.getFullYear(),
            String(date.getMonth() + 1).padStart(2, '0'),
            String(date.getDate()).padStart(2, '0')
        ].join('-');
    }

    // 'YYYY-MM-DD'에 하루를 더한 문자열 반환 (타임존 오차 방지)
    function addOneDay(dateString) {
        const [year, month, day] = dateString.split('-').map(Number);
        return formatLocalDate(new Date(year, month - 1, day + 1));
    }

    // 'YYYY-MM-DD' 문자열을 타임존 오차가 없는 UTC 기준 밀리초로 변환
    function parseDateToUtcMs(dateString) {
        const [year, month, day] = dateString.split('-').map(Number);
        return Date.UTC(year, month - 1, day);
    }

    // 시작일은 내일부터(또는 물품의 대여 가능 시작일 중 더 늦은 날짜부터) 선택 가능
    const tomorrow = new Date();
    tomorrow.setDate(tomorrow.getDate() + 1);
    const tomorrowString = formatLocalDate(tomorrow);
    const availableFrom = startInput.dataset.availableFrom;
    const minStartDate = availableFrom && availableFrom > tomorrowString ? availableFrom : tomorrowString;

    startInput.min = minStartDate;
    endInput.min = startInput.value ? addOneDay(startInput.value) : minStartDate;

    // 시작일이 바뀌면 종료일 최소값을 시작일 + 1일로 갱신
    startInput.addEventListener('change', () => {
        if (!startInput.value) {
            endInput.min = minStartDate;
            return;
        }
        const earliestEndDate = addOneDay(startInput.value);
        endInput.min = earliestEndDate;
        if (endInput.value && endInput.value < endInput.min) {
            endInput.value = endInput.min;
        }
    });

    // 제출 시 서버 LocalDateTime 형식에 맞춰 00:00 / 23:59 결합
    form.addEventListener('submit', () => {
        const startDate = startInput.value;
        const endDate = endInput.value;
        if (startHiddenInput) {
            startHiddenInput.value = startDate ? `${startDate}T00:00` : '';
        }
        if (endHiddenInput) {
            endHiddenInput.value = endDate ? `${endDate}T23:59` : '';
        }
    });

    // 기존 예약 기간과 겹치는지 확인
    function checkReservedPeriod() {
        if (!dateError) {
            return;
        }
        const startDate = startInput.value;
        const endDate = endInput.value;

        if (!startDate || !endDate) {
            dateError.hidden = true;
            return;
        }

        const hasOverlap = reservedPeriods.filter(period => {
            const reservedStart = period.dataset.start;
            const reservedEnd = period.dataset.end;
            return startDate <= reservedEnd && endDate >= reservedStart;
        });

        if (hasOverlap.length > 0) {
            const periodText = hasOverlap
                .map(period => `${period.dataset.start} ~ ${period.dataset.end}`)
                .join(', ');
            dateError.textContent = `이미 예약된 기간( ${periodText} )과 겹칩니다. 다른 날짜를 선택해 주세요.`;
            dateError.hidden = false;
        } else {
            dateError.hidden = true;
        }
    }

    // 선택한 대여 기간에 맞춰 예상 금액 실시간 계산 (양 끝 날짜 포함: (종료일 - 시작일) + 1일)
    function updateEstimatedPrice() {
        if (!priceEstimate || !estimatedPriceText || !estimatedPriceDetail) {
            return;
        }
        const rawDailyPrice = priceEstimate.dataset.dailyPrice;
        const dailyPrice = rawDailyPrice ? Number(rawDailyPrice) : NaN;
        const startDate = startInput.value;
        const endDate = endInput.value;

        if (!Number.isFinite(dailyPrice)) {
            estimatedPriceText.textContent = '물품 가격 정보가 없어 예상 금액을 계산할 수 없습니다.';
            estimatedPriceDetail.hidden = true;
            return;
        }
        if (!startDate || !endDate) {
            estimatedPriceText.textContent = '대여 시작일과 종료일을 선택하면 예상 금액이 계산됩니다.';
            estimatedPriceDetail.hidden = true;
            return;
        }

        const diffDays = Math.floor((parseDateToUtcMs(endDate) - parseDateToUtcMs(startDate)) / (1000 * 60 * 60 * 24));
        const rentalDays = diffDays + 1;

        if (diffDays <= 0) {
            estimatedPriceText.textContent = '대여 종료일은 시작일보다 하루 이상 뒤로 선택해 주세요.';
            estimatedPriceDetail.hidden = true;
            return;
        }

        const totalAmount = dailyPrice * rentalDays;
        if (totalAmount > MAX_INT_AMOUNT) {
            estimatedPriceText.textContent = '결제 가능한 금액 범위를 초과했습니다. 대여 기간을 다시 확인해 주세요.';
            estimatedPriceDetail.hidden = true;
            return;
        }

        estimatedPriceText.textContent = `총 ${rentalDays}일 · ${totalAmount.toLocaleString('ko-KR')}원`;
        estimatedPriceDetail.textContent = `1일 ${dailyPrice.toLocaleString('ko-KR')}원 × ${rentalDays}일 (시작일·종료일 포함)`;
        estimatedPriceDetail.hidden = false;
    }

    startInput.addEventListener('change', checkReservedPeriod);
    endInput.addEventListener('change', checkReservedPeriod);
    startInput.addEventListener('change', updateEstimatedPrice);
    endInput.addEventListener('change', updateEstimatedPrice);

    // 수정 화면처럼 초기 날짜가 채워진 경우 즉시 검증 및 금액 계산 실행
    checkReservedPeriod();
    updateEstimatedPrice();
});
