package com.example.data

import com.example.model.AppLanguage
import com.example.model.GuideCategory
import com.example.model.GuideStep
import com.example.model.StepIconType

object BilbaoGuideContent {

    fun getSteps(language: AppLanguage): List<GuideStep> = when (language) {
        AppLanguage.ES -> spanishSteps
        AppLanguage.EU -> basqueSteps
        AppLanguage.EN -> englishSteps
        AppLanguage.FR -> frenchSteps
    }

    private val spanishSteps = listOf(
        GuideStep(
            id = "step_padron",
            stepNumber = 1,
            category = GuideCategory.ESSENTIAL,
            iconType = StepIconType.HOME_REGISTER,
            costTag = "Gratuito · Cita previa",
            title = "Empadronamiento en Bilbao",
            shortSummary = "Registra tu domicilio en el Ayuntamiento. Es el primer paso más importante.",
            easyReadBox = "El Padrón dice que vives en Bilbao. Es gratis y te abre la puerta al médico, al colegio y a las ayudas.",
            whyItMatters = "Sin empadronamiento es mucho más difícil pedir la tarjeta sanitaria, escolarizar a tus hijos o acreditar tu tiempo de estancia en la ciudad.",
            documentsNeeded = listOf(
                "Pasaporte, DNI o NIE en vigor.",
                "Contrato de alquiler a tu nombre, o autorización firmada por la persona que vive/alquila contigo + copia de su DNI.",
                "Si no tienes vivienda fija: acude primero a Servicios Sociales o Harreragune para el empadronamiento social."
            ),
            instructions = listOf(
                "Pide cita previa llamando al 010 (o 944 010 010) o en www.bilbao.eus.",
                "Acude el día de la cita a la Oficina de Atención Ciudadana (Edificio San Agustín o tu centro de distrito).",
                "Entrega tu documento de identidad y el comprobante de vivienda.",
                "Guarda muy bien el volante de empadronamiento que te darán en el momento."
            ),
            importantTip = "Nadie puede cobrarte dinero por empadronarte en una vivienda. Si tienes problemas, pide orientación gratuita en Harreragune.",
            linkedResourceIds = listOf("res_oac_san_agustin", "res_harreragune")
        ),
        GuideStep(
            id = "step_harreragune",
            stepNumber = 2,
            category = GuideCategory.ESSENTIAL,
            iconType = StepIconType.ORIENTATION,
            costTag = "Gratuito · Primera acogida",
            title = "Acude a Harreragune (Primera Acogida)",
            shortSummary = "Servicio público y gratuito de orientación para personas recién llegadas a Bilbao.",
            easyReadBox = "En Harreragune te escuchan, te explican tus derechos y te ayudan a organizar tus papeles en tu idioma.",
            whyItMatters = "Es la ventanilla única del Gobierno Vasco y Bilbao para resolver dudas sobre padrón, papeles, clases de idioma y recursos sociales.",
            documentsNeeded = listOf(
                "Tu pasaporte o documento de identidad (si lo tienes).",
                "Cualquier papel o cita previa que ya tengas para revisarlo juntos."
            ),
            instructions = listOf(
                "Puedes acercarte a C/ Colón de Larreategui 3 (zona Abando) o llamar al 944 00 82 00.",
                "Horario habitual: lunes a jueves de 08:30 a 16:00 y viernes de 09:00 a 14:00.",
                "Te asignarán una persona técnica que evaluará tu situación y te derivará a los servicios adecuados."
            ),
            importantTip = "Si necesitas intérprete o traducción, díselo nada más llegar o al llamar por teléfono.",
            linkedResourceIds = listOf("res_harreragune", "res_biltzen")
        ),
        GuideStep(
            id = "step_osakidetza",
            stepNumber = 3,
            category = GuideCategory.HEALTH,
            iconType = StepIconType.HEALTH,
            costTag = "Gratuito · Salud pública",
            title = "Centro de Salud y Tarjeta Sanitaria (TIS)",
            shortSummary = "Consigue tu médico de familia en Osakidetza (Servicio Vasco de Salud).",
            easyReadBox = "En Euskadi tienes derecho a ir al médico. Si tienes una urgencia, ve siempre al hospital o llama al 112.",
            whyItMatters = "Tener la Tarjeta Individual Sanitaria (TIS) te permite pedir cita con medicina de familia, pediatría, enfermería y recibir recetas.",
            documentsNeeded = listOf(
                "Pasaporte o NIE.",
                "Volante de empadronamiento reciente en Bilbao.",
                "Si aún no puedes empadronarte: informe de vulnerabilidad de Servicios Sociales o entidad social acreditada."
            ),
            instructions = listOf(
                "Busca el Centro de Salud (ambulatorio) más cercano a tu casa en Bilbao.",
                "Acércate al mostrador de Atención al Paciente con tu pasaporte y el padrón.",
                "Solicita el alta en Osakidetza y tu Tarjeta Individual Sanitaria (TIS).",
                "Para emergencias graves en cualquier momento, acude a Urgencias (Basurto) o llama al 112."
            ),
            importantTip = "Menores de 18 años, mujeres embarazadas y urgencias médicas tienen atención sanitaria garantizada siempre, aunque no tengan padrón.",
            linkedResourceIds = listOf("res_osakidetza", "res_cruz_roja")
        ),
        GuideStep(
            id = "step_barik",
            stepNumber = 4,
            category = GuideCategory.TRANSPORT,
            iconType = StepIconType.TRANSPORT,
            costTag = "Desde 3 € tarjeta · Ahorro",
            title = "Tarjeta Barik y Transporte Público",
            shortSummary = "Muévete por Bilbao mucho más barato en Metro, Bilbobus, tranvía y tren.",
            easyReadBox = "La tarjeta Barik sirve para todo el transporte. Con ella los viajes cuestan menos de la mitad que el billete suelto.",
            whyItMatters = "Bilbao tiene metro, autobuses urbanos (Bilbobus), tranvía y cercanías muy puntuales. Usar Barik reduce muchísimo tu gasto diario.",
            documentsNeeded = listOf(
                "Para la Barik anónima (blanca): no necesitas ningún documento.",
                "Para la Barik personalizada (con foto y bonificaciones): DNI/NIE/Pasaporte, foto carné y 3 €."
            ),
            instructions = listOf(
                "Compra una Barik anónima en máquinas del Metro Bilbao o estancos, o pide la personalizada en oficinas del Consorcio (ej. Metro San Mamés, Moyúa o Casco Viejo).",
                "Recarga saldo en las máquinas del metro, paradas de tranvía o con la app oficial.",
                "Valida siempre la tarjeta al entrar (y también al salir en Metro Bilbao y Euskotren).",
                "Si percibes ayudas sociales (RGI/IMV), pregunta por la tarifa social Barik Giza."
            ),
            importantTip = "En Bilbobus y Bizkaibus recuerda avisar o acercar la Barik al lector de entrada; en Metro Bilbao pásala al entrar Y al salir.",
            linkedResourceIds = listOf("res_barik")
        ),
        GuideStep(
            id = "step_legal",
            stepNumber = 5,
            category = GuideCategory.HOUSING_LEGAL,
            iconType = StepIconType.LEGAL,
            costTag = "Gratuito · Asesoría legal",
            title = "Orientación Jurídica y Extranjería",
            shortSummary = "Resuelve dudas sobre NIE, arraigo, asilo, permisos de trabajo o vivienda.",
            easyReadBox = "No tomes decisiones legales sin informarte. En Bilbao hay abogados gratuitos que te ayudan de forma segura.",
            whyItMatters = "Los plazos y requisitos de extranjería, homologación de estudios o protección internacional cambian con frecuencia.",
            documentsNeeded = listOf(
                "Pasaporte completo (todas las páginas selladas).",
                "Volante de empadronamiento y pruebas de estancia en Bilbao.",
                "Resoluciones previas o resguardo de solicitud si ya iniciaste algún trámite."
            ),
            instructions = listOf(
                "Contacta con Biltzen / Aholku-Sarea (red vasca de asesoría jurídica gratuita en extranjería).",
                "Si buscas protección internacional o asilo, acude también a CEAR Euskadi o Cruz Roja.",
                "Para informes de arraigo social o vivienda adecuada, pide cita con Servicios Sociales del Ayuntamiento de Bilbao."
            ),
            importantTip = "Desconfía de intermediarios que prometen papeles rápidos por dinero. Acude siempre a redes públicas y ONG acreditadas.",
            linkedResourceIds = listOf("res_biltzen", "res_cear", "res_harreragune")
        ),
        GuideStep(
            id = "step_lanbide",
            stepNumber = 6,
            category = GuideCategory.WORK_SOCIAL,
            iconType = StepIconType.WORK,
            costTag = "Gratuito · Empleo",
            title = "Empleo y Formación en Lanbide",
            shortSummary = "Inscríbete para buscar empleo, hacer cursos gratuitos y consultar ayudas.",
            easyReadBox = "Lanbide es la oficina pública de empleo del País Vasco. Ofrece orientación, cursos y ayudas si cumples los requisitos.",
            whyItMatters = "Te da acceso a ofertas de trabajo oficiales, formación certificada (Lanbide/Hobetuz) y prestaciones como la RGI.",
            documentsNeeded = listOf(
                "NIE / TIE con autorización de trabajo (o tarjeta roja de asilo tras 6 meses).",
                "Currículum vitae actualizado y títulos formativos si los tienes.",
                "Volante de empadronamiento y número de cuenta bancaria (para ayudas)."
            ),
            instructions = listOf(
                "Localiza tu oficina de Lanbide en Bilbao según tu código postal (Mazarredo, Txurdinaga, San Inazio, Miribilla o Rekalde).",
                "Pide cita previa por internet (lanbide.euskadi.eus) o por teléfono (945 160 600).",
                "Lleva tus documentos el día de la cita para darte de alta como demandante de empleo."
            ),
            importantTip = "Si todavía no tienes permiso de trabajo, entidades como Cruz Roja, Cáritas o Fundación Ellacuría ofrecen orientación laboral y formación previa.",
            linkedResourceIds = listOf("res_lanbide", "res_cruz_roja", "res_caritas")
        ),
        GuideStep(
            id = "step_servicios_sociales",
            stepNumber = 7,
            category = GuideCategory.WORK_SOCIAL,
            iconType = StepIconType.SOCIAL_HELP,
            costTag = "Gratuito · Apoyo social",
            title = "Servicios Sociales y Apoyo Básico",
            shortSummary = "Ayudas de emergencia, alimentos, alojamiento y acompañamiento familiar.",
            easyReadBox = "Si pasas por un momento difícil con la comida, el alquiler o la luz, los Servicios Sociales de tu barrio pueden ayudarte.",
            whyItMatters = "El Ayuntamiento y las entidades sociales ofrecen ayudas de emergencia (AES), comedores, ropero y apoyo psicológico.",
            documentsNeeded = listOf(
                "Documento de identidad y padrón (o justificación de residencia en Bilbao).",
                "Justificantes de ingresos o gastos urgentes (recibos de alquiler, suministros) si solicitas ayuda económica."
            ),
            instructions = listOf(
                "Llama al 010 para saber qué Centro Municipal de Servicios Sociales corresponde a tu barrio.",
                "Pide cita con la trabajadora o el trabajador social de base.",
                "Para apoyo inmediato de alimentación, ropa o acogida, contacta también con Cruz Roja Bizkaia o Cáritas."
            ),
            importantTip = "Las trabajadoras sociales guardan secreto profesional. Cuéntales tu situación real con confianza.",
            linkedResourceIds = listOf("res_oac_san_agustin", "res_caritas", "res_cruz_roja")
        ),
        GuideStep(
            id = "step_idioma",
            stepNumber = 8,
            category = GuideCategory.LANGUAGE_EDUCATION,
            iconType = StepIconType.LANGUAGE,
            costTag = "Gratuito / Público",
            title = "Idiomas, Colegio y Centros Cívicos",
            shortSummary = "Aprende castellano y euskera gratis, escolariza a menores y disfruta de tu barrio.",
            easyReadBox = "En Bilbao se hablan dos idiomas: castellano y euskera. Aprenderlos gratis en escuelas públicas te ayudará a hacer amistades y encontrar trabajo.",
            whyItMatters = "La educación de menores de 6 a 16 años es obligatoria y gratuita. Para adultos, la EPA y los euskaltegis ofrecen clases muy accesibles.",
            documentsNeeded = listOf(
                "Para escolares: pasaporte/documento del menor, padrón y cartilla de vacunación.",
                "Para adultos (EPA / castellano): documento de identidad y empadronamiento."
            ),
            instructions = listOf(
                "Para clases gratuitas de castellano o educación de adultos: acércate a la EPA (Educación Permanente de Adultos) de Bilbao o a entidades como CEAR y Cáritas.",
                "Para aprender euskera: consulta los Euskaltegis municipales y las becas de HABE / Ayuntamiento.",
                "Para escolarizar hijos e hijas: acude a la Delegación de Educación en Gran Vía 85 (Bilbao) aunque el curso ya haya empezado.",
                "Visita la biblioteca y el Centro Cívico (Udaltegia) de tu barrio: tienen wifi, ordenadores y actividades gratuitas."
            ),
            importantTip = "Todos los niños y niñas en Bilbao tienen derecho a ir al colegio público desde el primer día, sin importar la situación administrativa de sus padres.",
            linkedResourceIds = listOf("res_harreragune", "res_cear", "res_caritas")
        )
    )

