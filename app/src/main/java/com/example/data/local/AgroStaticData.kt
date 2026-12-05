package com.example.data.local

import com.example.data.model.BscAgNote
import com.example.data.model.DailyTrafficPoint
import com.example.data.model.GuessPaperChapter
import com.example.data.model.MandiRate
import com.example.data.model.ModelExamQuestion
import com.example.data.model.SarkariScheme
import com.example.data.model.VviQuestion

object AgroStaticData {

    val weeklyTraffic = listOf(
        DailyTrafficPoint("Mon", 340),
        DailyTrafficPoint("Tue", 485),
        DailyTrafficPoint("Wed", 420),
        DailyTrafficPoint("Thu", 610),
        DailyTrafficPoint("Fri", 755),
        DailyTrafficPoint("Sat", 890),
        DailyTrafficPoint("Sun", 1040)
    )

    val bscAgNotes = listOf(
        BscAgNote(
            id = "ag101",
            semester = "Sem 1",
            subjectCode = "AGRO-111",
            title = "Fundamentals of Agronomy",
            subtitleHinglish = "Fasal utpadan, Tillage, Seed rate aur Irrigation basics",
            readTimeMinutes = 12,
            keyTopics = listOf("Tillage & Tilth", "Crop Geometry", "Cropping Intensity", "Weed Management", "Harvest Index"),
            contentHinglish = """
                1. Agronomy kya hai?
                Agronomy Agriculture ki woh branch hai jo crop production aur soil management ke principles aur practices padhati hai.
                
                2. Tillage (Jutai) ke Types:
                - Primary Tillage: Mitti ko palatna aur sakht parat todna (MB Plough, Disc Plough).
                - Secondary Tillage: Seedbed taiyar karna aur kharpatwar hatana (Harrow, Cultivator, Planker).
                - Zero Tillage: Bina jutai ke seed drill se direct sowing (Wheat after Rice me best!).
                
                3. Important Formulas (Exam me zaroor aata hai):
                - Cropping Intensity (%) = (Gross Cropped Area / Net Sown Area) x 100
                - Harvest Index (%) = (Economic Yield / Biological Yield) x 100
                
                4. Kharif vs Rabi vs Zaid Crops:
                - Kharif (June-Oct): Dhan (Rice), Makka, Bajra, Soyabean, Kapas.
                - Rabi (Oct-March): Gehun (Wheat), Chana, Sarson, Matar, Masoor.
                - Zaid (March-June): Moong, Urad, Tarbooz, Kakdi.
            """.trimIndent()
        ),
        BscAgNote(
            id = "ss102",
            semester = "Sem 1",
            subjectCode = "SOIL-112",
            title = "Fundamentals of Soil Science",
            subtitleHinglish = "Mitti ka pH, NPK nutrients, Soil Profile aur Organic Matter",
            readTimeMinutes = 14,
            keyTopics = listOf("Soil Horizons (O,A,E,B,C,R)", "Soil pH & EC", "17 Essential Nutrients", "Cation Exchange Capacity"),
            contentHinglish = """
                1. Soil Composition (Ideal Loamy Soil):
                - Mineral Matter: 45%
                - Organic Matter (Humus): 5%
                - Soil Water: 25%
                - Soil Air: 25%
                
                2. Soil pH Scale:
                - Acidic Soil (< 6.5): Lime (Chuna - CaCO3) daalkar sudhar karein.
                - Neutral Soil (6.5 - 7.5): Sabhi fasalon ke liye best!
                - Alkaline / Sodic Soil (> 8.5): Gypsum (CaSO4.2H2O) use karein.
                
                3. 17 Essential Plant Nutrients (Arnon & Stout):
                - Primary Macro: Nitrogen (N), Phosphorus (P), Potassium (K)
                - Secondary Macro: Calcium (Ca), Magnesium (Mg), Sulphur (S)
                - Micronutrients: Fe, Mn, Zn, Cu, B, Mo, Cl, Ni.
            """.trimIndent()
        ),
        BscAgNote(
            id = "gp201",
            semester = "Sem 2",
            subjectCode = "GPB-121",
            title = "Genetics & Plant Breeding",
            subtitleHinglish = "Mendel ke Niyam, Hybrid Seed Production aur Heterosis",
            readTimeMinutes = 15,
            keyTopics = listOf("Mendelian Laws", "Self vs Cross Pollination", "Pure Line Selection", "Hybrid Vigour (Heterosis)"),
            contentHinglish = """
                1. Mendel's Laws of Inheritance:
                - Law of Dominance: F1 generation me dominant character dikhta hai.
                - Law of Segregation: Gamete formation par alleles alag ho jaate hain (3:1 ratio).
                - Law of Independent Assortment: Do traits ek dusre se independent inherit hote hain (9:3:3:1).
                
                2. Breeding Methods:
                - Mass Selection: Cross-pollinated crops me common.
                - Pure Line Selection: Self-pollinated crops (Wheat, Rice) ke liye best.
                - Pedigree Method: Crossing ke baad F2 se selection aur record rakhna.
            """.trimIndent()
        ),
        BscAgNote(
            id = "ent301",
            semester = "Sem 3",
            subjectCode = "ENT-211",
            title = "Agricultural Entomology & IPM",
            subtitleHinglish = "Keedon ki pehchan, Economic Threshold Level aur IPM control",
            readTimeMinutes = 11,
            keyTopics = listOf("IPM Pyramid", "ETL & EIL", "Stem Borer & Aphids", "Bio-control (Trichogramma)"),
            contentHinglish = """
                1. Integrated Pest Management (IPM):
                - Cultural Control: Crop rotation, deep summer ploughing, resistant varieties.
                - Mechanical Control: Light traps, pheromone traps, hand picking.
                - Biological Control: Trichogramma egg parasitoid, Ladybird beetle, Neem oil (Azadirachtin).
                - Chemical Control: Last option jab pest Economic Threshold Level (ETL) cross kare.
            """.trimIndent()
        ),
        BscAgNote(
            id = "pp302",
            semester = "Sem 3",
            subjectCode = "PATH-212",
            title = "Plant Pathology & Crop Diseases",
            subtitleHinglish = "Rust, Blight, Smut aur Fungal/Bacterial bimariyon ka ilaj",
            readTimeMinutes = 13,
            keyTopics = listOf("Disease Triangle", "Wheat Rusts", "Late Blight of Potato", "Fungicide Classification"),
            contentHinglish = """
                1. Disease Triangle:
                Disease tabhi hoti hai jab Susceptible Host + Virulent Pathogen + Favourable Environment teeno ek saath hon.
                
                2. Major Crop Diseases:
                - Wheat Black Stem Rust: Puccinia graminis tritici (Barberry alternate host).
                - Rice Blast: Magnaporthe oryzae (Boat-shaped spots on leaf).
                - Potato Late Blight: Phytophthora infestans (Irish Famine 1845).
                - Red Rot of Sugarcane: Colletotrichum falcatum (Alcoholic smell in split cane).
            """.trimIndent()
        ),
        BscAgNote(
            id = "hort401",
            semester = "Sem 4",
            subjectCode = "HORT-221",
            title = "Horticulture & Orchard Management",
            subtitleHinglish = "Grafting, Layering, Pruning aur Mango/Citrus cultivation",
            readTimeMinutes = 10,
            keyTopics = listOf("Propagation Methods", "Training & Pruning", "High Density Planting", "Post-Harvest Handling"),
            contentHinglish = """
                1. Plant Propagation Methods:
                - Mango: Veneer grafting / Epicotyl (stone) grafting.
                - Guava: Air layering (Gootee) / Patch budding.
                - Citrus / Rose: T-budding / Shield budding.
                - Banana: Sword suckers.
                
                2. Orchard Planting Systems:
                - Square System (Most common), Rectangular, Quincunx (filler tree in center), Hexagonal (15% more plants).
            """.trimIndent()
        )
    )

