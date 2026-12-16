package fr.philou.calepinssiap;

/** Scènes d'ambiance hors ligne. Les légendes décrivent l'image sans reprendre le corrigé. */
enum OralImage {
    BAC("cours/ssiap_1_1_1.webp", "Flammes dans un bac d’exercice"),
    POUTRE("cours/ssiap_1_1_2.webp", "Coupe d’une poutre carbonisée en surface"),
    TOUR("cours/ssiap_1_2_1.webp", "Tour vitrée près d’un bâtiment bas"),
    ATRIUM("cours/ssiap_1_2_2.webp", "Hall sur deux niveaux sous une verrière"),
    FOURGON("cours/ssiap_1_2_3.webp", "Fourgon devant la façade d’un bâtiment"),
    PORTE("cours/ssiap_1_2_4.webp", "Porte à deux vantaux dans un couloir"),
    COULOIR("cours/ssiap_1_2_5.webp", "Couloir menant à une sortie vitrée"),
    TOIT("cours/ssiap_1_2_6.webp", "Ouverture vitrée en toiture"),
    BLOC("cours/ssiap_1_2_7.webp", "Bloc lumineux au-dessus d’une porte"),
    MATERIEL("cours/ssiap_1_2_8.webp", "Équipements rouges fixés au mur"),
    ARMOIRE("cours/ssiap_1_3_1.webp", "Armoires d’un local technique"),
    TETE("cours/ssiap_1_3_3.webp", "Gros plan sur une tête de sprinkleur"),
    COLONNE("cours/ssiap_1_3_4.webp", "Conduite et raccord dans un escalier"),
    TABLEAU("cours/ssiap_1_3_5.webp", "Afficheur et voyants sur un tableau"),
    EQUIPE("cours/ssiap_1_4_1.webp", "Trois agents réunis dans le hall"),
    REGISTRE("cours/ssiap_1_4_2.webp", "Agent qui écrit dans un registre"),
    POSTE("cours/ssiap_1_4_3.webp", "Poste de sécurité avec écrans"),
    RONDE("cours/ssiap_1_4_4.webp", "Agente près d’une zone de travaux"),
    EXTINCTEUR("cours/ssiap_1_4_5.webp", "Extincteur sur une aire d’exercice"),
    ACCUEIL("cours/ssiap_1_4_6.webp", "Rencontre entre un agent et un pompier"),
    GUIDE("cours/ssiap_1_4_7.webp", "Agent et groupe dans un hall"),
    VISITE("cours/ssiap_1_5_1.webp", "Groupe en visite sous une verrière"),
    DOUTE("cours/ssiap_1_5_2.webp", "Deux agents devant une porte fermée"),
    BRIEF("cours/ssiap_2_1_1.webp", "Équipe réunie autour d’un plan"),
    TUTORAT("cours/ssiap_2_1_2.webp", "Deux agents échangent autour d’une radio"),
    COURS("cours/ssiap_2_1_3.webp", "Formatrice devant un groupe en salle"),
    EVALUATION("cours/ssiap_2_1_5.webp", "Observateur avec une tablette pendant un exercice"),
    BILAN("cours/ssiap_2_1_6.webp", "Deux personnes discutent d’un graphique"),
    CONSIGNES("cours/ssiap_2_1_7.webp", "Agents devant un panneau d’affichage"),
    TECH("cours/ssiap_2_1_8.webp", "Échange avec un technicien devant une armoire"),
    DETECTEUR("cours/ssiap_2_2_1.webp", "Boîtier rond au plafond"),
    OUVERTE("cours/ssiap_2_2_2.webp", "Deux vantaux ouverts sur une circulation"),
    POMPE("cours/ssiap_2_2_3.webp", "Équipements et tuyaux d’un local de pompage"),
    ATELIER("cours/ssiap_2_3_1.webp", "Allée balisée dans un atelier"),
    RAMPE("cours/ssiap_2_3_2.webp", "Groupe devant une rampe d’accès"),
    PC("cours/ssiap_2_4_1.webp", "Cheffe d’équipe à la radio au poste central"),
    PLAN("cours/ssiap_2_4_2.webp", "Agent et pompier penchés sur un plan"),
    SOINS("encyclopedie/u.webp", "Chambre donnant sur un couloir de soins"),
    MAGASIN("encyclopedie/m.webp", "Rayons d’un magasin"),
    HOTEL("encyclopedie/o.webp", "Chambre d’hôtel"),
    CALE("pcs/cale.webp", "Objet en bois sous une porte"),
    ESCALIER("pcs/escalier.webp", "Deux personnes au pied d’un escalier"),
    ETAGE("pcs/etage.webp", "Fumées en haut d’une porte en étage"),
    FUMEE("pcs/fumee.webp", "Fumées entre les rayonnages d’une réserve"),
    ISSUE("pcs/issue.webp", "Cartons près d’une sortie"),
    NUIT("pcs/nuit.webp", "Circulation peu éclairée"),
    CARTE("pcs/plan.webp", "Agent et pompier devant un plan mural"),
    RADIO("pcs/radio.webp", "Agent avec une radio dans un hall"),
    RESERVE("pcs/reserve.webp", "Cartons sur des étagères"),
    APPEL("surete/appel.webp", "Agent au téléphone à son bureau"),
    ACCES("terrain/acces.webp", "Véhicules devant une entrée"),
    BIDONS("terrain/bidons.webp", "Récipients sur une étagère"),
    CADRAN("terrain/cadran.webp", "Gros plan sur un cadran"),
    CAPOT("terrain/capot.webp", "Boîtier au plafond avec protection rouge"),
    CHAISES("terrain/chaises.webp", "Salle avec des sièges dans l’allée"),
    CLES("terrain/cles.webp", "Deux trousseaux sur un plan"),
    CUISINE("terrain/cuisine.webp", "Dégagement visible dans une cuisine"),
    DEBRIEF("terrain/debrief.webp", "Deux personnes étudient un plan après un exercice"),
    DM("terrain/declencheur.webp", "Boîtier rouge mural"),
    FLASH("terrain/flash.webp", "Dispositif mural derrière des décorations"),
    GRILLE("terrain/grille.webp", "Grille murale partiellement masquée"),
    MEUBLE("terrain/meuble.webp", "Appareil derrière un meuble"),
    PALETTES("terrain/palettes.webp", "Palettes près d’une porte"),
    PAROI("terrain/paroi.webp", "Passage de câbles dans une paroi"),
    PEINTURE("terrain/peinture.webp", "Tête de sprinkleur avec des traces blanches"),
    GROUPE("terrain/rassemblement.webp", "Groupe réuni à l’extérieur du bâtiment"),
    RETOUR("terrain/retour.webp", "Discussion à l’entrée d’un bâtiment"),
    RIA("terrain/ria.webp", "Dévidoir mural et tuyau rouge"),
    STAND("terrain/stand.webp", "Cloison temporaire dans un hall"),
    STOCK("terrain/stockage.webp", "Rayonnages sous des canalisations");