    private val basqueSteps = listOf(
        GuideStep(
            id = "step_padron",
            stepNumber = 1,
            category = GuideCategory.ESSENTIAL,
            iconType = StepIconType.HOME_REGISTER,
            costTag = "Doakoa · Hitzordua",
            title = "Bilbon Erroldatzea (Padroia)",
            shortSummary = "Eman izena Udalean bizi zaren helbidean. Lehen urrats garrantzitsuena da.",
            easyReadBox = "Erroldak esaten du Bilbon bizi zarela. Doakoa da eta medikura, eskolara eta laguntzetara sartzeko atea da.",
            whyItMatters = "Erroldarik gabe askoz zailagoa da osasun-txartela eskatzea, seme-alabak eskolatzea edo hirian daramazun denbora egiaztatzea.",
            documentsNeeded = listOf(
                "Indarrean dagoen pasaportea, NANa edo AIZ (NIE).",
                "Alokairu-kontratua zure izenean, edo zurekin bizi den pertsonaren baimen sinatua + bere NANaren kopia.",
                "Etxebizitza finkorik ez baduzu: joan Gizarte Zerbitzuetara edo Harreragunera gizarte-erroldatzea egiteko."
            ),
            instructions = listOf(
                "Eskatu aurretiko hitzordua 010 telefonora deituta (edo 944 010 010) edo www.bilbao.eus webgunean.",
                "Joan hitzordu egunean Herritarren Arretarako Bulegora (San Agustin eraikina edo auzoko bulegoa).",
                "Aurkeztu nortasun-agiria eta etxebizitzaren egiaztagiria.",
                "Gorde ondo bertan emango dizuten errolda-agiria."
            ),
            importantTip = "Inork ezin dizu dirurik kobratu etxebizitza batean erroldatzeagatik. Arazoak badituzu, eskatu doako laguntza Harreragunen.",
            linkedResourceIds = listOf("res_oac_san_agustin", "res_harreragune")
        ),
        GuideStep(
            id = "step_harreragune",
            stepNumber = 2,
            category = GuideCategory.ESSENTIAL,
            iconType = StepIconType.ORIENTATION,
            costTag = "Doakoa · Lehen harrera",
            title = "Harreragunera joan (Lehen Harrera)",
            shortSummary = "Bilbora iritsi berrientzako doako orientazio zerbitzu publikoa.",
            easyReadBox = "Harreragunen entzun egiten zaituzte, zure eskubideak azaltzen dizkizute eta paperak antolatzen laguntzen dizute.",
            whyItMatters = "Eusko Jaurlaritzaren eta Bilboko leihatila bakarra da errolda, baimenak, hizkuntza klaseak eta gizarte baliabideak argitzeko.",
            documentsNeeded = listOf(
                "Zure pasaportea edo nortasun-agiria (baduzu).",
                "Dagoeneko duzun edozein dokumentu edo hitzordu elkarrekin berrikusteko."
            ),
            instructions = listOf(
                "Joan Colón de Larreategui kaleko 3. zenbakira (Abando) edo deitu 944 00 82 00 telefonora.",
                "Ordutegia: astelehenetik ostegunera 08:30-16:00 eta ostiraletan 09:00-14:00.",
                "Teknikari batek zure egoera aztertuko du eta dagokion zerbitzura bideratuko zaitu."
            ),
            importantTip = "Itzultzailea behar baduzu, esan iritsi bezain laster edo telefonoz deitzean.",
            linkedResourceIds = listOf("res_harreragune", "res_biltzen")
        ),
        GuideStep(
            id = "step_osakidetza",
            stepNumber = 3,
            category = GuideCategory.HEALTH,
            iconType = StepIconType.HEALTH,
            costTag = "Doakoa · Osasun publikoa",
            title = "Osasun Zentroa eta Osasun Txartela (OTI)",
            shortSummary = "Lortu familia-medikua Osakidetzan (Euskal Osasun Zerbitzuan).",
            easyReadBox = "Euskadin medikura joateko eskubidea duzu. Larrialdi bat baduzu, joan beti ospitalera edo deitu 112ra.",
            whyItMatters = "Osasun Txartela (OTI) edukitzeak familia-medikuarekin, pediatrarekin eta erizainarekin hitzordua hartzeko aukera ematen dizu.",
            documentsNeeded = listOf(
                "Pasaportea edo AIZ (NIE).",
                "Bilbon erroldatze-agiri eguneratua.",
                "Oraindik erroldatzerik ez baduzu: Gizarte Zerbitzuen edo entitate baimenduaren txostena."
            ),
            instructions = listOf(
                "Bilatu zure etxetik gertuen dagoen Osasun Zentroa (anbulatorioa).",
                "Joan Pazientearen Arretarako mahaira zure pasaportearekin eta erroldarekin.",
                "Eskatu Osakidetzan alta eta zure Osasun Txartel Indibiduala (OTI).",
                "Larrialdi larrietan, joan Basurtuko Larrialdietara edo deitu 112ra."
            ),
            importantTip = "18 urtetik beherakoek, haurdun dauden emakumeek eta larrialdiek beti dute osasun-arreta bermatuta, erroldarik gabe ere.",
            linkedResourceIds = listOf("res_osakidetza", "res_cruz_roja")
        ),
        GuideStep(
            id = "step_barik",
            stepNumber = 4,
            category = GuideCategory.TRANSPORT,
            iconType = StepIconType.TRANSPORT,
            costTag = "3 €-tik aurrera · Aurrezkia",
            title = "Barik Txartela eta Garraio Publikoa",
            shortSummary = "Ibili Bilbon askoz merkeago Metroan, Bilbobusen, tranbian eta trenean.",
            easyReadBox = "Barik txartelak garraio guztietarako balio du. Bidaia bakoitza txartel arrunta baino askoz merkeagoa da.",
            whyItMatters = "Bilbok metro, autobus, tranbia eta aldiriko tren sare bikaina du. Barik erabiltzeak gastua asko murrizten du.",
            documentsNeeded = listOf(
                "Barik anonimoa (zuria): ez duzu dokumenturik behar.",
                "Barik pertsonalizatua (argazkiarekin): NAN/AIZ/Pasaportea, argazkia eta 3 €."
            ),
            instructions = listOf(
                "Erosi Barik anonimoa Metro Bilbaoko makinetan edo estankoetan, edo eskatu pertsonalizatua bulegoetan (San Mames, Moyua edo Alde Zaharra).",
                "Kargatu dirua metroko makinetan edo aplikazio ofizialean.",
                "Balioztatu txartela sartzean (eta irtetean ere Metro Bilbaon eta Euskotrenen).",
                "Gizarte-laguntzak badituzu, galdetu Barik Giza tarifa sozialari buruz."
            ),
            importantTip = "Metro Bilbaon gogoratu txartela pasatzea bai sartzean bai irtetean.",
            linkedResourceIds = listOf("res_barik")
        ),
        GuideStep(
            id = "step_legal",
            stepNumber = 5,
            category = GuideCategory.HOUSING_LEGAL,
            iconType = StepIconType.LEGAL,
            costTag = "Doakoa · Aholkularitza",
            title = "Aholkularitza Juridikoa eta Atzerritartasuna",
            shortSummary = "Argitu NIE, errotze, asilo, lan-baimen edo etxebizitzari buruzko zalantzak.",
            easyReadBox = "Ez hartu erabaki legalik informatu gabe. Bilbon doako abokatuak daude modu seguruan laguntzeko.",
            whyItMatters = "Atzerritartasuneko epeak eta baldintzak edo ikasketen homologazioa maiz aldatzen dira.",
            documentsNeeded = listOf(
                "Pasaporte osoa.",
                "Errolda-agiria eta Bilbon egondako denboraren frogagiriak.",
                "Aurreko ebazpenak edo eskaeren gordekinak."
            ),
            instructions = listOf(
                "Jarri harremanetan Biltzen / Aholku-Sarearekin (Eusko Jaurlaritzaren doako aholkularitza sarea).",
                "Nazioarteko babesa edo asiloa bilatzen baduzu, joan CEAR Euskadira edo Gurutze Gorrira.",
                "Gizarte-errotze txostenetarako, eskatu hitzordua Bilboko Udalaren Gizarte Zerbitzuetan."
            ),
            importantTip = "Ez fidatu diruaren truke paper azkarrak agintzen dituzten bitartekariekin. Erabili beti sare publikoak eta GKEak.",
            linkedResourceIds = listOf("res_biltzen", "res_cear", "res_harreragune")
        ),
        GuideStep(
            id = "step_lanbide",
            stepNumber = 6,
            category = GuideCategory.WORK_SOCIAL,
            iconType = StepIconType.WORK,
            costTag = "Doakoa · Enplegua",
            title = "Enplegua eta Prestakuntza Lanbiden",
            shortSummary = "Eman izena lana bilatzeko, doako ikastaroak egiteko eta laguntzak kontsultatzeko.",
            easyReadBox = "Lanbide Euskadiko enplegu-zerbitzu publikoa da. Orientazioa, ikastaroak eta laguntzak eskaintzen ditu.",
            whyItMatters = "Lan-eskaintza ofizialetara, doako prestakuntzara eta DSBE (RGI) bezalako prestazioetara sartzeko aukera ematen du.",
            documentsNeeded = listOf(
                "Lan-baimena duen AIZ / TIE txartela (edo asiloko txartel gorria 6 hilabeteren ondoren).",
                "Curriculum vitaea eta ikasketa-tituluak.",
                "Errolda-agiria eta banku-kontu zenbakia."
            ),
            instructions = listOf(
                "Bilatu zure posta-kodearen araberako Lanbide bulegoa (Mazarredo, Txurdinaga, San Inazio, Miribilla edo Errekalde).",
                "Eskatu hitzordua internet bidez (lanbide.euskadi.eus) edo telefonoz (945 160 600).",
                "Eraman agiriak hitzordura enplegu-eskatzaile gisa izena emateko."
            ),
            importantTip = "Oraindik lan-baimenik ez baduzu, Gurutze Gorriak, Caritasek eta Ellacuria Fundazioak lan-orientazioa eskaintzen dute.",
            linkedResourceIds = listOf("res_lanbide", "res_cruz_roja", "res_caritas")
        ),
        GuideStep(
            id = "step_servicios_sociales",
            stepNumber = 7,
            category = GuideCategory.WORK_SOCIAL,
            iconType = StepIconType.SOCIAL_HELP,
            costTag = "Doakoa · Gizarte laguntza",
            title = "Gizarte Zerbitzuak eta Oinarrizko Laguntza",
            shortSummary = "Larrialdietarako laguntzak, janaria, ostatua eta familientzako babesa.",
            easyReadBox = "Janariarekin, alokairuarekin edo argiarekin arazoak badituzu, zure auzoko Gizarte Zerbitzuek lagun zaitzakete.",
            whyItMatters = "Udalak eta gizarte-entitateek larrialdietarako laguntzak (GLL/AES), jantokiak eta arreta psikologikoa eskaintzen dituzte.",
            documentsNeeded = listOf(
                "Nortasun-agiria eta errolda-agiria.",
                "Diru-sarreren edo premiazko gastuen frogagiriak."
            ),
            instructions = listOf(
                "Deitu 010 telefonora zure auzoari dagokion Gizarte Zerbitzuen Zentroa ezagutzeko.",
                "Eskatu hitzordua oinarrizko gizarte-langilearekin.",
                "Berehalako elikagai edo arropa laguntzarako, joan Bizkaiko Gurutze Gorrira edo Caritasera."
            ),
            importantTip = "Gizarte-langileek sekretu profesionala gordetzen dute. Kontatu lasai zure benetako egoera.",
            linkedResourceIds = listOf("res_oac_san_agustin", "res_caritas", "res_cruz_roja")
        ),
        GuideStep(
            id = "step_idioma",
            stepNumber = 8,
            category = GuideCategory.LANGUAGE_EDUCATION,
            iconType = StepIconType.LANGUAGE,
            costTag = "Doakoa / Publikoa",
            title = "Hizkuntzak, Eskola eta Auzo Etxeak",
            shortSummary = "Ikasi euskara eta gaztelania doan, eskolatu adingabeak eta gozatu auzoaz.",
            easyReadBox = "Bilbon bi hizkuntza hitz egiten dira: euskara eta gaztelania. Doan ikasteak lagunak eta lana aurkitzen lagunduko dizu.",
            whyItMatters = "6 eta 16 urte bitarteko hezkuntza derrigorrezkoa eta doakoa da. Helduentzat HHI (EPA) eta euskaltegiak daude.",
            documentsNeeded = listOf(
                "Eskolarako: adingabearen agiria, errolda eta txerto-txartela.",
                "Helduentzat (HHI / Euskaltegiak): nortasun-agiria eta errolda."
            ),
            instructions = listOf(
                "Gaztelania doan ikasteko: hurbildu Bilboko HHI (EPA) zentroetara edo CEAR / Caritasera.",
                "Euskara ikasteko: kontsultatu Udal Euskaltegiak eta HABE diru-laguntzak.",
                "Seme-alabak eskolatzeko: joan Hezkuntza Ordezkaritzara (Kale Nagusia 85), ikasturtea hasita egon arren.",
                "Bisitatu zure auzoko liburutegia eta Udaltegia: doako wifia, ordenagailuak eta jarduerak dituzte."
            ),
            importantTip = "Bilboko haur guztiek dute eskola publikora joateko eskubidea lehen egunetik.",
            linkedResourceIds = listOf("res_harreragune", "res_cear", "res_caritas")
        )
    )

