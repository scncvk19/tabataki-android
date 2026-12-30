package com.example.tabataki

// Finds a sketch for self-made exercise names in all app languages.
// Alternatives are separated by "|". Every alternative matches from the beginning of a word:
//   "word " needs the complete word, "~word" also matches inside a compound, "^word" only at the start of the name,
//   "a & b" needs both parts. A name with a word from "without" is a different movement and gets no sketch here.
internal class MovementRule(words: String, val movement: String, without: String = "") {
    val alternatives = words.split("|").map { it.split(" & ") }
    private val exceptions = without.split("|").filter { it.isNotEmpty() }

    fun matches(text: String) = alternatives.any { parts -> parts.all { text.has(it) } } && exceptions.none { text.has(it) }
}

private fun String.has(word: String) = when (word[0]) {
    '~' -> contains(word.drop(1))
    '^' -> startsWith(" " + word.drop(1))
    else -> contains(" $word")
}

private const val STRETCH = "dehn|~dehnen|~dehnung|~stretch|lösen|mobil|locker lassen|estira|étire|allunga|esnet|растяж"
private val stretching = MovementRule(STRETCH, "")

// Lower-case text with single spaces and one space at each end.
internal fun words(name: String) =
    " " + name.lowercase().replace("\u0307", "").replace(Regex("[^\\p{L}\\p{N}]+"), " ").trim() + " "

internal fun movementByWords(name: String): String? {
    val text = words(name)
    val punches = punches(text)
    if (PUNCH_JAB in punches || PUNCH_CROSS in punches) return combinations[punches]
    // A variation such as "Breite Liegestütze langsam" is more precise than a single word.
    // "Wall Push-ups" and similar variations without an own sketch must not show the plain exercise.
    ExerciseTexts.phrases().firstOrNull { (phrase, _) -> phrase in text && !variation.matches(text.replace(phrase, "  ")) }
        ?.let { return it.second }
    // "Stretch triceps" must not show a strength exercise for the same muscle.
    val rules = if (stretching.matches(text)) mobilityRules else mobilityRules + trainingRules
    return rules.firstOrNull { it.matches(text) }?.movement?.takeIf { it in oneSided || !oneSide.matches(text) }
}

private const val ONE_SIDE = "einbeinig|einarmig|single|one arm|one leg|one handed|unilateral|una pierna|un brazo|une jambe|un bras|una gamba|un braccio|" +
    "tek bacak|tek kol|на одной|одной рук"
private val oneSide = MovementRule(ONE_SIDE, "")
private val oneSided = setOf("Pistol Squats", "Bulgarian Split Squats", "Dumbbell Rows")
private val variation = MovementRule("$ONE_SIDE|wand|wall|jump|sprung|seitlich|side|lateral|reverse|rückwärts|umgekehrt|jack|jacks|tap|taps|" +
    "sumo|split|incline|decline|schräg|hang|hängend|hanging|kabel|cable|romanian|rumän|handstand|pike|klatsch|clapping", "")

private const val PUNCH_JAB = "jab"
private const val PUNCH_CROSS = "cross"

// Punches in the order of the name. Other actions are kept as "other", so that a sketch never shortens a combination.
private fun punches(text: String): List<String> {
    val words = text.trim().split(" ")
    return words.flatMapIndexed { i, word ->
        when {
            word == "doppeljab" -> listOf(PUNCH_JAB, PUNCH_JAB)
            word == "jab" || word == "jabs" || word == "джеб" ->
                if (words.getOrNull(i - 1) in doubles) listOf(PUNCH_JAB, PUNCH_JAB) else listOf(PUNCH_JAB)
            word == "cross" || word == "кросс" -> listOf(PUNCH_CROSS)
            hookWords.any(word::startsWith) -> listOf("hook")
            word in rollWords -> listOf("roll")
            otherActions.any { it in word } -> listOf("other")
            else -> emptyList()
        }
    }
}

private val doubles = setOf("double", "doppel", "doppelter", "doble", "doppio", "çift", "двойной")
private val hookWords = listOf("haken", "hook", "gancho", "crochet", "gancio", "kroşe", "хук")
private val rollWords = setOf("roll", "rolle", "rollen", "abrollen", "ролл")
private val otherActions = listOf("haken", "uppercut", "aufwärts", "aparkat", "апперкот", "montante", "kick", "tritt", "knie", "knee", "ellbogen", "elbow",
    "slip", "duck", "weave", "ausweich", "meid", "pendel", "abtauch", "esquiv", "schivat", "уклон", "ныр",
    "trainer", "training", "body", "fit", "country", "over", "crunch", "legged")

