# CyberX AI Android

এটি Qwen 2.5 1.5B মডেলকে ফোনের স্থানীয় Ollama সার্ভারের মাধ্যমে ব্যবহার করে।

## APK build
1. এই ZIP GitHub repository-তে upload করুন এবং `main` branch-এ commit করুন।
2. GitHub-এর Actions tab খুলুন।
3. `Build CyberX APK` workflow চালান বা push-এর পর শেষ হওয়া পর্যন্ত অপেক্ষা করুন।
4. Workflow run-এর Artifacts থেকে `CyberX-AI-debug` ডাউনলোড করুন।
5. ZIP extract করে `app-debug.apk` ইনস্টল করুন।

## ফোনে চালানো
Termux-এ Ollama server চালু রাখুন:
`ollama serve`

মডেল আগে থেকে ইনস্টল থাকতে হবে:
`ollama pull qwen2.5:1.5b`

তারপর CyberX AI অ্যাপ খুলে প্রশ্ন করুন। অ্যাপটি `127.0.0.1:11434`-এ স্থানীয় Ollama API ব্যবহার করে।

## সীমাবদ্ধতা
- APK নিজে মডেল বহন করে না; Ollama ও Qwen মডেল আলাদাভাবে ফোনে থাকতে হবে।
- Android ব্যাকগ্রাউন্ডে Termux বন্ধ করে দিতে পারে; প্রয়োজন হলে Termux-এর battery optimization বন্ধ করুন।
- এই প্রথম সংস্করণটি debug APK; Play Store release-এর জন্য signing ও hardening প্রয়োজন।
- AI-এর উত্তর ভুল হতে পারে; গুরুত্বপূর্ণ নিরাপত্তা সিদ্ধান্ত যাচাই করুন।