    private val englishSteps = listOf(
        GuideStep(
            id = "step_padron",
            stepNumber = 1,
            category = GuideCategory.ESSENTIAL,
            iconType = StepIconType.HOME_REGISTER,
            costTag = "Free · Appointment",
            title = "Register Your Address (Empadronamiento)",
            shortSummary = "Register where you live at Bilbao City Hall. This is your essential first step.",
            easyReadBox = "The Padrón officially records that you live in Bilbao. It is free and unlocks healthcare, school, and social support.",
            whyItMatters = "Without Padrón registration, it is much harder to get a public health card, enroll children in school, or prove how long you have lived in Bilbao.",
            documentsNeeded = listOf(
                "Valid passport, national ID, or NIE.",
                "Rental contract in your name, OR signed authorization from the main tenant/owner + copy of their ID.",
                "If you have no fixed housing: visit Social Services or Harreragune for social registration."
            ),
            instructions = listOf(
                "Book an appointment by calling 010 (or 944 010 010) or online at www.bilbao.eus.",
                "Go to the Citizen Service Office (Edificio San Agustín or your district office) on your appointment date.",
                "Present your ID and proof of address.",
                "Keep the paper certificate (Volante de empadronamiento) they hand you."
            ),
            importantTip = "Nobody can charge you money to register on the Padrón. If anyone refuses or asks for payment, seek free help at Harreragune.",
            linkedResourceIds = listOf("res_oac_san_agustin", "res_harreragune")
        ),
        GuideStep(
            id = "step_harreragune",
            stepNumber = 2,
            category = GuideCategory.ESSENTIAL,
            iconType = StepIconType.ORIENTATION,
            costTag = "Free · First welcome",
            title = "Visit Harreragune Welcome Center",
            shortSummary = "Free public orientation service for newcomers arriving in Bilbao.",
            easyReadBox = "At Harreragune, friendly advisors listen to you, explain your rights, and help organize your next steps.",
            whyItMatters = "It is the Basque Government & Bilbao one-stop desk for guidance on Padrón, residency, language classes, and local support.",
            documentsNeeded = listOf(
                "Your passport or ID (if available).",
                "Any official letters or appointments you want reviewed together."
            ),
            instructions = listOf(
                "Visit C/ Colón de Larreategui 3 (Abando area) or call 944 00 82 00.",
                "Hours: Monday–Thursday 08:30–16:00, Friday 09:00–14:00.",
                "An advisor will assess your needs and connect you with the right public or NGO services."
            ),
            importantTip = "Ask for an interpreter right when you arrive or call if you prefer another language.",
            linkedResourceIds = listOf("res_harreragune", "res_biltzen")
        ),
        GuideStep(
            id = "step_osakidetza",
            stepNumber = 3,
            category = GuideCategory.HEALTH,
            iconType = StepIconType.HEALTH,
            costTag = "Free · Public health",
            title = "Health Center & Health Card (Osakidetza)",
            shortSummary = "Get assigned a family doctor in the Basque Public Health Service.",
            easyReadBox = "In the Basque Country you have a right to medical care. In any emergency, go straight to hospital or dial 112.",
            whyItMatters = "Your Osakidetza Health Card (TIS) lets you book GP, pediatric, and nurse visits and get subsidized prescriptions.",
            documentsNeeded = listOf(
                "Passport or NIE.",
                "Recent Bilbao Padrón certificate.",
                "If not registered on Padrón yet: a social report from City Social Services or an accredited NGO."
            ),
            instructions = listOf(
                "Find your nearest local Health Center (Centro de Salud) in Bilbao.",
                "Go to the Patient Desk with your passport and Padrón certificate.",
                "Apply for Osakidetza registration and your TIS health card.",
                "For serious emergencies anytime, go to Basurto Hospital ER or call 112."
            ),
            importantTip = "Children under 18, pregnant women, and emergency care are always covered, even without Padrón.",
            linkedResourceIds = listOf("res_osakidetza", "res_cruz_roja")
        ),
        GuideStep(
            id = "step_barik",
            stepNumber = 4,
            category = GuideCategory.TRANSPORT,
            iconType = StepIconType.TRANSPORT,
            costTag = "From €3 card · Big savings",
            title = "Barik Card & Public Transport",
            shortSummary = "Travel across Bilbao at half price on Metro, Bilbobus, tram, and trains.",
            easyReadBox = "The Barik card works on all Bilbao transport and cuts every ride price in half compared to paper tickets.",
            whyItMatters = "Bilbao's Metro, Bilbobus, and trams are clean, safe, and connect every neighborhood.",
            documentsNeeded = listOf(
                "Anonymous white Barik card: no ID needed.",
                "Personalized Barik card (with discounts): ID/Passport, passport photo, and €3."
            ),
            instructions = listOf(
                "Buy an anonymous Barik at any Metro ticket machine or tobacco shop (estanco), or request a personalized one at Consorcio offices (San Mamés, Moyúa, Casco Viejo).",
                "Top up balance at metro machines or via the Barik app.",
                "Always tap in when boarding—and also tap out when exiting Metro Bilbao and Euskotren.",
                "If receiving social benefits, ask about the Barik Giza discounted tariff."
            ),
            importantTip = "On Metro Bilbao, remember to tap your Barik card both when entering AND when leaving the station.",
            linkedResourceIds = listOf("res_barik")
        ),
        GuideStep(
            id = "step_legal",
            stepNumber = 5,
            category = GuideCategory.HOUSING_LEGAL,
            iconType = StepIconType.LEGAL,
            costTag = "Free · Legal advice",
            title = "Free Legal & Immigration Guidance",
            shortSummary = "Get reliable answers on NIE, residency permits, asylum, or housing rights.",
            easyReadBox = "Always check with free public lawyers before paying anyone for immigration paperwork.",
            whyItMatters = "Residency rules, diploma recognition, and international protection deadlines require accurate legal advice.",
            documentsNeeded = listOf(
                "Full passport (all stamped pages).",
                "Padrón certificate and proof of stay in Bilbao.",
                "Any previous immigration resolutions or application receipts."
            ),
            instructions = listOf(
                "Contact Biltzen / Aholku-Sarea (Basque Government free immigration legal network).",
                "For asylum or refugee support, reach out to CEAR Euskadi or Red Cross.",
                "For social integration reports (arraigo), book an appointment with Bilbao Social Services."
            ),
            importantTip = "Avoid unlicensed intermediaries promising fast papers for cash. Use public services and recognized NGOs.",
            linkedResourceIds = listOf("res_biltzen", "res_cear", "res_harreragune")
        ),
        GuideStep(
            id = "step_lanbide",
            stepNumber = 6,
            category = GuideCategory.WORK_SOCIAL,
            iconType = StepIconType.WORK,
            costTag = "Free · Employment",
            title = "Jobs & Training at Lanbide",
            shortSummary = "Register as a job seeker, join free courses, and check financial benefits.",
            easyReadBox = "Lanbide is the Basque public employment service offering job counseling, training, and income support.",
            whyItMatters = "Gives you access to official job boards, certified vocational training, and social benefits like RGI.",
            documentsNeeded = listOf(
                "NIE/TIE with work authorization (or asylum Red Card after 6 months).",
                "Updated CV and diplomas if available.",
                "Padrón certificate and bank account IBAN."
            ),
            instructions = listOf(
                "Find the Lanbide office for your Bilbao postcode (Mazarredo, Txurdinaga, San Inazio, Miribilla, or Rekalde).",
                "Book an appointment online (lanbide.euskadi.eus) or call 945 160 600.",
                "Bring your documents to register as a job seeker."
            ),
            importantTip = "If you don't have a work permit yet, Red Cross, Cáritas, and Ellacuría Foundation offer pre-employment guidance and training.",
            linkedResourceIds = listOf("res_lanbide", "res_cruz_roja", "res_caritas")
        ),
        GuideStep(
            id = "step_servicios_sociales",
            stepNumber = 7,
            category = GuideCategory.WORK_SOCIAL,
            iconType = StepIconType.SOCIAL_HELP,
            costTag = "Free · Social care",
            title = "Social Services & Emergency Aid",
            shortSummary = "Emergency housing, food, utility support, and family counseling.",
            easyReadBox = "If you struggle to pay rent, utilities, or buy food, your neighborhood Social Services can help.",
            whyItMatters = "Bilbao City Hall and partner NGOs provide Emergency Social Aid (AES), food banks, clothing, and shelter support.",
            documentsNeeded = listOf(
                "ID/Passport and Padrón (or proof of living in Bilbao).",
                "Proof of income or urgent bills (rent, electricity) if requesting financial aid."
            ),
            instructions = listOf(
                "Call 010 to find your neighborhood Municipal Social Services Center.",
                "Request an appointment with a social worker.",
                "For immediate food, clothes, or welcome support, contact Red Cross Bizkaia or Cáritas."
            ),
            importantTip = "Social workers respect strict confidentiality. Share your real situation openly so they can help effectively.",
            linkedResourceIds = listOf("res_oac_san_agustin", "res_caritas", "res_cruz_roja")
        ),
        GuideStep(
            id = "step_idioma",
            stepNumber = 8,
            category = GuideCategory.LANGUAGE_EDUCATION,
            iconType = StepIconType.LANGUAGE,
            costTag = "Free / Public",
            title = "Languages, Schools & Civic Centers",
            shortSummary = "Learn Spanish and Basque for free, enroll children in school, and use local libraries.",
            easyReadBox = "Bilbao has two official languages: Spanish and Basque. Free public classes help you build friendships and work.",
            whyItMatters = "Schooling for ages 6–16 is mandatory and free. Adults can study Spanish at EPA centers or Basque at Euskaltegis.",
            documentsNeeded = listOf(
                "For school enrollment: child's ID, Padrón, and vaccination card.",
                "For adult classes (EPA): ID/Passport and Padrón."
            ),
            instructions = listOf(
                "For free Spanish or adult education: visit a Bilbao EPA (Adult Education) center, CEAR, or Cáritas.",
                "For Basque lessons: check Municipal Euskaltegis and HABE grants.",
                "To enroll children in school mid-year: visit the Education Office at Gran Vía 85, Bilbao.",
                "Explore your neighborhood Civic Center (Udaltegia) and library for free Wi-Fi, computers, and community events."
            ),
            importantTip = "Every child in Bilbao has the right to free public schooling from day one, regardless of parents' legal status.",
            linkedResourceIds = listOf("res_harreragune", "res_cear", "res_caritas")
        )
    )

