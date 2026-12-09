package com.example.data

import com.example.model.AppLanguage
import com.example.model.BilbaoResource
import com.example.model.EmergencyContact
import com.example.model.GuideCategory
import com.example.model.UsefulPhrase

object BilbaoResourcesData {

    fun getResources(language: AppLanguage): List<BilbaoResource> = listOf(
        BilbaoResource(
            id = "res_harreragune",
            name = "Harreragune Bilbao",
            category = GuideCategory.ESSENTIAL,
            district = "Abando (Centro)",
            address = "C/ Colón de Larreategui, 3 (Local), 48001 Bilbao",
            hours = when (language) {
                AppLanguage.EU -> "Al-Og: 08:30–16:00 · Or: 09:00–14:00"
                AppLanguage.EN -> "Mon–Thu: 08:30–16:00 · Fri: 09:00–14:00"
                AppLanguage.FR -> "Lun–Jeu: 08h30–16h00 · Ven: 09h00–14h00"
                else -> "Lun–Jue: 08:30–16:00 · Vie: 09:00–14:00"
            },
            phone = "944008200",
            email = "harreragune@bilbao.eus",
            websiteUrl = "https://www.euskadi.eus/harreragune",
            mapQuery = "geo:43.2625,-2.9278?q=Calle+Colon+de+Larreategui+3+Bilbao",
            description = when (language) {
                AppLanguage.EU -> "Pertsona migratzaileentzako Euskal Harrera Zerbitzua: lehen orientazioa erroldan, atzerritartasunean eta baliabideetan."
                AppLanguage.EN -> "Basque Welcome Service for migrants: first orientation on Padrón, legal status, languages, and city support."
                AppLanguage.FR -> "Service basque d'accueil pour migrants : première orientation sur le Padrón, les démarches et les aides."
                else -> "Servicio Vasco de Acogida para Personas Migrantes: primera orientación en padrón, extranjería, idioma y recursos."
            },
            appointmentRequired = false
        ),
        BilbaoResource(
            id = "res_oac_san_agustin",
            name = "Ayuntamiento de Bilbao · OAC San Agustín",
            category = GuideCategory.ESSENTIAL,
            district = "Casco Viejo / Campo Volantín",
            address = "Plaza San Agustín, 2, 48001 Bilbao",
            hours = when (language) {
                AppLanguage.EU -> "Al-Or: 08:30–14:00 (aurretiko hitzorduarekin)"
                AppLanguage.EN -> "Mon–Fri: 08:30–14:00 (appointment required)"
                AppLanguage.FR -> "Lun–Ven: 08h30–14h00 (sur rendez-vous)"
                else -> "Lun–Vie: 08:30–14:00 (con cita previa)"
            },
            phone = "010",
            email = null,
            websiteUrl = "https://www.bilbao.eus",
            mapQuery = "geo:43.2643,-2.9234?q=Plaza+San+Agustin+2+Bilbao",
            description = when (language) {
                AppLanguage.EU -> "Errolda-altak, errolda-agiriak eta udal izapideak. Eskatu hitzordua 010 edo 944 010 010 telefonoetan."
                AppLanguage.EN -> "Padrón registration, address certificates, and city procedures. Book via 010 or 944 010 010."
                AppLanguage.FR -> "Inscription au Padrón, certificats de domicile et démarches municipales. RDV au 010 ou 944 010 010."
                else -> "Altas de empadronamiento, volantes y trámites municipales. Cita previa en 010 o 944 010 010."
            },
            appointmentRequired = true
        ),
        BilbaoResource(
            id = "res_osakidetza",
            name = "Osakidetza · Centro de Salud / Salud Responde",
            category = GuideCategory.HEALTH,
            district = "Todos los barrios de Bilbao",
            address = "Centro de Salud Bombero Etxaniz (Plaza Bombero Etxaniz, s/n, 48010) y ambulatorios de barrio",
            hours = when (language) {
                AppLanguage.EU -> "Anbulatorioak: 08:00–20:00 · Larrialdiak: 24 ordu"
                AppLanguage.EN -> "Clinics: 08:00–20:00 · Medical Advice / ER: 24h"
                AppLanguage.FR -> "Centres: 08h00–20h00 · Conseil médical / Urgences: 24h/24"
                else -> "Centros: 08:00–20:00 · Consejo Sanitario y Urgencias: 24h"
            },
            phone = "900203050",
            email = null,
            websiteUrl = "https://www.osakidetza.euskadi.eus",
            mapQuery = "geo:43.2584,-2.9369?q=Centro+de+Salud+Bombero+Etxaniz+Bilbao",
            description = when (language) {
                AppLanguage.EU -> "Euskal Osasun Zerbitzua: OTI txartela, familia-medikua, pediatria eta 24 orduko osasun aholkularitza."
                AppLanguage.EN -> "Basque Public Health Service: TIS health card, family doctor, pediatrics, and 24h health advice line."
                AppLanguage.FR -> "Service de Santé Basque : carte TIS, médecin traitant, pédiatrie et conseil médical 24h/24."
                else -> "Servicio Vasco de Salud: solicitud de tarjeta sanitaria (TIS), médico de cabecera y consejo sanitario 24h."
            },
            appointmentRequired = true
        ),
        BilbaoResource(
            id = "res_barik",
            name = "Consorcio de Transportes Bizkaia (Barik)",
            category = GuideCategory.TRANSPORT,
            district = "Abando / San Mamés / Casco Viejo",
            address = "Oficina San Mamés (Metro) / Plaza Moyúa / Casco Viejo (Unamuno)",
            hours = when (language) {
                AppLanguage.EU -> "Al-Or: 08:00–20:00 · Metro Bilbao bulegoak"
                AppLanguage.EN -> "Mon–Fri: 08:00–20:00 (Metro customer offices)"
                AppLanguage.FR -> "Lun–Ven: 08h00–20h00 (Bureaux Metro Bilbao)"
                else -> "Lun–Vie: 08:00–20:00 (Oficinas de atención Metro Bilbao)"
            },
            phone = "946855000",
            email = null,
            websiteUrl = "https://www.ctb.eus",
            mapQuery = "geo:43.2628,-2.9349?q=Metro+Moyua+Bilbao",
            description = when (language) {
                AppLanguage.EU -> "Barik txartel pertsonalizatua egiteko, gorabeherak konpontzeko eta Barik Giza bonifikazioak kontsultatzeko."
                AppLanguage.EN -> "Issue personalized Barik cards, resolve card issues, and request Barik Giza social discounts."
                AppLanguage.FR -> "Créer une carte Barik nominative et demander les tarifs sociaux Barik Giza."
                else -> "Emisión de Barik personalizada, resolución de incidencias y consulta de tarifas sociales Barik Giza."
            },
            appointmentRequired = false
        ),
        BilbaoResource(
            id = "res_biltzen",
            name = "Biltzen · Aholku-Sarea (Asesoría Jurídica)",
            category = GuideCategory.HOUSING_LEGAL,
            district = "Bilbao / Servicio Vasco",
            address = "Red Vasca de Asesoría Jurídica en Extranjería (atención en Bilbao)",
            hours = when (language) {
                AppLanguage.EU -> "Al-Or: 09:00–14:00 (aurretiko hitzorduarekin)"
                AppLanguage.EN -> "Mon–Fri: 09:00–14:00 (by appointment)"
                AppLanguage.FR -> "Lun–Ven: 09h00–14h00 (sur rendez-vous)"
                else -> "Lun–Vie: 09:00–14:00 (cita previa)"
            },
            phone = "944001809",
            email = "aholkusarea@biltzen.org",
            websiteUrl = "https://www.biltzen.org",
            mapQuery = "geo:43.2630,-2.9350?q=Biltzen+Bilbao",
            description = when (language) {
                AppLanguage.EU -> "Atzerritartasunari, egoitza-baimenei, errotze-prozesuei eta eskubideei buruzko doako aholkularitza juridikoa."
                AppLanguage.EN -> "Free specialized legal guidance on residency permits, arraigo, family reunification, and rights."
                AppLanguage.FR -> "Conseil juridique gratuit spécialisé en droit des étrangers, titres de séjour et regroupement familial."
                else -> "Asesoramiento jurídico gratuito especializado en extranjería, permisos de residencia, arraigo y derechos."
            },
            appointmentRequired = true
        ),
        BilbaoResource(
            id = "res_lanbide",
            name = "Lanbide · Servicio Vasco de Empleo (Mazarredo)",
            category = GuideCategory.WORK_SOCIAL,
            district = "Abando / Otros barrios",
            address = "Alameda Mazarredo, 39, 48009 Bilbao (también en Txurdinaga, San Inazio, Miribilla y Rekalde)",
            hours = when (language) {
                AppLanguage.EU -> "Al-Or: 08:30–14:00 (aurretiko hitzorduarekin)"
                AppLanguage.EN -> "Mon–Fri: 08:30–14:00 (appointment required)"
                AppLanguage.FR -> "Lun–Ven: 08h30–14h00 (sur rendez-vous)"
                else -> "Lun–Vie: 08:30–14:00 (con cita previa)"
            },
            phone = "945160600",
            email = null,
            websiteUrl = "https://www.lanbide.euskadi.eus",
            mapQuery = "geo:43.2661,-2.9317?q=Alameda+Mazarredo+39+Bilbao",
            description = when (language) {
                AppLanguage.EU -> "Enplegu-eskaera, doako lanbide-prestakuntza, lan-orientazioa eta DSBE (RGI) bezalako prestazioak."
                AppLanguage.EN -> "Job seeker registration, free vocational courses, career guidance, and RGI income support."
                AppLanguage.FR -> "Inscription demandeur d'emploi, formations gratuites, orientation et allocations (RGI)."
                else -> "Inscripción de demanda de empleo, cursos gratuitos de formación, orientación laboral y gestión de RGI."
            },
            appointmentRequired = true
        ),
        BilbaoResource(
            id = "res_cruz_roja",
            name = "Cruz Roja Bizkaia · Gurutze Gorria",
            category = GuideCategory.WORK_SOCIAL,
            district = "Abando (Junto a Ría / Zubizuri)",
            address = "C/ José María Olabarri, 6, 48001 Bilbao",
            hours = when (language) {
                AppLanguage.EU -> "Al-Or: 09:00–14:00 / 16:00–18:30"
                AppLanguage.EN -> "Mon–Fri: 09:00–14:00 / 16:00–18:30"
                AppLanguage.FR -> "Lun–Ven: 09h00–14h00 / 16h00–18h30"
                else -> "Lun–Vie: 09:00–14:00 / 16:00–18:30"
            },
            phone = "944231900",
            email = null,
            websiteUrl = "https://www.cruzroja.es",
            mapQuery = "geo:43.2618,-2.9271?q=Calle+Jose+Maria+Olabarri+6+Bilbao",
            description = when (language) {
                AppLanguage.EU -> "Lehen harrera, gizarte-laguntza, gaztelania klaseak, lan-orientazioa eta familia-laguntza."
                AppLanguage.EN -> "First reception, emergency social aid, Spanish classes, employment guidance, and family support."
                AppLanguage.FR -> "Premier accueil, aide sociale d'urgence, cours d'espagnol, emploi et soutien familial."
                else -> "Primera acogida, ayudas básicas, clases de castellano, orientación laboral y apoyo a familias y asilo."
            },
            appointmentRequired = true
        ),
        BilbaoResource(
            id = "res_cear",
            name = "CEAR Euskadi (Refugio y Asilo)",
            category = GuideCategory.HOUSING_LEGAL,
            district = "Uribarri / Campo Volantín",
            address = "C/ Cristo, 9 Bis (5º piso), 48007 Bilbao",
            hours = when (language) {
                AppLanguage.EU -> "Al-Og: 09:00–14:00 / 15:30–18:00 · Or: 09:00–14:00"
                AppLanguage.EN -> "Mon–Thu: 09:00–14:00 / 15:30–18:00 · Fri: 09:00–14:00"
                AppLanguage.FR -> "Lun–Jeu: 09h00–14h00 / 15h30–18h00 · Ven: 09h00–14h00"
                else -> "Lun–Jue: 09:00–14:00 / 15:30–18:00 · Vie: 09:00–14:00"
            },
            phone = "944248844",
            email = null,
            websiteUrl = "https://www.cear-euskadi.org",
            mapQuery = "geo:43.2667,-2.9225?q=Calle+Cristo+9+Bilbao",
            description = when (language) {
                AppLanguage.EU -> "Errefuxiatu eta asilo-eskatzaileentzako arreta juridikoa, gizarte-laguntza eta hizkuntza ikastaroak."
                AppLanguage.EN -> "Legal defense, social support, housing programs, and Spanish classes for asylum seekers and refugees."
                AppLanguage.FR -> "Accompagnement juridique, social et linguistique pour demandeurs d'asile et réfugiés."
                else -> "Defensa jurídica, acogida, atención social y clases de idioma para personas solicitantes de asilo y refugio."
            },
            appointmentRequired = true
        ),
        BilbaoResource(
            id = "res_caritas",
            name = "Cáritas Bizkaia",
            category = GuideCategory.WORK_SOCIAL,
            district = "Casco Viejo (La Ribera)",
            address = "C/ Ribera, 8, 48005 Bilbao",
            hours = when (language) {
                AppLanguage.EU -> "Al-Or: 09:00–14:00"
                AppLanguage.EN -> "Mon–Fri: 09:00–14:00"
                AppLanguage.FR -> "Lun–Ven: 09h00–14h00"
                else -> "Lun–Vie: 09:00–14:00"
            },
            phone = "944020099",
            email = null,
            websiteUrl = "https://www.caritasbi.org",
            mapQuery = "geo:43.2569,-2.9242?q=Calle+Ribera+8+Bilbao",
            description = when (language) {
                AppLanguage.EU -> "Oinarrizko beharretarako laguntza, gaztelania klaseak, ostatu-orientazioa eta lan-prestakuntza."
                AppLanguage.EN -> "Basic needs support, Spanish classes, housing orientation, and job training."
                AppLanguage.FR -> "Aide aux besoins essentiels, cours d'espagnol, orientation logement et emploi."
                else -> "Acompañamiento social, cobertura de necesidades básicas, clases de castellano y apoyo al empleo."
            },
            appointmentRequired = false
        )
    )

