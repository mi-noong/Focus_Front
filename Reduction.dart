import 'dart:developer';
import 'package:dash_bubble/dash_bubble.dart';
import 'package:flutter/material.dart';

class ReductionScreen extends StatefulWidget {
  const ReductionScreen({Key? key}) : super(key: key);

  @override
  _ReductionScreenState createState() => _ReductionScreenState();
}

class _ReductionScreenState extends State<ReductionScreen> {
  bool _isBubbleActive = false; // 버블 활성화 상태 관리

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('FOCUS Reduction'),
      ),
      body: Center(
        child: ElevatedButton(
          onPressed: () => _isBubbleActive ? _stopFocusOverlay() : _startFocusOverlay(context),
          style: ElevatedButton.styleFrom(
            backgroundColor: _isBubbleActive ? Colors.grey : Colors.blue, // 활성화 상태에 따라 버튼 색상 설정
            padding: const EdgeInsets.symmetric(vertical: 16, horizontal: 32), // 패딩 설정
            textStyle: const TextStyle(
              fontSize: 20,
              fontWeight: FontWeight.bold,
              color: Colors.white, // 텍스트 색상 설정
            ),
          ),
          child: Text(_isBubbleActive ? 'FOCUS 비활성화' : 'FOCUS 활성화'), // 버튼 텍스트 변경
        ),
      ),
    );
  }

  Future<void> _startFocusOverlay(BuildContext context) async {
    // Overlay 권한 요청
    final isGranted = await DashBubble.instance.requestOverlayPermission();
    if (!isGranted) {
      log('Overlay Permission is not Granted');
      return;
    }

    // Bubble 시작
    final bubbleOptions = BubbleOptions(
      bubbleIcon: 'github_bubble', // 사용할 아이콘
      startLocationX: 0,
      startLocationY: 100,
      bubbleSize: 110, // 버블 크기를 100으로 설정
      opacity: 1,
      enableClose: true, // X 마크 표시를 활성화
      closeBehavior: CloseBehavior.following, // Bubble이 이동할 때 X 마크가 따라다님
      distanceToClose: 100,
      enableAnimateToEdge: true,
      enableBottomShadow: true,
      keepAliveWhenAppExit: false,
    );

    final notificationOptions = NotificationOptions(
      id: 1,
      title: 'Focus Overlay Activated',
      body: 'You can interact with the bubble',
      channelId: 'focus_notification',
      channelName: 'Focus Notification',
    );

    final hasStarted = await DashBubble.instance.startBubble(
      bubbleOptions: bubbleOptions,
      notificationOptions: notificationOptions,
      onTap: () {
        _logMessage('Bubble Tapped');
      },
      onTapDown: (x, y) {
        _logMessage('Bubble Tapped Down on: ${_getRoundedCoordinatesAsString(x, y)}');
      },
      onTapUp: (x, y) {
        _logMessage('Bubble Tapped Up on: ${_getRoundedCoordinatesAsString(x, y)}');
      },
      onMove: (x, y) {
        _logMessage('Bubble Moved to: ${_getRoundedCoordinatesAsString(x, y)}');
      },
    );

    if (hasStarted) {
      setState(() {
        _isBubbleActive = true; // 상태 업데이트
      });
      log('Bubble Started');
    } else {
      log('Bubble has not Started');
    }
  }

  Future<void> _stopFocusOverlay() async {
    await DashBubble.instance.stopBubble();
    setState(() {
      _isBubbleActive = false; // 상태 업데이트
    });
    log('Bubble Stopped');
  }

  void _logMessage(String message) {
    log(name: 'FOCUS Overlay', message);
  }

  String _getRoundedCoordinatesAsString(double x, double y) {
    return '${x.toStringAsFixed(2)}, ${y.toStringAsFixed(2)}';
  }
}

