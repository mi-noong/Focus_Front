import 'package:flutter/material.dart';
import 'SplashScreen.dart';

void main() {
  runApp(MyApp());
}

class MyApp extends StatelessWidget {
  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Focus App',
      theme: ThemeData(
        primarySwatch: Colors.blue,
      ),
      home: SplashScreen(),
    );
  }
}

@pragma("vm:entry-point")
void overlayMain() {
  runApp(MaterialApp(
    debugShowCheckedModeBanner: false,
    home: Material(
      child: Center(
        child: Container(
          width: 800,
          height: 800,
          child: Center(
            child: Image.asset(
              'assets/focus_icon.png.png', // 여기에 사용하고 싶은 이미지 경로를 넣습니다.
              width: double.infinity, // 이미지 크기 조절
              height: double.infinity,
               fit: BoxFit.cover,
               // 이미지 비율 유지
            ),
          ),
        ),
      ),
    ),
  ));
}
