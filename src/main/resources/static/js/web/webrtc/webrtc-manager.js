import {WebRTCAdaptor} from "/js/web/webrtc/webrtc_adaptor.js"

// 상수 정의
const WEBRTC_CONSTANTS = {
    MAX_PUBLISH_RETRY: 3,        // 최대 송출 재시도 횟수
    RETRY_DELAY_MS: 3000,        // 재시도 딜레이 (3초)
    PUBLISH_DELAY_MS: 2000,      // 송출 에러 후 대기 시간 (2초)
    ROOM_INFO_INTERVAL_MS: 5000, // 방 정보 갱신 주기 (5초)
    ROOM_SYNC_INTERVAL_MS: 10000 // 서버 상태 동기화 주기 (10초)
};

class ManagerClassroom {
    constructor(params) {
        this.params = params;
        this.state = {
            chatClassId: params.chatClassId,
            chatClassDetailId: params.chatClassDetailId,
            screenYn: params.screenYn,
            managerId: params.sbManagerId,
            managerName: '',
            oneChatRoomId: '',
            chatSessionId: '',
            isWebRTCReady: false,
            isRoomJoined: false,
            playingStreamIds: new Set(),

            // [추가] 퇴장한 유저 목록 (API/WebRTC 서버의 지연된 응답 무시용)
            leftUsers: new Set(),

            deleteBroadcastsUserAPIFlag: false,
            publishRetryCount: 0,
            timers: {roomInfo: null, roomSync: null}
        };
        this.adaptor = null;
        this.stompClient = null;
        this.sounds = {
            enter: new Audio('/audio/enter.mp3'),
            request: new Audio('/audio/request.mp3')
        };
        this.init();
    }

    async init() {
        console.log('[ManagerClassroom] 초기화 시작');
        try {
            await this.checkMediaDevice();
            await this.insertClassManagerRelation();
            this.initWebRTC();
            this.createSocketClass();
            this.bindEvents();
        } catch (e) {
            console.error('[오류] 초기화 중 문제 발생:', e);
            console.error('입장 오류', '수업 입장에 실패했습니다.');
        }
    }

    async checkMediaDevice() {
        try {
            const devices = await navigator.mediaDevices.enumerateDevices();
            const hasVideoInput = devices.some(device => device.kind === 'videoinput');
            const hasAudioInput = devices.some(device => device.kind === 'audioinput');
            if (!hasVideoInput) console.error("[장치 오류] 카메라가 감지되지 않았습니다.");
            if (!hasAudioInput) console.warn("[장치 경고] 마이크가 감지되지 않았습니다.");
        } catch (err) {
            console.error("[장치 오류] 미디어 장치 접근 실패:", err);
        }
    }

    initWebRTC() {
        const mediaConstraints = {video: true, audio: true};
        const sdpConstraints = {OfferToReceiveAudio: true, OfferToReceiveVideo: true};
        const websocketURL = 'wss://ams-edge-semhago-01.bbidc-cdn.com/semhago/websocket';
        const iceServers = [
            {
                'urls': 'turn:ams-edge-semhago-01.bbidc-cdn.com:3478',
                'username': 'antmedia',
                'credential': 'antmedia1234'
            },
            {'urls': 'stun:stun.l.google.com:19302'}
        ];

        this.adaptor = new WebRTCAdaptor({
            websocket_url: websocketURL,
            mediaConstraints: mediaConstraints,
            peerconnection_config: {'iceServers': iceServers},
            sdp_constraints: sdpConstraints,
            localVideoId: 'localVideo',
            isPlayMode: false,
            debug: false,
            // [설정] 선생님은 메인 화자이므로 1200 (HD급) 권장
            bandwidth: 1200,
            callback: (info, obj) => this.handleWebRTCCallback(info, obj),
            callbackError: (error, message) => this.handleWebRTCError(error, message)
        });
    }

    handleWebRTCCallback(info, obj) {
        switch (info) {
            case 'initialized':
                this.onInitialized();
                break;
            case 'joinedTheRoom':
                this.onJoinedTheRoom(obj);
                break;
            case 'newStreamAvailable':
                this.onNewStreamAvailable(obj);
                break;
            case 'publish_started':
                this.onPublishStarted(obj);
                break;
            case 'play_started':
                this.onPlayStarted(obj);
                break;
            case 'play_finished':
                this.onPlayFinished(obj);
                break;
            case 'roomInformation':
                this.onRoomInformation(obj);
                break;
            case 'updated_stats':
                this.onUpdatedStats(obj);
                break;
            case 'ice_connection_state_changed':
                this.onIceConnectionStateChange(obj);
                break;
            case 'leavedFromRoom':
            case 'closed':
                this.onConnectionClosed();
                break;
        }
    }

    // --- WebRTC 이벤트 핸들러 (on~) ---

    onInitialized() {
        this.state.isWebRTCReady = true;
        this.adaptor.joinRoom(this.state.chatClassDetailId, this.state.managerId, 'legacy');
    }

