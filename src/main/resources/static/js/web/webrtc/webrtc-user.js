import { WebRTCAdaptor } from "/js/web/webrtc/webrtc_adaptor.js"

class UserClassroom {
    constructor(params) {
        this.params = params;

        // 상태 변수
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
            retryCount: 0,

            // 재생 중인 스트림 목록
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
        console.log('UserClassroom init');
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
        const mediaConstraints = { video: true, audio: true };
        const sdpConstraints = { OfferToReceiveAudio: true, OfferToReceiveVideo: true };
        const websocketURL = 'wss://ams-edge-semhago-01.bbidc-cdn.com/semhago/websocket';
        const iceServers = [
            { 'urls': 'turn:ams-edge-semhago-01.bbidc-cdn.com:3478', 'username': 'antmedia', 'credential': 'antmedia1234' },
            { 'urls': 'stun:stun.l.google.com:19302' }
        ];

        this.adaptor = new WebRTCAdaptor({
            websocket_url: websocketURL,
            mediaConstraints: mediaConstraints,
            peerconnection_config: { 'iceServers': iceServers },
            sdp_constraints: sdpConstraints,
            localVideoId: 'localVideo',
            isPlayMode: false,
            debug: true,
            bandwidth: 300,
            callback: (info, obj) => this.handleWebRTCCallback(info, obj),
            callbackError: (error, message) => this.handleWebRTCError(error, message)
        });
    }

    handleWebRTCCallback(info, obj) {
        // console.log(`[WebRTC Event] ${info}`, obj);

        switch (info) {
            case 'initialized':
                this.state.isWebRTCReady = true;
                this.adaptor.joinRoom(this.state.chatClassDetailId, this.state.userId, 'legacy');
                break;

            case 'joinedTheRoom':
                this.handleJoinedTheRoom(obj);
                break;

            case 'newStreamAvailable':
                this.handleNewStream(obj);
                break;

            case 'updated_stats':
                this.handleNetworkStats(obj);
                break;

            case 'publish_started':
                this.adaptor.enableStats(obj.streamId, 10000);
                break;

            case 'play_started':
                this.state.playingStreamIds.add(obj.streamId);
                this.state.retryCount = 0;
                if (obj.streamId === this.state.managerId || obj.streamId.startsWith('M')) {
                    this.adaptor.enableStats(obj.streamId, 10000);
                }
                break;

            case 'play_finished':
                this.state.playingStreamIds.delete(obj.streamId);
                break;

            case 'roomInformation':
                this.handleRoomInformation(obj);
                break;

            case 'ice_connection_state_changed':
                // 연결 상태 모니터링 (새로고침 감지용)
                this.handleIceConnectionStateChange(obj);
                break;

            case 'screen_share_stopped':
                this.state.isScreenSharing = false;
                const $btn = $('#screenShareBtn');

                // 공유 모드 클래스는 무조건 제거
                $btn.removeClass('share_mod');

                // 상담 중(oneChatRoomId가 없을 때)이 아니라면 active도 제거
                if (!this.state.oneChatRoomId) {
                    $btn.removeClass('active');
                }
                break;

            case 'leavedFromRoom':
            case 'closed':
                this.state.isWebRTCReady = false;
                this.state.playingStreamIds.clear();
                this.clearTimers();
                break;
        }
    }

    handleWebRTCError(error, message) {
        if (error.indexOf('already_playing') !== -1) return; // 무시

        const errorMap = {
            'WebSocketNotConnected': 'Server connection lost.',
            'ScreenSharePermissionDenied': 'Screen sharing permission was denied by the user.',
            'already_playing': 'Stream is already playing.',
            'no_stream_exist': 'The requested stream does not exist.'
        };

        const friendlyMessage = errorMap[error] || 'An unknown error occurred.';
        console.error(`[WebRTC Error Detail] Code : ${error}, Message : ${friendlyMessage}`, message);

        if (error.indexOf('no_stream_exist') !== -1) {
            const failedStreamId = message ? message.streamId : '';
            if (failedStreamId) this.state.playingStreamIds.delete(failedStreamId);

            if (failedStreamId && failedStreamId === this.state.managerId) {
                if (this.state.retryCount < 10) {
                    console.warn(`Teacher stream not ready. Retrying... (${this.state.retryCount})`);
                    this.state.retryCount++;
                    setTimeout(() => {
                        if (this.state.isRoomJoined && this.state.isWebRTCReady) {
                            this.playStream(this.state.managerId);
                        }
                    }, 3000);
                }
            }
        } else if (error.indexOf('publishTimeoutError') !== -1) {
            setTimeout(() => {
                if (this.state.isRoomJoined) this.adaptor.publish(this.state.userId);
            }, 2000);
        } else if (error.indexOf('ScreenSharePermissionDenied') !== -1) {
            this.toggleScreenShare(false);
        } else if (error.indexOf('streamIdInUse') !== -1) {
            this.deleteBroadcastsUserAPI();
        }
    }

