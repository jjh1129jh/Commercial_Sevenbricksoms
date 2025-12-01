import { WebRTCAdaptor } from "/js/web/webrtc/webrtc_adaptor.js"


export function initWebRTCUser(params) {

    $(function () {

        let webrtc = {

            v: { // variable

                chatClassId: params.chatClassId,
                chatClassDetailId: params.chatClassDetailId,
                oneChatRoomId: '',
                stompClient: null,
                videoType: '',

                adaptor: null,
                websocketURL: 'wss://ams-edge-semhago-01.bbidc-cdn.com/semhago/websocket',
                playOnly: false,
                roomTimerId: -1,

                mediaConstraints: {
                    video: true,
                    audio: true
                },

                pc_config: {
                    'iceServers': [
                        {
                            'urls': 'turn:ams-edge-semhago-01.bbidc-cdn.com:3478',
                            'username': 'antmedia',
                            'credential': 'antmedia1234',
                        }
                    ]
                },

                sdpConstraints: {
                    OfferToReceiveAudio: false,
                    OfferToReceiveVideo: false
                },

                screenYn: params.screenYn, // 화면공유방 여부
                cameraYn: 'N', // 카메라 여부
                screenShareYn: 'N', // 화면공유 중인지 여부
                tempSbUserId: params.sbUserId, // 현재 사용자 식별자
                insertClassUserRelationYn: false, // 방 - 학생 릴레이션 등록여부
                selectListRoomAPIInterval: null, // 방 리스트 조회 API interval
                selectListRoomAPIIntervalYn: false, // 방 리스트 조회 API interval YN
                deleteBroadcastsUserAPIFlag: false, // 송출 사용자 제거 플래그

            },

            f: { // function

                callback: function (info, obj) {

                    if (info == 'initialized') { // 초기화
                        webrtc.v.adaptor.joinRoom(webrtc.v.chatClassDetailId, webrtc.v.tempSbUserId, 'legacy');

                    } else if (info == 'joinedTheRoom') { // 방 입장
                        webrtc.v.adaptor.stop(obj.streamId);

                        setTimeout(function () {
                            // webRTC 동기화
                            // 쌤하고 방 리스트 조회 API 10초마다 호출
                            if (!webrtc.v.selectListRoomAPIIntervalYn) {
                                webrtc.v.selectListRoomAPIInterval = setInterval(webrtc.f.selectListRoomBroadcastsUserAPI, 10000);
                            }

                            webrtc.f.publish(obj.streamId);
                        }, 2000)

                        webrtc.f.controlMic('mute');
                        webrtc.f.controlVideoVolume('mute', 'localVideo');
                        webrtc.f.controlVideoVolume('mute', 'remoteVideo');

                        webrtc.v.roomTimerId = setInterval(() => {
                            webrtc.v.adaptor.getRoomInfo(webrtc.v.chatClassDetailId, obj.streamId);
                        }, 10000);

                        // 학생 비디오 무조건 플레이 (가끔 새로고침시 비디오가 일시정지일 때 있음)
                        let video =  document.getElementById('localVideo');
                        video.play();

                    } else if (info == 'newStreamAvailable') {
                        let type = obj.streamId.substring(0, 1);
                        if (type == 'M') {
                            webrtc.f.playVideo(obj);
                        }

                    } else if (info == 'publish_started') { // 송출 시작
                        webrtc.v.adaptor.enableStats(obj.streamId, 10000);

                    } else if (info == 'play_started') {
                        let sbManagerId = $('#sbManagerId').val();
                        if (sbManagerId == obj.streamId) {
                            // update_stats 호출
                            webrtc.v.adaptor.enableStats(obj.streamId, 10000);
                        }

                    } else if (info == 'play_finished') { // 재생종료

                    } else if (info == 'roomInformation') {
                        for (let str of obj.streams) {
                            if (!this.playStreamId.includes(str)) {
                                let type = str.substring(0, 1);
                                if (type == 'M') {
                                    webrtc.v.adaptor.play(str, '', webrtc.v.chatClassDetailId);
                                }
                            }
                        }

                    } else if (info == 'updated_stats') {

                    } else if (info == 'publish_finished') { // 송출 종료됐을 때

                    } else if (info == 'leavedFromRoom') { // 방에서 나갔을 때

                    } else if (info == 'screen_share_stopped') {
                        webrtc.v.screenShareYn = 'N';
                        $('#screenShareBtn').attr('disabled', false);

                    } else if (info == 'closed') {

                    } else if (info == 'streamInformation') {

                    } else if (info == 'data_channel_opened') {

                    } else if (info == 'data_channel_closed') {

                    } else if (info == 'data_received') {

                    } else if (info == 'ice_connection_state_changed') {

                    } else if (info == 'reconnection_attempt_for_player') {

                    } else if (info == 'pong') {
                        let sbManagerId = $('#sbManagerId').val();
                        let tempArr = [];

                        for (let streamId of Object.keys(this.remotePeerConnectionStats)) {
                            tempArr.push(streamId);
                        }

                        // stop & play
                        for (let streamId of Object.keys(this.remotePeerConnection)) {
                            if (streamId == sbManagerId) {
                                if (!tempArr.includes(streamId)) {
                                    webrtc.v.adaptor.stop(streamId);

                                    setTimeout(function () {
                                        webrtc.v.adaptor.play(streamId, '', webrtc.v.chatClassDetailId);
                                    }, 3000);
                                }
                            }
                        }

                    }

                },

                callbackError: function (error, message) {

                    console.log('callbackError : ' + error + ' : ' + message);

                    if (error.indexOf('ScreenSharePermissionDenied') != -1) { // 카메라로 전환
                        let streamId = $('#streamId').val();

                        setTimeout(function () {
                            webrtc.v.adaptor.switchVideoCameraCapture(streamId);

                            webrtc.v.screenShareYn = 'N';
                            $('#screenShareBtn').attr('disabled', false);
                        }, 1000);

                    } else if (error.indexOf('WebSocketNotConnected') != -1) {
                        let streamId = $('#streamId').val();
                        webrtc.v.adaptor.stop(streamId);

                    } else if (error.indexOf('streamIdInUse') != -1) {
                        if (!webrtc.v.deleteBroadcastsUserAPIFlag) {
                            webrtc.c.deleteBroadcastsUserAPI();
                        }

                    } else if (error.indexOf('no_stream_exist') != -1) {
                        let streamId = message.streamId;
                        webrtc.v.adaptor.stop(streamId);

                    }

                },

                publish: function (streamName, token) {

                    webrtc.v.adaptor.publish(streamName, token);

                    if ('Y' == webrtc.v.screenYn) {
                        webrtc.v.adaptor.switchDesktopCaptureWithCamera(streamName);

                        webrtc.v.screenShareYn = 'Y';
                        $('#screenShareBtn').attr('disabled', true);

                    } else {
                        webrtc.v.screenShareYn = 'N';
                        $('#screenShareBtn').attr('disabled', false);

                    }

                },

                playVideo: function (obj) {

                    if (obj) {
                        let video = $('#remoteVideo');
                        if (video) {
                            video.srcObject = obj.stream;
                        }
                    }

                },

                refreshAdaptor: function () {

                    let streamId = $('#streamId').val();

                    webrtc.v.adaptor.stop(streamId);

                    setTimeout(function () {
                        webrtc.v.adaptor.play(streamId, '', webrtc.v.chatClassDetailId);
                    }, 1000);

                },

                changeView: function (type) {

                    let streamId = $('#streamId').val();

                    if ('screen' == type) {
                        webrtc.v.adaptor.switchDesktopCaptureWithCamera(streamId);

                        if ('dummy' == webrtc.v.videoType) {
                            webrtc.f.refreshAdaptor();
                        }

                        webrtc.v.screenShareYn = 'Y';
                        $('#screenShareBtn').attr('disabled', true);

                    } else if ('camera' == type) {
                        webrtc.v.adaptor.switchVideoCameraCapture(streamId);
                    }

                },

                controlMic: function (param) {

                    let muteType = param;

                    if ('mute' == muteType) {
                        webrtc.v.adaptor.muteLocalMic();
                    } else if ('unmute' == muteType) {
                        webrtc.v.adaptor.unmuteLocalMic();
                    }

                },

                controlVideoVolume: function (param, id) {

                    let muteType = param;
                    let video = $(`#${id}`);

                    if ('mute' == muteType) {
                        video.muted = true;
                        video.volume = 0.00;
                    } else if ('unmute' == muteType) {
                        video.muted = false;
                        video.volume = 1.00;
                    }

                },

                chattingOneEnter: function (e) { // 채팅 엔터 이벤트 (상담 메시지)

                    webrtc.c.selectClassUserRelationEndYnCheck();

                    if (e.which) {
                        // 파이어폭스
                        if (e.which == 13) {
                            //로그인 액션 스크립트
                            webrtc.f.insertClassTalkContentOne();
                        }
                    } else {
                        // 윈도우, 사파리, 크롬
                        if (event.keyCode == 13) {
                            //로그인 액션 스크립트
                            webrtc.f.insertClassTalkContentOne();
                        }
                    }
                },

                insertClassTalkContentOne: function () { // 수업 교실 메시지 전송 (상담 메시지)

                    webrtc.c.selectClassUserRelationEndYnCheck();

                    let roomId = webrtc.v.oneChatRoomId;
                    let userId = $('#sbUserId').val();
                    let userName = $('#userName').val();
                    let chatSessionId = $('#chatSessionId').val();
                    let content = $('#chattingOneContent').val();
                    let receiveId = $('#sbManagerId').val();

                    if (!fn_emptyCheck(roomId)) {
                        modalEvent.warning('', '방 식별자가 없습니다.');
                        return;
                    }

                    if (!fn_emptyCheck(userId)) {
                        modalEvent.warning('', '사용자 식별자가 없습니다.');
                        return;
                    }

                    if (!fn_emptyCheck(userName)) {
                        modalEvent.warning('', '사용자 이름이 없습니다.');
                        return;
                    }

                    if (!fn_emptyCheck(chatSessionId)) {
                        modalEvent.warning('', '사용자 세션 식별자가 없습니다.');
                        return;
                    }

                    if (!fn_emptyCheck(receiveId)) {
                        modalEvent.warning('', '받는 사람이 없습니다.');
                        return;
                    }

                    if (fn_emptyCheck(content)) {
                        const messageData = JSON.stringify({
                            'roomId': roomId,
                            'userId': userId,
                            'userName': userName,
                            'msgType': 'MESSAGE',
                            'chatType': 'ONE',
                            'chatSessionId': chatSessionId,
                            'content': content,
                            'fileUrl': '',
                            'type': 'U',
                            'sendId': userId,
                            'receiveId': receiveId,
                        });

                        webrtc.v.stompClient.send('/app/chat/' + roomId + '/sendMessage', {}, messageData);

                        $('#chattingOneContent').val('');
                    }

                },

                deleteClassTalk: function () { // 상담 취소

                    webrtc.c.selectClassUserRelationEndYnCheck();

                    modalEvent.info('', '선생님과 대화요청을\n취소하시겠습니까?', function () {

                        let roomId = webrtc.v.chatClassDetailId;
                        let sessionId = $('#chatSessionId').val();
                        let sbUserId = $('#sbUserId').val();
                        let userName = $('#userName').val();
                        let type = $('#type').val();

                        webrtc.v.stompClient.send('/app/chat/leaveRoom', {}, JSON.stringify({
                            'roomId': roomId,
                            'msgType': 'LEAVE',
                            'chatType': 'TALK',
                            'chatSessionId': sessionId,
                            'userId': sbUserId,
                            'userName': userName,
                            'type': type
                        }));

                        setTimeout(function () {
                            modalEvent.success('', '상담요청이 취소되었습니다.');
                        }, 200);

                        $('.chat_box').removeClass('chat_start');
                        $('#insertClassTalkBtn').attr('disabled', false).show();
                        $('#deleteClassTalkBtn').hide();

                    });

                },

                insertClassTalk: function () { // 상담 등록

                    webrtc.c.selectClassUserRelationEndYnCheck();

                    let sbManagerId = $('#sbManagerId').val();

                    if (!fn_emptyCheck(sbManagerId)) {
                        modalEvent.warning('', '현재 상담요청을 할 수 없습니다.');

                    } else {
                        modalEvent.info('', '선생님과 대화요청을\n진행하시겠습니까?', function () {

                            let roomId = webrtc.v.chatClassDetailId;
                            let sessionId = $('#chatSessionId').val();
                            let sbUserId = $('#sbUserId').val();
                            let userName = $('#userName').val();
                            let type = $('#type').val();
                            let enterDate = $('#enterDate').val();

                            webrtc.v.stompClient.send('/app/chat/enterRoom', {}, JSON.stringify({
                                'roomId': roomId,
                                'msgType': 'ENTER',
                                'chatType': 'TALK',
                                'chatSessionId': sessionId,
                                'userId': sbUserId,
                                'userName': userName,
                                'type': type,
                                'enterDate': enterDate
                            }));

                            setTimeout(function () {
                                modalEvent.success('', '상담순서가 오면 선생님이\n상담요청을 진행합니다.');
                            }, 200);

                            $('#insertClassTalkBtn').attr('disabled', true).hide();
                            $('#deleteClassTalkBtn').show();
                        });
                    }

                },

                createSocketClass: function () { // 수업 교실 소켓 생성
                    webrtc.f.disconnectSocketClass();

                    let roomId = webrtc.v.chatClassDetailId;
                    let headers = {
                        userId: webrtc.v.tempSbUserId,
                        roomId: webrtc.v.chatClassDetailId,
                        type: 'U'
                    }

                    let socket = new SockJS(fn_url() + '/chat');
                    webrtc.v.stompClient = Stomp.over(socket);
                    webrtc.v.stompClient.connect(headers, function (frame) {

                        // https://rahul-metangale.medium.com/sending-message-to-a-specific-session-on-spring-websocket-ccbe4e91fde3
                        let wsUrl = socket._transport.url; // ws://app.samhago.com/chat/909/mdjdluo5/websocket

                        let urlArray = wsUrl.split('/');
                        let sessionId = urlArray[5];

                        $('#chatSessionId').val(sessionId);

                        webrtc.v.stompClient.subscribe('/topic/rooms/' + roomId, webrtc.f.getMessage);

                        let sbUserId = $('#sbUserId').val();
                        let userName = $('#userName').val();
                        let type = $('#type').val();
                        let enterDate = $('#enterDate').val();

                        let grade = $('#grade').val();
                        let koreanLevelName = $('#koreanLevelName').val();
                        let mathematicsLevelName = $('#mathematicsLevelName').val();
                        let englishLevelName = $('#englishLevelName').val();

                        let chatClassUserRelationId = $('#chatClassUserRelationId').val();

                        webrtc.v.stompClient.send('/app/chat/enterRoom', {}, JSON.stringify({
                            'roomId': roomId,
                            'msgType': 'ENTER',
                            'chatType': 'ALL',
                            'chatSessionId': sessionId,
                            'userId': sbUserId,
                            'userName': userName,
                            'type': type,
                            'enterDate': enterDate,
                            'grade': grade,
                            'koreanLevelName': koreanLevelName,
                            'mathematicsLevelName': mathematicsLevelName,
                            'englishLevelName': englishLevelName,
                            'chatClassUserRelationId': chatClassUserRelationId,
                            'wsUrl': wsUrl,
                            // 'disconnectSessionId' : disconnectChatSessionId,
                            // 'disconnectRelationId' : disconnectChatClassUserRelationId
                        }));
                    });
                },

                disconnectSocketClass: function () {
                    if (webrtc.v.stompClient !== null) {
                        webrtc.v.stompClient.disconnect();
                    }
                },

                getMessage: function (message) { // 메시지

                    let jsonMessage = JSON.parse(message.body);
                    let msgHTML = '';
                    let userId = $('#sbUserId').val();

                    if ('ENTER' == jsonMessage['msgType']) {

                        if ('ALL' == jsonMessage['chatType']) {

                        } else if ('ONE' == jsonMessage['chatType']) {

                            if (true == fn_emptyCheck(jsonMessage['newRoomId'])) {

                                // roomId_선생님식별자_학생식별자
                                let str = jsonMessage['newRoomId'];
                                let strArr = str.split('_');
                                let sbUserId = $('#sbUserId').val();
                                let sbUserId2 = strArr[2];

                                if (sbUserId == sbUserId2) {

                                    $('#chattingOneRoomId').val(jsonMessage['newRoomId']);
                                    webrtc.v.oneChatRoomId = $('#chattingOneRoomId').val();

                                    $('#oneChattingList').empty();

                                    let roomId = $('#chattingOneRoomId').val();

                                    webrtc.v.stompClient.subscribe('/topic/rooms/' + roomId, webrtc.f.getMessage);

                                    let sbUserId = $('#sbUserId').val();
                                    let sessionId = $('#chatSessionId').val();

                                    const messageData = JSON.stringify({
                                        'roomId': roomId,
                                        'userId': sbUserId,
                                        'msgType': 'ENTER',
                                        'chatType': 'ONE',
                                        'chatSessionId': sessionId,
                                        'content': '',
                                        'fileUrl': '',
                                        'newRoomId': ''
                                    });

                                    webrtc.v.stompClient.send('/app/chat/enterRoom', {}, messageData);

                                    // 일대일 채팅 화면 표시
                                    $('.chat_box').addClass('chat_start');

                                    // 대화 내용 조회
                                    webrtc.c.selectLIstClassTalkContent();

                                    webrtc.v.adaptor.changeBandwidth(400, sbUserId);
                                }

                            } else {
                                let muteType = 'unmute';
                                webrtc.f.controlVideoVolume(muteType, 'remoteVideo');
                                webrtc.f.controlMic(muteType);
                            }

                        }

                        // 선생님 식별자 추출
                        let rows = jsonMessage['classUserRelationList'];

                        if (true == fn_emptyCheck(rows)) {

                            if (0 < rows.length) {

                                for (let i = 0; i < rows.length; i++) {
                                    let userId = rows[i].userId;
                                    let type = userId.substring(0, 1);
                                    let userName = rows[i].userName;
                                    let roomId = rows[i].roomId;

                                    if ('M' == type && webrtc.v.chatClassDetailId == roomId) {
                                        $('#sbManagerId').val(userId);
                                        $('.managerName').text(userName);
                                        break;
                                    }
                                }

                            }

                        }


                    } else if ('LEAVE' == jsonMessage['msgType']) {

                        if ('ALL' == jsonMessage['chatType']) {

                            let type = jsonMessage['type'];

                            if ('M' == type) {

                                let sbManagerId = jsonMessage['userId'];

                                $('#sbManagerId').val('');
                                $('.managerName').text('-');

                                webrtc.v.adaptor.stop(sbManagerId);

                                // 일대일 상담이 있을 경우 종료
                                if (webrtc.v.oneChatRoomId) {
                                    if (webrtc.v.oneChatRoomId.includes(sbManagerId)) {
                                        let sbManagerId = $('#sbManagerId').val();
                                        let receiveId = $('#sbUserId').val();

                                        let roomId = webrtc.v.oneChatRoomId;

                                        const messageData = JSON.stringify({
                                            'roomId': roomId,
                                            'userId': sbManagerId,
                                            'msgType': 'LEAVE',
                                            'chatType': 'ONE',
                                            'content': '',
                                            'fileUrl': '',
                                            'newRoomId': webrtc.v.oneChatRoomId,
                                            'sendId': sbManagerId,
                                            'receiveId': receiveId,
                                        });
                                        stompClient.send('/app/chat/leaveRoom', {}, messageData);
                                    }
                                }
                            }

                        } else if ('ONE' == jsonMessage['chatType']) {

                            let muteType = 'mute';
                            webrtc.f.controlVideoVolume(muteType, 'remoteVideo');
                            webrtc.f.controlMic(muteType);

                            $('.chat_box').removeClass('chat_start');

                            $('#insertClassTalkBtn').attr('disabled', false);
                            $('#insertClassTalkBtn').show();

                            $('#deleteClassTalkBtn').hide();
                            $('#ingClassTalkBtn').hide();

                            let sbUserId = $('#sbUserId').val();

                            webrtc.v.adaptor.changeBandwidth(300, sbUserId);

                            webrtc.v.oneChatRoomId = '';

                            // 원격지원 버튼
                            // $('.ezHelp_btn').hide();
                        }

                    } else if ('CONTROL' == jsonMessage['msgType']) {

                        if ('ALL' == jsonMessage['chatType']) {

                            let content = jsonMessage['content'];
                            let contentArr = content.split('/');
                            let muteType = contentArr[1];

                            if ('MIC' == contentArr[0]) {
                                webrtc.f.controlMic(muteType);
                            } else if ('VIDEO_VOLUME' == contentArr[0]) {
                                webrtc.f.controlVideoVolume(muteType, 'remoteVideo');
                            }

                        } else if ('ONE' == jsonMessage['chatType']) {

                            let content = jsonMessage['content'];
                            let contentArr = content.split('/');
                            let muteType = contentArr[1];

                            if ('MIC' == contentArr[0]) {
                                webrtc.f.controlMic(muteType);
                            } else if ('VIDEO_VOLUME' == contentArr[0]) {
                                webrtc.f.controlVideoVolume(muteType, 'remoteVideo');
                            }

                        }

                    } else if ('DISCONNECT' == jsonMessage['msgType']) {

                        if ('ALL' == jsonMessage['chatType']) {

                        } else if ('ONE' == jsonMessage['chatType']) {

                            let chatSessionId = $('#chatSessionId').val();

                            if (chatSessionId == jsonMessage['disconnectSessionId']) {
                                fn_logout();
                            }

                        }

                    } else {
                        // 채팅
                        if ('ALL' == jsonMessage['chatType']) {
                            // 전체 채팅
                            let allChattingList = $('#allChattingList');

                            if (userId == jsonMessage['userId']) {

                                msgHTML += `
                                    <div class='me_box'>
                                        <p class='speech_bubble'>${jsonMessage['content']}</p>
                                    </div>
                                `;

                                allChattingList.append(msgHTML);

                            } else {

                                msgHTML += `
                                    <div class='you_box'>
                                        <p class='student_name'>${jsonMessage['userId']}</p>
                                        <p class='speech_bubble'>${jsonMessage['content']}</p>
                                    </div>
                                `;

                                allChattingList.append(msgHTML);

                            }
                        } else if ('ONE' == jsonMessage['chatType']) {

                            if (webrtc.v.oneChatRoomId == jsonMessage['roomId']) {
                                // 일대일 채팅
                                let oneChattingList = $('#oneChattingList');

                                if (userId == jsonMessage['userId']) {

                                    msgHTML += `
                                        <div class='me_box'>
                                            <p class='speech_bubble'>${jsonMessage['content']}</p>
                                        </div>
                                    `;

                                    oneChattingList.append(msgHTML);

                                } else {

                                    msgHTML += `
                                        <div class='you_box'>
                                            <p class='student_name'>${jsonMessage['userName']}</p>
                                            <p class='speech_bubble'>${jsonMessage['content']}</p>
                                        </div>
                                    `;

                                    oneChattingList.append(msgHTML);

                                }

                                // 스크롤 아래로
                                $('#oneChattingList').scrollTop($('#oneChattingList')[0].scrollHeight);

                            }

                        }
                    }

                },

            },

            c: { // callback

                insertClassUserRelation: function () { // 학생 - 수업 교실 릴레이션 등록

                    if (!fn_emptyCheck(webrtc.v.chatClassId)) {
                        modalEvent.warning('', '수업 교실 정보가 없습니다.');
                        return;
                    }

                    if (!fn_emptyCheck(webrtc.v.chatClassDetailId)) {
                        modalEvent.warning('', '수업 교실 상세 정보가 없습니다.');
                        return;
                    }

                    let formData = new FormData();
                    formData.append('chatClassId', webrtc.v.chatClassId);
                    formData.append('chatClassDetailId', webrtc.v.chatClassDetailId);

                    $.ajax({
                        url: encodeURI('/webclassuserrelation/insertClassUserRelation.do'),
                        data: formData,
                        dataType: 'json',
                        processData: false,
                        contentType: false,
                        type: 'POST',
                        async: true,
                        success: function (data) {
                            if (data.msgCode == '0') {

                                $('#chatClassUserRelationId').val(data.chatClassUserRelationId);
                                $('#sbUserId').val(data.sbUserId);
                                $('#streamId').val(data.sbUserId);
                                $('#userName').val(data.userName);
                                $('#type').val(data.type);
                                $('#enterDate').val(data.enterDate);
                                $('#orgSeconds').val(data.orgSeconds);
                                $('#grade').val(data.grade);
                                $('#koreanLevelName').val(data.koreanLevelName);
                                $('#mathematicsLevelName').val(data.mathematicsLevelName);
                                $('#englishLevelName').val(data.englishLevelName);


                                $('.userName').text(data.userName);

                                // 헤더 변수 선언
                                orgSeconds = parseInt(data.orgSeconds);
                                studyTimeInterval = setInterval(fn_studyTimeInterval, 1000)

                                webrtc.v.insertClassUserRelationYn = true;

                                // 채팅 소켓 연결
                                webrtc.f.createSocketClass();
                            } else {
                                modalEvent.danger('등록 오류', data.msgDesc);
                            }
                        },
                        error: function (xhr, status, error) {
                            modalEvent.danger('등록 오류', '등록 중 오류가 발생하였습니다. 잠시후 다시시도하십시오.');
                        },
                        beforeSend: function (xhr) {
                            xhr.setRequestHeader('token', sessionStorage.getItem('token'));
                            $('.loading-image-layer').show();
                        },
                        complete: function () {
                            $('.loading-image-layer').hide();
                        }
                    });

                },

                selectClassUserRelationEndYnCheck: function () { // 종료 확인

                    $.ajax({
                        url: '/webclassuserrelation/selectClassUserRelationEndYnCheck.do',
                        type: 'post',
                        dataType: 'json',
                        success: function (data) {
                            if ('Y' == data.endYn) {
                                fn_logout();
                            }
                        },
                        error: function (xhr, status, error) {
                            modalEvent.danger('조회 오류', '정상적으로 수행되지 않았습니다. 인터넷에 연결되어 있는지 확인해 보시기 바랍니다.');
                        },
                        beforeSend: function (xhr) {
                            xhr.setRequestHeader('token', sessionStorage.getItem('token'));
                        }
                    });

                },

                selectLIstClassTalkContent: function () { // 메시지 리스트 조회 (상담 메시지)

                    webrtc.c.selectClassUserRelationEndYnCheck();

                    let sbUserId = $('#sbUserId').val();

                    let formData = new FormData();
                    formData.append('sbUserId', sbUserId);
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
                        async: true,
                        success: function (data) {
                            if (data.msgCode == '0') {

                                $('#oneChattingList').empty();

                                if (data.rows.length > 0) {

                                    let listHTML = '';

                                    for (let i = 0; i < data.rows.length; i++) {
                                        if (sbUserId == data.rows[i].sendId) {
                                            listHTML += `
                                                <div class='me_box'>
                                                    <p class='speech_bubble'>${data.rows[i].content}</p>
                                                </div>
                                            `;

                                        } else {
                                            listHTML += `
                                                <div class='you_box'>
                                                    <p class='student_name'>${data.rows[i].managerName}</p>
                                                    <p class='speech_bubble'>${data.rows[i].content}</p>
                                                </div>
                                            `;

                                        }

                                    }

                                    $('#oneChattingList').html(listHTML).trigger('create');
                                }

                                // 스크롤 하단 이동
                                $('#oneChattingList').scrollTop($('#oneChattingList')[0].scrollHeight);

                            } else if (data.msgCode == '-2') {
                                modalEvent.danger('로그인 오류', data.msgDesc, function () {
                                    fn_leftFormAction(data.returnUrl);
                                });

                            } else {
                                modalEvent.danger('조회 오류', data.msgDesc);

                            }
                        },
                        error: function (xhr, status, error) {
                            modalEvent.danger('조회 오류', '정상적으로 수행되지 않았습니다. 인터넷에 연결되어 있는지 확인해 보시기 바랍니다.');
                        },
                        beforeSend: function (xhr) {
                            xhr.setRequestHeader('token', sessionStorage.getItem('token'));
                            $('.loading-image-layer').show();
                        },
                        complete: function () {
                            setTimeout(function () {
                                $('.loading-image-layer').hide();
                            }, 800);
                        }
                    });

                },

                deleteBroadcastsUserAPI: function () { //API 쌤하고 송출 사용자 제거
                    webrtc.v.deleteBroadcastsUserAPIFlag = true;

                    let formData = new FormData();
                    formData.append('roomId', webrtc.v.chatClassDetailId);
                    formData.append('userId', webrtc.v.tempSbUserId);

                    $.ajax({
                        url: encodeURI('/webrtcapiutil/deleteBroadcastsUser.do'),
                        data: formData,
                        dataType: 'json',
                        processData: false,
                        contentType: false,
                        type: 'POST',
                        async: true,
                        success: function (data) {

                        },
                        error: function (xhr, status, error) {
                            modalEvent.danger('조회 오류', '정상적으로 수행되지 않았습니다. 인터넷에 연결되어 있는지 확인해 보시기 바랍니다.');
                        },
                        beforeSend: function (xhr) {
                            xhr.setRequestHeader('token', sessionStorage.getItem('token'));
                        },
                        complete: function () {
                            setTimeout(function () {
                                // 10초 후 플래그 false로 변경
                                // 인터넷 연결이 다시 해제될 수 있는 가능성 때문에
                                webrtc.v.deleteBroadcastsUserAPIFlag = false;
                            }, 10000);
                        }
                    });
                },

                selectListRoomBroadcastsUserAPI: function () {
                    let formData = new FormData();
                    formData.append('roomId', webrtc.v.chatClassDetailId);
                    formData.append('sbUserId', webrtc.v.tempSbUserId);

                    $.ajax({
                        url: encodeURI('/webrtcapiutil/selectListRoomBroadcastsUser.do'),
                        data: formData,
                        dataType: 'json',
                        processData: false,
                        contentType: false,
                        type: 'POST',
                        async: true,
                        success: function (data) {
                            if (data.msgCode == '0') {
                                let streamId = $('#streamId').val();
                                let roomData = data.rows;
                                let roomStreamList;
                                let streamIdList = data.rows2[0].streamIdList;
                                let joinYn = true;

                                if (0 < roomData.length) {
                                    for (let i = 0; i < roomData.length; i++) {
                                        let roomId = roomData[i].roomId;

                                        if (webrtc.v.chatClassDetailId == roomId) {
                                            roomStreamList = roomData[i].roomStreamList;

                                            // 방 안에 사용자가 없으면 joinRoom
                                            if (!roomStreamList.includes(streamId)) {
                                                webrtc.v.adaptor.joinRoom(webrtc.v.chatClassDetailId, webrtc.v.tempSbUserId, 'legacy');
                                                joinYn = false;

                                                break;
                                            }
                                        }
                                    }
                                }

                                if (joinYn) {
                                    // 송출 사용자 리스트에 없으면 joinRoom
                                    if (!streamIdList.includes(streamId)) {
                                        webrtc.v.adaptor.joinRoom(webrtc.v.chatClassDetailId, webrtc.v.tempSbUserId, 'legacy');
                                    }

                                }

                            }
                        },
                        error: function (xhr, status, error) {
                            // modalEvent.danger('조회 오류', '정상적으로 수행되지 않았습니다. 인터넷에 연결되어 있는지 확인해 보시기 바랍니다.');
                        },
                        beforeSend: function (xhr) {
                            xhr.setRequestHeader('token', sessionStorage.getItem('token'));
                        },
                        complete: function () {
                            webrtc.v.selectListRoomAPIIntervalYn = true;
                        }
                    });
                },

            },

            init: function () {
                console.log('webrtc-user init');

                webrtc.v.adaptor = new WebRTCAdaptor({
                    websocket_url: webrtc.v.websocketURL,
                    mediaConstraints: webrtc.v.mediaConstraints,
                    peerconnection_config: webrtc.v.pc_config,
                    sdp_constraints: webrtc.v.sdpConstraints,
                    localVideoId: 'localVideo',
                    isPlayMode: webrtc.v.playOnly,
                    onlyDataChannel: false,
                    debug: true,
                    bandwidth: 300,
                    callback: webrtc.f.callback,
                    callbackError: webrtc.f.callbackError
                });

                webrtc.c.insertClassUserRelation();

                webrtc.event();

            },

            event: function () {

                // 화면 공유 버튼 클릭 이벤트
                $('button#screenShareBtn').on('click', function (e) {
                    webrtc.f.changeView('screen');
                });

                // 상담 요청 버튼 클릭 이벤트
                $('button#insertClassTalkBtn').on('click', function (e) {
                    webrtc.f.insertClassTalk();
                });

                // 상담 취소 버튼 클릭 이벤트
                $('button#deleteClassTalkBtn').on('click', function (e) {
                    webrtc.f.deleteClassTalk();
                });

                // 메세지 입력 이벤트
                $('input#chattingOneContent').on('keypress', function (e) {
                    webrtc.f.chattingOneEnter(e);
                });

                // 메세지 보내기 버튼 클릭 이벤트
                $('button#sendClassTalkBtn').on('click', function (e) {
                    webrtc.f.insertClassTalkContentOne();
                });

                // 시스템 시간 기준 세션 시간 재할당
                $(window).focus(function () {
                    if (webrtc.v.insertClassUserRelationYn) {
                        //시스템 시간으로 세션 시간 재할당
                        $.ajax({
                            url: '/webclassuserrelation/selectClassUserRelationEndYnCheck.do',
                            type: 'post',
                            dataType: 'json',
                            success: function (data) {
                                if (data.endYn == 'Y') {
                                    fn_logout();
                                }
                            },
                            error: function (xhr, status, error) {
                                modalEvent.danger('조회 오류', '정상적으로 수행되지 않았습니다. 인터넷에 연결되어 있는지 확인해 보시기 바랍니다.');
                            },
                            beforeSend: function (xhr) {
                                xhr.setRequestHeader('token', sessionStorage.getItem('token'));
                            }
                        });
                    }
                });

            }

        }

        webrtc.init();

    });

}