    fun getEmergencyContacts(language: AppLanguage): List<EmergencyContact> = listOf(
        EmergencyContact(
            id = "sos_112",
            number = "112",
            title = when (language) {
                AppLanguage.EU -> "Larrialdiak · SOS Deiak"
                AppLanguage.EN -> "General Emergencies (SOS Deiak)"
                AppLanguage.FR -> "Urgences Générales (SOS Deiak)"
                else -> "Emergencias · SOS Deiak"
            },
            subtitle = when (language) {
                AppLanguage.EU -> "Anbulantzia, suhiltzaileak, polizía. Itzultzailearekin."
                AppLanguage.EN -> "Ambulance, fire, police. Free multilingual support."
                AppLanguage.FR -> "Ambulance, pompiers, police. Assistance multilingue."
                else -> "Ambulancia, bomberos y policía. Atención en varios idiomas."
            },
            availability = "24h · Gratis / Doan",
            isUrgent = true
        ),
        EmergencyContact(
            id = "sos_violence",
            number = "900840111",
            title = when (language) {
                AppLanguage.EU -> "Indarkeria Matxistaren Aurka"
                AppLanguage.EN -> "Gender Violence Helpline (Euskadi)"
                AppLanguage.FR -> "Aide Violences Sexistes (Euskadi)"
                else -> "Atención Violencia Machista (Euskadi)"
            },
            subtitle = when (language) {
                AppLanguage.EU -> "Doakoa, konfidentziala eta ez du arrastorik uzten fakturan."
                AppLanguage.EN -> "Free, confidential 24h helpline in 50+ languages."
                AppLanguage.FR -> "Gratuit, confidentiel 24h/24, plus de 50 langues."
                else -> "Gratuito, confidencial y disponible en más de 50 idiomas."
            },
            availability = "24h · Gratis / Doan",
            isUrgent = true
        ),
        EmergencyContact(
            id = "sos_010",
            number = "010",
            title = when (language) {
                AppLanguage.EU -> "Bilboko Udala · Informazioa"
                AppLanguage.EN -> "Bilbao City Hall Info & Appointments"
                AppLanguage.FR -> "Mairie de Bilbao · Info & RDV"
                else -> "Ayuntamiento de Bilbao · Citas"
            },
            subtitle = when (language) {
                AppLanguage.EU -> "Errolda, gizarte zerbitzuak eta udal izapideak (kanpotik: 944 010 010)."
                AppLanguage.EN -> "Padrón, social services, and municipal appointments (from outside Bilbao: 944 010 010)."
                AppLanguage.FR -> "Padrón, services sociaux et rendez-vous (hors Bilbao : 944 010 010)."
                else -> "Padrón, servicios sociales y citas previas (desde fuera: 944 010 010)."
            },
            availability = "08:00–20:00",
            isUrgent = false
        ),
        EmergencyContact(
            id = "sos_health",
            number = "900203050",
            title = when (language) {
                AppLanguage.EU -> "Osakidetza · Osasun Aholkua"
                AppLanguage.EN -> "Osakidetza Medical Advice Line"
                AppLanguage.FR -> "Conseil Médical Osakidetza"
                else -> "Osakidetza · Consejo Sanitario"
            },
            subtitle = when (language) {
                AppLanguage.EU -> "Sintomei, medikamentuei edo osasun zentroei buruzko zalantzak."
                AppLanguage.EN -> "24/7 nurse and medical guidance on symptoms or clinics."
                AppLanguage.FR -> "Orientation médicale 24h/24 pour symptômes ou centres."
                else -> "Dudas médicas, síntomas, medicación o centro de urgencias cercano."
            },
            availability = "24h · Gratis / Doan",
            isUrgent = false
        ),
        EmergencyContact(
            id = "sos_092",
            number = "092",
            title = when (language) {
                AppLanguage.EU -> "Bilboko Udaltzaingoa"
                AppLanguage.EN -> "Bilbao Municipal Police"
                AppLanguage.FR -> "Police Municipale de Bilbao"
                else -> "Policía Municipal de Bilbao"
            },
            subtitle = when (language) {
                AppLanguage.EU -> "Hiri-segurtasuna, trafikoa eta galdutako objektuak."
                AppLanguage.EN -> "City safety, traffic incidents, and lost property."
                AppLanguage.FR -> "Sécurité urbaine, circulation et objets trouvés."
                else -> "Seguridad ciudadana en Bilbao, incidentes en la vía y objetos perdidos."
            },
            availability = "24h",
            isUrgent = false
        )
    )