    val mandiRates = listOf(
        MandiRate("m1", "Wheat (Gehun)", "गेहूं", "Hapur Mandi", "Uttar Pradesh", 2275, 2490, 2395, 2.4, "Aaj 09:30 AM"),
        MandiRate("m2", "Mustard (Sarson)", "सरसों", "Alwar Mandi", "Rajasthan", 5420, 5890, 5680, 3.1, "Aaj 09:15 AM"),
        MandiRate("m3", "Paddy Basmati", "धान बासमती", "Karnal Mandi", "Haryana", 3450, 3890, 3710, -0.8, "Aaj 09:00 AM"),
        MandiRate("m4", "Soyabean", "सोयाबीन", "Indore Mandi", "Madhya Pradesh", 4380, 4760, 4590, 1.7, "Aaj 08:45 AM"),
        MandiRate("m5", "Gram (Chana)", "चना", "Kota Mandi", "Rajasthan", 5600, 6150, 5920, 2.9, "Aaj 08:30 AM"),
        MandiRate("m6", "Maize (Makka)", "मक्का", "Gulabbagh Mandi", "Bihar", 2090, 2340, 2225, 1.2, "Aaj 08:15 AM"),
        MandiRate("m7", "Potato (Aaloo)", "आलू", "Agra Mandi", "Uttar Pradesh", 1180, 1540, 1360, -1.5, "Aaj 08:00 AM"),
        MandiRate("m8", "Cotton (Kapas)", "कपास", "Bathinda Mandi", "Punjab", 6950, 7480, 7240, 0.9, "Aaj 07:50 AM")
    )

