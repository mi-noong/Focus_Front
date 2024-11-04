import 'dart:developer';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

class ReductionScreen extends StatefulWidget {
  const ReductionScreen({Key? key}) : super(key: key);

  @override
  _ReductionScreenState createState() => _ReductionScreenState();
}

class _ReductionScreenState extends State<ReductionScreen> {
  bool _isOverlayActive = false;
  static const platform = MethodChannel('com.example.focus/overlay');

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
    try {
      await platform.invokeMethod('createOverlay');
      log('Overlay Started');
    } catch (e) {
      print("Failed to create overlay: $e");
    }
  }

  Future<void> _stopFocusOverlay() async {
    try {
      await platform.invokeMethod('removeOverlay');
      log('Overlay Stopped');
    } catch (e) {
      print("Failed to stop overlay: $e");
    }
  }
}
