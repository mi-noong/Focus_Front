import 'package:flutter/material.dart';
import 'package:focus/Reduction.dart';

class SettingScreen extends StatefulWidget {
  @override
  _SettingScreenState createState() => _SettingScreenState();
}

class _SettingScreenState extends State<SettingScreen> {
  bool _focusEnabled = false;
  bool _zoomEnabled = false;
  bool _colorContrastEnabled = false;
  bool _fullScreenZoomEnabled = false;
  bool _windowZoomEnabled = false;
  bool _shakeFeatureEnabled = false;

  void _toggleFocus() {
    setState(() {
      _focusEnabled = !_focusEnabled;
    });
    if(_focusEnabled){
      Navigator.push(
        context,
        MaterialPageRoute(builder: (context) => ReductionScreen()),
      );
    }
  }

  void _toggleZoom() {
    setState(() {
      _zoomEnabled = !_zoomEnabled;
    });
  }

  void _toggleColorContrast() {
    setState(() {
      _colorContrastEnabled = !_colorContrastEnabled;
    });
  }

  void _toggleFullScreenZoom() {
    setState(() {
      _fullScreenZoomEnabled = !_fullScreenZoomEnabled;
      if (_fullScreenZoomEnabled) {
        _windowZoomEnabled = false;
      }
    });
  }

  void _toggleWindowZoom() {
    setState(() {
      _windowZoomEnabled = !_windowZoomEnabled;
      if (_windowZoomEnabled) {
        _fullScreenZoomEnabled = false;
      }
    });
  }

