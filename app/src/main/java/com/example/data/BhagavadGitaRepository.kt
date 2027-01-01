package com.example.data

object BhagavadGitaRepository {

    // Exact 18 chapters of Shrimad Bhagavad Gita summing to 700 shlokas:
    // 47+72+43+42+29+47+30+28+34+42+55+20+34+27+20+24+28+78 = 700
    val chapters: List<GitaChapter> = listOf(
        GitaChapter(1, "अर्जुनविषादयोग", "अर्जुन विषाद योग", "Arjuna's Dilemma", 47,
            "कर्तव्य और मोह के बीच अर्जुन के मानसिक द्वंद्व का वर्णन।",
            "Describes Arjuna's moral and emotional turmoil before duty."),
        GitaChapter(2, "सांख्ययोग", "सांख्य योग", "Transcendental Knowledge", 72,
            "आत्मा की अमरता, समत्व और निष्काम कर्म का मूल उपदेश।",
            "Core teachings on the immortal soul, equanimity, and Nishkama Karma."),
        GitaChapter(3, "कर्मयोग", "कर्म योग", "Path of Selfless Action", 43,
            "निस्वार्थ कर्म, कर्तव्य पालन और लोकसंग्रह का मार्ग।",
            "Explains selfless action, duty, and leading by example."),
        GitaChapter(4, "ज्ञानकर्मसंन्यासयोग", "ज्ञान कर्म संन्यास योग", "Wisdom & Renunciation in Action", 42,
            "दिव्य ज्ञान, कर्म-अकर्म का भेद और गुरु से सत्य की प्राप्ति।",
            "Clarifies wisdom in action, divine purpose, and humble learning."),
        GitaChapter(5, "कर्मसंन्यासयोग", "कर्म संन्यास योग", "Renunciation of Action", 29,
            "कर्मयोग और संन्यास की एकता, और भीतर की शांति।",
            "Shows how selfless work and inner renunciation lead to peace."),
        GitaChapter(6, "आत्मसंयमयोग", "ध्यान योग", "Path of Meditation", 47,
            "मन पर नियंत्रण, अभ्यास-वैराग्य और ध्यान की विधि।",
            "Teaches mastery of the restless mind through steady practice and meditation."),
        GitaChapter(7, "ज्ञानविज्ञानयोग", "ज्ञान विज्ञान योग", "Knowledge & Realization", 30,
            "ईश्वर के स्वरूप और प्रकृति की दिव्य व्यवस्था का ज्ञान।",
            "Reveals spiritual knowledge and practical realization of the Divine."),
        GitaChapter(8, "अक्षरब्रह्मयोग", "अक्षर ब्रह्म योग", "The Imperishable Absolute", 28,
            "अंतिम विचार, निरंतर स्मरण और आध्यात्मिक लक्ष्य।",
            "Focuses on steady remembrance and eternal consciousness."),
        GitaChapter(9, "राजविद्याराजगुह्ययोग", "राजविद्या राजगुह्य योग", "Royal Knowledge", 34,
            "सरल भक्ति, समर्पण और ईश्वर की सर्वव्यापक करुणा।",
            "Unfolds sovereign wisdom, pure devotion, and universal grace."),
        GitaChapter(10, "विभूतियोग", "विभूति योग", "Divine Manifestations", 42,
            "सृष्टि के हर श्रेष्ठ गुण में ईश्वरीय तेज का दर्शन।",
            "Highlights divine excellence present across creation."),
        GitaChapter(11, "विश्वरूपदर्शनयोग", "विश्वरूप दर्शन योग", "Vision of the Universal Form", 55,
            "विराट विश्वरूप का दर्शन और विनम्र भक्ति का महत्व।",
            "Presents the Cosmic Form and the humility of true devotion."),
        GitaChapter(12, "भक्तियोग", "भक्ति योग", "Path of Devotion", 20,
            "सच्चे भक्त के 35 दिव्य गुण: करुणा, क्षमा, समता और निर्भयता।",
            "Describes the qualities of a loving, balanced, and fearless devotee."),
        GitaChapter(13, "क्षेत्रक्षेत्रज्ञविभागयोग", "क्षेत्र क्षेत्रज्ञ विभाग योग", "Field and Knower", 34,
            "शरीर (क्षेत्र) और चेतना (क्षेत्रज्ञ) का विवेक और सद्गुण।",
            "Distinguishes body, mind, and awareness, praising humility and non-violence."),
        GitaChapter(14, "गुणत्रयविभागयोग", "गुणत्रय विभाग योग", "The Three Gunas", 27,
            "सत्व, रजस और तमस गुणों को समझकर संतुलित जीवन जीना।",
            "Explains Sattva, Rajas, and Tamas and rising to inner balance."),
        GitaChapter(15, "पुरुषोत्तमयोग", "पुरुषोत्तम योग", "The Supreme Spirit", 20,
            "संसार रूपी वृक्ष, आसक्ति से मुक्ति और परम सत्य।",
            "Uses the inverted banyan tree metaphor to teach detachment and clarity."),
        GitaChapter(16, "दैवासुरसम्पद्विभागयोग", "दैवासुर सम्पद् विभाग योग", "Divine & Negative Qualities", 24,
            "निर्भयता, सत्य, दया और क्रोध-लोभ-अहंकार से बचने की शिक्षा।",
            "Contrasts uplifting virtues with destructive impulses like anger and greed."),
        GitaChapter(17, "श्रद्धात्रयविभागयोग", "श्रद्धात्रय विभाग योग", "Threefold Faith", 28,
            "सच्ची श्रद्धा, सात्विक आहार, वाणी का तप और शुद्ध दान।",
            "Covers faith, mindful speech, wholesome living, and pure charity."),
        GitaChapter(18, "मोक्षसंन्यासयोग", "मोक्ष संन्यास योग", "Liberation & Renunciation", 78,
            "संपूर्ण गीता का सार: स्वधर्म, समर्पण, निर्भयता और कर्म-कौशल।",
            "Summarizes the entire Gita: duty, surrender, courage, and righteous action.")
    )