    val sarkariSchemes = listOf(
        SarkariScheme(
            id = "s1",
            title = "PM-KISAN Samman Nidhi Yojana",
            shortTag = "₹6,000 / Saal",
            benefitHighlight = "Har saal ₹6,000 seedha bank khate me (3 kishton me ₹2,000)",
            summaryHinglish = "Chhote aur seemant kisan parivaron ko kheti ke kharch (beej, khad) ke liye sarkar ki taraf se seedhi aarthik madad.",
            eligibility = listOf("Bharat ka nagarik kisan ho jiske naam kheti ki zameen (Khatauni) ho", "e-KYC aur Aadhaar Bank seeding complete ho"),
            documentsRequired = listOf("Aadhaar Card", "Land Records (Khatauni/Khasra)", "Bank Passbook", "Active Mobile Number"),
            applySteps = listOf("pmkisan.gov.in par 'New Farmer Registration' kholen", "Aadhaar OTP verify karke zameen ka detail bharein", "Nearest CSC center se e-KYC karwayein"),
            portalUrl = "https://pmkisan.gov.in"
        ),
        SarkariScheme(
            id = "s2",
            title = "Pradhan Mantri Fasal Bima Yojana (PMFBY)",
            shortTag = "Fasal Bima",
            benefitHighlight = "Kharif 2%, Rabi 1.5% premium par poori fasal ka bima",
            summaryHinglish = "Olavrishti, sookha, baadh ya keedon se fasal kharab hone par bima claim milta hai.",
            eligibility = listOf("Sabhi rait aur bataidar kisan apply kar sakte hain", "KCC wale kisanon ke liye optional/linked facility"),
            documentsRequired = listOf("Bhoomi Praman Patra", "Aadhaar Card", "Bank Account", "Buvai (Sowing) Certificate"),
            applySteps = listOf("pmfby.gov.in ya Crop Insurance App open karein", "Apna state, district aur fasal select karein", "Cut-off date se pehle premium jama karein"),
            portalUrl = "https://pmfby.gov.in"
        ),
        SarkariScheme(
            id = "s3",
            title = "Kisan Credit Card (KCC)",
            shortTag = "4% Byaj Loan",
            benefitHighlight = "₹3 Lakh tak sasta krishi loan sirf 4% effective interest par",
            summaryHinglish = "Beej, urvarak, pashupalan aur machhli palan ke liye bina zyada kagazi karwai ke sasta loan.",
            eligibility = listOf("Kisan, Pashupalak aur Matsya palak", "Umar 18 se 75 saal ke beech"),
            documentsRequired = listOf("Aadhaar + PAN Card", "Khasra Khatauni", "2 Passport Photos"),
            applySteps = listOf("Apne nazdiki Grameen Bank ya SBI branch jayein", "KCC Application Form bharein aur land papers lagayein", "PM-KISAN Portal se bhi online KCC form download hota hai"),
            portalUrl = "https://pmkisan.gov.in"
        ),
        SarkariScheme(
            id = "s4",
            title = "Soil Health Card (Mrida Swasthya Card)",
            shortTag = "Free Mitti Janch",
            benefitHighlight = "Khet ki mitti ki free NPK, pH aur micronutrient test report",
            summaryHinglish = "Har 2 saal me khet ki mitti ki janch karake sahi matra me khad dalne ki salah milti hai.",
            eligibility = listOf("Bharat ke sabhi kisan apni kheti ki mitti test kara sakte hain"),
            documentsRequired = listOf("Aadhaar Card", "Khet ka Khasra number aur Mitti ka sample"),
            applySteps = listOf("Khet se V-shape gaddha khodkar 5-6 jagah se mitti lein", "Krishi Vigyan Kendra (KVK) me sample jama karein", "soilhealth.dac.gov.in se card download karein"),
            portalUrl = "https://soilhealth.dac.gov.in"
        ),
        SarkariScheme(
            id = "s5",
            title = "Agri-Clinics & Agri-Business (ACABC)",
            shortTag = "Agri Students",
            benefitHighlight = "B.Sc Ag / 12th Ag students ko apna Agri-Business kholne par 36%-44% Subsidy",
            summaryHinglish = "Agriculture students apna Soil Testing Lab, Beej Kendra ya Crop Clinic kholne ke liye ₹20 Lakh tak loan + subsidy le sakte hain.",
            eligibility = listOf("Agriculture Diploma, 12th Agriculture ya B.Sc Agriculture graduates"),
            documentsRequired = listOf("Agri Degree / Marksheet", "Project Report", "Aadhaar & Bank Details"),
            applySteps = listOf("acabcmis.gov.in par free 45-day training ke liye apply karein", "Training ke baad NABARD subsidy ke sath bank loan lein"),
            portalUrl = "https://www.acabcmis.gov.in"
        )
    )