    handleIceConnectionStateChange(obj) {
        const { state, streamId } = obj;

        switch (state) {
            case 'checking':
                console.log("[WebRTC State] Attempting to connect...");
                break;
            case 'connected':
                console.log("[WebRTC State] Connection established successfully");
                break;
            case 'disconnected':
                console.error("[WebRTC State] Connection lost temporarily");
                break;
            case 'failed':
                console.error("[WebRTC State] Connection failed.");
                break;
        }

        // 선생님 연결이 끊긴 경우
        if (streamId === this.state.managerId) {
            if (state === 'disconnected' || state === 'failed' || state === 'closed') {
                // 재연결 시도
                console.warn("Teacher connection lost. Retrying...");
                this.state.playingStreamIds.delete(streamId);

                // 기존 연결 정리 후 재시도
                this.adaptor.stop(streamId);

                setTimeout(() => {
                    if (this.state.isRoomJoined) this.playStream(streamId);
                }, 3000);
            }
        }
    }

    handleJoinedTheRoom(obj) {
        this.state.isRoomJoined = true;
        const streamId = obj.streamId;

        // 송출 시작
        this.adaptor.publish(streamId);

        this.controlMic('mute');
        this.controlVideoVolume('mute', 'localVideo');
        this.controlVideoVolume('mute', 'remoteVideo');

        this.state.timers.roomInfo = setInterval(() => {
            if (this.state.isWebRTCReady) {
                this.adaptor.getRoomInfo(this.state.chatClassDetailId, streamId);
            }
        }, 5000); // 상태 갱신 5s

        if (!this.state.timers.roomSync) {
            this.state.timers.roomSync = setInterval(() => this.selectListRoomBroadcastsUserAPI(), 10000);
        }

        const video = document.getElementById('localVideo');
        if (video) {
            video.muted = true;
            video.play().catch(e => console.log('Local video play warning:', e));
        }

        // 선생님 스트림 재생 시도
        if (this.state.managerId && this.state.isWebRTCReady) {
            this.playStream(this.state.managerId);
        }
    }

    handleNewStream(obj) {
        // 이미 playingStreamIds에서 관리하므로 중복 체크는 playStream 내부에서 수행
        const isManager = obj.streamId.startsWith('M') || obj.streamId === this.state.managerId;
        if (isManager) {
            this.playVideo(obj); // DOM 연결
        }
    }

    handleRoomInformation(obj) {
        if (!obj.streams) return;

        // 새로운 스트림 재생
        for (const str of obj.streams) {
            const isManager = str.startsWith('M') || str === this.state.managerId;
            if (isManager) {
                this.playStream(str);
            }
        }

        // 없어진 스트림 처리
        // 선생님이 새로고침하면 기존 스트림ID는 사라지고 새 스트림ID로 들어올 수도 있음 - 보통은 ID 유지됨
        if (this.state.managerId && !obj.streams.includes(this.state.managerId)) {
            // 방 정보에 선생님이 없다면 나간 것으로 간주
            // 잠깐 끊긴 걸수도 있으므로 playingStreamIds에서만 제거
            if (this.state.playingStreamIds.has(this.state.managerId)) {
                console.log("Teacher stream missing in room info.");
                this.adaptor.stop(this.state.managerId);
                this.state.playingStreamIds.delete(this.state.managerId);
            }
        }
    }

    handleNetworkStats(obj) {
        const { videoBitrate, fractionLost, currentRoundTripTime, streamId } = obj;

        // 패킷 손실이 5% 이상일 때 (인터넷 불안정)
        if (fractionLost > 0.05) {
            console.warn(`[Network Warning] ${streamId}: High packet loss detected (${(fractionLost * 100).toFixed(2)}%)`);
        }

        // 지연 시간(Ping)이 300ms 이상일 때 (느린 연결)
        if (currentRoundTripTime > 0.3) {
            console.warn(`[Network Warning] ${streamId}: High latency(Ping) detected (${Math.round(currentRoundTripTime * 1000)}ms)`);
        }

        // 비트레이트가 너무 낮을 때 (화질 저하 원인)
        if (videoBitrate < 100) {
            console.warn(`[Network Warning] ${streamId}: Low bitrate (${videoBitrate}kbps)`);
        }
    }

    playStream(streamId) {
        if (!this.state.playingStreamIds.has(streamId)) {
            // console.log(`Requesting play for ${streamId}`);
            this.adaptor.play(streamId, '', this.state.chatClassDetailId);
            this.state.playingStreamIds.add(streamId);
        }
    }

    playVideo(obj) {
        if (obj && obj.stream) {
            const videoElement = document.getElementById('remoteVideo');
            if (videoElement) {
                if (videoElement.srcObject !== obj.stream) {
                    videoElement.srcObject = obj.stream;
                    videoElement.play().catch(e => {
                        console.error("Autoplay blocked:", e);
                        videoElement.muted = true;
                        videoElement.play();
                    });
                }
            }
        }
    }

