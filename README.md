# المحلل الاستراتيجي — 400 يوم

هذه النسخة تحافظ على منهج `curriculum_400_days.json` الأصلي وتضيف Room + SM-2 + Google Maps + ViewBinding + البحث والمراجعات وحفظ التحليلات.

## قبل البناء
1. افتح المشروع في Android Studio.
2. استبدل `YOUR_GOOGLE_MAPS_API_KEY` في `app/src/main/AndroidManifest.xml` بمفتاح Google Maps فعال. بدون المفتاح قد لا تظهر الخريطة، بينما بقية التطبيق تعمل.
3. نفّذ Gradle Sync ثم Build > Build APK(s).

## التخزين
في أول تشغيل يتم استيراد الـ400 يوم من `res/raw/curriculum_400_days.json` إلى Room. بعد ذلك تصبح حالة الإنجاز والملاحظات وجدول المراجعة محفوظة محليًا.

## التكرار المتباعد
التقييم من 0 إلى 5 يطبق خوارزمية SM-2 المبسطة ويحسب `repetitionCount`, `intervalDays`, `easeFactor`, و`nextReviewTimestamp`.
