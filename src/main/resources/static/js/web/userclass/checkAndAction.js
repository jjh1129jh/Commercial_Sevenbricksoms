$(function() {

    let CONFIG = {
        URL: {
            LIST: '/webuserplan/selectPlanList.do',
            UPDATE: '/webuserplan/updatePlan.do',
            REPORT: '/webuserplan/selectDailyReport.do',
            UPDATE_REPORT: '/webuserplan/updateDailyReport.do',
            INSERT_REVIEW: '/webuserplan/insertReviewPlan.do',
            CATEGORY_OPT: '/webcategoryitem/selectListCategoryItemOption.do'
        }
    };

    let STATE = {
        today: fn_getToDate(),
        searchDate: fn_getToDate(),
        categoryStudyList: [],
        categoryFocusList: [],
        categoryIncompleteList: [],
        allPlans: [],
        currentTab: 'Y',
        lastStats: null,
        currentReportId: null,

        $container: $('#article1 .tab-pane.active'),
        $listContainer: null,

        calendarInstance: null // 캘린더
    };

    let API = {
        request: function(url, data) {
            return $.ajax({
                url: encodeURI(url),
                data: data,
                dataType: 'json',
                processData: false,
                contentType: false,
                type: 'POST',
                beforeSend: function(xhr) {
                    xhr.setRequestHeader("token", sessionStorage.getItem("token"));
                    $('.loading-image-layer').show();
                }
            }).always(function() {
                $('.loading-image-layer').hide();
            });
        },

        handleError: function() {
            if (typeof modalEvent !== 'undefined' && modalEvent.danger) {
                modalEvent.danger("오류", "작업을 수행할 수 없습니다.");
            } else {
                modalEvent.danger("오류", "오류가 발생했습니다.");
            }
        },

        toFormData: function(obj) {
            let formData = new FormData();
            for (let key in obj) {
                formData.append(key, obj[key]);
            }
            return formData;
        }
    };

    let TEMPLATES = {
        layout: (dateStr, displayDate) => {
            let isToday = (STATE.searchDate === STATE.today);

            return `
                <div class="check_action_top">
                    <div class="check_action_top_date">
                        <div>
                            <button class="date_prevBtn" data-action="prev"></button>
                            <div class="date_centerArea">
                                <div class="check_date">
                                    <p class="today_tag ${isToday ? 'active' : ''}">오늘</p>
                                    <button type="button" class="today_jump ${!isToday ? 'active' : ''}" data-action="today">오늘로 이동하기</button>
                                </div>
                                <div class="date">
                                    <span class="month">${displayDate.month}</span>월
                                    <span class="day">${displayDate.day}</span>일
                                    (<span class="dayWeek">${displayDate.week}요일</span>)
                                </div>
                            </div>
                            <button class="date_nextBtn" data-action="next"></button>
                        </div>
                    </div>
                    <div class="check_action_top_info">
                        <div class="infoTitle">
                            <img style="width:30px;" src="/image/icon_brown_check.svg">
                            <h2>오늘 PLAN을 얼마나 잘 지켰는지 체크해보세요.</h2>
                        </div>
                        <p>PLAN을 잘 지켰는지 확인하는 습관은 정말 중요해요.<br>내일을 위한 간단한 코멘트를 확인해 보세요.</p>
                    </div>
                </div>
                <div class="check_action_container">
                    <section class="check_action_list"></section>
                </div>
            `;
        },

        mainContent: (stats) => `
            <div class="check_action_plan_box">
                <div class="check_action_plan_header">
                    <div class="success_btn_area">
                        <button class="complete_list_btn ${STATE.currentTab === 'Y' ? 'active' : ''}" data-tab="Y">
                            <span></span><p>완료 (<span class="complete_num">${stats.done}</span>개)</p>
                        </button>
                        <button class="fail_list_btn ${STATE.currentTab === 'N' ? 'active' : ''}" data-tab="N">
                            <span></span><p>미완료 (<span class="fail_num">${stats.fail}</span>개)</p>
                        </button>
                    </div>
                </div>
                <ul class="check_action_plan_main active"></ul>
                <div class="check_action_plan_bottom"></div>
            </div>
        `,

        listItem: (row) => {
            const isDone = row.completeYn === 'Y';
            const hasReviewPlan = row.hasReviewPlan === 'Y'; // 복습 등록 여부

            // 시간 포맷
            const totalSeconds = parseInt(row.completedTime || 0);
            const h = Math.floor(totalSeconds / 3600);
            const m = Math.floor((totalSeconds % 3600) / 60);
            const s = totalSeconds % 60;

            let displayTime = '';
            if (h > 0) {
                displayTime += `${h}시간 `;
            }
            if (m > 0) {
                displayTime += `${m}분 `;
            }
            if (s > 0) {
                displayTime += `${s}초`;
            }

            if (totalSeconds === 0) {
                displayTime = '0초';
            }

            // 카테고리 렌더링
            const renderFeedbackList = (list, currentCode, typePrefix) => {
                return list.map((item, idx) => `
                    <li class="${typePrefix}${idx + 1} ${typePrefix} ${currentCode === item.categoryItemCode ? 'active' : ''}" 
                        data-code="${item.categoryItemCode}">${item.categoryItemName}</li>
                `).join('');
            };

            return `
                <li class="check_action_item" data-id="${row.chatPlanId}">
                    <div class="item_top">
                        <div class="check_source">
                            <span class="source ${row.planOriginRemark}"></span><p class="${row.planOriginRemark}">${row.planOriginName}</p>
                        </div>
                        ${row.hasReviewPlan === 'Y' ?
                            `<span class="review" data-plan-date="${row.childPlanDate}" data-expected-time="${row.childExpectedTime}">
                                <span class="month">${row.childPlanDate.split('-')[1]}</span>월&nbsp;
                                <span class="day">${row.childPlanDate.split('-')[2]}</span>일 복습예정
                            </span>`
                        :
                            ``
                        }
                    </div>
                    <div class="check_content">
                        <div class="con_top">
                            <p class="${row.planSubjectRemark}">${row.planSubjectName}</p>
                            <h2>${row.contentName}</h2>
                        </div>
                        <div class="con_bottom">
                            <span>${row.studyRange || ''}</span>
                            ${isDone ?
                                `<p class="${row.completedType === 'P' ? 'manual_done' : 'auto_done'} done">
                                    ${row.completedType === 'P' ? '<img src="/image/icon_done.svg">' : '<img src="/image/icon_autoTime.svg">'}
                                    ${row.completedType === 'P' ? '계획대로 ' : '완료까지'}
                                    <span class="done_time" style="margin: 0 3px;">${displayTime.trim()}</span>
                                    ${row.completedType === 'P' ? '동안 잘 해냈어요! ' : ' 걸렸어요!'}
                                </p>`
                            :
                                `<p class="undone"><img src="/image/icon_undone.svg"> 목표를 달성하지 못했어요.</p>`
                            }
                        </div>
                    </div>
                    <div class="check_reason">
                        ${isDone ? `
                            <div class="reason_done">
                                <div class="difficulty">
                                    <p>Q. 오늘 나의 공부는 어땠나요?</p>
                                    <ul class="feedback-list" data-type="FEEDBACK_STUDY">
                                        ${renderFeedbackList(STATE.categoryStudyList, row.feedbackStudyCode, 'dif')}
                                    </ul>
                                </div>
                                <div class="attention">
                                    <p>Q. 오늘 나의 집중은 어땠나요?</p>
                                    <ul class="feedback-list" data-type="FEEDBACK_FOCUS">
                                        ${renderFeedbackList(STATE.categoryFocusList, row.feedbackFocusCode, 'att')}
                                    </ul>
                                </div>
                                <div class="btn_cell">
                                    <button class="active ${hasReviewPlan ? 'edit' : 'fix'}" data-review-complete-yn="${row.childCompleteYn}">
                                        ${hasReviewPlan ? '복습 일정 변경하기' : '복습 일정 정하기'}
                                        ${hasReviewPlan ? '' : '<img src="/image/icon_plus.svg">'}
                                    </button>
                                </div>
                            </div>
                        ` : `
                            <div class="reason_undone">
                                <div class="whyundone">
                                    <p>Q. 왜 이 플랜을 완료하지 못했나요?</p>
                                    <ul class="feedback-list" data-type="INCOMPLETE_REASON">
                                        ${renderFeedbackList(STATE.categoryIncompleteList, row.incompleteReasonCode, 'fail_reason')}
                                    </ul>
                                </div>
                                <div class="btn_cell">
                                    <button class="active ${hasReviewPlan ? 'edit' : 'fix'}" data-review-complete-yn="${row.childCompleteYn}">
                                        PLAN 일정 다시 정하기
                                        ${hasReviewPlan ? '' : '<img src="/image/icon_plus.svg">'}
                                    </button>
                                </div>
                            </div>
                        `}
                    </div>
                </li>
            `;
        },

        reportSummary: (report) => {
            const h = report.totalHour || 0;
            const m = report.totalMin || 0;
            const s = report.totalSec || 0;

            let totalDisplay = '';
            if (h > 0) {
                totalDisplay += `${h}시간 `;
            }
            if (m > 0) {
                totalDisplay += `${m}분 `;
            }
            if (s > 0) {
                totalDisplay += `${s}초`;
            }

            if (h === 0 && m === 0 && s === 0) {
                totalDisplay = '0초';
            }

            return `
                <div class="study_time">
                    <div class="finish_total_time">
                        <span>총 공부한 시간</span>
                        <p>${totalDisplay.trim()}</p>
                    </div>
                    <div class="finish_total_study">
                        <span>다 한 공부</span>
                        <p>${report.doneCount || 0}개</p>
                    </div>
                </div>
            `;
        },

        reportDetail: (report) => {
            let isToday = (STATE.searchDate === STATE.today); // 오늘인지 확인

            return `
                <div class="study_result">
                    <div class="result_list">
                        <p>• 오늘 PLAN <span>${report.totalCount || 0}</span>개 중 <b><span>${report.doneCount || 0}</span>개를 완료</b>했어요.</p>
                        <p>• ${report.commentText || '오늘의 리포트를 생성 중입니다.'}</p>
                    </div>
            
                    ${isToday ? `
                        <button class="${report.proudSendYn === 'Y' ? 'praise_btn' : 'proud_btn'} snack_btn active" 
                                ${report.proudSendYn === 'Y' ? 'disabled' : ''}>
                            <img src="/image/icon_smile.svg">
                            ${report.proudSendYn === 'Y' ? '오늘도 잘했어요!' : '부모님께 자랑하기'}
                        </button>`
                    :
                        `<div style="height: 20px;"></div> `
                    }
                </div>
            `;
        },

        emptyState: (dateStr) => {
            if (dateStr < STATE.today) { // 과거
                return `
                    <div class="check_action_empty_box active">
                        <img src="/image/icon_not_object.svg" alt="지난 플랜 없음">
                        <h2>이날은 기록된 PLAN이 없어요.</h2>
                        <p>숙제 걱정 없이 신나게 논 하루였길 바라요!</p>
                    </div>
                `;
            } else { // 오늘 또는 미래
                return `
                    <div class="check_action_empty_box active">
                        <img src="/image/icon_add_object.svg" alt="오늘의 플랜 추가">
                        <h2>오늘의 PLAN이 없어요!</h2>
                        <p>PLAN을 채워주세요!</p>
                        <button class="go_btn go_today_plan">PLAN 만들러 가기</button>
                    </div>
                `;
            }
        },

        calendarCard: (planId) => `
            <div class="calendar-card active" data-target-id="${planId}">
                <div class="calendar-header">
                    <button class="month-arrow prev" type="button"></button>
                    <button class="month-arrow next" type="button"></button>
                </div>
                <div id="calendar"></div>
            
                <div class="bottom-area">
                  <div class="time-row">
                    <span>복습 목표 시간</span>
                    <div class="dropdown time_box">
                      <button class="dropdown-btn" type="button" data-value="20">
                        <p>20분</p>
                        <span class="dropdown-icon"><img src="/image/dropDown.svg" alt="드롭다운"></span>
                      </button>
                      <div class="dropdown-list">
                        <div class="dropdown-item" data-value="10">10분</div>
                        <div class="dropdown-item" data-value="20">20분</div>
                        <div class="dropdown-item" data-value="30">30분</div>
                        <div class="dropdown-item" data-value="40">40분</div>
                        <div class="dropdown-item" data-value="50">50분</div>
                        <div class="dropdown-item" data-value="60">60분</div>
                      </div>
                    </div>
                  </div>
              
                  <button class="save-btn" type="button">복습 일정 저장하기</button>
                </div>
            </div>
        `
    };

    let CheckAndAction = {

        init: async function() {
            // 플래너 탭 제어
            $('#navTabs li').removeClass('active');
            $('#navTabs li.presentation4').addClass('active');
            $('#navTabs').attr('class', `nav nav-tabs active4`);
            $("#snackBar").attr("class",`active4`);

            // 우측 세로 네비게이션 바 제어
            $('#quickNav button').removeClass('active');
            $('#quickNav .q3').addClass('active');

            console.log("checkAndAction init");

            STATE.$container.empty().attr('class', 'tab-pane active check_action');

            // 카테고리 데이터
            let [studyRes, focusRes, incompleteRes] = await Promise.all([
                API.request(CONFIG.URL.CATEGORY_OPT, API.toFormData({ categoryCode: "FEEDBACK_STUDY" })),
                API.request(CONFIG.URL.CATEGORY_OPT, API.toFormData({ categoryCode: "FEEDBACK_FOCUS" })),
                API.request(CONFIG.URL.CATEGORY_OPT, API.toFormData({ categoryCode: "INCOMPLETE_REASON" }))
            ]);

            STATE.categoryStudyList = studyRes.rows || [];
            STATE.categoryFocusList = focusRes.rows || [];
            STATE.categoryIncompleteList = incompleteRes.rows || [];

            // 시작일 오늘
            STATE.searchDate = STATE.today;

            // 캘린더
            if (STATE.calendarInstance) {
                STATE.calendarInstance.destroy();
                STATE.calendarInstance = null;
            }
            $('.calendar-card').remove();

            // 레이아웃
            this.renderLayout();

            // 이벤트 바인딩
            this.event();

            // 데이터 조회
            await this.loadPlanList(true);
        },

        renderLayout: function() {
            let parts = STATE.searchDate.split('-');
            let displayDate = {
                month: parts[1],
                day: parts[2],
                week: fn_getDayName(STATE.searchDate)
            };
            STATE.$container.html(TEMPLATES.layout(STATE.searchDate, displayDate));
            STATE.$listContainer = STATE.$container.find('.check_action_list');
        },

        loadPlanList: async function(tabChange) {
            try {
                let res = await API.request(CONFIG.URL.LIST, API.toFormData({ searchDate: STATE.searchDate }));
                if (res.msgCode === '0') {
                    STATE.allPlans = res.rows || [];

                    let totalSeconds = 0;
                    let doneCount = 0;

                    STATE.allPlans.forEach(p => {
                        if (p.completeYn === 'Y') {
                            doneCount++;
                            totalSeconds += parseInt(p.completedTime || 0);
                        }
                    });

                    // 기본 탭 전환
                    if (tabChange) {
                        let failCount = STATE.allPlans.length - doneCount;
                        if (doneCount === 0 && failCount > 0) {
                            STATE.currentTab = 'N'; // 완료는 없고 미완료만 있으면
                        } else {
                            STATE.currentTab = 'Y';
                        }
                    }

                    const stats = {
                        totalCount: STATE.allPlans.length,
                        doneCount: doneCount,
                        curRate: STATE.allPlans.length > 0 ? Math.floor((doneCount / STATE.allPlans.length) * 100) : 0,
                        totalHour: Math.floor(totalSeconds / 3600),
                        totalMin: Math.floor((totalSeconds % 3600) / 60),
                        totalSec: totalSeconds % 60
                    };

                    STATE.lastStats = stats; // 자랑하기 버튼에서 사용

                    this.render(); // 리스트 렌더링

                    // 한줄 리포트 오늘, 과거만 노출
                    if (STATE.searchDate <= STATE.today && STATE.allPlans.length > 0) {
                        await this.loadDailyReport(stats);
                    } else {
                        $('.check_action_plan_bottom').empty();
                    }
                }
            } catch (e) {
                API.handleError();
            }
        },

        loadDailyReport: async function(stats) {
            try {
                let requestData = { searchDate: STATE.searchDate };
                if (stats) {
                    requestData.totalCount = stats.totalCount;
                    requestData.curRate = stats.curRate;
                }

                // INSERT or UPDATE
                let res = await API.request(CONFIG.URL.REPORT, API.toFormData(requestData));

                if (res.msgCode === '0' && res.result) {
                    const report = res.result;

                    report.totalHour = stats.totalHour;
                    report.totalMin = stats.totalMin;
                    report.totalSec = stats.totalSec;
                    report.doneCount = stats.doneCount;
                    report.totalCount = stats.totalCount;

                    // 자랑하기 API 호출 시 식별자 사용
                    STATE.currentReportId = report.chatDailyReportId;

                    // 리포트 영역 렌더링 (구조 유지)
                    const $bottomBox = $('.check_action_plan_bottom');
                    if ($bottomBox.length > 0) {
                        $bottomBox.html(`
                            <h2><img src="/image/icon_report.svg" alt="한줄 리포트">한줄 리포트</h2>
                            <div class="bottombox"></div>
                        `);

                        const $container = $bottomBox.find('.bottombox');
                        const summaryHtml = TEMPLATES.reportSummary(report);
                        const detailHtml = TEMPLATES.reportDetail(report);

                        $container.html(summaryHtml + detailHtml);
                    }
                }
            } catch (e) {
                console.error("Report Load Error", e);
            }
        },

        render: function() {
            if (STATE.allPlans.length === 0) {
                STATE.$listContainer.html(TEMPLATES.emptyState(STATE.searchDate));
                return;
            }

            let donePlans = STATE.allPlans.filter(p => p.completeYn === 'Y');
            let failPlans = STATE.allPlans.length - donePlans.length;

            // 처음 렌더링할 때만 전체 레이아웃
            if (STATE.$listContainer.find('.check_action_plan_box').length === 0) {
                let stats = { done: donePlans.length, fail: failPlans };
                STATE.$listContainer.html(TEMPLATES.mainContent(stats));
            }

            // 탭 버튼 활성화 상태 업데이트
            $('.success_btn_area button').removeClass('active');
            $(`.success_btn_area button[data-tab="${STATE.currentTab}"]`).addClass('active');

            // 리스트 내용만 교체
            let targetList = STATE.currentTab === 'Y' ? donePlans : STATE.allPlans.filter(p => p.completeYn === 'N');
            let $listMain = STATE.$container.find('.check_action_plan_main');

            if (targetList.length === 0) {
                $listMain.html(``);
            } else {
                $listMain.html(targetList.map(row => TEMPLATES.listItem(row)).join(''));
            }
        },

        updateFeedback: async function(target) {
            let id = target.closest('.check_action_item').data('id');
            let type = target.closest('.feedback-list').data('type');
            let code = target.data('code');

            let data = { chatPlanId: id };
            if (type === 'FEEDBACK_STUDY') {
                data.feedbackStudyCode = code;
            } else if (type === 'FEEDBACK_FOCUS') {
                data.feedbackFocusCode = code;
            } else if (type === 'INCOMPLETE_REASON') {
                data.incompleteReasonCode = code;
            }

            let res = await API.request(CONFIG.URL.UPDATE, API.toFormData(data));
            if (res.msgCode === '0') {
                target.addClass('active').siblings().removeClass('active');
            } else {
                API.handleError();
            }
        },

        changeDate: async function(direction) {
            if (direction === 'today') {
                STATE.searchDate = STATE.today;
            } else {
                let parts = STATE.searchDate.split('-');
                let date = new Date(parts[0], parts[1] - 1, parts[2]);

                date.setDate(date.getDate() + (direction === 'next' ? 1 : -1));

                STATE.searchDate = fn_formatToDate(date.getFullYear(), 4) + '-' +
                    fn_formatToDate(date.getMonth() + 1, 2) + '-' +
                    fn_formatToDate(date.getDate(), 2);
            }

            // 탭 상태 초기화
            STATE.currentTab = 'Y';

            // 다시 그리기
            this.renderLayout();
            await this.loadPlanList(true);
        },

        initFlatpickr: function(initDate) {
            if (STATE.calendarInstance) {
                STATE.calendarInstance.destroy();
            }

            // 기본 최소 날짜 설정 (오늘 기준 다음날)
            let parts = STATE.searchDate.split('-');
            let minDate = new Date(parts[0], parts[1] - 1, parts[2]);
            minDate.setDate(minDate.getDate() + 1);

            // 최대 날짜 설정 (6개월)
            let maxDate = new Date();
            maxDate.setMonth(maxDate.getMonth() + 6);

            // 만약 전달받은 initDate가 있다면 그것을 사용하고, 없으면 minDate를 사용
            let defaultDate = initDate ? initDate : minDate;

            STATE.calendarInstance = flatpickr("#calendar", {
                locale: "ko",
                inline: true,
                defaultDate: defaultDate, // 주입된 날짜 세팅
                minDate: minDate,         // 선택 가능한 최소 날짜는 유지
                maxDate: maxDate,
                monthSelectorType: "static",
                prevArrow: "",
                nextArrow: "",
                showOutsideDays: true,
                onReady: (selectedDates, dateStr, instance) => {
                    this.updateMonthText(instance);
                    this.removeNextMonthDays();
                },
                onMonthChange: (selectedDates, dateStr, instance) => {
                    this.updateMonthText(instance);
                    this.removeNextMonthDays();
                },
                onChange: (selectedDates, dateStr, instance) => {
                    this.removeNextMonthDays();
                }
            });
        },

        updateMonthText: function(instance) {
            const month = instance.currentMonth + 1;
            $('.calendar-header .cur-month').text(`${month}월`);
        },

        removeNextMonthDays: function() {
            document.querySelectorAll('.flatpickr-day.nextMonthDay').forEach(el => el.remove());
        },

        showSnackbar: function() {
            let $snackBar = $('#snackBar');
            $snackBar.removeClass("fadein fadeout active");
            void $snackBar[0].offsetWidth;

            setTimeout(() => $snackBar.addClass('fadein active'), 100);
            setTimeout(() => $snackBar.addClass('fadeout'), 3600);
            setTimeout(() => $snackBar.removeClass('fadein active'), 4600);
        },

        event: function() {
            let self = this;

            STATE.$container.off('.schedule .todayPlan .doStudy .checkAndAction');

            // 날짜 이동
            STATE.$container.on('click.checkAndAction', '.date_prevBtn, .date_nextBtn, .today_jump', function() {
                self.changeDate($(this).data('action'));
            });

            // 완료, 미완료 탭 전환
            STATE.$container.on('click.checkAndAction', '.success_btn_area button', function() {
                STATE.currentTab = $(this).data('tab');
                self.render();
            });

            // 피드백 클릭 (공부, 집중, 미완료사유)
            STATE.$container.on('click.checkAndAction', '.feedback-list li', function() {
                self.updateFeedback($(this));
            });

            // PLAN 만들기 탭 이동
            STATE.$container.on('click.checkAndAction', '.go_today_plan', function() {
                makingPlanInit();
            });

            // 복습 일정 정하기 버튼 클릭 > 캘린더
            STATE.$container.on('click.checkAndAction', '.btn_cell button', async function(e) {
                e.stopPropagation();
                const $btn = $(this);

                // 복습 완료 여부 체크
                const isReviewDone = $btn.data('review-complete-yn') === 'Y';

                if (isReviewDone) {
                    modalEvent.danger('', '이미 완료된 복습 일정은\n변경할 수 없습니다.');
                    return;
                }

                const planId = $btn.closest('.check_action_item').data('id'); // 원본 플랜 ID
                const isEdit = $btn.hasClass('edit'); // 복습 등록 > edit 미등록 > fix

                // 기존 카드 제거
                $('.calendar-card').remove();

                // 초기 세팅
                let initDate = null;
                let initTime = "20";

                // 복습 등록된 경우 날짜, 목표시간 세팅
                if (isEdit) {
                    const $review = $btn.closest('.check_action_item').find('.item_top .review');
                    const childPlanData = $review.attr('data-plan-date');
                    const childExpectedTime = $review.attr('data-expected-time');

                    initDate = childPlanData;
                    initTime = childExpectedTime;
                }

                // 템플릿
                $('.check_action_plan_bottom').before(TEMPLATES.calendarCard(planId));

                //  팝업 위치 동적 계산
                const $card = $('.calendar-card');
                const $contentLeft =  $('.content_left').outerWidth();
                const btnOffset = $btn.offset(); // 버튼의 전체 페이지 내 위치
                const cardWidth = $card.outerWidth();
                const cardHeight = $card.outerHeight();

                let targetLeft = btnOffset.left - cardWidth - $contentLeft - (520 - 368); /*368? .calendar-card의 1920x1080해상도 기준 페딩값 포함 width길이*/
                let targetTop = btnOffset.top - (cardHeight / 2) + ($btn.outerHeight() / 2);

                $card.css({
                    'position': 'absolute',
                    'top': targetTop + 'px',
                    'left': targetLeft + 'px',
                    'z-index': 1000,
                    'margin': 0 // 기존 CSS 간섭 제거
                });

                // 드롭다운 초기 세팅
                const $dropdown = $('.calendar-card .dropdown.time_box');
                const $dropBtn = $dropdown.find('.dropdown-btn');
                $dropBtn.data('value', initTime).attr('data-value', initTime);
                $dropBtn.find('p').text(`${initTime}분`);

                // flatpickr 초기화
                // initDate가 있으면 해당 날짜를 기본값으로, 없으면 내일 날짜를 기본값으로 사용
                self.initFlatpickr(initDate);

                // 달력 화살표 이벤트 재바인딩
                $('.month-arrow.prev').off().on('click', (e) => {
                    e.stopPropagation();
                    STATE.calendarInstance.changeMonth(-1);
                });

                $('.month-arrow.next').off().on('click', (e) => {
                    e.stopPropagation();
                    STATE.calendarInstance.changeMonth(1);
                });
            });

            // 캘린더 드롭다운 시간 클릭
            STATE.$container.on('click.checkAndAction', '.dropdown.time_box', function(e) {
                if ($(e.target).closest('.dropdown-item').length > 0) {
                    return;
                }

                // 부모 이벤트 전파 방지
                e.stopPropagation();
                const $this = $(this);

                // 다른 드롭다운 닫기 및 현재 것 토글
                $(".dropdown").not($this).removeClass("active");
                $this.toggleClass("active");
            });

            // 캘린더 드롭다운 아이템 선택
            STATE.$container.on('click.checkAndAction', '.dropdown-item', function(e) {
                // 부모 이벤트 전파 방지
                e.preventDefault();
                e.stopPropagation();

                const $item = $(this);
                const text = $item.text();
                const val = $item.data('value');
                const $dropdown = $item.closest('.dropdown');

                // 값 업데이트
                $dropdown.find('.dropdown-btn p').text(text);
                $dropdown.find('.dropdown-btn').data('value', val).attr('data-value', val);

                // 리스트 닫기
                $dropdown.removeClass("active");
            });

            // 캘린더 저장하기 버튼 클릭 이벤트
            STATE.$container.on('click.checkAndAction', '.save-btn', async function(e) {
                e.stopPropagation();
                const $card = $(this).closest('.calendar-card');
                const planId = $card.data('target-id'); // 원본 플랜 ID
                const selectedDate = STATE.calendarInstance.selectedDates[0];
                const goalTime = $card.find('.dropdown-btn').data('value');

                // 등록된 복습 여부
                const $listItem = $(`.check_action_item[data-id="${planId}"]`);
                const hasReviewPlan = $listItem.find('.btn_cell button').hasClass('edit') ? 'Y' : 'N';

                if (!selectedDate) {
                    modalEvent.danger('', '복습할 날짜를 선택해주세요.');
                    return;
                }

                const formattedDate = STATE.calendarInstance.formatDate(selectedDate, "Y-m-d");

                const requestData = {
                    reviewDate: formattedDate,
                    expectedTime: goalTime,
                    orgPlanId: planId // 신규 생성을 위한 원본 참조 ID
                };

                // 만약 이미 복습이 등록된 상태면 reviewChatPlanId를 추가로 넘김
                if (hasReviewPlan === 'Y') {
                    requestData.reviewChatPlanId = planId;
                }

                try {
                    let res = await API.request(CONFIG.URL.INSERT_REVIEW, API.toFormData(requestData));

                    if (res.msgCode === '0') {
                        if (STATE.calendarInstance) {
                            STATE.calendarInstance.destroy();
                            STATE.calendarInstance = null;
                        }
                        $card.remove();

                        const dateParts = formattedDate.split('-');
                        const m = parseInt(dateParts[1]); // 월
                        const d = parseInt(dateParts[2]); // 일
                        const dayOfWeek = fn_getDayName(formattedDate); // 요일

                        let successTitle;
                        let successMsg;

                        if (STATE.currentTab === 'N') { // 미완료 탭
                            successTitle = `학습 플랜 예약 완료!`;
                            successMsg = `${m}월 ${d}일(${dayOfWeek})에 오늘 미완료 학습을\n반드시 완료해주세요.`
                        } else { // 완료 탭.
                            successTitle = `복습 목표 설정 완료!`;
                            successMsg = `${m}월 ${d}일(${dayOfWeek})에 ${goalTime}분 동안\n집중하기로 했어요.\n그때까지 푹 쉬고 만나요!`;
                        }

                        modalEvent.success(successTitle, successMsg, null, '네, 알겠어요!');

                        // 리스트 로드
                        await self.loadPlanList(false);
                    } else {
                        modalEvent.danger('오류', res.msgDesc ? res.msgDesc : '저장 중 오류가 발생했습니다.');
                    }
                } catch (e) {
                    console.error(e);
                }
            });

            // 문서 전체 클릭 (영역 외 클릭 시 닫기)
            STATE.$container.on('click.checkAndAction', function(e) {
                const $target = $(e.target);

                // 드롭다운 외부 클릭 시 드롭다운들 닫기
                if (!$target.closest('.dropdown').length) {
                    $(".dropdown").removeClass("active");
                }

                // 캘린더 카드 외부 클릭 시 카드 닫기
                // 카드 본체도 아니고, 열기 버튼도 아닐 때만 삭제
                if (!$target.closest('.calendar-card').length && !$target.closest('.btn_cell button').length) {
                    if ($('.calendar-card').length > 0) {
                        if (STATE.calendarInstance) {
                            STATE.calendarInstance.destroy();
                            STATE.calendarInstance = null;
                        }
                        $('.calendar-card').remove();
                    }
                }
            });

            // 부모님 자랑하기 버튼
            STATE.$container.on('click.checkAndAction', '.proud_btn:not(.disabled)', async function() {
                const $btn = $(this);
                const reportId = STATE.currentReportId;
                const stats = STATE.lastStats;
                if (!stats) {
                    return;
                }

                // 총 학습 시간
                let timeParts = [];
                if (stats.totalHour > 0) timeParts.push(`${stats.totalHour}시간`);
                if (stats.totalMin > 0) timeParts.push(`${stats.totalMin}분`);
                if (stats.totalSec > 0 || timeParts.length === 0) timeParts.push(`${stats.totalSec}초`);
                const totalStudyTime = timeParts.join(' ');

                let userName = $('#userName').val();
                modalEvent.showOff(userName, totalStudyTime, stats.curRate, async function() {
                    const requestData = {
                        chatDailyReportId: reportId,
                        totalStudyTime: totalStudyTime,
                        totalCount: stats.totalCount,
                        doneCount: stats.doneCount,
                        curRate: stats.curRate,
                    };

                    try {
                        let res = await API.request(CONFIG.URL.UPDATE_REPORT, API.toFormData(requestData));
                        if (res.msgCode === '0') {
                            self.showSnackbar();
                            $btn.removeClass('proud_btn');
                            $btn.addClass('praise_btn').prop('disabled', true).text('오늘도 잘했어요!');
                        } else {
                            modalEvent.danger('알림', res.msgDesc || '발송 중 오류가 발생했습니다.');
                        }
                    } catch (e) {
                        console.error(e);
                    }
                });
            });
        }
    };

    window.checkAndActionInit = function() {
        CheckAndAction.init();
    };
});