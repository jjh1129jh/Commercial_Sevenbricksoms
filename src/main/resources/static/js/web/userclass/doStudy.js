$(function() {

    let CONFIG = {
        URL: {
            LIST: '/webuserplan/selectPlanList.do',
            UPDATE: '/webuserplan/updatePlan.do',
            SORT: '/webuserplan/sortOrder.do'
        }
    };

    let STATE = {
        searchDate: fn_getToDate(),
        bannerTimer: null,
        allPlans: [],
        $container: $('#article1 .tab-pane.active'),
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
                alert("오류가 발생했습니다.");
            }
        },

        toFormData: function(obj) {
            let formData = new FormData();
            for (let key in obj) {
                formData.append(key, obj[key]);
            }
            return formData;
        },

    };

    let TEMPLATES = {

        layout: (contentHtml) => {
            let isNewUser = sessionStorage.getItem('isNewUser') || 'N';

            return `
                <div class="do_study_top">
                    <div class="do_study_top_info">
                        <div class="infoTitle">
                            <img style="width:32px;" src="/image/icon_blueFire.svg">
                            <h2>내가 만든 PLAN을 하나씩 실행해보세요.</h2>
                        </div>
                        <p>내가 만들고 내가 실천하고 스스로 점검하는 나의 PLAN 습관은 정말 중요해요.</p>
                    </div>                        
                </div>
                <div class="do_study_container">
                    ${contentHtml}
                </div>
                <div class="floating_banner in_do_study">
                    <div>
                        <div class="flex_area">
                            <span>Check&Action 시작하기</span>
                            <p>나의 PLAN 실천 완료! 스스로 점검해 볼까요?</p>
                        </div>
                        <button class="do_study_move">스스로 점검하기<img src="/image/floating_banner_arrow.svg" alt="공부하러가기"></button>
                        <div class="floating_progress">
                            <div class="bar" style="width:50%"></div> <!--0 ~ 1주차 7초 width 0 - 100%, 1주차 ~ 5초 width 0 - 100% -->
                        </div>
                        <img class="floating_close" src="/image/floating_close.svg" alt="배너 닫기">
                        ${isNewUser === 'Y' ? '<div class="floating_balloon"><p>더 실천할 PLAN이 남았다면 닫아주세요!</p></div>' : ''}
                    </div>
                </div>
            `
        },


        mainContent: (stats, currentPlanHtml, listHtml) => `
            <section class="do_study_list">
                <div class="do_study_plan_box">
                    <div class="do_study_plan_header">
                        <div class="situation_area">
                            <img src="/image/icon_hourglass.svg">
                            <p>PLAN&nbsp;<span class="complete_plan_num">${stats.complete}</span> / <span class="total_plan_num">${stats.total}</span>&nbsp;진행 중</p>
                        </div>
                        <div class="progress_area">
                            <div class="progress_bg"><div class="progress_bar" style="width:${stats.progress}%"></div></div>
                            <p>${stats.progress}%</p>
                        </div>
                    </div>
                    <div class="do_study_plan_main">${currentPlanHtml}</div>
                    <ul class="do_study_plan_bottom">
                        <h3>오늘 남은 PLAN</h3>
                        ${listHtml}
                    </ul>
                </div>
            </section>
        `,

        currentPlan: (row) => `
            <div class="main_left">
                <p class="currently">현재 진행 중</p>
                <div class="field">
                    <div class="field_source ${row.planOriginRemark}"><span></span><p>${row.planOriginName}</p></div>
                    <div class="field_subject ${row.planSubjectRemark}"><span></span><p>${row.planSubjectName}</p></div>
                </div>
                <div class="text_area">
                    <h2 class="text_content">${row.contentName}</h2>
                    <p class="text_range">${row.studyRange}</p>
                    <p class="text_time"><span class="time_limit">${row.expectedTime}분</span> 동안 집중해서 완료해봐요! 화이팅!<img src="/image/icon_redFire.svg"></p>
                </div>
                <button class="plan_complete" style="display: none;" data-id="${row.chatPlanId}">완료했습니다!</button>
                <button class="plan_start" data-id="${row.chatPlanId}">공부 시작하기!</button>
            </div>
            <div class="main_right">
                <div class="timer_option">
                    <p>쌤하고 타이머</p>
                    <div class="time">00:00</div>
                    <button type="button" class="reset"><img src="/image/icon_timer_restart.svg" alt="타이머 재시작">다시 시작</button>
                </div>
                <div class="timer-wrapper" style="--progress: 0%">
                    <div class="circle-bg"></div>
                    <div class="circle-progress" style="--progress: 0%"></div>
                    
                    <div class="inner-circle">
                        <img class="start" src="/image/icon_timer_start.svg" alt="시작">
                        <img class="pause" style="display: none;" src="/image/icon_timer_pause.svg" alt="일시정지">
                    </div>
                </div>
            </div>
        `,

        listItem: (row, isActive) => `
            <li class="do_study_item ${isActive ? 'active' : ''}" data-id="${row.chatPlanId}">
                <div class="col col_drag"><span class="drag-handle"><img src="/image/icon_move_dot.svg" alt="이동"></span></div>
                <div class="col col_source"><span class="source ${row.planOriginRemark}"></span><p>${row.planOriginName}</p></div>
                <div class="col col_subject"><span class="subject ${row.planSubjectRemark}"></span><p>${row.planSubjectName}</p></div>
                <div class="col col_content"><div><p>${row.contentName}</p><span>${row.studyRange}</span></div></div>
                <div class="col col_next"><p>${isActive ? '바로 다음 진행 예정' : '대기 중'}</p></div>
                <div class="col col_time"><span></span><p>목표는 <span class="time_left">${row.expectedTime}분</span>이에요!</p></div>
            </li>
        `,

        emptyState: () => `
            <section class="do_study_list">
                <div class="do_study_empty_box active">
                    <div class="prev_box">
                        <img src="/image/icon_add_object.svg" alt="오늘의 플랜 추가">
                        <h2>오늘의 PLAN이 없어요!</h2>
                        <p>PLAN을 채워주세요!</p>
                        <button class="go_btn go_today_plan">PLAN 만들러 가기</button>
                    </div>
                </div>
            </section>
        `,

        completeState: () => `
            <section class="do_study_list">
                <div class="do_study_empty_box active">
                     <div class="next_box">
                        <img src="/image/icon_congratulations.svg" alt="오늘의 플랜 모두 달성">
                        <h2>오늘의 PLAN을 모두 달성했어요!</h2>
                        <p>오늘 정말 훌륭했어요! <br>내가 해낸 것들을 자랑스럽게 확인해봐요.</p>
                        <button class="go_btn go_check_action">CHECK & ACTION 확인하기</button>
                    </div> 
                </div>
            </section>
        `,

    };

    // 타이머 전역 함수 O
    window.DoStudy = {

        init: async function() {
            // 플래너 탭 제어
            $('#navTabs li').removeClass('active');
            $('#navTabs li.presentation3').addClass('active');
            $('#navTabs').attr('class', `nav nav-tabs active3`);
            $("#snackBar").attr("class",`active3`);

            // 우측 세로 네비게이션 바 제어
            $('#quickNav button').removeClass('active');
            $('#quickNav .q2').addClass('active');

            console.log("doStudy init");

            STATE.$container.empty().attr('class', 'tab-pane active do_study');

            // 이벤트 바인딩
            this.event();

            // 데이터 조회
            await this.loadPlanList();

            // 탭 진입 시 모래시계 2초간 작동
            const $hourglass = $('.situation_area img');
            $hourglass.addClass('active');

             // 타이머 작동 중 아닐 때
            if (!DO_STUDY_TIMER.isRunning) {
                setTimeout(() => {
                    $hourglass.removeClass('active');
                }, 2000);
            }
        },

        loadPlanList: async function() {
            try {
                let res = await API.request(CONFIG.URL.LIST, API.toFormData({ searchDate: STATE.searchDate }));
                if (res.msgCode === '0') {
                    STATE.allPlans = res.rows || [];
                    this.render();
                }
            } catch (e) { API.handleError(); }
        },

        render: function() {
            let contentHtml = "";

            // 데이터가 없는 경우
            if (STATE.allPlans.length === 0) {
                contentHtml = TEMPLATES.emptyState();
                STATE.$container.html(TEMPLATES.layout(contentHtml));
                return;
            }

            let remaining = STATE.allPlans.filter(p => p.completeYn !== 'Y');
            let completed = STATE.allPlans.filter(p => p.completeYn === 'Y');

            // 모든 플랜을 완료한 경우
            if (remaining.length === 0) {
                contentHtml = TEMPLATES.completeState();
                STATE.$container.html(TEMPLATES.layout(contentHtml));

                // 모든 플랜 완료 시 타이머 정보 초기화
                DO_STUDY_TIMER.pause();
                DO_STUDY_TIMER.currentPlanId = null;
                DO_STUDY_TIMER.currentSeconds = 0;
                return;
            }

            // 진행률 계산 로직
            let completedCount = completed.length; // 실제 완료된 개수
            let totalCount = STATE.allPlans.length;

            // 현재 진행 중인 플랜의 가중치 계산: 타이머가 0초보다 크면
            let currentWeight = (DO_STUDY_TIMER.currentSeconds > 0) ? 0.5 : 0;

            // 전체 진행률 = (완료 개수 + 현재 플랜의 진행 가중치) / 전체 개수
            let progress = Math.floor(((completedCount + currentWeight) / totalCount) * 100);

            let stats = {
                complete: completedCount, // 표시용은 실제 완료 개수만
                total: totalCount,
                progress: progress,
                isRunning: DO_STUDY_TIMER.isRunning
            };

            let currentPlanHtml = TEMPLATES.currentPlan(remaining[0]);
            let listHtml = remaining.slice(1).map((row, idx) =>
                TEMPLATES.listItem(row, idx === 0)
            ).join('');

            contentHtml = TEMPLATES.mainContent(stats, currentPlanHtml, listHtml);
            STATE.$container.html(TEMPLATES.layout(contentHtml));

            // 타이머 동기화
            let mainPlan = remaining[0];
            if (!DO_STUDY_TIMER.currentPlanId || DO_STUDY_TIMER.currentPlanId !== mainPlan.chatPlanId) {
                DO_STUDY_TIMER.currentSeconds = 0;
                DO_STUDY_TIMER.totalSeconds = (parseInt(mainPlan.expectedTime) || 0) * 60;
                DO_STUDY_TIMER.currentPlanId = mainPlan.chatPlanId;
            }
            this.updateTimerUI();

            // 정렬 기능 초기화
            this.initSortable(remaining);

            // 리스트 1개 이하 하단 영역 숨김
            if (remaining.length <= 1) {
                STATE.$container.find('.do_study_plan_bottom').hide();
            }
        },

        updateTimerUI: function() {
            let $timeText = $('.timer_option .time');
            let $circleProgress = $('.circle-progress');
            let $hourglass = $('.situation_area img');

            if ($timeText.length === 0) return;

            const $startBtn = $('.plan_start');
            const $completeBtn = $('.plan_complete');

            if (DO_STUDY_TIMER.currentSeconds > 0) {
                $startBtn.hide();
                $completeBtn.show(); // '완료했습니다!' 노출
            } else {
                $startBtn.show();    // '공부 시작하기!' 노출
                $completeBtn.hide();
            }

            // 시작,정지 버튼 & 모래시계
            if (DO_STUDY_TIMER.isRunning) {
                $hourglass.addClass('active');
                $('.start').hide();
                $('.pause').show();
            } else {
                $hourglass.removeClass('active');
                $('.start').show();
                $('.pause').hide();
            }

            let min = Math.floor(DO_STUDY_TIMER.currentSeconds / 60);
            let sec = DO_STUDY_TIMER.currentSeconds % 60;
            $timeText.text(`${String(min).padStart(2, '0')}:${String(sec).padStart(2, '0')}`);

            let circlePercent = (DO_STUDY_TIMER.currentSeconds / DO_STUDY_TIMER.totalSeconds) * 100;
            $circleProgress.css('--progress', `${Math.min(circlePercent, 100)}%`);

            // 1초 되는 순간 상단 바 업데이트
            if (DO_STUDY_TIMER.currentSeconds === 1) {
                this.refreshTopProgressBar();
            }

            // 목표 시간 초과 시 색상 변경
            if (DO_STUDY_TIMER.totalSeconds > 0 && DO_STUDY_TIMER.currentSeconds >= DO_STUDY_TIMER.totalSeconds) {
                $timeText.css('color', '#F46969');
            } else {
                $timeText.css('color', '');
            }
        },

        // 상단 바 업데이트 로직
        refreshTopProgressBar: function() {
            let $mainProgressBar = $('.progress_bar');
            let $mainProgressText = $('.progress_area p');

            let completedCount = STATE.allPlans.filter(p => p.completeYn === 'Y').length;
            let totalCount = STATE.allPlans.length;

            // 타이머가 진행 중(1초 이상)이면
            let currentWeight = (DO_STUDY_TIMER.currentSeconds > 0) ? 0.5 : 0;
            let totalProgress = Math.floor(((completedCount + currentWeight) / totalCount) * 100);

            $mainProgressBar.css('width', `${totalProgress}%`);
            $mainProgressText.text(`${totalProgress}%`);
        },

        initSortable: function(remainingPlans) {
            let self = this;
            let $list = STATE.$container.find('.do_study_plan_bottom');

            if ($list.hasClass('ui-sortable')) {
                $list.sortable('refresh');
            } else {
                $list.sortable({
                    items: "> li.do_study_item",
                    handle: ".drag-handle",
                    axis: "y",
                    cursor: "grabbing",
                    placeholder: "ui-sortable-placeholder",
                    helper: function(e, li) {
                        let $originals = li.children();
                        let $helper = li.clone();
                        $helper.children().each(function(i) {
                            $(this).width($originals.eq(i).width());
                        });
                        return $helper;
                    },
                    start: function(e, ui) {
                        ui.placeholder.height(ui.item.outerHeight());
                    },
                    update: function() {
                        // ID 배열
                        let ids = $(this).sortable('toArray', { attribute: 'data-id' });

                        // 상단 메인 박스에 고정된 0번째 아이템 ID를 배열 맨 앞에 추가
                        if (remainingPlans.length > 0) {
                            ids.unshift(remainingPlans[0].chatPlanId);
                        }

                        // API 요청
                        API.request(CONFIG.URL.SORT, API.toFormData({ chatPlanIdArr: ids.join(',') }))
                            .done(function(res) {
                                if (res && res.msgCode === '0') {
                                    self.loadPlanList();
                                } else {
                                    API.handleError();
                                }
                            })
                            .fail(function() {
                                API.handleError();
                            });
                    }
                });
            }
        },

        completePlan: async function(id) {
            let completedTime = 0;

            // 타이머 기록이 있으면
            if (DO_STUDY_TIMER.currentSeconds > 0 && DO_STUDY_TIMER.currentPlanId === id) {
                completedTime = DO_STUDY_TIMER.currentSeconds;
            } else {
                let targetMinText = $('.time_limit').text().replace(/[^0-9]/g, ''); // 숫자만 추출
                let targetMin = parseInt(targetMinText) || 0;
                completedTime = targetMin * 60;
            }

            let formData = API.toFormData({
                chatPlanId: id,
                completeYn: 'Y',
                doStudyTimerYn: 'N',
                completedTime: completedTime,
                completedType: 'D'
            });

            let res = await API.request(CONFIG.URL.UPDATE, formData);

            if (res.msgCode === '0') {
                // 타이머 정지 및 초기화
                DO_STUDY_TIMER.pause();
                DO_STUDY_TIMER.currentSeconds = 0;

                await this.loadPlanList();


                // 전체 완료 여부
                let remainingPlans = STATE.allPlans.filter(p => p.completeYn !== 'Y');
                if (remainingPlans.length === 0) {
                    let userName = $('#userName').val();
                    modalEvent.todoComplete(userName, function() {
                        checkAndActionInit();
                    });
                } else {
                    // 아직 할 일이 남았을 때만 하단 플로팅 배너 노출
                    this.showBottomBanner();
                }
            }
        },

        updateDoStudyTimer: function(id, yn) {
            let formData = API.toFormData({
                chatPlanId: id,
                doStudyTimerYn: yn,
            });

            let res = API.request(CONFIG.URL.UPDATE, formData);

            if (res.msgCode === '0') {
                console.log('updateDoStudyTimer res', res.msgCode)
            }
        },

        showBottomBanner: function() {
            const $banner = $('.floating_banner.in_do_study');
            const $bar = $banner.find('.floating_progress .bar');
            const isNewUser = sessionStorage.getItem('isNewUser') === 'Y';

            // 신규 7초, 일반 5초
            const duration = isNewUser ? 7000 : 5000;
            const intervalTime = 100; // 0.1초
            let elapsed = 0;

            // 초기화
            $bar.css('width', '0%');
            $banner.addClass('active');

            // 이전 인터벌이 있다면 제거 (중복 실행 방지)
            if (STATE.bannerTimer) {
                clearInterval(STATE.bannerTimer);
            }

            STATE.bannerTimer = setInterval(() => {
                elapsed += intervalTime;
                let progress = (elapsed / duration) * 100;

                $bar.css('width', progress + '%');

                if (elapsed >= duration) {
                    clearInterval(STATE.bannerTimer);
                    $banner.removeClass('active');
                    // 애니메이션 종료 후 다음을 위해 bar 리셋
                    setTimeout(() => $bar.css('width', '0%'), 500);
                }
            }, intervalTime);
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

            // 공부 시작하기 버튼 클릭 시 타이머 시작
            STATE.$container.on('click.doStudy', '.plan_start', function() {
                let planId = $(this).data('id');
                let targetMin = parseInt($('.time_limit').text()) || 0;

                $('.start').hide();
                $('.pause').show();

                DO_STUDY_TIMER.start(planId, targetMin);

                self.updateDoStudyTimer(planId, 'Y');
            });

            STATE.$container.on('click.doStudy', '.timer-wrapper', function() {
                let planId = $('.plan_complete').data('id');

                // 타이머가 작동 중이면 pause 아니면 start
                if (DO_STUDY_TIMER.isRunning) {
                    $('.start').show();
                    $('.pause').hide();

                    DO_STUDY_TIMER.pause();

                    self.updateDoStudyTimer(planId, 'N');
                } else {
                    $('.start').hide();
                    $('.pause').show();

                    let targetMin = parseInt($('.time_limit').text()) || 0;

                    DO_STUDY_TIMER.start(planId, targetMin);

                    self.updateDoStudyTimer(planId, 'Y');
                }
            });

            // [타이머] 초기화 버튼
            STATE.$container.on('click.doStudy', '.reset', function(e) {
                e.stopPropagation();
                $('.start').show();
                $('.pause').hide();
                DO_STUDY_TIMER.reset();
                self.refreshTopProgressBar();
            });

            // 완료 버튼
            STATE.$container.on('click.doStudy', '.plan_complete', function() {
                self.completePlan($(this).data('id'));
            });

            // PLAN 만들기 탭 이동
            STATE.$container.on('click.doStudy', '.go_today_plan', function() {
                makingPlanInit();
            });

            // Check & Action 탭 이동
            STATE.$container.on('click.doStudy', '.go_check_action, .do_study_move', function() {
                checkAndActionInit();
            });

            // 플로팅 배너 닫기
            STATE.$container.on('click.doStudy', '.floating_close', function() {
                $('.floating_banner.in_do_study').removeClass('active');

                // 타이머
                if (STATE.bannerTimer) {
                    clearInterval(STATE.bannerTimer);
                }
            });
        }

    };

    window.doStudyInit = function() {
        DoStudy.init();
    };
});