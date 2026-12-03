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
        "Uthmani" to Multi("उस्मानी", "عثمانی", "عثمانی"),

        // Additional UI strings across all screens & modals
        "Language" to Multi("भाषा", "زبان", "زبان"),
        "Notifications" to Multi("सूचनाएं", "اطلاعات", "اعلان‌ها"),
        "Switch Theme" to Multi("थीम बदलें", "تھیم تبدیل کریں", "تغییر تم"),
        "Location" to Multi("स्थान", "مقام", "موقعیت"),
        "Monthly Calendar" to Multi("मासिक कैलेंडर", "ماہانہ کیلنڈر", "تقویم ماهانه"),
        "Toggle Alarm" to Multi("अलार्म चालू/बंद", "الارم آن/آف", "تغییر زنگ هشدار"),
        "Back" to Multi("वापस", "واپس", "بازگشت"),
        "OK" to Multi("ठीक है", "ٹھیک ہے", "تأیید"),
        "Clear" to Multi("साफ़ करें", "صاف کریں", "پاک کردن"),
        "Search" to Multi("खोजें", "تلاش کریں", "جستجو"),
        "Close" to Multi("बंद करें", "بند کریں", "بستن"),
        "Reference" to Multi("संदर्भ", "حوالہ", "منبع"),
        "Auto-select via GPS" to Multi("GPS से स्वचालित चुनें", "GPS سے خودکار منتخب کریں", "انتخاب خودکار با GPS"),
        "Could not detect GPS location" to Multi("GPS स्थान नहीं मिला", "GPS مقام معلوم نہیں ہو سکا", "موقعیت GPS یافت نشد"),
        "Location permission denied" to Multi("स्थान की अनुमति नहीं मिली", "مقام کی اجازت نہیں دی گئی", "دسترسی به موقعیت رد شد"),
        "Please turn on device GPS" to Multi("कृपया डिवाइस का GPS चालू करें", "براہ کرم ڈیوائس کا GPS آن کریں", "لطفاً GPS دستگاه را روشن کنید"),
        "Please enable device Location (GPS)" to Multi("कृपया डिवाइस की लोकेशन (GPS) चालू करें", "براہ کرم ڈیوائس کی لوکیشن (GPS) آن کریں", "لطفاً موقعیت مکانی (GPS) دستگاه را فعال کنید"),
        "Location permission required" to Multi("लोकेशन अनुमति आवश्यक है", "لوکیشن کی اجازت درکار ہے", "مجوز موقعیت مکانی لازم است"),

        // Hadith
        "Hadith #" to Multi("हदीस #", "حدیث #", "حدیث #"),
        "e.g., 1, 13, 2564" to Multi("उदा. 1, 13, 2564", "مثلاً 1, 13, 2564", "مثلاً 1، 13، 2564"),
        "Search Result:" to Multi("खोज परिणाम:", "تلاش کا نتیجہ:", "نتیجه جستجو:"),
        "No hadiths found in this chapter." to Multi("इस अध्याय में कोई हदीस नहीं मिली।", "اس باب میں کوئی حدیث نہیں ملی۔", "حدیثی در این باب یافت نشد."),

        // Quran
        "Loading online recitation (internet required)" to Multi("ऑनलाइन तिलावत लोड हो रही है (इंटरनेट आवश्यक)", "آن لائن تلاوت لوڈ ہو رہی ہے (انٹرنیٹ درکار ہے)", "در حال بارگذاری تلاوت آنلاین (نیاز به اینترنت)"),
        "Could not play audio (check internet connection)" to Multi("ऑडियो नहीं चल सका (इंटरनेट जांचें)", "آڈیو نہیں چل سکی (انٹرنیٹ چیک کریں)", "پخش صوت ناموفق بود (اتصال اینترنت را بررسی کنید)"),

        // Calendar
        "Date" to Multi("तारीख", "تاریخ", "تاریخ"),
        "Day" to Multi("दिन", "دن", "روز"),
        "Print PDF" to Multi("PDF प्रिंट करें", "PDF پرنٹ کریں", "چاپ PDF"),
        "Prepared by: Tazkiyah Islamic Companion App" to Multi("तज़कियाह इस्लामिक ऐप द्वारा तैयार", "تزکیہ اسلامی ایپ کی طرف سے تیار کردہ", "تهیه‌شده توسط برنامه اسلامی تزکیه"),
        "Generated using accurate solar calculation • Tazkiyah App" to Multi("सटीक सौर गणना द्वारा निर्मित • तज़कियाह ऐप", "درست شمسی حساب سے تیار کردہ • تزکیہ ایپ", "تولیدشده با محاسبات دقیق خورشیدی • تزکیه"),

        // Mosque
        "Add New Mosque" to Multi("नई मस्जिद जोड़ें", "نئی مسجد شامل کریں", "افزودن مسجد جدید"),
        "Edit Mosque" to Multi("मस्जिद संपादित करें", "مسجد میں ترمیم کریں", "ویرایش مسجد"),
        "Mosque Name" to Multi("मस्जिद का नाम", "مسجد کا نام", "نام مسجد"),
        "Area" to Multi("क्षेत्र", "علاقہ", "منطقه"),
        "Area / Address" to Multi("क्षेत्र / पता", "علاقہ / پتہ", "منطقه / نشانی"),
        "Capacity" to Multi("क्षमता", "گنجائش", "ظرفیت"),
        "Type" to Multi("प्रकार", "قسم", "نوع"),
        "Distance" to Multi("दूरी", "فاصلہ", "فاصله"),
        "Directions" to Multi("दिशा-निर्देश", "سمت معلوم کریں", "مسیریابی"),
        "Save" to Multi("सहेजें", "محفوظ کریں", "ذخیره"),
        "Update" to Multi("अपडेट करें", "اپ ڈیٹ کریں", "به‌روزرسانی"),
        "Nearby" to Multi("नज़दीकी", "قریب", "نزدیک"),
        "GPS" to Multi("GPS", "GPS", "GPS"),
        "Use GPS" to Multi("GPS उपयोग करें", "GPS استعمال کریں", "استفاده از GPS"),
        "Use GPS Location" to Multi("GPS लोकेशन उपयोग करें", "GPS لوکیشن استعمال کریں", "استفاده از موقعیت GPS"),
        "Location (GPS / Manual)" to Multi("स्थान (GPS / मैनुअल)", "مقام (GPS / دستی)", "موقعیت (GPS / دستی)"),
        "Latitude" to Multi("अक्षांश", "عرض بلد", "عرض جغرافیایی"),
        "Longitude" to Multi("देशांतर", "طول بلد", "طول جغرافیایی"),
        "GPS location active" to Multi("GPS लोकेशन सक्रिय", "GPS لوکیشن فعال ہے", "موقعیت GPS فعال است"),
        "Live GPS location active" to Multi("लाइव GPS लोकेशन सक्रिय", "لائیو GPS لوکیشن فعال ہے", "موقعیت زنده GPS فعال است"),
        "Fetching live GPS location..." to Multi("लाइव GPS लोकेशन प्राप्त हो रही है...", "لائیو GPS لوکیشن حاصل کی جا رہی ہے...", "در حال دریافت موقعیت زنده GPS..."),
        "GPS location detected" to Multi("GPS लोकेशन मिल गई", "GPS لوکیشن مل گئی", "موقعیت GPS دریافت شد"),
        "GPS unavailable; enter coordinates manually" to Multi("GPS उपलब्ध नहीं; निर्देशांक मैनुअल दर्ज करें", "GPS دستیاب نہیں؛ دستی طور پر درج کریں", "GPS در دسترس نیست؛ مختصات را دستی وارد کنید"),
        "Location service unavailable — using district coordinates." to Multi("लोकेशन सेवा उपलब्ध नहीं — जिले के निर्देशांक उपयोग हो रहे हैं।", "لوکیشن سروس دستیاب نہیں — ضلع کے مقام کا استعمال ہو رہا ہے۔", "سرویس موقعیت در دسترس نیست — استفاده از مختصات شهر."),
        "⚙ Turn On Device Location (GPS)" to Multi("⚙ डिवाइस लोकेशन (GPS) चालू करें", "⚙ ڈیوائس لوکیشن (GPS) آن کریں", "⚙ روشن کردن موقعیت دستگاه (GPS)"),
        "Internet is required for live Google Maps search" to Multi("लाइव Google Maps खोज के लिए इंटरनेट आवश्यक है", "لائیو گوگل میپس سرچ کے لیے انٹرنیٹ درکار ہے", "برای جستجوی زنده در گوگل مپس اینترنت لازم است"),
        "Could not open Maps app" to Multi("मैप्स ऐप नहीं खुल सका", "میپس ایپ نہیں کھل سکی", "باز کردن برنامه نقشه ممکن نشد"),
        "Maps app unavailable" to Multi("मैप्स ऐप उपलब्ध नहीं है", "میپس ایپ دستیاب نہیں ہے", "برنامه نقشه در دسترس نیست"),
        "Mosque details saved successfully" to Multi("मस्जिद विवरण सहेजा गया", "مسجد کی تفصیلات محفوظ ہو گئیں", "اطلاعات مسجد با موفقیت ذخیره شد"),
        "Failed to load mosque directory." to Multi("मस्जिद सूची लोड नहीं हो सकी।", "مساجد کی فہرست لوڈ نہیں ہو سکی۔", "بارگذاری فهرست مساجد ناموفق بود."),
        "Women Prayer Space" to Multi("महिलाओं के लिए नमाज़ की जगह", "خواتین کے لیے نماز کی جگہ", "فضای نماز بانوان"),
        "Wudu Facility" to Multi("वुज़ू की सुविधा", "وضو کی سہولت", "امکانات وضو"),
        "Parking" to Multi("पार्किंग", "پارکنگ", "پارکینگ"),
        "Wheelchair Access" to Multi("व्हीलचेयर सुविधा", "وہیل چیئر کی سہولت", "دسترسی ویلچر"),
        "✓ Available" to Multi("✓ उपलब्ध", "✓ دستیاب", "✓ موجود"),
        "✗ Not available" to Multi("✗ उपलब्ध नहीं", "✗ دستیاب نہیں", "✗ ناموجود"),

        // Notifications
        "Ayah" to Multi("आयत", "آیت", "آیه"),
        "Today's Ayah & Hadith" to Multi("आज की आयत और हदीस", "آج کی آیت اور حدیث", "آیه و حدیث امروز"),
        "Today's Quran Ayah" to Multi("आज की क़ुरआन आयत", "آج کی قرآنی آیت", "آیه قرآن امروز"),
        "Today's Sahih Hadith" to Multi("आज की सहीह हदीस", "آج کی صحیح حدیث", "حدیث صحیح امروز"),
        "Daily Quran Ayah, Hadith & Prayer Alerts" to Multi("दैनिक क़ुरआन आयत, हदीस और नमाज़ अलर्ट", "روزانہ قرآنی آیت، حدیث اور نماز کے الرٹس", "آیه و حدیث روزانه و هشدار نماز"),
        "Prayer Alerts & Adhan" to Multi("नमाज़ अलर्ट और अज़ान", "نماز کے الرٹس اور اذان", "هشدارهای نماز و اذان"),
        "Automatic waqt alerts" to Multi("स्वचालित वक़्त अलर्ट", "خودکار وقت الرٹس", "هشدار خودکار وقت نماز"),
        "Plays calm Adhan chime offline" to Multi("ऑफ़लाइन शांत अज़ान ध्वनि बजाता है", "آف لائن پُرسکون اذان کی آواز چلاتا ہے", "پخش آفلاین نوای آرام اذان"),
        "Playing Adhan chime..." to Multi("अज़ान ध्वनि बज रही है...", "اذان کی آواز چل رہی ہے...", "در حال پخش نوای اذان..."),
        "Daily Ayah, Hadith & Prayer alerts enabled" to Multi("दैनिक आयत, हदीस और नमाज़ अलर्ट चालू", "روزانہ آیت، حدیث اور نماز الرٹس فعال", "اعلان‌های روزانه آیه، حدیث و نماز فعال شد"),
        "Daily notification sent!" to Multi("दैनिक सूचना भेजी गई!", "روزانہ نوٹیفکیشن بھیج دیا گیا!", "اعلان روزانه ارسال شد!"),
        "Please allow notification permission in settings" to Multi("कृपया सेटिंग्स में सूचना अनुमति दें", "براہ کرم سیٹنگز میں نوٹیفکیشن کی اجازت دیں", "لطفاً مجوز اعلان را در تنظیمات فعال کنید"),
        "✓ Authentic Hadith • Available Offline" to Multi("✓ प्रमाणित हदीस • ऑफ़लाइन उपलब्ध", "✓ مستند حدیث • آف لائن دستیاب", "✓ حدیث معتبر • در دسترس به‌صورت آفلاین"),
        "Active" to Multi("सक्रिय", "فعال", "فعال"),
        "Paused" to Multi("रुका हुआ", "بند", "متوقف"),

        // Qibla & Tasbih
        "Current Location" to Multi("वर्तमान स्थान", "موجودہ مقام", "موقعیت فعلی"),
        "Qibla Bearing" to Multi("क़िब्ला कोण", "قبلہ کی سمت", "زاویه قبله"),
        "🕋 Qibla" to Multi("🕋 क़िब्ला", "🕋 قبلہ", "🕋 قبله"),
        "✓ Aligned!" to Multi("✓ संरेखित!", "✓ قبلہ رخ درست ہے!", "✓ هم‌جهت با قبله!"),
        "Manual Calibration" to Multi("मैनुअल कैलिब्रेशन", "دستی کیلیبریشن", "کالیبراسیون دستی"),
        "0° (N)" to Multi("0° (उ)", "0° (شمال)", "0° (ش)"),
        "90° (E)" to Multi("90° (पू)", "90° (مشرق)", "90° (شرق)"),
        "180° (S)" to Multi("180° (द)", "180° (جنوب)", "180° (جنوب)"),
        "270° (W)" to Multi("270° (प)", "270° (مغرب)", "270° (غرب)"),
        "Tap to count" to Multi("गिनने के लिए टैप करें", "گننے کے لیے ٹیپ کریں", "برای شمارش لمس کنید"),
        "Completed Cycles:" to Multi("पूर्ण चक्र:", "مکمل چکر:", "دورهای تکمیل‌شده:"),
        "Reset" to Multi("रीसेट", "ری سیٹ", "بازنشانی"),
        "times" to Multi("बार", "مرتبہ", "مرتبه"),

        // Settings
        "Madhhab & Calculation Method" to Multi("मज़हब और गणना विधि", "فقہی مسلک اور حساب کا طریقہ", "مذهب فقهی و روش محاسبه"),
        "Asr Madhhab:" to Multi("अस्र मज़हब:", "عصر کا مسلک:", "مذهب نماز عصر:"),
        "Hanafi" to Multi("हनफ़ी", "حنفی", "حنفی"),
        "Shafi'i / Standard" to Multi("शाफ़ई / मानक", "شافعی / معیاری", "شافعی / استاندارد"),
        "Calculation Method: Karachi / Islamic Foundation Bangladesh" to Multi("गणना विधि: कराची / इस्लामिक फाउंडेशन", "حساب کا طریقہ: کراچی / اسلامک فاؤنڈیشن", "روش محاسبه: کراچی / بنیاد اسلامی"),
        "Quran & Hadith Font Size" to Multi("क़ुरआन और हदीस फ़ॉन्ट आकार", "قرآن و حدیث کا فونٹ سائز", "اندازه قلم قرآن و حدیث"),
        "Quran Arabic Font" to Multi("क़ुरआन अरबी फ़ॉन्ट", "قرآن عربی رسم الخط", "قلم عربی قرآن"),
        "Hijri Date Offset:" to Multi("हिजरी तारीख समायोजन:", "ہجری تاریخ میں فرق:", "تنظیم تاریخ هجری:"),
        "0 days" to Multi("0 दिन", "0 دن", "0 روز"),
        "day(s)" to Multi("दिन", "دن", "روز"),
        "Send Test Notification" to Multi("टेस्ट सूचना भेजें", "ٹیسٹ نوٹیفکیشن بھیجیں", "ارسال اعلان آزمایشی"),
        "Test notification alert triggered" to Multi("टेस्ट सूचना अलर्ट भेजा गया", "ٹیسٹ نوٹیفکیشن الرٹ جاری کر دیا گیا", "هشدار آزمایشی ارسال شد"),

        // Sidebar Drawer
        "Profile & Data Sync" to Multi("प्रोफ़ाइल और डेटा सिंक", "پروفائل اور ڈیٹا سنک", "پروفایل و همگام‌سازی"),
        "Save app data & preferences" to Multi("ऐप डेटा और प्राथमिकताएं सहेजें", "ایپ ڈیٹا اور ترجیحات محفوظ کریں", "ذخیره داده‌ها و تنظیمات برنامه"),
        "Your Name" to Multi("आपका नाम", "آپ کا نام", "نام شما"),
        "Email or Mobile" to Multi("ईमेल या मोबाइल", "ای میل یا موبائل", "ایمیل یا موبایل"),
        "Sign In" to Multi("साइन इन करें", "سائن ان کریں", "ورود"),
        "⚡ 1-Click Guest Login" to Multi("⚡ 1-क्लिक गेस्ट लॉगिन", "⚡ 1-کلک گیسٹ لاگ ان", "⚡ ورود سریع مهمان"),
        "Guest Member" to Multi("अतिथि सदस्य", "مہمان رکن", "کاربر مهمان"),
        "Tazkiyah Member" to Multi("तज़कियाह सदस्य", "تزکیہ رکن", "عضو تزکیه"),
        "Login successful!" to Multi("लॉगिन सफल!", "لاگ ان کامیاب!", "ورود با موفقیت انجام شد!"),
        "Guest sign-in successful!" to Multi("गेस्ट लॉगिन सफल!", "گیسٹ لاگ ان کامیاب!", "ورود مهمان موفق بود!"),
        "Logged out" to Multi("लॉग आउट हो गया", "لاگ آؤٹ ہو گیا", "خروج انجام شد"),
        "Logout" to Multi("लॉग आउट", "لاگ آؤٹ", "خروج"),
        "Name:" to Multi("नाम:", "نام:", "نام:"),
        "Email:" to Multi("ईमेल:", "ای میل:", "ایمیل:"),
        "ID:" to Multi("आईडी:", "آئی ڈی:", "شناسه:"),
        "Joined:" to Multi("शामिल:", "شمولیت:", "عضویت:"),
        "Export App Data Backup" to Multi("ऐप डेटा बैकअप निर्यात करें", "ایپ ڈیٹا بیک اپ ایکسپورٹ کریں", "خروجی پشتیبان داده‌ها"),
        "Export Backup" to Multi("बैकअप निर्यात", "بیک اپ ایکسپورٹ", "خروجی پشتیبان"),
        "Sources & Info" to Multi("स्रोत और जानकारी", "ذرائع اور معلومات", "منابع و اطلاعات"),
        "Verified Data Sources" to Multi("सत्यापित डेटा स्रोत", "مصدقہ ڈیٹا ذرائع", "منابع معتبر داده"),
        "Prayer Times" to Multi("नमाज़ का समय", "نماز کے اوقات", "اوقات نماز"),
        "Solar Calculation Engine (Karachi Method)" to Multi("सौर गणना इंजन (कराची विधि)", "شمسی حسابی انجن (کراچی طریقہ)", "موتور محاسبه خورشیدی (روش کراچی)"),
        "api.alquran.cloud (Uthmani / Sahih International)" to Multi("api.alquran.cloud (उस्मानी / सहीह)", "api.alquran.cloud (عثمانی / صحیح)", "api.alquran.cloud (عثمانی / صحیح)"),
        "Hisnul Muslim & Quran-Sunnah" to Multi("हिसनुल मुस्लिम और क़ुरआन-सुन्नत", "حصن المسلم اور قرآن و سنت", "حصن‌المسلم و قرآن و سنت"),
        "About App" to Multi("ऐप के बारे में", "ایپ کے بارے میں", "درباره برنامه"),
        "Tazkiyah Developer's Team" to Multi("तज़कियाह डेवलपर टीम", "تزکیہ ڈویلپر ٹیم", "تیم توسعه تزکیه"),
        "Developer:" to Multi("डेवलपर:", "ڈویلپر:", "توسعه‌دهنده:"),
        "Tech Stack:" to Multi("टेक स्टैक:", "ٹیک اسٹیک:", "فناوری‌ها:"),
        "Purpose:" to Multi("उद्देश्य:", "مقصد:", "هدف:"),
        "Sadaqah Jariyah (Ad-Free)" to Multi("सदक़ा जारिया (विज्ञापन-मुक्त)", "صدقہ جاریہ (اشتہارات سے پاک)", "صدقه جاریه (بدون تبلیغ)"),
        "Features" to Multi("विशेषताएं", "خصوصیات", "امکانات"),
        "Share with Friends" to Multi("दोस्तों के साथ शेयर करें", "دوستوں کے ساتھ شیئر کریں", "اشتراک با دوستان"),
        "Rate on Play Store" to Multi("Play Store पर रेट करें", "پلے اسٹور پر ریٹ کریں", "امتیاز در پلی‌استور"),
        "Send Feedback" to Multi("फ़ीडबैक भेजें", "رائے بھیجیں", "ارسال بازخورد"),
        "Contact" to Multi("संपर्क", "رابطہ", "تماس"),
        "Source Code Repository" to Multi("सोर्स कोड रिपॉजिटरी", "سورس کوڈ ریپوزٹری", "مخزن کد منبع")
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
