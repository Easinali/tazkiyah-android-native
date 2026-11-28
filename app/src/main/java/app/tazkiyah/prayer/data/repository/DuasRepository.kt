package app.tazkiyah.prayer.data.repository

import app.tazkiyah.prayer.data.model.DuaCategory

object DuasRepository {
    val categories: List<DuaCategory> = listOf(
        DuaCategory(id = "post_salah", nameBn = "ফরয সালাতের পর", nameEn = "After Fardh Salah", nameAr = "أذكار الصلاة", descBn = "সালাতের সালাম ফেরানোর পর পঠিত মাসনূন জিকির ও দোয়া"),
        DuaCategory(id = "morning_evening", nameBn = "সকাল ও সন্ধ্যা", nameEn = "Morning & Evening", nameAr = "أذكار الصباح والمساء", descBn = "দিন ও রাতের শুরুতে বরকত ও সুরক্ষার সহিহ দোয়া"),
        DuaCategory(id = "daily", nameBn = "প্রতিদিনের আমল", nameEn = "Daily Habits", nameAr = "الأعمال اليومية", descBn = "ঘুম, ঘর থেকে বের হওয়া, খাবার ও প্রাত্যহিক জীবনের আমল"),
        DuaCategory(id = "healing", nameBn = "রোগ ও শেফা", nameEn = "Health & Healing", nameAr = "الشفاء والعافية", descBn = "শারীরিক অসুস্থতা, ব্যথা ও আরোগ্যের জন্য মাসনূন দোয়া"),
        DuaCategory(id = "protection", nameBn = "বিপদ ও ঋণমুক্তি", nameEn = "Anxiety & Protection", nameAr = "تفريج الكرب", descBn = "দুশ্চিন্তা, ঋণ, বালা-মুসিবত ও অনিষ্ট থেকে সুরক্ষার দোয়া"),
        DuaCategory(id = "forgiveness", nameBn = "তওবা ও ক্ষমা", nameEn = "Forgiveness", nameAr = "التوبة والاستغفار", descBn = "গুনাহ মাফ ও আল্লাহর সন্তুষ্টি লাভের খাঁটি ইস্তিগফার"),
        DuaCategory(id = "parents", nameBn = "মা-বাবা ও পরিবার", nameEn = "Parents & Family", nameAr = "بر الوالدين والذرية", descBn = "পিতা-মাতার মাগফিরাত ও নেক সন্তানের কুরআনি দোয়া"),
        DuaCategory(id = "travel", nameBn = "সফর ও ভ্রমণ", nameEn = "Travel", nameAr = "دعاء السفر", descBn = "যানবাহনে চড়া, নিরাপদ সফর ও ফিরে আসার দোয়া"),
        DuaCategory(id = "jannah", nameBn = "জান্নাত ও মুক্তি", nameEn = "Jannah & Protection", nameAr = "طلب الجنة والنجاة", descBn = "জাহান্নাম থেকে মুক্তি ও জান্নাতুল ফিরদাউস প্রাপ্তির দোয়া"),
        DuaCategory(id = "rabbana", nameBn = "রব্বানা দোয়া", nameEn = "Rabbana Duas", nameAr = "أدعية ربنا", descBn = "পবিত্র কুরআনুল কারীমে বর্ণিত ২২টি সর্বশ্রেষ্ঠ রব্বানা দোয়া"),
        DuaCategory(id = "ramadan_fasting", nameBn = "রোজা ও রমজান", nameEn = "Ramadan & Fasting", nameAr = "الصيام ورمضان", descBn = "সেহরি, ইফতার, রোজা রাখা, লাইলাতুল কদর ও ঈদের মাসনূন দোয়া"),
        DuaCategory(id = "food_drink", nameBn = "খাবার ও পানাহার", nameEn = "Food & Dining", nameAr = "الطعام والشراب", descBn = "খাবারের শুরু, ভুলে গেলে, খাবার সমাপ্তি ও মেহমানের দোয়া"),
        DuaCategory(id = "knowledge_exam", nameBn = "জ্ঞান ও পড়াশোনা", nameEn = "Knowledge & Study", nameAr = "طلب العلم والفهم", descBn = "স্মৃতিশক্তি ও ইলম বৃদ্ধি, পরীক্ষা ও জটিলতা নিরসনের দোয়া"),
        DuaCategory(id = "nature_weather", nameBn = "বৃষ্টি ও আবহাওয়া", nameEn = "Rain & Weather", nameAr = "المطر والرياح", descBn = "বৃষ্টি প্রার্থনা, মেঘের ডাক, ঝড়-তুফান ও নতুন চাঁদ দেখার দোয়া"),
        DuaCategory(id = "hajj_umrah", nameBn = "হজ ও উমরাহ", nameEn = "Hajj & Umrah", nameAr = "الحج والعمرة", descBn = "তালবিয়া, তাওয়াফ, সায়ী ও আরাফাহ ময়দানের ফজিলতপূর্ণ দোয়া"),
        DuaCategory(id = "janaza_grave", nameBn = "জানাযা ও কবর", nameEn = "Janaza & Graveyard", nameAr = "الجنائز والقبور", descBn = "মৃত ব্যক্তির মাগফিরাত, জানাযার সালাত ও কবর জিয়ারতের দোয়া"),
    )
}
