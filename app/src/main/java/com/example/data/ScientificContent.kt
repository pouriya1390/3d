package com.example.data

import com.example.data.model.BadgeDefinition
import com.example.data.model.EarthLayerId
import com.example.data.model.EarthLayerInfo
import com.example.data.model.KnowledgeDiagramType
import com.example.data.model.KnowledgeTopic
import com.example.data.model.MissionDefinition
import com.example.data.model.MissionId
import com.example.data.model.QuizChallenge
import com.example.data.model.QuizOption
import com.example.data.model.SeismicScenario
import com.example.ui.theme.CrustColor
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.IceBlue
import com.example.ui.theme.InnerCoreColor
import com.example.ui.theme.MagmaOrange
import com.example.ui.theme.MantleColor
import com.example.ui.theme.OuterCoreColor
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.WarningAmber

object ScientificContent {

    val earthLayers: List<EarthLayerInfo> = listOf(
        EarthLayerInfo(
            id = EarthLayerId.CRUST,
            physicalState = "جامد (شکننده)",
            depthRange = "۰ تا ۷۰ کیلومتر (به‌طور میانگین ۳۵ کیلومتر)",
            composition = "سیلیس، آلومینیوم، منیزیم و سنگ‌های بازالتی و گرانیتی",
            temperatureRange = "حدود ۱۵ تا ۵۰۰ درجه سانتی‌گراد",
            densityRange = "۲.۷ تا ۳.۰ گرم بر سانتی‌متر مکعب",
            explanation = "پوسته نازک‌ترین و بیرونی‌ترین لایه جامد زمین است که اقیانوس‌ها و قاره‌ها بر روی آن قرار دارند. بیشتر زمین‌لرزه‌های کم‌عمق در همین لایه و در امتداد گسل‌ها رخ می‌دهند.",
            educationalFact = "اگر زمین به اندازه یک سیب بود، ضخامت پوسته تقریباً به اندازه پوست همان سیب می‌شد!",
            waveBehaviorNote = "هر سه نوع موج P، S و سطحی در پوسته و سطح آن منتشر می‌شوند.",
            accentColor = CrustColor,
        ),
        EarthLayerInfo(
            id = EarthLayerId.MANTLE,
            physicalState = "جامد (در اعماق خاص نیمه‌پلاستیک)",
            depthRange = "حدود ۳۵ تا ۲۹۰۰ کیلومتر",
            composition = "سیلیکات‌های غنی از آهن و منیزیم (اولیوین و پیروکسن)",
            temperatureRange = "حدود ۵۰۰ تا ۴۰۰۰ درجه سانتی‌گراد",
            densityRange = "۳.۳ تا ۵.۶ گرم بر سانتی‌متر مکعب",
            explanation = "گوشته حدود ۸۴ درصد از حجم زمین را تشکیل می‌دهد. بخش بالایی آن با پوسته، سنگ‌کره (لیتوسفر) را می‌سازد و جریان‌های همرفتی بسیار کند درون گوشته باعث حرکت ورقه‌های زمین‌ساختی می‌شوند.",
            educationalFact = "سرعت حرکت جریان‌های همرفتی گوشته حدود چند سانتی‌متر در سال است — تقریباً به اندازه سرعت رشد ناخن انسان!",
            waveBehaviorNote = "امواج P و S هر دو از گوشته عبور می‌کنند و با افزایش عمق و چگالی، سرعت آن‌ها تغییر می‌کند.",
            accentColor = MantleColor,
        ),
        EarthLayerInfo(
            id = EarthLayerId.OUTER_CORE,
            physicalState = "مایع (فلز مذاب در حال جریان)",
            depthRange = "حدود ۲۹۰۰ تا ۵۱۵۰ کیلومتر",
            composition = "آهن و نیکل مذاب همراه با مقادیر کمی از عناصر سبک‌تر",
            temperatureRange = "حدود ۴۰۰۰ تا ۵۵۰۰ درجه سانتی‌گراد",
            densityRange = "۹.۹ تا ۱۲.۲ گرم بر سانتی‌متر مکعب",
            explanation = "هسته خارجی لایه‌ای کاملاً مایع است که جریان‌های گردابی آهن مذاب در آن میدان مغناطیسی محافظ زمین را پدید می‌آورند. همین لایه دلیل اصلی ایجاد منطقه سایه موج S است.",
            educationalFact = "موج برشی S نمی‌تواند از مایعات عبور کند؛ بنابراین در مرز ۲۹۰۰ کیلومتری (گوتنبرگ) متوقف می‌شود!",
            waveBehaviorNote = "امواج P از آن عبور می‌کنند اما سرعتشان افت می‌کند و می‌شکنند؛ امواج S در این لایه متوقف می‌شوند.",
            accentColor = OuterCoreColor,
        ),
        EarthLayerInfo(
            id = EarthLayerId.INNER_CORE,
            physicalState = "جامد (فلزی بسیار متراکم)",
            depthRange = "حدود ۵۱۵۰ تا ۶۳۷۱ کیلومتر (مرکز زمین)",
            composition = "بلورهای متراکم آهن و نیکل",
            temperatureRange = "حدود ۵۵۰۰ تا ۶۰۰۰ درجه سانتی‌گراد",
            densityRange = "۱۲.۸ تا ۱۳.۱ گرم بر سانتی‌متر مکعب",
            explanation = "با وجود دمای بسیار بالا (نزدیک به دمای سطح خورشید)، فشار عظیم لایه‌های بالایی اتم‌های آهن و نیکل را به هم فشرده و هسته داخلی را در حالت جامد نگه می‌دارد.",
            educationalFact = "فشار در مرکز زمین بیش از ۳.۵ میلیون برابر فشار هوا در سطح دریا است.",
            waveBehaviorNote = "امواج P پس از عبور از هسته خارجی دوباره در هسته داخلی جامد سرعت می‌گیرند.",
            accentColor = InnerCoreColor,
        ),
    )