private val combinations = mapOf(
    listOf("jab") to "jab",
    listOf("jab", "jab") to "double jab",
    listOf("cross") to "cross",
    listOf("jab", "cross") to "jab-cross",
    listOf("jab", "jab", "cross") to "double jab-cross",
    listOf("jab", "cross", "jab") to "jab-cross-jab",
    listOf("cross", "hook") to "cross-hook",
    listOf("hook", "cross") to "hook-cross",
    listOf("roll", "hook", "cross") to "roll-hook-cross"
)
internal val punchMovements get() = combinations.values

internal val mobilityRules = listOf(
    MovementRule("schultern kreis|schulter kreis|schulterkreis|shoulder circle|shoulder roll|círculos de hombro|cercles d épaule|cerchi con le spalle|" +
        "omuz çevir|круги плечами|вращения плечами", "shoulder circles"),
    MovementRule("kopf & dreh|kopfdreh|head turn|giros de cabeza|rotations de la tête|rotazioni della testa|baş çevir|повороты головы", "head turns"),
    MovementRule("seitneig|seitbeug|side bend|inclinación lateral|flexion latérale|flessione laterale|yana eğil|наклоны в сторону", "Side Bends"),
    MovementRule("seitlich verlager|gewicht verlager|gewicht seitlich verlager|gewichtsverlager|weight shift|cambio de peso|transfert de poids|" +
        "spostamento del peso|ağırlık aktar|перенос веса", "weight shift"),
    MovementRule("hüftbeuger|hip flexor|flexores de cadera|flexor de cadera|fléchisseurs de la hanche|flessori dell anca|kalça fleksör|сгибател",
        "Lunge Stretch"),
    MovementRule("knie zur wand|knee to wall|rodilla a la pared|genou au mur|ginocchio al muro|diz duvara|колено к стене", "knee to wall"),
    MovementRule("sprunggelenk|ankle mobil|movilidad de tobillo|mobilité de la cheville|голеностоп", "Ankle Dorsiflexion"),
    MovementRule("arme an der wand|wall slide|brazos en la pared|bras au mur|braccia al muro|duvarda kol|руки по стене",
        "Scapular Wall Slides"),
    MovementRule("brustkorb dreh|brustkorbdreh|oberkörperdreh|oberkörper dreh|rumpfdreh|rumpf dreh|torso twist|giros de torso|" +
        "rotations du buste|torsioni del busto|gövde dön|повороты корпуса", "Torso Twists"),
    MovementRule("hüfte kreisen|hüften kreisen|hüftkreis|hip circle|círculos de cadera|cercles de hanche|cerchi con l anca|" +
        "kalça daire|круги бедр|вращения таза", "standing hip circles", without = "vierfüß|quadruped|on all fours"),
    MovementRule("armkreis|arme kreisen|arm circle|círculos de brazo|cercles de bras|cerchi con le braccia|kol çevir|круги руками",
        "Arm Circles"),
    MovementRule("beinschwing|beine schwingen|beinpendel|leg swing|balanceo de pierna|balancements de jambe|slanci|bacak salla|махи ног",
        "Leg Swings"),
    MovementRule("katze kuh|cat cow|gato vaca|chat vache|gatto mucca|kedi inek|кошка", "Cat-Cow"),
    MovementRule("kindhaltung|kindeshaltung|kindsposition|child s pose|postura del niño|posture de l enfant|del bambino|çocuk duruş|поза ребёнка|поза ребенка",
        "Child's Pose"),
    MovementRule("herabschauend|downward dog|perro boca abajo|chien tête en bas|cane a testa in giù|aşağı bakan|собака мордой вниз", "Downward Dog"),
    MovementRule("nackendehn|nacken dehn|neck stretch|estiramiento de cuello|étirement de la nuque|allungamento del collo|boyun esnet|растяжка шеи",
        "Seated Neck Stretches"),
    MovementRule("wadendehn|waden dehn|waden mobil|wadenmobil|calf mobil|calf stretch|estiramiento de gemelos|étirement des mollets|baldır esnet|растяжка икр", "Calf Stretch"),
    MovementRule("brustdehn|brust dehn|chest stretch|estiramiento de pecho|étirement des pectoraux|göğüs esnet|растяжка груди", "Chest Stretch"),
    MovementRule("schulterdehn|schulter dehn|schultern dehn|shoulder stretch|estiramiento de hombro|étirement de l épaule|omuz esnet|растяжка плеч",
        "Shoulder Stretch"),
    MovementRule("trizepsdehn|trizeps dehn|triceps stretch|estiramiento de tríceps|étirement des triceps|triceps esnet|растяжка трицепс",
        "Triceps Stretch"),
    MovementRule("quadrizepsdehn|quadrizeps dehn|quad stretch|estiramiento de cuádriceps|étirement des quadriceps|растяжка квадрицепс", "Quad Stretch"),
    MovementRule("beinrückseite|hamstring stretch|estiramiento de isquio|étirement des ischio|arka bacak esnet", "Hamstring Stretch")
)

