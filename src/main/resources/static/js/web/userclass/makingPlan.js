$(function() {

    let CONFIG = {
        DAY_MAP : { "1": "월", "2": "화", "3": "수", "4": "목", "5": "금", "6": "토", "7": "일" },
        URL: {
            LIST: '/webuserplan/selectPlanList.do',
            INSERT: '/webuserplan/insertPlan.do',
            UPDATE: '/webuserplan/updatePlan.do',
            DELETE: '/webuserplan/deletePlan.do',
            LIST_REPEAT: '/webuserplan/selectRepeatPlanList.do',
            INSERT_REPEAT: '/webuserplan/insertRepeatPlan.do',
            UPDATE_REPEAT: '/webuserplan/updateRepeatPlan.do',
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
        $listContainer: null,

        // [반복 플랜]
        $selectedRepeatTab: null, // 선택된 탭
        targetInput: null, // 현재 선택된 날짜 인풋 요소
        mainCalendar: null // 캘린더 인스턴스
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
                return [10, 20, 30, 40, 50, 60, 70, 80, 90, 100, 110, 120].map(t =>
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
                        <div class="infoTitle">
                            <img style="width:30px;" src="/image/icon_plan.svg" alt="오늘 plan 만들기">
                            <h2>오늘 PLAN 만들기</h2>
                        </div>
                        <div class="repeat_area">
                            <div class="repeat_info" style="display: none;">
                                <img src="/image/planner_icon_3.svg" alt="작은로고">
                                <p><b>매주 반복되는 PLAN</b>이 있나요?<br>이곳에서 간편하게 등록해요.</p>
                            </div>
                            <button class="repeat_btn"><img src="/image/icon_repeat.svg" alt="반복">반복 PLAN 관리</button>
                        </div>
                    </div>
                </div>
                <div class="todayPlan_container">
                    <input style="display:none" type="text" name="fake_id"/>
                    <input style="display:none" type="password" name="fake_password"/>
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
                <div id="planRepeatPopup" class="plan_repeat_popup">
                    <div class="planRepeat_popup_box">
                        <div class="header_title">
                            <div>
                                <img src="/image/icon_repeat.svg" alt="반복">
                                <p>반복 PLAN 관리</p>
                            </div>
                            <img class="repeat_close_btn" src="/image/icon_close.svg" alt="팝업 닫기">
                        </div>
                        <div class="tab_area">
                            <div class="tab tab1 active"><span></span><p>등록하기</p></div>
                            <div class="tab tab2"><span></span><p>수정하기</p></div>
                        </div>
                        <div class="tab_register active">
                            <div class="scroll_box">
                                <div class="dropdown_area">
                                    <div class="dropdown_area_left">
                                        <p>출처<img src="/image/icon_from.svg" alt="출처"></p>
                                        <div class="dropdown">
                                            <button class="dropdown-btn">
                                                <span><img class="icon" src="/image/icon_school.svg" alt="">학교</span>
                                                <span class="dropdown-icon"><img src="/image/dropDown.svg" alt="드롭다운"></span>
                                            </button>
                                            <div class="dropdown-list">
                                                ${TEMPLATES.dropdownItems(STATE.categoryOriginList)}
                                            </div>
                                        </div>
                                    </div>
                                    <div class="dropdown_area_right">
                                        <p>과목</p>
                                        <div class="dropdown">
                                             <button class="dropdown-btn">
                                               <span><img class="icon" src="/image/icon_math.svg" alt="">수학</span>
                                               <span class="dropdown-icon"><img src="/image/dropDown.svg" alt="드롭다운"></span>
                                             </button>
                                             <div class="dropdown-list">
                                                ${TEMPLATES.dropdownItems(STATE.categorySubjectList)}
                                             </div>
                                        </div>
                                    </div>
                                </div>
                                <p>교재/콘텐츠</p>
                                <input class="content_input" name="repeatContentName" type="text" maxlength="20" placeholder="예 : 세븐브릭스" autocomplete="off">
                                <p>학습 범위</p>
                                <input class="range_input" name="repeatStudyRange" type="text" maxlength="20" placeholder="예 : 매일 2쪽 씩" autocomplete="off">
                                <p>예상 시간</p>
                                <div class="dropdown">
                                  <button class="dropdown-btn" name="repeatExpectedTime" data-value="20">
                                    <span>20분</span>
                                    <span class="dropdown-icon"><img src="/image/dropDown.svg" alt="드롭다운"></span>
                                  </button>
                                  <div class="dropdown-list">
                                    ${TEMPLATES.dropdownItems(null, 'time')}
                                  </div>
                                </div>
                                <p>반복 기간</p>
                                <div class="period_select center">
                                  <input type="radio" name="period" id="week1"><label class="week_1" for="week1"><p>1주일</p></label>
                                  <input type="radio" name="period" id="week2"><label class="week_2" for="week2"><p>2주일</p></label>
                                  <input type="radio" name="period" id="month1"><label class="month_1" for="month1"><p>1개월</p></label>
                                  <input type="radio" name="period" id="month2"><label class="month_2" for="month2"><p>2개월</p></label>
                                  <input type="radio" name="period" id="month3"><label class="month_3" for="month3"><p>3개월</p></label>
                                  <input type="radio" name="period" id="directly"><label class="direct" for="directly"><p>직접입력</p></label>
                                </div>
                                <div class="direct_area">
                                    <div class="direct_area_left">
                                        <p>시작일</p>
                                        <div><input class="start_input" type="text" readonly><p>부터</p></div>
                                    </div>
                                    <div class="direct_area_right">
                                        <p>종료일</p>
                                        <div><input class="end_input" type="text" readonly><p>까지</p></div>
                                    </div>
                                </div>
                                <span class="sync_statement"></span>
                                <p>반복 요일</p>
                                <div class="day_select">
                                  <input type="checkbox" id="mon2" value="1"><label for="mon2">월</label>
                                  <input type="checkbox" id="tue2" value="2"><label for="tue2">화</label>
                                  <input type="checkbox" id="wed2" value="3"><label for="wed2">수</label>
                                  <input type="checkbox" id="thu2" value="4"><label for="thu2">목</label>
                                  <input type="checkbox" id="fri2" value="5"><label for="fri2">금</label>
                                  <input type="checkbox" id="sat2" value="6"><label for="sat2">토</label>
                                  <input type="checkbox" id="sun2" value="7"><label for="sun2">일</label>
                                </div>
                                <span>*반복되는 요일을 선택하세요.</span>
                            </div>
                            <button class="planRepeat_savebtn">반복 PLAN 등록하기</button>
                        </div>
                        <div class="tab_modify">
                            <div class="tab_modify_empty_box">
                                <img src="/image/icon_add_object.svg" alt="반복 PLAN이 없어요!">
                                <h3>반복 PLAN이 없어요!</h3>
                                <p>반복되는 일정이 있다면 등록하세요!</p>
                            </div>
                            <ul class="todayPlan-ul"></ul>
                        </div>
                    </div>
                    <div class="calendar_re_from">
                        <div class="calendar_re_from_header">
                            <button class="arrow_re_from prev" type="button"></button>
                            <button class="arrow_re_from next" type="button"></button>
                        </div>
                        <div id="CalendarRgFrom"></div>
                    </div>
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
            let isRepeat = fn_emptyCheck(row.chatPlanRepeatId);
            let disabled = isDone ? 'disabled' : ''; // 완료된 항목 드래그 불가 처리

            return `
                <li class="todayPlan-item ${isRepeat ? 'repeat_item' : isReview ? 'review_item' : ''}" data-id="${row.chatPlanId}" ${disabled}>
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
                            <p class="confirmed-content">
                                ${isRepeat ? '<span class="repeat_badge"><img src="/image/icon_repeat_active.svg" alt="반복"><span>반복</span></span>' : ''}
                                ${row.contentName}
                            </p>
                            <span class="confirmed-range">
                                ${row.studyRange}
                            </span>
                        </div>
                        <input class="modify" name="modContentName" type="text" value="${row.contentName}" placeholder="교재/콘텐츠 수정" maxlength="30" autocomplete="off"/>
                    </div>
                    
                    <div class="col col-range">
                        <input class="modify" name="modStudyRange" value="${row.studyRange}" type="text" placeholder="학습 범위 수정" maxlength="30" autocomplete="off"/>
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
                        <div class="confirmed">
                            <button class="modifyBtn">수정</button>
                            ${isRepeat ? '' : '<button class="deleteBtn">삭제</button>'}
                        </div>
                        <div class="modify">
                            <button class="saveBtn">저장</button>
                            <button class="closeBtn">취소</button>
                        </div>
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
        `,

        listRepeatItem: function (row, index) {
            // 요일 한글 변환
            const dayNames = row.repeatDays.split(',').map(d => CONFIG.DAY_MAP[d.trim()] || d).join(', ');

            return `
                <li class="todayPlan-li" data-index="${index}">
                    <div class="li_box"> <div class="box_top">
                            <div>
                                <span class="source ${row.planOriginRemark}"></span><p class="${row.planOriginRemark}">${row.planOriginName}</p>
                                <span class="subject ${row.planSubjectRemark}"></span><p class="${row.planSubjectRemark}">${row.planSubjectName}</p>
                            </div>
                            <p class="target_time"><img src="/image/icon_targetTime.svg" alt="목표시간">${row.expectedTime}분</p>
                        </div>
                        <h3 class="text_h3">${row.contentName}</h3>
                        <p class="text_p text_p1">${row.startDate} ~ ${row.endDate} 까지</p>
                        <p class="text_p text_p2">${dayNames}</p>
                        <div class="box_bottom">
                            <p class="text_p text_p3">${row.studyRange}</p>
                            <div>
                                <button class="mod_btn" style="background-color: #E4FEFE; color:#11BEBE">수정</button>
                                <button class="del_btn" style="background-color: #FFEFEF; color:#F46969">삭제</button>
                            </div>
                        </div>
                    </div>
        
                    <div class="li_setting" style="display:none;" data-id="${row.chatPlanRepeatId}">
                        <div class="header_title">
                            <p>반복 PLAN 수정하기</p>
                            <img class="mod_close_btn" src="/image/icon_close12.svg" alt="닫기" style="cursor:pointer;">
                        </div>
                        <div class="radio-group" style="display: none;">
                            <div class="title">수정 범위 선택</div>
                            <label class="radio-item">
                                <input type="radio" name="updateOption_${index}" value="OPTION1" checked>
                                <span class="custom-radio"></span>
                                <span class="label-text">앞으로 모든 일정을 수정.</span>
                            </label>
                            <label class="radio-item">
                                <input type="radio" name="updateOption_${index}" value="OPTION2">
                                <span class="custom-radio"></span>
                                <span class="label-text">새로운 반복 PLAN으로 복사.</span>
                            </label>
                        </div>
                        
                        <div class="dropdown_area">
                            <div class="dropdown_area_left">
                                <p>출처&nbsp;<img src="/image/icon_info.svg" alt="설명"></p>
                                <div class="dropdown">
                                    <button class="dropdown-btn" name="modPlanOriginCode" data-value="${row.planOriginCode}">
                                        <span><img class="icon" src="/image/icon_${row.planOriginRemark}.svg">${row.planOriginName}</span>
                                        <span class="dropdown-icon"><img src="/image/dropDown.svg"></span>
                                    </button>
                                    <div class="dropdown-list">${TEMPLATES.dropdownItems(STATE.categoryOriginList)}</div>
                                </div>
                            </div>
                            <div class="dropdown_area_right">
                                <p>과목</p>
                                <div class="dropdown">
                                     <button class="dropdown-btn" name="modPlanSubjectCode" data-value="${row.planSubjectCode}">
                                        <span><img class="icon" src="/image/icon_${row.planSubjectRemark}.svg">${row.planSubjectName}</span>
                                        <span class="dropdown-icon"><img src="/image/dropDown.svg"></span>
                                    </button>
                                    <div class="dropdown-list">${TEMPLATES.dropdownItems(STATE.categorySubjectList)}</div>
                                </div>
                            </div>
                        </div>
                        <p>교재/콘텐츠</p>
                        <input class="content_input" name="repeatContentName" type="text" placeholder="예 : 쎈수학 4-1" maxlength="30" autocomplete="off" value="${row.contentName}">
                        <p>학습 범위</p>
                        <input class="range_input" name="repeatStudyRange" type="text" placeholder="예 : 10 ~ 15 페이지" maxlength="30" autocomplete="off" value="${row.studyRange}">
                        <p>예상 시간</p>
                        <div class="dropdown">
                          <button class="dropdown-btn" name="repeatExpectedTime" data-value="${row.expectedTime}">
                            <span>${row.expectedTime}분</span>
                            <span class="dropdown-icon"><img src="/image/dropDown.svg"></span>
                          </button>
                          <div class="dropdown-list">${TEMPLATES.dropdownItems(null, 'time')}</div>
                        </div>
                        <p>반복 기간</p>
                        <div class="period_select center">
                          <input type="radio" name="periodModify${index}" id="directlyModify${index}" checked><label class="direct" for="directlyModify"><p>직접입력</p></label>
                        </div>
                        <div class="direct_area_Modify active">
                            <div class="direct_area_left">
                                <p>시작일</p>
                                <div><input class="start_input" type="text" value="${row.startDate}" readonly></div>
                            </div>
                            <div class="direct_area_right">
                                <p>종료일</p>
                                <div><input class="end_input" type="text" value="${row.endDate}" readonly></div>
                            </div>
                        </div>
                        <span class="sync_statement"></span>
                        <p>반복 요일</p>
                        <div class="day_select">
                            ${[1, 2, 3, 4, 5, 6, 7].map(d => `
                                <input type="checkbox" id="mod_day_${index}_${d}" value="${d}" ${row.repeatDays.includes(d) ? 'checked' : ''}>
                                <label for="mod_day_${index}_${d}">${CONFIG.DAY_MAP[d]}</label>
                            `).join('')}
                        </div>
                        <span>*반복되는 요일을 선택하세요.</span>
                        <button class="planRepeat_savebtn update">반복 PLAN 수정하기</button>
                    </div>
                </li>
            `;
        },
    }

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

            // [반복 플랜] 이벤트 바인딩
            this.repeatEvents();

            // 플랜, 반복 플랜 조회
            await Promise.all([this.loadPlanList(), this.loadRepeatList()]);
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

        loadRepeatList: async function() {
            let res = await API.request(CONFIG.URL.LIST_REPEAT, API.toFormData(null));

            if (res.rows) {
                // 반복 플랜 말풍선
                if (res.rows.length < 2) {
                    $('.repeat_area .repeat_info').show();
                } else {
                    $('.repeat_area .repeat_info').hide();
                }

                if (res.rows.length === 0) {
                    $('.tab_modify_empty_box').addClass('active');
                    $('.todayPlan-ul').html('');
                } else {
                    $('.tab_modify_empty_box').removeClass('active');

                    let html = res.rows.map((row, i) => TEMPLATES.listRepeatItem(row, i)).join('');
                    $('.todayPlan-ul').html(html);

                    // 렌더링 직후 각 li에 원본 데이터를 객체로 저장
                    res.rows.forEach((row, i) => {
                        $(`.todayPlan-li[data-index="${i}"]`).data('item-data', row);
                    });
                }
            }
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

            // 레이아웃 초기화되니 반복 플랜 리스트도 다시 조회
            await Promise.all([this.loadPlanList(), this.loadRepeatList()]);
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
            let startDate = "";
            let endDate = "";
            let repeatDays = [];

            for (let [key, value] of formData.entries()) {
                const val = value ? value.toString().trim() : "";
                
                if (key === 'contentName') {
                    if (!fn_emptyCheck(val)) {
                        modalEvent.warning('', '교재/콘텐츠를 입력해주세요.');
                        return false;
                    }
                    if (value.length > 30) {
                        modalEvent.warning('', '교재/콘텐츠는 30자 이하로 등록이 가능합니다.');
                        return false;
                    }
                }

                if (key === 'studyRange') {
                    if (!fn_emptyCheck(val)) {
                        modalEvent.warning('', '학습범위를 입력해주세요.');
                        return false;
                    }
                    if (value.length > 30) {
                        modalEvent.warning('', '학습범위는 30자 이하로 등록이 가능합니다.');
                        return false;
                    }
                }

                if (key === 'periodType') {
                    if (!fn_emptyCheck(val)) {
                        modalEvent.warning('', '반복 기간을 선택해주세요.');
                        return false;
                    }
                }

                if (key === 'repeatDays') {
                    if (!fn_emptyCheck(val)) {
                        modalEvent.warning('', '반복 요일을 선택해주세요.');
                        return false;
                    } else {
                        repeatDays = val.split(',').map(Number); // [1, 3, 5] 형태로 변환
                    }
                }

                // 반복 시작/종료일
                if (key === 'startDate') {
                    if (!fn_emptyCheck(val)) {
                        modalEvent.warning('', '시작일을 선택해주세요.');
                        return false;
                    } else {
                        startDate = val;
                    }
                }

                if (key === 'endDate') {
                    if (!fn_emptyCheck(val)) {
                        modalEvent.warning('', '종료일을 선택해주세요.');
                        return false;
                    } else {
                        endDate = val;
                    }
                }
            }

            // [반복 플랜] 날짜 정밀 검증
            if (fn_emptyCheck(startDate) && fn_emptyCheck(endDate)) {
                const startDateObj = new Date(startDate + 'T00:00:00');
                const endDateObj = new Date(endDate + 'T00:00:00');

                let hasValidDay = false;
                let tempDate = new Date(startDateObj);

                // repeatDays가 ['7'] 처럼 문자열 배열일 수 있으므로 숫자로 변환
                const selectedDays = repeatDays.map(Number);

                while (tempDate <= endDateObj) {
                    let day = tempDate.getDay(); // JS는 0~6
                    if (day === 0) day = 7;      // 0을 7로 보정

                    if (selectedDays.includes(day)) {
                        hasValidDay = true;
                        break;
                    }
                    tempDate.setDate(tempDate.getDate() + 1);
                }

                if (!hasValidDay) {
                    modalEvent.warning('', '선택하신 기간 내에 해당 요일이 존재하지 않습니다.');
                    return false;
                }
            }

            return true;
        },

        // [반복 플랜] 캘린더 초기화
        initFlatpickr: function() {
            let self = this;
            if (STATE.mainCalendar) {
                STATE.mainCalendar.destroy();
            }

            let maxDate = new Date();
            maxDate.setMonth(maxDate.getMonth() + 6);

            STATE.mainCalendar = flatpickr("#CalendarRgFrom", {
                locale: "ko",
                dateFormat: "Y-m-d",
                inline: true,
                monthSelectorType: "static", // 퍼블리싱 매칭
                prevArrow: "",
                nextArrow: "",
                minDate: 'today',
                maxDate: maxDate, // 오늘로부터 6개월 이후 선택 불가
                onChange: function(selectedDates, dateStr) {
                    if (!STATE.targetInput) return;

                    // 선택한 날짜를 현재 타겟 인풋에 입력
                    STATE.targetInput.val(dateStr);

                    // 만약 선택한 인풋이 시작일
                    if (STATE.targetInput.hasClass('start_input')) {
                        const $setting = STATE.targetInput.closest('.li_setting').length
                            ? STATE.targetInput.closest('.li_setting')
                            : $('.tab_register');

                        // 종료일 값을 초기화
                        $setting.find('.end_input').val('');
                    }

                    // 캘린더 닫기
                    $('.calendar_re_from').removeClass('active');

                    // 문구 및 UI 동기화
                    self.syncStatement(STATE.$selectedRepeatTab);
                }
            });
        },

        // [반복 플랜] 캘린더 영역 하단 문구
        syncStatement: function($container) {
            if (!$container || !$container.length) {
                return;
            }

            let start = $container.find('.start_input').val();
            let end = $container.find('.end_input').val();

            // 값이 둘 다 있을 때
            if (start && end) {
                $container.find('span.sync_statement').html(`*<b>${start} ~ ${end}</b> 까지 PLAN이 반복됩니다.`);
            } else {
                $container.find('span.sync_statement').html('');
            }
        },

        // [반복 플랜] 날짜 자동 계산 (1주일, 1개월 등 버튼 클릭용)
        calculateRepeatDate: function(type) {
            let start = new Date();
            let end = new Date();

            switch (type) {
                case 'week1' : end.setDate(start.getDate() + 7); break;
                case 'week2' : end.setDate(start.getDate() + 14); break;
                case 'month1' : end.setMonth(start.getMonth() + 1); break;
                case 'month2' : end.setMonth(start.getMonth() + 2); break;
                case 'month3' : end.setMonth(start.getMonth() + 3); break;
            }

            const formatDate = (d) => d.toISOString().split('T')[0];

            let startStr = formatDate(start);
            let endStr = formatDate(end);

            STATE.$selectedRepeatTab.find('.start_input').val(startStr);
            STATE.$selectedRepeatTab.find('.end_input').val(endStr);

            // 캘린더 인스턴스 동기화
            if (STATE.mainCalendar) {
                STATE.mainCalendar.setDate([startStr, endStr]);
            }

            this.syncStatement(STATE.$selectedRepeatTab);
        },

        // [반복 플랜] 팝업 노출 제어
        repeatPopupHandler: function() {
            let $popup = STATE.$container.find('#planRepeatPopup');

            // 팝업이 닫혀있다가 열리는 순간에만 초기화 실행
            if (!$popup.hasClass('active')) {
                // 캘린더 인스턴스가 없다면 생성
                MakingPlan.initFlatpickr();

                // 초기화
                MakingPlan.revertRepeatChanges($popup);
            }

            $popup.toggleClass('active');
        },

        // [반복 플랜] 초기화
        revertRepeatChanges: function($popup) {
            const firstOrg = STATE.categoryOriginList[0];
            const firstSub = STATE.categorySubjectList[0];

            // 등록하기 탭
            const $registerTab = $popup.find('.tab_register');
            $registerTab.find('input[type="text"]').val('');
            $registerTab.find('input[type="checkbox"]').prop('checked', false);
            $registerTab.find('.sync_statement').removeClass('active').html('');
            $registerTab.find('input[name="period"]').prop('checked', false);

            // 등록하기 탭 드롭다운 초기화
            if (firstOrg) {
                const $btn = $registerTab.find('.dropdown_area_left .dropdown-btn');
                $btn.attr('data-value', firstOrg.categoryItemCode);
                $btn.find('span:first-child').html(`<img class="icon" src="/image/icon_${firstOrg.categoryItemRemark}.svg">${firstOrg.categoryItemName}`);
            }
            if (firstSub) {
                const $btn = $registerTab.find('.dropdown_area_right .dropdown-btn');
                $btn.attr('data-value', firstSub.categoryItemCode);
                $btn.find('span:first-child').html(`<img class="icon" src="/image/icon_${firstSub.categoryItemRemark}.svg">${firstSub.categoryItemName}`);
            }

            // 수정하기 탭
            const $modifyTab = $popup.find('.tab_modify');
            $modifyTab.find('.li_setting').hide().removeClass('active');
            $modifyTab.find('.li_box').removeClass('active');
            $modifyTab.find('input[type="text"]').val('');
            $modifyTab.find('.sync_statement').removeClass('active').html('');

            // 수정하기 탭 드롭다운 초기화
            if (firstOrg) {
                const $btns = $modifyTab.find('button[name="modPlanOriginCode"], button[name="planOriginCode"]');
                $btns.attr('data-value', firstOrg.categoryItemCode);
                $btns.find('span:first-child').html(`<img class="icon" src="/image/icon_${firstOrg.categoryItemRemark}.svg">${firstOrg.categoryItemName}`);
            }
            if (firstSub) {
                const $btns = $modifyTab.find('button[name="modPlanSubjectCode"], button[name="planSubjectCode"]');
                $btns.attr('data-value', firstSub.categoryItemCode);
                $btns.find('span:first-child').html(`<img class="icon" src="/image/icon_${firstSub.categoryItemRemark}.svg">${firstSub.categoryItemName}`);
            }

            // 수정하기 탭 수정 범위 초기화
            $modifyTab.find('.li_setting').each(function() {
                $(this).find('input[type="radio"][value="OPTION1"]').prop('checked', true);
            });

            // 공통 예상 시간 초기화
            $popup.find('button[name="repeatExpectedTime"]').attr('data-value', '10').find('span:first-child').text('10분');

            // 공통 UI 초기화
            $popup.find('.tab1, .tab_register').addClass('active');
            $popup.find('.tab2, .tab_modify').removeClass('active');

            setTimeout(function() {
                $popup.find('.planRepeat_popup_box, .scroll_box').scrollTop(0);
            }, 100);

            STATE.$selectedRepeatTab = $popup.find('.tab_register');
        },

        // [반복 플랜] 수정 폼 열기 및 데이터 동기화
        openModifyForm: function($li) {
            const rowData = $li.data('item-data');
            const $setting = $li.find('.li_setting');

            // 기존 UI 정리
            $('.todayPlan-li .li_box, .todayPlan-li .li_setting').removeClass('active');
            $('.li_setting').hide();;

            // 데이터 기존 값으로 교체
            $setting.find('input[name="repeatContentName"]').val(rowData.contentName);
            $setting.find('input[name="repeatStudyRange"]').val(rowData.studyRange);
            $setting.find('.start_input').val(rowData.startDate);
            $setting.find('.end_input').val(rowData.endDate);

            // 수정 범위
            $setting.find('input[type="radio"][value="OPTION1"]').prop('checked', true).trigger('change');

            // 요일 체크박스
            const days = rowData.repeatDays.split(',').map(d => d.trim());
            $setting.find('.day_select input').prop('checked', false);
            days.forEach(day => {
                $setting.find(`.day_select input[value="${day}"]`).prop('checked', true);
            });

            // 드롭다운을 해당 리스트의 원본 데이터로 재매핑
            this.syncModifyDropdown($setting, rowData);

            // 활성화 및 스크롤
            $li.find('.li_box').addClass('active');
            $setting.addClass('active').show();

            this.syncStatement($setting);
            this.handleUpdateUIByOption($setting, 'OPTION1');
        },

        // [반복 플랜] 드롭다운 매핑 로직 분리
        syncModifyDropdown: function($setting, rowData) {
            // 출처
            const $originBtn = $setting.find('button[name="modPlanOriginCode"]');
            $originBtn.attr('data-value', rowData.planOriginCode);
            $originBtn.find('span:first-child').html(`<img class="icon" src="/image/icon_${rowData.planOriginRemark}.svg">${rowData.planOriginName}`);

            // 과목
            const $subjectBtn = $setting.find('button[name="modPlanSubjectCode"]');
            $subjectBtn.attr('data-value', rowData.planSubjectCode);
            $subjectBtn.find('span:first-child').html(`<img class="icon" src="/image/icon_${rowData.planSubjectRemark}.svg">${rowData.planSubjectName}`);

            // 예상 시간
            const $timeBtn = $setting.find('button[name="repeatExpectedTime"]');
            $timeBtn.attr('data-value', rowData.expectedTime).find('span:first-child').text(rowData.expectedTime + '분');
        },

        // [반복 플랜] 옵션에 따른 UI 제어
        handleUpdateUIByOption: function($setting, option) {
            const $startInput = $setting.find('.start_input');
            const rowData = $setting.closest('.todayPlan-li').data('item-data');

            if (option === 'OPTION1') {
                $startInput.prop('disabled', true).val(rowData.startDate);
            } else {
                $startInput.prop('disabled', false);
            }
        },

        // [반복 플랜] 반복 플랜 등록
        saveRepeatPlan: async function($targetForm) {
            const type = $targetForm.hasClass('tab_register') ? 'INSERT' : 'UPDATE';

            // 반복 요일 배열
            let repeatDays = [];
            $targetForm.find('.day_select input[type="checkbox"]:checked').each(function() {
                repeatDays.push($(this).val());
            });

            let formData = new FormData();

            formData.append('planOriginCode', $targetForm.find('.dropdown_area_left .dropdown-btn').attr('data-value'));
            formData.append('planSubjectCode', $targetForm.find('.dropdown_area_right .dropdown-btn').attr('data-value'));
            formData.append('contentName', $targetForm.find('input[name=repeatContentName]').val());
            formData.append('studyRange', $targetForm.find('input[name=repeatStudyRange]').val());
            formData.append('expectedTime', $targetForm.find('button[name=repeatExpectedTime]').attr('data-value'));

            if (type === 'INSERT') {
                formData.append('periodType', $targetForm.find('input[name="period"]:checked').attr('id'));
            } else if (type === 'UPDATE') {
                formData.append('chatPlanRepeatId', $targetForm.data('id'));
                formData.append('updateOption', $targetForm.find('.radio-group input[type="radio"]:checked').val());
                formData.append('periodType', 'directly');
            }

            formData.append('startDate', $targetForm.find('.start_input').val());
            formData.append('endDate', $targetForm.find('.end_input').val());
            formData.append('repeatDays', repeatDays.join(',')); // 콤마로 구분

            if (this.validationCheck(formData)) {
                const url = type === 'INSERT' ? CONFIG.URL.INSERT_REPEAT : CONFIG.URL.UPDATE_REPEAT;
                let res = await API.request(url, formData);
                if (res.msgCode === '0') {
                    // 입력폼 초기화 및 리스트 갱신
                    STATE.$container.find('#planRepeatPopup').removeClass('active');
                    STATE.$selectedRepeatTab = null;
                    modalEvent.success('', res.msgDesc, async function() {
                        await Promise.all([MakingPlan.loadPlanList(), MakingPlan.loadRepeatList()]);
                    });
                }
            }
        },

        addDays: function(dateStr, days) {
            let result = new Date(dateStr);
            result.setDate(result.getDate() + days);
            return result.toISOString().split('T')[0];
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

        },

        // [반복 플랜]
        repeatEvents: function() {
            let self = this;
            STATE.$container.off('.repeatPlan');

            // 팝업 노출 제어
            STATE.$container.on('click.repeatPlan', '.repeat_btn, .repeat_close_btn', function() {
                self.repeatPopupHandler();
            });

            // 등록/수정하기 탭 전환
            STATE.$container.on('click.repeatPlan', '#planRepeatPopup .tab', function() {
                let $tab = $(this);
                $tab.addClass('active').siblings().removeClass('active');

                if ($tab.hasClass('tab1')) {
                    $('.tab_register').addClass('active');
                    $('.tab_modify').removeClass('active');
                    $('.tab_register .scroll_box').scrollTop(0);
                    STATE.$selectedRepeatTab = $('.tab_register');
                } else {
                    $('.tab_register').removeClass('active');
                    $('.tab_modify').addClass('active');
                    $('.tab_modify .todayPlan-ul').scrollTop(0);
                    $('.li_setting').hide();
                    STATE.$selectedRepeatTab = $('.tab_modify');
                }
                // 탭 전환 시 열려있는 캘린더 닫기
                $('.calendar_re_from').removeClass('active');
            });

            // 드롭다운
            STATE.$container.on('click.repeatPlan', '#planRepeatPopup .dropdown-btn', function(e) {
                e.stopPropagation();
                let $dropdown = $(this).closest('.dropdown');
                $('.dropdown').not($dropdown).removeClass('active');
                $dropdown.toggleClass('active');
            });

            // 드롭다운 선택
            STATE.$container.on('click.repeatPlan', '#planRepeatPopup .dropdown-item', function(e) {
                e.stopPropagation();
                let $item = $(this);
                let $dropdown = $item.closest('.dropdown');

                // 버튼의 첫 번째 span 교체
                $dropdown.find('.dropdown-btn span:first-child').html($item.html());

                // 값 저장
                $dropdown.find('.dropdown-btn').attr('data-value', $item.data('value'));
                $dropdown.removeClass('active');
            });

            // 반복 기간 선택
            STATE.$container.on('change.repeatPlan', 'input[name="period"]', function() {
                let id = $(this).attr('id');
                if (id === 'directly') {
                    $('.direct_area').addClass('active');
                } else {
                    $('.direct_area').removeClass('active');
                    self.calculateRepeatDate(id);
                }
            });

            // 캘린더 호출
            STATE.$container.on('click.repeatPlan', '.start_input, .end_input', function() {
                if ($(this).prop('disabled')) {
                    return;
                }

                STATE.targetInput = $(this);
                const $setting = STATE.targetInput.closest('.li_setting').length ? STATE.targetInput.closest('.li_setting') : $('.tab_register');
                const updateOption = $setting.find('input[name^="updateOption"]:checked').val();
                const isStartInput = STATE.targetInput.hasClass('start_input');

                let minDate = STATE.today;
                let maxDate = self.addDays(STATE.today, 180);

                // 종료일 인풋을 클릭했을 때만 시작일 기준으로 범위를 제한
                if (!isStartInput) {
                    const rowData = STATE.targetInput.closest('.todayPlan-li').data('item-data');
                    const currentStart = $setting.find('.start_input').val();

                    if (updateOption === 'OPTION1' && rowData) {
                        minDate = STATE.today;
                        maxDate = self.addDays(rowData.startDate, 180);
                    } else if (updateOption === 'OPTION2' || !updateOption) { // 신규 등록 포함
                        minDate = currentStart || STATE.today;
                        maxDate = self.addDays(minDate, 180);
                    }
                } else {
                    // 시작일 클릭 시에는 기본 범위(오늘~6개월) 적용
                    minDate = STATE.today;
                    maxDate = self.addDays(STATE.today, 180);
                }

                STATE.mainCalendar.set('minDate', minDate);
                STATE.mainCalendar.set('maxDate', maxDate);

                // 캘린더 위치 및 노출
                const rect = STATE.targetInput[0].getBoundingClientRect();
                $('.calendar_re_from').css({
                    'position': 'fixed',
                    'top': (rect.top + $(STATE.targetInput).outerHeight() + 5) + 'px',
                    'left': rect.left + 'px',
                    'z-index': 2000
                }).addClass('active');

                if (STATE.targetInput.val()) {
                    STATE.mainCalendar.setDate(STATE.targetInput.val());
                }
            });

            // 캘린더 이전달 이동
            STATE.$container.on('click.repeatPlan', '.arrow_re_from.prev', function(e) {
                e.preventDefault();
                e.stopPropagation();
                if (STATE.mainCalendar) {
                    STATE.mainCalendar.changeMonth(-1);
                }
            });

            // 캘린더 다음달 이동
            STATE.$container.on('click.repeatPlan', '.arrow_re_from.next', function(e) {
                e.preventDefault();
                e.stopPropagation();
                if (STATE.mainCalendar) {
                    STATE.mainCalendar.changeMonth(1);
                }
            });

            // 삭제
            STATE.$container.on('click.repeatPlan', '.del_btn', async function() {
                const $li = $(this).closest('.todayPlan-li');
                const $setting = $li.find('.li_setting');
                const id = $setting.data('id');

                modalEvent.info('', '등록된 반복 PLAN을.<br><b>정말 삭제 하시겠습니까?</b>', async () => {
                    let res = await API.request(CONFIG.URL.UPDATE_REPEAT, API.toFormData({ chatPlanRepeatId: id, updateOption: 'DELETE' }));
                    if (res.msgCode === '0') {
                        // 입력폼 초기화 및 리스트 갱신
                        STATE.$container.find('#planRepeatPopup').removeClass('active');
                        STATE.$selectedRepeatTab = null;
                        modalEvent.success('', res.msgDesc, async function() {
                            await Promise.all([self.loadPlanList(), self.loadRepeatList()]);
                        });
                    }
                });
            });

            // 수정 버튼 클릭
            STATE.$container.on('click.repeatPlan', '.mod_btn', function() {
                self.openModifyForm($(this).closest('.todayPlan-li'));
            });

            // 라디오 버튼 변경 (옵션)
            STATE.$container.on('change.repeatPlan', 'input[name^="updateOption"]', function() {
                self.handleUpdateUIByOption($(this).closest('.li_setting'), $(this).val());
            });

            // 수정 닫기 버튼
            STATE.$container.on('click.repeatPlan', '.mod_close_btn', function() {
                const $li = $(this).closest('.todayPlan-li');
                $li.find('.li_box, .li_setting').removeClass('active');
                $li.find('.li_setting').hide();
            });

            // 저장
            STATE.$container.on('click.repeatPlan', '.planRepeat_savebtn', async function() {
                const $target = $(this).closest('.li_setting').length ? $(this).closest('.li_setting') : $('.tab_register');
                await self.saveRepeatPlan($target);
            });

            // 외부 클릭 시 드롭다운 및 팝업 닫기
            STATE.$container.off('click.repeatPlanClose').on('click.repeatPlanClose', function(e) {
                if (!$(e.target).closest('#planRepeatPopup .dropdown, .calendar_re_from, .start_input, .end_input').length) {
                    $('.dropdown').removeClass('active');
                    $('.calendar_re_from').removeClass('active');
                }
            });
        },
    };

    window.makingPlanInit = function() {
        MakingPlan.init();
    };
});