    // Verified canonical Sanskrit shlokas spanning all 18 chapters (authentic Devanagari & meanings)
    val verifiedShlokas: List<GitaShloka> = listOf(
        GitaShloka(
            1, 1,
            "धृतराष्ट्र उवाच।\nधर्मक्षेत्रे कुरुक्षेत्रे समवेता युयुत्सवः।\nमामकाः पाण्डवाश्चैव किमकुर्वत सञ्जय॥",
            "धृतराष्ट्र ने कहा: हे संजय! धर्मभूमि कुरुक्षेत्र में युद्ध की इच्छा से एकत्र हुए मेरे और पाण्डु के पुत्रों ने क्या किया?",
            "भगवद्गीता का आरंभ आत्म-चिंतन और धर्म की भूमि में सही-गलत के संघर्ष से होता है।",
            "The Gita begins on the field of Dharma, symbolizing our inner choice between selfishness and righteousness.",
            "कठिन परिस्थिति में पहले शांत होकर सत्य और धर्म के पक्ष को स्पष्ट रूप से देखें।",
            "In difficult situations, pause calmly and observe what is right rather than reacting out of attachment."
        ),
        GitaShloka(
            2, 13,
            "देहिनोऽस्मिन्यथा देहे कौमारं यौवनं जरा।\nतथा देहान्तरप्राप्तिर्धीरस्तत्र न मुह्यति॥",
            "जैसे इस शरीर में बाल्यावस्था, युवावस्था और वृद्धावस्था आती है, वैसे ही आत्मा नया शरीर प्राप्त करती है; धीर पुरुष इससे मोहित नहीं होते।",
            "जीवन में परिवर्तन स्वाभाविक है; परिपक्व मन बदलाव से घबराता नहीं।",
            "Change is natural across every stage of life; a steady person remains composed through transitions.",
            "जीवन के बदलते दौर—नौकरी, उम्र या परिस्थितियों—को सहजता से स्वीकार करें।",
            "Accept life transitions calmly without losing inner balance."
        ),
        GitaShloka(
            2, 14,
            "मात्रास्पर्शास्तु कौन्तेय शीतोष्णसुखदुःखदाः।\nआगमापायिनोऽनित्यास्तांस्तितिक्षस्व भारत॥",
            "हे कुन्तीपुत्र! इन्द्रियों के विषय सर्दी-गर्मी और सुख-दुःख देने वाले हैं, वे आने-जाने वाले और अनित्य हैं; इसलिए उन्हें धैर्यपूर्वक सहन करो।",
            "सुख और दुःख दोनों अस्थायी मौसम की तरह आते-जाते रहते हैं।",
            "Pleasure and pain are temporary like seasons; patience helps us stay grounded.",
            "तनाव या असफलता के समय याद रखें—यह कठिन दौर भी बीत जाएगा।",
            "During stress or setbacks, remind yourself that difficult phases are temporary."
        ),
        GitaShloka(
            2, 20,
            "न जायते म्रियते वा कदाचिन्नायं भूत्वा भविता वा न भूयः।\nअजो नित्यः शाश्वतोऽयं पुराणो न हन्यते हन्यमाने शरीरे॥",
            "यह आत्मा न कभी जन्मती है और न मरती है; यह अजन्मा, नित्य, शाश्वत और पुरातन है, शरीर के नष्ट होने पर भी यह नष्ट नहीं होती।",
            "हमारा वास्तविक स्वरूप अस्थायी उतार-चढ़ाव से परे शांत और अटल है।",
            "Your deepest inner consciousness is resilient and untouched by external ups and downs.",
            "असफलता या भय के क्षणों में अपने भीतर के अटल धैर्य पर विश्वास रखें।",
            "Draw inner strength and courage when facing uncertainty."
        ),
        GitaShloka(
            2, 47,
            "कर्मण्येवाधिकारस्ते मा फलेषु कदाचन।\nमा कर्मफलहेतुर्भूर्मा ते सङ्गोऽस्त्वकर्मणि॥",
            "तेरा अधिकार केवल कर्म करने में है, उसके फलों में कभी नहीं। इसलिए फल की इच्छा से कर्म मत कर और न ही अकर्मण्य बन।",
            "अपने प्रयास पर पूरा ध्यान दें, परिणाम की चिंता छोड़कर श्रेष्ठ कर्म करें।",
            "Focus wholeheartedly on your effort and duty without paralyzing anxiety over outcomes.",
            "पढ़ाई, परीक्षा या नौकरी में 100% ईमानदार मेहनत करें और परिणाम की घबराहट कम करें।",
            "Give your 100% effort in studies or work today while letting go of outcome anxiety."
        ),
        GitaShloka(
            2, 48,
            "योगस्थः कुरु कर्माणि सङ्गं त्यक्त्वा धनञ्जय।\nसिद्ध्यसिद्ध्योः समो भूत्वा समत्वं योग उच्यते॥",
            "हे धनंजय! आसक्ति त्यागकर और सफलता-असफलता में समान रहकर कर्म कर; यही समत्व भाव योग कहलाता है।",
            "जीत और हार दोनों में मन का संतुलन बनाए रखना ही सच्चा योग है।",
            "Emotional balance in both success and failure is true Yoga.",
            "प्रशंसा में अहंकार न करें और आलोचना या हार में निराश न हों।",
            "Stay humble in praise and steady during setbacks."
        ),
        GitaShloka(
            2, 62,
            "ध्यायतो विषयान्पुंसः सङ्गस्तेषूपजायते।\nसङ्गात्सञ्जायते कामः कामात्क्रोधोऽभिजायते॥",
            "विषयों का लगातार चिंतन करने से उनमें आसक्ति होती है, आसक्ति से कामना उत्पन्न होती है और कामना में बाधा आने पर क्रोध जन्म लेता है।",
            "अति-चिंतन और मोह से ही इच्छा और क्रोध की श्रृंखला शुरू होती है।",
            "Overthinking desires builds attachment, which turns into frustration and anger when blocked.",
            "जब क्रोध आए तो एक गहरी सांस लें और देखें कि किस अपेक्षा के टूटने से मन विचलित हुआ।",
            "When anger rises, pause and notice which expectation was hurt."
        ),
        GitaShloka(
            3, 8,
            "नियतं कुरु कर्म त्वं कर्म ज्यायो ह्यकर्मणः।\nशरीरयात्रापि च ते न प्रसिद्ध्येदकर्मणः॥",
            "तू अपना निर्धारित कर्तव्य कर्म कर, क्योंकि कर्म न करने की अपेक्षा कर्म करना श्रेष्ठ है; बिना कर्म के तेरा शरीर निर्वाह भी संभव नहीं।",
            "आलस्य त्यागकर नियमित और सार्थक कार्य करना जीवन की आधारशिला है।",
            "Consistent, purposeful action is far superior to inaction or procrastination.",
            "बड़े लक्ष्यों को छोटे दैनिक कार्यों में बांटें और आज ही पहला कदम उठाएं।",
            "Break big goals into small daily habits and take the first step today."
        ),
        GitaShloka(
            3, 21,
            "यद्यदाचरति श्रेष्ठस्तत्तदेवेतरो जनः।\nस यत्प्रमाणं कुरुते लोकस्तदनुवर्तते॥",
            "श्रेष्ठ व्यक्ति जैसा आचरण करता है, अन्य लोग भी वैसा ही अनुसरण करते हैं; वह जो आदर्श प्रस्तुत करता है, संसार उसी का पालन करता है।",
            "हमारा आचरण और उदाहरण शब्दों से अधिक प्रभावशाली होता है।",
            "People follow examples more than advice; personal integrity inspires others.",
            "परिवार और कार्यस्थल में अनुशासन, सत्य और करुणा स्वयं अपने व्यवहार से दिखाएं।",
            "Lead with kindness, honesty, and discipline in your own daily actions."
        ),
        GitaShloka(
            4, 7,
            "यदा यदा हि धर्मस्य ग्लानिर्भवति भारत।\nअभ्युत्थानमधर्मस्य तदात्मानं सृजाम्यहम्॥",
            "हे भारत! जब-जब धर्म की हानि और अधर्म की वृद्धि होती है, तब-तब मैं स्वयं को प्रकट करता हूँ।",
            "सच्चाई, करुणा और न्याय के मार्ग पर चलने वालों को कभी निराश नहीं होना चाहिए।",
            "Goodness and righteousness are never permanently defeated.",
            "कठिन समय में भी सत्य और ईमानदारी का मार्ग न छोड़ें।",
            "Stand by truth and ethical values even when shortcuts look tempting."
        ),
        GitaShloka(
            4, 38,
            "न हि ज्ञानेन सदृशं पवित्रमिह विद्यते।\nतत्स्वयं योगसंसिद्धः कालेनात्मनि विन्दति॥",
            "इस संसार में ज्ञान के समान पवित्र करने वाला कुछ भी नहीं है; समय के साथ योग में सिद्ध व्यक्ति इसे स्वयं अपने भीतर अनुभव करता है।",
            "सच्चा ज्ञान और आत्म-समझ मन के सारे भ्रम और भय दूर कर देती है।",
            "Nothing purifies the mind like clear wisdom, gained gradually through steady practice.",
            "प्रतिदिन कुछ मिनट स्वाध्याय, अच्छी पुस्तकें या गीता चिंतन के लिए निकालें।",
            "Dedicate a few quiet minutes daily to learning and self-reflection."
        ),
        GitaShloka(
            5, 10,
            "ब्रह्मण्याधाय कर्माणि सङ्गं त्यक्त्वा करोति यः।\nलिप्यते न स पापेन पद्मपत्रमिवाम्भसा॥",
            "जो व्यक्ति आसक्ति त्यागकर और ईश्वर को अर्पित कर कर्म करता है, वह जल में कमल के पत्ते की तरह दोषों से अलिप्त रहता है।",
            "कमल कीचड़ में रहकर भी निर्मल रहता है—संसार में रहते हुए भी मन को शांत और शुद्ध रखें।",
            "Like a lotus leaf untouched by water, fulfill responsibilities without inner bitterness.",
            "दबाव और व्यस्तता के बीच भी मन में सेवा भाव और शांति बनाए रखें।",
            "Carry out busy duties with a calm, unburdened mind."
        ),
        GitaShloka(
            6, 5,
            "उद्धरेदात्मनात्मानं नात्मानमवसादयेत्।\nआत्मैव ह्यात्मनो बन्धुरात्मैव रिपुरात्मनः॥",
            "मनुष्य को स्वयं अपना उद्धार करना चाहिए, अपने आपको नीचे नहीं गिराना चाहिए; क्योंकि मनुष्य स्वयं ही अपना मित्र और स्वयं ही अपना शत्रु है।",
            "आपका आत्म-संयम आपको ऊपर उठाता है और नकारात्मकता आपको कमजोर करती है।",
            "Lift yourself up through self-effort; your own disciplined mind is your greatest ally.",
            "खुद की तुलना दूसरों से करना बंद करें और आज अपने भीतर सकारात्मक सुधार शुरू करें।",
            "Stop self-criticism and become your own encouraging, disciplined friend."
        ),
        GitaShloka(
            6, 35,
            "असंशयं महाबाहो मनो दुर्निग्रहं चलम्।\nअभ्यासेन तु कौन्तेय वैराग्येण च गृह्यते॥",
            "हे महाबाहो! निःसंदेह मन चंचल और कठिनता से वश में होने वाला है, पर निरंतर अभ्यास और वैराग्य से इसे वश में किया जा सकता है।",
            "मन भटकना सामान्य है; धैर्यपूर्वक बार-बार ध्यान को वापस लाना ही अभ्यास है।",
            "A wandering mind is normal; gentle, consistent practice and non-attachment calm it.",
            "जब ध्यान भटके तो खुद पर क्रोध न करें—शांत होकर पुनः अपने कार्य या श्वास पर लौट आएं।",
            "When distracted, gently bring your focus back without frustration."
        ),
        GitaShloka(
            7, 7,
            "मत्तः परतरं नान्यत्किञ्चिदस्ति धनञ्जय।\nमयि सर्वमिदं प्रोतं सूत्रे मणिगणा इव॥",
            "हे धनंजय! मुझसे श्रेष्ठ अन्य कुछ भी नहीं है; यह संपूर्ण जगत सूत्र में पिरोए हुए मणियों के समान मुझमें गुँथा हुआ है।",
            "जैसे धागा सभी मोतियों को जोड़ता है, वैसे ही एक दिव्य चेतना पूरे ब्रह्मांड को जोड़ती है।",
            "Just as a thread holds pearls together, one unifying spiritual presence connects all life.",
            "प्रकृति और प्रत्येक जीव के प्रति सम्मान तथा जुड़ाव महसूस करें—आप कभी सचमुच अकेले नहीं हैं।",
            "Feel connected to the wider world; kindness reminds us we are never truly alone."
        ),
        GitaShloka(
            8, 7,
            "तस्मात्सर्वेषु कालेषु मामनुस्मर युध्य च।\nमय्यर्पितमनोबुद्धिर्मामेवैष्यस्यसंशयम्॥",
            "इसलिए हर समय मेरा स्मरण कर और अपना कर्तव्य युद्ध (कर्म) कर; मुझमें मन और बुद्धि अर्पित करने से तू निश्चय ही मुझे प्राप्त करेगा।",
            "ध्यान और कर्तव्य साथ-साथ चलते हैं—आध्यात्मिक स्मरण के साथ अपने कार्य निडर होकर करें।",
            "Remember the Divine while fulfilling your earthly responsibilities wholeheartedly.",
            "दिन का हर काम एक शांत प्रार्थना की तरह पूरी ईमानदारी और एकाग्रता से करें।",
            "Treat your daily work with mindfulness and quiet inner gratitude."
        ),
        GitaShloka(
            9, 22,
            "अनन्याश्चिन्तयन्तो मां ये जनाः पर्युपासते।\nतेषां नित्याभियुक्तानां योगक्षेमं वहाम्यहम्॥",
            "जो भक्त अनन्य भाव से मेरा चिंतन करते हुए मेरी उपासना करते हैं, उन नित्य जुड़े हुए साधकों का योगक्षेम मैं स्वयं वहन करता हूँ।",
            "सच्ची श्रद्धा और ईमानदार प्रयास के साथ मन में अनावश्यक भय से मुक्ति मिलती है।",
            "Wholehearted devotion and steady integrity bring deep inner security and trust.",
            "भविष्य की अत्यधिक चिंता छोड़कर आज अपने कर्तव्य और सद्भाव पर ध्यान केंद्रित करें।",
            "Release excessive worry about tomorrow and trust steady, ethical effort today."
        ),
        GitaShloka(
            9, 26,
            "पत्रं पुष्पं फलं तोयं यो मे भक्त्या प्रयच्छति।\nतदहं भक्त्युपहृतमश्नामि प्रयतात्मनः॥",
            "जो कोई भक्त प्रेमपूर्वक मुझे पत्र, पुष्प, फल या जल अर्पित करता है, उस शुद्ध हृदय वाले भक्त की भेंट को मैं प्रेम से स्वीकार करता हूँ।",
            "भक्ति में दिखावे या धन का नहीं, बल्कि हृदय के शुद्ध प्रेम और भाव का महत्व है।",
            "Sincere love and purity of heart matter infinitely more than grand offerings.",
            "किसी भी काम या प्रार्थना की शुरुआत सच्चे, सरल और विनम्र हृदय से करें।",
            "Approach prayer and daily service with simplicity and sincerity."
        ),
        GitaShloka(
            10, 41,
            "यद्यद्विभूतिमत्सत्त्वं श्रीमदूर्जितमेव वा।\nतत्तदेवावगच्छ त्वं मम तेजोऽंशसम्भवम्॥",
            "जो-जो ऐश्वर्य, सौंदर्य और तेज से युक्त वस्तु या गुण हैं, उन सबको तू मेरे ही तेज के अंश से उत्पन्न समझ।",
            "संसार की हर सकारात्मक प्रतिभा, कला, दया और सौंदर्य में दिव्यता की झलक है।",
            "Every spark of beauty, wisdom, and strength in the world reflects the Divine.",
            "अपनी और दूसरों की सकारात्मक प्रतिभाओं का सम्मान करें और उनका सदुपयोग करें।",
            "Appreciate beauty, wisdom, and goodness in yourself and others."
        ),
        GitaShloka(
            11, 55,
            "मत्कर्मकृन्मत्परमो मद्भक्तः सङ्गवर्जितः।\nनिर्वैरः सर्वभूतेषु यः स मामेति पाण्डव॥",
            "हे पाण्डव! जो केवल मेरे लिए कर्म करता है, आसक्ति से रहित है और समस्त प्राणियों के प्रति वैरभाव से मुक्त है, वही मुझे प्राप्त होता है।",
            "अध्यात्म का सबसे ऊँचा रूप है—सबके प्रति निस्वार्थ करुणा और वैर-रहित हृदय।",
            "Living without hatred toward any being while acting selflessly is true spirituality.",
            "किसी के प्रति द्वेष या कड़वाहट मन में न रखें; क्षमा करने से सबसे पहले आपका मन हल्का होता है।",
            "Let go of resentment toward others—forgiveness frees your own peace of mind."
        ),
        GitaShloka(
            12, 13,
            "अद्वेष्टा सर्वभूतानां मैत्रः करुण एव च।\nनिर्ममो निरहङ्कारः समदुःखसुखः क्षमी॥",
            "जो किसी से द्वेष नहीं करता, सबका मित्र है, करुणा से भरा है, ममत्व और अहंकार से रहित है, सुख-दुःख में समान और क्षमाशील है—वह भक्त मुझे प्रिय है।",
            "सच्चा आध्यात्मिक व्यक्ति मित्रता, करुणा, विनम्रता और क्षमा का जीवंत उदाहरण होता है।",
            "A peaceful soul is friendly, compassionate, humble, forgiving, and balanced.",
            "परिवार और समाज में सुनने की कला, करुणा और धैर्य अपनाएं।",
            "Practice active kindness, patience, and humility in relationships today."
        ),
        GitaShloka(
            13, 8,
            "अमानित्वमदम्भित्वमहिंसा क्षान्तिरार्जवम्।\nआचार्योपासनं शौचं स्थैर्यमात्मविनिग्रहः॥",
            "विनम्रता, पाखंड का अभाव, अहिंसा, क्षमा, सरलता, गुरुजनों का सम्मान, पवित्रता, स्थिरता और आत्मसंयम—यही सच्चा ज्ञान है।",
            "ज्ञान केवल किताबें पढ़ना नहीं, बल्कि विनम्रता, सरलता और आत्म-संयम का आचरण है।",
            "True wisdom is measured by humility, sincerity, non-violence, and self-control.",
            "वाणी और व्यवहार में सरलता तथा पारदर्शिता रखें।",
            "Speak simply, kindly, and truthfully in every conversation."
        ),
        GitaShloka(
            14, 22,
            "प्रकाशं च प्रवृत्तिं च मोहमेव च पाण्डव।\nन द्वेष्टि सम्प्रवृत्तानि न निवृत्तानि काङ्क्षति॥",
            "हे पाण्डव! जो सात्विक प्रकाश, राजसिक सक्रियता और तामसिक मोह के आने पर न उनसे द्वेष करता है और न उनके जाने की कामना करता है—वह गुणातीत है।",
            "मन की बदलती अवस्थाओं—ऊर्जा, आलस्य या स्पष्टता—को साक्षी भाव से देखना सीखें।",
            "Witness changing moods of energy, restlessness, or dullness without judging yourself harshly.",
            "यदि किसी दिन थकान या उदासी लगे तो साक्षी बनकर शांत विश्राम और सकारात्मक दिनचर्या अपनाएं।",
            "Notice shifting moods calmly like passing clouds and return to balanced routines."
        ),
        GitaShloka(
            15, 7,
            "ममैवांशो जीवलोके जीवभूतः सनातनः।\nमनःषष्ठानीन्द्रियाणि प्रकृतिस्थानि कर्षति॥",
            "इस संसार में प्रत्येक जीव मेरा ही सनातन अंश है, जो प्रकृति में स्थित मन और पाँच इन्द्रियों को आकर्षित करता है।",
            "प्रत्येक व्यक्ति में दिव्य संभावना विद्यमान है; इन्द्रियों को सही दिशा देना हमारा दायित्व है।",
            "Every person carries an eternal spark of dignity; guide your senses toward wholesome habits.",
            "स्वयं को कभी कम न समझें और अपनी ऊर्जा को रचनात्मक कार्यों में लगाएं।",
            "Respect your inherent worth and channel your focus toward constructive growth."
        ),
        GitaShloka(
            16, 1,
            "अभयं सत्त्वसंशुद्धिर्ज्ञानयोगव्यवस्थितिः।\nदानं दमश्च यज्ञश्च स्वाध्यायस्तप आर्जवम्॥",
            "निर्भयता, अंतःकरण की शुद्धि, ज्ञान में दृढ़ता, दान, इन्द्रिय-संयम, कर्तव्य-यज्ञ, स्वाध्याय, तप और सरलता—ये दैवी गुण हैं।",
            "निर्भय होना और भीतर से ईमानदार रहना दैवी संपदा के प्रथम लक्षण हैं।",
            "Fearlessness, inner purity, generosity, self-restraint, and learning form noble character.",
            "डर को ज्ञान से जीतें और प्रतिदिन किसी की निःस्वार्थ सहायता करें।",
            "Replace fear with preparation and practice one small act of generosity today."
        ),
        GitaShloka(
            17, 15,
            "अनुद्वेगकरं वाक्यं सत्यं प्रियहितं च यत्।\nस्वाध्यायाभ्यसनं चैव वाङ्मयं तप उच्यते॥",
            "जो वाणी किसी को उद्विग्न न करे, सत्य हो, प्रिय हो और कल्याणकारी हो, तथा स्वाध्याय का अभ्यास—यही वाणी का तप है।",
            "सत्य भी प्रेम और संवेदनशीलता के साथ बोलना चाहिए ताकि किसी का दिल न दुखे।",
            "Speak words that are truthful, calm, gentle, and genuinely helpful.",
            "संवाद में कठोर शब्दों से बचें; समस्या की बजाय समाधान पर ध्यान दें।",
            "Choose calm, respectful words in family and workplace discussions."
        ),
        GitaShloka(
            18, 45,
            "स्वे स्वे कर्मण्यभिरतः संसिद्धिं लभते नरः।\nस्वकर्मनिरतः सिद्धिं यथा विन्दति तच्छृणु॥",
            "अपने-अपने स्वाभाविक कर्तव्य-कर्म में तत्पर रहकर मनुष्य परम सिद्धि प्राप्त करता है।",
            "हर सार्थक कार्य, जब पूरी लगन और ईमानदारी से किया जाए, आध्यात्मिक उन्नति का माध्यम है।",
            "Excellence and inner fulfillment grow when you devote yourself to your own authentic work.",
            "दूसरों से अपनी राह की तुलना न करें; अपने वर्तमान दायित्व को श्रेष्ठता से निभाएं।",
            "Honor your current responsibilities with dedication instead of comparing paths."
        ),
        GitaShloka(
            18, 65,
            "मन्मना भव मद्भक्तो मद्याजी मां नमस्कुरु।\nमामेवैष्यसि सत्यं ते प्रतिजाने प्रियोऽसि मे॥",
            "मुझमें मन लगाने वाला बन, मेरा भक्त बन, मेरी पूजा कर और मुझे प्रणाम कर—तू मुझे ही प्राप्त होगा, यह मेरा सत्य वचन है क्योंकि तू मुझे प्रिय है।",
            "प्रेम, विश्वास और समर्पण के साथ चलने पर जीवन में अकेलापन और भय समाप्त होते हैं।",
            "Trust, gratitude, and heartfelt devotion anchor the mind in warmth and courage.",
            "दिन की शुरुआत और समाप्ति कृतज्ञता के भाव के साथ करें।",
            "Begin and end your day with quiet gratitude."
        ),
        GitaShloka(
            18, 66,
            "सर्वधर्मान्परित्यज्य मामेकं शरणं व्रज।\nअहं त्वां सर्वपापेभ्यो मोक्षयिष्यामि मा शुचः॥",
            "सब कर्तव्य-आसक्तियों और चिंताओं को छोड़कर एक मेरी शरण में आ जा; मैं तुझे समस्त भय और दोषों से मुक्त कर दूँगा, शोक मत कर।",
            "“मा शुचः”—शोक और भय मत कर। समर्पण का अर्थ है भारी बोझ उतारकर निडर होकर आगे बढ़ना।",
            "Do not despair ('Ma Shuchah'). Surrender heavy anxiety and move forward with courage and faith.",
            "जो बातें आपके नियंत्रण में नहीं हैं, उनका बोझ मन से उतार दें और शांत भाव से कर्म करें।",
            "Release the burden of things beyond your control and step forward without fear."
        ),
        GitaShloka(
            18, 78,
            "यत्र योगेश्वरः कृष्णो यत्र पार्थो धनुर्धरः।\nतत्र श्रीर्विजयो भूतिर्ध्रुवा नीतिर्मतिर्मम॥",
            "जहाँ योगेश्वर श्रीकृष्ण और जहाँ धनुर्धर अर्जुन हैं, वहीं श्री, विजय, ऐश्वर्य और अटल नीति विद्यमान रहती है—ऐसा मेरा दृढ़ मत है।",
            "जब दिव्य ज्ञान (कृष्ण) और पुरुषार्थ/कर्तव्य (अर्जुन) का मिलन होता है, तब जीवन में सच्ची सफलता और कल्याण आता है।",
            "Where spiritual wisdom meets courageous action, clarity, ethical strength, and well-being follow.",
            "सही मार्गदर्शन और अपने निरंतर प्रयास को साथ लेकर जीवन के पथ पर आगे बढ़ें।",
            "Combine clear wisdom with dedicated action in your daily life."
        )
    )

