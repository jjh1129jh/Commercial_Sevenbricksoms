import {WebRTCAdaptor} from "/js/web/webrtc/webrtc_adaptor.js"

// 상수 정의
const WEBRTC_CONSTANTS = {
    MAX_RETRY_COUNT: 10,         // 선생님 스트림 재생 재시도 횟수
    MAX_PUBLISH_RETRY: 3,        // 내 방송 송출 재시도 횟수
    RETRY_DELAY_MS: 3000,        // 재시도 딜레이 (3초)
    PUBLISH_DELAY_MS: 2000,      // 송출 에러 후 대기 시간 (2초)
    ROOM_INFO_INTERVAL_MS: 5000, // 방 정보 갱신 주기 (5초)
    ROOM_SYNC_INTERVAL_MS: 10000 // 서버 상태 동기화 주기 (10초)
};

class UserClassroom {
    constructor(params) {
        this.params = params;
        this.state = {
            chatClassId: params.chatClassId,
            chatClassDetailId: params.chatClassDetailId,
            screenYn: params.screenYn,
            userId: params.sbUserId,
            userName: '',
            oneChatRoomId: '',
            chatSessionId: '',
            isScreenSharing: false,
            isRoomJoined: false,
            isWebRTCReady: false,
            managerId: '',
            isChatting: false,

            // 재시도 카운터 분리
            retryCount: 0,          // 재생(Play) 재시도 횟수
            publishRetryCount: 0,   // 송출(Publish) 재시도 횟수

            playingStreamIds: new Set(),
            timers: {
                roomInfo: null,
                roomSync: null
            }
        };
        this.adaptor = null;
        this.stompClient = null;
        this.init();
    }

    async init() {
        console.log('[UserClassroom] 초기화 시작');
        try {
            await this.insertClassUserRelation();
            this.initWebRTC();
            this.createSocketClass();
            this.bindEvents();
        } catch (e) {
            console.error('초기화 중 오류 발생:', e);
            modalEvent.danger('입장 오류', '수업 입장에 실패했습니다.');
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
            bandwidth: 300, // 학생은 300kbps 유지 (데이터 절약)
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
            case 'updated_stats':
                this.onUpdatedStats(obj);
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
            case 'ice_connection_state_changed':
                this.handleIceConnectionStateChange(obj);
                break;
            case 'screen_share_stopped':
                this.onScreenShareStopped();
                break;
            case 'leavedFromRoom':
            case 'closed':
                this.onConnectionClosed();
                break;
        }
    }

    // --- WebRTC 이벤트 핸들러 ---

    onInitialized() {
        this.state.isWebRTCReady = true;
        this.adaptor.joinRoom(this.state.chatClassDetailId, this.state.userId, 'legacy');
    }

    onJoinedTheRoom(obj) {
        this.state.isRoomJoined = true;
        const streamId = obj.streamId;

        // 송출 시작
        this.adaptor.publish(streamId);
        this.controlMic('mute');
        this.controlVideoVolume('mute', 'localVideo');
        this.controlVideoVolume('mute', 'remoteVideo'); // 선생님 소리도 일단 Mute

        this.startTimers(streamId);

        const video = document.getElementById('localVideo');
        if (video) {
            video.muted = true;
            video.play().catch(e => console.warn('내 비디오 자동재생 실패:', e));
        }

        // 선생님 스트림이 이미 존재하면 재생 시도
        if (this.state.managerId && this.state.isWebRTCReady) {
            this.playStream(this.state.managerId);
        }
    }

    onNewStreamAvailable(obj) {
        // 선생님 스트림인지 확인
        const isManager = obj.streamId.startsWith('M') || obj.streamId === this.state.managerId;
        if (isManager) {
            this.playVideo(obj);
        }
    }

    onUpdatedStats(obj) {
        const {fractionLost, currentRoundTripTime, streamId} = obj;
        if (fractionLost > 0.05) console.warn(`[네트워크 경고] ${streamId}: 패킷 손실 ${(fractionLost * 100).toFixed(2)}%`);
        if (currentRoundTripTime > 0.3) console.warn(`[네트워크 경고] ${streamId}: 지연 시간 ${Math.round(currentRoundTripTime * 1000)}ms`);
    }

    onPublishStarted(obj) {
        this.state.publishRetryCount = 0; // 성공 시 카운터 초기화
        this.adaptor.enableStats(obj.streamId, 10000);
    }

