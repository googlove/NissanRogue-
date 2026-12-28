package com.example.data

import com.example.obd.DtcStatus
import com.example.obd.Elm327Protocol

/**
 * Curated offline diagnostic dictionary tailored for Nissan Rogue (T31, T32, T33)
 * covering QR25DE / PR25DD / KR15DDT engines, Xtronic CVT (JF011E/JF016E/JF017E/CVT-X),
 * AWD/ABS/VDC, BCM/Airbag, and CAN communication modules — plus a full SAE J2012
 * structural fallback decoder for any valid 5-character OBD-II code.
 */
object NissanRogueDtcCatalog {

    val allDefinitions: List<DtcDefinition> = listOf(
        // === XTRONIC CVT TRANSMISSION (NISSAN ROGUE SPECIFIC & CRITICAL) ===
        DtcDefinition(
            code = "P17F0",
            titleUk = "Вібрація варіатора CVT (CVT Judder — перевірка гідроблоку/ланцюга)",
            technicalTitleEn = "CVT Judder (TCM Inspection)",
            category = DtcCategory.CVT_TRANSMISSION,
            severity = DtcSeverity.CRITICAL,
            driveability = Driveability.CAUTION_SERVICE,
            ecuModuleUk = "TCM (Блок керування варіатором)",
            applicableGenerations = "T32 (2014–2020), T33",
            plainExplanationUk = "Блок керування варіатором Xtronic CVT зафіксував пробуксовування ременя або вібрацію тиску оливи під час розгону. Це один із найвідоміших сервісних кодів для Nissan Rogue із CVT JF016E/JF017E.",
            symptomsUk = listOf(
                "Посмикування або вібрація при розгоні на швидкості 30–70 км/год",
                "Плавають оберти двигуна при стабільному натисканні газу",
                "Перехід варіатора в аварійний режим (обмеження динаміки)"
            ),
            rogueCausesUk = listOf(
                "Знос або забруднення клапана керування тиском у гідроблоці (Valve Body)",
                "Низький рівень або деградація трансмісійної рідини Nissan NS-3",
                "Механічний знос штовхаючого ременя або конусів варіатора",
                "Застаріла прошивка TCM (існує сервісний бюлетень Nissan TSB)"
            ),
            recommendedStepsUk = listOf(
                "Перевірити рівень та стан оливи NS-3 на наявність металевої стружки у піддоні",
                "Зчитати лічильник старіння оливи CVT (CVTF Deterioration Date)",
                "Перевірити актуальність ПЗ блоку TCM та виконати діагностику тиску в лінії",
                "Уникати буксирування та різких стартів до огляду на профільному СТО"
            ),
            isManufacturerSpecific = true
        ),
        DtcDefinition(
            code = "P17F1",
            titleUk = "Вібрація варіатора CVT (CVT Judder — перевірка ременя/шківів)",
            technicalTitleEn = "CVT Judder (C/U Inspection)",
            category = DtcCategory.CVT_TRANSMISSION,
            severity = DtcSeverity.CRITICAL,
            driveability = Driveability.DO_NOT_DRIVE,
            ecuModuleUk = "TCM (Блок керування варіатором)",
            applicableGenerations = "T32 (2014–2020), T33",
            plainExplanationUk = "Виявлено критичне прослизання або механічну вібрацію у вузлі конусів і ременя варіатора. На відміну від P17F0, цей код часто свідчить про вже наявний знос механічної частини.",
            symptomsUk = listOf(
                "Відчутні поштовхи або гул з боку трансмісії",
                "Втрата тяги при натисканні педалі акселератора",
                "Загоряння Check Engine та перегрів трансмісії"
            ),
            rogueCausesUk = listOf(
                "Задири на конусах (шківах) та знос металевого ременя CVT",
                "Заклинювання редукційного клапана масляного насоса",
                "Тривала експлуатація без заміни рідини NS-3 та фільтра тонкого очищення"
            ),
            recommendedStepsUk = listOf(
                "Не продовжувати тривалу поїздку, щоб запобігти розриву ременя",
                "Зняти піддон CVT та оглянути магніти на предмет великої стружки",
                "Провести дефектування варіатора на спеціалізованому сервісі"
            ),
            isManufacturerSpecific = true
        ),
        DtcDefinition(
            code = "P0868",
            titleUk = "Низький вторинний тиск рідини в трансмісії CVT",
            technicalTitleEn = "Transmission Fluid Pressure Low (Secondary)",
            category = DtcCategory.CVT_TRANSMISSION,
            severity = DtcSeverity.CRITICAL,
            driveability = Driveability.DO_NOT_DRIVE,
            ecuModuleUk = "TCM (Варіатор Xtronic CVT)",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "Тиск оливи у вторинному контурі варіатора нижчий за необхідний для надійного затискання ременя. Без належного тиску ремінь починає прослизати по конусах.",
            symptomsUk = listOf(
                "Автомобіль мляво рушає або не набирає швидкість",
                "Варіатор переходить в аварійний режим (Limp Mode)",
                "Посторонній свист чи виття під капотом"
            ),
            rogueCausesUk = listOf(
                "Заклинювання клапана масляного насоса CVT",
                "Забитий фільтр-сітка грубого очищення в піддоні",
                "Критично низький рівень рідини NS-2 / NS-3 через підтікання",
                "Несправність датчика вторинного тиску або соленоїда"
            ),
            recommendedStepsUk = listOf(
                "Терміново перевірити рівень рідини CVT та сліди підтікання під авто",
                "Перевірити показники датчика вторинного тиску у реальному часі",
                "Доставити автомобіль на СТО евакуатором для перевірки насоса та гідроблоку"
            )
        ),
        DtcDefinition(
            code = "P0746",
            titleUk = "Збій соленоїда керування тиском «A» (Line Pressure Solenoid)",
            technicalTitleEn = "Pressure Control Solenoid 'A' Performance / Stuck Off",
            category = DtcCategory.CVT_TRANSMISSION,
            severity = DtcSeverity.CRITICAL,
            driveability = Driveability.CAUTION_SERVICE,
            ecuModuleUk = "TCM (Варіатор Xtronic CVT)",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "Соленоїд лінійного тиску «A» у гідроблоці варіатора не забезпечує заданого тиску оливи або підклинює у відкритому/закритому положенні.",
            symptomsUk = listOf(
                "Жорстке вмикання режимів D або R з поштовхом",
                "Обмеження максимальної швидкості та високі оберти",
                "Загоряння індикатора Check Engine"
            ),
            rogueCausesUk = listOf(
                "Забруднення гідроблоку продуктами зносу фрикціонів",
                "Несправність соленоїда лінійного тиску (LPC)",
                "Пошкодження внутрішнього джгута проводки CVT",
                "Зниження продуктивності масляного насоса"
            ),
            recommendedStepsUk = listOf(
                "Перевірити опір соленоїда та цілісність роз'єму на корпусі CVT",
                "Замінити рідину CVT та обидва фільтри (грубого і тонкого очищення)",
                "За потреби виконати ремонт або заміну гідроблоку (Valve Body)"
            )
        ),
        DtcDefinition(
            code = "P0841",
            titleUk = "Помилка діапазону датчика тиску оливи CVT (Датчик B)",
            technicalTitleEn = "Transmission Fluid Pressure Sensor/Switch 'A' Circuit Range/Performance",
            category = DtcCategory.CVT_TRANSMISSION,
            severity = DtcSeverity.WARNING,
            driveability = Driveability.CAUTION_SERVICE,
            ecuModuleUk = "TCM (Варіатор Xtronic CVT)",
            applicableGenerations = "T31, T32",
            plainExplanationUk = "Сигнал від датчика тиску рідини в трансмісії не відповідає очікуваному тиску, розрахованому блоком керування.",
            symptomsUk = listOf(
                "Нестабільна робота варіатора при прогріві",
                "Періодичні ривки при скиданні газу",
                "Помилка може зникати після перезапуску двигуна"
            ),
            rogueCausesUk = listOf(
                "Стара трансмісійна рідина або забитий паперовий фільтр теплообмінника",
                "Окислення контактів датчика тиску всередині або зовні CVT",
                "Збій самого п'єзодатчика тиску в гідроблоці"
            ),
            recommendedStepsUk = listOf(
                "Виконати часткову або повну заміну рідини CVT з заміною фільтра тонкого очищення",
                "Перевірити напругу датчика тиску на холостому ході та під навантаженням",
                "Перевірити роз'єм TCM на вологу та корозію"
            )
        ),
        DtcDefinition(
            code = "P0776",
            titleUk = "Заклинювання соленоїда регулювання тиску «B»",
            technicalTitleEn = "Pressure Control Solenoid 'B' Performance or Stuck Off",
            category = DtcCategory.CVT_TRANSMISSION,
            severity = DtcSeverity.CRITICAL,
            driveability = Driveability.CAUTION_SERVICE,
            ecuModuleUk = "TCM (Варіатор Xtronic CVT)",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "Соленоїд «B» вторинного контуру тиску не реагує належним чином на команди TCM, що порушує зміну передавального відношення.",
            symptomsUk = listOf(
                "Варіатор не «перемикає» передавальне число (високі оберти на трасі)",
                "Поштовхи при старті з місця",
                "Аварійний режим трансмісії"
            ),
            rogueCausesUk = listOf(
                "Знос клапанів гідроблоку JF016E / JF011E",
                "Засмічення каналів гідроблоку стружкою",
                "Вихід з ладу електромагнітного клапана B"
            ),
            recommendedStepsUk = listOf(
                "Провести діагностику тиску в первинному та вторинному контурах",
                "Оглянути піддон CVT на наявність продуктів зносу",
                "Промити або замінити гідроблок із подальшим прописуванням калібрувань"
            )
        ),
        DtcDefinition(
            code = "P1778",
            titleUk = "Несправність крокового двигуна варіатора (Step Motor)",
            technicalTitleEn = "Step Motor Function",
            category = DtcCategory.CVT_TRANSMISSION,
            severity = DtcSeverity.CRITICAL,
            driveability = Driveability.CAUTION_SERVICE,
            ecuModuleUk = "TCM (Варіатор JF011E)",
            applicableGenerations = "T31 (2007–2013)",
            plainExplanationUk = "Кроковий електродвигун, який фізично змінює положення конусів у варіаторі JF011E, не досягає заданої позиції.",
            symptomsUk = listOf(
                "Автомобіль їде наче на першій передачі (макс. 40–60 км/год при 4000 об/хв)",
                "Млявий розгін та підвищена витрата пального"
            ),
            rogueCausesUk = listOf(
                "Вихід з ладу обмоток крокового мотора (типова хвороба Rogue T31)",
                "Заклинювання механічного приводу (лапки) первинного шківа",
                "Обрив проводки між TCM та кроковим мотором"
            ),
            recommendedStepsUk = listOf(
                "Перевірити опір 4-х обмоток крокового мотора (норма ~10–20 Ом)",
                "Замінити кроковий мотор (виконується зі зняттям піддону CVT)",
                "Замінити рідину NS-2 та перевірити клапан насоса"
            ),
            isManufacturerSpecific = true
        ),
        DtcDefinition(
            code = "P0725",
            titleUk = "Немає сигналу обертів двигуна в блоці трансмісії",
            technicalTitleEn = "Engine Speed Input Circuit",
            category = DtcCategory.CVT_TRANSMISSION,
            severity = DtcSeverity.WARNING,
            driveability = Driveability.CAUTION_SERVICE,
            ecuModuleUk = "TCM / ECM",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "Блок варіатора не отримує коректний сигнал про частоту обертання колінвала від блоку двигуна по шині CAN.",
            symptomsUk = listOf(
                "Затримки або удари при перемиканні селектора",
                "Нестабільна робота круїз-контролю",
                "Супутня помилка датчика колінвала P0335"
            ),
            rogueCausesUk = listOf(
                "Несправність датчика положення колінвала (CKP)",
                "Перебої зв'язку шини CAN між ECM та TCM",
                "Поганий контакт маси на двигуні або АКБ"
            ),
            recommendedStepsUk = listOf(
                "Перевірити наявність супутніх кодів P0335 або U1000",
                "Перевірити роз'єми ECM, TCM та точки заземлення на кузові"
            )
        ),
        DtcDefinition(
            code = "P0826",
            titleUk = "Помилка перемикача ручного режиму селектора (Up/Down Switch)",
            technicalTitleEn = "Up and Down Shift Switch Circuit",
            category = DtcCategory.CVT_TRANSMISSION,
            severity = DtcSeverity.INFO,
            driveability = Driveability.SAFE_TO_DRIVE,
            ecuModuleUk = "TCM / Селектор КПП",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "Виявлено невідповідність сигналів мікроперемикачів ручного перемикання передач (+/-) або підрульових пелюсток.",
            symptomsUk = listOf(
                "Не працює ручний режим +/- на селекторі",
                "У режимі D автомобіль їде нормально"
            ),
            rogueCausesUk = listOf(
                "Знос або забруднення мікроперемикачів у механізмі селектора КПП",
                "Пролита рідина на центральну консоль",
                "Пошкодження шлейфу селектора"
            ),
            recommendedStepsUk = listOf(
                "Перевірити коректність відображення положень P-R-N-D-M на приладовій панелі",
                "Очистити або замінити блок мікроперемикачів селектора"
            )
        ),

        // === ENGINE, AIR/FUEL & IGNITION (QR25DE, PR25DD, KR15DDT) ===
        DtcDefinition(
            code = "P0101",
            titleUk = "Вихід за діапазон датчика масової витрати повітря (MAF)",
            technicalTitleEn = "Mass or Volume Air Flow Sensor 'A' Circuit Range/Performance",
            category = DtcCategory.POWERTRAIN_ENGINE,
            severity = DtcSeverity.WARNING,
            driveability = Driveability.CAUTION_SERVICE,
            ecuModuleUk = "ECM (Блок керування двигуном)",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "Датчик витрати повітря (ДМРВ / MAF) передає на комп'ютер двигуна значення, які не збігаються з реальним навантаженням і положенням дросельної заслінки. Дуже часта помилка на Nissan Rogue T32!",
            symptomsUk = listOf(
                "Підвищена витрата пального (+1.5–3 л/100 км)",
                "Провали при натисканні на газ, нестабільний холостий хід",
                "Іноді двигун глохне при різкому гальмуванні"
            ),
            rogueCausesUk = listOf(
                "Забруднення чутливого елемента датчика MAF або брудний повітряний фільтр",
                "Підсмоктування неврахованого повітря через тріщину гофри після MAF",
                "Забруднення дросельної заслінки та необхідність її адаптації",
                "Застаріле ПЗ ECM (для Rogue T32 2014–2018 виходило офіційне оновлення прошивки)"
            ),
            recommendedStepsUk = listOf(
                "Оглянути повітряний фільтр та гофру впуску на наявність тріщин і нещільних хомутів",
                "Акуратно промити датчик MAF спеціальним спреєм (MAF Sensor Cleaner)",
                "Почистити дросельну заслінку та виконати навчання холостого ходу",
                "Перевірити показники MAF на холостому ході (норма для QR25DE: 2.0–3.2 г/с)"
            )
        ),
        DtcDefinition(
            code = "P0420",
            titleUk = "Низька ефективність каталізатора (Банк 1)",
            technicalTitleEn = "Catalyst System Efficiency Below Threshold (Bank 1)",
            category = DtcCategory.POWERTRAIN_ENGINE,
            severity = DtcSeverity.WARNING,
            driveability = Driveability.SAFE_TO_DRIVE,
            ecuModuleUk = "ECM (Система випуску)",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "ЕБУ визначив, що каталітичний нейтралізатор недостатньо ефективно очищає вихлопні гази (порівняння сигналів першого та другого лямбда-зондів).",
            symptomsUk = listOf(
                "Горить Check Engine без помітної втрати потужності (на ранній стадії)",
                "Можливе зниження тяги на високих обертах, якщо соти забиті",
                "Специфічний запах вихлопу"
            ),
            rogueCausesUk = listOf(
                "Природне старіння або оплавлення каталізатора через неякісне пальне",
                "Негерметичність вихлопної системи (прогорання гофри або прокладки до 2-го датчика O2)",
                "Похибка заднього кисневого датчика (Bank 1 Sensor 2)",
                "Підвищена витрата оливи двигуном або пропуски запалювання в минулому"
            ),
            recommendedStepsUk = listOf(
                "Перевірити герметичність вихлопного тракту перед другим лямбда-зондом",
                "Порівняти графіки напруги O2S1 та O2S2 на прогрітому двигуні",
                "Виконати ендоскопію каталізатора (щоб переконатись, що кераміка не руйнується в циліндри)"
            )
        ),
        DtcDefinition(
            code = "P0171",
            titleUk = "Занадто бідна паливно-повітряна суміш (Банк 1)",
            technicalTitleEn = "System Too Lean (Bank 1)",
            category = DtcCategory.POWERTRAIN_ENGINE,
            severity = DtcSeverity.WARNING,
            driveability = Driveability.CAUTION_SERVICE,
            ecuModuleUk = "ECM (Паливна система)",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "У циліндри потрапляє забагато повітря або замало пального. Довгострокова корекція пального (LTFT) перевищила +20–25%.",
            symptomsUk = listOf(
                "Тремтіння двигуна на холостому ході",
                "Втрата динаміки при обгоні, детонація під навантаженням",
                "Ускладнений запуск на холодну"
            ),
            rogueCausesUk = listOf(
                "Підсмоктування повітря через прокладку впускного колектора або шланг PCV",
                "Забруднений датчик MAF (занижує показники витрати повітря)",
                "Зниження тиску паливного насоса або засмічені форсунки",
                "Нещільно закрита кришка маслозаливної горловини або щуп"
            ),
            recommendedStepsUk = listOf(
                "Провести перевірку впускного тракту димогенератором на підсмоктування повітря",
                "Перевірити клапан та шланг вентиляції картера (PCV)",
                "Виміряти тиск у паливній рампі (норма ~3.5 бар для QR25DE)"
            )
        ),
        DtcDefinition(
            code = "P0172",
            titleUk = "Занадто багата паливно-повітряна суміш (Банк 1)",
            technicalTitleEn = "System Too Rich (Bank 1)",
            category = DtcCategory.POWERTRAIN_ENGINE,
            severity = DtcSeverity.WARNING,
            driveability = Driveability.CAUTION_SERVICE,
            ecuModuleUk = "ECM (Паливна система)",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "У двигун подається надлишок пального або не вистачає повітря. Це підвищує витрату пального та шкодить каталізатору.",
            symptomsUk = listOf(
                "Помітно зросла витрата пального, запах бензину з вихлопної труби",
                "Чорний нагар на свічках запалювання",
                "Нестабільна робота на холостих"
            ),
            rogueCausesUk = listOf(
                "Негерметичний клапан продувки адсорбера (EVAP Purge Valve заклинив відкритим)",
                "Підтікання паливної форсунки",
                "Несправність переднього широкосмугового датчика A/F (Bank 1 Sensor 1)",
                "Дуже брудний повітряний фільтр або несправний MAF"
            ),
            recommendedStepsUk = listOf(
                "Перевірити клапан продувки адсорбера EVAP на герметичність",
                "Оцінити корекції пального STFT/LTFT та стан повітряного фільтра",
                "Перевірити форсунки на стенді"
            )
        ),
        DtcDefinition(
            code = "P0300",
            titleUk = "Множинні / випадкові пропуски запалювання",
            technicalTitleEn = "Random/Multiple Cylinder Misfire Detected",
            category = DtcCategory.POWERTRAIN_ENGINE,
            severity = DtcSeverity.CRITICAL,
            driveability = Driveability.DO_NOT_DRIVE,
            ecuModuleUk = "ECM (Система запалювання)",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "Паливна суміш не згоряє стабільно одразу в кількох циліндрах. Якщо індикатор Check Engine блимає — незгоріле пальне руйнує каталізатор!",
            symptomsUk = listOf(
                "Сильна вібрація двигуна («троїть»)",
                "Блимаючий або постійний індикатор Check Engine",
                "Різке падіння потужності та хлопки у вихлопі"
            ),
            rogueCausesUk = listOf(
                "Зношені іридієві свічки запалювання (регламент заміни кожні 90–100 тис. км)",
                "Пробій індивідуальних котушок запалювання або потрапляння оливи у свічкові колодязі",
                "Неякісне пальне з водою чи низьким октановим числом",
                "Підсмоктування повітря або падіння тиску пального"
            ),
            recommendedStepsUk = listOf(
                "Перевірити стан свічок та наявність оливи у свічкових колодязях (прокладка клапанної кришки)",
                "Перевірити котушки запалювання та роз'єми",
                "Не їхати з блимаючим Check Engine, щоб не спалити каталізатор"
            )
        ),
        DtcDefinition(
            code = "P0301",
            titleUk = "Пропуски запалювання у 1-му циліндрі",
            technicalTitleEn = "Cylinder 1 Misfire Detected",
            category = DtcCategory.POWERTRAIN_ENGINE,
            severity = DtcSeverity.CRITICAL,
            driveability = Driveability.CAUTION_SERVICE,
            ecuModuleUk = "ECM (Циліндр 1)",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "Зафіксовано пропуски займання саме в першому циліндрі (рахунок від ланцюга ГРМ — з боку пасажира).",
            symptomsUk = listOf(
                "Нерівна робота двигуна на холостому ході та під навантаженням",
                "Посмикування при розгоні"
            ),
            rogueCausesUk = listOf(
                "Несправна котушка запалювання 1-го циліндра",
                "Зношена або залита свічка запалювання",
                "Засмічена паливна форсунка 1-го циліндра",
                "Знижена компресія (прогорання клапана або прокладки ГБЦ)"
            ),
            recommendedStepsUk = listOf(
                "Поміняти місцями котушку 1-го і 2-го циліндрів — якщо помилка стане P0302, замініть котушку",
                "Оглянути свічку 1-го циліндра на пробій ізолятора",
                "Якщо заміна котушки/свічки не допомогла — перевірити форсунку та компресію"
            )
        ),
        DtcDefinition(
            code = "P0302",
            titleUk = "Пропуски запалювання у 2-му циліндрі",
            technicalTitleEn = "Cylinder 2 Misfire Detected",
            category = DtcCategory.POWERTRAIN_ENGINE,
            severity = DtcSeverity.CRITICAL,
            driveability = Driveability.CAUTION_SERVICE,
            ecuModuleUk = "ECM (Циліндр 2)",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "Виявлено пропуски згоряння паливної суміші у 2-му циліндрі двигуна.",
            symptomsUk = listOf("Вібрація двигуна, особливо у режимі D на світлофорі", "Втрата динаміки"),
            rogueCausesUk = listOf(
                "Вихід з ладу котушки запалювання 2-го циліндра",
                "Зношена свічка або мікротріщина наконечника котушки",
                "Забруднення форсунки 2-го циліндра"
            ),
            recommendedStepsUk = listOf(
                "Переставити котушку на сусідній циліндр для точної перевірки",
                "Оглянути свічку та перевірити відсутність оливи у колодязі"
            )
        ),
        DtcDefinition(
            code = "P0303",
            titleUk = "Пропуски запалювання у 3-му циліндрі",
            technicalTitleEn = "Cylinder 3 Misfire Detected",
            category = DtcCategory.POWERTRAIN_ENGINE,
            severity = DtcSeverity.CRITICAL,
            driveability = Driveability.CAUTION_SERVICE,
            ecuModuleUk = "ECM (Циліндр 3)",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "Виявлено пропуски запалювання у 3-му циліндрі двигуна.",
            symptomsUk = listOf("Троїння двигуна", "Падіння потужності та вібрація кузова"),
            rogueCausesUk = listOf(
                "Несправність котушки запалювання 3-го циліндра",
                "Зношена свічка або потрапляння оливи через сальник свічкового колодязя",
                "Проблема форсунки або компресії 3-го циліндра"
            ),
            recommendedStepsUk = listOf(
                "Перевірити свічку та переставити котушку запалювання на інший циліндр",
                "Заміряти компресію, якщо проблема залишається в 3-му циліндрі"
            )
        ),
        DtcDefinition(
            code = "P0304",
            titleUk = "Пропуски запалювання у 4-му циліндрі",
            technicalTitleEn = "Cylinder 4 Misfire Detected",
            category = DtcCategory.POWERTRAIN_ENGINE,
            severity = DtcSeverity.CRITICAL,
            driveability = Driveability.CAUTION_SERVICE,
            ecuModuleUk = "ECM (Циліндр 4)",
            applicableGenerations = "T31, T32, T33 (4-цил. QR25DE/PR25DD)",
            plainExplanationUk = "Зафіксовано пропуски займання у 4-му циліндрі (найближчий до варіатора / водійської сторони).",
            symptomsUk = listOf("Нерівний холостий хід", "Ривки при розгоні", "Check Engine"),
            rogueCausesUk = listOf(
                "Вихід з ладу котушки або свічки 4-го циліндра",
                "Підтікання форсунки або пропуск прокладки впускного колектора біля 4-го каналу"
            ),
            recommendedStepsUk = listOf(
                "Виконати перехресну перевірку котушки запалювання",
                "Перевірити стан свічки та герметичність впуску"
            )
        ),
        DtcDefinition(
            code = "P0011",
            titleUk = "Збій системи фаз газорозподілу впуску (IVT — Банк 1)",
            technicalTitleEn = "Intake Valve Timing Control Performance (Bank 1)",
            category = DtcCategory.POWERTRAIN_ENGINE,
            severity = DtcSeverity.WARNING,
            driveability = Driveability.CAUTION_SERVICE,
            ecuModuleUk = "ECM (Система VVT / IVT)",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "Розподільчий вал впуску не повертається на заданий кут системою зміни фаз газорозподілу (IVT). Найчастіше причина — олива або клапан фазорегулятора.",
            symptomsUk = listOf(
                "Нестабільний холостий хід, двигун може глохнути",
                "Погіршення розгону на середніх обертах",
                "Сторонній цокіт або шелест з боку ланцюга ГРМ"
            ),
            rogueCausesUk = listOf(
                "Низький рівень моторної оливи або її сильне забруднення (загусла олива)",
                "Заклинювання електромагнітного клапана VVT (IVT Control Solenoid)",
                "Розтягування ланцюга ГРМ (при пробігу понад 180–220 тис. км)",
                "Збій датчика положення розподільчого вала"
            ),
            recommendedStepsUk = listOf(
                "Негайно перевірити рівень і чистоту моторної оливи на щупі!",
                "Зняти та перевірити/промити сітку і соленоїд IVT (фазорегулятора)",
                "Якщо помилка повертається після заміни оливи й клапана — перевірити мітки ГРМ"
            )
        ),
        DtcDefinition(
            code = "P0128",
            titleUk = "Температура охолоджувальної рідини нижче норми термостата",
            technicalTitleEn = "Coolant Thermostat (Coolant Temperature Below Regulating Temperature)",
            category = DtcCategory.POWERTRAIN_ENGINE,
            severity = DtcSeverity.INFO,
            driveability = Driveability.SAFE_TO_DRIVE,
            ecuModuleUk = "ECM (Система охолодження)",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "Двигун прогрівається до робочої температури (~82–90 °C) занадто довго. Зазвичай термостат заклинив у відкритому положенні.",
            symptomsUk = listOf(
                "Слабо гріє пічка взимку або стрілка температури падає на трасі",
                "Збільшена витрата пального через роботу на збагаченій суміші"
            ),
            rogueCausesUk = listOf(
                "Термостат заклинив у відкритому або напіввідкритому положенні",
                "Низький рівень антифризу в системі",
                "Неточні показники датчика температури охолоджувальної рідини (ECT)"
            ),
            recommendedStepsUk = listOf(
                "Перевірити рівень антифризу в розширювальному бачку",
                "Проконтролювати температуру ОЖ у сканері під час руху по трасі (норма 82–95 °C)",
                "Замінити термостат на оригінальний Nissan"
            )
        ),
        DtcDefinition(
            code = "P0455",
            titleUk = "Значний витік парів пального в системі EVAP",
            technicalTitleEn = "Evaporative Emission System Leak Detected (Gross Leak)",
            category = DtcCategory.POWERTRAIN_ENGINE,
            severity = DtcSeverity.INFO,
            driveability = Driveability.SAFE_TO_DRIVE,
            ecuModuleUk = "ECM (Система EVAP)",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "Система уловлювання парів бензину втратила герметичність. У 50% випадків на Nissan Rogue причина банальна — нещільно закручена кришка бензобака!",
            symptomsUk = listOf(
                "Горить Check Engine (на динаміку авто зазвичай не впливає)",
                "Можливий легкий запах бензину біля заднього крила"
            ),
            rogueCausesUk = listOf(
                "Нещільно закручена або пошкоджена гумка кришки паливного бака",
                "Заклинювання вентиляційного клапана адсорбера (EVAP Canister Vent Control Valve) через бруд",
                "Пошкодження трубок адсорбера під днищем авто"
            ),
            recommendedStepsUk = listOf(
                "Відкрутити та щільно закрутити кришку бензобака до характерного клацання",
                "Перевірити вентиляційний клапан біля заднього підрамника (часта проблема після їзди по пилюці)",
                "Перевірити систему EVAP димогенератором на СТО"
            )
        ),
        DtcDefinition(
            code = "P0456",
            titleUk = "Незначний витік у системі EVAP (мікротріщина)",
            technicalTitleEn = "Evaporative Emission System Leak Detected (Very Small Leak)",
            category = DtcCategory.POWERTRAIN_ENGINE,
            severity = DtcSeverity.INFO,
            driveability = Driveability.SAFE_TO_DRIVE,
            ecuModuleUk = "ECM (Система EVAP)",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "Виявлено мікроскопічний витік парів пального (отвір ~0.5 мм) у контурі бензобака або адсорбера.",
            symptomsUk = listOf("Горить Check Engine", "Жодних змін у поведінці автомобіля"),
            rogueCausesUk = listOf(
                "Зношене ущільнювальне кільце кришки паливного бака",
                "Нещільне прилягання клапана продувки або вентиляції адсорбера",
                "Мікротріщина шланга EVAP під капотом"
            ),
            recommendedStepsUk = listOf(
                "Оглянути та за потреби замінити кришку паливного бака",
                "Перевірити клапан EVAP Vent Valve на наявність пилу/корозії"
            )
        ),
        DtcDefinition(
            code = "P0442",
            titleUk = "Малий витік у системі уловлювання парів пального (EVAP)",
            technicalTitleEn = "Evaporative Emission System Leak Detected (Small Leak)",
            category = DtcCategory.POWERTRAIN_ENGINE,
            severity = DtcSeverity.INFO,
            driveability = Driveability.SAFE_TO_DRIVE,
            ecuModuleUk = "ECM (Система EVAP)",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "Система EVAP зафіксувала невелику втрату тиску (~1 мм) під час самодіагностики герметичності бака.",
            symptomsUk = listOf("Індикатор Check Engine"),
            rogueCausesUk = listOf(
                "Ущільнювач кришки бензобака",
                "Клапан вентиляції адсорбера EVAP",
                "Негерметичність заливної горловини"
            ),
            recommendedStepsUk = listOf(
                "Перевірити кришку паливного бака",
                "Провести дим-тест системи EVAP"
            )
        ),
        DtcDefinition(
            code = "P0507",
            titleUk = "Занадто високі оберти холостого ходу",
            technicalTitleEn = "Idle Air Control System RPM Higher Than Expected",
            category = DtcCategory.POWERTRAIN_ENGINE,
            severity = DtcSeverity.WARNING,
            driveability = Driveability.CAUTION_SERVICE,
            ecuModuleUk = "ECM (Дросельний вузол)",
            applicableGenerations = "T31, T32",
            plainExplanationUk = "Оберти двигуна на холостому ході вищі за норму більш ніж на 200 об/хв. Дуже часто з'являється на Nissan Rogue після чищення дросельної заслінки без адаптації!",
            symptomsUk = listOf(
                "Оберти на паркінгу тримаються на рівні 1000–1400 об/хв",
                "Легкий поштовх при вмиканні передачі D або R через підвищені оберти"
            ),
            rogueCausesUk = listOf(
                "Не виконано процедуру навчання подачі повітря на холостому ході (Idle Air Volume Learning)",
                "Підсмоктування повітря за дросельною заслінкою",
                "Заїдання електронного дроселя"
            ),
            recommendedStepsUk = listOf(
                "Виконати процедуру навчання холостого ходу (Idle Air Volume Learning)",
                "Перевірити герметичність впускного колектора та прокладки дроселя"
            )
        ),
        DtcDefinition(
            code = "P0335",
            titleUk = "Несправність ланцюга датчика положення колінвала (CKP)",
            technicalTitleEn = "Crankshaft Position Sensor 'A' Circuit",
            category = DtcCategory.POWERTRAIN_ENGINE,
            severity = DtcSeverity.CRITICAL,
            driveability = Driveability.DO_NOT_DRIVE,
            ecuModuleUk = "ECM",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "Комп'ютер втратив сигнал від датчика обертів колінчастого вала. Без нього двигун не знає моменту впорскування пального та іскри.",
            symptomsUk = listOf(
                "Двигун довго крутить стартером і не запускається, або раптово глохне на ходу",
                "Тахометр падає на нуль під час роботи двигуна"
            ),
            rogueCausesUk = listOf(
                "Вихід з ладу самого датчика CKP (часта проблема QR25DE після 120 тис. км — ставте тільки оригінал Nissan!)",
                "Окислення роз'єму або обрив проводки біля картера",
                "Забруднення магнітного сердечника металевою стружкою"
            ),
            recommendedStepsUk = listOf(
                "Перевірити роз'єм та джгут датчика колінвала",
                "Замінити датчик CKP на оригінальний Nissan (неоригінальні датчики часто дають збої на QR25DE)"
            )
        ),
        DtcDefinition(
            code = "P0340",
            titleUk = "Несправність датчика положення розподільчого вала (CMP)",
            technicalTitleEn = "Camshaft Position Sensor 'A' Circuit (Bank 1)",
            category = DtcCategory.POWERTRAIN_ENGINE,
            severity = DtcSeverity.CRITICAL,
            driveability = Driveability.CAUTION_SERVICE,
            ecuModuleUk = "ECM",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "Відсутній або спотворений сигнал від датчика розподільчого вала. Двигун може переходити в аварійний режим запуску.",
            symptomsUk = listOf(
                "Довгий запуск двигуна (3–5 секунд стартером)",
                "Двигун може раптово заглохнути на світлофорі",
                "Зниження тяги"
            ),
            rogueCausesUk = listOf(
                "Несправність датчика положення розподільчого вала (оригінал рекомендується)",
                "Розтягнення ланцюга ГРМ",
                "Поганий контакт у фішці датчика"
            ),
            recommendedStepsUk = listOf(
                "Оглянути фішку датчика та відсутність оливи на контактах",
                "Замінити датчик CMP на оригінал Nissan; якщо помилка не зникає — перевірити ланцюг ГРМ"
            )
        ),
        DtcDefinition(
            code = "P0138",
            titleUk = "Висока напруга заднього кисневого датчика (Банк 1, Датчик 2)",
            technicalTitleEn = "O2 Sensor Circuit High Voltage (Bank 1 Sensor 2)",
            category = DtcCategory.POWERTRAIN_ENGINE,
            severity = DtcSeverity.INFO,
            driveability = Driveability.SAFE_TO_DRIVE,
            ecuModuleUk = "ECM (Лямбда-зонд 2)",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "Напруга сигналу другого лямбда-зонда (після каталізатора) занадто висока (>1.0 В) протягом тривалого часу.",
            symptomsUk = listOf("Горить Check Engine", "Незначне підвищення витрати пального"),
            rogueCausesUk = listOf(
                "Внутрішнє замикання або старіння заднього датчика O2",
                "Потрапляння вологи в роз'єм під днищем автомобіля",
                "Надмірно багата паливна суміш"
            ),
            recommendedStepsUk = listOf(
                "Оглянути проводку та роз'єм датчика під авто на предмет пошкоджень і вологи",
                "Перевірити сигнал O2S2 сканером та за потреби замінити датчик"
            )
        ),
        DtcDefinition(
            code = "P0130",
            titleUk = "Несправність переднього датчика паливно-повітряної суміші (A/F Sensor 1)",
            technicalTitleEn = "O2 Sensor Circuit (Bank 1 Sensor 1)",
            category = DtcCategory.POWERTRAIN_ENGINE,
            severity = DtcSeverity.WARNING,
            driveability = Driveability.CAUTION_SERVICE,
            ecuModuleUk = "ECM (Широкосмуговий датчик A/F)",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "Збій основного датчика кисню до каталізатора, за яким двигун регулює точну подачу пального.",
            symptomsUk = listOf(
                "Помітне зростання витрати пального",
                "Нерівна робота двигуна після прогріву"
            ),
            rogueCausesUk = listOf(
                "Вихід з ладу широкосмугового датчика A/F (Bank 1 Sensor 1)",
                "Пошкодження проводки або підігрівача датчика",
                "Підсмоктування повітря у випускному колекторі"
            ),
            recommendedStepsUk = listOf(
                "Перевірити цілісність запобіжника підігріву O2 та проводки",
                "Замінити передній датчик A/F на оригінальний (Denso / NTK / Nissan)"
            )
        ),
        DtcDefinition(
            code = "P0562",
            titleUk = "Низька напруга бортової мережі",
            technicalTitleEn = "System Voltage Low",
            category = DtcCategory.POWERTRAIN_ENGINE,
            severity = DtcSeverity.WARNING,
            driveability = Driveability.CAUTION_SERVICE,
            ecuModuleUk = "ECM / Живлення",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "Напруга живлення блоку керування опустилася нижче норми (~10.5–11.0 В). Слабкий акумулятор на Nissan Rogue часто викликає каскад помилок ABS/AWD/CAN!",
            symptomsUk = listOf(
                "Тяжкий запуск двигуна, мерехтіння приладової панелі",
                "Раптове загоряння ламп ABS, AWD, Check Engine разом"
            ),
            rogueCausesUk = listOf(
                "Розряджений або зношений акумулятор (АКБ)",
                "Окислені клеми АКБ або слабкий контакт маси",
                "Несправність генератора або реле-регулятора",
                "Збій інтелектуального датчика струму на мінусовій клемі"
            ),
            recommendedStepsUk = listOf(
                "Перевірити напругу АКБ у спокої (12.4–12.7 В) та при працюючому двигуні (13.8–14.5 В)",
                "Очистити та затягнути клеми акумулятора",
                "Протестувати АКБ під навантаженням і перевірити заряд генератора"
            )
        ),
        DtcDefinition(
            code = "P1574",
            titleUk = "Помилка датчика швидкості системи круїз-контролю (ASCD)",
            technicalTitleEn = "ASCD Vehicle Speed Sensor",
            category = DtcCategory.POWERTRAIN_ENGINE,
            severity = DtcSeverity.INFO,
            driveability = Driveability.SAFE_TO_DRIVE,
            ecuModuleUk = "ECM / Круїз-контроль",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "Система круїз-контролю (ASCD) отримала суперечливі дані швидкості від датчиків ABS або варіатора.",
            symptomsUk = listOf(
                "Круїз-контроль не вмикається або блимає індикатор CRUISE",
                "Часто супроводжується помилкою датчика колеса ABS"
            ),
            rogueCausesUk = listOf(
                "Несправність одного з датчиків швидкості колеса ABS",
                "Різний розмір або сильна різниця тиску в шинах",
                "Помилка вимикача педалі гальма (жабки стоп-сигналу)"
            ),
            recommendedStepsUk = listOf(
                "Перевірити тиск у всіх чотирьох шинах",
                "Перевірити супутні коди ABS (C1101–C1104) та роботу стоп-сигналів"
            ),
            isManufacturerSpecific = true
        ),
        DtcDefinition(
            code = "P2101",
            titleUk = "Збій електроприводу дросельної заслінки (ETC)",
            technicalTitleEn = "Throttle Actuator 'A' Control Motor Circuit Range/Performance",
            category = DtcCategory.POWERTRAIN_ENGINE,
            severity = DtcSeverity.CRITICAL,
            driveability = Driveability.CAUTION_SERVICE,
            ecuModuleUk = "ECM (Електронний дросель)",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "Моторчик дросельної заслінки не може встановити її у потрібне положення. Двигун переходить в аварійний режим і погано реагує на педаль газу.",
            symptomsUk = listOf(
                "Педаль газу майже не реагує, оберти обмежені до ~2000 об/хв",
                "Нестабільні оберти, горить Check Engine + Slip/VDC"
            ),
            rogueCausesUk = listOf(
                "Сильний нагар на стінках дросельної заслінки (механічне підклинювання)",
                "Вихід з ладу реле електронного дроселя в блоці IPDM",
                "Несправність самого вузла дросельної заслінки"
            ),
            recommendedStepsUk = listOf(
                "Перевірити реле дроселя в підкапотному блоці IPDM",
                "Зняти та обережно очистити дросельну заслінку, після чого провести її адаптацію",
                "За повторення коду — замінити дросельний вузол"
            )
        ),
        DtcDefinition(
            code = "P2096",
            titleUk = "Збіднена суміш після каталізатора (Банк 1)",
            technicalTitleEn = "Post Catalyst Fuel Trim System Too Lean (Bank 1)",
            category = DtcCategory.POWERTRAIN_ENGINE,
            severity = DtcSeverity.WARNING,
            driveability = Driveability.SAFE_TO_DRIVE,
            ecuModuleUk = "ECM",
            applicableGenerations = "T32, T33",
            plainExplanationUk = "Другий кисневий датчик фіксує надлишок кисню у вихлопних газах після каталізатора.",
            symptomsUk = listOf("Горить Check Engine", "Можливе легке погіршення відгуку газу"),
            rogueCausesUk = listOf(
                "Невеликий пропуск вихлопних газів (підсос повітря у вихлоп) до 2-го датчика O2",
                "Несправність переднього або заднього датчика O2",
                "Невеликий підсос повітря у впускному тракті"
            ),
            recommendedStepsUk = listOf(
                "Ретельно оглянути вихлопну трубу, фланці та гофру на сліди сажі (підсосу)",
                "Перевірити паливні корекції та датчики O2"
            )
        ),
        DtcDefinition(
            code = "P0118",
            titleUk = "Високий рівень сигналу датчика температури антифризу (ECT)",
            technicalTitleEn = "Engine Coolant Temperature Sensor 1 Circuit High",
            category = DtcCategory.POWERTRAIN_ENGINE,
            severity = DtcSeverity.WARNING,
            driveability = Driveability.CAUTION_SERVICE,
            ecuModuleUk = "ECM",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "Комп'ютер бачить обрив ланцюга датчика температури ОЖ (показує -40 °C), через що вентилятори можуть працювати постійно, а запуск ускладнюється.",
            symptomsUk = listOf(
                "Вентилятори радіатора вмикаються на максимум одразу після запуску",
                "Стрілка температури на нулі, підвищена витрата пального"
            ),
            rogueCausesUk = listOf(
                "Від'єднаний або окислений роз'єм датчика температури ОЖ",
                "Обрив дроту або вихід з ладу самого датчика ECT"
            ),
            recommendedStepsUk = listOf(
                "Перевірити фішку датчика температури на корпусі термостата",
                "Перевірити температуру ОЖ через сканер; замінити датчик ECT"
            )
        ),
        DtcDefinition(
            code = "P0603",
            titleUk = "Помилка енергонезалежної пам'яті ЕБУ (KAM)",
            technicalTitleEn = "Internal Control Module Keep Alive Memory (KAM) Error",
            category = DtcCategory.POWERTRAIN_ENGINE,
            severity = DtcSeverity.INFO,
            driveability = Driveability.SAFE_TO_DRIVE,
            ecuModuleUk = "ECM",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "Блок керування двигуном зафіксував короткочасну втрату постійного живлення пам'яті адаптацій (часто після зняття клеми АКБ або сильного розряду).",
            symptomsUk = listOf("Зазвичай жодних, або скинуті налаштування холостого ходу"),
            rogueCausesUk = listOf(
                "Нещодавнє відключення або повний розряд акумулятора",
                "Поганий контакт клем АКБ або перегорілий запобіжник резервного живлення"
            ),
            recommendedStepsUk = listOf(
                "Перевірити затяжку клем АКБ та заряд акумулятора",
                "Очистити код і перевірити, чи з'явиться він знову"
            )
        ),
        DtcDefinition(
            code = "P1564",
            titleUk = "Помилка кнопок круїз-контролю на кермі (ASCD Steering Switch)",
            technicalTitleEn = "ASCD Steering Switch",
            category = DtcCategory.POWERTRAIN_ENGINE,
            severity = DtcSeverity.INFO,
            driveability = Driveability.SAFE_TO_DRIVE,
            ecuModuleUk = "ECM / Підкермовий шлейф",
            applicableGenerations = "T31, T32",
            plainExplanationUk = "Некоректний опір сигналу кнопок круїз-контролю на кермі — часта ознака зносу підкермового шлейфу (равлика).",
            symptomsUk = listOf(
                "Кнопки круїз-контролю на кермі спрацьовують через раз або не працюють",
                "Іноді супроводжується лампою подушки безпеки (B1049)"
            ),
            rogueCausesUk = listOf(
                "Перелом доріжок підкермового спірального шлейфу (Clock Spring)",
                "Знос контактів блоку кнопок на кермі"
            ),
            recommendedStepsUk = listOf(
                "Перевірити роботу сигналу, мультимедійних кнопок та індикатора Airbag",
                "Замінити підкермовий шлейф (Clock Spring)"
            ),
            isManufacturerSpecific = true
        ),

        // === ABS / AWD / VDC CHASSIS (NISSAN ROGUE) ===
        DtcDefinition(
            code = "C1130",
            titleUk = "Помилка сигналу двигуна у блоці ABS/VDC (Engine Signal 1)",
            technicalTitleEn = "Engine Signal 1 (ABS/VDC Actuator)",
            category = DtcCategory.ABS_AWD_CHASSIS,
            severity = DtcSeverity.WARNING,
            driveability = Driveability.CAUTION_SERVICE,
            ecuModuleUk = "ABS / VDC / AWD",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "Блок стабілізації ABS/VDC отримав повідомлення про несправність від двигуна (ECM) і тимчасово обмежив роботу антипробуксовки або повного приводу AWD. Це майже завжди ВТОРИННИЙ код!",
            symptomsUk = listOf(
                "На панелі одночасно горять Check Engine, VDC/Slip та іноді AWD Error",
                "Система стабілізації тимчасово вимкнена"
            ),
            rogueCausesUk = listOf(
                "Активна помилка в блоці двигуна ECM (наприклад, P0101, P0300, P2101)",
                "Помилка датчика MAF або дросельної заслінки",
                "Короткочасний збій зв'язку CAN між ECM та ABS"
            ),
            recommendedStepsUk = listOf(
                "Спершу усунути ВСІ коди помилок серії Pxxxx у блоці двигуна!",
                "Після ремонту двигуна код C1130 зазвичай зникає автоматично або після скидання"
            ),
            isManufacturerSpecific = true
        ),
        DtcDefinition(
            code = "C1101",
            titleUk = "Несправність правого заднього датчика швидкості колеса (ABS)",
            technicalTitleEn = "Rear Right Wheel Speed Sensor Circuit",
            category = DtcCategory.ABS_AWD_CHASSIS,
            severity = DtcSeverity.WARNING,
            driveability = Driveability.CAUTION_SERVICE,
            ecuModuleUk = "ABS / VDC / AWD",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "Відсутній або нерівний сигнал обертання від заднього правого колеса. Антиблокувальна система (ABS) і повний привід (AWD) вимикаються з міркувань безпеки.",
            symptomsUk = listOf(
                "Горять індикатори ABS, Slip/VDC та AWD на панелі приладів",
                "Гальма працюють у звичайному режимі, але без ABS на слизькій дорозі"
            ),
            rogueCausesUk = listOf(
                "Обрив дроту датчика ABS або окислення роз'єму в арці колеса",
                "Знос ступичного підшипника (люфт або пошкодження магнітної стрічки)",
                "Вихід з ладу самого датчика ABS"
            ),
            recommendedStepsUk = listOf(
                "Оглянути проводку датчика біля заднього правого колеса",
                "Перевірити люфт ступичного підшипника та чистоту магнітного кільця",
                "Замінити датчик швидкості колеса"
            ),
            isManufacturerSpecific = true
        ),
        DtcDefinition(
            code = "C1102",
            titleUk = "Несправність лівого заднього датчика швидкості колеса (ABS)",
            technicalTitleEn = "Rear Left Wheel Speed Sensor Circuit",
            category = DtcCategory.ABS_AWD_CHASSIS,
            severity = DtcSeverity.WARNING,
            driveability = Driveability.CAUTION_SERVICE,
            ecuModuleUk = "ABS / VDC / AWD",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "Блок ABS не отримує коректного сигналу від лівого заднього колеса, через що вимикаються ABS, стабілізація та повний привід AWD.",
            symptomsUk = listOf("Індикатори ABS, VDC та AWD Error", "Вимкнена система антиблокування гальм"),
            rogueCausesUk = listOf(
                "Пошкодження кабелю датчика або роз'єму",
                "Несправність датчика швидкості або магнітного кільця маточини"
            ),
            recommendedStepsUk = listOf(
                "Перевірити кабель датчика ABS біля лівого заднього колеса",
                "Перевірити маточину та замінити несправний датчик"
            ),
            isManufacturerSpecific = true
        ),
        DtcDefinition(
            code = "C1103",
            titleUk = "Несправність правого переднього датчика швидкості колеса (ABS)",
            technicalTitleEn = "Front Right Wheel Speed Sensor Circuit",
            category = DtcCategory.ABS_AWD_CHASSIS,
            severity = DtcSeverity.WARNING,
            driveability = Driveability.CAUTION_SERVICE,
            ecuModuleUk = "ABS / VDC / AWD",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "Втрата або перебої сигналу правого переднього датчика ABS.",
            symptomsUk = listOf("Горять лампи ABS, VDC, AWD", "Може не працювати круїз-контроль"),
            rogueCausesUk = listOf(
                "Перетирання проводу датчика при поворотах керма",
                "Потрапляння бруду або іржі під датчик",
                "Люфт передньої маточини"
            ),
            recommendedStepsUk = listOf(
                "Оглянути проводку в правій передній арці",
                "Перевірити опір датчика та стан переднього підшипника маточини"
            ),
            isManufacturerSpecific = true
        ),
        DtcDefinition(
            code = "C1104",
            titleUk = "Несправність лівого переднього датчика швидкості колеса (ABS)",
            technicalTitleEn = "Front Left Wheel Speed Sensor Circuit",
            category = DtcCategory.ABS_AWD_CHASSIS,
            severity = DtcSeverity.WARNING,
            driveability = Driveability.CAUTION_SERVICE,
            ecuModuleUk = "ABS / VDC / AWD",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "Втрата або викривлення сигналу лівого переднього датчика ABS.",
            symptomsUk = listOf("Горять ABS, VDC та повідомлення Chassis Control / AWD"),
            rogueCausesUk = listOf(
                "Обрив дроту датчика ABS або корозія фішки",
                "Знос підшипника маточини або самого датчика"
            ),
            recommendedStepsUk = listOf(
                "Перевірити кабель і фішку лівого переднього датчика ABS",
                "Перевірити люфт маточини та замінити датчик"
            ),
            isManufacturerSpecific = true
        ),
        DtcDefinition(
            code = "C1143",
            titleUk = "Помилка датчика кута повороту керма (Steering Angle Sensor)",
            technicalTitleEn = "Steering Angle Sensor Circuit",
            category = DtcCategory.ABS_AWD_CHASSIS,
            severity = DtcSeverity.WARNING,
            driveability = Driveability.SAFE_TO_DRIVE,
            ecuModuleUk = "ABS / VDC",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "Система стабілізації VDC не бачить нульової точки або правильного кута повороту рульового колеса.",
            symptomsUk = listOf("Горить індикатор слизької дороги (VDC/Slip)", "Після розвал-сходження кермо стоїть нерівно"),
            rogueCausesUk = listOf(
                "Потрібне калібрування нульового положення після розвал-сходження або зняття керма",
                "Порушення контакту датчика кута повороту за кермом"
            ),
            recommendedStepsUk = listOf(
                "Перевірити розвал-сходження",
                "Виконати калібрування датчика кута повороту керма на діагностичному сканері"
            ),
            isManufacturerSpecific = true
        ),
        DtcDefinition(
            code = "C1201",
            titleUk = "Збій системи керування повним приводом / двигуном (AWD/ABS)",
            technicalTitleEn = "AWD / Engine Control System Malfunction",
            category = DtcCategory.ABS_AWD_CHASSIS,
            severity = DtcSeverity.WARNING,
            driveability = Driveability.CAUTION_SERVICE,
            ecuModuleUk = "AWD / ABS",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "Контролер повного приводу перевів авто в передньопривідний режим через помилку суміжної системи або перегрів муфти.",
            symptomsUk = listOf("Повідомлення «AWD Error» на дисплеї", "Відключений повний привід (авто їде на передньому)"),
            rogueCausesUk = listOf(
                "Перегрів електромагнітної муфти заднього приводу після тривалого буксування",
                "Помилки в ECM або датчиках швидкості коліс",
                "Несправність соленоїда муфти підключення задньої осі"
            ),
            recommendedStepsUk = listOf(
                "Дати муфті охолонути 15–20 хв, якщо авто буксувало в снігу/бруді",
                "Перевірити проводку на задньому редукторі та усунути супутні помилки двигуна"
            ),
            isManufacturerSpecific = true
        ),

        // === BODY, SAFETY & CLIMATE (BCM / SRS / HVAC) ===
        DtcDefinition(
            code = "B1049",
            titleUk = "Обрив ланцюга подушки безпеки водія (Підкермовий шлейф)",
            technicalTitleEn = "Driver Air Bag Module Open",
            category = DtcCategory.BODY_SAFETY,
            severity = DtcSeverity.CRITICAL,
            driveability = Driveability.CAUTION_SERVICE,
            ecuModuleUk = "SRS (Подушки безпеки)",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "Зафіксовано високий опір або обрив у ланцюгу фронтальної подушки безпеки водія. У разі ДТП подушка водія може не спрацювати!",
            symptomsUk = listOf(
                "Постійно горить або блимає червона лампа Airbag на панелі",
                "Часто паралельно перестають працювати сигнал або кнопки на кермі"
            ),
            rogueCausesUk = listOf(
                "Обрив підкермового спірального шлейфу (Clock Spring — класична проблема Nissan Rogue)",
                "Поганий контакт у жовтому роз'ємі подушки безпеки"
            ),
            recommendedStepsUk = listOf(
                "Звернутись на СТО для діагностики та заміни підкермового шлейфу",
                "Увага: перед будь-якими роботами з SRS від'єднайте АКБ та зачекайте щонайменше 10 хвилин"
            ),
            isManufacturerSpecific = true
        ),
        DtcDefinition(
            code = "B2193",
            titleUk = "Помилка зв'язку іммобілайзера NATS між BCM та ECM",
            technicalTitleEn = "Chain of ECM-IMMU (NATS Security)",
            category = DtcCategory.BODY_SAFETY,
            severity = DtcSeverity.CRITICAL,
            driveability = Driveability.DO_NOT_DRIVE,
            ecuModuleUk = "BCM / NATS (Іммобілайзер)",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "Система безпеки Nissan (NATS) не змогла підтвердити автентичність ключа або обмін кодами між блоком кузова та двигуном.",
            symptomsUk = listOf(
                "Стартер крутить, але двигун не заводиться або глохне за 1 секунду",
                "Горить червоний індикатор ключа/іммобілайзера"
            ),
            rogueCausesUk = listOf(
                "Сівша батарейка у смарт-ключі (Intelligent Key)",
                "Перешкоди від нештатної сигналізації чи стороннього брелока",
                "Розряд АКБ, що викликав розсинхронізацію ключів"
            ),
            recommendedStepsUk = listOf(
                "Притулити смарт-ключ логотипом Nissan безпосередньо до кнопки Start/Stop і натиснути її",
                "Замінити батарейку CR2032 у ключі та перевірити заряд АКБ",
                "Перевірити другий ключ або переприв'язати ключі NATS на СТО"
            ),
            isManufacturerSpecific = true
        ),
        DtcDefinition(
            code = "B2604",
            titleUk = "Помилка перемикача положення «P» (Паркінг) — запуск двигуна",
            technicalTitleEn = "PNP / Clutch Switch Circuit",
            category = DtcCategory.BODY_SAFETY,
            severity = DtcSeverity.WARNING,
            driveability = Driveability.CAUTION_SERVICE,
            ecuModuleUk = "BCM / IPDM",
            applicableGenerations = "T32, T33",
            plainExplanationUk = "Блок кузова не бачить підтвердження, що важіль КПП знаходиться в положенні P або N, що може блокувати запуск кнопкою Start/Stop.",
            symptomsUk = listOf(
                "Автомобіль не заводиться в режимі P, але може завестися в N",
                "Повідомлення «Shift to Park» навіть коли важіль у P"
            ),
            rogueCausesUk = listOf(
                "Знос мікроперемикача положення P у механізмі селектора (відома хвороба Rogue T32)",
                "Неправильне регулювання троса селектора КПП"
            ),
            recommendedStepsUk = listOf(
                "Спробувати завестися у положенні N (утримуючи гальмо)",
                "Перевірити та замінити мікроперемикач положення P в селекторі"
            ),
            isManufacturerSpecific = true
        ),

        // === CAN BUS / NETWORK ===
        DtcDefinition(
            code = "U1000",
            titleUk = "Помилка зв'язку шини CAN (CAN Comm Circuit)",
            technicalTitleEn = "CAN Communication Circuit",
            category = DtcCategory.CAN_NETWORK,
            severity = DtcSeverity.CRITICAL,
            driveability = Driveability.CAUTION_SERVICE,
            ecuModuleUk = "Мережа CAN (ECM / TCM / BCM / ABS)",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "Один або кілька електронних блоків Nissan Rogue тимчасово втратили цифровий зв'язок по шині CAN. Дуже часто виникає через слабкий акумулятор або окислення роз'ємів!",
            symptomsUk = listOf(
                "Одночасне загоряння кількох індикаторів на панелі приладів",
                "Стрілки спідометра/тахометра можуть падати на нуль",
                "Нестабільна робота клімату, КПП або запуску"
            ),
            rogueCausesUk = listOf(
                "Просідання напруги АКБ нижче 10.5 В при запуску",
                "Корозія масових клем під капотом або біля лівої передньої стійки",
                "Потрапляння вологи в роз'єм IPDM або блок керування під капотом",
                "Втручання нештатної сигналізації чи GPS-трекера в шину CAN"
            ),
            recommendedStepsUk = listOf(
                "Перевірити стан та заряд акумулятора і зачистити точки маси (Ground)",
                "Перевірити підкапотний блок запобіжників IPDM на наявність вологи",
                "Очистити помилку та перевірити, чи повернеться вона під час тестової поїздки"
            ),
            isManufacturerSpecific = true
        ),
        DtcDefinition(
            code = "U0100",
            titleUk = "Втрата зв'язку з блоком керування двигуном (ECM/PCM)",
            technicalTitleEn = "Lost Communication With ECM/PCM 'A'",
            category = DtcCategory.CAN_NETWORK,
            severity = DtcSeverity.CRITICAL,
            driveability = Driveability.DO_NOT_DRIVE,
            ecuModuleUk = "CAN / ECM",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "Інші модулі автомобіля (варіатор, ABS, панель приладів) не отримують відповіді від головного комп'ютера двигуна.",
            symptomsUk = listOf(
                "Двигун не запускається або глохне",
                "Горить гірлянда помилок на панелі"
            ),
            rogueCausesUk = listOf(
                "Перегорілий запобіжник або реле живлення ECM в блоці IPDM",
                "Сильний розряд АКБ або обрив маси двигуна",
                "Пошкодження шини CAN або роз'єму ECM"
            ),
            recommendedStepsUk = listOf(
                "Перевірити напругу АКБ та запобіжники ECM у блоці IPDM",
                "Оглянути головний роз'єм ECM на наявність зеленого окису"
            )
        ),
        DtcDefinition(
            code = "U0101",
            titleUk = "Втрата зв'язку з блоком керування варіатором (TCM)",
            technicalTitleEn = "Lost Communication With TCM",
            category = DtcCategory.CAN_NETWORK,
            severity = DtcSeverity.CRITICAL,
            driveability = Driveability.DO_NOT_DRIVE,
            ecuModuleUk = "CAN / TCM",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "Блок двигуна та панель приладів не бачать комп'ютер варіатора Xtronic CVT.",
            symptomsUk = listOf(
                "На панелі не відображається вибрана передача (P/R/N/D)",
                "Автомобіль не перемикається або їде в аварійному режимі"
            ),
            rogueCausesUk = listOf(
                "Перегорілий запобіжник живлення TCM",
                "Окислення роз'єму TCM (розташований біля акумулятора / лівого крила)",
                "Несправність проводки CAN"
            ),
            recommendedStepsUk = listOf(
                "Перевірити запобіжник TCM та роз'єм біля майданчика АКБ",
                "Перевірити стан джгута проводів, що йде до варіатора"
            )
        ),
        DtcDefinition(
            code = "U0121",
            titleUk = "Втрата зв'язку з блоком ABS / VDC",
            technicalTitleEn = "Lost Communication With Anti-Lock Brake System Control Module",
            category = DtcCategory.CAN_NETWORK,
            severity = DtcSeverity.WARNING,
            driveability = Driveability.CAUTION_SERVICE,
            ecuModuleUk = "CAN / ABS",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "Електронні системи авто не отримують даних від блоку антиблокувальної системи ABS.",
            symptomsUk = listOf(
                "Горять ABS, Brake, VDC, AWD",
                "Може не показувати спідометр"
            ),
            rogueCausesUk = listOf(
                "Перегорілий силовий запобіжник ABS на плюсовій клемі АКБ або в IPDM",
                "Корозія багатоконтактного роз'єму блоку ABS"
            ),
            recommendedStepsUk = listOf(
                "Перевірити запобіжники ABS",
                "Оглянути роз'єм гідроблоку ABS під капотом на вологу й окис"
            )
        ),

        // === ADDITIONAL COMMON ROGUE T32 / T33 CODES ===
        DtcDefinition(
            code = "P0102",
            titleUk = "Низький рівень сигналу датчика витрати повітря (MAF)",
            technicalTitleEn = "Mass or Volume Air Flow Sensor 'A' Circuit Low",
            category = DtcCategory.POWERTRAIN_ENGINE,
            severity = DtcSeverity.WARNING,
            driveability = Driveability.CAUTION_SERVICE,
            ecuModuleUk = "ECM",
            applicableGenerations = "T31, T32, T33",
            plainExplanationUk = "Напруга сигналу MAF занадто низька — комп'ютер вважає, що повітря майже не надходить або обірваний провід датчика.",
            symptomsUk = listOf("Двигун глохне одразу після запуску", "Чорний дим і дуже слабка тяга"),
            rogueCausesUk = listOf(
                "Не одягнена фішка датчика MAF після заміни повітряного фільтра",
                "Обрив живлення датчика або вихід з ладу MAF"
            ),
            recommendedStepsUk = listOf(
                "Перевірити, чи щільно зафіксований роз'єм MAF біля корпусу повітряного фільтра",
                "Перевірити живлення 12В/5В на фішці та очистити/замінити датчик"
            )
        ),
        DtcDefinition(
            code = "P0014",
            titleUk = "Збій фаз газорозподілу випуску (Exhaust VVT — Банк 1)",
            technicalTitleEn = "Exhaust 'B' Camshaft Position Timing Over-Advanced",
            category = DtcCategory.POWERTRAIN_ENGINE,
            severity = DtcSeverity.WARNING,
            driveability = Driveability.CAUTION_SERVICE,
            ecuModuleUk = "ECM (Система VVT)",
            applicableGenerations = "T32, T33",
            plainExplanationUk = "Випускний розподільчий вал не відповідає заданому куту випередження.",
            symptomsUk = listOf("Нерівний холостий хід", "Зниження динаміки", "Check Engine"),
            rogueCausesUk = listOf(
                "Низький рівень або забруднення моторної оливи",
                "Підклинювання випускного клапана VVT"
            ),
            recommendedStepsUk = listOf(
                "Перевірити рівень оливи та дотримуватись інтервалу заміни 7–8 тис. км",
                "Перевірити та очистити/замінити соленоїд випускного фазорегулятора"
            )
        ),
        DtcDefinition(
            code = "P0448",
            titleUk = "Замикання клапана вентиляції адсорбера (EVAP Vent Control)",
            technicalTitleEn = "Evaporative Emission System Vent Control Circuit Shorted",
            category = DtcCategory.POWERTRAIN_ENGINE,
            severity = DtcSeverity.INFO,
            driveability = Driveability.SAFE_TO_DRIVE,
            ecuModuleUk = "ECM (Система EVAP)",
            applicableGenerations = "T31, T32",
            plainExplanationUk = "Виявлено електричну несправність або заклинювання клапана вентиляції паливного адсорбера.",
            symptomsUk = listOf(
                "Горить Check Engine",
                "Пістолет на АЗС може постійно «відстрілювати» при заправці бензином"
            ),
            rogueCausesUk = listOf(
                "Забитий брудом або заіржавілий клапан EVAP під задньою частиною авто",
                "Пошкодження проводки біля паливного бака"
            ),
            recommendedStepsUk = listOf(
                "Оглянути клапан вентиляції EVAP біля заднього підрамника",
                "Замінити клапан разом з ущільнювальним кільцем"
            )
        ),
        DtcDefinition(
            code = "P055B",
            titleUk = "Помилка датчика тиску/температури моторної оливи (VC-Turbo / PR25DD)",
            technicalTitleEn = "Engine Oil Pressure Sensor/Switch 'B' Circuit Range/Performance",
            category = DtcCategory.POWERTRAIN_ENGINE,
            severity = DtcSeverity.CRITICAL,
            driveability = Driveability.DO_NOT_DRIVE,
            ecuModuleUk = "ECM (Масляна система)",
            applicableGenerations = "T33 (2021–2026)",
            plainExplanationUk = "Невідповідність сигналу датчика тиску оливи двигуна. Потребує термінової перевірки рівня та тиску оливи!",
            symptomsUk = listOf(
                "Попередження про тиск оливи або Check Engine",
                "Можливе обмеження потужності двигуна"
            ),
            rogueCausesUk = listOf(
                "Критично низький рівень моторної оливи",
                "Несправність датчика тиску оливи або соленоїда регульованого маслонасоса",
                "Невідповідна в'язкість оливи (для T33 1.5 VC-Turbo потрібна 0W-20 SP)"
            ),
            recommendedStepsUk = listOf(
                "Негайно заглушити двигун і перевірити рівень оливи на щупі",
                "Перевірити механічним манометром реальний тиск оливи на СТО"
            )
        ),
        DtcDefinition(
            code = "P0299",
            titleUk = "Недостатній тиск наддуву турбіни (1.5L VC-Turbo)",
            technicalTitleEn = "Turbocharger/Supercharger 'A' Underboost Condition",
            category = DtcCategory.POWERTRAIN_ENGINE,
            severity = DtcSeverity.WARNING,
            driveability = Driveability.CAUTION_SERVICE,
            ecuModuleUk = "ECM (Турбонаддув KR15DDT)",
            applicableGenerations = "T33 (2022–2026 1.5L VC-Turbo)",
            plainExplanationUk = "Турбокомпресор створює менший тиск наддуву, ніж вимагає блок керування двигуном.",
            symptomsUk = listOf(
                "Помітна втрата динаміки при обгоні",
                "Свист або шипіння повітря під капотом при розгоні"
            ),
            rogueCausesUk = listOf(
                "Негерметичність патрубків інтеркулера або ослаблений хомут",
                "Підклинювання актуатора вестгейта турбіни",
                "Несправність датчика тиску наддуву (MAP/Boost)"
            ),
            recommendedStepsUk = listOf(
                "Оглянути всі патрубки від турбіни до інтеркулера та впуску на тріщини й сліди оливи",
                "Перевірити роботу актуатора турбіни сканером"
            )
        ),
        DtcDefinition(
            code = "P0705",
            titleUk = "Несправність датчика положення селектора (PNP Switch)",
            technicalTitleEn = "Transmission Range Sensor 'A' Circuit (PRNDL Input)",
            category = DtcCategory.CVT_TRANSMISSION,
            severity = DtcSeverity.WARNING,
            driveability = Driveability.CAUTION_SERVICE,
            ecuModuleUk = "TCM (Селектор КПП)",
            applicableGenerations = "T31, T32",
            plainExplanationUk = "Датчик на корпусі варіатора неправильно визначає вибраний режим (P, R, N, D).",
            symptomsUk = listOf(
                "Авто не заводиться у P, але може завестися у N",
                "Не вмикається камера заднього виду при R або невірно показує передачу на панелі"
            ),
            rogueCausesUk = listOf(
                "Збите регулювання троса селектора або закисання датчика PNP на коробці",
                "Окислення роз'єму інгібітора (Inhibitor Switch)"
            ),
            recommendedStepsUk = listOf(
                "Перевірити регулювання троса та роз'єм датчика положення селектора на корпусі CVT",
                "За потреби очистити або замінити датчик PNP"
            )
        )
    )