    final String asset, description;
    OralImage(String asset, String description) {
        this.asset = asset;
        this.description = description;
    }

    // Même ordre que les cinq questions de chaque sujet dans OralAcademyPro.
    private static final OralImage[][] SINGLE = {
        {BAC, POUTRE, BAC, BAC, ATELIER}, // 0 · Le triangle du feu
        {CUISINE, BAC, BIDONS, ATELIER, ARMOIRE}, // 1 · Les classes de feu
        {BAC, POUTRE, BAC, BAC, PAROI}, // 2 · Les modes de propagation du feu
        {FUMEE, ETAGE, FUMEE, BAC, RADIO}, // 3 · Les dangers des fumées
        {ATRIUM, RONDE, ATRIUM, COULOIR, VISITE}, // 4 · Les principes de sécurité en ERP
        {TOUR, COULOIR, PLAN, TOUR, RONDE}, // 5 · Les principes de sécurité en IGH
        {ATRIUM, VISITE, MAGASIN, HOTEL, CHAISES}, // 6 · Le classement des ERP
        {TOUR, TOUR, TOUR, TOUR, ATRIUM}, // 7 · Le classement des IGH
        {RESERVE, BIDONS, PORTE, CALE, PAROI}, // 8 · Les locaux à risques
        {FOURGON, ACCUEIL, ACCES, ACCES, RONDE}, // 9 · L'accessibilité des secours
        {ATRIUM, FUMEE, ATRIUM, COULOIR, PORTE}, // 10 · Le principe du désenfumage
        {ATRIUM, TOIT, ATRIUM, TOIT, TOIT}, // 11 · Le désenfumage naturel
        {GRILLE, GRILLE, GRILLE, ATELIER, TABLEAU}, // 12 · Le désenfumage mécanique
        {COLONNE, COLONNE, COLONNE, PORTE, OUVERTE}, // 13 · Le désenfumage des escaliers
        {COULOIR, OUVERTE, COULOIR, GRILLE, COULOIR}, // 14 · Le désenfumage des circulations
        {GRILLE, GRILLE, PLAN, TABLEAU, TECH}, // 15 · Les volets de désenfumage
        {PAROI, PAROI, TECH, GRILLE, TABLEAU}, // 16 · Les clapets coupe-feu
        {PORTE, PAROI, COULOIR, CALE, ETAGE}, // 17 · Le compartimentage
        {POUTRE, POUTRE, BAC, BAC, POUTRE}, // 18 · La réaction au feu
        {PORTE, POUTRE, PAROI, PORTE, OUVERTE}, // 19 · La résistance au feu
        {GUIDE, GROUPE, ISSUE, GROUPE, RETOUR}, // 20 · Les principes de l'évacuation
        {CHAISES, PORTE, COULOIR, RONDE, PALETTES}, // 21 · Les dégagements
        {OUVERTE, PORTE, COULOIR, ATRIUM, PORTE}, // 22 · Les unités de passage
        {COULOIR, STAND, PORTE, ISSUE, REGISTRE}, // 23 · Les issues de secours
        {GROUPE, GUIDE, COULOIR, RADIO, BRIEF}, // 24 · Les guides et serre-files
        {NUIT, BLOC, COULOIR, BLOC, STAND}, // 25 · L'éclairage de sécurité
        {BLOC, BLOC, NUIT, BLOC, TECH}, // 26 · Les BAES et BAEH
        {SOINS, COULOIR, SOINS, SOINS, CONSIGNES}, // 27 · Le transfert horizontal en type U
        {TOUR, TOUR, COLONNE, PC, PLAN}, // 28 · La mise en sécurité en IGH
        {ESCALIER, RAMPE, ESCALIER, BRIEF, RAMPE}, // 29 · Les espaces d'attente sécurisés
        {TABLEAU, POSTE, PC, TABLEAU, CONSIGNES}, // 30 · Les principes du SSI
        {TABLEAU, POSTE, TABLEAU, CONSIGNES, TABLEAU}, // 31 · Les cinq catégories de SSI
        {TABLEAU, POSTE, DETECTEUR, DM, TABLEAU}, // 32 · Le SDI
        {TABLEAU, TABLEAU, PORTE, ATRIUM, TABLEAU}, // 33 · Le SMSI
        {TABLEAU, TABLEAU, PC, POSTE, TABLEAU}, // 34 · Le CMSI
        {OUVERTE, TECH, POSTE, PORTE, TABLEAU}, // 35 · Les DAS
        {DETECTEUR, DETECTEUR, BAC, ATELIER, CAPOT}, // 36 · Les détecteurs automatiques
        {DM, DM, ATRIUM, COULOIR, TECH}, // 37 · Les déclencheurs manuels
        {FLASH, POSTE, ATRIUM, FLASH, PC}, // 38 · Les équipements d'alarme
        {BRIEF, PLAN, PLAN, PLAN, TABLEAU}, // 39 · Les zones du SSI
        {POSTE, COULOIR, ACCUEIL, EQUIPE, VISITE}, // 40 · Les moyens de secours
        {EXTINCTEUR, EXTINCTEUR, MATERIEL, CADRAN, MEUBLE}, // 41 · Les extincteurs
        {EXTINCTEUR, BAC, ARMOIRE, EXTINCTEUR, CUISINE}, // 42 · Les agents extincteurs
        {RIA, MATERIEL, RIA, RIA, POSTE}, // 43 · Les RIA
        {COLONNE, COLONNE, COLONNE, MATERIEL, COLONNE}, // 44 · Les colonnes sèches
        {POMPE, COLONNE, COLONNE, POMPE, TOUR}, // 45 · Les colonnes en charge
        {TETE, TETE, TETE, STOCK, PEINTURE}, // 46 · Les sprinkleurs
        {ARMOIRE, FLASH, ARMOIRE, CONSIGNES, TECH}, // 47 · L'extinction automatique à gaz
        {TECH, POMPE, BAC, ATELIER, TECH}, // 48 · L'extinction par brouillard d'eau
        {CARTE, PLAN, CLES, REGISTRE, PC}, // 49 · Les dispositifs facilitant l'intervention des secours
        {BAC, COURS, BAC, EXTINCTEUR, EVALUATION}, // 50 · Organiser un exercice sur bac à feu
        {EXTINCTEUR, MATERIEL, COURS, EXTINCTEUR, EVALUATION}, // 51 · Former à l'utilisation des extincteurs
        {RIA, RIA, RIA, MATERIEL, BRIEF}, // 52 · Former à l'utilisation du RIA
        {BAC, ATELIER, BRIEF, CADRAN, EXTINCTEUR}, // 53 · Sécuriser une aire d'exercice incendie
        {BILAN, BRIEF, EVALUATION, TUTORAT, DEBRIEF}, // 54 · Évaluer les agents après un exercice
        {FUMEE, ETAGE, RADIO, POSTE, FUMEE}, // 55 · La conduite à tenir face à un départ de feu
        {DOUTE, RADIO, DOUTE, PC, ETAGE}, // 56 · La reconnaissance et la levée de doute
        {PC, FLASH, ACCUEIL, CARTE, APPEL}, // 57 · L'alarme et l'alerte
        {ACCUEIL, FOURGON, PLAN, ACCUEIL, CARTE}, // 58 · L'accueil des sapeurs-pompiers
        {COURS, EVALUATION, TUTORAT, COURS, DEBRIEF}, // 59 · La formation des agents SSIAP 1
    };

    // Même ordre que OralExam.MULTI. Deux questions peuvent relever du même sujet.
    private static final OralImage[] MULTIPLE = {
        BAC, ATELIER, BAC, FUMEE, ATRIUM, VISITE, ATRIUM, COULOIR, ATRIUM, GRILLE, COLONNE,
        COULOIR, PORTE, OUVERTE, BRIEF, NUIT, SOINS, TABLEAU, POSTE, TABLEAU,
        DETECTEUR, PLAN, ATRIUM, EXTINCTEUR, RIA, COLONNE, TETE, BAC, APPEL, COURS,
    };

    static OralImage forItem(OralExam.Item item) {
        if (item.id >= OralQuiz.COUNT) return MULTIPLE[item.id - OralQuiz.COUNT];
        return SINGLE[item.subject][item.id % 5];
    }
}