    onPlayStarted(obj) {
        this.state.playingStreamIds.add(obj.streamId);
        this.state.retryCount = 0; // 성공 시 카운터 초기화
        if (obj.streamId === this.state.managerId || obj.streamId.startsWith('M')) {
            this.adaptor.enableStats(obj.streamId, 10000);
        }
    }

    onPlayFinished(obj) {
        this.state.playingStreamIds.delete(obj.streamId);
    }

    onRoomInformation(obj) {
        if (!obj.streams) return;

        // 선생님 접속 여부
        const isTeacherIn = obj.streams.some(streamId => {
            if (!streamId) {
                return false;
            } else {
                return (this.state.managerId && streamId === this.state.managerId) || streamId.startsWith('M');
            }
        });

        // 상담 요청 버튼 UI
        this.updateClassTalkButton(isTeacherIn);

        // 스트림 처리 분기
        if (isTeacherIn) {
            // 재생
            const teacherStreamId = obj.streams.find(str => str.startsWith('M') || str === this.state.managerId);
            this.playStream(teacherStreamId);
        } else {
            // 정지
            if (this.state.managerId && this.state.playingStreamIds.has(this.state.managerId)) {
                console.log("선생님 퇴장 감지");
                this.adaptor.stop(this.state.managerId);
                this.state.playingStreamIds.delete(this.state.managerId);
            }
        }
    }

    onScreenShareStopped() {
        this.state.isScreenSharing = false;
        const $btn = $('#screenShareBtn');
        $btn.removeClass('share_mod');
        if (!this.state.oneChatRoomId) {
            $btn.removeClass('active');
        }
    }

    onConnectionClosed() {
        this.state.isWebRTCReady = false;
        this.state.playingStreamIds.clear();
        this.clearTimers();
    }

    handleWebRTCError(error, message) {
        if (error.indexOf('already_playing') !== -1) return;

        const errorLogMap = {
            'WebSocketNotConnected': '미디어 서버 연결이 끊어졌습니다.',
            'ScreenSharePermissionDenied': '화면 공유 권한이 거부되었습니다.',
            'no_stream_exist': '요청한 스트림이 존재하지 않습니다.'
        };
        const description = errorLogMap[error] || error;
        console.error(`[WebRTC 오류] ${description}`, message);

        if (error.indexOf('no_stream_exist') !== -1) {
            this.handleNoStreamError(message);
        } else if (error.indexOf('publishTimeoutError') !== -1) {
            this.handlePublishTimeoutError();
        } else if (error.indexOf('ScreenSharePermissionDenied') !== -1) {
            this.toggleScreenShare(false);
        } else if (error.indexOf('streamIdInUse') !== -1) {
            this.deleteBroadcastsUserAPI();
        }
    }

    handleNoStreamError(message) {
        const failedStreamId = message ? message.streamId : '';
        if (failedStreamId) this.state.playingStreamIds.delete(failedStreamId);

        // 선생님 스트림이 없을 경우 재시도
        if (failedStreamId && failedStreamId === this.state.managerId) {
            if (this.state.retryCount < WEBRTC_CONSTANTS.MAX_RETRY_COUNT) {
                console.warn(`선생님 스트림 준비 안됨. 재시도 중... (${this.state.retryCount + 1}/${WEBRTC_CONSTANTS.MAX_RETRY_COUNT})`);
                this.state.retryCount++;
                setTimeout(() => {
                    if (this.state.isRoomJoined && this.state.isWebRTCReady) {
                        this.playStream(this.state.managerId);
                    }
                }, WEBRTC_CONSTANTS.RETRY_DELAY_MS);
            } else {
                console.warn("선생님 스트림 연결 최대 재시도 횟수 초과.");
            }
        }
    }

    handlePublishTimeoutError() {
        if (this.state.publishRetryCount < WEBRTC_CONSTANTS.MAX_PUBLISH_RETRY) {
            this.state.publishRetryCount++;
            console.warn(`방송 송출 실패. 재시도 중... (${this.state.publishRetryCount}/${WEBRTC_CONSTANTS.MAX_PUBLISH_RETRY})`);
            setTimeout(() => {
                if (this.state.isRoomJoined) this.adaptor.publish(this.state.userId);
            }, WEBRTC_CONSTANTS.PUBLISH_DELAY_MS);
        } else {
            console.error("방송 송출에 반복적으로 실패했습니다. 네트워크 상태를 확인해주세요.");
            //modalEvent.danger('송출 오류', '방송 송출에 실패했습니다. 네트워크 상태를 확인해주세요.');
        }
    }