    fun layerInfo(id: EarthLayerId): EarthLayerInfo = earthLayers.first { it.id == id }

    val seismographScenarios: List<SeismicScenario> = listOf(
        SeismicScenario(
            id = "near_shallow",
            title = "سناریوی ۱: زمین‌لرزه نزدیک و کم‌عمق",
            subtitle = "فاصله ۲۵۰ کیلومتری • عمق ۱۲ کیلومتر",
            distanceKm = 250,
            depthKm = 12,
            illustrativeMagnitude = 5.4f,
            durationSec = 90f,
            pArrivalSec = 14f,
            sArrivalSec = 31f,
            surfaceArrivalSec = 42f,
            pAmp = 0.28f,
            sAmp = 0.62f,
            surfaceAmp = 0.92f,
            description = "مدل آموزشی ساده: فاصله زمانی کوتاه میان موج P و S نشان می‌دهد ایستگاه لرزه‌نگاری به مرکز سطحی زمین‌لرزه نزدیک است.",
        ),
        SeismicScenario(
            id = "regional_medium",
            title = "سناریوی ۲: زمین‌لرزه منطقه‌ای متوسط",
            subtitle = "فاصله ۶۲۰ کیلومتری • عمق ۳۸ کیلومتر",
            distanceKm = 620,
            depthKm = 38,
            illustrativeMagnitude = 6.2f,
            durationSec = 120f,
            pArrivalSec = 16f,
            sArrivalSec = 49f,
            surfaceArrivalSec = 68f,
            pAmp = 0.25f,
            sAmp = 0.56f,
            surfaceAmp = 0.85f,
            description = "مدل آموزشی ساده: با دورتر شدن ایستگاه از مرکز سطحی، فاصله زمانی (S - P) به شکل محسوسی افزایش می‌یابد.",
        ),
        SeismicScenario(
            id = "deep_far",
            title = "سناریوی ۳: زمین‌لرزه دور و عمیق",
            subtitle = "فاصله ۱۱۵۰ کیلومتری • عمق ۱۸۰ کیلومتر",
            distanceKm = 1150,
            depthKm = 180,
            illustrativeMagnitude = 6.7f,
            durationSec = 150f,
            pArrivalSec = 18f,
            sArrivalSec = 76f,
            surfaceArrivalSec = 104f,
            pAmp = 0.24f,
            sAmp = 0.48f,
            surfaceAmp = 0.64f,
            description = "مدل آموزشی ساده: در زمین‌لرزه‌های عمیق‌تر و دورتر، امواج سطحی نسبت به امواج درونی ضعیف‌تر می‌شوند و فاصله P تا S بسیار طولانی است.",
        ),
    )

