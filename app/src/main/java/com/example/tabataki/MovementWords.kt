package com.example.tabataki

// Typical words of self-made exercises in all app languages, most specific entries first.
// A word matches anywhere in the name. A leading space ties it to the beginning of a word.
internal val movementWords: List<Pair<List<String>, String>> = listOf(
    // Push-up variants
    "diamant liegest|diamond push|flexiones diamante|pompes diamant|diamante|elmas şınav|алмазн" to "Diamond Push-ups",
    "pike push|pike liegest|flexiones en pica|pompes piqu|piegamenti pike|pike şınav" to "Pike Push-ups",
    "handstand|flexiones en pino|équilibre sur les mains|amuda|стойке на руках" to "Handstand Push-ups",
    "klatsch liegest|clapping push|flexiones con palmada|pompes claqu|alkışlı şınav|отжимания с хлопком" to "Clapping Push-ups",
    "schreibtisch|desk push|escritorio|au bureau|scrivania|masada|от стола|wandliegest|wall push|schräge liegest|incline push" to "Desk Push-ups",
    "renegade|renegado|renégat" to "Renegade Rows",
    "burpee|burpi|бёрпи|берпи" to "Burpees",
    "liegest|push up|pushup|press up|flexiones|lagartija|pompes|piegament|flessioni sulle braccia|şınav|sinav|отжиман" to "Push-ups",

    // Core
    "seitst|seitlicher unterarm|side plank|plancha lateral|planche latérale|gainage latéral|plank laterale|yan plank|боковая планка" to "side plank",
    "mountain climb|bergsteiger|escalador|scalatore|dağ tırman|скалолаз" to "Mountain Climbers",
    "unterarmst| plank|plancha|gainage|planche| önkol|планк" to "Plank",
    "dead bug|käfer|bicho muerto|insecte mort|ölü böcek|мёртвый жук|мертвый жук" to "Dead Bugs",
    "vierfüßler|vierfüssler|bird dog|perro de caza|quatre pattes|quadrupedia|kuş köpek|птица собака" to "Bird-Dog",
    "russian twist|giro ruso|giros rusos|rotation russe|rotations russes|torsioni russe|rus dönüş|русск" to "Russian Twists",
    "fahrrad crunch|radfahrer|bicycle crunch|abdominales de bicicleta|crunch bici|bisiklet mekiği" to "Bicycle Crunches",
    "hollow" to "Hollow Body Hold",
    "beinheben im hang|hängendes bein|hanging leg|elevación de piernas colg|asılı bacak" to "Hanging Leg Raises",
    "flutter|scherenschl|beinheben|leg raise|tijera|battements|sforbiciat|makas|ножниц" to "Flutter Kicks",
    "sit up|situp|aufroll|roll up" to "Roll-Up",
    "crunch|bauchpresse|abdominal|addominal|mekik|скручиван" to "Crunches",
    "ab wheel|bauchroller|rueda abdominal|roue abdominale|karın teker|ролик" to "Ab-Wheel Rollout",
    "bärengang|bear crawl|paso del oso|marche de l ours|orso|ayı yürü|медвеж" to "Bear Crawl",
    "krebsgang|crab walk|cangrejo|crabe|granchio|yengeç|ходьба краба" to "Crab Walk",

    // Legs and hips
    "sprungkniebeug|kniebeugensprung|jump squat|squat jump|sentadilla con salto|squat sauté|squats sautés|squat con salto|sıçramalı squat|выпрыгиван" to "Jump Squats",
    "wandsitz|wall sit|sentadilla en la pared|chaise contre|sedia al muro|duvar oturuş|стульчик" to "Wall Sit",
    "bulgar|болгарск" to "Bulgarian Split Squats",
    "pistol|einbeinige kniebeuge|пистолет" to "Pistol Squats",
    "goblet|gobelet|кубков" to "Goblet Squat",
    "langhantel kniebeug|barbell squat|sentadilla con barra|squat à la barre|squat con bilanciere|barla squat|приседания со штангой" to "Barbell Squat",
    "kniebeug|squat|sentadilla|accroupi|çömelme|присед" to "Squats",
    "hüftknick|hüftbeuge|hip hinge|bisagra de cadera|charnière|cerniera|kalça menteşe|наклон в тазобедр" to "hip hinge",
    "sumo kreuzheben|sumo deadlift" to "Sumo Deadlift",
    "kreuzheben|deadlift|peso muerto|soulevé de terre|stacco|становая" to "Deadlift",
    "good morning" to "Good Mornings",
    "ausfallschritt rück|ausfallschritt zurück|ausfallschritte rück|ausfallschritte zurück|reverse lunge|zancada atrás|zancadas hacia atrás|fente arrière|fentes arrière|affondi indietro|affondo indietro|geriye hamle|обратные выпад|выпад назад" to "Reverse Lunges",
    "seitlicher ausfall|seitliche ausfall|side lunge|lateral lunge|zancada lateral|zancadas laterales|fente latérale|fentes latérales|affondi laterali|yana hamle|боковые выпад" to "Side Lunges",
    "ausfallschritt|lunge|zancada|fente|affondi|affondo| hamle|выпад" to "Lunges",
    "hip thrust|empuje de cadera" to "Hip Thrusts",
    "becken heben|beckenheben|hüftheben|glute bridge|brücke|puente|pont fessier|ponte|kalça köprü|мостик| мост" to "Glute Bridge",
    "wadenheben|calf raise|elevación de talones|extension des mollets|polpacci|baldır kaldır|на носки" to "Calf Raises",
    "knieheben|kniehebe|high knee|rodillas altas|rodillas arriba|montée de genou|montées de genou|ginocchia alte|diz çek|diz kaldır|подъём колен|подниманием колен" to "High Knees",
    "anfersen|butt kick|talones al gl|talons fesses|calci ai glutei|topuk kalça|захлёст" to "Butt Kicks",
    "clamshell|muschel|almeja|coquillage|conchiglia|istiridye|ракушк" to "Clamshells",

    // Pulling and weights
    "klimmz|pull up|pullup|chin up|dominada|traction|trazion|barfiks|подтягиван" to "Pull-ups",
    "rudergerät|rudermaschine|rowing machine|máquina de remo|rameur|vogatore|kürek makine|гребн" to "Rowing Machine",
    " rudern|hantelrudern| rows | row | remo |rowing|rematore|kürek çek|тяга гантел" to "Dumbbell Rows",
    "bankdrück|bench press|press de banca|développé couché|panca|жим лёжа|жим лежа" to "Bench Press",
    "schulterdrück|überkopfdrück|overhead press|shoulder press|press militar|développé militaire|lento avanti|omuz press|жим стоя" to "Overhead Press",
    "hammercurl|bizeps|bicep|biceps|bíceps|bicipit| curl|бицепс" to "Bicep Curls",
    "trizeps|tricep|triceps|tríceps|tricipit|трицепс" to "Tricep Extensions",
    "seitheben|lateral raise|elevaciones laterales|élévations latérales|alzate laterali|yana açış" to "Arm Circles",
    "kettlebell|махи гир" to "Kettlebell Swings",
    " dips| dip |fondos|брусья" to "Dips",
    "farmer|koffertragen|granjero|fermier|contadino|çiftçi" to "Farmer's Walk",

    // Boxing and kicks
    "schattenbox|shadow box|boxeo de sombra|boxe à vide|boxe a vuoto|gölge boks|бой с тенью" to "Shadow Boxing (Cardio)",
    "boxsack|sandsack|heavy bag|al saco|au sac|al sacco|kum torba|мешк" to "Heavy Bag Combos",
    "roundhouse|patada circular|circulaire|calci circolari|dairesel tekme|круговые удары" to "Roundhouse Kicks",
    " jab| cross |distanz halten|джеб" to "jab",

    // Running and jumping
    "seilspring|seilhüpf|springseil|jump rope|skipping|a la comba|corde à sauter|salto con la corda|ip atlama|скакалк" to "Jump Rope",
    "hampelm|jumping jack|saltos de tijera|звёздочк" to "Jumping Jacks",
    "sprint|esprint|scatti|спринт" to "Sprints",
    "laufband|treadmill|cinta de correr|tapis|koşu band|беговая дорожка" to "Treadmill Running",
    "jogg|jogging|laufen| lauf |dauerlauf| run |running| trot|correr|carrera|course|footing| corsa|koşu| бег" to "jogging",
    " gehen|ausgehen|spazier| walk|caminar|camina|marche|cammin|yürüyüş|ходьб|шагом" to "walking",
    "crosstrainer|elliptical|elíptica|elliptique|ellittica|eliptik|эллипс" to "Elliptical",
    "fahrrad|radfahren| bike|cycling|bicicleta|vélo|cyclette|bisiklet|велосипед" to "Spin Bike",
    "treppe|stair|escalera|escalier| scale |merdiven|лестниц" to "Stair Climber",

    // Mobility
    "katze kuh|cat cow|gato vaca|chat vache|gatto mucca|kedi inek|кошка" to "Cat-Cow",
    "kindhaltung|kindeshaltung|child s pose|postura del niño|posture de l enfant|del bambino|çocuk duruş|поза ребёнка" to "Child's Pose",
    "herabschauend|downward dog|perro boca abajo|chien tête en bas|testa in giù|aşağı bakan|мордой вниз" to "Downward Dog",
    "hüftkreis|hip circle|círculos de cadera|cercles de hanche|cerchi con l anca|kalça daire" to "Hip Circles",
    "armkreis|arm circle|círculos de brazo|cercles de bras|cerchi con le braccia|kol çevir|круги руками" to "Arm Circles",
    "beinschwing|beinpendel|leg swing|balanceo de pierna|balancement|slanci|bacak salla|махи ног" to "Leg Swings",
    "oberkörperdreh|rumpfdreh|torso twist|giros de torso|rotations du buste|torsioni del busto|gövde dön|повороты корпуса" to "Torso Twists",
    "nackendehn|neck stretch|estiramiento de cuello|étirement de la nuque|boyun esnet|растяжка шеи" to "Seated Neck Stretches",
    "hüftbeuger|hip flexor|flexores de cadera|fléchisseurs de la hanche|flessori dell anca" to "Lunge Stretch",
    "wadendehn|calf stretch|estiramiento de gemelos|étirement des mollets|baldır esnet|растяжка икр" to "Calf Stretch",
    "brustdehn|chest stretch|estiramiento de pecho|étirement des pectoraux|göğüs esnet|растяжка груди" to "Chest Stretch",
    "schulterdehn|shoulder stretch|estiramiento de hombro|étirement de l épaule|omuz esnet|растяжка плеч" to "Shoulder Stretch",
    "quadrizepsdehn|quad stretch|estiramiento de cuádriceps|étirement des quadriceps|растяжка квадрицепс" to "Quad Stretch",
    "beinrückseite|hamstring|isquiotibial|ischio|arka bacak" to "Hamstring Stretch"
).map { (words, movement) -> words.split("|") to movement }