    val vviQuestions = listOf(
        VviQuestion(
            id = "v1",
            board = "UP Board (Prayagraj)",
            classLevel = "12th",
            chapter = "Agronomy & Soil Management",
            marks = 6,
            questionHinglish = "Gehun (Wheat) ki vaigyanik kheti ka varnan karein: Unnat kismein, Seed rate, NPK matra aur Sinchai ki avasthaayein likhein.",
            answerHint = "Kismein: HD-2967, DBW-187, HD-3086. Seed rate: 100 kg/ha. NPK: 120:60:40 kg/ha. CRI stage (21 din) par pehli sinchai zaroori hai.",
            repeatYears = "2024, 2023, 2021, 2019"
        ),
        VviQuestion(
            id = "v2",
            board = "UP Board (Prayagraj)",
            classLevel = "12th",
            chapter = "Animal Husbandry & Dairy",
            marks = 4,
            questionHinglish = "Sahiwal aur Murrah nasl ki visheshtayein aur dugdha utpadan kshamta likhein.",
            answerHint = "Sahiwal (cow): Lal-bhura rang, dheeli twacha, 1800-2500L milk/lactation. Murrah (buffalo): Jet black, jalebi jaise mude seeng, 2000-2800L milk.",
            repeatYears = "2024, 2022, 2020"
        ),
        VviQuestion(
            id = "v3",
            board = "Bihar Board (BSEB)",
            classLevel = "12th",
            chapter = "Crop Production & Protection",
            marks = 5,
            questionHinglish = "Dhan (Rice) me Khaira Rog aur Blast bimari ke lakshan aur niyantran ke upay batayein.",
            answerHint = "Khaira Rog: Zinc ki kami se hota hai — 5 kg Zinc Sulphate + 2.5 kg Chuna/ha spray karein. Blast: Tricyclazole 0.6g/L spray karein.",
            repeatYears = "2024, 2023, 2022"
        ),
        VviQuestion(
            id = "v4",
            board = "Rajasthan Board (RBSE)",
            classLevel = "12th",
            chapter = "Dryland & Horticulture",
            marks = 4,
            questionHinglish = "Shushk kheti (Dryland Farming) kya hai? Rajasthan me jal sanrakshan ki pramukh vidhiyan likhein.",
            answerHint = "Mulching, Contour bunding, Drip irrigation, Khadin system aur drought-tolerant crops (Bajra, Moth, Guar) ka upyog.",
            repeatYears = "2024, 2023, 2021"
        ),
        VviQuestion(
            id = "v5",
            board = "All Boards",
            classLevel = "10th",
            chapter = "Krishi Vigyan Basics",
            marks = 4,
            questionHinglish = "Mitti parikshan (Soil Testing) kyun zaroori hai? Mitti ka namuna lene ki sahi vidhi samjhayein.",
            answerHint = "15 cm gahra V-shape cut lagakar 8-10 spots se sample mix karein aur quartering method se 500g sample lab bhejein.",
            repeatYears = "2024, 2023, 2022, 2020"
        ),
        VviQuestion(
            id = "v6",
            board = "All Boards",
            classLevel = "11th",
            chapter = "Agricultural Engineering",
            marks = 5,
            questionHinglish = "Mould Board Plough aur Desi Hal me kya antar hai? Primary tillage implements ke naam likhein.",
            answerHint = "MB Plough mitti ko poori tarah palat (invert) deta hai aur gahri jutai karta hai, jabki Desi Hal sirf V-furrow banata hai.",
            repeatYears = "2024, 2023, 2021"
        )
    )