    onJoinedTheRoom(obj) {
        this.state.isRoomJoined = true;
        const streamId = obj.streamId;

        // 송출 시작
        this.adaptor.publish(streamId);
        this.controlMic('mute');
        this.controlVideoVolume('mute', 'localVideo');

        this.startTimers(streamId);

        const video = document.getElementById('localVideo');
        if (video) {
            video.muted = true;
            video.play().catch(e => console.warn('내 비디오 자동재생 실패 (음소거됨):', e));
        }
    }

    onNewStreamAvailable(obj) {
        if (obj.streamId !== this.state.managerId) {
            // [중요] 이미 퇴장한 유저라면 재생하지 않음
            if (this.state.leftUsers.has(obj.streamId)) {
                console.log(`[차단] 퇴장한 유저(${obj.streamId})의 스트림 요청 무시`);
                return;
            }
            this.playVideo(obj);
        }
    }

    onPublishStarted(obj) {
        this.state.publishRetryCount = 0; // 성공 시 재시도 카운트 초기화
        this.adaptor.enableStats(obj.streamId, 10000);
    }

    onPlayStarted(obj) {
        this.adaptor.enableStats(obj.streamId, 10000);
        this.state.playingStreamIds.add(obj.streamId);
    }

    onPlayFinished(obj) {
        this.state.playingStreamIds.delete(obj.streamId);
    }

    onRoomInformation(obj) {
        if (!obj.streams) return;

        // 새로운 스트림 재생
        for (const str of obj.streams) {
            if (str === this.state.managerId) continue;

            // [중요] 퇴장한 유저 목록에 있으면 재생하지 않음
            if (this.state.leftUsers.has(str)) continue;

            if (!this.state.playingStreamIds.has(str)) {
                try {
                    this.adaptor.play(str, '', this.state.chatClassDetailId);
                    this.state.playingStreamIds.add(str);
                } catch (e) {
                    console.error(`[오류] 스트림 재생 요청 실패 (${str}):`, e);
                }
            }
        }

        // 없어진 스트림 중지
        for (const playingId of this.state.playingStreamIds) {
            // 서버 목록에 없거나, 로컬에서 강제 퇴장 처리된 경우
            if (!obj.streams.includes(playingId) || this.state.leftUsers.has(playingId)) {
                this.adaptor.stop(playingId);
                this.state.playingStreamIds.delete(playingId);
            }
        }
    }

    onUpdatedStats(obj) {
        const {streamId, videoBitrate, fractionLost, currentRoundTripTime} = obj;

        if (streamId === this.state.managerId) {
            if (obj.currentOutgoingBitrate) $('#currentOutgoingBitrate_manager').text(obj.currentOutgoingBitrate);

            if (fractionLost > 0.05) console.warn(`[네트워크 경고] 선생님 송출 패킷 손실: ${(fractionLost * 100).toFixed(2)}%`);
            if (currentRoundTripTime > 0.3) console.warn(`[네트워크 경고] 선생님 송출 지연 높음: ${Math.round(currentRoundTripTime * 1000)}ms`);
        } else {
            if (obj.currentIncomingBitrate) $(`#enterTime_${streamId}`).text(obj.currentIncomingBitrate);

            if (fractionLost > 0.1) console.warn(`[네트워크 경고] 학생(${streamId}) 수신 패킷 손실: ${(fractionLost * 100).toFixed(2)}%`);
        }
    }

    onConnectionClosed() {
        this.state.isWebRTCReady = false;
        this.state.playingStreamIds.clear();
        this.clearTimers();
    }

    onIceConnectionStateChange(obj) {
        const {state, streamId} = obj;
        const isMe = (streamId === this.state.managerId);
        const role = isMe ? "선생님" : `학생(${streamId})`;

        console.log(`[ICE 상태 변경] ${role}: ${state}`);

        if (state === 'failed' || state === 'disconnected' || state === 'closed') {
            if (isMe) {
                console.error(`[치명적] 선생님 연결 끊김. 송출 재시작 시도...`);
                setTimeout(() => {
                    if (this.state.isRoomJoined) this.adaptor.publish(this.state.managerId);
                }, WEBRTC_CONSTANTS.PUBLISH_DELAY_MS);
            } else {
                // 특정 학생 연결 끊김 시 격리 처리
                if (this.state.playingStreamIds.has(streamId)) {
                    console.warn(`[알림] 학생(${streamId}) 연결 끊김. 리소스 정리.`);
                    this.state.playingStreamIds.delete(streamId);
                    this.adaptor.stop(streamId);
                }
            }
        }
    }

    // --- 에러 및 내부 로직 (handle~) ---