    val arrivalQuiz = QuizChallenge(
        id = "quiz_arrival_order",
        question = "کدام موج زودتر به ایستگاه لرزه‌نگاری می‌رسد؟",
        options = listOf(
            QuizOption(
                id = "opt_p",
                label = "موج P (اولیه و فشاری)",
                isCorrect = true,
                feedback = "آفرین! موج P سریع‌ترین موج لرزه‌ای است و چون ذرات را در راستای انتشار فشرده و منبسط می‌کند، پیش از امواج S و سطحی به ایستگاه می‌رسد.",
            ),
            QuizOption(
                id = "opt_s",
                label = "موج S (ثانویه و برشی)",
                isCorrect = false,
                feedback = "دوباره بررسی کنید: موج S از موج P کندتر است و پس از آن در لرزه‌نگار ثبت می‌شود.",
            ),
            QuizOption(
                id = "opt_surf",
                label = "امواج سطحی (لاو و رایلی)",
                isCorrect = false,
                feedback = "نه دقیقاً؛ امواج سطحی معمولاً آخرین گروه موجی هستند که می‌رسند، اما دامنه لرزش آن‌ها در سطح بسیار بیشتر است.",
            ),
        ),
    )

    val missions: List<MissionDefinition> = listOf(
        MissionDefinition(
            id = MissionId.JOURNEY_TO_CENTER,
            title = "سفر به مرکز زمین",
            objective = "هر چهار لایه اصلی زمین را کاوش کنید و حالت فیزیکی آن‌ها را بشناسید.",
            instruction = "به بخش «کاوش ساختار زمین» بروید، حالت برش‌خورده یا انفجاری را ببینید و روی هر چهار لایه (پوسته، گوشته، هسته خارجی و هسته داخلی) بزنید.",
            scientificHint = "فقط هسته خارجی در حالت مایع است؛ هسته داخلی با وجود دمای بالا به‌دلیل فشار عظیم جامد می‌ماند.",
            targetScreenName = "earth_explorer",
        ),
        MissionDefinition(
            id = MissionId.TRACK_P_WAVE,
            title = "ردیابی موج P",
            objective = "شبیه‌سازی موج P را اجرا کنید و رفتار انتشار آن در لایه‌های زمین را بررسی نمایید.",
            instruction = "در آزمایشگاه امواج، نوع موج را روی P بگذارید و پخش را اجرا کنید تا موج از پوسته، گوشته و هسته‌ها عبور کند؛ سپس به پرسش تأیید پاسخ دهید.",
            scientificHint = "امواج P طولی/فشاری هستند و می‌توانند هم در مواد جامد و هم در مایعات منتشر شوند.",
            targetScreenName = "wave_lab",
            verificationQuestion = "رفتار موج P در برخورد با هسته خارجی مایع چیست؟",
            verificationOptions = listOf(
                QuizOption("p_pass", "عبور می‌کند و تغییر سرعت/مسیر می‌دهد", true, "درست است! موج P از مایع عبور می‌کند اما در مرز هسته خارجی افت سرعت و شکست دارد."),
                QuizOption("p_stop", "به‌طور کامل متوقف می‌شود", false, "این رفتار موج برشی S است، نه موج فشاری P."),
            ),
        ),
        MissionDefinition(
            id = MissionId.IMPASSABLE_BOUNDARY,
            title = "مرز غیرقابل عبور",
            objective = "کشف کنید چرا امواج S از هسته خارجی مایع عبور نمی‌کنند.",
            instruction = "در آزمایشگاه امواج، موج S را انتخاب و اجرا کنید تا متوقف شدن آن در مرز گوشته–هسته خارجی و ایجاد منطقه سایه را ببینید؛ سپس پرسش را پاسخ دهید.",
            scientificHint = "مایعات مقاومت برشی ندارند؛ به همین دلیل موج عرضی S قادر به انتقال در هسته خارجی مایع نیست.",
            targetScreenName = "wave_lab",
            verificationQuestion = "چرا منطقه سایه موج S در آن سوی زمین ایجاد می‌شود؟",
            verificationOptions = listOf(
                QuizOption("s_liquid", "زیرا هسته خارجی مایع است و موج S در مایع منتشر نمی‌شود", true, "دقیق است! توقف موج S در مرز ۲۹۰۰ کیلومتری یکی از قوی‌ترین مدارک مایع بودن هسته خارجی است."),
                QuizOption("s_crust", "زیرا پوسته زمین مانع عبور موج S می‌شود", false, "خیر، امواج S به‌راحتی از پوسته و گوشته جامد عبور می‌کنند."),
            ),
        ),
        MissionDefinition(
            id = MissionId.READ_SEISMOGRAPH,
            title = "خواندن لرزه‌نگار",
            objective = "فازهای ورود موج P و موج S را در لرزه‌نگار بررسی و چالش علمی را حل کنید.",
            instruction = "در آزمایشگاه لرزه‌نگار، حداقل دو فاز را لمس و بررسی کنید و سپس به پرسش «کدام موج زودتر به ایستگاه می‌رسد؟» پاسخ صحیح دهید.",
            scientificHint = "هرچه فاصله ایستگاه تا مرکز سطحی بیشتر باشد، اختلاف زمانی میان ورود P و S بزرگ‌تر می‌شود.",
            targetScreenName = "seismograph",
        ),
        MissionDefinition(
            id = MissionId.DISCOVER_EPICENTER,
            title = "کشف مرکز سطحی",
            objective = "تفاوت و رابطه میان کانون زمین‌لرزه (Hypocenter) و مرکز سطحی (Epicenter) را درک کنید.",
            instruction = "در آزمایشگاه امواج، عمق کانون را تغییر دهید و جابه‌جایی نقطه درونی نسبت به مرکز سطحی روی پوسته را مشاهده کنید؛ سپس پرسش را پاسخ دهید.",
            scientificHint = "مرکز سطحی همیشه دقیقاً بالای کانون و روی سطح زمین قرار دارد.",
            targetScreenName = "wave_lab",
            verificationQuestion = "رابطه دقیق کانون (Hypocenter) و مرکز سطحی (Epicenter) چیست؟",
            verificationOptions = listOf(
                QuizOption("epi_above", "مرکز سطحی نقطه روی سطح زمین، درست بالای کانون است", true, "عالی! کانون محل واقعی آغاز شکست در عمق زمین است و تصویر عمودی آن روی سطح، مرکز سطحی نامیده می‌شود."),
                QuizOption("epi_same", "هر دو دقیقاً در مرکز هسته زمین قرار دارند", false, "خیر، زمین‌لرزه‌ها در سنگ‌های شکننده پوسته و بخش‌های بالایی گوشته رخ می‌دهند."),
            ),
        ),
    )

