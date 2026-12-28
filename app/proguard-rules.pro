# ML Kit은 이름으로 이 클래스를 찾아 빈 생성자로 만든다. 없으면 출시 빌드에서만 얼굴 인식이 죽는다.
-keep class * implements com.google.firebase.components.ComponentRegistrar { void <init>(); }