    handleIceConnectionStateChange(obj) {
        const {state, streamId} = obj;

        switch (state) {
            case 'checking':
                console.log("[ICE 상태] 연결 확인 중...");
                break;
            case 'connected':
                console.log("[ICE 상태] 연결 성공");
                break;
            case 'disconnected':
                console.warn("[ICE 상태] 연결 끊김");
                break;
            case 'failed':
                console.error("[ICE 상태] 연결 실패");
                break;
        }

        // 선생님 연결이 끊긴 경우
        if (streamId === this.state.managerId) {
            if (['disconnected', 'failed', 'closed'].includes(state)) {
                console.warn(`선생님 연결 상태 이상(${state}). 재연결 시도...`);
                this.state.playingStreamIds.delete(streamId);
                this.adaptor.stop(streamId);

                // 재연결
                setTimeout(() => {
                    if (this.state.isRoomJoined) this.playStream(streamId);
                }, WEBRTC_CONSTANTS.RETRY_DELAY_MS);
            }
        }
    }

    startTimers(streamId) {
        // 기존 타이머 클리어 (메모리 누수 방지)
        this.clearTimers();

        this.state.timers.roomInfo = setInterval(() => {
            if (this.state.isWebRTCReady) {
                this.adaptor.getRoomInfo(this.state.chatClassDetailId, streamId);
            }
        }, WEBRTC_CONSTANTS.ROOM_INFO_INTERVAL_MS);

        this.state.timers.roomSync = setInterval(() => {
            this.selectListRoomBroadcastsUserAPI();
        }, WEBRTC_CONSTANTS.ROOM_SYNC_INTERVAL_MS);
    }

    playStream(streamId) {
        if (!this.state.playingStreamIds.has(streamId)) {
            this.adaptor.play(streamId, '', this.state.chatClassDetailId);
            this.state.playingStreamIds.add(streamId);
        }
    }

    playVideo(obj) {
        if (obj && obj.stream) {
            const videoElement = document.getElementById('remoteVideo');
            if (videoElement && videoElement.srcObject !== obj.stream) {
                videoElement.srcObject = obj.stream;
                videoElement.play().catch(e => {
                    console.warn("선생님 비디오 자동재생 실패 (음소거 후 재시도):", e);
                    videoElement.muted = true;
                    videoElement.play();
                });
            }
        }
    }

    toggleScreenShare(isEnable) {
        const streamId = this.state.userId;
        const $btn = $('#screenShareBtn');

        if (isEnable) {
            this.adaptor.switchDesktopCaptureWithCamera(streamId);
            this.state.isScreenSharing = true;
            $btn.addClass('active share_mod');
        } else {
            this.adaptor.switchVideoCameraCapture(streamId);
            this.state.isScreenSharing = false;
            $btn.removeClass('share_mod');
            if (!this.state.oneChatRoomId) $btn.removeClass('active');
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

    insertClassUserRelation() {
        return new Promise((resolve, reject) => {
            const formData = new FormData();
            formData.append('chatClassId', this.state.chatClassId);
            formData.append('chatClassDetailId', this.state.chatClassDetailId);

            $.ajax({
                url: encodeURI('/webclassuserrelation/insertClassUserRelation.do'),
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
                        this.updateUserInfo(data);
                        resolve(data);
                    } else {
                        //modalEvent.danger('등록 오류', data.msgDesc);
                        reject(data.msgDesc);
                    }
                },
                error: () => reject()
            });
        });
    }

    updateUserInfo(data) {
        $('#chatClassUserRelationId').val(data.chatClassUserRelationId);
        $('#sbUserId').val(data.sbUserId);
        $('#streamId').val(data.sbUserId);
        $('#userName').val(data.userName);
        $('#type').val(data.type);
        $('#enterDate').val(data.enterDate);
        $('#orgSeconds').val(data.orgSeconds);
        $('.userName').text(data.userName);
        $('#classSubTitle').html(`<b>${data.userName}</b>의 학습방`);

        this.state.userId = data.sbUserId;
        this.state.userName = data.userName;

        if (typeof fn_studyTimeInterval === 'function') {
            window.orgSeconds = parseInt(data.orgSeconds);
            window.studyTimeInterval = setInterval(fn_studyTimeInterval, 1000);
        }
    }