    handleWebRTCError(error, message) {
        if (error.indexOf('already_playing') !== -1) return;

        const errorLogMap = {
            'publishTimeoutError': '방송 송출 시작 실패.',
            'WebSocketNotConnected': '미디어 서버와의 연결이 끊어졌습니다.',
            'no_stream_exist': '요청한 스트림이 존재하지 않습니다.'
        };
        const description = errorLogMap[error] || error;
        console.error(`[WebRTC 오류] ${description}`, message);

        if (error.indexOf('publishTimeoutError') !== -1) {
            this.handlePublishTimeoutError();
        } else if (error.indexOf('WebSocketNotConnected') !== -1) {
            this.adaptor.stop(this.state.managerId);
        } else if (error.indexOf('no_stream_exist') !== -1) {
            if (message && message.streamId) {
                this.state.playingStreamIds.delete(message.streamId);
                this.adaptor.stop(message.streamId);
            }
        } else if (error.indexOf('streamIdInUse') !== -1) {
            if (!this.state.deleteBroadcastsUserAPIFlag) {
                this.deleteBroadcastsUserAPI();
            }
        }
    }

    handlePublishTimeoutError() {
        if (this.state.publishRetryCount < WEBRTC_CONSTANTS.MAX_PUBLISH_RETRY) {
            this.state.publishRetryCount++;
            console.warn(`방송 송출 재시도 중... (${this.state.publishRetryCount}/${WEBRTC_CONSTANTS.MAX_PUBLISH_RETRY})`);
            setTimeout(() => {
                if (this.state.isRoomJoined) this.adaptor.publish(this.state.managerId);
            }, WEBRTC_CONSTANTS.PUBLISH_DELAY_MS);
        } else {
            console.error('송출 오류', '방송 송출에 실패했습니다. 네트워크 상태를 확인해주세요.');
        }
    }

    startTimers(streamId) {
        this.clearTimers(); // 기존 타이머 제거

        this.state.timers.roomInfo = setInterval(() => {
            if (this.state.isWebRTCReady) this.adaptor.getRoomInfo(this.state.chatClassDetailId, streamId);
        }, WEBRTC_CONSTANTS.ROOM_INFO_INTERVAL_MS);

        this.state.timers.roomSync = setInterval(() => {
            this.selectListRoomBroadcastsUserAPI();
        }, WEBRTC_CONSTANTS.ROOM_SYNC_INTERVAL_MS);
    }

    playVideo(obj) {
        if (obj && obj.stream) {
            const videoBox = document.getElementById('videoBox_' + obj.streamId);
            if (videoBox) {
                const video = videoBox.querySelector('#remoteVideo_' + obj.streamId);
                if (video && video.srcObject !== obj.stream) {
                    video.srcObject = obj.stream;
                    video.play().catch(e => {
                        console.warn(`학생(${obj.streamId}) 비디오 자동재생 실패 (음소거 후 재시도):`, e);
                        video.muted = true;
                        video.play();
                    });
                }
            }
        }
    }

    controlMic(type) {
        if (!this.state.isWebRTCReady) return;
        if (type === 'mute') this.adaptor.muteLocalMic();
        else if (type === 'unmute') this.adaptor.unmuteLocalMic();
    }

    controlVideoVolume(type, elementId) {
        const video = document.getElementById(elementId);
        if (!video) return;
        video.muted = (type === 'mute');
        video.volume = (type === 'mute') ? 0.00 : 1.00;
    }

    controlVideoVolumeUserAll(type) {
        const userList = $('[name=userVideo]');
        if (userList.length > 0) {
            for (let i = 0; i < userList.length; i++) {
                const sbUserId = userList.eq(i).attr('id').split('_')[1];
                this.controlVideoVolume(type, 'remoteVideo_' + sbUserId);
            }
        }
    }

    clearTimers() {
        if (this.state.timers.roomInfo) {
            clearInterval(this.state.timers.roomInfo);
            this.state.timers.roomInfo = null;
        }
        if (this.state.timers.roomSync) {
            clearInterval(this.state.timers.roomSync);
            this.state.timers.roomSync = null;
        }
    }

    checkSessionStatus() {
        $.ajax({
            url: '/webclassmanagerrelation/selectClassManagerRelationEndYnCheck.do',
            type: 'post',
            dataType: 'json',
            success: (data) => {
                if (data.endYn === 'Y') fn_logout();
            },
            beforeSend: (xhr) => xhr.setRequestHeader('token', sessionStorage.getItem('token'))
        });
    }

    // ... 기존 채팅 및 API 호출 메서드들은 동일하게 유지 ...
    chattingOneInit() {
        $('#modal .userName').text('');
        $('#sbUserIdOne').val('');
        $('#userNameOne').val('');
        $('.chattingOneUserName').text('');
        $('#chattingOneContent').val('');
        this.state.oneChatRoomId = '';
    }

