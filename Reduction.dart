import 'dart:developer';
import 'package:dash_bubble/dash_bubble.dart';
import 'package:flutter/material.dart';

class ReductionScreen extends StatelessWidget {
  const ReductionScreen({Key? key}) : super(key: key);

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('FOCUS Reduction'),
      ),
      body: Center(
        child: ElevatedButton(
          onPressed: () => _startFocusOverlay(context),
          child: const Text('Activate FOCUS'),
        ),
      ),
    );
  }

  Future<void> _startFocusOverlay(BuildContext context) async {
    // Overlay 권한 요청
    final isGranted = await DashBubble.instance.requestOverlayPermission();
    if (!isGranted) {
      _showSnackBar(context, 'Overlay Permission is not Granted');
      return;
    }

    // Bubble 시작
    final bubbleOptions = BubbleOptions(
      bubbleIcon: 'github_bubble', // 사용할 아이콘
      startLocationX: 0,
      startLocationY: 100,
      bubbleSize: 60,
      opacity: 1,
      enableClose: true,
      closeBehavior: CloseBehavior.following,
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
        _logMessage(context, 'Bubble Tapped');
      },
      onTapDown: (x, y) {
        _logMessage(context, 'Bubble Tapped Down on: ${_getRoundedCoordinatesAsString(x, y)}');
      },
      onTapUp: (x, y) {
        _logMessage(context, 'Bubble Tapped Up on: ${_getRoundedCoordinatesAsString(x, y)}');
      },
      onMove: (x, y) {
        _logMessage(context, 'Bubble Moved to: ${_getRoundedCoordinatesAsString(x, y)}');
      },
    );

    if (hasStarted) {
      _showSnackBar(context, 'Bubble Started');
    } else {
      _showSnackBar(context, 'Bubble has not Started');
    }
  }

  void _logMessage(BuildContext context, String message) {
    log(name: 'FOCUS Overlay', message);
    _showSnackBar(context, message);
  }

  void _showSnackBar(BuildContext context, String message) {
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(
        content: Text(message),
        duration: const Duration(seconds: 2),
      ),
    );
  }

  String _getRoundedCoordinatesAsString(double x, double y) {
    return '${x.toStringAsFixed(2)}, ${y.toStringAsFixed(2)}';
  }
}