    private val lookupMap: Map<String, DtcDefinition> =
        allDefinitions.associateBy { it.code.uppercase() }

    fun findByCode(code: String): DtcDefinition? =
        lookupMap[Elm327Protocol.normalizeDtcCode(code)]

    /**
     * Decodes any code: returns the rich Nissan Rogue curated entry if available,
     * otherwise generates a precise SAE J2012 structural breakdown in Ukrainian.
     */
    fun decode(rawCode: String, status: DtcStatus = DtcStatus.STORED): DecodedDtc {
        val code = Elm327Protocol.normalizeDtcCode(rawCode)
        val known = lookupMap[code]
        if (known != null) {
            return DecodedDtc(definition = known, status = status)
        }
        return DecodedDtc(definition = buildGenericDefinition(code), status = status)
    }

    fun search(query: String, categoryFilter: DtcCategory? = null): List<DtcDefinition> {
        val q = query.trim().lowercase()
        return allDefinitions.filter { def ->
            val matchesCat = categoryFilter == null || def.category == categoryFilter
            val matchesQuery = q.isEmpty() ||
                def.code.lowercase().contains(q) ||
                def.titleUk.lowercase().contains(q) ||
                def.technicalTitleEn.lowercase().contains(q) ||
                def.plainExplanationUk.lowercase().contains(q) ||
                def.ecuModuleUk.lowercase().contains(q)
            matchesCat && matchesQuery
        }
    }