    chattingOneIntro(userId, userName, userSessionId) {
        this.checkSessionStatus();
        const bitrate = $(`#enterTime_${userId}`).text();
        if (bitrate === '-' || bitrate === '0') {
            modalEvent.warning('', '상단 숫자가 0 이상일 경우에만 상담 가능합니다.');
            return;
        } else if (this.state.oneChatRoomId) {
            modalEvent.warning('', '이미 상담 중인 학생이 있습니다.');
            return;
        }
        this.chattingOneInit();
        $('#sbUserIdOne').val(userId);
        $('#userNameOne').val(userName);
        $('.chattingOneUserName').text(userName);

        let formData = new FormData();
        $.ajax({
            url: encodeURI('/webchat/selectListChatSessionId.do'),
            data: formData,
            dataType: 'json',
            processData: false,
            contentType: false,
            type: 'POST',
            async: true,
            success: (data) => {
                const sessionIdList = (data && Array.isArray(data.sessionIdList)) ? data.sessionIdList : [];
                if (sessionIdList.includes(userSessionId)) {
                    modalEvent.info('', `${userName} 학생과 대화상담을\n진행하시겠습니까?`, () => {
                        this.startOneToOneChat(userId);
                    });
                } else {
                    this.stompClient.send('/app/chat/leaveRoom', {}, JSON.stringify({
                        'roomId': this.state.chatClassDetailId,
                        'msgType': 'LEAVE',
                        'chatType': 'TALK',
                        'chatSessionId': '',
                        'userId': userId,
                        'userName': userName,
                        'type': $('#type').val()
                    }));
                }
            },
            error: (xhr) => console.error('조회 오류', '정상적으로 수행되지 않았습니다.'),
            beforeSend: (xhr) => {
                xhr.setRequestHeader('token', sessionStorage.getItem('token'));
                $('.loading-image-layer').show();
            },
            complete: () => $('.loading-image-layer').hide()
        });
    }

    startOneToOneChat(sbUserId) {
        const roomId = `${this.state.chatClassDetailId}_${this.state.managerId}_${sbUserId}_${Date.now()}`;
        this.state.oneChatRoomId = roomId;
        this.stompClient.subscribe('/topic/rooms/' + roomId, (msg) => this.handleSocketMessage(msg));
        const messageData = JSON.stringify({
            'roomId': this.state.chatClassDetailId,
            'userId': this.state.managerId,
            'msgType': 'ENTER',
            'chatType': 'ONE',
            'chatSessionId': this.state.chatSessionId,
            'content': '',
            'fileUrl': '',
            'type': $('#type').val(),
            'newRoomId': roomId
        });
        this.stompClient.send('/app/chat/enterRoom', {}, messageData);
        this.createSocketClassOne(roomId, sbUserId);
        this.controlVideoVolume('unmute', 'remoteVideo_' + sbUserId);
        this.controlVideoVolumeUser('unmute');
        this.controlMicUser('unmute');
        $('#chattingOneBox').show();
        this.selectListClassTalkContent();
        this.displayStudentInfo(sbUserId);
        $(`#videoBox_${sbUserId}`).addClass('first_waiting');
    }

    createSocketClassOne(roomId, sbUserId) {
        this.controlMic('unmute');
        this.controlVideoVolumeUser('unmute');
        this.controlVideoVolume('unmute', 'remoteVideo_' + sbUserId);
        const messageData = JSON.stringify({
            'roomId': roomId,
            'userId': this.state.managerId,
            'msgType': 'MESSAGE',
            'chatType': 'ONE',
            'chatSessionId': this.state.chatSessionId,
            'content': '',
            'fileUrl': ''
        });
        this.stompClient.send('/app/chat/' + roomId + '/sendMessage', {}, messageData);
    }

    endChattingOne() {
        const userName = $('#userNameOne').val();
        modalEvent.info('', `${userName} 학생과 대화상담을\n종료하시겠습니까?`, () => {
            const receiveId = $('#sbUserIdOne').val();
            const roomId = this.state.oneChatRoomId;
            const messageData = JSON.stringify({
                'roomId': roomId,
                'userId': this.state.managerId,
                'msgType': 'LEAVE',
                'chatType': 'ONE',
                'chatSessionId': this.state.chatSessionId,
                'content': '',
                'fileUrl': '',
                'newRoomId': '',
                'sendId': this.state.managerId,
                'receiveId': receiveId,
            });
            this.stompClient.send('/app/chat/leaveRoom', {}, messageData);
            $('#chattingOneBox').hide();
            this.chattingOneInit();
        });
    }

    displayStudentInfo(userId) {
        const grade = $(`#grade_${userId}`).val();
        const kor = $(`#koreanLevelName_${userId}`).val();
        const math = $(`#mathematicsLevelName_${userId}`).val();
        const eng = $(`#englishLevelName_${userId}`).val();
        if (grade) $('#gradeName').show().text(`초등 ${grade}학년`);
        else $('#gradeName').hide();
        if (kor && math && eng) {
            $('#koreanLevelName').show().text(`국어 : ${kor}`);
            $('#mathematicsLevelName').show().text(`수학 : ${math}`);
            $('#englishLevelName').show().text(`영어 : ${eng}`);
        } else {
            $('#koreanLevelName').hide();
            $('#mathematicsLevelName').hide();
            $('#englishLevelName').hide();
        }
    }