internal val trainingRules = listOf(
    // Push-up variants
    MovementRule("diamant liegest|diamond push|flexiones diamante|pompes diamant|elmas şınav|алмазн", "Diamond Push-ups"),
    MovementRule("pike push|pike liegest|flexiones en pica|pompes piqu|piegamenti pike|pike şınav", "Pike Push-ups"),
    MovementRule("handstand & ~liegest|handstand push|flexiones en pino|amuda şınav|отжимания в стойке", "Handstand Push-ups"),
    MovementRule("klatsch & ~liegest|clapping push|flexiones con palmada|pompes claqu|alkışlı şınav|отжимания с хлопком", "Clapping Push-ups"),
    MovementRule("schreibtisch & ~liegest|erhöhte liegest|schräge liegest|liegestütz erhöht|desk push|incline push|flexiones en el escritorio|pompes au bureau|masada şınav|отжимания от стола",
        "Desk Push-ups"),
    MovementRule("renegade|renegado|renégat", "Renegade Rows"),
    MovementRule("burpee|burpi|бёрпи|берпи", "Burpees"),
    MovementRule("~liegest|push up|pushup|press up|flexiones|lagartija|pompes|piegamenti|şınav|sinav|отжиман", "Push-ups",
        without = "pike|handstand|klatsch|einarmig|one arm|wand|wall|брусья|брусьях"),

    // Core
    MovementRule("seitstütz|seitlicher unterarmstütz|seitlicher stütz|side plank|plancha lateral|planche latérale|gainage latéral|plank laterale|yan plank|боковая планка",
        "side plank"),
    MovementRule("mountain climb|bergsteiger|escaladores|scalatore|dağ tırman|скалолаз", "Mountain Climbers"),
    MovementRule("unterarmst|plank |plancha|gainage |planche sur|planche avant|önkol plan|планка", "Plank",
        without = "jack|jacks|tap|taps|schulter|reverse|rückwärts"),
    MovementRule("dead bug|käfer|bicho muerto|insecte mort|ölü böcek|мёртвый жук|мертвый жук", "Dead Bugs"),
    MovementRule("vierfüßler diagonal|vierfüssler diagonal|diagonaler vierfüß|bird dog|perro de caza|kuş köpek|птица собака", "Bird-Dog"),
    MovementRule("russian twist|giro ruso|giros rusos|rotation russe|rotations russes|torsioni russe|rus dönüş|русские скруч", "Russian Twists"),
    MovementRule("fahrrad crunch|bicycle crunch|abdominales de bicicleta|crunch vélo|crunch bici|bisiklet mekiği", "Bicycle Crunches"),
    MovementRule("hollow", "Hollow Body Hold"),
    MovementRule("beinheben & hang|beinheben & hängend|hanging leg|asılı bacak", "Hanging Leg Raises"),
    MovementRule("flutter|scherenschl|sforbiciat|makas tekme|ножниц", "Flutter Kicks"),
    MovementRule("sit up|situp", "Roll-Up"),
    MovementRule("crunch|mekik|скручиван", "Crunches", without = "seit|side|reverse|umgekehrt|kabel|cable"),
    MovementRule("ab wheel|bauchroller|rueda abdominal|roue abdominale|karın teker|ролик", "Ab-Wheel Rollout"),
    MovementRule("bärengang|bear crawl|paso del oso|marche de l ours|camminata dell orso|ayı yürü|медвеж", "Bear Crawl"),
    MovementRule("krebsgang|crab walk|paso del cangrejo|marche du crabe|camminata del granchio|yengeç|ходьба краба", "Crab Walk"),

    // Legs and hips
    MovementRule("sprungkniebeug|kniebeugenspr|kniebeugespr|~kniebeug & sprung|jump squat|squat jump|sentadilla con salto|squat sauté|squats sautés|squat con salto|sıçramalı squat|выпрыгиван",
        "Jump Squats"),
    MovementRule("wandsitz|wall sit|sentadilla en la pared|chaise contre|sedia al muro|duvar oturuş|стульчик", "Wall Sit"),
    MovementRule("bulgar|bulgarian|болгарск", "Bulgarian Split Squats"),
    MovementRule("pistol|einbeinige kniebeug|пистолет", "Pistol Squats"),
    MovementRule("goblet|gobelet|кубков", "Goblet Squat"),
    MovementRule("langhantel & ~kniebeug|barbell squat|sentadilla con barra|squat à la barre|squat con bilanciere|barla squat|приседания со штангой",
        "Barbell Squat"),
    MovementRule("frontkniebeug", "Front Squat"),
    MovementRule("~kniebeug|squat|sentadilla|çömelme|приседан", "Squats",
        without = "split|einbeinig|single|seitlich|side|sumo|wand|wall|langhantel|barra|barre|bilanciere|unilateral"),
    MovementRule("hüftknick|hüftbeuge |hip hinge|bisagra de cadera|charnière de hanche|kalça menteşe|наклон в тазобедр", "hip hinge"),
    MovementRule("sumo kreuzheben|sumo deadlift", "Sumo Deadlift"),
    MovementRule("~kreuzheben|deadlift|peso muerto|soulevé de terre|stacco da terra|становая тяга", "Deadlift",
        without = "einbeinig|single|unilateral|rumän|romanian|rumano|roumain"),
    MovementRule("good morning", "Good Mornings"),
    MovementRule("ausfallschritt rück|ausfallschritt zurück|ausfallschritte rück|ausfallschritte zurück|reverse lunge|zancada atrás|zancada hacia atrás|zancadas hacia atrás|" +
        "fente arrière|fentes arrière|affondi indietro|affondo indietro|geriye hamle|обратные выпад|выпад назад", "Reverse Lunges"),
    MovementRule("seitlicher ausfall|seitliche ausfall|ausfallschritt seit|ausfallschritt zur seite|side lunge|lateral lunge|zancada lateral|zancadas laterales|" +
        "fente latérale|fentes latérales|affondi laterali|affondo laterale|yana hamle|боковой выпад|боковые выпад", "Side Lunges"),
    MovementRule("ausfallschritt|lunge|lunges|zancada|fente|affondi|affondo|öne hamle|выпад", "Lunges", without = "sprung|jump|salto|saut"),
    MovementRule("hip thrust|empuje de cadera", "Hip Thrusts"),
    MovementRule("becken heben|beckenheben|hüftheben|hüfte heben|glute bridge|schulterbrücke|puente de glúteos|pont fessier|ponte per i glutei|kalça köprü|ягодичный мост",
        "Glute Bridge", without = "einbeinig|single|unilateral"),
    MovementRule("wadenheben|calf raise|elevación de talones|extension des mollets|extensions des mollets|sollevamenti sui polpacci|baldır kaldır|подъём на носки|подъёмы на носки",
        "Calf Raises"),
    MovementRule("knieheben|kniehebelauf|high knee|rodillas altas|rodillas arriba|montée de genou|montées de genou|ginocchia alte|diz çek|diz kaldır|подъём колен|подниманием колен",
        "High Knees", without = "hang|hängend|hanging|colg"),
    MovementRule("anfersen|butt kick|talones al gl|talons fesses|calci ai glutei|topuk kalça|захлёст", "Butt Kicks"),
    MovementRule("clamshell|muschel|almeja|coquillage|conchiglia|istiridye|ракушк", "Clamshells"),
    MovementRule("seitstep|seitliche schritte|schritte seit|schritte zur seite|seitschritt|sidestep|side step|side shuffle|pasos laterales|pas latéraux|pas chassés|passi laterali|yana adım|шаги в сторону|приставные шаги",
        "side steps", without = "band|banda|elástic|élastique|elastico|bant|bantla|лентой"),

    // Pulling and weights
    MovementRule("klimmz|pull up|pullup|chin up|dominada|traction|tractions|trazioni|barfiks|подтягивания|подтягивание", "Pull-ups", without = "einarmig|one arm"),
    MovementRule("rudergerät|rudermaschine|rowing machine|máquina de remo|rameur|vogatore|kürek makine|гребн", "Rowing Machine"),
    MovementRule("rudern|~hantelrudern|dumbbell row|bent over row|remo con mancuerna|rowing haltère|rematore|тяга гантел", "Dumbbell Rows",
        without = "aufrecht|upright|kabel|cable|boot|umgekehrt|inverted"),
    MovementRule("schrägbank|incline bench", "Incline Bench Press"),
    MovementRule("bankdrück|bench press|press de banca|développé couché|panca piana|жим лёжа|жим лежа", "Bench Press"),
    MovementRule("schulterdrück|überkopfdrück|overhead press|shoulder press|press militar|développé militaire|lento avanti|omuz press|жим стоя", "Overhead Press"),
    MovementRule("seitheben|lateral raise|elevaciones laterales|élévations latérales|alzate laterali|yana açış|махи гантелями в стороны", "lateral raise"),
    MovementRule("hammercurl|hammer curl|bizepscurl|bizeps curl|bicep curl|biceps curl|curl de bíceps|curl bicipiti|curl biceps|подъём на бицепс", "Bicep Curls"),
    MovementRule("trizepsstreck|trizeps streck|tricep extension|triceps extension|extensión de tríceps|extension triceps|estensioni tricipiti|разгибания на трицепс",
        "Tricep Extensions"),
    MovementRule("kettlebell swing|kettlebell schwing|swing con kettlebell|махи гир", "Kettlebell Swings"),
    MovementRule("dips |dip |fondos|отжимания на брусьях", "Dips"),
    MovementRule("farmer|koffertragen|paseo del granjero|marche du fermier|camminata del contadino|çiftçi", "Farmer's Walk"),

    // Boxing and kicks. Punches are handled in punches().
    MovementRule("schattenbox|shadow box|boxeo de sombra|boxe à vide|boxe a vuoto|gölge boks|бой с тенью", "Shadow Boxing (Cardio)"),
    MovementRule("boxsack|sandsack|heavy bag|golpes al saco|frappe au sac|colpi al sacco|kum torba", "Heavy Bag Combos"),
    MovementRule("roundhouse|patada circular|patadas circulares|coup de pied circulaire|calci circolari|dairesel tekme|круговые удары ног", "Roundhouse Kicks"),

    // Running and jumping
    MovementRule("seilspring|seilhüpf|springseil|jump rope|rope skipping|saltar a la comba|corde à sauter|salto con la corda|ip atlama|скакалк", "Jump Rope"),
    MovementRule("hampelm|jumping jack|saltos de tijera|звёздочк", "Jumping Jacks"),
    MovementRule("sprint|esprint|scatti|спринт", "Sprints"),
    MovementRule("laufband|treadmill|cinta de correr|tapis roulant|tapis de course|koşu band|беговая дорожка", "Treadmill Running"),
    MovementRule("jogg|^laufen|locker laufen|dauerlauf|^run |^running|^trotar|^trote|^correr|^carrera|^course|^footing|^corsa|^koşu|^бег ", "jogging"),
    MovementRule("marschier|march |marching|ausgehen |^gehen|locker gehen|zügig gehen|spazier|^walk|^caminar|^marche |^camminata |^yürüyüş|^ходьба ", "walking"),
    MovementRule("crosstrainer|elliptical|elíptica|elliptique|ellittica|eliptik|эллипс", "Elliptical"),
    MovementRule("^fahrrad|radfahren|spin bike|cycling|bicicleta|^vélo|cyclette|^bisiklet|велотренаж", "Spin Bike"),
    MovementRule("treppensteig|stair climb|subir escaleras|montée d escalier|merdiven çık", "Stair Climber")
)