    createSocketClass() {
        if (this.stompClient) this.stompClient.disconnect();

        const socket = new SockJS(fn_url() + '/chat');
        this.stompClient = Stomp.over(socket);
        const headers = {userId: this.state.userId, roomId: this.state.chatClassDetailId, type: 'U'};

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
            'userId': this.state.userId,
            'userName': this.state.userName,
            'type': $('#type').val(),
            'enterDate': $('#enterDate').val(),
            'grade': $('#grade').val(),
            'koreanLevelName': $('#koreanLevelName').val(),
            'mathematicsLevelName': $('#mathematicsLevelName').val(),
            'englishLevelName': $('#englishLevelName').val(),
            'chatClassUserRelationId': $('#chatClassUserRelationId').val(),
            'wsUrl': wsUrl
        };
        this.stompClient.send('/app/chat/enterRoom', {}, JSON.stringify(payload));
    }

    handleSocketMessage(message) {
        const jsonMessage = JSON.parse(message.body);
        switch (jsonMessage.msgType) {
            case 'ENTER':
                this.handleSocketEnter(jsonMessage);
                break;
            case 'LEAVE':
                this.handleSocketLeave(jsonMessage);
                break;
            case 'CONTROL':
                this.handleSocketControl(jsonMessage);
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
        if (msg.chatType === 'ONE' && msg.newRoomId) {
            const strArr = msg.newRoomId.split('_');
            if (this.state.userId === strArr[2]) this.joinOneToOneChat(msg.newRoomId);
        } else if (msg.chatType === 'ALL' && msg.classUserRelationList) {
            const rows = msg.classUserRelationList;
            for (const row of rows) {
                if (row.userId.startsWith('M') && row.roomId === this.state.chatClassDetailId) {
                    this.state.managerId = row.userId;
                    $('#sbManagerId').val(row.userId);
                    $('.managerName').text(row.userName);
                    if (this.state.isWebRTCReady) this.playStream(this.state.managerId);
                    break;
                }
            }
        }
    }

    handleSocketLeave(msg) {
        if (msg.chatType === 'ALL' && msg.type === 'M') {
            const managerId = msg.userId;
            $('#sbManagerId').val('');
            $('.managerName').text('-');
            if (this.state.isWebRTCReady) {
                this.adaptor.stop(managerId);
                this.state.playingStreamIds.delete(managerId);
            }
            if (this.state.oneChatRoomId && this.state.oneChatRoomId.includes(managerId)) {
                this.leaveOneToOneChat();
            }
        } else if (msg.chatType === 'ONE') {
            this.closeOneToOneChatUI();
        }
    }

    handleSocketControl(msg) {
        const contentArr = msg.content.split('/');
        if (contentArr[0] === 'MIC') this.controlMic(contentArr[1]);
        else if (contentArr[0] === 'VIDEO_VOLUME') this.controlVideoVolume(contentArr[1], 'remoteVideo');
    }

    joinOneToOneChat(roomId) {
        this.state.isChatting = true;

        this.state.oneChatRoomId = roomId;
        $('#chattingOneRoomId').val(roomId);
        $('#oneChattingList').empty();
        this.stompClient.subscribe('/topic/rooms/' + roomId, (msg) => this.handleSocketMessage(msg));

        const messageData = JSON.stringify({
            'roomId': roomId,
            'userId': this.state.userId,
            'msgType': 'ENTER',
            'chatType': 'ONE',
            'chatSessionId': this.state.chatSessionId,
            'content': '',
            'newRoomId': ''
        });
        this.stompClient.send('/app/chat/enterRoom', {}, messageData);

        $('.chat_box').addClass('chat_start').show();
        $('#classTalkBtn').hide();
        $(".manager, .student").addClass("active");
        $("#screenShareBtn").addClass("active");
        this.selectListClassTalkContent();
        this.controlVideoVolume('unmute', 'remoteVideo');
        this.controlMic('unmute');
    }

    leaveOneToOneChat() {
        const managerId = this.state.managerId || $('#sbManagerId').val();
        const roomId = this.state.oneChatRoomId;
        const messageData = JSON.stringify({
            'roomId': roomId,
            'userId': managerId,
            'msgType': 'LEAVE',
            'chatType': 'ONE',
            'newRoomId': roomId,
            'sendId': managerId,
            'receiveId': this.state.userId
        });
        this.stompClient.send('/app/chat/leaveRoom', {}, messageData);
    }

    closeOneToOneChatUI() {
        this.state.isChatting = false;

        this.controlVideoVolume('mute', 'remoteVideo');
        this.controlMic('mute');
        $('.chat_box').removeClass('chat_start').hide();
        $('#classTalkBtn').removeClass('active').show();
        $(".manager, .student").removeClass("active");
        if (!this.state.isScreenSharing) $('#screenShareBtn').removeClass('active');
        this.state.oneChatRoomId = '';
    }

    deleteBroadcastsUserAPI() {
        const formData = new FormData();
        formData.append('roomId', this.state.chatClassDetailId);
        formData.append('userId', this.state.userId);
        $.ajax({
            url: encodeURI('/webrtcapiutil/deleteBroadcastsUser.do'),
            data: formData,
            processData: false,
            contentType: false,
            type: 'POST',
            beforeSend: (xhr) => xhr.setRequestHeader('token', sessionStorage.getItem('token'))
        });
    }

    selectListRoomBroadcastsUserAPI() {
        if (!this.state.isWebRTCReady) return;
        const formData = new FormData();
        formData.append('roomId', this.state.chatClassDetailId);
        formData.append('sbUserId', this.state.userId);

        $.ajax({
            url: encodeURI('/webrtcapiutil/selectListRoomBroadcastsUser.do'),
            data: formData,
            dataType: 'json',
            processData: false,
            contentType: false,
            type: 'POST',
            beforeSend: (xhr) => xhr.setRequestHeader('token', sessionStorage.getItem('token')),
            success: (data) => {
                if (data.msgCode === '0' && data.rows && data.rows2) {
                    const roomData = data.rows;
                    const streamIdList = data.rows2[0].streamIdList;
                    const streamId = this.state.userId;

                    let needsJoin = true;
                    // 방에 이미 참여 중인지 확인
                    if (roomData.length > 0) {
                        for (const room of roomData) {
                            if (room.roomId == this.state.chatClassDetailId) {
                                // 현재 내 스트림 ID가 방 목록에 포함되어 있다면, 이미 참여 중인 것으로 간주
                                if (room.roomStreamList.includes(streamId)) {
                                    needsJoin = false;
                                }
                                break;
                            }
                        }
                    }

                    // 만약 API 상에는 없는데(streamIdList 미포함), 로컬에서는 참여 중이라 판단되면
                    // 불일치가 발생한 것이므로 재참여 시도
                    if (needsJoin && !streamIdList.includes(streamId)) {
                        console.log("[재동기화] 방 목록에 내 스트림이 없어 재참여를 시도합니다.");
                        this.adaptor.joinRoom(this.state.chatClassDetailId, streamId, 'legacy');
                    }
                }
            }
        });
    }


    selectListClassTalkContent() {
        const formData = new FormData();
        formData.append('sbUserId', this.state.userId);
        formData.append('start', 0);
        formData.append('limit', 10);
        formData.append('type', 'ONE');
        formData.append('userType', 'U');
        $.ajax({
            url: encodeURI('/webclasstalkcontent/selectListClassTalkContent.do'),
            data: formData,
            dataType: 'json',
            processData: false,
            contentType: false,
            type: 'POST',
            beforeSend: (xhr) => xhr.setRequestHeader('token', sessionStorage.getItem('token')),
            success: (data) => {
                if (data.msgCode === '0' && data.rows.length > 0) {
                    let listHTML = '';
                    for (const row of data.rows) {
                        if (this.state.userId == row.sendId) {
                            listHTML += `<div class='me_box'><p class='speech_bubble'>${row.content}</p></div>`;
                        } else {
                            listHTML += `<div class='you_box'><p class='student_name'>${row.managerName}</p><p class='speech_bubble'>${row.content}</p></div>`;
                        }
                    }
                    $('#oneChattingList').html(listHTML);
                    $('#oneChattingList').scrollTop($('#oneChattingList')[0].scrollHeight);
                }
            }
        });
    }

    bindEvents() {
        $('button#screenShareBtn').on('click', (e) => {
            if (this.state.isScreenSharing) {
                this.toggleScreenShare(false);
            } else {
                this.toggleScreenShare(true);
            }
        });

        $('button#vacancyBtn').on('click', (e) => {
            modalEvent.vacancy(null);
        });

        $('button#classTalkBtn').on('click', (e) => {
            const $btn = $(e.currentTarget);
            if ($btn.hasClass('active')) {
                this.deleteClassTalkRequest();
            } else {
                this.insertClassTalkRequest();
            }
            $btn.toggleClass('active');
        });

        $('button#sendClassTalkBtn').on('click', () => this.sendClassTalkMessage());

        $('input#chattingOneContent').on('keydown', (e) => {
            if (e.keyCode === 13) {
                this.sendClassTalkMessage();
            }
        });

        $(window).focus(() => {
            if (this.state.isRoomJoined) {
                $.post('/webclassuserrelation/selectClassUserRelationEndYnCheck.do', (data) => {
                    if (data.endYn === 'Y') {
                        fn_logout();
                    }
                });
            }
        });

        window.addEventListener('beforeunload', () => {
            if (this.state.isWebRTCReady && this.state.isRoomJoined) {
                this.adaptor.leave(this.state.userId);
            }
        });
    }

    insertClassTalkRequest() {
        if (!this.state.managerId && !$('#sbManagerId').val()) {
            modalEvent.warning('', '현재 상담요청을 할 수 없습니다 (선생님 부재중).');
            return;
        }
        const payload = {
            'roomId': this.state.chatClassDetailId,
            'msgType': 'ENTER',
            'chatType': 'TALK',
            'chatSessionId': this.state.chatSessionId,
            'userId': this.state.userId,
            'userName': this.state.userName,
            'type': $('#type').val(),
            'enterDate': $('#enterDate').val()
        };
        this.stompClient.send('/app/chat/enterRoom', {}, JSON.stringify(payload));
    }

    deleteClassTalkRequest() {
        const payload = {
            'roomId': this.state.chatClassDetailId,
            'msgType': 'LEAVE',
            'chatType': 'TALK',
            'chatSessionId': this.state.chatSessionId,
            'userId': this.state.userId,
            'userName': this.state.userName,
            'type': $('#type').val()
        };
        this.stompClient.send('/app/chat/leaveRoom', {}, JSON.stringify(payload));
        $('.chat_box').removeClass('chat_start').hide();
        $('#classTalkBtn').show();
    }

    sendClassTalkMessage() {
        const content = $('#chattingOneContent').val();
        if (!content) return;
        const payload = {
            'roomId': this.state.oneChatRoomId,
            'userId': this.state.userId,
            'userName': this.state.userName,
            'msgType': 'MESSAGE',
            'chatType': 'ONE',
            'chatSessionId': this.state.chatSessionId,
            'content': content,
            'receiveId': this.state.managerId || $('#sbManagerId').val()
        };
        this.stompClient.send('/app/chat/' + this.state.oneChatRoomId + '/sendMessage', {}, JSON.stringify(payload));
        $('#chattingOneContent').val('');
    }

    renderChatMessage(msg) {
        const listId = (msg.chatType === 'ALL') ? '#allChattingList' : '#oneChattingList';
        if (msg.chatType === 'ONE' && this.state.oneChatRoomId !== msg.roomId) return;

        let msgHTML = '';
        if (this.state.userId === msg.userId) {
            msgHTML = `<div class='me_box'><p class='speech_bubble'>${msg.content}</p></div>`;
        } else {
            const name = (msg.chatType === 'ALL') ? msg.userId : msg.userName;
            msgHTML = `<div class='you_box'><p class='student_name'>${name}</p><p class='speech_bubble'>${msg.content}</p></div>`;
        }
        $(listId).append(msgHTML);
        $(listId).scrollTop($(listId)[0].scrollHeight);
    }

    updateClassTalkButton(isTeacherIn) {
        if (this.state.isChatting) {
            return;
        }

        const isTalkVisible = $('#classTalkBtn').is(':visible');

        if (isTeacherIn) {
            // 선생님 O 현재 상담 버튼 안 보일 때
            if (!isTalkVisible) {
                $('#vacancyBtn').hide();
                $('#classTalkBtn').fadeIn(200);
                console.log("UI 업데이트: 선생님 입장 -> 상담 버튼 활성화");
            }
        } else {
            // 선생님 X 현재 상담 버튼 보일 때
            if (isTalkVisible) {
                $('#classTalkBtn').hide();
                $('#vacancyBtn').fadeIn(200);
                console.log("UI 업데이트: 선생님 퇴장 -> 부재중 버튼 활성화");
            }
        }
    }
}

export function initWebRTCUser(params) {
    $(function () {
        new UserClassroom(params);
    });
}