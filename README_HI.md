# VIJAY AI – Android Starter Prototype

## Is build mein kya hai
- Android app interface
- Hindi voice input (device speech recognition)
- Text-to-speech
- Task text paste karke basic category detection
- Android screen-capture permission prompt (starter placeholder)

## Kya abhi included nahi hai
- Live screen OCR / continuous screen monitoring
- GPT/Gemini API connection
- Automatic Clickworker login, clicking, approval ya submission

Ye jaanbujhkar hai: Clickworker ke task-specific rules aur human-verification requirements ka respect karna zaroori hai. AI assistance sirf un tasks mein use karein jahan allowed ho. Is app ko AI identity chhupane ya platform checks bypass karne ke liye use na karein.

## Build
Android Studio mein project folder open karein, Gradle sync karein, phir Run dabayein.
Phone par build karne ke liye compatible Android IDE/Gradle environment chahiye; Android Studio easiest option hai.
Minimum Android: 8.0 (API 26). Compile SDK: 35.

## AI API next step
Production version mein API call ko secure backend se karna chahiye. API key ko APK ya source code mein hardcode na karein.
