$(function() {

    let CONFIG = {
        URL: {
            LIST: '/webuserplan/selectPlanList.do',
            INSERT: '/webuserplan/insertPlan.do',
            UPDATE: '/webuserplan/updatePlan.do',
            DELETE: '/webuserplan/deletePlan.do',
            SORT: '/webuserplan/sortOrder.do',
            CATEGORY_OPT: '/webcategoryitem/selectListCategoryItemOption.do'
        }
    };

    let STATE = {
        today: fn_getToDate(),
        searchDate: fn_getToDate(),
        categoryOriginList: [],
        categorySubjectList: [],

        $container: $('#article1 .tab-pane.active'),
        $listContainer: null
    };

    // API Handler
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
        }
    };

    let TEMPLATES = {
        // 드롭다운 아이템 생성
        dropdownItems: (list, type) => {
            if (type === 'time') {
                return [10, 20, 30, 40, 50, 60].map(t =>
                    `<div class="dropdown-item" data-value="${t}">${t}분</div>`
                ).join('');
            }
            return list.map(item => `
                <div class="dropdown-item ${item.categoryItemRemark}" data-value="${item.categoryItemCode}">
                    <img class="icon" src="/image/icon_${item.categoryItemRemark}.svg" alt="">${item.categoryItemName}
                </div>
            `).join('');
        },

        // 상단 날짜 및 입력 폼 컨테이너
        layout: (dateStr, displayDate) => {
            let isToday = (STATE.searchDate === STATE.today); // 오늘인지 확인

            return `
                <div class="todayPlan_top">
                    <div class="todayPlan_top_date">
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
                    <div class="todayPlan_top_info">
                        <div class="infoTitle"><img style="width:30px;" src="/image/icon_plan.svg" alt="오늘 plan 만들기"><h2>오늘 PLAN 만들기</h2></div>
                    </div>
                </div>
                <div class="todayPlan_container">
                    <div class="cellArea">
                        ${TEMPLATES.inputCells()}
                    </div>
                    <section class="todayPlan-list">
                        <div class="todayPlan-list_header">
                            <div class="col col-drag"></div>
                            <div class="col col-source">출처</div>
                            <div class="col col-subject">과목</div>
                            <div class="col col-content">교재/콘텐츠 및 학습 범위</div>
                            <div class="col col-range"></div>
                            <div class="col col-review"></div>
                            <div class="col col-time">목표 시간</div>
                            <div class="col col-modify"></div>
                            <div class="col col-check">완료여부</div>
                        </div>
                        <ul class="todayPlan-items"></ul>
                    </section>
                </div>
                <div class="floating_banner in_today_plan">
                    <div>
                        <span>DO 시작하기</span>
                        <p>계획을 모두 세웠나요? 이제 실천할 시간이에요!</p>
                    </div>
                    <button class="do_study_move">공부하러가기<img src="/image/floating_banner_arrow.svg" alt="공부하러가기"></button>
                </div>
            `;
        },

        // 입력 폼 (상단)
        inputCells: () => `
            <div class="cell cell1">
                <p>출처&nbsp;<img src="/image/icon_info.svg" alt="설명"></p>
                <div class="dropdown input-origin">
                    <button class="dropdown-btn" data-value="PO0002"><span><img class="icon" src="/image/icon_academy.svg">학원</span><span class="dropdown-icon"><img src="/image/dropDown.svg"></span></button>
                    <div class="dropdown-list">${TEMPLATES.dropdownItems(STATE.categoryOriginList)}</div>
                </div>
            </div>
            <div class="cell cell2">
                <p>과목</p>
                <div class="dropdown input-subject">
                    <button class="dropdown-btn" data-value="PS0001"><span><img class="icon" src="/image/icon_math.svg">수학</span><span class="dropdown-icon"><img src="/image/dropDown.svg"></span></button>
                    <div class="dropdown-list">${TEMPLATES.dropdownItems(STATE.categorySubjectList)}</div>
                </div>
            </div>
            <div class="cell cell3"><p>교재/콘텐츠</p><input type="text" class="input-content" placeholder="예 : 쎈수학 4-1" maxlength="30" autocomplete="off"></div>
            <div class="cell cell4"><p>학습 범위</p><input type="text" class="input-range" placeholder="예 : 10 ~ 15 페이지" maxlength="30" autocomplete="off"></div>
            <div class="cell cell5">
                <p>예상 시간</p>
                <div class="dropdown input-time">
                    <button class="dropdown-btn" data-value="10"><span>10분</span><span class="dropdown-icon"><img src="/image/dropDown.svg"></span></button>
                    <div class="dropdown-list">${TEMPLATES.dropdownItems(null, 'time')}</div>
                </div>
            </div>
            <div class="cell cell6"><p>&nbsp;</p><button class="planAdd">추가<img src="/image/icon_plus.svg"></button></div>
        `,

        // 리스트 아이템
        listItem: (row) => {
            let isDone = row.completeYn === 'Y';
            let isReview = fn_emptyCheck(row.reviewChatPlanId);
            let disabled = isDone ? 'disabled' : ''; // 완료된 항목 드래그 불가 처리

            return `
            <li class="todayPlan-item ${isReview ? 'review_item' : ''}" data-id="${row.chatPlanId}" ${disabled}>
                <div class="col col-drag"><span class="drag-handle"><img src="/image/icon_move_dot.svg" alt="이동"></span></div>
                
                <div class="col col-source">
                    <span class="source confirmed ${row.planOriginRemark}"></span><p class="confirmed ${row.planOriginRemark}">${row.planOriginName}</p>
                    <div class="dropdown modify">
                        <button class="dropdown-btn" name="modPlanOriginCode" data-value="${row.planOriginCode}" 
                                data-orgcode="${row.planOriginCode}" data-orgremark="${row.planOriginRemark}" data-orgname="${row.planOriginName}">
                            <span><img class="icon" src="/image/icon_${row.planOriginRemark}.svg">${row.planOriginName}</span>
                            <span class="dropdown-icon"><img src="/image/dropDown.svg"></span>
                        </button>
                        <div class="dropdown-list">${TEMPLATES.dropdownItems(STATE.categoryOriginList)}</div>
                    </div>
                </div>
                
                <div class="col col-subject">
                    <span class="subject confirmed ${row.planSubjectRemark}"></span><p class="confirmed ${row.planSubjectRemark}">${row.planSubjectName}</p>
                    <div class="dropdown modify">
                        <button class="dropdown-btn" name="modPlanSubjectCode" data-value="${row.planSubjectCode}"
                                data-orgcode="${row.planSubjectCode}" data-orgremark="${row.planSubjectRemark}" data-orgname="${row.planSubjectName}">
                            <span><img class="icon" src="/image/icon_${row.planSubjectRemark}.svg">${row.planSubjectName}</span>
                            <span class="dropdown-icon"><img src="/image/dropDown.svg"></span>
                        </button>
                        <div class="dropdown-list">${TEMPLATES.dropdownItems(STATE.categorySubjectList)}</div>
                    </div>
                </div>
                
                <div class="col col-content">
                    <div class="confirmed">
                        <p class="confirmed-content">${row.contentName}</p><span class="confirmed-range">${row.studyRange}</span>
                    </div>
                    <input class="modify" name="modContentName" type="text" value="${row.contentName}" placeholder="교재/콘텐츠 수정" maxlength="30"/>
                </div>
                
                <div class="col col-range">
                    <input class="modify" name="modStudyRange" value="${row.studyRange}" type="text" placeholder="학습 범위 수정" maxlength="30"/>
                </div>
                
                <div class="col col-review">
                    ${isReview && row.parentPlanDate ? `
                        <span class="review">
                            <span class="month">${row.parentPlanDate.split('-')[1]}</span>월
                            <span class="day">${row.parentPlanDate.split('-')[2]}</span>일 복습
                        </span>
                    ` : ''}
                </div>
                
                <div class="col col-time">
                    <p class="confirmed" data-value="${row.expectedTime}"><img src="/image/icon_targetTime.svg">${row.expectedTime}분</p>
                    <div class="dropdown modify">
                        <button class="dropdown-btn" name="modExpectedTime" data-value="${row.expectedTime}" data-orgvalue="${row.expectedTime}">
                            <span>${row.expectedTime}분</span><span class="dropdown-icon"><img src="/image/dropDown.svg"></span>
                        </button>
                        <div class="dropdown-list">${TEMPLATES.dropdownItems(null, 'time')}</div>
                    </div>
                </div>
                
                <div class="col col-modify">
                    <div class="confirmed"><button class="modifyBtn">수정</button><button class="deleteBtn">삭제</button></div>
                    <div class="modify"><button class="saveBtn">저장</button><button class="closeBtn">취소</button></div>
                </div>
                
                <div class="col col-check">
                    <label class="img-checkbox">
                        <input type="checkbox" name="completeYn" value="Y" ${isDone ? 'checked' : ''}>
                        <div class="checkmark"></div>
                    </label>
                </div>
            </li>
        `;
        },

        emptyState: () => `
            <div class="todayPlan_empty_box active">
                <img src="/image/icon_add_object.svg" alt="없음">
                <h2>오늘의 PLAN이 없어요!</h2><p>PLAN을 채워주세요!</p>
            </div>
        `
    };

    let MakingPlan = {

        init: async function() {
            // 플래너 탭 제어
            $('#navTabs li').removeClass('active');
            $('#navTabs li.presentation2').addClass('active');
            $('#navTabs').attr('class', `nav nav-tabs active2`);
            $("#snackBar").attr("class",`active2`);

            // 우측 세로 네비게이션 바 제어
            $('#quickNav button').removeClass('active');
            $('#quickNav .q1').addClass('active');

            console.log("makingPlan init");

            STATE.$container.empty().attr('class', 'tab-pane active today-plan');

            // 카테고리 데이터
            let [originRes, subjectRes] = await Promise.all([
                API.request(CONFIG.URL.CATEGORY_OPT, API.toFormData({ categoryCode: "PLAN_ORIGIN" })),
                API.request(CONFIG.URL.CATEGORY_OPT, API.toFormData({ categoryCode: "PLAN_SUBJECT" }))
            ]);

            STATE.categoryOriginList = originRes.rows || [];
            STATE.categorySubjectList = subjectRes.rows || [];

            // 시작일 오늘
            STATE.searchDate = STATE.today;

            // 레이아웃
            this.renderLayout();

            // 이벤트 바인딩
            this.event();

            // 데이터 조회
            await this.loadPlanList();
        },

        renderLayout: function() {
            let parts = STATE.searchDate.split('-');
            let displayDate = {
                month: parts[1],
                day: parts[2],
                week: fn_getDayName(STATE.searchDate)
            };

            STATE.$container.html(TEMPLATES.layout(STATE.searchDate, displayDate));
            STATE.$listContainer = STATE.$container.find('.todayPlan-items');
            this.initSortable();
        },

        loadPlanList: async function() {
            try {
                let res = await API.request(CONFIG.URL.LIST, API.toFormData({ searchDate: STATE.searchDate }));
                if (res.msgCode === '0') {
                    this.renderList(res.rows);
                }
            } catch (e) { API.handleError(); }
        },

        renderList: function(rows) {
            // Do 공부하기 배너 제거
            $('.floating_banner').removeClass('active');

            STATE.$listContainer.empty();

            if (!rows || rows.length === 0) {
                STATE.$listContainer.append(TEMPLATES.emptyState());
            } else {
                let html = rows.map(row => TEMPLATES.listItem(row)).join('');
                STATE.$listContainer.append(html);

                let isToday = (STATE.searchDate === STATE.today);
                let isCompleteAll = true;
                rows.forEach(p => {
                    if (p.completeYn === 'N') {
                        isCompleteAll = false;
                    }
                });

                // 오늘 기준 완료되지 않은 플랜 있을 시 Do 공부하기 배너 노출
                if (isToday && !isCompleteAll) {
                    $('.floating_banner').addClass('active');
                }
            }
            // Sortable 갱신
            STATE.$listContainer.sortable('refresh');
        },

        // 날짜 변경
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

            // 다시 그리기
            this.renderLayout();
            await this.loadPlanList();
        },

        // 플랜 추가
        addPlan: async function() {
            let $root = $('.todayPlan_container .cellArea');
            let origin = $root.find('.input-origin .dropdown-btn').attr('data-value');
            let subject = $root.find('.input-subject .dropdown-btn').attr('data-value');
            let content = $root.find('.input-content').val();
            let range = $root.find('.input-range').val();
            let time = $root.find('.input-time .dropdown-btn').attr('data-value');

            let formData = API.toFormData({
                planOriginCode: origin,
                planSubjectCode: subject,
                contentName: content,
                studyRange: range,
                expectedTime: time,
                planDate: STATE.searchDate
            });

            if (this.validationCheck(formData)) {
                let res = await API.request(CONFIG.URL.INSERT, formData);
                if (res.msgCode === '0') {
                    // 입력폼 초기화 및 리스트 갱신
                    $root.html(TEMPLATES.inputCells());
                    await this.loadPlanList();
                }
            }
        },

        // 플랜 수정 저장
        updatePlan: async function($item, isCheckUpdate = false) {
            let id = $item.data('id');
            let data = { chatPlanId: id };

            // 현재 수정하려는 아이템이 리스트의 0번째인지 확인
            let isFirstRow = $item.is(':first-child');

            if (isCheckUpdate) {
                let minutes = $item.find('.col-time .confirmed').attr('data-value');
                data.completedTime = $item.find('input[name="completeYn"]').prop('checked') ? (parseInt(minutes) * 60) : 0;
                data.completeYn = $item.find('input[name="completeYn"]').prop('checked') ? 'Y' : 'N';
                data.completedType = $item.find('input[name="completeYn"]').prop('checked') ? 'P' : '';
            } else {
                data.planOriginCode = $item.find('button[name=modPlanOriginCode]').attr('data-value');
                data.planSubjectCode = $item.find('button[name=modPlanSubjectCode]').attr('data-value');
                data.contentName = $item.find('input[name=modContentName]').val();
                data.studyRange = $item.find('input[name=modStudyRange]').val();
                data.expectedTime = $item.find('button[name=modExpectedTime]').attr('data-value');
            }

            let formData = API.toFormData(data);

            if (this.validationCheck(formData)) {
                let res = await API.request(CONFIG.URL.UPDATE, formData);
                if (res.msgCode === '0') {
                    // 0번째라면 타이머 초기화
                    if (isFirstRow) {
                        DO_STUDY_TIMER.pause();
                        DO_STUDY_TIMER.currentSeconds = 0;
                        DO_STUDY_TIMER.currentPlanId = null;
                    }

                    await this.loadPlanList();
                    if (isCheckUpdate && data.completeYn === 'Y') {
                        this.showSnackbar();
                    }
                }
            }
        },

        deletePlan: async function(id) {
            let res = await API.request(CONFIG.URL.DELETE, API.toFormData({ chatPlanId: id }));
            if (res.msgCode === '0') {
                await this.loadPlanList();
            }
        },

        toggleEditMode: function($btn, isEdit) {
            let $item = $btn.closest('.todayPlan-item');
            $item.find('.modify').toggle(isEdit);
            $item.find('.confirmed').toggle(!isEdit);
            $item.find('.col-modify').toggleClass("active", isEdit);

            if (!isEdit) {
                this.revertChanges($item);
            }
        },

        // 취소 시 UI 원복 (data-org 속성 활용)
        revertChanges: function($item) {
            // Dropdown 복구
            $item.find('.dropdown-btn').each(function() {
                let $btn = $(this);
                if ($btn.attr('name') === 'modExpectedTime') {
                    let orgVal = $btn.data('orgvalue');
                    $btn.attr('data-value', orgVal).find('span').first().text(`${orgVal}분`);
                } else {
                    let orgCode = $btn.data('orgcode');
                    let orgName = $btn.data('orgname');
                    let orgRemark = $btn.data('orgremark');
                    $btn.attr('data-value', orgCode)
                        .find('span').first().html(`<img class="icon" src="/image/icon_${orgRemark}.svg">${orgName}`);
                }
            });

            // Input 복구
            let orgContent = $item.find('.confirmed-content').text();
            let orgRange = $item.find('.confirmed-range').text();
            $item.find('input[name=modContentName]').val(orgContent);
            $item.find('input[name=modStudyRange]').val(orgRange);
        },

        showSnackbar: function() {
            let $snackBar = $('#snackBar');
            $snackBar.removeClass("fadein fadeout active");
            void $snackBar[0].offsetWidth;

            setTimeout(() => $snackBar.addClass('fadein active'), 100);
            setTimeout(() => $snackBar.addClass('fadeout'), 3600);
            setTimeout(() => $snackBar.removeClass('fadein active'), 4600);
        },

        initSortable: function() {
            let beforeFirstId = null; // 드래그 시작 전 0번째 ID를 담을 변수

            STATE.$listContainer.sortable({
                items: "> li.todayPlan-item:not([disabled])",
                handle: ".drag-handle",
                axis: "y",
                cursor: "grabbing",

                // 드래그 시작 시 0번째 ID 저장
                start: function(e, ui) {
                    beforeFirstId = $(this).sortable('toArray', { attribute: 'data-id' })[0];
                },

                update: function() {
                    let ids = $(this).sortable('toArray', { attribute: 'data-id' });
                    let afterFirstId = ids[0]; // 정렬 후의 0번째 ID

                    API.request(CONFIG.URL.SORT, API.toFormData({ chatPlanIdArr: ids.join(',') }))
                        .done(function(res) {
                            if (res && res.msgCode === '0') {
                                // 0번째 ID가 변경되었는지 비교 && 오늘일자
                                if (beforeFirstId !== afterFirstId && STATE.searchDate === STATE.today) {
                                    DO_STUDY_TIMER.pause();
                                    DO_STUDY_TIMER.currentSeconds = 0;
                                    DO_STUDY_TIMER.currentPlanId = null;
                                }
                            } else {
                                API.handleError();
                            }
                        })
                        .fail(function () {
                            API.handleError();
                        });
                }
            });
        },

        // 유효성 검사
        validationCheck: function(formData) {
            for (let [key, value] of formData.entries()) {
                if (key === 'contentName') {
                    if (!fn_emptyCheck(value.trim())) {
                        modalEvent.warning('', '교재/콘텐츠를 입력해주세요.');
                        return false;
                    }
                    if (value.length > 30) {
                        modalEvent.warning('', '교재/콘텐츠는 30자 이하로 등록이 가능합니다.');
                        return false;
                    }
                }

                if (key === 'studyRange') {
                    if (!fn_emptyCheck(value.trim())) {
                        modalEvent.warning('', '학습범위를 입력해주세요.');
                        return false;
                    }
                    if (value.length > 30) {
                        modalEvent.warning('', '학습범위는 30자 이하로 등록이 가능합니다.');
                        return false;
                    }
                }
            }

            return true;
        },

        event: function() {
            let self = this;

            STATE.$container.off('.schedule .todayPlan .doStudy .checkAndAction');

            // 드롭다운 토글 및 선택
            STATE.$container.on('click.todayPlan', '.todayPlan_container .dropdown', function(e) {
                e.stopPropagation();
                $('.dropdown').not(this).removeClass('active');
                $(this).toggleClass('active');
            });

            STATE.$container.on('click.todayPlan', '.todayPlan_container .dropdown-item', function(e) {
                e.stopPropagation();
                let $item = $(this);
                let $btn = $item.closest('.dropdown').find('.dropdown-btn');

                $btn.attr('data-value', $item.data('value'));
                $btn.find('span').first().html($item.html());
                $item.closest('.dropdown').removeClass('active');
            });

            // 외부 클릭 시 드롭다운 닫기
            STATE.$container.on('click.todayPlan', function() {
                $('.dropdown').removeClass('active');
            });

            // 날짜 이동
            STATE.$container.on('click.todayPlan', '.date_prevBtn, .date_nextBtn, .today_jump', function() {
                self.changeDate($(this).data('action'));
            });

            // 플랜 추가
            STATE.$container.on('click.todayPlan', '.planAdd', function() {
                self.addPlan();
            });

            // 리스트 수정
            STATE.$container.on('click.todayPlan', '.modifyBtn', function() {
                self.toggleEditMode($(this), true);
            });

            // 리스트 취소
            STATE.$container.on('click.todayPlan', '.closeBtn', function() {
                self.toggleEditMode($(this), false);
            });

            // 리스트 저장
            STATE.$container.on('click.todayPlan', '.saveBtn', function() {
                self.updatePlan($(this).closest('.todayPlan-item'));
            });

            // 리스트 삭제
            STATE.$container.on('click.todayPlan', '.deleteBtn', function() {
                let id = $(this).closest('.todayPlan-item').data('id');

                modalEvent.info('', '정말 삭제 하시겠습니까?', async () => {
                    await self.deletePlan(id);
                });
            });

            // 리스트 완료
            STATE.$container.on('change.todayPlan', 'input[name="completeYn"]', function() {
                self.updatePlan($(this).closest('.todayPlan-item'), true);
            });

            // Do 공부하기 탭 이동
            STATE.$container.on('click.todayPlan', '.do_study_move', function() {
                doStudyInit();
            });
        }
    };

    window.makingPlanInit = function() {
        MakingPlan.init();
    };
});