    private val frenchSteps = listOf(
        GuideStep(
            id = "step_padron",
            stepNumber = 1,
            category = GuideCategory.ESSENTIAL,
            iconType = StepIconType.HOME_REGISTER,
            costTag = "Gratuit · Sur RDV",
            title = "Inscription au Padrón (Mairie de Bilbao)",
            shortSummary = "Enregistrez votre adresse à la mairie. C'est la première démarche essentielle.",
            easyReadBox = "Le Padrón prouve que vous habitez à Bilbao. C'est gratuit et cela ouvre l'accès au médecin, à l'école et aux aides.",
            whyItMatters = "Sans Padrón, il est très difficile d'obtenir la carte de santé, d'inscrire vos enfants à l'école ou de justifier votre résidence.",
            documentsNeeded = listOf(
                "Passeport, carte d'identité ou NIE en cours de validité.",
                "Contrat de location à votre nom, ou autorisation signée de l'hébergeant + copie de sa pièce d'identité.",
                "Sans logement fixe : adressez-vous aux Services Sociaux ou à Harreragune pour un Padrón social."
            ),
            instructions = listOf(
                "Prenez rendez-vous au 010 (ou 944 010 010) ou sur www.bilbao.eus.",
                "Rendez-vous au Bureau d'Attention Citoyenne (Edificio San Agustín ou bureau de quartier).",
                "Présentez votre pièce d'identité et votre justificatif de domicile.",
                "Conservez précieusement le certificat (Volante de empadronamiento) remis sur place."
            ),
            importantTip = "Personne ne peut vous demander d'argent pour vous inscrire au Padrón. En cas de difficulté, demandez une aide gratuite à Harreragune.",
            linkedResourceIds = listOf("res_oac_san_agustin", "res_harreragune")
        ),
        GuideStep(
            id = "step_harreragune",
            stepNumber = 2,
            category = GuideCategory.ESSENTIAL,
            iconType = StepIconType.ORIENTATION,
            costTag = "Gratuit · Premier accueil",
            title = "Aller à Harreragune (Accueil Migrants)",
            shortSummary = "Service public et gratuit d'orientation pour les nouveaux arrivants à Bilbao.",
            easyReadBox = "À Harreragune, on vous écoute, on vous explique vos droits et on vous aide à organiser vos démarches.",
            whyItMatters = "C'est le guichet unique du Gouvernement Basque et de Bilbao pour vos questions sur le Padrón, les papiers, les langues et les aides.",
            documentsNeeded = listOf(
                "Votre passeport ou pièce d'identité (si vous l'avez).",
                "Tout document ou convocation déjà en votre possession."
            ),
            instructions = listOf(
                "Allez au C/ Colón de Larreategui 3 (quartier Abando) ou appelez le 944 00 82 00.",
                "Horaires : lundi–jeudi 08h30–16h00, vendredi 09h00–14h00.",
                "Un conseiller évaluera votre situation et vous orientera vers les bons services."
            ),
            importantTip = "Demandez un interprète dès votre arrivée ou lors de l'appel téléphonique si besoin.",
            linkedResourceIds = listOf("res_harreragune", "res_biltzen")
        ),
        GuideStep(
            id = "step_osakidetza",
            stepNumber = 3,
            category = GuideCategory.HEALTH,
            iconType = StepIconType.HEALTH,
            costTag = "Gratuit · Santé publique",
            title = "Centre de Santé et Carte Osakidetza (TIS)",
            shortSummary = "Obtenez un médecin traitant dans le service public de santé basque.",
            easyReadBox = "Au Pays Basque, vous avez droit aux soins médicaux. En cas d'urgence, allez à l'hôpital ou appelez le 112.",
            whyItMatters = "La carte sanitaire (TIS) permet de consulter un médecin généraliste, un pédiatre ou une infirmière et d'obtenir des ordonnances.",
            documentsNeeded = listOf(
                "Passeport ou NIE.",
                "Certificat de Padrón récent à Bilbao.",
                "Sans Padrón : rapport de vulnérabilité des Services Sociaux ou d'une association reconnue."
            ),
            instructions = listOf(
                "Repérez le Centre de Santé (Centro de Salud) le plus proche de chez vous.",
                "Présentez-vous à l'accueil avec votre passeport et votre Padrón.",
                "Demandez votre inscription à Osakidetza et votre carte TIS.",
                "Pour toute urgence grave, allez aux Urgences (Hôpital Basurto) ou composez le 112."
            ),
            importantTip = "Les mineurs de moins de 18 ans, les femmes enceintes et les urgences sont toujours soignés, même sans Padrón.",
            linkedResourceIds = listOf("res_osakidetza", "res_cruz_roja")
        ),
        GuideStep(
            id = "step_barik",
            stepNumber = 4,
            category = GuideCategory.TRANSPORT,
            iconType = StepIconType.TRANSPORT,
            costTag = "Dès 3 € la carte · Économique",
            title = "Carte Barik et Transports Publics",
            shortSummary = "Voyagez à moindre coût en Métro, Bilbobus, tramway et train.",
            easyReadBox = "La carte Barik fonctionne sur tous les transports de Bilbao et réduit le prix de chaque trajet de plus de moitié.",
            whyItMatters = "Le métro, les bus Bilbobus et le tramway desservent toute la ville rapidement.",
            documentsNeeded = listOf(
                "Barik anonyme (blanche) : aucun document requis.",
                "Barik personnalisée (avec réductions) : pièce d'identité, photo d'identité et 3 €."
            ),
            instructions = listOf(
                "Achetez une Barik anonyme aux bornes du métro ou en bureau de tabac (estanco), ou demandez une carte nominative (San Mamés, Moyúa, Casco Viejo).",
                "Rechargez aux bornes du métro ou via l'application Barik.",
                "Validez à l'entrée — et aussi à la sortie dans le Métro Bilbao et Euskotren.",
                "Si vous percevez des aides sociales, demandez le tarif réduit Barik Giza."
            ),
            importantTip = "Dans le Métro Bilbao, n'oubliez pas de passer la carte à l'entrée ET à la sortie.",
            linkedResourceIds = listOf("res_barik")
        ),
        GuideStep(
            id = "step_legal",
            stepNumber = 5,
            category = GuideCategory.HOUSING_LEGAL,
            iconType = StepIconType.LEGAL,
            costTag = "Gratuit · Conseil juridique",
            title = "Conseil Juridique et Droit des Étrangers",
            shortSummary = "Informez-vous gratuitement sur le NIE, l'asile, la régularisation ou le logement.",
            easyReadBox = "Ne payez jamais pour des promesses de papiers rapides. Des avocats gratuits vous conseillent en toute sécurité.",
            whyItMatters = "Les règles de séjour, d'asile ou d'équivalence de diplômes exigent un avis juridique fiable.",
            documentsNeeded = listOf(
                "Passeport complet.",
                "Certificat de Padrón et preuves de présence à Bilbao.",
                "Décisions ou récépissés de demandes précédentes."
            ),
            instructions = listOf(
                "Contactez Biltzen / Aholku-Sarea (réseau public gratuit du Gouvernement Basque).",
                "Pour une demande d'asile, adressez-vous à CEAR Euskadi ou à la Croix-Rouge.",
                "Pour un rapport d'intégration sociale (arraigo), prenez rendez-vous avec les Services Sociaux."
            ),
            importantTip = "Méfiez-vous des intermédiaires payants. Passez toujours par les réseaux publics et associations reconnues.",
            linkedResourceIds = listOf("res_biltzen", "res_cear", "res_harreragune")
        ),
        GuideStep(
            id = "step_lanbide",
            stepNumber = 6,
            category = GuideCategory.WORK_SOCIAL,
            iconType = StepIconType.WORK,
            costTag = "Gratuit · Emploi",
            title = "Emploi et Formation à Lanbide",
            shortSummary = "Inscrivez-vous pour chercher un emploi, suivre des formations gratuites et voir les aides.",
            easyReadBox = "Lanbide est le service public pour l'emploi au Pays Basque : accompagnement, formations et aides financières.",
            whyItMatters = "Donne accès aux offres d'emploi officielles, aux formations certifiées et aux allocations comme la RGI.",
            documentsNeeded = listOf(
                "NIE / TIE avec autorisation de travail (ou carte rouge d'asile après 6 mois).",
                "CV à jour et diplômes si disponibles.",
                "Certificat de Padrón et RIB bancaire."
            ),
            instructions = listOf(
                "Trouvez l'agence Lanbide de votre code postal à Bilbao (Mazarredo, Txurdinaga, San Inazio, Miribilla ou Rekalde).",
                "Prenez rendez-vous sur lanbide.euskadi.eus ou au 945 160 600.",
                "Apportez vos documents pour vous inscrire comme demandeur d'emploi."
            ),
            importantTip = "Sans permis de travail pour l'instant, la Croix-Rouge, Cáritas et la Fondation Ellacuría proposent orientation et ateliers gratuits.",
            linkedResourceIds = listOf("res_lanbide", "res_cruz_roja", "res_caritas")
        ),
        GuideStep(
            id = "step_servicios_sociales",
            stepNumber = 7,
            category = GuideCategory.WORK_SOCIAL,
            iconType = StepIconType.SOCIAL_HELP,
            costTag = "Gratuit · Aide sociale",
            title = "Services Sociaux et Aides d'Urgence",
            shortSummary = "Aides pour le loyer, l'alimentation, les factures et l'accompagnement familial.",
            easyReadBox = "Si vous avez des difficultés pour manger ou payer le loyer, les Services Sociaux de votre quartier peuvent vous aider.",
            whyItMatters = "La mairie et les associations proposent des aides d'urgence (AES), colis alimentaires, vêtements et soutien.",
            documentsNeeded = listOf(
                "Pièce d'identité et Padrón.",
                "Justificatifs de revenus ou factures urgentes (loyer, électricité)."
            ),
            instructions = listOf(
                "Appelez le 010 pour connaître le Centre de Services Sociaux de votre quartier.",
                "Demandez un rendez-vous avec une assistante sociale.",
                "Pour une aide alimentaire ou vestimentaire immédiate, contactez Cruz Roja Bizkaia ou Cáritas."
            ),
            importantTip = "Les travailleurs sociaux sont tenus au secret professionnel. Expliquez votre situation en toute confiance.",
            linkedResourceIds = listOf("res_oac_san_agustin", "res_caritas", "res_cruz_roja")
        ),
        GuideStep(
            id = "step_idioma",
            stepNumber = 8,
            category = GuideCategory.LANGUAGE_EDUCATION,
            iconType = StepIconType.LANGUAGE,
            costTag = "Gratuit / Public",
            title = "Langues, École et Centres Civiques",
            shortSummary = "Apprenez l'espagnol et le basque gratuitement, scolarisez vos enfants et découvrez le quartier.",
            easyReadBox = "À Bilbao on parle espagnol et basque. Les cours gratuits vous aideront à trouver du travail et des amis.",
            whyItMatters = "L'école est obligatoire et gratuite de 6 à 16 ans. Les adultes peuvent apprendre dans les centres EPA ou les Euskaltegis.",
            documentsNeeded = listOf(
                "Pour l'école : pièce d'identité de l'enfant, Padrón et carnet de vaccination.",
                "Pour les adultes (EPA) : pièce d'identité et Padrón."
            ),
            instructions = listOf(
                "Cours d'espagnol gratuits : rapprochez-vous d'un centre EPA de Bilbao, de CEAR ou de Cáritas.",
                "Cours de basque : renseignez-vous auprès des Euskaltegis municipaux et des bourses HABE.",
                "Scolarisation en cours d'année : rendez-vous à la Délégation de l'Éducation (Gran Vía 85, Bilbao).",
                "Visitez la bibliothèque et le Centre Civique (Udaltegia) de votre quartier : Wi-Fi, ordinateurs et activités gratuits."
            ),
            importantTip = "Tout enfant à Bilbao a droit à l'école publique gratuite dès le premier jour, quelle que soit la situation administrative.",
            linkedResourceIds = listOf("res_harreragune", "res_cear", "res_caritas")
        )
    )
}