    val knowledgeTopics: List<KnowledgeTopic> = listOf(
        KnowledgeTopic(
            id = "internal_structure",
            title = "ساختار درونی زمین",
            category = "زمین‌شناسی",
            summary = "زمین از چهار لایه هم‌مرکز با جنس، چگالی و حالت فیزیکی متفاوت ساخته شده است.",
            keyPoints = listOf(
                "از بیرون به داخل: پوسته، گوشته، هسته خارجی و هسته داخلی.",
                "آگاهی ما از اعماق زمین بیشتر از طریق مطالعه امواج لرزه‌ای به دست آمده است.",
                "با افزایش عمق، دما، فشار و چگالی مواد افزایش می‌یابد.",
            ),
            diagramType = KnowledgeDiagramType.EARTH_LAYERS,
            accentColor = ElectricCyan,
            relatedMissionId = MissionId.JOURNEY_TO_CENTER,
        ),
        KnowledgeTopic(
            id = "crust_and_mantle",
            title = "پوسته و گوشته زمین",
            category = "زمین‌شناسی",
            summary = "پوسته نازک و شکننده روی گوشته‌ای بسیار ضخیم و داغ قرار دارد.",
            keyPoints = listOf(
                "پوسته اقیانوسی نازک‌تر و متراکم‌تر از پوسته قاره‌ای است.",
                "گوشته حدود ۸۴ درصد حجم کل زمین را شامل می‌شود.",
                "مرز میان پوسته و گوشته را ناپیوستگی موهوروویچیک (موهو) می‌نامند.",
            ),
            diagramType = KnowledgeDiagramType.EARTH_LAYERS,
            accentColor = CrustColor,
        ),
        KnowledgeTopic(
            id = "outer_core",
            title = "هسته خارجی مایع",
            category = "زمین‌شناسی",
            summary = "لایه فلزی مذاب در عمق ۲۹۰۰ تا ۵۱۵۰ کیلومتری که میدان مغناطیسی زمین را می‌سازد.",
            keyPoints = listOf(
                "عمدتاً از آهن و نیکل مایع تشکیل شده است.",
                "موج‌های S نمی‌توانند از این لایه عبور کنند.",
                "جریان‌های همرفتی آن سپر مغناطیسی زمین در برابر بادهای خورشیدی را ایجاد می‌کنند.",
            ),
            diagramType = KnowledgeDiagramType.SHADOW_ZONE,
            accentColor = OuterCoreColor,
            relatedMissionId = MissionId.IMPASSABLE_BOUNDARY,
        ),
        KnowledgeTopic(
            id = "inner_core",
            title = "هسته داخلی جامد",
            category = "زمین‌شناسی",
            summary = "گوی فلزی بسیار متراکم در قلب زمین که با وجود دمای شدید جامد است.",
            keyPoints = listOf(
                "شعاع تقریبی آن حدود ۱۲۲۰ کیلومتر است.",
                "فشار فوق‌العاده زیاد مانع از ذوب شدن آهن و نیکل می‌شود.",
                "امواج P در این بخش سریع‌تر از هسته خارجی حرکت می‌کنند.",
            ),
            diagramType = KnowledgeDiagramType.EARTH_LAYERS,
            accentColor = InnerCoreColor,
        ),
        KnowledgeTopic(
            id = "earthquake_basics",
            title = "مبانی زمین‌لرزه",
            category = "لرزه‌شناسی",
            summary = "آزاد شدن ناگهانی انرژی کشسانی ذخیره‌شده در سنگ‌ها و گسل‌های زمین.",
            keyPoints = listOf(
                "تنش‌های ناشی از حرکت ورقه‌های زمین‌ساختی در سنگ‌ها ذخیره می‌شوند.",
                "هنگامی که تنش از مقاومت سنگ بیشتر شود، گسل دچار لغزش ناگهانی می‌شود.",
                "انرژی آزادشده به‌صورت امواج لرزه‌ای در تمام جهات پخش می‌شود.",
            ),
            diagramType = KnowledgeDiagramType.FOCUS_EPICENTER,
            accentColor = MagmaOrange,
        ),
        KnowledgeTopic(
            id = "focus_epicenter",
            title = "کانون و مرکز سطحی زمین‌لرزه",
            category = "لرزه‌شناسی",
            summary = "دو نقطه کلیدی برای مشخص کردن محل دقیق وقوع زمین‌لرزه.",
            keyPoints = listOf(
                "کانون (Hypocenter): نقطه آغاز گسیختگی در اعماق زمین.",
                "مرکز سطحی (Epicenter): نقطه روی سطح زمین درست در بالای کانون.",
                "فاصله عمودی میان این دو نقطه، «عمق کانون» نام دارد.",
            ),
            diagramType = KnowledgeDiagramType.FOCUS_EPICENTER,
            accentColor = WarningAmber,
            relatedMissionId = MissionId.DISCOVER_EPICENTER,
        ),
        KnowledgeTopic(
            id = "p_waves",
            title = "امواج P (اولیه)",
            category = "فیزیک امواج",
            summary = "سریع‌ترین امواج لرزه‌ای با حرکت فشاری–انبساطی در راستای انتشار.",
            keyPoints = listOf(
                "ذرات سنگ در جهت موازی با حرکت موج به جلو و عقب می‌روند.",
                "در جامدات و مایعات (از جمله هسته خارجی) منتشر می‌شوند.",
                "معمولاً نخستین لرزشی هستند که در لرزه‌نگار ثبت می‌شوند.",
            ),
            diagramType = KnowledgeDiagramType.P_WAVE_MOTION,
            accentColor = ElectricCyan,
            relatedMissionId = MissionId.TRACK_P_WAVE,
        ),
        KnowledgeTopic(
            id = "s_waves",
            title = "امواج S (ثانویه)",
            category = "فیزیک امواج",
            summary = "امواج برشی یا عرضی که کندتر از P حرکت می‌کنند و تنها از جامدات می‌گذرند.",
            keyPoints = listOf(
                "ارتعاش ذرات عمود بر جهت انتشار موج است.",
                "در مایعات و گازها منتشر نمی‌شوند.",
                "توقف آن‌ها در هسته خارجی دلیل علمی مایع بودن آن است.",
            ),
            diagramType = KnowledgeDiagramType.S_WAVE_MOTION,
            accentColor = MagmaOrange,
            relatedMissionId = MissionId.IMPASSABLE_BOUNDARY,
        ),
        KnowledgeTopic(
            id = "surface_waves",
            title = "امواج سطحی",
            category = "فیزیک امواج",
            summary = "امواجی که تنها در نزدیکی سطح زمین حرکت می‌کنند و دامنه بزرگی دارند.",
            keyPoints = listOf(
                "شامل امواج لاو (افقی) و امواج رایلی (غلتان بیضوی) هستند.",
                "از امواج درونی P و S کندترند اما معمولاً بیشترین تکان سطحی را می‌سازند.",
                "با افزایش عمق زمین‌لرزه، اثر آن‌ها در سطح کاهش می‌یابد.",
            ),
            diagramType = KnowledgeDiagramType.SURFACE_WAVE_MOTION,
            accentColor = WarningAmber,
        ),
        KnowledgeTopic(
            id = "seismograph",
            title = "لرزه‌نگار و لرزه‌نگاشت",
            category = "ابزارهای علمی",
            summary = "دستگاهی دقیق برای ثبت حرکت زمین بر حسب زمان.",
            keyPoints = listOf(
                "لرزه‌نگاشت (Seismogram) نمودار دامنه ارتعاش در برابر زمان است.",
                "اختلاف زمان ورود S و P (S − P) معیار ساده‌ای برای تخمین فاصله است.",
                "با ترکیب داده چند ایستگاه، مرکز سطحی زمین‌لرزه تعیین می‌شود.",
            ),
            diagramType = KnowledgeDiagramType.SEISMOGRAPH_READING,
            accentColor = IceBlue,
            relatedMissionId = MissionId.READ_SEISMOGRAPH,
        ),
        KnowledgeTopic(
            id = "shadow_zones",
            title = "مناطق سایه لرزه‌ای",
            category = "فیزیک امواج",
            summary = "نواحی زاویه‌ای روی زمین که به‌علت ساختار هسته، امواج مستقیم S یا P به آن‌ها نمی‌رسند.",
            keyPoints = listOf(
                "منطقه سایه موج S از زاویه حدود ۱۰۳° تا ۱۸۰° از مرکز سطحی ادامه دارد.",
                "منطقه سایه موج P حدود ۱۰۳° تا ۱۴۲° است (به‌دلیل شکست موج در هسته خارجی).",
                "این سایه‌ها کلید کشف مرز گوشته و هسته توسط دانشمندان بودند.",
            ),
            diagramType = KnowledgeDiagramType.SHADOW_ZONE,
            accentColor = MantleColor,
        ),
    )