    toggleScreenShare(isEnable) {
        const streamId = this.state.userId;
        const $btn = $('#screenShareBtn');

        if (isEnable) {
            this.adaptor.switchDesktopCaptureWithCamera(streamId);
            this.state.isScreenSharing = true;

            // 공유 시작: active와 share_mod 둘 다 추가
            $btn.addClass('active share_mod');
        } else {
            this.adaptor.switchVideoCameraCapture(streamId);
            this.state.isScreenSharing = false;

            // 공유 중지: share_mod는 무조건 제거
            $btn.removeClass('share_mod');

            // 상담 중(oneChatRoomId가 있을 때)이 아니라면 active도 제거
            if (!this.state.oneChatRoomId) {
                $btn.removeClass('active');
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
        if (type === 'mute') {
            video.muted = true;
            video.volume = 0.00;
        } else if (type === 'unmute') {
            video.muted = false;
            video.volume = 1.00;
        }
    }

    clearTimers() {
        if (this.state.timers.roomInfo) clearInterval(this.state.timers.roomInfo);
        if (this.state.timers.roomSync) clearInterval(this.state.timers.roomSync);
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
                    //$('.loading-image-layer').show();
                },
                success: (data) => {
                    if (data.msgCode === '0') {
                        this.updateUserInfo(data);
                        resolve(data);
                    } else {
                        modalEvent.danger('등록 오류', data.msgDesc);
                        reject(data.msgDesc);
                    }
                },
                error: () => reject(),
                //complete: () => $('.loading-image-layer').hide()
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
        const headers = { userId: this.state.userId, roomId: this.state.chatClassDetailId, type: 'U' };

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
            case 'ENTER': this.handleSocketEnter(jsonMessage); break;
            case 'LEAVE': this.handleSocketLeave(jsonMessage); break;
            case 'CONTROL': this.handleSocketControl(jsonMessage); break;
            case 'DISCONNECT':
                if (jsonMessage.chatType === 'ONE' && this.state.chatSessionId === jsonMessage.disconnectSessionId) fn_logout();
                break;
            default: this.renderChatMessage(jsonMessage); break;
        }
    }

    handleSocketEnter(msg) {
        if (msg.chatType === 'ONE' && msg.newRoomId) {
            const strArr = msg.newRoomId.split('_');
            if (this.state.userId === strArr[2]) this.joinOneToOneChat(msg.newRoomId);
        } else if (msg.chatType === 'ALL' && msg.classUserRelationList) {
            const rows = msg.classUserRelationList;
            for (const row of rows) {
                console.log(row)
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

        this.controlVideoVolume('unmute', 'remoteVideo'); // 선생님 소리 켜기
        this.controlMic('unmute');                        // 내 마이크 켜기

        if (this.state.isWebRTCReady) {
            this.adaptor.changeBandwidth(400, this.state.userId);
        }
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
        this.controlVideoVolume('mute', 'remoteVideo');
        this.controlMic('mute');
        $('.chat_box').removeClass('chat_start').hide();
        $('#classTalkBtn').removeClass('active').show();
        $(".manager, .student").removeClass("active");

        // 화면 공유 중이 아닐 때만 버튼의 active 제거
        if (!this.state.isScreenSharing) {
            $('#screenShareBtn').removeClass('active');
        }

        if (this.state.isWebRTCReady) this.adaptor.changeBandwidth(300, this.state.userId);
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
                    if (roomData.length > 0) {
                        for (const room of roomData) {
                            if (room.roomId == this.state.chatClassDetailId) {
                                if (!room.roomStreamList.includes(streamId)) {
                                    this.adaptor.joinRoom(this.state.chatClassDetailId, streamId, 'legacy');
                                    needsJoin = false;
                                }
                                break;
                            }
                        }
                    }
                    if (needsJoin && !streamIdList.includes(streamId)) {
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
            // 클래스 유무가 아니라 실제 공유 상태(state)로 판단
            if (this.state.isScreenSharing) {
                this.toggleScreenShare(false);
            } else {
                this.toggleScreenShare(true);
            }
        });

        $('button#classTalkBtn').on('click', (e) => {
            const $btn = $(e.currentTarget);
            if ($btn.hasClass('active')) this.deleteClassTalkRequest();
            else this.insertClassTalkRequest();
            $btn.toggleClass('active');
        });

        $('button#sendClassTalkBtn').on('click', () => this.sendClassTalkMessage());
        $('input#chattingOneContent').on('keydown', (e) => {
            if (e.keyCode === 13) this.sendClassTalkMessage();
        });

        $(window).focus(() => {
            if (this.state.isRoomJoined) {
                $.post('/webclassuserrelation/selectClassUserRelationEndYnCheck.do', (data) => {
                    if (data.endYn === 'Y') fn_logout();
                });
            }
        });

        // 새로고침/종료 시 즉시 퇴장 처리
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
}

export function initWebRTCUser(params) {
    $(function () {
        new UserClassroom(params);
    });
}