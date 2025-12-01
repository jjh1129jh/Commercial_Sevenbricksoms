import { WebRTCAdaptor } from "/js/web/webrtc/webrtc_adaptor.js"


export function initWebRTCManager(params) {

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
                publishStreamId: null,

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
                tempSbManagerId: params.sbManagerId, // 현재 사용자 식별자
                insertClassManagerRelationYn: false, // 방 - 학생 릴레이션 등록여부
                selectListRoomAPIInterval: null, // 방 리스트 조회 API interval
                selectListRoomAPIIntervalYn: false, // 방 리스트 조회 API interval YN
                deleteBroadcastsUserAPIFlag: false, // 송출 사용자 제거 플래그

            },

            f: { // function
                
                callback: function(info, obj) {

                    if (info == 'initialized') {
                        // 초기화
                        webrtc.v.adaptor.joinRoom(webrtc.v.chatClassDetailId, webrtc.v.tempSbManagerId, 'legacy');

                    } else if (info == 'joinedTheRoom') {
                        // 방에 들어왔을 때
                        // 기본 음소거
                        webrtc.f.controlMic('mute');
                        webrtc.f.controlVideoVolume('mute', 'localVideo');

                        webrtc.v.publishStreamId = obj.streamId

                        webrtc.v.adaptor.stop(obj.streamId);

                        setTimeout(function() {
                            // webRTC 동기화
                            // 쌤하고 방 리스트 조회 API 10초마다 호출
                            if (false == webrtc.v.selectListRoomAPIIntervalYn) {
                                webrtc.v.selectListRoomAPIInterval = setInterval(webrtc.c.selectListRoomBroadcastsUserAPI, 10000);
                            }

                            webrtc.f.publish(obj.streamId);
                        }, 2000)

                        webrtc.v.roomTimerId = setInterval(() => {
                            webrtc.v.adaptor.getRoomInfo(webrtc.v.chatClassDetailId, webrtc.v.publishStreamId);
                        }, 10000);

                        // 선생님 비디오 무조건 플레이 (가끔 새로고침시 비디오가 일시정지일 때 있음)
                        let video = document.getElementById('localVideo');
                        video.play();

                    } else if (info == 'newStreamAvailable') {
                        // 이미 이전에 있는 사람들
                        webrtc.f.playVideo(obj);

                    } else if (info == 'publish_started') {
                        // 송출 시작됐을 때
                        webrtc.v.adaptor.enableStats(obj.streamId, 10000);

                    } else if (info == 'play_started') {
                        // update_stats 호출
                        webrtc.v.adaptor.enableStats(obj.streamId, 10000);


                    } else if (info == 'roomInformation') {
                        for (let str of obj.streams) {
                            if (!this.playStreamId.includes(str)) {
                                webrtc.v.adaptor.play(str, '', webrtc.v.chatClassDetailId);
                            }
                        }

                        for (let str of this.playStreamId) {
                            if (!obj.streams.includes(str)) {
                                webrtc.v.adaptor.stop(str);
                            }
                        }

                    } else if (info == 'updated_stats') {
                        
                    } else if (info == 'publish_finished') {
                        // 송출 종료됐을 때
                    } else if (info == 'leavedFromRoom') {
                        // 방에서 나갔을 때
                    } else if (info == 'closed') {

                    } else if (info == 'play_finished') {

                    } else if (info == 'streamInformation') {

                    } else if (info == 'data_channel_opened') {

                    } else if (info == 'data_channel_closed') {

                    } else if (info == 'data_received') {

                    } else if (info == 'refreshConnection') {

                    } else if (info == 'newTrackAvailable') {

                    } else if (info == 'reconnection_attempt_for_player') {
                        
                    } else if (info == 'pong') {
                        let set = new Set(this.playStreamId);
                        this.playStreamId = [...set];

                        let tempArr = [];

                        for (let streamId of Object.keys(this.remotePeerConnectionStats)) {
                            tempArr.push(streamId);
                        }

                        let sbManagerId = $('#sbManagerId').val();

                        // connection에는 있고, stats에는 없을 때
                        // stop하고 play
                        for (let streamId of Object.keys(this.remotePeerConnection)) {
                            if (streamId != sbManagerId) {
                                if (!tempArr.includes(streamId)) {
                                    webrtc.v.adaptor.stop(streamId);

                                    setTimeout(function() {
                                        webrtc.v.adaptor.play(streamId, '', webrtc.v.chatClassDetailId);
                                    },3000);
                                }
                            }
                        }

                        // stats에 있는 사람 중에서 비트 전송률이 0, -1, 1 일 때
                        // stop하고 play
                        for (let peerStats of Object.entries(this.remotePeerConnectionStats)) {
                            let streamId = peerStats[1].streamId;

                            if (streamId != sbManagerId) {
                                if (!isNaN(peerStats[1].startTime)) {

                                    let result = parseInt((peerStats[1].currentTimestamp*1) - (peerStats[1].startTime*1));


                                    if (10000 < (result*1)) {
                                        if (!isNaN(peerStats[1].currentIncomingBitrate)) {
                                            let value = peerStats[1].currentIncomingBitrate;
                                            if ('0' == value || '-1' == value || '1' == value) {
                                                webrtc.v.adaptor.stop(streamId);

                                                setTimeout(function() {
                                                    webrtc.v.adaptor.play(streamId, '', webrtc.v.chatClassDetailId);
                                                },3000);
                                            }
                                        }
                                    }
                                }


                                if (!isNaN(peerStats[1].currentIncomingBitrate)) {
                                    $('#enterTime_'+streamId).text(peerStats[1].currentIncomingBitrate);
                                    // 입장 시간 계산
                                    webrtc.f.calcClassTalkEnterTime(streamId);
                                }

                            } else {
                                if (!isNaN(peerStats[1].currentOutgoingBitrate)) {
                                    // 선생님
                                    $('#currentOutgoingBitrate_manager').text(peerStats[1].currentOutgoingBitrate);
                                }
                                if (!isNaN(peerStats[1].averageOutgoingBitrate)) {
                                    // 선생님
                                    $('#averageOutgoingBitrate_manager').text(peerStats[1].averageOutgoingBitrate);
                                }
                            }
                        }
                    }

                },

                callbackError: function(error, message) {

                    console.log('callbackError : ' + error + ' : ' + message);

                    if (error.indexOf('WebSocketNotConnected') != -1) {
                        let streamId = $("#streamId").val();
                        webrtc.v.adaptor.stop(streamId);

                    } else if (error.indexOf('streamIdInUse') != -1) {
                        if (!webrtc.v.deleteBroadcastsUserAPIFlag){
                            webrtc.c.deleteBroadcastsUserAPI();
                        }

                    } else if (error.indexOf('no_stream_exist') != -1) {
                        let streamId = message.streamId;
                        webrtc.v.adaptor.stop(streamId);

                    }

                },

                calcClassTalkEnterTime: function(param) {

                    let sbUserId = param;
                    let text = '';

                    let now = new Date();
                    let enterDate = $('#classTalkEnterDate_'+sbUserId).val();
                    let userEnterDate = new Date(enterDate);

                    let diff = now - userEnterDate;
                    let diffMinute = diff / 1000 / 60;
                    let time = Math.floor(diffMinute);

                    if (10 < time) {
                        // text = userEnterDate.getHours() + ':' + userEnterDate.getMinutes();
                        text = enterDate.slice(-5);
                    } else if (0 < time) {
                        text = time+'분 전';
                    } else if (0 == time) {
                        text = time+'분 전';
                    } else {
                        text = '-';
                    }

                    $('#classTalkEnterTime_'+sbUserId).text(text);

                },

                playVideo: function(obj) {

                    if (obj) {
                        let videoBox = document.getElementById('videoBox_'+obj.streamId);
                        if (videoBox) {
                            let video = videoBox.querySelector('#remoteVideo_'+obj.streamId);
                            if (video) {
                                video.srcObject = obj.stream;
                            }
                        }
                    }

                },

                publish: function(streamName, token) {

                    webrtc.v.publishStreamId = streamName;
                    webrtc.v.adaptor.publish(streamName, token);

                },

                selectListClassUserRelationIntro: function(param) {

                    webrtc.c.selectClassManagerRelationEndYnCheck();

                    let endYn = param;

                    $('#classUserRelationListModal1').empty();

                    $('#classUserRelationModal').removeClass('connect_student out_student');

                    if ('N' == endYn) {
                        // 접속인원
                        $('#headerText').text('(접속인원)');
                        $('#bodyText').text('접속인원');
                        $('#classUserRelationModal').addClass('connect_student');
                    } else if ('Y' == endYn) {
                        // 퇴실인원
                        $('#headerText').text('(퇴실인원)');
                        $('#bodyText').text('퇴실인원');
                        $('#classUserRelationModal').addClass('out_student');
                    }

                    // 리스트 조회
                    webrtc.c.selectListClassUserRelation(endYn);

                },

                endChattingOne: function() {

                    let userName = $('#userNameOne').val();

                    modalEvent.info('', userName+' 학생과 대화상담을\n종료하시겠습니까?', function() {

                        let sbManagerId = $('#sbManagerId').val();
                        let sessionId = $('#chatSessionId').val();
                        let receiveId = $('#sbUserIdOne').val();

                        let roomId = webrtc.v.oneChatRoomId;

                        const messageData = JSON.stringify({
                            'roomId'        : roomId,
                            'userId'        : sbManagerId,
                            'msgType'       : 'LEAVE',
                            'chatType'      : 'ONE',
                            'chatSessionId' : sessionId,
                            'content'       : '',
                            'fileUrl'       : '',
                            'newRoomId'     : '',
                            'sendId'        : sbManagerId,
                            'receiveId'     : receiveId,
                        });
                        webrtc.v.stompClient.send('/app/chat/leaveRoom', {}, messageData);


                        $('#chattingOneBox').hide();

                        webrtc.f.chattingOneInit();
                    });

                },

                controlVideoVolumeUserAll2: function(param) { // 비디오 볼륨 제어 (전체 학생)

                    let muteType = param;

                    // 학생 리스트
                    let userList = $('[name=userVideo]');
                    if (0<userList.length) {
                        for (let i=0; i<userList.length; i++) {
                            let sbUserId = $('[name=userVideo]').eq(i).attr('id').split('_')[1];
                            let video = document.getElementById('remoteVideo_'+sbUserId);

                            if ('mute' == muteType) {
                                video.muted = true;
                                video.volume = 0.00;
                            } else if ('unmute' == param) {
                                video.muted = false;
                                video.volume = 1.00;
                            }
                        }
                    }

                },

                controlMicUser: function(param) { // 마이크 제어 (학생)

                    let muteType = param;

                    // 학생한테 메시지 전송
                    let sbManagerId = $('#sbManagerId').val();
                    let sessionId = $('#chatSessionId').val();

                    let roomId = webrtc.v.oneChatRoomId;

                    const messageData = JSON.stringify({
                        'roomId'        : roomId,
                        'userId'        : sbManagerId,
                        'msgType'       : 'CONTROL',
                        'chatType'      : 'ONE',
                        'chatSessionId' : sessionId,
                        'content'       : 'MIC/'+muteType,
                        'fileUrl'       : '',
                        'newRoomId'     : ''
                    });
                    webrtc.v.stompClient.send('/app/chat/' + roomId + '/sendMessage', {}, messageData);

                    if ('mute' == muteType) {
                        $('#userMicControlOn').show();
                        $('#userMicControlOff').hide();

                    } else if ('unmute' == param) {
                        $('#userMicControlOn').hide();
                        $('#userMicControlOff').show();
                    }

                },

                controlVideoVolumeUser: function(param) { // 비디오 볼륨 제어 (학생)

                    let muteType = param;

                    // 학생한테 메시지 전송
                    let sbManagerId = $('#sbManagerId').val();
                    let sessionId = $('#chatSessionId').val();

                    let roomId = webrtc.v.oneChatRoomId;

                    const messageData = JSON.stringify({
                        'roomId'        : roomId,
                        'userId'        : sbManagerId,
                        'msgType'       : 'CONTROL',
                        'chatType'      : 'ONE',
                        'chatSessionId' : sessionId,
                        'content'       : 'VIDEO_VOLUME/'+muteType,
                        'fileUrl'       : '',
                        'newRoomId'     : ''
                    });
                    webrtc.v.stompClient.send('/app/chat/' + roomId + '/sendMessage', {}, messageData);

                    if ('mute' == muteType) {
                        $('#userVideoVolumeOn').show();
                        $('#userVideoVolumeOff').hide();

                    } else if ('unmute' == param) {
                        $('#userVideoVolumeOn').hide();
                        $('#userVideoVolumeOff').show();
                    }

                },

                controlMic: function(param) { // 마이크 제어

                    let muteType = param;

                    if ('mute' == muteType) {
                        webrtc.v.adaptor.muteLocalMic();
                    } else if ('unmute' == param) {
                        webrtc.v.adaptor.unmuteLocalMic();
                    }

                },

                controlVideoVolume: function(param, id) { // 비디오 볼륨 제어

                    let muteType = param;
                    let video = document.getElementById(id);

                    if ('mute' == muteType) {
                        video.muted = true;
                        video.volume = 0.00;
                    } else if ('unmute' == param) {
                        video.muted = false;
                        video.volume = 1.00;
                    }

                },

                chattingOneInit: function() {
                    $('#modal .userName').text('');
                    $('#sbUserIdOne').val('');
                    $('#userNameOne').val('');
                    $('.chattingOneUserName').text('');
                    $('#chattingOneContent').val('');

                    webrtc.v.oneChatRoomId = '';
                },

                chattingOneIntro: function(param, param2, param3) {
                    
                    webrtc.c.selectClassManagerRelationEndYnCheck();

                    let bitrate = $('#enterTime_'+param).text();

                    if ('-' == bitrate || '0' == bitrate) {
                        // 학생 비트 전송률이 없거나 0일 때
                        modalEvent.warning('', '상단 숫자가 0 이상일 경우에만 상담 가능합니다.');

                    } else if (fn_emptyCheck(webrtc.v.oneChatRoomId)) {
                        // 일대일 채팅 있는지 확인
                        modalEvent.warning('', '이미 상담 중인 학생이 있습니다.');

                    } else {

                        // 일대일 채팅 초기화
                        webrtc.f.chattingOneInit();

                        let sbUserId = param;
                        let userName = param2;
                        let userSessionId = param3;

                        $('#sbUserIdOne').val(sbUserId);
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
                            success: function(data) {

                                let sessionIdList = data.sessionIdList;

                                if (sessionIdList.includes(userSessionId)) {
                                    modalEvent.info('', userName+' 학생과 대화상담을\n진행하시겠습니까?', function() {
                                        webrtc.v.oneChatRoomId = '';

                                        let sbManagerId = $('#sbManagerId').val();
                                        let sbUserId = $('#sbUserIdOne').val();
                                        let sessionId = $('#chatSessionId').val();
                                        let type = $('#type').val();

                                        let roomId = webrtc.v.chatClassDetailId+'_'+sbManagerId+'_'+sbUserId+'_'+Date.now();
                                        webrtc.v.oneChatRoomId = roomId;

                                        webrtc.v.stompClient.subscribe('/topic/rooms/' + roomId, webrtc.f.subscribeCallback);

                                        // 채팅 메시지 전송 (새로운 roomId 전송)
                                        const messageData = JSON.stringify({
                                            'roomId'        : webrtc.v.chatClassDetailId,
                                            'userId'        : sbManagerId,
                                            'msgType'       : 'ENTER',
                                            'chatType'      : 'ONE',
                                            'chatSessionId' : sessionId,
                                            'content'       : '',
                                            'fileUrl'       : '',
                                            'type'          : type,
                                            'newRoomId'     : roomId
                                        });

                                        webrtc.v.stompClient.send('/app/chat/enterRoom', {}, messageData);


                                        // 일대일 채팅 메시지 전송 (스피커, 마이크 제어)
                                        webrtc.f.createSocketClassOne(roomId);

                                        // playVideoOne();

                                        // 학생 스피커 마이크 제어
                                        webrtc.f.controlVideoVolume('unmute', 'remoteVideo_'+sbUserId);
                                        webrtc.f.controlVideoVolumeUser('unmute');
                                        webrtc.f.controlMicUser('unmute');

                                        // 일대일 채팅 화면 표시
                                        $('#chattingOneBox').show();

                                        // 대화 내용 조회
                                        webrtc.c.selectListClassTalkContent();

                                        // 학년 및 레벨 표시
                                        let grade                = $('#grade_'+sbUserId).val();
                                        let koreanLevelName      = $('#koreanLevelName_'+sbUserId).val();
                                        let mathematicsLevelName = $('#mathematicsLevelName_'+sbUserId).val();
                                        let englishLevelName     = $('#englishLevelName_'+sbUserId).val();

                                        if (fn_emptyCheck(grade)) {
                                            $('#gradeName').show();
                                            $('#gradeName').text('초등 '+grade+'학년');
                                        } else {
                                            $('#gradeName').hide();
                                        }

                                        if (fn_emptyCheck(koreanLevelName) && fn_emptyCheck(mathematicsLevelName) && fn_emptyCheck(englishLevelName)) {
                                            $('#koreanLevelName').show();
                                            $('#mathematicsLevelName').show();
                                            $('#englishLevelName').show();

                                            $('#koreanLevelName').text('국어 : '+koreanLevelName);
                                            $('#mathematicsLevelName').text('수학 : '+mathematicsLevelName);
                                            $('#englishLevelName').text('영어 : '+englishLevelName);
                                        } else {
                                            $('#koreanLevelName').hide();
                                            $('#mathematicsLevelName').hide();
                                            $('#englishLevelName').hide();
                                        }

                                        // 상담 대기 리스트 조회
                                        let rows2 = $('[name=classTalk]');
                                        let videoList = $('[name=videoBox]');
                                        if (0<rows2.length) {
                                            $('#classUserRelationList2 li').removeClass('waiting');

                                            if (0<videoList.length) {
                                                for (let i=0; i<rows2.length; i++) {
                                                    for (let j=0; j<videoList.length; j++) {
                                                        if (rows2.eq(i).attr('id').split('_')[1] == videoList.eq(j).attr('id').split('_')[1]) {
                                                            videoList.eq(j).addClass('waiting');
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        $('#videoBox_'+sbUserId).addClass('first_waiting');
                                    });
                                } else {

                                    // 상담 취소 로직
                                    webrtc.v.stompClient.send('/app/chat/leaveRoom', {}, JSON.stringify({
                                        'roomId'  : webrtc.v.chatClassDetailId,
                                        'msgType'  : 'LEAVE',
                                        'chatType'  : 'TALK',
                                        'chatSessionId'  : '',
                                        'userId'  : sbUserId,
                                        'userName'  : userName,
                                        'type'  : type
                                    }));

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
                    }
                    
                },

                chattingOneEnter: function(e) { // 채팅 엔터 이벤트 (상담 메시지)

                    webrtc.c.selectClassManagerRelationEndYnCheck();

                    if (e.which) {
                        // 파이어폭스
                        if (e.which==13) {
                            //로그인 액션 스크립트
                            webrtc.f.insertClassTalkContentOne();
                        }
                    } else {
                        // 윈도우, 사파리, 크롬
                        if (event.keyCode==13) {
                            //로그인 액션 스크립트
                            webrtc.f.insertClassTalkContentOne();
                        }
                    }
                    
                },

                insertClassTalkContentOne: function() { // 수업 교실 메시지 전송 (상담 메시지)
                    
                    webrtc.c.selectClassManagerRelationEndYnCheck();

                    let roomId = webrtc.v.oneChatRoomId;
                    let userId = $('#sbManagerId').val();
                    let userName = $('#managerName').val();
                    let chatSessionId = $('#chatSessionId').val();
                    let content = $('#chattingOneContent').val();
                    let receiveId = $('#sbUserIdOne').val();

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
                            'roomId'        : roomId,
                            'userId'        : userId,
                            'userName'      : userName,
                            'msgType'       : 'MESSAGE',
                            'chatType'      : 'ONE',
                            'chatSessionId' : chatSessionId,
                            'content'       : content,
                            'fileUrl'       : '',
                            'type'          : 'M',
                            'sendId'        : userId,
                            'receiveId'     : receiveId,
                        });

                        webrtc.v.stompClient.send('/app/chat/' + roomId + '/sendMessage', {}, messageData);

                        $('#chattingOneContent').val('');
                    }
                    
                },

                createSocketClassOne: function(param) { // 일대일 소켓 생성

                    let sbManagerId = $('#sbManagerId').val();
                    let sbUserId = $('#sbUserIdOne').val();

                    let sessionId = $('#chatSessionId').val();

                    webrtc.f.controlMic('unmute');
                    webrtc.f.controlVideoVolumeUser('unmute');
                    webrtc.f.controlVideoVolume('unmute', 'remoteVideo_'+sbUserId);

                    const messageData = JSON.stringify({
                        'roomId'        : param,
                        'userId'        : sbManagerId,
                        'msgType'       : 'MESSAGE',
                        'chatType'      : 'ONE',
                        'chatSessionId' : sessionId,
                        'content'       : '',
                        'fileUrl'       : ''
                    });

                    webrtc.v.stompClient.send('/app/chat/' + param + '/sendMessage', {}, messageData);
                    
                },

                classTalk: function(rows, msgType, chatType) {
                    let listHTML = '';
                    let totalCount = 0;
                    if ('LEAVE' == msgType && 'ONE' == chatType) {
                        $('#classUserRelationList2 li').removeClass('first_waiting waiting');
                    } else {
                        $('#classUserRelationList2 li').removeClass('waiting');
                    }
                    if (0<rows.length) {
                        for (let i=0; i<rows.length; i++) {
                            let roomId = rows[i].roomId;
                            let userId = rows[i].userId;
                            let type = userId.substring(0, 1);

                            if ('U' == type && webrtc.v.chatClassDetailId == roomId) {
                                $('#videoBox_'+rows[i].userId).addClass('waiting');

                                listHTML += '<tr id="classTalk_'+rows[i].userId+'" class="chatting-one" data-userid="'+rows[i].userId+'" data-username="'+rows[i].userName+'" data-chatsessionid="'+rows[i].chatSessionId+'" name="classTalk">';
                                listHTML += '    <td>'+(i+1)+'</td>';
                                listHTML += '    <td>'+rows[i].userName+'</td>';
                                listHTML += '    <td id="classTalkEnterTime_'+rows[i].userId+'">-</td>';
                                listHTML += '    <input type="hidden" id="classTalkEnterDate_'+rows[i].userId+'" value="'+rows[i].enterDate+'">';
                                listHTML += '</tr>';

                                totalCount++;
                            }
                        }

                        $('#classTalkList').empty().html(listHTML).trigger('create');

                        webrtc.event();

                    } else {
                        $('#classTalkList').empty();
                    }

                    $('#classTalkTotalCount').text('('+totalCount+'명)');
                },

                fullScreenIntro: function(sbUserId) { // 전체화면 들어가기
                    console.log(sbUserId);
                    console.log(document.querySelector('#remoteVideo_'+sbUserId));
                    document.querySelector('#remoteVideo_'+sbUserId).requestFullscreen();
                },

                subscribeCallback: function(message) { // 메시지

                    let jsonMessage = JSON.parse(message.body);

                    let msgHTML = '';

                    let userId =  $('#sbManagerId').val();

                    if ('ENTER' == jsonMessage['msgType']) {
                        if ('ALL' == jsonMessage['chatType']) {
                            // 학생 리스트
                            let rows = jsonMessage['classUserRelationList'];
                            let listHTML = '';
                            let enterUserCount = 0;
                            if (0<rows.length) {
                                for (let i=0; i<rows.length; i++) {
                                    let roomId = rows[i].roomId;
                                    let userId = rows[i].userId;
                                    let type = userId.substring(0, 1);

                                    if ('U' == type && webrtc.v.chatClassDetailId == roomId) {
                                        enterUserCount++;
                                        listHTML = '';

                                        if (!fn_emptyCheck($('#video_'+rows[i].userId).val())) {
                                            listHTML += '    <li class="" id="videoBox_'+rows[i].userId+'" name="videoBox">';
                                            listHTML += '        <div class="screen_box">';
                                            listHTML += '            <div class="screen"><video id="remoteVideo_'+rows[i].userId+'" autoplay muted style="width:100%; height:100%;" name="userVideo"></video></div>';
                                            listHTML += '            <p class="user">'+rows[i].userName+'</p>';
                                            listHTML += '            <p class="entering_time" id="enterTime_'+rows[i].userId+'">-</p>';
                                            listHTML += '            <p class="finish_study" id="finishStudy_'+rows[i].userId+'" style="display:none;">학습완료</p>';
                                            listHTML += '            <button class="full_screen" id="fullScreenBtn" data-userid="'+rows[i].userId+'""><img src="/image/full.svg" alt="전체화면"></button>';
                                            listHTML += '            <button class="play"><img src="/image/play.svg" alt="재생"></button>';
                                            listHTML += '            <input type="hidden" id="video_'+rows[i].userId+'" value="'+rows[i].userId+'">';
                                            listHTML += '            <input type="hidden" id="enterDate_'+rows[i].userId+'" value="'+rows[i].enterDate+'">';
                                            listHTML += '            <input type="hidden" id="grade_'+rows[i].userId+'" value="'+rows[i].grade+'">';
                                            listHTML += '            <input type="hidden" id="koreanLevelName_'+rows[i].userId+'" value="'+rows[i].koreanLevelName+'">';
                                            listHTML += '            <input type="hidden" id="mathematicsLevelName_'+rows[i].userId+'" value="'+rows[i].mathematicsLevelName+'">';
                                            listHTML += '            <input type="hidden" id="englishLevelName_'+rows[i].userId+'" value="'+rows[i].englishLevelName+'">';
                                            listHTML += '        </div>';
                                            listHTML += '        <div class="btn_box">';
                                            listHTML += '            <button onClick="fn_selectListTodoUserIntro(\''+rows[i].userId+'\')">학습내역</button>';
                                            listHTML += '            <button class="chatting-one" data-userid="'+rows[i].userId+'" data-username="'+rows[i].userName+'" data-chatsessionid="'+rows[i].chatSessionId+'">상담하기</button>';
                                            listHTML += '            <button onClick="fn_updateMemoIntro(\''+rows[i].userId+'\')">메모장</button>';
                                            listHTML += '        </div>';
                                            listHTML += '    </li>';
                                        }

                                        $('#classUserRelationList2').append(listHTML);

                                        webrtc.event();
                                    }
                                }

                            } else {
                                $('#classUserRelationList2').empty();

                            }

                            $('#enterUserCount').text(enterUserCount);

                            // 상담 리스트
                            webrtc.f.classTalk(jsonMessage['classTalkList'], jsonMessage['msgType'], jsonMessage['chatType']);

                        } else if ('ONE' == jsonMessage['chatType']) {

                        } else if ('TALK' == jsonMessage['chatType']) {
                            // 상담 리스트
                            webrtc.f.classTalk(jsonMessage['classTalkList'], jsonMessage['msgType'], jsonMessage['chatType']);
                        }

                    } else if ('LEAVE' == jsonMessage['msgType']) {
                        if ('ALL' == jsonMessage['chatType']) {
                            // 학생 리스트 인원
                            let rows = jsonMessage['classUserRelationList'];
                            let enterUserCount = 0;
                            if (0<rows.length) {
                                for (let i=0; i<rows.length; i++) {
                                    let roomId = rows[i].roomId;
                                    let type = userId.substring(0, 1);
                                    if ('U' == type && webrtc.v.chatClassDetailId == roomId) {
                                        enterUserCount++;
                                    }
                                }
                            }
                            $("#enterUserCount").text(enterUserCount);


                            // 삭제
                            let sbUserId = jsonMessage["userId"];
                            $("#videoBox_"+sbUserId).remove();
                            $("#classTalk_"+sbUserId).remove();

                            webrtc.v.adaptor.stop(sbUserId);
                            webrtc.v.adaptor.leave(sbUserId);

                            if (webrtc.v.oneChatRoomId) {
                                if (webrtc.v.oneChatRoomId.includes(sbUserId)) {
                                    let sbManagerId = $('#sbManagerId').val();
                                    let sessionId = $('#chatSessionId').val();
                                    let receiveId = $('#sbUserIdOne').val();

                                    let roomId = webrtc.v.oneChatRoomId;

                                    const messageData = JSON.stringify({
                                        'roomId'        : roomId,
                                        'userId'        : sbManagerId,
                                        'msgType'       : 'LEAVE',
                                        'chatType'      : 'ONE',
                                        'chatSessionId' : sessionId,
                                        'content'       : '',
                                        'fileUrl'       : '',
                                        'newRoomId'     : webrtc.v.oneChatRoomId,
                                        'sendId'        : sbManagerId,
                                        'receiveId'     : receiveId,
                                    });
                                    webrtc.v.stompClient.send('/app/chat/leaveRoom', {}, messageData);


                                    $('#chattingOneBox').hide();

                                    webrtc.f.chattingOneInit();
                                }
                            }

                        } else if ('ONE' == jsonMessage['chatType']) {
                            webrtc.f.controlMic('mute');
                            webrtc.f.controlVideoVolume('mute', 'localVideo');
                            webrtc.f.controlVideoVolumeUser('mute');
                            webrtc.f.controlVideoVolumeUserAll2('mute'); // 모든 학생(리스트) 전부 mute

                            // 상담 리스트
                            webrtc.f.classTalk(jsonMessage['classTalkList'], jsonMessage['msgType'], jsonMessage['chatType']);

                        } else if ('TALK' == jsonMessage['chatType']) {
                            // 상담 리스트 갱신
                            // 상담 리스트
                            webrtc.f.classTalk(jsonMessage['classTalkList'], jsonMessage['msgType'], jsonMessage['chatType']);
                        }

                    } else if ('CONTROL' == jsonMessage['msgType']) {
                        if ('ALL' == jsonMessage['chatType']) {

                        } else if ('ONE' == jsonMessage['chatType']) {

                        }

                    } else if ('STUDY_FINISH' == jsonMessage['msgType']) {
                        if ('ALL' == jsonMessage['chatType']) {

                        } else if ('ONE' == jsonMessage['chatType']) {
                            $('#finishStudy_'+jsonMessage['userId']).show();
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

                                msgHTML += '<div class="me_box">';
                                msgHTML += '     <p class="speech_bubble">'+jsonMessage["content"]+'</p>';
                                msgHTML += '</div>';

                                allChattingList.append(msgHTML);
                            } else {
                                msgHTML += '<div class="you_box">';
                                msgHTML += '     <p class="student_name">'+jsonMessage["userId"]+'</p>';
                                msgHTML += '     <p class="speech_bubble">'+jsonMessage["content"]+'</p>';
                                msgHTML += '</div>';

                                allChattingList.append(msgHTML);
                            }
                        } else if ('ONE' == jsonMessage['chatType']) {
                            if (webrtc.v.oneChatRoomId == jsonMessage['roomId']) {
                                // 일대일 채팅
                                let oneChattingList = $('#oneChattingList');

                                if (userId == jsonMessage['userId']) {

                                    msgHTML += '<div class="me_box">';
                                    msgHTML += '     <p class="speech_bubble">'+jsonMessage["content"]+'</p>';
                                    msgHTML += '</div>';

                                    oneChattingList.append(msgHTML);
                                } else {
                                    msgHTML += '<div class="you_box">';
                                    msgHTML += '     <p class="student_name">'+jsonMessage["userName"]+'</p>';
                                    msgHTML += '     <p class="speech_bubble">'+jsonMessage["content"]+'</p>';
                                    msgHTML += '</div>';

                                    oneChattingList.append(msgHTML);
                                }

                                // 스크롤 아래로
                                $('#oneChattingList').scrollTop($('#oneChattingList')[0].scrollHeight);
                            }
                        }
                    }
                    
                },

                createSocketClass: function() { // 수업 교실 소켓 생성

                    webrtc.f.disconnectSocketClass();

                    let roomId = webrtc.v.chatClassDetailId;
                    let headers = {
                        userId : webrtc.v.tempSbManagerId,
                        roomId : webrtc.v.chatClassDetailId,
                        type : 'M'
                    }

                    let socket = new SockJS(fn_url()+'/chat');
                    webrtc.v.stompClient = Stomp.over(socket);
                    webrtc.v.stompClient.connect(headers, function(frame) {

                        let wsUrl = socket._transport.url; // ws://app.samhago.com/chat/909/mdjdluo5/websocket

                        let urlArray = wsUrl.split('/');
                        let sessionId = urlArray[5];

                        $('#chatSessionId').val(sessionId);

                        webrtc.v.stompClient.subscribe('/topic/rooms/' + roomId, webrtc.f.subscribeCallback);

                        let sbManagerId = $('#sbManagerId').val();
                        let managerName = $('#managerName').val();
                        let type = $('#type').val();
                        let enterDate = $('#enterDate').val();
                        let chatClassManagerRelationId = $('#chatClassManagerRelationId').val();

                        webrtc.v.stompClient.send('/app/chat/enterRoom', {}, JSON.stringify({
                            'roomId'  : roomId,
                            'msgType'  : 'ENTER',
                            'chatType'  : 'ALL',
                            'chatSessionId'  : sessionId,
                            'userId'  : sbManagerId,
                            'userName'  : managerName,
                            'type'  : type,
                            'enterDate'  : enterDate,
                            'chatClassManagerRelationId' : chatClassManagerRelationId,
                            'wsUrl' : wsUrl,
                        }));
                    });

                },

                disconnectSocketClass: function() { // 소켓 연결 해제
                    if (webrtc.v.stompClient !== null) {
                        webrtc.v.stompClient.disconnect();
                    }
                },

                mediaDeviceCheck: function() { // 카메라 확인
                    navigator.mediaDevices.enumerateDevices()
                        .then(function(devices) {
                            let hasVideoInput = devices.some(device => device.kind === 'videoinput');

                            if (hasVideoInput) {
                                // WebRTCAdaptor 초기화 등 추가 작업 수행
                                webrtc.v.cameraYn = 'Y';

                                // 선생님 - 수업 교실 릴레이션 등록
                                webrtc.c.insertClassManagerRelation();

                            } else {
                                // 카메라가 없을 때의 처리 로직
                                modalEvent.warning('', '카메라를 인식하지 못했습니다. 카메라 연결 후 다시 시도해 주세요.');
                            }
                        })
                        .catch(function(err) {
                            // console.log('장치 목록을 가져오는 중 오류가 발생했습니다: ' + err);
                        });
                },

            },

            c: {

                selectClassManagerRelationEndYnCheck: function() { // 종료 확인
                    $.ajax({
                        url: '/webclassmanagerrelation/selectClassManagerRelationEndYnCheck.do',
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
                        },
                        complete:function() {

                        }
                    });
                },

                selectListClassUserRelation: function(param) { // 접속인원, 퇴실인원 리스트 조회

                    webrtc.c.selectClassManagerRelationEndYnCheck();

                    let formData = new FormData();
                    formData.append('chatClassDetailId', webrtc.v.chatClassDetailId);
                    formData.append('endYn', param);

                    $.ajax({
                        url: encodeURI('/webclassuserrelation/selectListClassUserRelation.do'),
                        data: formData,
                        dataType: 'json',
                        processData: false,
                        contentType: false,
                        type: 'POST',
                        async: true,
                        success: function(data) {
                            if (data.msgCode=='0') {

                                $('#classUserRelationListModalTotalCount').text(data.totalCount);

                                let listHTML = '';
                                if (0<data.rows.length) {
                                    for (let i=0; i<data.rows.length; i++) {
                                        listHTML += '<tr>';
                                        listHTML += '    <td>'+data.rows[i].userName+'</td>';
                                        listHTML += '    <td>'+data.rows[i].gradeName+'</td>';
                                        listHTML += '    <td>'+data.rows[i].startTime+'</td>';
                                        listHTML += '    <td>'+data.rows[i].endTime+'</td>';
                                        listHTML += '</tr>';
                                    }

                                    $('#classUserRelationListModal1').empty().html(listHTML).trigger('create');
                                } else {
                                    $('#classUserRelationListModal1').empty();
                                }

                                $('#classUserRelationModal').modal({keyboard:false, backdrop:'static'});

                            } else if (data.msgCode=='-2') {
                                modalEvent.danger('로그인 오류', data.msgDesc, function() {
                                    fn_leftFormAction(data.returnUrl);
                                });
                            } else {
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

                selectListClassTalkContent: function() { // 메시지 리스트 조회 (상담 메시지)

                    webrtc.c.selectClassManagerRelationEndYnCheck();

                    let sbUserId = $('#sbUserIdOne').val();

                    let formData = new FormData();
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
                        async: true,
                        success: function(data) {
                            if (data.msgCode=='0') {
                                let listHTML = '';
                                if (data.rows.length>0) {

                                    for (let i=0; i<data.rows.length; i++) {
                                        if (sbUserId == data.rows[i].sendId) {
                                            listHTML += '<div class="you_box">';
                                            listHTML += '     <p class="student_name">'+data.rows[i].userName+'</p>';
                                            listHTML += '     <p class="speech_bubble">'+data.rows[i].content+'</p>';
                                            listHTML += '</div>';
                                        } else {
                                            listHTML += '<div class="me_box">';
                                            listHTML += '     <p class="speech_bubble">'+data.rows[i].content+'</p>';
                                            listHTML += '</div>';
                                        }
                                    }

                                    $('#oneChattingList').empty().html(listHTML).trigger('create');

                                } else {
                                    $('#oneChattingList').empty();
                                }

                                // 스크롤 아래로
                                $('#oneChattingList').scrollTop($('#oneChattingList')[0].scrollHeight);

                            } else if (data.msgCode=='-2') {
                                modalEvent.danger('로그인 오류', data.msgDesc, function() {
                                    fn_leftFormAction(data.returnUrl);
                                });
                            } else {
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

                insertClassManagerRelation: function() {
                    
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
                        url: encodeURI('/webclassmanagerrelation/insertClassManagerRelation.do'),
                        data: formData,
                        dataType: 'json',
                        processData: false,
                        contentType: false,
                        type: 'POST',
                        async: true,
                        success: function(data) {
                            if (data.msgCode=='0') {

                                $('#sbManagerId').val(data.sbManagerId);
                                $('#streamId').val(data.sbManagerId);
                                $('#managerName').val(data.managerName);
                                $('#type').val(data.type);
                                $('#enterDate').val(data.enterDate);

                                $('.managerName').text(data.managerName);
                                $('#chatClassManagerRelationId').val(data.chatClassManagerRelationId);

                                webrtc.v.insertClassManagerRelationYn = true;

                                webrtc.f.createSocketClass();
                            } else {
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

                deleteBroadcastsUserAPI: function() { // API 쌤하고 송출 사용자 제거

                    webrtc.v.deleteBroadcastsUserAPIFlag = true;

                    let formData = new FormData();
                    formData.append('roomId', webrtc.v.chatClassDetailId);
                    formData.append('userId', webrtc.v.tempSbManagerId);

                    $.ajax({
                        url: encodeURI('/webrtcapiutil/deleteBroadcastsUser.do'),
                        data: formData,
                        dataType: 'json',
                        processData: false,
                        contentType: false,
                        type: 'POST',
                        async: true,
                        success: function(data) {
                            if (data.msgCode=='0') {
                                setTimeout(function() {
                                    // 10초 후 플래그 false로 변경
                                    // 인터넷 연결이 다시 해제될 수 있는 가능성 때문에
                                    webrtc.v.deleteBroadcastsUserAPIFlag = false;
                                }, 10000);
                            }
                        },
                        error : function(xhr, status, error) {
                            modalEvent.danger('조회 오류', '정상적으로 수행되지 않았습니다. 인터넷에 연결되어 있는지 확인해 보시기 바랍니다.');
                        },
                        beforeSend:function(xhr) {
                            xhr.setRequestHeader('token', sessionStorage.getItem('token'));
                        },
                        complete:function() {

                        }
                    });
                    
                },

                selectListRoomBroadcastsUserAPI: function() { // API 쌤하고 방 리스트 & 송출 사용자 리스트 조회


                    let formData = new FormData();
                    formData.append('roomId', webrtc.v.chatClassDetailId);
                    formData.append('sbManagerId', webrtc.v.tempSbManagerId);

                    $.ajax({
                        url: encodeURI('/webrtcapiutil/selectListRoomBroadcastsUser.do'),
                        data: formData,
                        dataType: 'json',
                        processData: false,
                        contentType: false,
                        type: 'POST',
                        async: true,
                        success: function(data) {
                            if (data.msgCode=='0') {
                                let streamId = $('#streamId').val();
                                let roomData = data.rows;
                                let roomStreamList;
                                let streamIdList = data.rows2[0].streamIdList;
                                let joinYn = true;

                                if (0<roomData.length) {
                                    for (let i=0; i<roomData.length; i++) {
                                        let roomId = roomData[i].roomId;
                                        if (webrtc.v.chatClassDetailId == roomId) {
                                            roomStreamList = roomData[i].roomStreamList;

                                            // 방 안에 사용자가 없으면 joinRoom
                                            if (!roomStreamList.includes(streamId)) {
                                                webrtc.v.adaptor.joinRoom(webrtc.v.chatClassDetailId, webrtc.v.tempSbManagerId, 'legacy');
                                                joinYn = false;

                                                break;
                                            }
                                        }
                                    }
                                } else {
                                    webrtc.v.adaptor.joinRoom(webrtc.v.chatClassDetailId, webrtc.v.tempSbManagerId, 'legacy');

                                    joinYn = false;
                                }

                                if (joinYn) {
                                    // 송출 사용자 리스트에 없으면 joinRoom
                                    if (!streamIdList.includes(streamId)) {
                                        webrtc.v.adaptor.joinRoom(webrtc.v.chatClassDetailId, webrtc.v.tempSbManagerId, 'legacy');
                                    }
                                }
                            }

                        },
                        error : function(xhr, status, error) {
                            // modalEvent.danger('조회 오류', '정상적으로 수행되지 않았습니다. 인터넷에 연결되어 있는지 확인해 보시기 바랍니다.');
                        },
                        beforeSend:function(xhr) {
                            xhr.setRequestHeader('token', sessionStorage.getItem('token'));
                        },
                        complete:function() {
                            webrtc.v.selectListRoomAPIIntervalYn = true;
                        }
                    });
                    
                },

            },

            init: function () {
                webrtc.f.mediaDeviceCheck();

                webrtc.v.adaptor = new WebRTCAdaptor({
                    websocket_url: webrtc.v.websocketURL,
                    mediaConstraints: webrtc.v.mediaConstraints,
                    peerconnection_config: webrtc.v.pc_config,
                    localVideoId: 'localVideo',
                    isPlayMode: webrtc.v.playOnly,
                    onlyDataChannel: false,
                    debug: false,
                    bandwidth: 300,
                    callback: webrtc.f.callback,
                    callbackError: webrtc.f.callbackError
                });

                webrtc.event();

                // 시스템 시간 기준 세션 시간 재할당
                $(window).focus(function() {
                    if(webrtc.v.insertClassManagerRelationYn){
                        //시스템 시간으로 세션 시간 재할당
                        $.ajax({
                            url: '/webclassmanagerrelation/selectClassManagerRelationEndYnCheck.do',
                            type: 'post',
                            dataType: 'json',
                            success:function(data){
                                if (data.endYn == 'Y') {
                                    fn_logout();
                                }
                            },
                            error : function(xhr, status, error) {
                                modalEvent.danger('조회 오류', '정상적으로 수행되지 않았습니다. 인터넷에 연결되어 있는지 확인해 보시기 바랍니다.');
                            },
                            beforeSend:function(xhr){
                                xhr.setRequestHeader('token', sessionStorage.getItem('token'));
                            },
                            complete:function(){

                            }
                        });
                    }
                });

            },

            event: function () {

                $('.chatting-one').off('click').on('click', function(e) {
                    let userId = $(e.currentTarget).data('userid');
                    let userName = $(e.currentTarget).data('username');
                    let chatSessionId = $(e.currentTarget).data('chatsessionid');

                    console.log('성빈 : chatting-one click ! > ' + userId, userName, chatSessionId);

                   webrtc.f.chattingOneIntro(userId, userName, chatSessionId);
                });

                // 메세지 입력 이벤트
                $('input#chattingOneContent').off('keypress').on('keypress', function (e) {
                    webrtc.f.chattingOneEnter(e);
                });

                // 메세지 보내기 버튼 클릭 이벤트
                $('button#sendClassTalkBtn').off('click').on('click', function (e) {
                    webrtc.f.insertClassTalkContentOne();
                });

                // 상담 종료 버튼 클릭 이벤트
                $('button#endClassTalkBtn').off('click').on('click', function (e) {
                    webrtc.f.endChattingOne();
                });

                // 접속 인원 확인 클릭 이벤트
                $('li#enterUserBtn').off('click').on('click', function (e) {
                    webrtc.f.selectListClassUserRelationIntro('N');
                });

                // 퇴실 인원 확인 클릭 이벤트
                $('li#leaveUserBtn').off('click').on('click', function (e) {
                    webrtc.f.selectListClassUserRelationIntro('Y');
                });

                // 전체화면 클릭 이벤트
                $('button#fullScreenBtn').off('click').on('click', function (e) {
                    let userId = $(e.currentTarget).data('userid');
                    webrtc.f.fullScreenIntro(userId);
                });

            }
        }

        webrtc.init();

    });

}