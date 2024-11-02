import 'dart:developer';
import 'package:flutter/material.dart';
import 'package:flutter_overlay_window/flutter_overlay_window.dart';

class ReductionScreen extends StatefulWidget {
  const ReductionScreen({Key? key}) : super(key: key);

  @override
  _ReductionScreenState createState() => _ReductionScreenState();
}

class _ReductionScreenState extends State<ReductionScreen> {
  bool _isOverlayActive = false; // 오버레이 활성화 상태 관리

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('FOCUS Reduction'),
      ),
      body: Center(
        child: ElevatedButton(
          onPressed: _toggleOverlay,
          style: ElevatedButton.styleFrom(
            backgroundColor: _isOverlayActive ? Colors.grey : Colors.blue,
            padding: const EdgeInsets.symmetric(vertical: 16, horizontal: 32),
            textStyle: const TextStyle(
              fontSize: 20,
              fontWeight: FontWeight.bold,
              color: Colors.white,
            ),
          ),
          child: Text(_isOverlayActive ? 'FOCUS 비활성화' : 'FOCUS 활성화'),
        ),
      ),
    );
  }

  Future<void> _toggleOverlay() async {
    if (_isOverlayActive) {
      await _stopFocusOverlay();
      setState(() {
        _isOverlayActive = false;
      });
    } else {
      await _startFocusOverlay();
      setState(() {
        _isOverlayActive = true;
      });
    }
  }

  Future<void> _startFocusOverlay() async {
    // 오버레이 권한 확인
    final isGranted = await FlutterOverlayWindow.isPermissionGranted();
    if (!isGranted) {
      final permissionGranted = await FlutterOverlayWindow.requestPermission();
      if (!permissionGranted!) {
        log('Overlay Permission is not Granted');
        return;
      }
    }

    // 오버레이 시작
    await FlutterOverlayWindow.showOverlay(
      height: 250, // 오버레이 높이
      width: 250, // 오버레이 너비
      overlayTitle: "", // 제목 비워두기
      overlayContent: "", // 내용 비워두기
      enableDrag: true, // 드래그 가능 여부
      startPosition: OverlayPosition(100, 100), // 오버레이 시작 위치 설정
    );

    log('Overlay Started');
  }

  Future<void> _stopFocusOverlay() async {
    await FlutterOverlayWindow.closeOverlay();
    log('Overlay Stopped');
  }
}