    insertClassTalkContentOne() {
        this.checkSessionStatus();
        const roomId = this.state.oneChatRoomId;
        const content = $('#chattingOneContent').val();
        const receiveId = $('#sbUserIdOne').val();
        if (!roomId || !this.state.managerId || !content || !receiveId) {
            console.error('정보가 부족합니다.');
            return;
        }
        const messageData = JSON.stringify({
            'roomId': roomId,
            'userId': this.state.managerId,
            'userName': this.state.managerName,
            'msgType': 'MESSAGE',
            'chatType': 'ONE',
            'chatSessionId': this.state.chatSessionId,
            'content': content,
            'fileUrl': '',
            'type': 'M',
            'sendId': this.state.managerId,
            'receiveId': receiveId,
        });
        this.stompClient.send('/app/chat/' + roomId + '/sendMessage', {}, messageData);
        $('#chattingOneContent').val('');
    }

    controlMicUser(muteType) {
        const roomId = this.state.oneChatRoomId;
        const messageData = JSON.stringify({
            'roomId': roomId,
            'userId': this.state.managerId,
            'msgType': 'CONTROL',
            'chatType': 'ONE',
            'chatSessionId': this.state.chatSessionId,
            'content': 'MIC/' + muteType,
            'fileUrl': '',
            'newRoomId': ''
        });
        this.stompClient.send('/app/chat/' + roomId + '/sendMessage', {}, messageData);
        if ('mute' === muteType) {
            $('#userMicControlOn').show();
            $('#userMicControlOff').hide();
        } else {
            $('#userMicControlOn').hide();
            $('#userMicControlOff').show();
        }
    }

    controlVideoVolumeUser(muteType) {
        const roomId = this.state.oneChatRoomId;
        const messageData = JSON.stringify({
            'roomId': roomId,
            'userId': this.state.managerId,
            'msgType': 'CONTROL',
            'chatType': 'ONE',
            'chatSessionId': this.state.chatSessionId,
            'content': 'VIDEO_VOLUME/' + muteType,
            'fileUrl': '',
            'newRoomId': ''
        });
        this.stompClient.send('/app/chat/' + roomId + '/sendMessage', {}, messageData);
        if ('mute' === muteType) {
            $('#userVideoVolumeOn').show();
            $('#userVideoVolumeOff').hide();
        } else {
            $('#userVideoVolumeOn').hide();
            $('#userVideoVolumeOff').show();
        }
    }

    selectListClassUserRelationIntro(endYn) {
        this.checkSessionStatus();
        $('#classUserRelationListModal1').empty();
        $('#classUserRelationModal').removeClass('connect_student out_student');
        if ('N' === endYn) {
            $('#headerText').text('(접속인원)');
            $('#bodyText').text('접속인원');
            $('#classUserRelationModal').addClass('connect_student');
        } else if ('Y' === endYn) {
            $('#headerText').text('(퇴실인원)');
            $('#bodyText').text('퇴실인원');
            $('#classUserRelationModal').addClass('out_student');
        }
        this.selectListClassUserRelation(endYn);
    }

    fullScreenIntro(userId) {
        const el = document.querySelector('#remoteVideo_' + userId);
        if (el) el.requestFullscreen();
    }

    renderStudentList(rows) {
        let enterUserCount = 0;
        if (rows && rows.length > 0) {
            for (let i = 0; i < rows.length; i++) {
                const userId = rows[i].userId;
                const roomId = rows[i].roomId;
                const type = userId.substring(0, 1);
                if ('U' === type && this.state.chatClassDetailId === roomId) {
                    enterUserCount++;
                    if ($(`#videoBox_${userId}`).length === 0) {
                        const listHTML = `
                            <li class="" id="videoBox_${userId}" name="videoBox">
                                <div class="screen_box">
                                    <div class="screen"><video id="remoteVideo_${userId}" autoplay muted style="width:100%; height:100%;" name="userVideo"></video></div>
                                    <p class="user">${rows[i].userName}</p>
                                    <p class="entering_time" id="enterTime_${userId}">-</p>
                                    <p class="finish_study" id="finishStudy_${userId}" style="display:none;">학습완료</p>
                                    <button class="full_screen" id="fullScreenBtn" data-userid="${userId}"><img src="/image/full.svg" alt="전체화면"></button>
                                    <input type="hidden" id="video_${userId}" value="${userId}">
                                    <input type="hidden" id="enterDate_${userId}" value="${rows[i].enterDate}">
                                    <input type="hidden" id="grade_${userId}" value="${rows[i].grade}">
                                    <input type="hidden" id="koreanLevelName_${userId}" value="${rows[i].koreanLevelName}">
                                    <input type="hidden" id="mathematicsLevelName_${userId}" value="${rows[i].mathematicsLevelName}">
                                    <input type="hidden" id="englishLevelName_${userId}" value="${rows[i].englishLevelName}">
                                </div>
                                <div class="btn_box">
                                    <button onClick="fn_selectListTodoUserIntro('${userId}', '${rows[i].userName}')">학습내역</button>
                                    <button class="chatting-one" data-userid="${userId}" data-username="${rows[i].userName}" data-chatsessionid="${rows[i].chatSessionId}">상담하기</button>
                                </div>
                            </li>
                        `;
                        $('#classUserRelationList2').append(listHTML);
                        this.bindDynamicEvents(userId);
                        if (this.state.isWebRTCReady) {
                            this.playVideo({streamId: userId, stream: null});
                            this.state.playingStreamIds.add(userId);
                            this.adaptor.play(userId, '', this.state.chatClassDetailId);
                        }
                    }
                }
            }
        } else {
            $('#classUserRelationList2').empty();
        }
        $('#enterUserCount').text(enterUserCount);
    }

