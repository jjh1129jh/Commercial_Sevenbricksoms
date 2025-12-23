$(function() {
    const CONFIG = {
        URL: {
            INSERT: '/webfreetrial/insertFreeTrial.do',
            CATEGORY_OPT: '/webcategoryitem/selectListCategoryItemOption.do',
            ID_CHECK: '/webuser/selectLoginIdCheck.do',
            PHONE_AUTH: '/webphoneauth/insertPhoneAuth.do',
            PHONE_AUTH_CHECK: '/webphoneauth/selectPhoneAuthCheck.do',
        }
    };

    const STATE = {
        categoryGradeList: [],
        categorySurveyList1: [],
        categorySurveyList2: [],
        categorySurveyList3: [],
        timerInterval: null,
        isTimerExpired: false,
        isEmailVerified: false,
        isPhoneVerified: false,

        $header: $('.signup_container .header'),
        $form: $('.signup_container .form_wrap'),
        regex: {
            password: /^(?=.*[a-zA-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]{8,20}$/,
            email: /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/,
            date: /^\d{4}-(0[1-9]|1[012])-(0[1-9]|[12][0-9]|3[01])$/,
            phone: /^(01[016789]|02|0[3-6][0-9]|070)-?([0-9]{3,4})-?([0-9]{4})$/,
        }
    };

    const VALIDATOR = {
        // 이메일 형식 검사
        email: ($el) => {
            const val = $el.val();
            if (!val) {
                return { isValid: false, msg: '이메일을 입력해주세요.' };
            }
            if (!STATE.regex.email.test(val)) {
                return { isValid: false, msg: '올바른 이메일 형식이 아닙니다.' };
            }
            return { isValid: true, msg: '' };
        },
        // 비밀번호 형식 검사
        password: ($el) => {
            const val = $el.val();
            if (!val) {
                return { isValid: false, msg: '비밀번호를 입력해주세요.' };
            }
            if (!STATE.regex.password.test(val)) {
                return { isValid: false, msg: '영문, 숫자, 특수문자 조합 8~20자로 입력해주세요.' };
            }
            return { isValid: true, msg: '' };
        },
        // 비밀번호 확인 일치 검사
        passwordConfirm: ($el, $target) => {
            const val = $el.val();
            if (!val) {
                return { isValid: false, msg: '비밀번호 확인을 입력해주세요.' };
            }
            if (val !== $target.val()) {
                return { isValid: false, msg: '비밀번호가 일치하지 않습니다.' };
            }
            return { isValid: true, msg: '' };
        },
        // 이름 검사 (학생, 학부모 공용)
        name: ($el, title) => {
            const val = $el.val().trim();
            if (!val) {
                return { isValid: false, msg: `${title}을(를) 입력해주세요.` };
            }
            if (val.length < 2) {
                return { isValid: false, msg: '이름은 최소 2자 이상 입력해주세요.' };
            }
            return { isValid: true, msg: '' };
        },
        // 생년월일 형식 검사
        birth: ($el) => {
            const val = $el.val();
            if (!val) {
                return { isValid: false, msg: '생년월일을 입력해주세요.' };
            }
            if (val.length < 10 || !STATE.regex.date.test(val)) {
                return { isValid: false, msg: '올바른 날짜 형식이 아닙니다.' };
            }
            return { isValid: true, msg: '' };
        },
        // 연락처 형식 검사
        phone: ($el) => {
            const val = $el.val();
            if (!val) {
                return { isValid: false, msg: '연락처를 입력해주세요.' };
            }
            if (!STATE.regex.phone.test(val)) {
                return { isValid: false, msg: '올바른 연락처 형식이 아닙니다.' };
            }
            return { isValid: true, msg: '' };
        },
        // 셀렉트박스 검사 (학년 등)
        select: ($el, title) => {
            const val = $el.val();
            if (!val) {
                return { isValid: false, msg: `${title}을(를) 선택해주세요.` };
            }
            return { isValid: true, msg: '' };
        },
        // 라디오 버튼 선택 검사 (상담 시간 등)
        radio: (name, title) => {
            const isChecked = $(`input[name="${name}"]:checked`).length > 0;
            return {
                isValid: isChecked,
                msg: isChecked ? '' : `${title}을(를) 선택해주세요.`
            };
        },
        // 체크박스 최소 선택 검사 (고민 사항 등)
        checkbox: (selector, title) => {
            const isChecked = $(`${selector}:checked`).length > 0;
            return {
                isValid: isChecked,
                msg: isChecked ? '' : `${title}을(를) 하나 이상 선택해주세요.`
            };
        },
    };

    const UI = {
        showError: ($input, message) => {
            const $error = $input.closest('.form_group').find('.error_message');
            if (message) {
                $error.text(message).show();
            } else {
                $error.text('').hide();
            }
        }
    };

    const FORMATTER = {
        onlyNumber: (val) => val.replace(/\D/g, ''),
        birth: (val) => {
            val = val.replace(/\D/g, '');
            if (val.length < 5) return val;
            if (val.length < 7) return `${val.substring(0, 4)}-${val.substring(4)}`;
            return `${val.substring(0, 4)}-${val.substring(4, 6)}-${val.substring(6, 8)}`;
        },
        phone: (val) => {
            val = val.replace(/\D/g, '');
            if (val.startsWith('02')) {
                if (val.length < 3) return val;
                if (val.length < 6) return `${val.substring(0, 2)}-${val.substring(2)}`;
                if (val.length < 10) return `${val.substring(0, 2)}-${val.substring(2, 5)}-${val.substring(5)}`;
                return `${val.substring(0, 2)}-${val.substring(2, 6)}-${val.substring(6, 10)}`;
            }
            if (val.length < 4) return val;
            if (val.length < 7) return `${val.substring(0, 3)}-${val.substring(3)}`;
            if (val.length < 11) return `${val.substring(0, 3)}-${val.substring(3, 6)}-${val.substring(6)}`;
            return `${val.substring(0, 3)}-${val.substring(3, 7)}-${val.substring(7, 11)}`;
        }
    };

    const API = {
        request: (url, data) => $.ajax({
            url: encodeURI(url),
            data: data,
            dataType: 'json',
            processData: false,
            contentType: false,
            type: 'POST',
            beforeSend: (xhr) => {
                xhr.setRequestHeader("token", sessionStorage.getItem("token"));
                $('.loading-image-layer').show();
            }
        }).always(() => $('.loading-image-layer').hide()),

        toFormData: (obj) => {
            let formData = new FormData();
            for (let key in obj) formData.append(key, obj[key]);
            return formData;
        }
    };

    const TEMPLATES = {
        header: () => `
            <button type="button" class="back_btn">
                <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
                    <path d="M15 18L9 12L15 6" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                </svg>
            </button>
            <h1 class="title">무료체험 신청</h1>`,

        account: () => `
            <section class="section">
                <h2 class="block_title">계정 생성</h2>
                <div class="form_group">
                    <label for="loginId">이메일 <span class="required">*</span></label>
                    <div class="input_with_button">
                        <input type="email" id="loginId" data-title="이메일" placeholder="example@email.com" autocomplete="email">
                        <button type="button" class="check_btn" id="emailCheckBtn">중복확인</button>
                    </div>
                    <p class="error_message"></p>
                </div>
                <div class="form_group">
                    <label for="password">비밀번호 <span class="required">*</span></label>
                    <input type="password" id="password" data-title="비밀번호" placeholder="영문, 숫자, 특수문자 조합 8-20자" autocomplete="new-password">
                    <p class="error_message"></p>
                </div>
                <div class="form_group">
                    <label for="passwordConfirm">비밀번호 확인 <span class="required">*</span></label>
                    <input type="password" id="passwordConfirm" data-title="비밀번호" placeholder="비밀번호를 다시 입력해주세요." autocomplete="new-password">
                    <p class="error_message"></p>
                </div>
            </section>`,

        student: () => `
            <section class="section">
                <h2 class="block_title">학생 정보</h2>
                <div class="form_group">
                    <label for="userName">학생 이름 <span class="required">*</span></label>
                    <input type="text" id="userName" data-title="이름" placeholder="이름을 입력해주세요." autocomplete="name">
                    <p class="error_message"></p>
                </div>
                <div class="form_group">
                    <label for="birth">생년월일 <span class="required">*</span></label>
                    <input type="text" id="birth" data-title="생년월일" placeholder="생년월일 8자리를 입력해주세요." inputmode="numeric" autocomplete="bday">
                    <p class="error_message"></p>
                </div>
                <div class="form_group">
                    <label for="grade">학년 <span class="required">*</span></label>
                    <div class="select_wrapper">
                        <select id="grade" data-title="학년">
                            <option value="">학년을 선택해주세요</option>
                            ${STATE.categoryGradeList.map(v => TEMPLATES.categoryItem(v, 'option')).join('')}
                        </select>
                    </div>
                    <p class="error_message"></p>
                </div>
            </section>`,

        parent: () => `
            <section class="section">
                <h2 class="block_title">학부모 정보</h2>
                <div class="form_group">
                    <label for="parentName">학부모 성함 <span class="required">*</span></label>
                    <input type="text" id="parentName" data-title="학부모 성함" placeholder="학부모 성함을 입력해주세요" autocomplete="name">
                    <p class="error_message"></p>
                </div>
                <div class="form_group">
                    <label for="parentPhoneNumber">학부모 연락처 <span class="required">*</span></label>
                    <div class="input_with_button">
                        <input type="tel" id="parentPhoneNumber" data-title="학부모 연락처" placeholder="01012345678" inputmode="numeric" autocomplete="tel">
                        <button type="button" class="check_btn" id="sendAuthNumBtn" disabled>인증번호 받기</button>
                    </div>
                    <p class="error_message"></p>
                </div>
                <div class="form_group auth_group" id="authNumberGroup" style="display:none;">
                    <label for="authNumber">인증번호</label>
                    <div class="input_with_button">
                        <input type="text" id="authNumber" data-title="인증번호" placeholder="인증번호를 입력하세요" inputmode="numeric" maxlength="4">
                        <button type="button" class="check_btn" id="authNumberConfirmBtn">확인</button>
                    </div>
                    <div class="auth_info">
                        <p class="error_message"></p>
                        <p class="timer_text" id="timer"></p>
                    </div>
                </div>
            </section>`,

        survey: () => `
            <section class="section" style="background: linear-gradient(135deg, #FFF9F0 0%, #FFE8D6 100%);">
                <h2 class="block_title">📞 무료 상담 신청</h2>
                <p class="subtitle">5일 무료 체험 시작 전 전문 코치와 상담을 진행합니다</p>
                <div class="form_group">
                    <label>희망 상담 시간 <span class="required">*</span></label>
                    <div class="radio_group" data-title="상담 시간">
                        ${[10, 11, 14, 15, 16, 19].map((t, i) => `
                            <div class="radio_option">
                                <input type="radio" name="consultTime" id="time${i+1}" value="${t}">
                                <label for="time${i+1}" class="radio_label">${t < 12 ? '오전' : (t === 19 ? '저녁' : '오후')} ${t > 12 ? t - 12 : t}시</label>
                            </div>`).join('')}
                    </div>
                    <p class="error_message"></p>
                </div>
                <div class="form_group">
                    <label for="knowPath">쌤하고를 어떻게 알게 되셨나요? <span class="required">*</span></label>
                    <div class="select_wrapper">
                        <select id="knowPath" data-title="상담 질문 답변">
                            <option value="">선택해주세요</option>
                            <optgroup label="인스타그램">${STATE.categorySurveyList1.map(v => TEMPLATES.categoryItem(v, 'optgroup', 'instagram')).join('')}</optgroup>
                            <optgroup label="블로그">${STATE.categorySurveyList1.map(v => TEMPLATES.categoryItem(v, 'optgroup', 'blog')).join('')}</optgroup>
                            <optgroup label="기타">${STATE.categorySurveyList1.map(v => TEMPLATES.categoryItem(v, 'optgroup', 'etc')).join('')}</optgroup>
                        </select>
                    </div>
                    <p class="error_message"></p>
                </div>
                <div class="form_group">
                    <label>현재 가장 큰 고민은 무엇인가요? <span class="required">*</span> (중복 선택 가능)</label>
                    <div class="checkbox_group" data-title="상담 질문 답변">
                        ${STATE.categorySurveyList2.map((v, i) => TEMPLATES.categoryItem(v, 'checkbox', 'concern', i)).join('')}
                    </div>
                    <p class="error_message"></p>
                </div>
                <div class="form_group">
                    <label>쌤하고에 가장 기대하는 것은? <span class="required">*</span> (중복 선택 가능)</label>
                    <div class="checkbox_group" data-title="상담 질문 답변">
                        ${STATE.categorySurveyList3.map((v, i) => TEMPLATES.categoryItem(v, 'checkbox', 'expectation', i)).join('')}
                    </div>
                    <p class="error_message"></p>
                </div>
                <div class="form_group">
                    <label for="additionalMessage">상담 시 꼭 말씀하고 싶은 내용이 있나요? (선택)</label>
                    <textarea id="additionalMessage" placeholder="예: 우리 아이는 수학은 잘하는데 국어를 어려워해요. 집중력도 10분을 넘기기 힘들어요."></textarea>
                </div>
            </section>`,

        terms: () => `
            <section class="terms_section">
                <h2 class="block_title">약관 동의</h2>
                <div class="terms_all">
                    <div class="checkbox_item">
                        <input type="checkbox" name="termsAll" id="agreeAll">
                        <label for="agreeAll" class="checkbox_label">전체 동의</label>
                    </div>
                </div>
                <div class="terms_list">
                    ${[
                        { id: 'termsOfService', title: '이용약관 동의', index: 1 },
                        { id: 'privacyPolicy', title: '개인정보 수집 및 이용 동의', index: 2 },
                        { id: 'kakaoMarketing', title: '카카오톡 알림톡 수신 동의', index: 3 }
                    ].map(item => `
                                    <div class="terms_item" data-required="true">
                                        <input type="checkbox" name="terms${item.index}" id="${item.id}" data-title="${item.title}">
                                        <div class="terms_content">
                                            <label for="${item.id}"><span class="terms_badge badge_required">필수</span> ${item.title}</label>
                                            <a href="javascript:void(0);" class="terms_link" data-index="${item.index}">보기
                                                <svg fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7"/></svg>
                                            </a>
                                        </div>
                                    </div>`).join('')}
                </div>
                <p class="error_message" id="termsEssential"></p>
            </section>`,

        buttons: () => `
            <div class="button_group">
              <button type="button" class="btn btn_cancel">취소</button>
              <button type="button" class="btn btn_submit">무료체험 신청하기</button>
            </div>`,

        categoryItem: (item, type, remark, index) => {
            if (type === 'option') {
                return `<option value="${item.categoryItemCode}">${item.categoryItemName}</option>`;
            }
            if (type === 'optgroup') {
                return remark === item.categoryItemRemark ? `<option value="${item.categoryItemCode}">${item.categoryItemName}</option>` : '';
            }
            return `<div class="checkbox_option"><input type="checkbox" name="${remark}" id="${remark}${index}" value="${item.categoryItemCode}"><label for="${remark}${index}">${item.categoryItemName}</label></div>`;
        }
    };

    const FreeTrial = {
        init: async function() {
            try {
                const codes = ["GRADE", "SRV_KNOW_PATH", "SRV_MAIN_CONCERN", "SRV_EXPECT_POINT"];
                const responses = await Promise.all(codes.map(code => API.request(CONFIG.URL.CATEGORY_OPT, API.toFormData({ categoryCode: code }))));

                STATE.categoryGradeList = responses[0].rows || [];
                STATE.categorySurveyList1 = responses[1].rows || [];
                STATE.categorySurveyList2 = responses[2].rows || [];
                STATE.categorySurveyList3 = responses[3].rows || [];

                this.render();
                this.bindEvents();
            } catch (e) { console.error("Init Error:", e); }
        },

        render: function() {
            STATE.$header.empty().append(TEMPLATES.header());
            STATE.$form.empty().append(`
                ${TEMPLATES.account()}
                ${TEMPLATES.student()}
                ${TEMPLATES.parent()}
                ${TEMPLATES.survey()}
                ${TEMPLATES.terms()}
                ${TEMPLATES.buttons()}
            `);
        },

        termsStateUpdate: function() {
            const allChecked = $('.terms_list input[type=checkbox]:checked').length >= 3;
            $('#agreeAll').prop('checked', allChecked);
        },

        idCheck: async function() {
            let $input = $('#loginId');
            let email = $('#loginId').val();
            let res = await API.request(CONFIG.URL.ID_CHECK, API.toFormData({ loginId: email }));

            if (res.msgCode === '0') {
                modalEvent.success('', '사용 가능한 아이디입니다.');
                UI.showError($input, '');
                STATE.isEmailVerified = true;
            } else {
                UI.showError($input, '이미 사용 중인 아이디입니다.');
            }
        },

        insertPhoneAuth: async function() {
            let phoneNumber = $('#parentPhoneNumber').val().replace(/-/g, '');
            let res = await API.request(CONFIG.URL.PHONE_AUTH, API.toFormData({
                phoneNumber : phoneNumber,
                authType : 'JN'
            }));

            if (res.msgCode === '0') {
                $('#sendAuthNumBtn').text('재발송').prop('disabled', true);
                $('#authNumberGroup').show();
                setTimeout(() => $('#sendAuthNumBtn').prop('disabled', false), 3000);
                this.authTimer();
            } else if (res.msgCode === '-1') {
                modalEvent.danger('', res.msgDesc);
            }
        },

        phoneAuthCheck: async function() {
            if (STATE.isTimerExpired) {
                modalEvent.danger('', '인증 시간이 초과되었습니다.\n인증번호를 재발송해 주세요.');
                return;
            }

            let phoneNumber = $('#parentPhoneNumber').val().replace(/-/g, '');
            let authNumber = $("#authNumber").val();
            let res = await API.request(CONFIG.URL.PHONE_AUTH_CHECK, API.toFormData({
                phoneNumber : phoneNumber,
                authNumber : authNumber
            }));

            if (res.msgCode === '0') {
                modalEvent.success('', '인증되었습니다.');
                STATE.isPhoneVerified = true;

                // 인증 완료 후 수정 불가 처리
                $('#parentPhoneNumber').prop('readonly', true);
                $('#sendAuthNumBtn').prop('disabled', true);
                $('#authNumber').prop('disabled', true);
                $('#authNumberConfirmBtn').prop('disabled', true);

                // 타이머 정지
                if (STATE.timerInterval) {
                    clearInterval(STATE.timerInterval);
                }
                $('#timer').html('');
            } else {
                UI.showError($('#authNumber'), '인증번호가 일치하지 않습니다.');
            }
        },

        authTimer: function() {
            let count = 180;
            let display = $('#timer');
            STATE.isTimerExpired = false;

            // 이미 실행 중인 타이머가 있다면 제거
            if (STATE.timerInterval) {
                clearInterval(STATE.timerInterval);
            }

            STATE.timerInterval = setInterval(function () {
                let minutes = parseInt(count / 60, 10);
                let seconds = parseInt(count % 60, 10);

                minutes = minutes < 10 ? "0" + minutes : minutes;
                seconds = seconds < 10 ? "0" + seconds : seconds;
                display.html(`유효시간 ${minutes} : ${seconds}`);

                if (--count < 0) {
                    clearInterval(STATE.timerInterval);
                    display.html('<span style="color:red;">시간 초과</span>');
                    $("#authNumber").val('');
                    STATE.isTimerExpired = true;
                    STATE.isPhoneVerified = false;
                }
            }, 1000);
        },

        validateAll: function() {
            let isValid = true;
            let $firstErrorEl = null;

            const checkList = [
                { key: 'email', el: $('#loginId') },
                { key: 'password', el: $('#password') },
                { key: 'passwordConfirm', el: $('#passwordConfirm'), target: $('#password') },
                { key: 'name', el: $('#userName'), title: '학생 이름' },
                { key: 'birth', el: $('#birth') },
                { key: 'select', el: $('#grade'), title: '학년' },
                { key: 'name', el: $('#parentName'), title: '학부모 성함' },
                { key: 'phone', el: $('#parentPhoneNumber') }
            ];

            // 형식 및 필수값 검사
            for (const item of checkList) {
                let result;

                if (item.key === 'passwordConfirm') {
                    result = VALIDATOR.passwordConfirm(item.el, item.target);
                } else if (item.key === 'name' || item.key === 'select') {
                    result = VALIDATOR[item.key](item.el, item.title);
                } else {
                    result = VALIDATOR[item.key](item.el);
                }

                if (!result.isValid) {
                    UI.showError(item.el, result.msg);
                    if (!$firstErrorEl) $firstErrorEl = item.el;
                    isValid = false;
                } else {
                    UI.showError(item.el, '');
                }
            }

            if (!isValid) {
                $firstErrorEl.focus();
                return false;
            }

            if (!STATE.isEmailVerified) {
                UI.showError($('#loginId'), '이메일 중복확인이 필요합니다.');
                $('#loginId').focus();
                return false;
            }

            if (!STATE.isPhoneVerified) {
                const authNumVal = $('#authNumber').val();

                if ($('#authNumberGroup').is(':hidden')) {
                    // 인증번호 입력창이 아직 안 뜬 경우 (버튼 안 누름)
                    UI.showError($('#parentPhoneNumber'), '인증번호 받기 버튼을 눌러 인증을 진행해주세요.');
                    $('#sendAuthNumBtn').focus();
                } else if (!authNumVal) {
                    // 버튼은 눌렀으나 번호를 입력 안 한 경우
                    UI.showError($('#authNumber'), '인증번호를 입력해주세요.');
                    $('#authNumber').focus();
                } else {
                    // 번호 입력은 했으나 확인 버튼을 안 누른 경우
                    UI.showError($('#authNumber'), '인증번호 확인 버튼을 눌러주세요.');
                    $('#authNumberConfirmBtn').focus();
                }
                return false;
            }

            // 설문조사 영역 실패 시 공통 처리 함수
            const focusToSurveySection = ($targetEl, message) => {
                UI.showError($targetEl, message);

                // 해당 요소 내부의 첫 번째 input 또는 select에 포커스
                $targetEl.find('input, select').first().focus();
                return false;
            };

            // 상담 시간
            const timeRes = VALIDATOR.radio('consultTime', '상담 시간');
            if (!timeRes.isValid) {
                return focusToSurveySection($('.radio_group'), timeRes.msg);
            }

            // 유입 경로
            const referralRes = VALIDATOR.select($('#knowPath'), '유입 경로');
            if (!referralRes.isValid) {
                return focusToSurveySection($('#knowPath').closest('.form_group'), referralRes.msg);
            }

            // 현재 고민
            const concernRes = VALIDATOR.checkbox('input[id^="concern"]', '현재 고민');
            if (!concernRes.isValid) {
                return focusToSurveySection($('.checkbox_group').eq(0), concernRes.msg);
            }

            // 기대하는 것
            const expectationRes = VALIDATOR.checkbox('input[id^="expectation"]', '기대하는 것');
            if (!expectationRes.isValid) {
                return focusToSurveySection($('.checkbox_group').eq(1), expectationRes.msg);
            }

            if ($('.terms_list input[type=checkbox]:checked').length < 3) {
                $('#termsEssential').text('필수 약관에 모두 동의해주세요.').show();
                return false;
            }

            return true;
        },

        submit: async function() {
            if (this.validateAll()) {
                const payload = {
                    loginId: $('#loginId').val(),
                    password: $('#password').val(),
                    passwordConfirm: $('#passwordConfirm').val(),
                    userName: $('#userName').val(),
                    birth: $('#birth').val().replace(/-/g, ''),
                    grade: $('#grade').val(),
                    gradeName: $("#grade option:selected").text(),
                    parentName: $('#parentName').val(),
                    parentPhoneNumber: $('#parentPhoneNumber').val().replace(/-/g, ''),
                    authNumber: $('#authNumber').val(),
                    consultTime: $('input[name="consultTime"]:checked').val(),
                    knowPathCode: $('#knowPath').val(),
                    mainConcernCode: $('input[id^="concern"]:checked').map((_, el) => el.value).get().join(','),
                    expectPointCode: $('input[id^="expectation"]:checked').map((_, el) => el.value).get().join(','),
                    additionalMessage: $('#additionalMessage').val(),
                    checkedPolicy: 'P170799445712500000000001,P170799445712500000000002,P170799445712500000000003',
                };

                const res = await API.request(CONFIG.URL.INSERT, API.toFormData(payload));
                if (res.msgCode === '0') {
                    modalEvent.success('', '무료체험 신청이 정상적으로 접수되었습니다.', function() {
                        location.href='https://samhago.com/';
                    });
                } else {
                    modalEvent.danger(res.message);
                }
            }
        },

        bindEvents: function() {
            const self = this;

            // 이메일 실시간 검사
            STATE.$form.on('input', '#loginId', function() {
                const res = VALIDATOR.email($(this));
                UI.showError($(this), res.msg);
                STATE.isEmailVerified = false;
            });


            // 이메일 유효성 및 중복 확인
            STATE.$form.on('click', '#emailCheckBtn', async function () {
                const $input = $('#loginId');
                if (!$input.length) {
                    return;
                }

                const email = $input.val();
                if (!email) {
                    return UI.showError($input, '이메일을 입력해주세요.');
                }
                if (!STATE.regex.email.test(email)) {
                    return UI.showError($input, '올바른 이메일 형식이 아닙니다.');
                }

                await self.idCheck();
            });

            // 비밀번호 실시간
            STATE.$form.on('input focusout', '#password', function() {
                const res = VALIDATOR.password($(this));
                UI.showError($(this), res.msg);
                // 비번이 바뀌면 확인란도 같이 체크해줘야 함
                const resConfirm = VALIDATOR.passwordConfirm($('#passwordConfirm'), $(this));
                UI.showError($('#passwordConfirm'), $('#passwordConfirm').val() ? resConfirm.msg : '');
            });

            // 비밀번호 확인 실시간
            STATE.$form.on('input focusout', '#passwordConfirm', function() {
                const res = VALIDATOR.passwordConfirm($(this), $('#password'));
                UI.showError($(this), res.msg);
            });

            // 생년월일 포맷팅
            STATE.$form.on('input', '#birth', function() {
                $(this).val(FORMATTER.birth($(this).val()));
                const res = VALIDATOR.birth($(this));
                UI.showError($(this), $(this).val().length >= 10 ? res.msg : '');
            });

            // 학년 실시간
            STATE.$form.on('change', '#grade', function() {
                const res = VALIDATOR.select($(this), '학년');
                if (res.isValid) {
                    UI.showError($(this), '');
                } else {
                    UI.showError($(this), res.msg);
                }
            });

            // 학생 이름/학부모 성함 실시간
            STATE.$form.on('input focusout', '#userName, #parentName', function() {
                const title = $(this).attr('id') === 'userName' ? '학생 이름' : '학부모 성함';
                const res = VALIDATOR.name($(this), title);
                UI.showError($(this), res.isValid ? '' : res.msg);
            });

            // 학부모 연락처 포맷팅 및 인증 버튼 활성화
            STATE.$form.on('input', '#parentPhoneNumber', function() {
                UI.showError($(this), '');
                $(this).val(FORMATTER.phone($(this).val()));
                const res = VALIDATOR.phone($(this));

                $('#sendAuthNumBtn').prop('disabled', !res.isValid);
                STATE.isPhoneVerified = false;
            });

            // 인증번호 로직
            STATE.$form.on('input', '#authNumber', function() {
                $(this).val(FORMATTER.onlyNumber($(this).val()));
            });

            STATE.$form.on('click', '#sendAuthNumBtn', function() {
                UI.showError($(this), '');
                self.insertPhoneAuth();
            });

            STATE.$form.on('click', '#authNumberConfirmBtn', function() {
                const val = $('#authNumber').val();
                const $input = $('#authNumber');
                if (!val) {
                    UI.showError($input, '인증번호를 입력해주세요.');
                } else if (val.length < 4) {
                    UI.showError($input, '인증번호 4자리를 입력해주세요.');
                } else {
                    UI.showError($input, '');
                    self.phoneAuthCheck();
                }
            });

            // 약관 동의 (전체/개별)
            STATE.$form.on('change', '#agreeAll', function() {
                $('.terms_list input[type=checkbox]').prop('checked', $(this).prop('checked'));
            });

            STATE.$form.on('change', '.terms_list input[type=checkbox]', () => self.termsStateUpdate());

            // 모달 제어
            STATE.$form.on('click', '.terms_link', function() {
                const index = $(this).attr('data-index');
                $(`#termsModal${index}`).addClass('active');
            });

            $(document).on('click', '.modal .modal_close, .modal .modal_footer button', function() {
                const $modal = $(this).closest('.modal');
                if ($(this).parent().hasClass('modal_footer')) {
                    const index = $modal.attr('data-index');
                    $(`input[name=terms${index}]`).prop('checked', true);
                    self.termsStateUpdate();
                }
                $modal.removeClass('active');
            });

            // 설문 조사
            STATE.$form.on('change', 'input[name=consultTime]', function() {
               UI.showError($(this), '');
            });

            STATE.$form.on('change', '#knowPath', function() {
                if (fn_emptyCheck($(this).val())) {
                    UI.showError($(this), '');
                }
            });

            STATE.$form.on('change', 'input[name=concern]', function() {
                if ($('input[name=concern]:checked').length > 0) {
                    UI.showError($(this), '');
                }
            });

            STATE.$form.on('change', 'input[name=expectation]', function() {
                if ($('input[name=expectation]:checked').length > 0) {
                    UI.showError($(this), '');
                }
            });

            // 버튼 제어
            STATE.$header.on('click', '.back_btn', function() {
                location.href='https://samhago.com/';
            });

            STATE.$form.on('click', '.btn_cancel', function() {
                location.href='https://samhago.com/';
            });

            STATE.$form.on('click', '.btn_submit', function() {
                self.submit();
            });
        }
    };

    FreeTrial.init();
});