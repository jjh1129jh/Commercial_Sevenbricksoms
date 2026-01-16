$(function() {

    let CONFIG = {
        START_HOUR: 6,
        END_HOUR: 22,
        INTERVAL: 30, // 분 단위
        DAYS: ['mon', 'tue', 'wed', 'thu', 'fri', 'sat', 'sun'],
        DAYS_KOR: ['월', '화', '수', '목', '금', '토', '일'],
        URL: {
            LIST: '/webcategoryitem/selectListCategoryItemOption.do',
            SCHEDULE_LIST: '/webuserschedule/selectScheduleList.do',
            UPDATE: '/webuserschedule/updateSchedule.do',
            UPDATE_RANGE: '/webuserschedule/updateScheduleRange.do',
            DELETE: '/webuserschedule/deleteSchedule.do'
        }
    };

    let STATE = {
        seasonType: 'S',
        categoryActivityList: [],
        isDragging: false,
        dragStart: { hour: null, day: null },
        dragEnd: { hour: null, day: null },
        selectedCells: [], // 드래그로 선택된 셀 데이터

        $container: $('#article1 .tab-pane.active'),
        $scheduleBody: null,
        $popup: null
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
                modalEvent.danger("오류", "작업을 수행할 수 없습니다. 네트워크를 확인해주세요.");
            } else {
                alert("네트워크 오류가 발생했습니다.");
            }
        },

        createFormData: function(obj) {
            let formData = new FormData();
            for (let key in obj) {
                formData.append(key, obj[key]);
            }
            return formData;
        }
    };

    let TEMPLATES = {
        categoryItem: (item, type, name, idPrefix) => {
            if (type === 'total') {
                return `
                    <div class="todo_box ${item.categoryItemRemark}">
                        <div class="todo">
                            <img src="/image/planner_icon_${item.categoryItemRemark}.svg" alt="${item.categoryItemName}"><p>${item.categoryItemName}</p>
                        </div>
                        <div class="total_time">
                            <div class="total_hour"><span class="total_hour_data"></span></div>
                            <div class="total_minute"><span class="total_minute_data">0분</span></div>
                        </div>
                    </div>
                `;
            } else { // radio
                let domId = `${idPrefix}-${item.categoryItemRemark}`;
                return `
                    <input type="radio" name="${name}" id="${domId}" value="${item.categoryItemCode}">
                    <label class="${item.categoryItemRemark}" for="${domId}">
                        <img src="/image/planner_icon_${item.categoryItemRemark}.svg" alt="${item.categoryItemName}"><p>${item.categoryItemName}</p>
                    </label>
                `;
            }
        },

        timeOption: (val, label) => `<p class="dropdown-item" data-value="${val}">${label}</p>`,

        scheduleRow: (timeLabel, timeDBFormat, hourIndex, scheduleMap) => {
            let rowHtml = `<tr><td class="time_label">${timeLabel}</td>`;

            for (let dayIdx = 1; dayIdx <= 7; dayIdx++) {
                let dayClass = CONFIG.DAYS[dayIdx - 1];
                let key = `${timeDBFormat}_${dayIdx}`;
                let event = scheduleMap[key];

                let cssClass = event ? event.planActivityRemark : 'empty';
                let text = event ? event.activityName : '';

                rowHtml += `
                    <td data-day-index="${dayIdx}">
                        <div class="schedule_cell ${dayClass} ${cssClass}" 
                             data-hour="${hourIndex}" 
                             data-day="${dayIdx}" 
                             data-time="${timeDBFormat}">
                            <span class="schedule_icon"></span>
                            <p class="schedule_todo_text">${text}</p>
                        </div>
                    </td>
                `;
            }
            rowHtml += '</tr>';
            return rowHtml;
        }
    };

    let WeeklySchedule = {

        init: async function() {
            // 플래너 탭 제어
            $('#navTabs li').removeClass('active');
            $('#navTabs li.presentation1').addClass('active');
            $('#navTabs').attr('class', `nav nav-tabs active1`);
            $("#snackBar").attr("class",`active1`);

            console.log("weeklySchedule init");

            // 카테고리 로드
            await this.loadCategories();

            // 기본 UI 렌더링
            this.renderHeader();
            this.renderTableStructure();

            // 이벤트 바인딩
            this.event();

            // 스케줄 데이터 로드
            this.loadScheduleList();
        },

        loadCategories: async function() {
            try {
                let formData = API.createFormData({ categoryCode: "PLAN_ACTIVITY" });
                let res = await API.request(CONFIG.URL.LIST, formData);
                STATE.categoryActivityList = res.rows || [];
            } catch (e) {
                API.handleError();
            }
        },

        loadScheduleList: async function() {
            try {
                let formData = API.createFormData({ seasonType: STATE.seasonType });
                let res = await API.request(CONFIG.URL.SCHEDULE_LIST, formData);

                if (res.msgCode === '0') {
                    this.renderGrid(res.rows);
                }
            } catch (e) {
                API.handleError();
            }
        },

        renderHeader: function() {
            STATE.$container.empty().attr('class', 'tab-pane active week').append(`
                <div class="table_box_top">
                    <div class="table_box_top_info">
                        <div class="infoTitle"><img style="width:32px;" src="/image/calendar_green.svg" alt="주간 생활 스케줄"><h2>주간 생활 스케줄</h2></div>
                        <p>월~일 반복되는 학교·취침·자유시간을 설정하세요.</p>
                    </div>
                    <div class="table_box_top_whiteBox">
                        <div class="btn_area_left">
                            <button class="hakki_btn ${STATE.seasonType == 'S' ? 'active' : ''}" data-type="S"><span></span><p>학기 중</p></button>
                            <button class="banghak_btn ${STATE.seasonType == 'V' ? 'active' : ''}" data-type="V"><span></span><p>방학 중</p></button>
                        </div>
                        <div class="btn_area_right">
                            <button class="scheduleAdd_btn"><span></span><p>스케줄 입력하기</p></button>
                            <button class="reset_btn"><span></span><p>초기화</p></button>
                        </div>
                    </div>
                </div>
                ${this.getAddPopupHtml()}
            `);

            // 시간 옵션 생성
            this.fillTimeDropdowns();
        },

        getAddPopupHtml: function() {
            return `
                <div id="scheduleAddPopup">
                    <div class="scheduleAdd_popup_box">
                        <div class="header_title"><p>스케줄 입력</p><img src="/image/icon_close.svg" alt="닫기" class="close-btn"></div>
                        <p>활동 요일</p>
                        <div class="day_select">
                            ${CONFIG.DAYS.map((d, i) => `<input type="checkbox" id="d_${d}" data-value="${i+1}"><label for="d_${d}">${['월','화','수','목','금','토','일'][i]}</label>`).join('')}
                        </div>
                        <p>활동 시간</p>
                        <div class="time_box_area">
                            <div class="dropdown time_box start_time" data-value="0600">
                                <button class="dropdown-btn"><p>06:00</p><span>부터</span><img src="/image/dropDown.svg"></button>
                                <div class="dropdown-list" id="startTimeList"></div>
                            </div>
                            <div class="dropdown time_box end_time" data-value="0630">
                                <button class="dropdown-btn"><p>07:00</p><span>까지</span><img src="/image/dropDown.svg"></button>
                                <div class="dropdown-list" id="endTimeList"></div>
                            </div>
                        </div>
                        <p>활동 타입</p>
                        <div class="todo_select center">
                            ${STATE.categoryActivityList.map(v => TEMPLATES.categoryItem(v, 'radio', 'todo_add', 'center')).join('')}
                        </div>
                        <p>활동명</p>
                        <input class="activity_input" type="text" maxlength="8" placeholder="예 : 수학학원 등">
                        <span>*활동명 미 입력시 기본활동 이름이 들어갑니다. (최대 8글자)</span>
                        <button class="scheduleAdd_savebtn">스케줄 저장하기</button>
                    </div>
                </div>`;
        },

        renderTableStructure: function() {
            let categoriesHtml = STATE.categoryActivityList.map(v => TEMPLATES.categoryItem(v, 'total')).join('');
            let popupHtml = `
                <div id="selectionPopup" class="selection_popup">
                    <div class="schedule_select">
                        <div class="popup-header">
                            <ul id="popupCellCount"><li class="selected_schedule_text"></li></ul>
                            <img class="schedule_popup_x" src="/image/icon_close.svg" alt="닫기">
                        </div>
                        <p>활동 타입</p>
                        <div class="todo_select each">
                            ${STATE.categoryActivityList.map(v => TEMPLATES.categoryItem(v, 'radio', 'todo_cell', 'each')).join('')}
                        </div>
                        <p>활동명</p>
                        <input class="activity_input" type="text" maxlength="8" placeholder="예 : 수학학원">
                        <button class="schedule_popup_savebtn">스케줄 저장하기</button>
                        <button class="schedule_popup_reset"><img src="/image/icon_popup_close.svg">지우기</button>
                    </div>
                </div>`;

            STATE.$container.append(`
                <div class="table_box">
                    <div class="schedule_wrapper">
                        <table class="schedule_heatmap active">
                            <thead>
                                <tr>
                                    <th class="time-header"></th>
                                    ${['월','화','수','목','금','토','일'].map((d, i) => `<th class="day-header ${i===5?'sat':i===6?'sun':''}">${d}요일</th>`).join('')}
                                </tr>
                                <tr class="tr_null"></tr>
                            </thead>
                            <tbody class="schedule_body"></tbody>
                        </table>
                    </div>
                    <div class="schedule_info">
                        <div class="weekly_total"><h2>활동 주간 합계</h2><div class="todo_box_area">${categoriesHtml}</div></div>
                        <div class="input_info">
                            <h4><img src="/image/icon_bulb.svg">주간 스케줄 입력 방법</h4>
                            <p>마우스로 좌측 원하는 시간을<br>드래그 후 활동 타입을 클릭.<br><br>만약 활동명 입력을 원하면<br>이름(예:세븐학원)을 적으세요.</p>
                        </div>
                        <div class="input_quickly" style="${STATE.seasonType === 'V' ? 'display : none' : ''}">
                            <h4><img src="/image/planner_icon_school.svg">학교시간 자동 입력하기</h4>
                            <p>월요일 - 금요일   09:00 - 14:00</p>
                            <div><p>Click!</p></div>
                        </div>
                    </div>
                    ${popupHtml}
                </div>
            `);

            STATE.$scheduleBody = STATE.$container.find('.schedule_body');
            STATE.$popup = $('#selectionPopup');
        },

        renderGrid: function(rows) {
            STATE.$scheduleBody.empty();

            // 데이터 매핑 및 통계 계산
            let scheduleMap = {};
            let totals = {};

            rows.forEach(item => {
                scheduleMap[`${item.startTime}_${item.dayOfWeek}`] = item;

                // 통계 집계
                if (!totals[item.planActivityCode]) {
                    totals[item.planActivityCode] = { minutes: 0, remark: item.planActivityRemark };
                }
                totals[item.planActivityCode].minutes += 30;
            });

            this.updateTotals(totals);

            // 테이블 Row 생성
            let htmlBuffer = [];
            let startMin = CONFIG.START_HOUR * 60;
            let endMin = (CONFIG.END_HOUR * 60) + 30;
            let hourIdx = 0;

            for (let time = startMin; time <= endMin; time += CONFIG.INTERVAL) {
                let h = Math.floor(time / 60);
                let m = time % 60;

                let hh = String(h).padStart(2, '0');
                let mm = String(m).padStart(2, '0');

                htmlBuffer.push(TEMPLATES.scheduleRow(`${hh}:${mm}`, `${hh}${mm}`, hourIdx++, scheduleMap));
            }

            STATE.$scheduleBody.append(htmlBuffer.join(''));
        },

        updateTotals: function(totals) {
            $('.weekly_total .total_hour_data').text('');
            $('.weekly_total .total_minute_data').text('0분');

            Object.values(totals).forEach(data => {
                let h = Math.floor(data.minutes / 60);
                let m = data.minutes % 60;
                let $target = $(`.todo_box_area .${data.remark}`);
                if ($target.length) {
                    $target.find('.total_hour_data').text(h > 0 ? `${h}시간` : '');
                    $target.find('.total_minute_data').text(`${m}분`);
                }
            });
        },

        fillTimeDropdowns: function() {
            // 시간 옵션 생성 로직 간소화
            let createOpts = (startH, startM, endH, endM, isEnd) => {
                let html = '';
                let time = startH * 60 + startM;
                let limit = endH * 60 + endM;

                while(time <= limit) {
                    let h = Math.floor(time / 60);
                    let m = time % 60;
                    let hh = String(h).padStart(2, '0');
                    let mm = String(m).padStart(2, '0');

                    // value 값 계산 (종료시간일 경우 30분 전 시간으로 value 설정하는 기존 로직 유지)
                    let valTime = time;
                    if(isEnd) {
                        valTime -= 30;
                    }

                    let vH = Math.floor(valTime / 60);
                    let vM = valTime % 60;
                    let valStr = `${String(vH).padStart(2,'0')}${String(vM).padStart(2,'0')}`;

                    html += TEMPLATES.timeOption(valStr, `${hh}:${mm}`);
                    time += 30;
                }
                return html;
            };

            $('#startTimeList').html(createOpts(6, 0, 22, 30, false));
            $('#endTimeList').html(createOpts(6, 30, 23, 0, true));
        },

        event: function() {
            let self = this;

            STATE.$container.off('.schedule .todayPlan .doStudy .checkAndAction');

            // 마우스
            STATE.$container.on('mousedown.schedule', '.schedule_cell', function(e) {
                if (e.button !== 0) {
                    return;
                }
                e.preventDefault();
                self.handleDragStart($(this));
            });

            STATE.$container.on('mouseenter.schedule', '.schedule_cell', function() {
                self.handleDragOver($(this));
            });

            STATE.$container.on('mouseup.schedule', function() {
                self.handleDragEnd();
            });

            // 모바일&태블릿
            STATE.$container.on('touchstart.schedule', '.schedule_cell', function(e) {
                self.handleDragStart($(this));
            });

            STATE.$container.on('touchmove.schedule', function(e) {
                if (!STATE.isDragging) {
                    return;
                }
                e.preventDefault(); // 드래그 중 스크롤 방지

                let touch = e.originalEvent.touches[0];
                let target = document.elementFromPoint(touch.clientX, touch.clientY);
                let $cell = $(target).closest('.schedule_cell');

                if ($cell.length) {
                    self.handleDragOver($cell);
                }
            });

            STATE.$container.on('touchend.schedule', function() {
                self.handleDragEnd();
            });


            STATE.$container.on('mousedown.schedule', function(e) {
                if (!STATE.$popup.is(':visible')) {
                    return;
                }

                // 공통 모달 박스 노출 시 제외
                let $modalBox = $('#modalBox');
                if ($modalBox.length > 0 && ($modalBox.is(e.target) || $modalBox.has(e.target).length > 0)) {
                    return;
                }

                if ($(e.target).closest('#selectionPopup, .schedule_cell').length === 0) {
                    self.hidePopup();
                }
            });

            STATE.$container.on('click.schedule', '.input_quickly', function() {
                self.saveSchoolTime();
            });

            // 팝업 관련
            $('#selectionPopup .schedule_popup_x, #selectionPopup .schedule_popup_reset').off('click').on('click', function() {
                if ($(this).hasClass('schedule_popup_reset')) {
                    self.saveSchedule(true);
                } else {
                    self.hidePopup();
                }
            });

            $('#selectionPopup .schedule_popup_savebtn').off('click').on('click', function() {
                self.saveSchedule(false);
            });

            // 헤더 버튼
            $('.table_box_top_whiteBox').off('click', 'button').on('click', 'button', function(e) {
                let $btn = $(this);
                if ($btn.hasClass('hakki_btn') || $btn.hasClass('banghak_btn')) {
                    $(this).siblings().removeClass('active');
                    $(this).addClass('active');
                    STATE.seasonType = $(this).data('type');

                    // 학기중에만 학교시간 자동 등록 영역 노출
                    if (STATE.seasonType === 'V') {
                        $('.input_quickly').hide();
                    } else {
                        $('.input_quickly').show();
                    }

                    self.loadScheduleList();
                } else if ($btn.hasClass('scheduleAdd_btn')) {
                    $('#scheduleAddPopup').toggleClass('active');
                    self.resetAddPopup();
                } else if ($btn.hasClass('reset_btn')) {
                    self.resetAllSchedule();
                }
            });

            // 스케줄 입력 팝업
            $('#scheduleAddPopup').off('click').on('click', '.header_title, .close-btn', function() {
                $('#scheduleAddPopup').removeClass('active');
            });

            // 드롭다운 처리
            $('#scheduleAddPopup').off('click', '.dropdown').on('click', '.dropdown', function(e) {
                e.stopPropagation();
                $('.dropdown').not(this).removeClass('active');
                $(this).toggleClass('active');
            });

            $('#scheduleAddPopup').off('click', '.dropdown-item').on('click', '.dropdown-item', function(e) {
                e.stopPropagation();
                let $item = $(this);
                let $parent = $item.closest('.dropdown');
                $parent.find('.dropdown-btn p').text($item.text());
                $parent.attr('data-value', $item.data('value'));
                $parent.removeClass('active');
            });

            $('#scheduleAddPopup .scheduleAdd_savebtn').off('click').on('click', function() {
                self.saveBulkSchedule();
            });
        },

        handleDragStart: function($cell) {
            STATE.isDragging = true;
            $('body').addClass('dragging');
            $('.schedule_heatmap').addClass('dragging');

            // 시작점 설정
            STATE.dragStart = {
                hour: parseInt($cell.data('hour')),
                day: parseInt($cell.data('day'))
            };

            this.handleDragOver($cell);
        },

        handleDragOver: function($cell) {
            if (!STATE.isDragging) {
                return;
            }

            STATE.dragEnd = {
                hour: parseInt($cell.data('hour')),
                day: parseInt($cell.data('day'))
            };

            this.updateSelectionVisuals();
        },

        updateSelectionVisuals: function() {
            let minH = Math.min(STATE.dragStart.hour, STATE.dragEnd.hour);
            let maxH = Math.max(STATE.dragStart.hour, STATE.dragEnd.hour);
            let minD = Math.min(STATE.dragStart.day, STATE.dragEnd.day);
            let maxD = Math.max(STATE.dragStart.day, STATE.dragEnd.day);

            STATE.$scheduleBody.find('.selecting').removeClass('selecting');
            STATE.selectedCells = [];

            // 선택 영역
            for (let h = minH; h <= maxH; h++) {
                for (let d = minD; d <= maxD; d++) {
                    let $cell = STATE.$scheduleBody.find(`.schedule_cell[data-hour="${h}"][data-day="${d}"]`);
                    $cell.addClass('selecting');
                    STATE.selectedCells.push($cell);
                }
            }
        },

        handleDragEnd: function() {
            if (!STATE.isDragging) {
                return;
            }

            STATE.isDragging = false;
            $('body').removeClass('dragging');
            $('.schedule_heatmap').removeClass('dragging');

            if (STATE.selectedCells.length > 0) {
                this.showPopup();
            } else {
                STATE.$scheduleBody.find('.selecting').removeClass('selecting');
            }
        },

        showPopup: function() {
            let $lastCell = STATE.selectedCells[STATE.selectedCells.length - 1];
            let offset = $lastCell.offset();

            let popupW = STATE.$popup.outerWidth();
            let popupH = STATE.$popup.outerHeight();
            let winW = $(window).width();
            let winH = $(window).height();
            let scrollT = $(window).scrollTop();

            let left = offset.left - 190;
            let top = offset.top - 100;

            if (left + popupW > winW) {
                left = offset.left - popupW;
            }

            if (left < 0) {
                left = 10;
            }

            if (top < scrollT) {
                top = scrollT + 10;
            }

            if (top + popupH > scrollT + winH) {
                top = scrollT + winH - popupH - 10;
            }

            // 시간 및 요일 텍스트 계산
            let minH = Math.min(STATE.dragStart.hour, STATE.dragEnd.hour);
            let maxH = Math.max(STATE.dragStart.hour, STATE.dragEnd.hour);
            let minD = Math.min(STATE.dragStart.day, STATE.dragEnd.day);
            let maxD = Math.max(STATE.dragStart.day, STATE.dragEnd.day);

            let dayText = (minD === maxD) ? `${CONFIG.DAYS_KOR[minD - 1]}` : `${CONFIG.DAYS_KOR[minD - 1]} ~ ${CONFIG.DAYS_KOR[maxD - 1]}`;

            let formatTime = (v) => {
                let totalMin = (CONFIG.START_HOUR * 60) + (v * 30);
                let h = Math.floor(totalMin / 60);
                let m = totalMin % 60;
                return `${String(h).padStart(2,'0')}:${String(m).padStart(2,'0')}`;
            };

            let startTime = formatTime(minH);
            let endTime = formatTime(maxH + 1); // 종료 시간 30분 더해서 노출

            STATE.$popup.find('.selected_schedule_text').text(`(${dayText}) ${startTime} ~ ${endTime}`);

            STATE.$popup.css({ top, left }).show();
        },

        hidePopup: function() {
            STATE.$popup.removeClass('active').hide();
            STATE.$scheduleBody.find('.selecting').removeClass('selecting');
            STATE.selectedCells = [];

            // 입력 폼 초기화
            $('.selection_popup input[type=radio]').prop('checked', false);
            $('.selection_popup .activity_input').val('');
        },

        // 개별 스케줄 저장/삭제
        saveSchedule: async function(isDelete) {
            // 선택된 데이터 추출
            let timeList = [...new Set(STATE.selectedCells.map($c => $c.attr('data-time')))].join(',');
            let dayList = [...new Set(STATE.selectedCells.map($c => $c.attr('data-day')))].join(',');

            if (!timeList || !dayList) {
                return;
            }

            let formData = new FormData();
            formData.append('seasonType', STATE.seasonType);
            formData.append('selectedTime', timeList);
            formData.append('selectedDay', dayList);

            if (isDelete) {
                await this.submitData(CONFIG.URL.DELETE, formData);
            } else {
                let $radio = $('.selection_popup input[type=radio]:checked');
                if ($radio.length === 0) {
                    return modalEvent.warning('', '활동 타입을 선택해주세요.');
                }
                let actNameInput = $('.selection_popup .activity_input').val();
                let defaultName = $radio.next('label').find('p').text();

                formData.append('planActivityCode', $radio.val());
                formData.append('activityName', actNameInput.trim() || defaultName);

                await this.submitData(CONFIG.URL.UPDATE, formData);
            }

            this.hidePopup();
        },

        // 상단 스케줄 입력하기 저장
        saveBulkSchedule: async function() {
            let $popup = $('#scheduleAddPopup');
            let days = $popup.find('.day_select input:checked').map((_, el) => $(el).data('value')).get().join(',');
            let startTime = $popup.find('.start_time').attr('data-value');
            let endTime = $popup.find('.end_time').attr('data-value');
            let $radio = $popup.find('.todo_select input:checked');

            if (!days) {
                return modalEvent.warning('', '요일을 선택해주세요.');
            }

            if (parseInt(startTime) > parseInt(endTime)) {
                return modalEvent.warning('', '종료 시간은 시작 시간 이후여야 합니다.');
            }

            if ($radio.length === 0) {
                return modalEvent.warning('', '활동 타입을 선택해주세요.');
            }

            let formData = new FormData();
            formData.append('seasonType', STATE.seasonType);
            formData.append('planActivityCode', $radio.val());
            formData.append('activityName', $popup.find('.activity_input').val().trim() || $radio.next('label').find('p').text());
            formData.append('firstTime', startTime);
            formData.append('lastTime', endTime);
            formData.append('selectedDay', days);

            await this.submitData(CONFIG.URL.UPDATE_RANGE, formData);
            $popup.removeClass('active');
        },

        // 학교 시간 자동 입력
        saveSchoolTime: function() {
            if (STATE.categoryActivityList.length === 0) {
                return;
            }

            let schoolItem = STATE.categoryActivityList[0];

            let formData = new FormData();
            formData.append('seasonType', STATE.seasonType);
            formData.append('planActivityCode', schoolItem.categoryItemCode);
            formData.append('activityName', schoolItem.categoryItemName);
            formData.append('selectedTime', '0900,0930,1000,1030,1100,1130,1200,1230,1300,1330,1400');
            formData.append('selectedDay', '1,2,3,4,5');

            this.submitData(CONFIG.URL.UPDATE, formData);
        },

        resetAllSchedule: function() {
            modalEvent.info('', '정말 초기화 하시겠습니까?', async () => {
                let formData = new FormData();
                formData.append('seasonType', STATE.seasonType);
                formData.append('selectedTime', 'A');
                formData.append('selectedDay', 'A');
                await this.submitData(CONFIG.URL.DELETE, formData);
            });
        },

        resetAddPopup: function() {
            let $scheduleAddPopup = $('#scheduleAddPopup');
            $scheduleAddPopup.find('input[type=checkbox], input[type=radio]').prop('checked', false);
            $scheduleAddPopup.find('.activity_input').val('');
            $scheduleAddPopup.find('.start_time').attr('data-value', '0600').find('.dropdown-btn p').text('06:00');
            $scheduleAddPopup.find('.end_time').attr('data-value', '0630').find('.dropdown-btn p').text('07:00');
            $scheduleAddPopup.find('.dropdown').removeClass('active');
        },

        submitData: async function(url, formData) {
            try {
                let res = await API.request(url, formData);
                if (res.msgCode === '0') {
                    await this.loadScheduleList();
                } else {
                    modalEvent.danger("저장 오류", "저장에 실패했습니다.");
                }
            } catch (e) {
                API.handleError();
            }
        }
    };

    window.weeklyScheduleInit = function() {
        WeeklySchedule.init();
    };
});