package pe.confluencia.dxnbody.data.seed

import pe.confluencia.dxnbody.data.local.BodySystemEntity

object SystemSeed {
    private fun sys(
        order: Int, id: String, name: String, color: String, summary: String, how: String,
        care: List<String>, organs: List<String>, keywords: List<String>,
    ) = BodySystemEntity(
        id = id, name = name, summary = summary, howItWorks = how, care = care.joinToString("\n"),
        organIds = organs.joinToString(","), keywords = keywords.joinToString(","), colorHex = color, sortOrder = order,
    )

    val all: List<BodySystemEntity> = listOf(
        sys(
            0, "cardiovascular", "Sistema cardiovascular", "#D63447",
            "El corazón y los vasos sanguíneos transportan la sangre por todo el cuerpo.",
            "El corazón funciona como una bomba doble. La circulación pulmonar lleva la sangre del lado derecho del corazón a los pulmones para oxigenarse; la circulación sistémica la impulsa desde el lado izquierdo, por la aorta y las arterias, hasta cada órgano. Las venas devuelven la sangre al corazón y los capilares permiten el intercambio de oxígeno y nutrientes con las células.",
            listOf("Actividad física regular.", "Alimentación baja en sal y ultraprocesados.", "No fumar.", "Controles de presión arterial y colesterol con un profesional de salud."),
            listOf("heart", "circulatory"),
            listOf("cardiovascular", "circulacion", "corazon", "sangre", "presion"),
        ),
        sys(
            1, "respiratory", "Sistema respiratorio", "#F28C7E",
            "Permite tomar oxígeno del aire y eliminar dióxido de carbono.",
            "El aire entra por la nariz, donde se filtra, se calienta y se humedece. Pasa por la faringe, la laringe y la tráquea, y se distribuye por los bronquios hasta los alvéolos pulmonares, donde ocurre el intercambio de gases con la sangre. El diafragma y los músculos intercostales hacen posible la respiración.",
            listOf("No fumar y evitar el humo.", "Ventilar los ambientes.", "Actividad aeróbica.", "Lavado de manos y vacunación según indicación del personal de salud."),
            listOf("lungs"),
            listOf("respiratorio", "respiracion", "pulmones", "aire", "oxigeno"),
        ),
        sys(
            2, "digestive", "Sistema digestivo", "#E8A47C",
            "Transforma los alimentos en nutrientes que el cuerpo puede absorber y utilizar.",
            "La digestión comienza en la boca con la masticación y la saliva. El esófago lleva los alimentos al estómago, donde se mezclan con jugos gástricos. En el intestino delgado, con la ayuda de la bilis del hígado y las enzimas del páncreas, se completa la digestión y se absorben los nutrientes. El intestino grueso absorbe agua y forma las heces.",
            listOf("Comer con calma y masticar bien.", "Fibra y agua todos los días.", "Alimentación variada y natural.", "Moderar alcohol y ultraprocesados."),
            listOf("stomach", "liver", "pancreas", "small_intestine", "large_intestine"),
            listOf("digestivo", "digestion", "estomago", "intestino", "higado", "comida", "nutrientes"),
        ),
        sys(
            3, "nervous_system", "Sistema nervioso", "#E8B530",
            "Recibe, procesa y transmite información para coordinar todo el organismo.",
            "El sistema nervioso central (cerebro y médula espinal) analiza la información y toma decisiones. El sistema nervioso periférico, formado por los nervios, conecta el sistema central con los músculos, los órganos y la piel. Las neuronas se comunican mediante impulsos eléctricos y sustancias químicas llamadas neurotransmisores.",
            listOf("Dormir bien.", "Mantener la mente activa.", "Actividad física.", "Evitar el consumo excesivo de alcohol."),
            listOf("brain", "nervous"),
            listOf("nervioso", "cerebro", "nervios", "neuronas", "medula"),
        ),
        sys(
            4, "immune_system", "Sistema inmunológico", "#2EAD72",
            "Defiende al cuerpo frente a virus, bacterias y otros agentes externos.",
            "Las barreras físicas, como la piel y las mucosas, son la primera línea de defensa. Si un agente las atraviesa, actúan las células de la inmunidad innata. Después, la inmunidad adaptativa, con linfocitos y anticuerpos, reconoce de forma específica al agente y genera memoria. Los ganglios, el bazo, el timo y la médula ósea son órganos clave de este sistema.",
            listOf("Dormir bien.", "Alimentación variada con frutas y verduras.", "Lavado de manos.", "Vacunación según el esquema oficial."),
            listOf("immune", "skin"),
            listOf("inmunologico", "inmune", "defensas", "ganglios", "anticuerpos"),
        ),
        sys(
            5, "skeletal", "Sistema óseo", "#D8CFB4",
            "Huesos, cartílagos y articulaciones que sostienen y protegen el cuerpo.",
            "Los huesos forman el armazón del cuerpo y sirven de palanca para los músculos. Las articulaciones permiten el movimiento y los ligamentos las mantienen estables. En el interior de muchos huesos, la médula ósea produce glóbulos rojos, glóbulos blancos y plaquetas.",
            listOf("Calcio y vitamina D en la dieta.", "Ejercicio de fuerza y caminatas.", "Buena postura.", "Prevención de caídas."),
            listOf("bones"),
            listOf("oseo", "huesos", "esqueleto", "articulaciones"),
        ),
        sys(
            6, "muscular", "Sistema muscular", "#C8505A",
            "Más de 600 músculos que permiten el movimiento y la postura.",
            "Cada músculo esquelético está formado por fibras que se contraen al recibir una señal nerviosa. Al contraerse, tiran de los huesos a través de los tendones y generan movimiento. Los músculos también producen calor y ayudan a mantener la postura y la estabilidad de las articulaciones.",
            listOf("Ejercicios de fuerza dos o más días por semana.", "Proteínas en una dieta equilibrada.", "Hidratación.", "Descanso y recuperación."),
            listOf("muscles"),
            listOf("muscular", "musculos", "fuerza", "movimiento"),
        ),
        sys(
            7, "endocrine", "Sistema endocrino", "#B58CE0",
            "Glándulas que producen hormonas, los mensajeros químicos del cuerpo.",
            "Las hormonas viajan por la sangre y regulan funciones como el crecimiento, el metabolismo, la reproducción y la respuesta al estrés. El hipotálamo y la hipófisis, en la base del cerebro, coordinan muchas glándulas. Otras glándulas importantes son la tiroides, las suprarrenales, el páncreas, los ovarios y los testículos.",
            listOf("Dormir bien y manejar el estrés.", "Alimentación equilibrada.", "Actividad física.", "Controles médicos periódicos según indicación profesional."),
            listOf("brain", "pancreas", "male_reproductive", "female_reproductive"),
            listOf("endocrino", "hormonas", "tiroides", "glandulas", "suprarrenales", "metabolismo"),
        ),
        sys(
            8, "urinary", "Sistema urinario", "#F2D16B",
            "Filtra la sangre, elimina desechos y mantiene el equilibrio de líquidos.",
            "Los riñones filtran la sangre y producen la orina, que desciende por los uréteres hasta la vejiga. La vejiga la almacena y, cuando se vacía, la orina sale al exterior por la uretra. Este sistema regula el volumen de líquidos, las sales minerales y participa en el control de la presión arterial.",
            listOf("Hidratación adecuada.", "Moderar la sal.", "No retener la orina.", "No automedicarse con analgésicos de forma prolongada."),
            listOf("kidneys", "bladder"),
            listOf("urinario", "rinones", "vejiga", "orina"),
        ),
        sys(
            9, "reproductive", "Sistema reproductor", "#E48BB7",
            "Órganos que permiten la reproducción y producen hormonas sexuales.",
            "En el sistema reproductor femenino, los ovarios liberan óvulos y producen estrógenos y progesterona; el útero alberga el embarazo. En el masculino, los testículos producen espermatozoides y testosterona, y la próstata y las vesículas seminales producen el líquido seminal.",
            listOf("Controles periódicos con profesionales de salud.", "Relaciones sexuales con protección.", "Higiene adecuada.", "Hábitos de vida saludables."),
            listOf("female_reproductive", "male_reproductive"),
            listOf("reproductor", "reproduccion", "utero", "ovarios", "prostata", "testiculos"),
        ),
        sys(
            10, "integumentary", "Sistema tegumentario", "#F6B89A",
            "La piel, el cabello y las uñas: la cubierta protectora del cuerpo.",
            "La piel forma una barrera frente a microorganismos, radiación y pérdida de agua. Sus glándulas sudoríparas ayudan a regular la temperatura y sus terminaciones nerviosas nos permiten sentir. El cabello y las uñas, formados por queratina, completan este sistema.",
            listOf("Protección solar.", "Hidratación.", "Limpieza suave.", "Revisión de lunares y manchas."),
            listOf("skin"),
            listOf("tegumentario", "piel", "cabello", "unas"),
        ),
    )
}
