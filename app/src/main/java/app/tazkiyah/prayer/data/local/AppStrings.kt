package app.tazkiyah.prayer.data.local

/**
 * Dictionary mapping core English UI strings to Hindi, Urdu, and Persian
 * so every screen updates immediately across all 5 supported languages.
 */
object AppStrings {

    private data class Multi(val hi: String, val ur: String, val fa: String)

    private val map: Map<String, Multi> = mapOf(
        // App & Navigation
        "Tazkiyah" to Multi("तज़कियाह", "تزکیہ", "تزکیه"),
        "Salah, Quran & Hadith" to Multi("नमाज़, क़ुरआन और हदीस", "نماز، قرآن اور حدیث", "نماز، قرآن و حدیث"),
        "Home" to Multi("होम", "ہوم", "خانه"),
        "Quran" to Multi("क़ुरआन", "قرآن", "قرآن"),
        "Hadith" to Multi("हदीस", "حدیث", "حدیث"),
        "Dua" to Multi("दुआ", "دعا", "دعا"),
        "Mosque" to Multi("मस्जिद", "مسجد", "مسجد"),
        "Press back again to exit" to Multi("बाहर निकलने के लिए फिर से बैक दबाएं", "باہر نکلنے کے لیے دوبارہ بیک دبائیں", "برای خروج دوباره بازگشت را بزنید"),

        // Home & Prayer Times
        "Remaining" to Multi("शेष समय", "باقی وقت", "زمان باقی‌مانده"),
        "Current Waqt" to Multi("वर्तमान वक़्त", "موجودہ وقت", "وقت فعلی"),
        "Next Waqt" to Multi("अगला वक़्त", "اگلا وقت", "وقت بعدی"),
        "Active Waqt" to Multi("सक्रिय वक़्त", "جاری وقت", "وقت جاری"),
        "Today's 5 Daily Prayers" to Multi("आज की ५ वक़्त नमाज़", "آج کی 5 وقت کی نمازیں", "نمازهای پنج‌گانه امروز"),
        "Qibla Compass" to Multi("क़िब्ला कम्पास", "قبلہ کمپاس", "قبله‌نما"),
        "Nearby Mosques" to Multi("नज़दीकी मस्जिदें", "قریبی مساجد", "مساجد نزدیک"),
        "Digital Tasbih" to Multi("डिजिटल तस्बीह", "ڈیجیٹل تسبیح", "تسبیح دیجیتال"),
        "Sunrise, Sunset & Fasting Times" to Multi("सूर्योदय, सूर्यास्त और रोज़ा", "طلوع، غروب اور روزے کے اوقات", "طلوع، غروب و اوقات روزه"),
        "Suhoor Ends" to Multi("सहरी समाप्त", "اختتامِ سحری", "پایان سحر"),
        "Sunrise" to Multi("सूर्योदय", "طلوعِ آفتاب", "طلوع آفتاب"),
        "Sunset / Iftar" to Multi("सूर्यास्त / इफ़्तार", "غروبِ آفتاب / افطار", "غروب آفتاب / افطار"),
        "Nafl Prayer Schedule" to Multi("नफ़्ल नमाज़ का समय", "نوافل کے اوقات", "اوقات نمازهای نافله"),
        "Daily Quran Ayah" to Multi("आज की क़ुरआन आयत", "آج کی قرآنی آیت", "آیه قرآن امروز"),
        "Daily Sahih Hadith" to Multi("आज की सहीह हदीस", "آج کی صحیح حدیث", "حدیث صحیح امروز"),
        "Copy" to Multi("कॉपी", "کاپی", "کپی"),
        "Share" to Multi("शेयर", "شیئر", "اشتراک‌گذاری"),
        "Ayah copied" to Multi("आयत कॉपी हो गई", "آیت کاپی ہو گئی", "آیه کپی شد"),
        "Hadith copied" to Multi("हदीस कॉपी ہو گئی", "حدیث کاپی ہو گئی", "حدیث کپی شد"),
        "Copied" to Multi("कॉपी हो गया", "کاپی ہو گیا", "کپی شد"),

        // Prayer names
        "Fajr" to Multi("फ़ज्र", "فجر", "فجر"),
        "Dhuhr" to Multi("ज़ुहर", "ظہر", "ظهر"),
        "Asr" to Multi("अस्र", "عصر", "عصر"),
        "Maghrib" to Multi("मग़रिब", "مغرب", "مغرب"),
        "Isha" to Multi("ईशा", "عشاء", "عشاء"),
        "Jummah" to Multi("जुमा", "جمعہ", "جمعه"),
        "Dawn Prayer" to Multi("भोर की नमाज़", "صبح کی نماز", "نماز صبح"),
        "Noon Prayer" to Multi("दोपहर की नमाज़", "دوپہر کی نماز", "نماز ظهر"),
        "Afternoon Prayer" to Multi("अस्र की नमाज़", "عصر کی نماز", "نماز عصر"),
        "Sunset Prayer" to Multi("शाम की नमाज़", "شام کی نماز", "نماز مغرب"),
        "Night Prayer" to Multi("रात की नमाज़", "رات کی نماز", "نماز شب"),

        // Ramadan Countdown
        "Ramadan Countdown" to Multi("रमज़ान उल्टी गिनती", "رمضان کاؤنٹ ڈاؤن", "شمارش معکوس رمضان"),
        "Days" to Multi("दिन", "دن", "روز"),
        "Hrs" to Multi("घंटे", "گھنٹے", "ساعت"),
        "Mins" to Multi("मिनट", "منٹ", "دقیقه"),

        // Quran, Hadith, Dua
        "Al-Quran Al-Kareem" to Multi("अल-क़ुरआन अल-करीम", "القرآن الکریم", "قرآن کریم"),
        "114 Surahs • Arabic with Translation" to Multi("114 सूरह • अरबी और अनुवाद", "114 سورتیں • عربی اور ترجمہ", "۱۱۴ سوره • عربی و ترجمه"),
        "Search Surah by name or number..." to Multi("नाम या नंबर से सूरह खोजें...", "نام یا نمبر سے سورت تلاش کریں...", "جستجوی سوره با نام یا شماره..."),
        "All Surahs (114)" to Multi("सभी सूरह (114)", "تمام سورتیں (114)", "همه سوره‌ها (۱۱۴)"),
        "Makki (86)" to Multi("मक्की (86)", "مکی (86)", "مکی (۸۶)"),
        "Madani (28)" to Multi("मदनी (28)", "مدنی (28)", "مدنی (۲۸)"),
        "Loading Surah..." to Multi("सूरह लोड हो रही है...", "سورت لوڈ ہو رہی ہے...", "در حال بارگذاری سوره..."),
        "Hadith Collections" to Multi("हदीस संग्रह", "کتبِ حدیث", "مجموعه احادیث"),
        "Kutub al-Sittah — The Six Canonical Hadith Books" to Multi("कुतुब अल-सित्तह — छह प्रामाणिक पुस्तकें", "صحاحِ ستہ — حدیث کی چھ مستند کتابیں", "صحاح سته — شش کتاب معتبر حدیث"),
        "Search book or author..." to Multi("पुस्तक या लेखक खोजें...", "کتاب یا مصنف تلاش کریں...", "جستجوی کتاب یا مؤلف..."),
        "Hadith of the Day" to Multi("आज की हदीस", "آج کی حدیث", "حدیث امروز"),
        "Search Hadith by Number" to Multi("नंबर से हदीस खोजें", "نمبر سے حدیث تلاش کریں", "جستجوی حدیث با شماره"),
        "Find" to Multi("खोजें", "تلاش", "جستجو"),
        "Loading Hadiths..." to Multi("हदीस लोड हो रही हैं...", "احادیث لوڈ ہو رہی ہیں...", "در حال بارگذاری احادیث..."),
        "Retry" to Multi("पुनः प्रयास करें", "دوبارہ کوشش کریں", "تلاش مجدد"),
        "Daily Duas & Dhikr" to Multi("दैनिक दुआएं और ज़िक्र", "روزمرہ کی دعائیں اور اذکار", "دعاها و اذکار روزانه"),
        "Transliteration" to Multi("उच्चारण", "تلفظ", "تلفظ"),
        "Translation" to Multi("अनुवाद", "ترجمہ", "ترجمه"),

        // Mosque
        "Find Mosques" to Multi("मस्जिद खोजें", "مساجد تلاش کریں", "جستجوی مساجد"),
        "Verified mosques, Jama'at schedule & Google Maps" to Multi("सत्यापित मस्जिदें, जमाअत समय और मैप्स", "مصدقہ مساجد، اوقاتِ جماعت اور گوگل میپس", "مساجد معتبر، اوقات جماعت و نقشه"),
        "Mosque Search & Location" to Multi("मस्जिद खोज और स्थान", "مسجد کی تلاش اور مقام", "جستجوی مسجد و موقعیت"),
        "Search by mosque name or area..." to Multi("मस्जिद का नाम या क्षेत्र लिखें...", "مسجد کا نام یا علاقہ لکھیں...", "نام مسجد یا منطقه را بنویسید..."),
        "Find Nearby on Google Maps" to Multi("Google Maps पर खोजें", "گوگل میپس پر قریبی مساجد تلاش کریں", "جستجوی مساجد در گوگل مپس"),
        "Add Mosque" to Multi("मस्जिद जोड़ें", "مسجد شامل کریں", "افزودن مسجد"),
        "All" to Multi("सभी", "تمام", "همه"),
        "Women Space" to Multi("महिला स्थान", "خواتین کی جگہ", "بخش بانوان"),
        "Wudu" to Multi("वज़ू", "وضو خانہ", "وضوخانه"),
        "Parking" to Multi("पार्किंग", "پارکنگ", "پارکینگ"),
        "Wheelchair" to Multi("व्हीलचेयर", "وہیل چیئر", "ویلچر"),
        "No matching mosques found" to Multi("कोई मस्जिद नहीं मिली", "کوئی مسجد نہیں ملی", "مسجدی یافت نشد"),
        "Clear Search" to Multi("खोज साफ़ करें", "تلاش صاف کریں", "پاک کردن جستجو"),
        "Jama'at Schedule" to Multi("जमाअत का समय", "اوقاتِ جماعت", "برنامه جماعت"),
        "Facilities" to Multi("सुविधाएं", "سہولیات", "امکانات"),
        "Directions on Google Maps" to Multi("Google Maps दिशा-निर्देश", "گوگل میپس پر راستہ دیکھیں", "مسیریابی در گوگل مپس"),

        // Settings, Calendar, Notifications, District, Drawer
        "Settings" to Multi("सेटिंग्स", "سیٹنگز", "تنظیمات"),
        "App Theme" to Multi("ऐप थीम", "ایپ تھیم", "تم برنامه"),
        "Light Theme" to Multi("लाइट थीम", "لائٹ تھیم", "تم روشن"),
        "Dark Theme" to Multi("डार्क थीम", "ڈارک تھیم", "تم تاریک"),
        "Night-Red Theme (Eye Comfort)" to Multi("नाइट-रेड थीम", "نائٹ ریڈ تھیم", "تم شبانه قرمز"),
        "App Language" to Multi("ऐप भाषा", "ایپ کی زبان", "زبان برنامه"),
        "Monthly Prayer Schedule" to Multi("मासिक नमाज़ कैलेंडर", "ماہانہ نماز کیلنڈر", "تقویم ماهانه نماز"),
        "Select District / City" to Multi("जिला / शहर चुनें", "ضلع / شہر منتخب کریں", "انتخاب شهر / منطقه"),
        "Search district or city..." to Multi("जिला या शहर खोजें...", "ضلع یا شہر تلاش کریں...", "جستجوی شهر یا منطقه..."),
        "Daily Notifications & Adhan" to Multi("दैनिक सूचनाएं और अज़ान", "روزانہ اطلاعات اور اذان", "اعلان‌های روزانه و اذان"),
        "Play Adhan chime at Waqt start" to Multi("वक़्त शुरू होने पर अज़ान सुनाएं", "وقت شروع ہونے پر اذان کی آواز چلائیں", "پخش نوای اذان در شروع وقت"),
        "Enable Alerts" to Multi("अलर्ट चालू करें", "اطلاعات فعال کریں", "فعال‌سازی اعلان"),
        "Test Alert" to Multi("टेस्ट अलर्ट", "ٹیسٹ الرٹ", "تست اعلان"),
        "Play Adhan" to Multi("अज़ान सुनें", "اذان سنیں", "پخش اذان"),
        "Login / Account" to Multi("लॉगिन / खाता", "لاگ ان / اکاؤنٹ", "ورود / حساب کاربری"),
        "Profile" to Multi("प्रोफ़ाइल", "پروفائل", "پروفایل"),
        "Login" to Multi("लॉगिन", "لاگ ان", "ورود"),
        "Developer Info" to Multi("डेवलपर जानकारी", "ڈویلپر کی معلومات", "اطلاعات توسعه‌دهنده"),
        "Monthly Prayer Calendar" to Multi("मासिक नमाज़ कैलेंडर", "ماہانہ نماز کیلنڈر", "تقویم ماهانه نماز"),
        "App Settings & Theme" to Multi("सेटिंग्स और थीम", "سیٹنگز اور تھیم", "تنظیمات و تم"),
        "Script:" to Multi("फ़ॉन्ट:", "رسم الخط:", "خط:"),
        "Amiri" to Multi("अमीरी", "امیری", "امیری"),
        "IndoPak" to Multi("इंडोपाक", "انڈوپاک", "اندوپاک"),
        "Uthmani" to Multi("उस्मानी", "عثمانی", "عثمانی")
    )

    fun forEn(enKey: String, lang: Lang): String? {
        val m = map[enKey] ?: return null
        return when (lang) {
            Lang.HI -> m.hi
            Lang.UR -> m.ur
            Lang.FA -> m.fa
            else -> null
        }
    }

    fun prayerName(id: String, lang: Lang, defaultBn: String, defaultEn: String): String {
        if (lang == Lang.BN) return defaultBn
        if (lang == Lang.EN) return defaultEn
        return forEn(defaultEn, lang) ?: defaultEn
    }
}