    private fun buildGenericDefinition(code: String): DtcDefinition {
        val prefix = code.firstOrNull() ?: 'P'
        val second = code.getOrNull(1) ?: '0'
        val third = code.getOrNull(2) ?: '0'

        val isManufacturer = second == '1' || second == '3'
        val originLabel = if (isManufacturer) {
            "Заводський код виробника Nissan"
        } else {
            "Стандартний загальний код OBD-II (SAE/ISO)"
        }

        val (category, ecuLabel, systemDesc) = when (prefix) {
            'P' -> {
                val isCvt = third == '7' || third == '8'
                val sub = when (third) {
                    '0' -> "Загальна система подачі пального, повітря та екології"
                    '1', '2' -> "Дозування пального, впуск повітря або форсунки"
                    '3' -> "Система запалювання або пропуски згоряння"
                    '4' -> "Допоміжний контроль викидів (EVAP / EGR / каталізатор)"
                    '5' -> "Контроль швидкості, холостого ходу та допоміжних входів"
                    '6' -> "Комп'ютер ЕБУ та вихідні кола керування"
                    '7', '8' -> "Трансмісія / варіатор Xtronic CVT"
                    else -> "Силова установка (Powertrain)"
                }
                Triple(
                    if (isCvt) DtcCategory.CVT_TRANSMISSION else DtcCategory.POWERTRAIN_ENGINE,
                    if (isCvt) "TCM (Трансмісія)" else "ECM (Двигун)",
                    sub
                )
            }
            'C' -> Triple(
                DtcCategory.ABS_AWD_CHASSIS,
                "ABS / VDC / AWD / EPS",
                "Шасі: гальмівна система ABS, стабілізація VDC, повний привід або електропідсилювач"
            )
            'B' -> Triple(
                DtcCategory.BODY_SAFETY,
                "BCM / SRS / HVAC",
                "Кузовна електроніка: подушки безпеки, клімат-контроль, освітлення або безключовий доступ"
            )
            'U' -> Triple(
                DtcCategory.CAN_NETWORK,
                "Шина CAN / Мережа модулів",
                "Обмін цифровими даними між електронними блоками керування (CAN / LIN)"
            )
            else -> Triple(
                DtcCategory.POWERTRAIN_ENGINE,
                "ЕБУ",
                "Загальна електронна система автомобіля"
            )
        }

        val severity = when {
            prefix == 'U' || (prefix == 'P' && (third == '3' || third == '7' || third == '8')) -> DtcSeverity.WARNING
            else -> DtcSeverity.INFO
        }

        return DtcDefinition(
            code = code,
            titleUk = "$systemDesc ($code)",
            technicalTitleEn = "SAE J2012 $originLabel — $code",
            category = category,
            severity = severity,
            driveability = Driveability.CAUTION_SERVICE,
            ecuModuleUk = ecuLabel,
            applicableGenerations = "Nissan Rogue T31 / T32 / T33",
            plainExplanationUk = "$originLabel. Код $code належить до підсистеми: «$systemDesc». Детальне заводське розшифрування цього рідкісного коду залежить від конкретної ревізії ЕБУ та сервісної документації Nissan ESM.",
            symptomsUk = listOf(
                "Індикатор Check Engine або попередження відповідної системи на панелі приладів",
                "Можливі зміни у роботі підсистеми: $systemDesc"
            ),
            rogueCausesUk = listOf(
                "Поганий контакт, окислення роз'єму або обрив проводки відповідного датчика",
                "Несправність датчика чи виконавчого механізму підсистеми",
                "Просідання напруги АКБ (перевірте заряд перед заміною деталей)"
            ),
            recommendedStepsUk = listOf(
                "Збережіть PDF-звіт із кодом $code та супутніми параметрами ЕБУ",
                "Перевірте заряд акумулятора та запобіжники відповідного кола",
                "Перевірте стан роз'ємів та проведіть цільову діагностику на СТО з Nissan Consult"
            ),
            isManufacturerSpecific = isManufacturer
        )
    }
}