    val guidanceTopics: List<GuidanceTopic> = listOf(
        GuidanceTopic(
            key = "stress_anxiety",
            titleHi = "तनाव और चिंता",
            titleEn = "Stress & Anxiety",
            subtitleHi = "मन की अशांति, घबराहट और अनिश्चितता से बाहर निकलने का गीता मार्ग",
            subtitleEn = "Calm anxious overthinking with Gita equanimity",
            recommendedShloka = "BG 2.14 & 2.48",
            seedPromptHi = "मेरे मन में बहुत तनाव और भविष्य की चिंता रहती है। भगवद्गीता के अनुसार मुझे मन को शांत रखने के लिए क्या करना चाहिए?",
            seedPromptEn = "I feel overwhelmed by stress and worry about the future. How can the Bhagavad Gita help me find calm?"
        ),
        GuidanceTopic(
            key = "study_exams",
            titleHi = "पढ़ाई और परीक्षा",
            titleEn = "Study & Exams",
            subtitleHi = "एकाग्रता, परिणाम के भय से मुक्ति और निरंतर अभ्यास",
            subtitleEn = "Concentration, exam courage & consistent study",
            recommendedShloka = "BG 2.47 & 6.35",
            seedPromptHi = "पढ़ाई में मन नहीं लग रहा और परीक्षा का डर सता रहा है। गीता के अनुसार एकाग्रता कैसे बढ़ाऊँ?",
            seedPromptEn = "I struggle to focus on studies and feel exam fear. How can I build concentration using Gita principles?"
        ),
        GuidanceTopic(
            key = "job_career",
            titleHi = "नौकरी और करियर",
            titleEn = "Job & Career",
            subtitleHi = "निष्काम कर्म, कार्य-कौशल और धैर्यपूर्वक प्रगति",
            subtitleEn = "Karma Yoga, work excellence & career clarity",
            recommendedShloka = "BG 2.47 & 18.45",
            seedPromptHi = "करियर में सही निर्णय और काम के दबाव को संतुलित करने के लिए गीता का क्या मार्गदर्शन है?",
            seedPromptEn = "How can I make wise career decisions and handle workplace pressure peacefully?"
        ),
        GuidanceTopic(
            key = "family_relationships",
            titleHi = "परिवार और रिश्ते",
            titleEn = "Family & Relationships",
            subtitleHi = "करुणा, मधुर वाणी, क्षमा और आपसी समझ",
            subtitleEn = "Compassion, gentle speech, forgiveness & harmony",
            recommendedShloka = "BG 12.13 & 17.15",
            seedPromptHi = "परिवार और रिश्तों में मतभेद तथा क्रोध को प्रेम व समझदारी से कैसे संभालें?",
            seedPromptEn = "How can I resolve family misunderstandings with patience, compassion, and calm speech?"
        ),
        GuidanceTopic(
            key = "financial_problems",
            titleHi = "आर्थिक परेशानियाँ",
            titleEn = "Financial Challenges",
            subtitleHi = "धैर्य, ईमानदार परिश्रम और अनावश्यक भय से मुक्ति",
            subtitleEn = "Steady effort, patience & responsible stewardship",
            recommendedShloka = "BG 3.8 & 9.22",
            seedPromptHi = "आर्थिक कठिनाइयों के समय धैर्य, साहस और सही प्रयास कैसे बनाए रखें?",
            seedPromptEn = "How can I maintain courage, patience, and ethical action during financial difficulties?"
        ),
        GuidanceTopic(
            key = "confidence_purpose",
            titleHi = "आत्मविश्वास और जीवन के लक्ष्य",
            titleEn = "Confidence & Life Purpose",
            subtitleHi = "स्वधर्म की पहचान और आत्म-विश्वास का जागरण",
            subtitleEn = "Discovering Swadharma and inner self-confidence",
            recommendedShloka = "BG 6.5 & 18.45",
            seedPromptHi = "मैं अपना आत्मविश्वास और जीवन का स्पष्ट उद्देश्य कैसे खोजूँ?",
            seedPromptEn = "How can I build true self-confidence and discover my meaningful life purpose?"
        ),
        GuidanceTopic(
            key = "loneliness_emotional",
            titleHi = "अकेलापन और भावनात्मक परेशानी",
            titleEn = "Loneliness & Emotional Pain",
            subtitleHi = "भीतरी जुड़ाव, करुणा और संवेदनशील सहारा",
            subtitleEn = "Gentle solace, inner connection & healthy support",
            recommendedShloka = "BG 7.7 & 18.66",
            seedPromptHi = "मैं बहुत अकेलापन और भावनात्मक भारीपन महसूस कर रहा हूँ। कृपया गीता के प्रकाश में मार्गदर्शन दें।",
            seedPromptEn = "I am feeling lonely and emotionally heavy. Please share gentle Gita wisdom and practical comfort."
        ),
        GuidanceTopic(
            key = "discipline_time",
            titleHi = "अनुशासन और समय प्रबंधन",
            titleEn = "Discipline & Time Management",
            subtitleHi = "मन पर संयम, आलस्य पर विजय और नियमित दिनचर्या",
            subtitleEn = "Self-mastery, overcoming procrastination & routine",
            recommendedShloka = "BG 3.8 & 6.5",
            seedPromptHi = "आलस्य छोड़कर रोज़ाना अनुशासन और समय का सही प्रबंधन कैसे करूँ?",
            seedPromptEn = "How can I overcome procrastination and build steady daily discipline?"
        ),
        GuidanceTopic(
            key = "failure_disappointment",
            titleHi = "असफलता और निराशा",
            titleEn = "Failure & Disappointment",
            subtitleHi = "हार के बाद पुनः उठने का साहस और समत्व भाव",
            subtitleEn = "Resilience after setbacks and balanced courage",
            recommendedShloka = "BG 2.48 & 18.66",
            seedPromptHi = "असफलता मिलने के बाद बहुत निराशा हो रही है। पुनः साहस के साथ कैसे उठूँ?",
            seedPromptEn = "I feel deeply disappointed after a setback. How do I rise again with courage?"
        )
    )

    fun shlokasForChapter(chapter: Int): List<GitaShloka> =
        verifiedShlokas.filter { it.chapter == chapter }

    fun searchShlokas(query: String): List<GitaShloka> {
        val q = query.trim().lowercase()
        if (q.isBlank()) return verifiedShlokas
        return verifiedShlokas.filter { s ->
            s.sanskrit.lowercase().contains(q) ||
                s.hindiMeaning.lowercase().contains(q) ||
                s.simpleExplanationHi.lowercase().contains(q) ||
                s.simpleExplanationEn.lowercase().contains(q) ||
                "${s.chapter}.${s.verse}".contains(q)
        }
    }
}
