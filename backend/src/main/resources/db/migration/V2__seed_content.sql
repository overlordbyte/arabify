-- 28 harf. Ma'lumot mobil ilovadagi LetterData.kt dan olingan.
INSERT INTO letters (position, glyph, name, arabic_name, sound, ipa, joins_left, pose, hint, steps, tip, audio_key) VALUES
(1, 'ا', 'Alif', 'ألف', 'ā', '/aː/', FALSE, 'open', 'Uzun a tovushi. Og''iz keng ochiq, til og''iz tubida yassi yotadi.', 'Lablar erkin, til tinch.
Jag'' pastga tushadi, til og''iz tubida yassi yotadi.
Ovoz cho''zib aytiladi: ā.', '', NULL),
(2, 'ب', 'Bā', 'باء', 'b', '/b/', TRUE, 'bilabial', 'Lab tovushi. O''zbekcha b ga yaqin, lekin hech qachon p bo''lib ketmaydi.', 'Lablar erkin, jag'' biroz ochiq.
Ikki lab to''liq yopiladi, og''izda havo to''planadi.
Lablar ochiladi, ovoz paychalari titraydi: ba.', 'Ikki lab yopilib, keyin ochiladi. O''zbekcha b ga o''xshaydi, lekin p bo''lib ketmasin.', NULL),
(3, 'ت', 'Tā', 'تاء', 't', '/t/', TRUE, 'alveolar', 'Til uchi yuqori tishlar ortidagi milkka tegadi. Yumshoq, ovozsiz t.', 'Til erkin, jag'' biroz ochiq.
Til uchi yuqori tish milkiga tegib, havoni to''sadi.
Til tushadi, havo chiqadi: ta.', '', NULL),
(4, 'ث', 'Sā', 'ثاء', 's (th)', '/θ/', TRUE, 'interdental', 'Til uchi tishlar orasida. Inglizcha think so''zidagi th tovushi.', 'Til yassi, jag'' biroz ochiq.
Til uchi yuqori va pastki tishlar orasiga chiqadi.
Havo til ustidan sizib chiqadi: sa (tha).', 'Til uchini yuqori va pastki tishlar orasiga chiqaring. Inglizcha think so''zidagi th tovushi.', NULL),
(5, 'ج', 'Jīm', 'جيم', 'j', '', TRUE, 'postalveolar', 'Til old qismi tish milkining orqasiga ko''tariladi. O''zbekcha j ga yaqin.', 'Til erkin.
Til old qismi milk ortiga tegadi, lablar biroz oldinga cho''ziladi.
Til sekin ajraladi, ovoz bilan: ja.', '', NULL),
(6, 'ح', 'Ḥā', 'حاء', 'ḥ', '/ħ/', TRUE, 'pharyngeal', 'Bo''g''izdan chiqadigan kuchli, shivirli h. O''zbekcha h dan chuqurroq.', 'Og''iz ochiq, til pastda.
Til ildizi orqaga tortiladi, halqum torayadi.
Havo ishqalanib chiqadi, ovozsiz: ḥa.', '', NULL),
(7, 'خ', 'Xā', 'خاء', 'x', '', TRUE, 'uvular', 'Til orqasi kichik tilga yaqinlashadi, lekin tegmaydi. O''zbekcha x tovushi.', 'Til erkin.
Til orqasi kichik tilga yaqinlashib, tor yo''l qoldiradi.
Havo shu tor yo''ldan ishqalanib chiqadi: xa.', '', NULL),
(8, 'د', 'Dāl', 'دال', 'd', '', FALSE, 'alveolar', 'Ta bilan bir joyda aytiladi, faqat ovoz bilan. O''zbekcha d.', 'Til erkin.
Til uchi yuqori tish milkiga tegadi.
Til tushadi, ovoz paychalari titraydi: da.', '', NULL),
(9, 'ذ', 'Zāl', 'ذال', 'z (dh)', '', FALSE, 'interdental', 'Sā bilan bir xil holat, faqat ovozli. Inglizcha this so''zidagi th.', 'Til yassi, jag'' biroz ochiq.
Til uchi tishlar orasiga chiqadi.
Havo ovoz bilan sizib chiqadi: za (dha).', '', NULL),
(10, 'ر', 'Rā', 'راء', 'r', '', FALSE, 'trill', 'Til uchi milk yonida titraydi. O''zbekcha r ga yaqin.', 'Til erkin.
Til uchi yuqori milkka yaqin turadi.
Havo til uchini bir-ikki marta titratadi: ra.', '', NULL),
(11, 'ز', 'Zāy', 'زاي', 'z', '', FALSE, 'sibilant', 'Sīn bilan bir xil holat, faqat ovozli. O''zbekcha z.', 'Tishlar deyarli yopiq.
Til uchi milk ortida, tor yo''l qoladi.
Havo ovoz bilan hushtak chalib chiqadi: za.', '', NULL),
(12, 'س', 'Sīn', 'سين', 's', '', TRUE, 'sibilant', 'Hushtakli s. Til uchi milk ortida, tishlar deyarli yopiq.', 'Tishlar deyarli yopiq, lablar yoyilgan.
Til uchi milkka juda yaqin, lekin tegmaydi.
Havo tor yo''ldan hushtak chalib chiqadi: sa.', '', NULL),
(13, 'ش', 'Shīn', 'شين', 'sh', '', TRUE, 'postalveolar', 'Jīm bilan bir joy, lekin to''xtamasdan, shivirlab. O''zbekcha sh.', 'Til erkin.
Til old qismi milk ortiga yaqinlashadi, lablar oldinga.
Havo keng shivirlab chiqadi: sha.', '', NULL),
(14, 'ص', 'Ṣād', 'صاد', 'ṣ', '', TRUE, 'sibilant_emph', 'Qalin s. Til uchi Sīn joyida, til ildizi esa orqaga tortiladi.', 'Til erkin.
Til uchi milk ortida, til tanasi pastga va orqaga tortiladi.
Qalin, to''q s chiqadi: ṣa.', '', NULL),
(15, 'ض', 'Ḍād', 'ضاد', 'ḍ', '/dˤ/', TRUE, 'alveolar_emph', 'Qalin d. Til uchi tish milkiga tegadi, til ildizi orqaga tortiladi.', 'Til erkin.
Til uchi yuqori tish milkiga tegadi, til tanasi pastga va orqaga tortiladi.
Qalin, chuqur d chiqadi: ḍa.', '', NULL),
(16, 'ط', 'Ṭā', 'طاء', 'ṭ', '', TRUE, 'alveolar_emph', 'Qalin t. Tā joyida, lekin til tanasi pastga va orqaga tortiladi.', 'Til erkin.
Til uchi milkka tegadi, til ildizi orqaga tortiladi.
Qalin, to''q t chiqadi: ṭa.', '', NULL),
(17, 'ظ', 'Ẓā', 'ظاء', 'ẓ', '', TRUE, 'interdental_emph', 'Qalin dh. Til uchi tishlar orasida, til ildizi orqaga tortiladi.', 'Til yassi.
Til uchi tishlar orasida, til tanasi orqaga tortiladi.
Qalin, ovozli tovush chiqadi: ẓa.', '', NULL),
(18, 'ع', 'ʿAyn', 'عين', 'ʿ', '/ʕ/', TRUE, 'pharyngeal', 'Halqum siqiladi va ovozli tovush chiqadi. O''zbek tilida o''xshashi yo''q.', 'Og''iz ochiq, til pastda.
Halqum mushaklari siqiladi, til ildizi orqada.
Siqilgan halqumdan ovoz chiqadi: ʿa.', '', NULL),
(19, 'غ', 'Gʻayn', 'غين', 'gʻ', '', TRUE, 'uvular', 'Xā bilan bir joyda, faqat ovozli. O''zbekcha g'' tovushi.', 'Til erkin.
Til orqasi kichik tilga yaqinlashadi.
Havo ovoz bilan ishqalanib chiqadi: g''a.', '', NULL),
(20, 'ف', 'Fā', 'فاء', 'f', '', TRUE, 'labiodental', 'Pastki lab yuqori tishlarga tegadi. O''zbekcha f.', 'Lablar erkin.
Pastki lab yuqori tishlar uchiga yengil tegadi.
Havo lab va tish orasidan chiqadi: fa.', '', NULL),
(21, 'ق', 'Qāf', 'قاف', 'q', '/q/', TRUE, 'uvular', 'Til orqasi kichik tilga tegadi. O''zbekcha q ga juda yaqin.', 'Til erkin.
Til orqasi kichik tilga tegib, havoni to''sadi.
To''siq ochiladi: qa.', '', NULL),
(22, 'ك', 'Kāf', 'كاف', 'k', '', TRUE, 'velar', 'Til orqasi yumshoq tanglayga tegadi. O''zbekcha k.', 'Til erkin, uchi pastki tishlar ortida.
Til orqasi yumshoq tanglayga tegib, havoni to''sadi.
To''siq ochiladi: ka.', '', NULL),
(23, 'ل', 'Lām', 'لام', 'l', '', TRUE, 'lateral', 'Til uchi milkka tegadi, havo tilning ikki yonidan chiqadi. O''zbekcha l.', 'Til erkin.
Til uchi milkka tegadi, til yonlari pastga tushadi.
Ovoz til yonlaridan oqib chiqadi: la.', '', NULL),
(24, 'م', 'Mīm', 'ميم', 'm', '', TRUE, 'bilabial', 'Lablar yopiq, havo burundan chiqadi. O''zbekcha m.', 'Lablar erkin.
Ikki lab yopiladi, ovoz burundan chiqadi.
Lablar ochiladi: ma.', '', NULL),
(25, 'ن', 'Nūn', 'نون', 'n', '', TRUE, 'alveolar', 'Tā joyida, lekin havo burundan chiqadi. O''zbekcha n.', 'Til erkin.
Til uchi milkka tegadi, ovoz burundan chiqadi.
Til tushadi: na.', '', NULL),
(26, 'ه', 'Hā', 'هاء', 'h', '', TRUE, 'open', 'Yengil, ovozsiz h. Og''iz ochiq, havo bo''g''izdan erkin chiqadi.', 'Og''iz biroz ochiq.
Til pastda, halqum ochiq, havo erkin o''tadi.
Yengil nafas bilan: ha.', '', NULL),
(27, 'و', 'Vāv', 'واو', 'v (w)', '', FALSE, 'rounded', 'Lablar dumaloq bo''lib oldinga cho''ziladi. Inglizcha w tovushi.', 'Lablar erkin.
Lablar dumaloqlanib oldinga chiqadi, til orqasi biroz ko''tariladi.
Lablar ochiladi: wa.', '', NULL),
(28, 'ي', 'Yā', 'ياء', 'y', '', TRUE, 'palatal', 'Til o''rtasi qattiq tanglayga ko''tariladi. O''zbekcha y.', 'Til erkin, uchi pastki tishlar ortida.
Til o''rtasi qattiq tanglayga yaqinlashadi, lablar yoyiladi.
Til tushadi: ya.', '', NULL);

-- Lug'at uchun boshlang'ich so'zlar (WordData.kt).
INSERT INTO words (arabic, transliteration, meaning, category, example_arabic, example_meaning) VALUES
('كِتَاب', 'kitāb', 'kitob', 'uy', 'كِتَابٌ جَدِيدٌ', 'yangi kitob'),
('قَلَم', 'qalam', 'ruchka', 'uy', 'قَلَمٌ أَزْرَقُ', 'ko''k ruchka'),
('بَيْت', 'bayt', 'uy', 'uy', 'بَيْتٌ كَبِيرٌ', 'katta uy'),
('بَاب', 'bāb', 'eshik', 'uy', 'بَابٌ مَفْتُوحٌ', 'ochiq eshik'),
('مِفْتَاح', 'miftāḥ', 'kalit', 'uy', 'مِفْتَاحٌ صَغِيرٌ', 'kichkina kalit'),
('سَرِير', 'sarīr', 'karavot', 'uy', 'سَرِيرٌ مُرِيحٌ', 'qulay karavot'),
('مَاء', 'māʾ', 'suv', 'ovqat', 'مَاءٌ بَارِدٌ', 'sovuq suv'),
('خُبْز', 'xubz', 'non', 'ovqat', 'خُبْزٌ طَازَجٌ', 'yangi non'),
('حَلِيب', 'ḥalīb', 'sut', 'ovqat', 'حَلِيبٌ سَاخِنٌ', 'issiq sut'),
('تُفَّاح', 'tuffāḥ', 'olma', 'ovqat', 'تُفَّاحٌ أَحْمَرُ', 'qizil olma'),
('شَاي', 'shāy', 'choy', 'ovqat', 'شَايٌ أَخْضَرُ', 'ko''k choy'),
('سَيَّارَة', 'sayyāra', 'mashina', 'shahar', 'سَيَّارَةٌ سَرِيعَةٌ', 'tez mashina'),
('طَائِرَة', 'ṭāʾira', 'samolyot', 'shahar', 'طَائِرَةٌ كَبِيرَةٌ', 'katta samolyot'),
('فُنْدُق', 'funduq', 'mehmonxona', 'shahar', 'فُنْدُقٌ جَمِيلٌ', 'chiroyli mehmonxona'),
('سُوق', 'sūq', 'bozor', 'shahar', 'سُوقٌ قَدِيمٌ', 'eski bozor'),
('مَدْرَسَة', 'madrasa', 'maktab', 'shahar', 'مَدْرَسَةٌ قَرِيبَةٌ', 'yaqin maktab'),
('شَمْس', 'shams', 'quyosh', 'tabiat', 'شَمْسٌ حَارَّةٌ', 'issiq quyosh'),
('قَمَر', 'qamar', 'oy', 'tabiat', 'قَمَرٌ جَمِيلٌ', 'chiroyli oy'),
('بَحْر', 'baḥr', 'dengiz', 'tabiat', 'بَحْرٌ أَزْرَقُ', 'moviy dengiz'),
('شَجَرَة', 'shajara', 'daraxt', 'tabiat', 'شَجَرَةٌ طَوِيلَةٌ', 'baland daraxt'),
('وَاحِد', 'vāḥid', 'bir', 'raqam', 'كِتَابٌ وَاحِدٌ', 'bitta kitob'),
('اِثْنَان', 'ithnān', 'ikki', 'raqam', 'قَلَمَانِ اِثْنَانِ', 'ikkita ruchka'),
('ثَلَاثَة', 'thalātha', 'uch', 'raqam', 'ثَلَاثَةُ بُيُوتٍ', 'uchta uy');


-- Kurslar (CourseData.kt). Narxlar vaqtinchalik: admin paneldan haqiqiy narx qo'yiladi.
INSERT INTO courses (title, subtitle, description, what_you_learn, category, level, cover_glyph, cover_color, price, position, published) VALUES
('Alifbo asoslari', '28 harf, shakllari va talaffuzi', 'Har bir harfni tanish, so''zdagi to''rt shaklini ajratish va to''g''ri talaffuz qilish. Ilovaning asosiy bepul kursi.', '28 harfni ko''rib tanish va eshitib ajratish
Harfning so''z boshi, o''rtasi va oxiridagi shakllari
Til, lab va jag'' qayerda turishini 3D modelda ko''rish', 'harf', 'Boshlang''ich', 'ا ب ت', '#0E6E62', 0, 1, TRUE),
('Talaffuz ustaxonasi', 'Bo''g''iz va qalin tovushlar', 'O''zbek tilida yo''q tovushlar: ح ع ق ض ظ غ. Har bir tovush video, model va ovozli mashq bilan.', 'ح va ه, ع va ا farqini eshitish va aytish
Qalin (ض ص ط ظ) va ingichka tovushlarni ajratish
O''z ovozingizni yozib, namuna bilan solishtirish', 'talaffuz', 'Boshlang''ich+', 'ح ع', '#1C1B19', 99000, 2, TRUE),
('Harakatlar va birinchi o''qish', 'Fatha, kasra, damma, sukun, shadda', 'Qisqa unlilar belgilari bilan bo''g''in va oddiy so''zlarni o''qishni boshlaysiz.', 'Uchta qisqa unli belgisi va cho''ziq unlilar
Sukun va shaddani to''g''ri o''qish
Kundalik so''zlarni harakatlari bilan o''qish', 'harf', 'Boshlang''ich', 'بَ بِ بُ', '#7A4E1E', 99000, 3, TRUE),
('Birinchi 300 so''z', 'Uy, ovqat, shahar, vaqt', 'Eng ko''p ishlatiladigan kundalik so''zlar kartalar va takrorlash tizimi bilan.', '300 ta kundalik so''z, talaffuzi bilan
Kartalar orqali oraliq takrorlash
So''zlarni qisqa iboralarda ishlatish', 'soz', 'O''rta', 'كِتَاب', '#2F4A6B', 99000, 4, TRUE),
('Sayohat uchun arabcha', 'Aeroport, mehmonxona, bozor', 'Sayohatda kerak bo''ladigan iboralar: salomlashish, yo''l so''rash, xarid qilish.', 'Salomlashish va tanishish iboralari
Yo''l so''rash va transport
Bozorda narx so''rash va savdolashish', 'sayohat', 'O''rta', 'مَرْحَبًا', '#5B3A5E', 99000, 5, TRUE);

-- Har bir kursga 4 ta namunaviy dars (videosi hali yo'q). Birinchi dars bepul ko'rish uchun ochiq.
INSERT INTO lessons (course_id, module_title, position, title, free_preview)
SELECT c.id, m.title, m.pos, m.title || ': 1-dars', m.pos = 1
FROM courses c CROSS JOIN (VALUES (1, 'Kirish va tayyorgarlik'), (2, 'Asosiy tovushlar'), (3, 'Juft tovushlarni farqlash'), (4, 'Yakuniy mashq va test')) AS m(pos, title);