    val badges: List<BadgeDefinition> = listOf(
        BadgeDefinition(
            id = "beginner_geologist",
            title = "زمین‌شناس تازه‌کار",
            description = "اولین گام علمی خود را در SEISMO 3D بردارید و نخستین لایه یا مأموریت را تکمیل کنید.",
            accentColor = IceBlue,
        ),
        BadgeDefinition(
            id = "layer_explorer",
            title = "کاوشگر لایه‌ها",
            description = "هر چهار لایه زمین (پوسته، گوشته، هسته خارجی و داخلی) را کشف کنید.",
            accentColor = CrustColor,
        ),
        BadgeDefinition(
            id = "p_wave_hunter",
            title = "شکارچی موج P",
            description = "مأموریت ردیابی موج P را با موفقیت به پایان برسانید.",
            accentColor = ElectricCyan,
        ),
        BadgeDefinition(
            id = "seismograph_analyst",
            title = "تحلیلگر لرزه‌نگار",
            description = "چالش خواندن لرزه‌نگار و شناسایی موج سریع‌تر را درست پاسخ دهید.",
            accentColor = WarningAmber,
        ),
        BadgeDefinition(
            id = "earth_researcher",
            title = "پژوهشگر زمین",
            description = "تمام پنج مأموریت علمی SEISMO 3D را با موفقیت تکمیل کنید.",
            accentColor = SuccessEmerald,
        ),
    )
}