    fun getUsefulPhrases(): List<UsefulPhrase> = listOf(
        UsefulPhrase(
            id = "ph_hello",
            situation = "Saludo / Agurra",
            spanish = "Hola, buenos días. Acabo de llegar a Bilbao.",
            euskera = "Kaixo, egun on. Bilbora iritsi berria naiz.",
            english = "Hello, good morning. I just arrived in Bilbao.",
            french = "Bonjour. Je viens d'arriver à Bilbao."
        ),
        UsefulPhrase(
            id = "ph_thanks",
            situation = "Cortesía / Adeitasuna",
            spanish = "Muchas gracias por su ayuda.",
            euskera = "Eskerrik asko zure laguntzagatik.",
            english = "Thank you very much for your help.",
            french = "Merci beaucoup pour votre aide."
        ),
        UsefulPhrase(
            id = "ph_padron",
            situation = "Padrón / Errolda",
            spanish = "Necesito cita para empadronarme en Bilbao, por favor.",
            euskera = "Bilbon erroldatzeko hitzordua behar dut, mesedez.",
            english = "I need an appointment to register my address in Bilbao, please.",
            french = "J'ai besoin d'un rendez-vous pour m'inscrire au Padrón, s'il vous plaît."
        ),
        UsefulPhrase(
            id = "ph_health",
            situation = "Salud / Osasuna",
            spanish = "Quiero solicitar mi tarjeta sanitaria y médico de familia.",
            euskera = "Nire osasun-txartela eta familia-medikua eskatu nahi ditut.",
            english = "I would like to apply for my health card and family doctor.",
            french = "Je voudrais demander ma carte de santé et un médecin traitant."
        ),
        UsefulPhrase(
            id = "ph_interpreter",
            situation = "Idioma / Hizkuntza",
            spanish = "¿Hablan más despacio o tienen servicio de intérprete, por favor?",
            euskera = "Astiroago hitz egin dezakezu edo itzultzailea duzue, mesedez?",
            english = "Could you speak more slowly, or do you have an interpreter?",
            french = "Pouvez-vous parler plus lentement ou avez-vous un interprète ?"
        ),
        UsefulPhrase(
            id = "ph_barik",
            situation = "Transporte / Garraioa",
            spanish = "¿Dónde puedo comprar y recargar la tarjeta Barik?",
            euskera = "Non erosi eta kargatu dezaket Barik txartela?",
            english = "Where can I buy and top up a Barik transport card?",
            french = "Où puis-je acheter et recharger la carte Barik ?"
        ),
        UsefulPhrase(
            id = "ph_help",
            situation = "Urgencia / Larrialdia",
            spanish = "Necesito ayuda urgente, por favor.",
            euskera = "Premiazko laguntza behar dut, mesedez.",
            english = "I need urgent help, please.",
            french = "J'ai besoin d'aide urgente, s'il vous plaît."
        ),
        UsefulPhrase(
            id = "ph_sorry",
            situation = "Disculpa / Barkamena",
            spanish = "Perdone, no entiendo bien todavía. ¿Me lo puede escribir?",
            euskera = "Barkatu, oraindik ez dut ondo ulertzen. Idatzi diezadakezu?",
            english = "Excuse me, I don't understand well yet. Could you write it down?",
            french = "Excusez-moi, je ne comprends pas encore bien. Pouvez-vous l'écrire ?"
        )
    )
}