    renderClassTalkList(rows, msgType, chatType) {
        let listHTML = '';
        let totalCount = 0;
        $('#classUserRelationList2 li').removeClass('waiting');
        if ('LEAVE' === msgType && 'ONE' === chatType) {
            $('#classUserRelationList2 li').removeClass('first_waiting');
        }
        if (rows && rows.length > 0) {
            for (let i = 0; i < rows.length; i++) {
                const userId = rows[i].userId;
                const roomId = rows[i].roomId;
                const type = userId.substring(0, 1);
                if ('U' === type && this.state.chatClassDetailId === roomId) {
                    $(`#videoBox_${userId}`).addClass('waiting');
                    listHTML += `
                        <tr id="classTalk_${userId}" class="chatting-one" data-userid="${userId}" data-username="${rows[i].userName}" data-chatsessionid="${rows[i].chatSessionId}" name="classTalk">
                            <td>${i + 1}</td>
                            <td>${rows[i].userName}</td>
                            <td id="classTalkEnterTime_${userId}">-</td>
                            <input type="hidden" id="classTalkEnterDate_${userId}" value="${rows[i].enterDate}">
                        </tr>
                    `;
                    totalCount++;
                }
            }
            $('#classTalkList').empty().html(listHTML).trigger('create');
            $('#classTalkList .chatting-one').off('click').on('click', (e) => {
                const userId = $(e.currentTarget).data('userid');
                const userName = $(e.currentTarget).data('username');
                const chatSessionId = $(e.currentTarget).data('chatsessionid');
                this.chattingOneIntro(userId, userName, chatSessionId);
            });
        } else {
            $('#classTalkList').empty();
        }
        $('#classTalkTotalCount').text(`(${totalCount}명)`);
    }

    renderChatMessage(msg) {
        const listId = (msg.chatType === 'ALL') ? '#allChattingList' : '#oneChattingList';
        if (msg.chatType === 'ONE' && this.state.oneChatRoomId !== msg.roomId) return;
        let msgHTML = '';
        if (this.state.managerId === msg.userId) {
            msgHTML = `<div class="me_box"><p class="speech_bubble">${msg.content}</p></div>`;
        } else {
            const name = (msg.chatType === 'ALL') ? msg.userId : msg.userName;
            msgHTML = `<div class="you_box"><p class="student_name">${name}</p><p class="speech_bubble">${msg.content}</p></div>`;
        }
        $(listId).append(msgHTML);
        $(listId).scrollTop($(listId)[0].scrollHeight);
    }

    insertClassManagerRelation() {
        return new Promise((resolve, reject) => {
            if (!this.state.chatClassId || !this.state.chatClassDetailId) {
                console.error('수업 교실 정보가 없습니다.');
                return reject();
            }
            const formData = new FormData();
            formData.append('chatClassId', this.state.chatClassId);
            formData.append('chatClassDetailId', this.state.chatClassDetailId);
            $.ajax({
                url: encodeURI('/webclassmanagerrelation/insertClassManagerRelation.do'),
                data: formData,
                dataType: 'json',
                processData: false,
                contentType: false,
                type: 'POST',
                beforeSend: (xhr) => {
                    xhr.setRequestHeader('token', sessionStorage.getItem('token'));
                },
                success: (data) => {
                    if (data.msgCode === '0') {
                        this.updateManagerInfo(data);
                        resolve(data);
                    } else {
                        console.error('등록 오류', data.msgDesc);
                        reject(data.msgDesc);
                    }
                },
                error: () => {
                    console.error('등록 오류', '등록 중 오류가 발생하였습니다.');
                    reject('Ajax Error');
                }
            });
        });
    }

    updateManagerInfo(data) {
        $('#sbManagerId').val(data.sbManagerId);
        $('#streamId').val(data.sbManagerId);
        $('#managerName').val(data.managerName);
        $('#type').val(data.type);
        $('#enterDate').val(data.enterDate);
        $('.managerName').text(data.managerName);
        $('#chatClassManagerRelationId').val(data.chatClassManagerRelationId);
        this.state.managerId = data.sbManagerId;
        this.state.managerName = data.managerName;
    }

    createSocketClass() {
        if (this.stompClient) this.stompClient.disconnect();
        const socket = new SockJS(fn_url() + '/chat');
        this.stompClient = Stomp.over(socket);
        const headers = {userId: this.state.managerId, roomId: this.state.chatClassDetailId, type: 'M'};
        this.stompClient.connect(headers, () => {
            const wsUrl = socket._transport.url;
            const sessionId = wsUrl.split('/')[5];
            this.state.chatSessionId = sessionId;
            $('#chatSessionId').val(sessionId);
            this.stompClient.subscribe('/topic/rooms/' + this.state.chatClassDetailId, (msg) => this.handleSocketMessage(msg));
            this.sendEnterMessage(wsUrl);
        });
    }

