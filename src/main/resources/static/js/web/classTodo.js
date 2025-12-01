$(function() {

    let classTodo = {

        v: {
            changeYn : 'Y',
        },

        f: {

            deleteTodoHTML : function(chatTodoId) { // 오늘할일 삭제 HTML

                $('#todoTr_'+chatTodoId).remove();

            },

            insertTodoIntro : function() {

                let currentTime = Date.now();

                let listHTML = '';
                listHTML += '<tr id="todoTr_'+currentTime+'" name="todoTr">';
                listHTML += '   <td></td>';
                listHTML += '   <td><input type="text" id="todoTitle_'+currentTime+'" placeholder="학습과목"/></td>';
                listHTML += '   <td><input type="text" id="todoContent_'+currentTime+'" placeholder="학습내용"/></td>';
                listHTML += '   <td>';
                listHTML += '       <div class="button_box">';
                listHTML += '           <button class="delete_btn" id="todoDeleteHtmlBtn" data-id="'+currentTime+'">삭제</button>';
                listHTML += '           <button class="modify_btn" id="todoInsertBtn">저장</button>';
                listHTML += '       </div>';
                listHTML += '   </td>';
                listHTML += '   <td>';
                listHTML += '       <div class="check_box">';
                listHTML += '           <input type="checkbox" id="checkYn_'+currentTime+'"/>';
                listHTML += '           <label for="checkYn_'+currentTime+'"></label>';
                listHTML += '       </div>';
                listHTML += '   </td>';
                listHTML += '</tr>';

                $('#todoList').append(listHTML);
                
                classTodo.event();

            },

            selectNextPrevDate : function(param) { // 다음날, 전날 구하기

                let nowDate = $('#todoDate').val();
                let tempDate = new Date(nowDate);
                tempDate.setDate(tempDate.getDate() + parseInt(param));

                let year = tempDate.getFullYear();
                let month = tempDate.getMonth()+1;
                let day = tempDate.getDate();

                let date = fn_formatToDate(year, 4)+'-'+fn_formatToDate(month, 2)+'-'+fn_formatToDate(day, 2);

                $('#todoDate').val(date);

                classTodo.c.selectListTodo();

            },

        },

        c: {

            selectListTodo : function() { // 오늘할일 리스트 조회

                let todoDate = $('#todoDate').val();

                let formData = new FormData();
                formData.append('todoDate', todoDate);

                $.ajax({
                    url: encodeURI('/webtodo/selectListTodo.do'),
                    data: formData,
                    dataType: 'json',
                    processData: false,
                    contentType: false,
                    type: 'POST',
                    async: true,
                    success: function(data) {
                        if (data.msgCode=='0') {
                            let listHTML = '';
                            if (data.rows.length>0) {
                                for (let i=0; i<data.rows.length; i++) {
                                    // 완료시 disabled 하지 않음
                                    if ('Y' == data.rows[i].checkYn) {
                                        listHTML += '<tr class="check_situation">';
                                    } else if ('N' == data.rows[i].checkYn) {
                                        listHTML += '<tr class="">';
                                    }
                                    listHTML += '    <td>'+data.rows[i].rowNum+'</td>';
                                    listHTML += '    <td>';
                                    listHTML += '        <input type="text" id="todoTitle_'+data.rows[i].chatTodoId+'" value="'+data.rows[i].title+'"/>';
                                    listHTML += '    </td>';
                                    listHTML += '    <td>';
                                    listHTML += '        <input type="text" id="todoContent_'+data.rows[i].chatTodoId+'" value="'+data.rows[i].content+'"/>';
                                    listHTML += '    </td>';
                                    listHTML += '    <td>';
                                    listHTML += '        <div class="button_box">';
                                    listHTML += '            <button class="delete_btn" id="todoDeleteBtn" data-id="'+data.rows[i].chatTodoId+'">삭제</button>';
                                    listHTML += '            <button class="modify_btn" id="todoUpdateBtn" data-id="'+data.rows[i].chatTodoId+'">수정</button>';
                                    listHTML += '        </div>';
                                    listHTML += '    </td>';
                                    listHTML += '    <td>';
                                    listHTML += '        <div class="check_box">';
                                    if ('Y' == data.rows[i].checkYn) {
                                        listHTML += '            <input type="checkbox" name="todoCheckYn" id="checkYn_'+data.rows[i].chatTodoId+'" data-id="'+data.rows[i].chatTodoId+'" checked/>';
                                    } else if ('N' == data.rows[i].checkYn) {
                                        listHTML += '            <input type="checkbox" name="todoCheckYn" id="checkYn_'+data.rows[i].chatTodoId+'" data-id="'+data.rows[i].chatTodoId+'"/>';
                                    }
                                    listHTML += '            <label for="checkYn_'+data.rows[i].chatTodoId+'"></label>';
                                    listHTML += '        </div>';
                                    listHTML += '    </td>';
                                    listHTML += '</tr>';
                                }

                                $('#todoList').empty().html(listHTML).trigger('create');
                                
                                classTodo.event();

                            } else{
                                $('#todoList').empty();
                            }

                        } else if (data.msgCode=='-2') {
                            modalEvent.danger('로그인 오류', data.msgDesc, function() {
                                fn_leftFormAction(data.returnUrl);
                            });
                        } else{
                            modalEvent.danger('조회 오류', data.msgDesc);
                        }

                    },
                    error : function(xhr, status, error) {
                        modalEvent.danger('조회 오류', '정상적으로 수행되지 않았습니다. 인터넷에 연결되어 있는지 확인해 보시기 바랍니다.');
                    },
                    beforeSend:function(xhr) {
                        xhr.setRequestHeader('token', sessionStorage.getItem('token'));
                        // 로딩열기
                        $('.loading-image-layer').show();
                    },
                    complete:function() {
                        // 로딩닫기
                        $('.loading-image-layer').hide();
                    }
                });

            },

            insertTodoAll : function() { // 오늘할일 등록 (일괄)

                // 종료 체크
                classTodo.c.selectClassUserRelationEndYnCheck();

                let todoDate = $('#todoDate').val();

                let todoArr = [];

                if (true != fn_emptyCheck(todoDate)) {
                    modalEvent.warning('', '일자 정보가 없습니다.');

                    return;
                }

                let todoTr = $('[name=todoTr]');
                if (0<todoTr.length) {
                    for (let i=0; i<todoTr.length; i++) {
                        let currentTime = todoTr.eq(i).attr('id').split('_')[1];

                        let title    = $('#todoTitle_'+currentTime).val();
                        let content  = $('#todoContent_'+currentTime).val();

                        let todoObj = {};

                        if (true != fn_emptyCheck(title)
                            || true != fn_emptyCheck(content)) {
                            modalEvent.warning('', '학습과목 및 학습내용 모두 입력해주세요.');

                            return;
                        } else{
                            todoObj.title = title;
                            todoObj.content = content;
                        }

                        todoArr.push(todoObj);
                    }
                } else{
                    modalEvent.warning('', '할 일 정보가 없습니다.');

                    return;
                }

                //object 선언 후 데이터 등록
                let itemData = new Object();
                itemData.itemArr = todoArr;

                //json 변경
                let todoArrData = JSON.stringify(itemData);

                let formData = new FormData();
                formData.append('todoDate', todoDate);
                formData.append('todoArrData', todoArrData);

                $.ajax({
                    url: encodeURI('/webtodo/insertTodoAll.do'),
                    data: formData,
                    dataType: 'json',
                    processData: false,
                    contentType: false,
                    type: 'POST',
                    async: true,
                    success: function(data) {
                        if (data.msgCode=='0') {
                            modalEvent.success('', data.msgDesc, function() {
                                classTodo.c.selectListTodo();
                            });

                        } else{
                            modalEvent.danger('등록 오류', data.msgDesc);
                        }
                    },
                    error : function(xhr, status, error) {
                        modalEvent.danger('등록 오류', '등록 중 오류가 발생하였습니다. 잠시후 다시시도하십시오.');
                    },
                    beforeSend:function(xhr) {
                        xhr.setRequestHeader('token', sessionStorage.getItem('token'));
                        // 로딩열기
                        $('.loading-image-layer').show();
                    },
                    complete:function() {
                        // 로딩닫기
                        $('.loading-image-layer').hide();
                    }
                });

            },

            updateTodo : function(chatTodoId) { // 오늘할일 수정

                // 종료 체크
                classTodo.c.selectClassUserRelationEndYnCheck();

                let todoDate = $('#todoDate').val();
                let title    = $('#todoTitle_'+chatTodoId).val();
                let content  = $('#todoContent_'+chatTodoId).val();

                if (true != fn_emptyCheck(todoDate)) {
                    modalEvent.warning('', '일자 정보가 없습니다.');

                    return;
                }

                if (true != fn_emptyCheck(title)) {
                    modalEvent.warning('', '학습과목 정보가 없습니다.');

                    return;
                }

                if (true != fn_emptyCheck(content)) {
                    modalEvent.warning('', '학습내용 정보가 없습니다.');

                    return;
                }

                let formData = new FormData();
                formData.append('chatTodoId', chatTodoId);
                formData.append('todoDate', todoDate);
                formData.append('title', title);
                formData.append('content', content);

                $.ajax({
                    url: encodeURI('/webtodo/updateTodo.do'),
                    data: formData,
                    dataType: 'json',
                    processData: false,
                    contentType: false,
                    type: 'POST',
                    async: true,
                    success: function(data) {
                        if (data.msgCode=='0') {
                            modalEvent.success('', data.msgDesc, function() {
                                classTodo.c.selectListTodo();
                            });

                        } else{
                            modalEvent.danger('등록 오류', data.msgDesc);
                        }
                    },
                    error : function(xhr, status, error) {
                        modalEvent.danger('등록 오류', '등록 중 오류가 발생하였습니다. 잠시후 다시시도하십시오.');
                    },
                    beforeSend:function(xhr) {
                        xhr.setRequestHeader('token', sessionStorage.getItem('token'));
                        // 로딩열기
                        $('.loading-image-layer').show();
                    },
                    complete:function() {
                        // 로딩닫기
                        $('.loading-image-layer').hide();
                    }
                });

            },

            updateTodoCheck : function(chatTodoId) { // 오늘할일 수정 (완료체크)

                // 종료 체크
                classTodo.c.selectClassUserRelationEndYnCheck();

                let todoDate = $('#todoDate').val();
                let checkYn  = $('#checkYn_'+chatTodoId).is(':checked') ? 'Y' : 'N';

                let formData = new FormData();
                formData.append('chatTodoId', chatTodoId);
                formData.append('todoDate', todoDate);
                formData.append('checkYn', checkYn);

                $.ajax({
                    url: encodeURI('/webtodo/updateTodoCheck.do'),
                    data: formData,
                    dataType: 'json',
                    processData: false,
                    contentType: false,
                    type: 'POST',
                    async: true,
                    success: function(data) {
                        if (data.msgCode=='0') {
                            classTodo.c.selectListTodo();
                        } else{
                            modalEvent.danger('등록 오류', data.msgDesc);
                        }
                    },
                    error : function(xhr, status, error) {
                        modalEvent.danger('등록 오류', '등록 중 오류가 발생하였습니다. 잠시후 다시시도하십시오.');
                    },
                    beforeSend:function(xhr) {
                        xhr.setRequestHeader('token', sessionStorage.getItem('token'));
                        // 로딩열기
                        $('.loading-image-layer').show();
                    },
                    complete:function() {
                        // 로딩닫기
                        $('.loading-image-layer').hide();
                    }
                });

            },

            deleteTodo : function(chatTodoId) { // 오늘할일 삭제

                // 종료 체크
                classTodo.c.selectClassUserRelationEndYnCheck();

                modalEvent.info('', '학습스케줄을 삭제하시겠습니까?', function() {

                    let formData = new FormData();
                    formData.append('chatTodoId', chatTodoId);

                    $.ajax({
                        url: encodeURI('/webtodo/deleteTodo.do'),
                        data: formData,
                        dataType: 'json',
                        processData: false,
                        contentType: false,
                        type: 'POST',
                        async: true,
                        success: function(data) {
                            if (data.msgCode=='0') {
                                modalEvent.success('', data.msgDesc, function() {
                                    classTodo.c.selectListTodo();
                                });

                            } else{
                                modalEvent.danger('등록 오류', data.msgDesc);
                            }
                        },
                        error : function(xhr, status, error) {
                            modalEvent.danger('등록 오류', '등록 중 오류가 발생하였습니다. 잠시후 다시시도하십시오.');
                        },
                        beforeSend:function(xhr) {
                            xhr.setRequestHeader('token', sessionStorage.getItem('token'));
                            // 로딩열기
                            $('.loading-image-layer').show();
                        },
                        complete:function() {
                            // 로딩닫기
                            $('.loading-image-layer').hide();
                        }
                    });
                });

            },

            selectClassUserRelationEndYnCheck : function() { // 종료 확인

                $.ajax({
                    url: '/webclassuserrelation/selectClassUserRelationEndYnCheck.do',
                    type: 'post',
                    dataType: 'json',
                    success:function(data) {
                        if ('Y' == data.endYn) {
                            fn_logout();
                        }
                    },
                    error : function(xhr, status, error) {
                        modalEvent.danger('조회 오류', '정상적으로 수행되지 않았습니다. 인터넷에 연결되어 있는지 확인해 보시기 바랍니다.');
                    },
                    beforeSend:function(xhr) {
                        xhr.setRequestHeader('token', sessionStorage.getItem('token'));
                    }
                });

            },

        },

        init: function() {

            $('#todoDate').val(fn_getToDate());

            classTodo.dateTimepickerInit();

            classTodo.c.selectListTodo();

            classTodo.event();

        },

        event: function() {

            // 달력 이전 버튼 클릭 이벤트
            $('.calendar_box .prev_btn').off('click').on('click', function(e) {
                classTodo.f.selectNextPrevDate(-1);
            });

            // 달력 다음 버튼 클릭 이벤트
            $('.calendar_box .next_btn').off('click').on('click', function(e) {
                classTodo.f.selectNextPrevDate(1);
            });
            
            // 할 일 추가 버튼 이벤트
            $('button#todoAddBtn').off('click').on('click', function(e) {
                classTodo.f.insertTodoIntro();
            });
            
            // 일괄 저장 버튼 이벤트
            $('button#totoSaveAllBtn').off('click').on('click', function(e) {
                classTodo.c.insertTodoAll();
            });
            
            // 할 일 삭제 HTML 버튼 이벤트
            $('button#todoDeleteHtmlBtn').off('click').on('click', function(e) {
                let id = $(e.currentTarget).data('id');
                classTodo.f.deleteTodoHTML(id);
            });
            
            // 할 일 저장 버튼 이벤트
            $('button#todoInsertBtn').off('click').on('click', function(e) {
                classTodo.c.insertTodoAll();
            });

            // 할 일 삭제 버튼 이벤트
            $('button#todoDeleteBtn').off('click').on('click', function(e) {
                let id = $(e.currentTarget).data('id');
                classTodo.c.deleteTodo(id);
            });
            
            // 할 일 삭제 버튼 이벤트
            $('button#todoUpdateBtn').off('click').on('click', function(e) {
                let id = $(e.currentTarget).data('id');
                classTodo.c.updateTodo(id);
            });
            
            // 할 일 체크박스
            $('.check_box input[name=todoCheckYn]').off('change').on('change', function(e) {
                let id = $(e.currentTarget).data('id');
                classTodo.c.updateTodoCheck(id);
            });

            $('input[type="checkbox"]').on('change', function(){
                if($(this).is(':checked')){
                    $(this).closest('tr').addClass('check_situation');
                }else{
                    $(this).closest('tr').removeClass('check_situation');
                }
            });
            
        },
        
        dateTimepickerInit: function() {
            
            $('#todoDate').datetimepicker({
                allowInputToggle: true,
                format: 'YYYY-MM-DD',
            }).on('dp.change', function(e) {
                // 날짜가 변경될 때 실행
                if ('Y' == classTodo.v.changeYn) {
                    classTodo.c.selectListTodo();
                }
                classTodo.v.changeYn = 'Y';
            });
            
        },

    }

    window.classTodoInit = function() {
        classTodo.init();
    };

});