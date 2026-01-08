import { WebRTCAdaptor } from "/js/web/webrtc/webrtc_adaptor.js"

class ManagerClassroom {
    constructor(params) {
        this.params = params;

        // 상태 변수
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

            // 재생 중인 스트림 목록
            playingStreamIds: new Set(),

            // API 중복 호출 방지 플래그
            deleteBroadcastsUserAPIFlag: false,

            timers: {
                roomInfo: null,
                roomSync: null
            }
        };

        this.adaptor = null;
        this.stompClient = null;

        this.sounds = {
            enter: new Audio('/audio/enter.mp3'),   // 학생 입장음
            request: new Audio('/audio/request.mp3') // 상담 요청 알림음
        };

        this.init();
    }

    async init() {
        console.log('ManagerClassroom init');
        try {
            await this.checkMediaDevice();
            await this.insertClassManagerRelation();
            this.initWebRTC();
            this.createSocketClass();
            this.bindEvents();
        } catch (e) {
            console.error('초기화 중 오류 발생:', e);
            modalEvent.danger('입장 오류', '수업 입장에 실패했습니다.');
        }
    }

    async checkMediaDevice() {
        try {
            const devices = await navigator.mediaDevices.enumerateDevices();
            const hasVideoInput = devices.some(device => device.kind === 'videoinput');
            const hasAudioInput = devices.some(device => device.kind === 'audioinput');

            if (!hasVideoInput) {
                console.error("[Device Error] No camera detected.");
            }
            if (!hasAudioInput) {
                console.warn("[Device Warning] No microphone detected.");
            }
        } catch (err) {
            console.error("[Device Error] Failed to access media devices:", err);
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
            debug: false,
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
                this.adaptor.joinRoom(this.state.chatClassDetailId, this.state.managerId, 'legacy');
                break;

            case 'joinedTheRoom':
                this.handleJoinedTheRoom(obj);
                break;

            case 'newStreamAvailable':
                this.handleNewStream(obj);
                break;

            case 'publish_started':
                this.adaptor.enableStats(obj.streamId, 10000);
                break;

            case 'play_started':
                this.adaptor.enableStats(obj.streamId, 10000);
                this.state.playingStreamIds.add(obj.streamId);
                break;

            case 'play_finished':
                this.state.playingStreamIds.delete(obj.streamId);
                break;

            case 'roomInformation':
                this.handleRoomInformation(obj);
                break;

            case 'updated_stats':
                this.handleUpdatedStats(obj);
                break;

            case 'ice_connection_state_changed':
                // 연결 상태 모니터링 (학생 새로고침/종료 감지)
                this.handleIceConnectionStateChange(obj);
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

        const errorLogMap = {
            'publishTimeoutError': 'Failed to start broadcasting (Publish Timeout). Check your firewall.',
            'WebSocketNotConnected': 'Lost connection to the Media Server (WebSocket).',
            'streamIdInUse': 'The Stream ID is already in use. Attempting to clear session...',
            'no_stream_exist': 'Requested student stream does not exist on the server.',
            'data_store_not_available': 'Media Server storage is unavailable.'
        };

        const description = errorLogMap[error] || 'An unexpected WebRTC error occurred.';
        console.error(`[WebRTC Error] ${error}: ${description}`, message);

        if (error.indexOf('publishTimeoutError') !== -1) {
            setTimeout(() => {
                if (this.state.isRoomJoined) {
                    this.adaptor.publish(this.state.managerId);
                }
            }, 2000);

        } else if (error.indexOf('WebSocketNotConnected') !== -1) {
            this.adaptor.stop(this.state.managerId);

        } else if (error.indexOf('streamIdInUse') !== -1) {
            if (!this.state.deleteBroadcastsUserAPIFlag) {
                this.deleteBroadcastsUserAPI();
            }

        } else if (error.indexOf('no_stream_exist') !== -1) {
            if (message && message.streamId) {
                this.adaptor.stop(message.streamId);
                this.state.playingStreamIds.delete(message.streamId);
            }
        }
    }

    handleIceConnectionStateChange(obj) {
        const { state, streamId } = obj;
        const isMe = (streamId === this.state.managerId);
        const role = isMe ? "Teacher" : `Student (${streamId})`;

        console.log(`[ICE State] ${role} connection state changed to: ${state}`);

        if (state === 'failed' || state === 'disconnected') {
            if (isMe) {
                console.error(`[Critical] My connection failed. Attempting to restart publishing...`);
                // 재시도 로직
                setTimeout(() => {
                    if(this.state.isRoomJoined) {
                        this.adaptor.publish(this.state.managerId);
                    }
                }, 2000);
            } else {
                console.warn(`[Info] Connection with student ${streamId} lost. Cleaning up stream.`);
                this.state.playingStreamIds.delete(streamId);
                this.adaptor.stop(streamId);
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
    }

    handleNewStream(obj) {
        // 학생 스트림이 들어오면 재생
        if (obj.streamId !== this.state.managerId) {
            this.playVideo(obj);
        }
    }

    handleRoomInformation(obj) {
        if (!obj.streams) return;

        // 새로운 스트림 재생
        for (const str of obj.streams) {
            if (str === this.state.managerId) continue;

            if (!this.state.playingStreamIds.has(str)) {
                this.adaptor.play(str, '', this.state.chatClassDetailId);
                this.state.playingStreamIds.add(str);
            }
        }

        // 없어진 스트림 중지
        for (const playingId of this.state.playingStreamIds) {
            if (!obj.streams.includes(playingId)) {
                this.adaptor.stop(playingId);
                this.state.playingStreamIds.delete(playingId);
            }
        }
    }

    handleUpdatedStats(obj) {
        const { streamId, videoBitrate, fractionLost, currentRoundTripTime } = obj;

        // 선생님 송출 상태 체크
        if (streamId === this.state.managerId) {
            if (obj.currentOutgoingBitrate) $('#currentOutgoingBitrate_manager').text(obj.currentOutgoingBitrate);

            // 선생님 업로드 네트워크 불안정 감지
            if (fractionLost > 0.05) {
                console.warn(`[Network Warning] (Teacher) upload is unstable. Packet Loss: ${(fractionLost * 100).toFixed(2)}%`);
            }
            if (currentRoundTripTime > 0.3) {
                console.warn(`[Network Warning] (Teacher) latency is high: ${Math.round(currentRoundTripTime * 1000)}ms`);
            }
        }
        // 학생으로부터의 수신 상태 체크
        else {
            if (obj.currentIncomingBitrate) {
                $(`#enterTime_${streamId}`).text(obj.currentIncomingBitrate);
            }

            // 특정 학생의 연결이 느릴 때
            if (fractionLost > 0.1) {
                console.warn(`[Network Warning] Student (${streamId}) connection is very unstable. Loss: ${(fractionLost * 100).toFixed(2)}%`);
            }
        }
    }

    playVideo(obj) {
        if (obj && obj.stream) {
            const videoBox = document.getElementById('videoBox_' + obj.streamId);
            if (videoBox) {
                const video = videoBox.querySelector('#remoteVideo_' + obj.streamId);
                if (video) {
                    if (video.srcObject !== obj.stream) {
                        video.srcObject = obj.stream;
                        video.play().catch(e => {
                            console.error(`학생(${obj.streamId}) 비디오 재생 실패:`, e);
                            video.muted = true;
                            video.play();
                        });
                    }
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
        if (type === 'mute') {
            video.muted = true;
            video.volume = 0.00;
        } else if (type === 'unmute') {
            video.muted = false;
            video.volume = 1.00;
        }
    }

    controlVideoVolumeUserAll(type) {
        const userList = $('[name=userVideo]');
        if (userList.length > 0) {
            for (let i = 0; i < userList.length; i++) {
                const sbUserId = $('[name=userVideo]').eq(i).attr('id').split('_')[1];
                this.controlVideoVolume(type, 'remoteVideo_' + sbUserId);
            }
        }
    }

    clearTimers() {
        if (this.state.timers.roomInfo) clearInterval(this.state.timers.roomInfo);
        if (this.state.timers.roomSync) clearInterval(this.state.timers.roomSync);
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
            error: (xhr) => modalEvent.danger('조회 오류', '정상적으로 수행되지 않았습니다.'),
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
            modalEvent.warning('', '정보가 부족합니다.');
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

    // --- HTML 렌더링 ---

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
                                    <button onClick="fn_selectListTodoUserIntro('${userId}')">학습내역</button>
                                    <button class="chatting-one" data-userid="${userId}" data-username="${rows[i].userName}" data-chatsessionid="${rows[i].chatSessionId}">상담하기</button>
                                    <button onClick="fn_updateMemoIntro('${userId}')">메모장</button>
                                </div>
                            </li>
                        `;
                        $('#classUserRelationList2').append(listHTML);
                        this.bindDynamicEvents(userId);

                        // 이미 WebRTC가 준비되었다면 바로 재생 시도
                        if (this.state.isWebRTCReady) {
                            this.playVideo({streamId: userId, stream: null}); // stream 객체는 없지만 DOM이 생성되었으므로 play 호출 시도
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
                modalEvent.warning('', '수업 교실 정보가 없습니다.');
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
                    //$('.loading-image-layer').show();
                },
                success: (data) => {
                    if (data.msgCode === '0') {
                        this.updateManagerInfo(data);
                        resolve(data);
                    } else {
                        modalEvent.danger('등록 오류', data.msgDesc);
                        reject(data.msgDesc);
                    }
                },
                error: () => {
                    modalEvent.danger('등록 오류', '등록 중 오류가 발생하였습니다.');
                    reject('Ajax Error');
                },
                //complete: () => $('.loading-image-layer').hide()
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
        const headers = { userId: this.state.managerId, roomId: this.state.chatClassDetailId, type: 'M' };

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

        // 상담 대기열에 학생이 추가되었을 때 (상담 요청 시점)
        if (jsonMessage.chatType === 'TALK' && jsonMessage.msgType === 'ENTER') {
            this.playSound('request');
        }

        switch (jsonMessage.msgType) {
            case 'ENTER': this.handleSocketEnter(jsonMessage); break;
            case 'LEAVE': this.handleSocketLeave(jsonMessage); break;
            case 'CONTROL': /* 필요 시 구현 */ break;
            case 'STUDY_FINISH':
                if(jsonMessage.chatType === 'ONE') $('#finishStudy_'+jsonMessage.userId).show();
                break;
            case 'DISCONNECT':
                if(jsonMessage.chatType === 'ONE' && this.state.chatSessionId === jsonMessage.disconnectSessionId) fn_logout();
                break;
            default: this.renderChatMessage(jsonMessage); break;
        }
    }

    handleSocketEnter(msg) {
        if (msg.chatType === 'ALL') {
            // 본인이 아닌 학생이 들어왔을 때만 재생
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
                    setTimeout(() => { this.state.deleteBroadcastsUserAPIFlag = false; }, 10000);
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
                        // 필요 시 스트림 동기화 로직 구현 (현재는 자동 처리됨)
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
                            listHTML += `<tr><td>${row.userName}</td><td>${row.gradeName}</td><td>${row.startTime}</td><td>${row.endTime}</td></tr>`;
                        });
                        $('#classUserRelationListModal1').empty().html(listHTML).trigger('create');
                    } else {
                        $('#classUserRelationListModal1').empty();
                    }
                    $('#classUserRelationModal').modal({keyboard: false, backdrop: 'static'});
                }
            },
            error: (xhr) => modalEvent.danger('조회 오류', '정상적으로 수행되지 않았습니다.'),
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

        // 새로고침/종료 시 즉시 퇴장 처리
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
            audio.currentTime = 0; // 재생 위치 초기화
            audio.play().catch(e => console.log("Sound play blocked:", e));
        }
    }
}

export function initWebRTCManager(params) {
    $(function () {
        new ManagerClassroom(params);
    });
}