  void _toggleShakeFeature() {
    setState(() {
      _shakeFeatureEnabled = !_shakeFeatureEnabled;
    });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(),
      body: SingleChildScrollView( // 스크롤 기능 추가
        child: Padding(
          padding: const EdgeInsets.all(8.0), // 여백을 줄임
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.center,
            children: [
              SizedBox(
                width: double.infinity, // 가로 크기를 맞춤
                child: ElevatedButton(
                  onPressed: _toggleFocus,
                  style: ElevatedButton.styleFrom(
                    textStyle: TextStyle(
                      fontSize: 20, // 텍스트 크기를 줄임
                      fontFamily: 'Arial',
                      fontWeight: FontWeight.bold,
                    ),
                    foregroundColor: Colors.black,
                    backgroundColor: _focusEnabled ? Colors.blue : Colors.grey[400],
                    padding: EdgeInsets.symmetric(vertical: 8),
                    shape: RoundedRectangleBorder(
                      borderRadius: BorderRadius.circular(8),
                    ),
                  ),
                  child: Text('FOCUS 활성화'),
                ),
              ),
              Container(
                width: double.infinity,
                child: Text(
                  '  화면 터치에 어려움이 있거나 인식이 어려운 경우 Assistive를 통해 기존 앱 접근성을 높여줄 수 있습니다.',
                  style: TextStyle(fontSize: 10),
                  textAlign: TextAlign.left,
                ),
              ),
              SizedBox(height: 14),
              SizedBox(
                width: double.infinity,
                child: ElevatedButton(
                  onPressed: _toggleZoom,
                  style: ElevatedButton.styleFrom(
                    textStyle: TextStyle(
                      fontSize: 20,
                      fontFamily: 'Arial',
                      fontWeight: FontWeight.bold,
                    ),
                    foregroundColor: Colors.black,
                    backgroundColor: _zoomEnabled ? Colors.blue : Colors.grey[400],
                    padding: EdgeInsets.symmetric(vertical: 8),
                    shape: RoundedRectangleBorder(
                      borderRadius: BorderRadius.circular(8),
                    ),
                  ),
                  child: Text('확대/축소'),
                ),
              ),
              Container(
                width: double.infinity,
                child: Text(
                  '  - 확대/축소하려면 두 손가락으로 이중 탭하기\n'
                      '  - 화면 상에서 이동하려면 두 손가락으로 드래그하기\n'
                      '  - 확대/축소를 변경하려면 두 손가락으로 이중 탭한 후 드래그하기',
                  style: TextStyle(fontSize: 10),
                  textAlign: TextAlign.left,
                ),
              ),
              SizedBox(height: 14),
              SizedBox(
                width: double.infinity,
                child: ElevatedButton(
                  onPressed: _toggleColorContrast,
                  style: ElevatedButton.styleFrom(
                    textStyle: TextStyle(
                      fontSize: 20,
                      fontFamily: 'Arial',
                      fontWeight: FontWeight.bold,
                    ),
                    foregroundColor: Colors.black,
                    backgroundColor: _colorContrastEnabled ? Colors.blue : Colors.grey[400],
                    padding: EdgeInsets.symmetric(vertical: 8),
                    shape: RoundedRectangleBorder(
                      borderRadius: BorderRadius.circular(8),
                    ),
                  ),
                  child: Text('색대비'),
                ),
              ),
              Container(
                width: double.infinity,
                child: Text(
                  '  색대비(반전모드) 실행을 통해 글자와 아이콘이 선명하게 나타날 수 있습니다.',
                  style: TextStyle(fontSize: 10),
                  textAlign: TextAlign.left,
                ),
              ),
              SizedBox(height: 14),
              SizedBox(
                width: double.infinity,
                child: ElevatedButton(
                  onPressed: _toggleFullScreenZoom,
                  style: ElevatedButton.styleFrom(
                    textStyle: TextStyle(
                      fontSize: 20,
                      fontFamily: 'Arial',
                      fontWeight: FontWeight.bold,
                    ),
                    foregroundColor: Colors.black,
                    backgroundColor: _fullScreenZoomEnabled ? Colors.blue : Colors.grey[400],
                    padding: EdgeInsets.symmetric(vertical: 8),
                    shape: RoundedRectangleBorder(
                      borderRadius: BorderRadius.circular(8),
                    ),
                  ),
                  child: Text('전체 화면 확대/축소'),
                ),
              ),
              Container(
                width: double.infinity,
                child: Text(
                  '  전체화면이 확대/축소 됩니다.',
                  style: TextStyle(fontSize: 10),
                  textAlign: TextAlign.left,
                ),
              ),
              SizedBox(height: 14),
              SizedBox(
                width: double.infinity,
                child: ElevatedButton(
                  onPressed: _toggleWindowZoom,
                  style: ElevatedButton.styleFrom(
                    textStyle: TextStyle(
                      fontSize: 20,
                      fontFamily: 'Arial',
                      fontWeight: FontWeight.bold,
                    ),
                    foregroundColor: Colors.black,
                    backgroundColor: _windowZoomEnabled ? Colors.blue : Colors.grey[400],
                    padding: EdgeInsets.symmetric(vertical: 8),
                    shape: RoundedRectangleBorder(
                      borderRadius: BorderRadius.circular(8),
                    ),
                  ),
                  child: Text('윈도우 확대/축소'),
                ),
              ),
              Container(
                width: double.infinity,
                child: Text(
                  '  윈도우 화면이 확대/축소됩니다.',
                  style: TextStyle(fontSize: 10),
                  textAlign: TextAlign.left,
                ),
              ),
              SizedBox(height: 14),
              SizedBox(
                width: double.infinity,
                child: ElevatedButton(
                  onPressed: _toggleShakeFeature,
                  style: ElevatedButton.styleFrom(
                    textStyle: TextStyle(
                      fontSize: 20,
                      fontFamily: 'Arial',
                      fontWeight: FontWeight.bold,
                    ),
                    foregroundColor: Colors.black,
                    backgroundColor: _shakeFeatureEnabled ? Colors.blue : Colors.grey[400],
                    padding: EdgeInsets.symmetric(vertical: 8),
                    shape: RoundedRectangleBorder(
                      borderRadius: BorderRadius.circular(8),
                    ),
                  ),
                  child: Text('흔들기 기능'),
                ),
              ),
              Container(
                width: double.infinity,
                child: Text(
                  '  FOCUS앱을 실행하고 휴대폰을 2번 흔들면 배달현황 화면으로 이동합니다.',
                  style: TextStyle(fontSize: 10),
                  textAlign: TextAlign.left,
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}