import 'package:flutter/material.dart';
import 'SettingScreen.dart';

class SelectAppScreen extends StatelessWidget {
  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: Column(
        mainAxisAlignment: MainAxisAlignment.start, // 위쪽으로 정렬
        crossAxisAlignment: CrossAxisAlignment.center,
        children: [
          Image.asset(
            'assets/logo.png', // 로고 이미지 경로
            width: 400, // 이미지 크기 조절
            height: 300,
            alignment: Alignment.center,
          ),
          SizedBox(
            width: 300, // 버튼의 너비를 고정
            child: ElevatedButton(
              onPressed: () {
                // 배달의 민족 앱 실행 로직
                Navigator.push(
                  context,
                  MaterialPageRoute(builder: (context) => SettingScreen()),
                );
              },
              style: ElevatedButton.styleFrom(
                textStyle: TextStyle(
                  fontSize: 38, // 텍스트 크기
                  fontFamily: 'Arial', // 폰트 패밀리
                  fontWeight: FontWeight.bold, // 굵기
                ),
                foregroundColor: Colors.black,
                backgroundColor: Colors.grey[400],
                padding: EdgeInsets.symmetric(vertical: 10), // 수직 패딩 조정
                shape: RoundedRectangleBorder(
                  borderRadius: BorderRadius.circular(10), // 모서리 둥글게
                ),
              ),
              child: Text('배달의 민족'),
            ),
          ),
          SizedBox(height: 50), // 버튼 사이 여백 늘리기
          SizedBox(
            width: 300, // 버튼의 너비를 고정
            child: ElevatedButton(
              onPressed: () {
                // 쿠팡이츠 앱 실행 로직
                Navigator.push(
                  context,
                  MaterialPageRoute(builder: (context) => SettingScreen()),
                );
              },
              style: ElevatedButton.styleFrom(
                textStyle: TextStyle(
                  fontSize: 38, // 텍스트 크기
                  fontFamily: 'Arial', // 폰트 패밀리
                  fontWeight: FontWeight.bold, // 굵기
                ),
                foregroundColor: Colors.black,
                backgroundColor: Colors.grey[400],
                padding: EdgeInsets.symmetric(vertical: 10), // 수직 패딩 조정
                shape: RoundedRectangleBorder(
                  borderRadius: BorderRadius.circular(10), // 모서리 둥글게
                ),
              ),
              child: Text('쿠팡이츠'),
            ),
          ),
          SizedBox(height: 50), // 버튼 사이 여백 늘리기
          SizedBox(
            width: 300, // 버튼의 너비를 고정
            child: ElevatedButton(
              onPressed: () {
                // 요기요 앱 실행 로직
                Navigator.push(
                  context,
                  MaterialPageRoute(builder: (context) => SettingScreen()),
                );
              },
              style: ElevatedButton.styleFrom(
                textStyle: TextStyle(
                  fontSize: 38, // 텍스트 크기
                  fontFamily: 'Arial', // 폰트 패밀리
                  fontWeight: FontWeight.bold, // 굵기
                ),
                foregroundColor: Colors.black,
                backgroundColor: Colors.grey[400],
                padding: EdgeInsets.symmetric(vertical: 10), // 수직 패딩 조정
                shape: RoundedRectangleBorder(
                  borderRadius: BorderRadius.circular(10), // 모서리 둥글게
                ),
              ),
              child: Text('요기요'),
            ),
          ),
        ],
      ),
    );
  }
}