    val guessPaperChapters = listOf(
        GuessPaperChapter(
            chapterNo = 1,
            chapterName = "Khad, Urvarak aur Mitti Prabandhan (Soil & Fertilizers)",
            probabilityPercent = 95,
            expectedMarks = 14,
            keyQuestions = listOf(
                "Urea, DAP aur MOP me nutrient percentage likhein.",
                "Vermicompost aur Green Manuring (Dhaicha/Sanai) ke labh batayein.",
                "Usar (Alkaline) mitti ko Gypsum se kaise sudharein?"
            )
        ),
        GuessPaperChapter(
            chapterNo = 2,
            chapterName = "Pramukh Kharif & Rabi Fasal Utpadan",
            probabilityPercent = 92,
            expectedMarks = 18,
            keyQuestions = listOf(
                "Gehun ki CRI stage aur Drip/Sprinkler irrigation ke fayde.",
                "Sarson aur Chana me Mahu (Aphid) aur Wilt rog ka niyantran.",
                "SRI (System of Rice Intensification) vidhi ke 5 niyam."
            )
        ),
        GuessPaperChapter(
            chapterNo = 3,
            chapterName = "Udyan Vigyan (Horticulture & Preservation)",
            probabilityPercent = 90,
            expectedMarks = 12,
            keyQuestions = listOf(
                "Aam me Alternate Bearing ki samasya aur upay.",
                "Jelly, Jam aur Squash banane me Pectin aur Sugar ka role.",
                "Amrood me Air Layering (Gootee) ki step-by-step vidhi."
            )
        ),
        GuessPaperChapter(
            chapterNo = 4,
            chapterName = "Pashupalan & Dugdh Vigyan (Dairy Science)",
            probabilityPercent = 88,
            expectedMarks = 14,
            keyQuestions = listOf(
                "Gay aur Bhains ke shuddh doodh ka Lactometer reading & Fat %.",
                "FMD (Khurpaka-Muhpaka) aur Thanelarog (Mastitis) ki roktham.",
                "Silage aur Hay banane ki vidhi aur fayde."
            )
        )
    )