    sendEnterMessage(wsUrl) {
        const payload = {
            'roomId': this.state.chatClassDetailId,
            'msgType': 'ENTER',
            'chatType': 'ALL',
            'chatSessionId': this.state.chatSessionId,
            'userId': this.state.managerId,
            'userName': this.state.managerName,
            'type': $('#type').val(),
            'enterDate': $('#enterDate').val(),
            'chatClassManagerRelationId': $('#chatClassManagerRelationId').val(),
            'wsUrl': wsUrl
        };
        this.stompClient.send('/app/chat/enterRoom', {}, JSON.stringify(payload));
    }

    handleSocketMessage(message) {
        const jsonMessage = JSON.parse(message.body);
        if (jsonMessage.chatType === 'TALK' && jsonMessage.msgType === 'ENTER') {
            this.playSound('request');
        }
        switch (jsonMessage.msgType) {
            case 'ENTER':
                this.handleSocketEnter(jsonMessage);
                break;
            case 'LEAVE':
                this.handleSocketLeave(jsonMessage);
                break;
            case 'CONTROL': /* 필요 시 구현 */
                break;
            case 'STUDY_FINISH':
                if (jsonMessage.chatType === 'ONE') $('#finishStudy_' + jsonMessage.userId).show();
                break;
            case 'DISCONNECT':
                if (jsonMessage.chatType === 'ONE' && this.state.chatSessionId === jsonMessage.disconnectSessionId) fn_logout();
                break;
            default:
                this.renderChatMessage(jsonMessage);
                break;
        }
    }

    handleSocketEnter(msg) {
        if (msg.chatType === 'ALL') {
            // [중요] 학생이 재입장하면 차단 목록에서 제거
            this.state.leftUsers.delete(msg.userId);

            if (msg.userId !== this.state.managerId) {
                this.playSound('enter');
            }
            this.renderStudentList(msg.classUserRelationList);
            this.renderClassTalkList(msg.classTalkList, msg.msgType, msg.chatType);
        } else if (msg.chatType === 'TALK') {
            this.renderClassTalkList(msg.classTalkList, msg.msgType, msg.chatType);
        }
    }

    handleSocketLeave(msg) {
        if (msg.chatType === 'ALL') {
            const userId = msg.userId;

            // [중요] 학생이 나가면 차단 목록에 추가하여 자동 재연결 방지
            this.state.leftUsers.add(userId);

            $(`#videoBox_${userId}`).remove();
            $(`#classTalk_${userId}`).remove();

            this.adaptor.stop(userId);
            this.state.playingStreamIds.delete(userId);

            const currentCount = $('li[name=videoBox]').length;
            $('#enterUserCount').text(currentCount);

            if (this.state.oneChatRoomId && this.state.oneChatRoomId.includes(userId)) {
                this.endChattingOne();
            }
        } else if (msg.chatType === 'ONE') {
            this.controlMic('mute');
            this.controlVideoVolume('mute', 'localVideo');
            this.controlVideoVolumeUser('mute');
            this.controlVideoVolumeUserAll('mute');
            this.renderClassTalkList(msg.classTalkList, msg.msgType, msg.chatType);
        } else if (msg.chatType === 'TALK') {
            this.renderClassTalkList(msg.classTalkList, msg.msgType, msg.chatType);
        }
    }

    deleteBroadcastsUserAPI() {
        this.state.deleteBroadcastsUserAPIFlag = true;
        const formData = new FormData();
        formData.append('roomId', this.state.chatClassDetailId);
        formData.append('userId', this.state.managerId);
        $.ajax({
            url: encodeURI('/webrtcapiutil/deleteBroadcastsUser.do'),
            data: formData,
            dataType: 'json',
            processData: false,
            contentType: false,
            type: 'POST',
            success: (data) => {
                if (data.msgCode === '0') {
                    setTimeout(() => {
                        this.state.deleteBroadcastsUserAPIFlag = false;
                    }, 10000);
                }
            },
            beforeSend: (xhr) => xhr.setRequestHeader('token', sessionStorage.getItem('token'))
        });
    }

    selectListRoomBroadcastsUserAPI() {
        const formData = new FormData();
        formData.append('roomId', this.state.chatClassDetailId);
        formData.append('sbManagerId', this.state.managerId);
        $.ajax({
            url: encodeURI('/webrtcapiutil/selectListRoomBroadcastsUser.do'),
            data: formData,
            dataType: 'json',
            processData: false,
            contentType: false,
            type: 'POST',
            success: (data) => {
                if (data.msgCode === '0') {
                    if (fn_emptyCheck(data.rows)) {
                        // 필요 시 스트림 동기화 로직 구현
                    }
                }
            },
            beforeSend: (xhr) => xhr.setRequestHeader('token', sessionStorage.getItem('token'))
        });
    }

    selectListClassTalkContent() {
        this.checkSessionStatus();
        const sbUserId = $('#sbUserIdOne').val();
        const formData = new FormData();
        formData.append('sbUserId', sbUserId);
        formData.append('start', 0);
        formData.append('limit', 10);
        formData.append('type', 'ONE');
        formData.append('userType', 'M');
        $.ajax({
            url: encodeURI('/webclasstalkcontent/selectListClassTalkContent.do'),
            data: formData,
            dataType: 'json',
            processData: false,
            contentType: false,
            type: 'POST',
            success: (data) => {
                if (data.msgCode === '0' && data.rows.length > 0) {
                    let listHTML = '';
                    for (const row of data.rows) {
                        if (sbUserId === row.sendId) {
                            listHTML += `<div class="you_box"><p class="student_name">${row.userName}</p><p class="speech_bubble">${row.content}</p></div>`;
                        } else {
                            listHTML += `<div class="me_box"><p class="speech_bubble">${row.content}</p></div>`;
                        }
                    }
                    $('#oneChattingList').empty().html(listHTML).trigger('create');
                    $('#oneChattingList').scrollTop($('#oneChattingList')[0].scrollHeight);
                } else {
                    $('#oneChattingList').empty();
                }
            },
            beforeSend: (xhr) => {
                xhr.setRequestHeader('token', sessionStorage.getItem('token'));
                $('.loading-image-layer').show();
            },
            complete: () => $('.loading-image-layer').hide()
        });
    }

    selectListClassUserRelation(endYn) {
        this.checkSessionStatus();
        const formData = new FormData();
        formData.append('chatClassDetailId', this.state.chatClassDetailId);
        formData.append('endYn', endYn);
        $.ajax({
            url: encodeURI('/webclassuserrelation/selectListClassUserRelation.do'),
            data: formData,
            dataType: 'json',
            processData: false,
            contentType: false,
            type: 'POST',
            success: (data) => {
                if (data.msgCode === '0') {
                    $('#classUserRelationListModalTotalCount').text(data.totalCount);
                    let listHTML = '';
                    if (data.rows.length > 0) {
                        data.rows.forEach(row => {
                            listHTML += `
                                <tr onclick="${endYn === 'Y' ? `fn_selectListTodoUserIntro('${row.sbUserId}', '${row.userName}')` : 'javascript:void(0)'}">
                                    <td>${row.userName}</td>
                                    <td>${row.gradeName}</td>
                                    <td>${row.startTime}</td>
                                    <td>${row.endTime}</td>
                                </tr>
                            `;
                        });
                        $('#classUserRelationListModal1').empty().html(listHTML).trigger('create');
                    } else {
                        $('#classUserRelationListModal1').empty();
                    }
                    $('#classUserRelationModal').modal({keyboard: false, backdrop: 'static'});
                }
            },
            error: (xhr) => console.error('조회 오류', '정상적으로 수행되지 않았습니다.'),
            beforeSend: (xhr) => {
                xhr.setRequestHeader('token', sessionStorage.getItem('token'));
                $('.loading-image-layer').show();
            },
            complete: () => $('.loading-image-layer').hide()
        });
    }

    bindEvents() {
        $('button#sendClassTalkBtn').off('click').on('click', () => this.insertClassTalkContentOne());
        $('input#chattingOneContent').off('keypress').on('keypress', (e) => {
            if (e.which === 13 || e.keyCode === 13) this.insertClassTalkContentOne();
        });
        $('button#endClassTalkBtn').off('click').on('click', () => this.endChattingOne());
        $('li#enterUserBtn').off('click').on('click', () => this.selectListClassUserRelationIntro('N'));
        $('li#leaveUserBtn').off('click').on('click', () => this.selectListClassUserRelationIntro('Y'));
        $(window).focus(() => {
            if (this.state.isRoomJoined) this.checkSessionStatus();
        });
        window.addEventListener('beforeunload', () => {
            if (this.state.isWebRTCReady && this.state.isRoomJoined) {
                this.adaptor.leave(this.state.managerId);
            }
        });
    }

    bindDynamicEvents(userId) {
        $(`#videoBox_${userId} .chatting-one`).off('click').on('click', (e) => {
            const uid = $(e.currentTarget).data('userid');
            const uname = $(e.currentTarget).data('username');
            const session = $(e.currentTarget).data('chatsessionid');
            this.chattingOneIntro(uid, uname, session);
        });
        $(`#videoBox_${userId} #fullScreenBtn`).off('click').on('click', (e) => {
            const uid = $(e.currentTarget).data('userid');
            this.fullScreenIntro(uid);
        });
    }

    playSound(type) {
        const audio = this.sounds[type];
        if (audio) {
            audio.currentTime = 0;
            audio.play().catch(e => console.log("Sound play blocked:", e));
        }
    }
}

export function initWebRTCManager(params) {
    $(function () {
        new ManagerClassroom(params);
    });
}