    val modelExamQuestions = listOf(
        ModelExamQuestion(
            id = 1,
            question = "Gehun (Wheat) me pehli sinchai kis avastha (stage) par sabse zaroori hoti hai?",
            options = listOf("CRI Stage (21 din)", "Flowering Stage", "Milking Stage", "Tillering Stage (45 din)"),
            correctIndex = 0,
            explanation = "Crown Root Initiation (CRI) stage buvai ke 20-25 din baad aati hai; is samay paani na dene par 30% tak upaj ghat sakti hai."
        ),
        ModelExamQuestion(
            id = 2,
            question = "Urea urvarak me Nitrogen (N) ki matra kitne pratishat hoti hai?",
            options = listOf("18%", "26%", "46%", "60%"),
            correctIndex = 2,
            explanation = "Urea [CO(NH2)2] me 46% Nitrogen amide roop me hoti hai."
        ),
        ModelExamQuestion(
            id = 3,
            question = "Dhan (Rice) me 'Khaira Rog' kis poshak tatva ki kami se hota hai?",
            options = listOf("Iron (Fe)", "Zinc (Zn)", "Boron (B)", "Sulphur (S)"),
            correctIndex = 1,
            explanation = "Dr. Y.L. Nene ne Pantnagar me khoja tha ki Dhan ka Khaira rog Zinc ki kami se hota hai."
        ),
        ModelExamQuestion(
            id = 4,
            question = "Bharat me 'Harit Kranti' (Green Revolution) ka janak kise mana jata hai?",
            options = listOf("Dr. Verghese Kurien", "Dr. M.S. Swaminathan", "Dr. Norman Borlaug", "Dr. B.P. Pal"),
            correctIndex = 1,
            explanation = "Bharat me Green Revolution ke janak Dr. M.S. Swaminathan hain (Viswa star par Norman Borlaug)."
        ),
        ModelExamQuestion(
            id = 5,
            question = "Usar (Alkaline / Sodic) mitti ke sudhar ke liye sabse upyogi kya hai?",
            options = listOf("Lime (Chuna)", "Gypsum", "Urea", "Potash"),
            correctIndex = 1,
            explanation = "Gypsum (CaSO4.2H2O) sodium ions ko replace karke usar mitti ka pH kam karta hai."
        ),
        ModelExamQuestion(
            id = 6,
            question = "Murrah kis pashu ki sabse mashhoor dugdharu nasl hai?",
            options = listOf("Gay (Cow)", "Bakri (Goat)", "Bhains (Buffalo)", "Bhed (Sheep)"),
            correctIndex = 2,
            explanation = "Murrah (Haryana/Punjab) duniya ki sabse adhik doodh dene wali bhains ki nasl hai."
        ),
        ModelExamQuestion(
            id = 7,
            question = "DAP (Di-Ammonium Phosphate) me Nitrogen aur Phosphorus ki matra kitni hoti hai?",
            options = listOf("18% N aur 46% P2O5", "46% N aur 18% P2O5", "20% N aur 20% P2O5", "12% N aur 32% P2O5"),
            correctIndex = 0,
            explanation = "DAP me 18% Nitrogen aur 46% Phosphorus (P2O5) hota hai."
        ),
        ModelExamQuestion(
            id = 8,
            question = "Aam (Mango) me vyavsayik propagation ki sabse acchi vidhi kaunsi hai?",
            options = listOf("Cutting", "Veneer Grafting", "Seed Sowing", "Suckers"),
            correctIndex = 1,
            explanation = "North India me Mango ke liye Veneer Grafting aur Maharashtra me Epicotyl/Stone grafting popular hai."
        ),
        ModelExamQuestion(
            id = 9,
            question = "Kharif fasal ki buvai kis mahine me ki jati hai?",
            options = listOf("October - November", "March - April", "June - July", "January - February"),
            correctIndex = 2,
            explanation = "Kharif fasalein (Dhan, Makka, Bajra, Soyabean) monsoon ke aane par June-July me boyi jati hain."
        ),
        ModelExamQuestion(
            id = 10,
            question = "Gay ke shuddh doodh ka Lactometer reading aam taur par kitna hota hai?",
            options = listOf("10-15", "28-30", "45-50", "5-8"),
            correctIndex = 1,
            explanation = "Shuddh gay ke doodh ki specific gravity 1.028 - 1.030 hoti hai, yani Lactometer reading 28 se 30 ke beech."
        )
    )
}
