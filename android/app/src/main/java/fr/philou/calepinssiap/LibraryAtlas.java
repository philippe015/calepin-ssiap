package fr.philou.calepinssiap;

import java.util.*;

/** A single offline scene may illustrate several related concepts. Sheet IDs remain stable. */
final class LibraryAtlas {
    static final String GN1="https://www.legifrance.gouv.fr/codes/article_lc/LEGIARTI000045143487";
    static final class Scene {
        final String asset,question,explanation,code,place;
        Scene(String asset,String question,String explanation,String code,String place){
            this.asset=asset;this.question=question;this.explanation=explanation;
            this.code=code;this.place=place;
        }
    }
    private static final Map<String,Scene> index=new HashMap<>();
    private static final List<Scene> places=new ArrayList<>();
    static Scene forId(String id){return index.get(id);}
    static int count(){return index.size();}
    static List<Scene> quiz(){
        List<Scene> order=new ArrayList<>(places);
        Collections.shuffle(order);
        return order;
    }
    static List<Scene> choices(Scene current){
        List<Scene> options=quiz();
        options.remove(current);
        List<Scene> result=new ArrayList<>(options.subList(0,2));
        result.add(current);
        Collections.shuffle(result);
        return result;
    }
    private static void add(String file,String question,String correction,String code,String place,String ids){
        Scene scene=new Scene(file,question,correction,code,place);
        if(!code.isEmpty()) places.add(scene);
        for(String id:ids.split(" ")){
            if(index.put(id,scene)!=null)throw new IllegalStateException(id);
        }
    }
    static {
        add("cours/ssiap_1_1_1.webp",
            "Quelles observations distinguer dans ce bac d’exercice ?",
            "Le bois, les flammes et les fumées sont visibles. La photo ne renseigne ni sur la température ni sur la composition des gaz.",
            "","","triangle classes-feu combustible comburant brandons ke-inflammation-eclair ke-auto-inflammation ke-ultra-combustion-vive");
        add("cours/ssiap_1_1_2.webp",
            "La poutre présente-t-elle un aspect uniforme ?",
            "Une partie est noircie et une autre conserve la couleur du bois. Cet aspect ne permet pas de chiffrer sa résistance.",
            "","","reaction conduction reaction-euroclasses resistance-rei ke-pyrolyse ke-inertie ke-ultra-materiaux-composites ke-ultra-revetement-modifie");
        add("cours/ssiap_1_2_1.webp",
            "Peut-on donner la classe de la tour en comptant les fenêtres ?",
            "Non. Il manque notamment la hauteur de référence et les usages du bâtiment.",
            "","","igh-def igh-types ke-igh-z ke-erp-isolement ke-igh-evac-phase ke-ultra-limite-propriete");
        add("cours/ssiap_1_2_2.webp",
            "Quels repères partager avec un collègue situé de l’autre côté du hall ?",
            "Le niveau, le côté de la galerie et un point fixe visible depuis les deux positions réduisent les ambiguïtés.",
            "","","erp-def za erp-groupe ke-ecran-cantonnement ke-groupement-erp ke-ultra-niveau-entresol ke-ultra-locaux-partages");
        add("cours/ssiap_1_2_3.webp",
            "Quels repères distinguer pour décrire cet accès ?",
            "Préciser la façade, l’entrée et la position du véhicule. L’image seule ne donne pas les dimensions de la voie.",
            "","","acces-secours ke-erp-facade ke-erp-baie ke-ultra-travaux-facade");
        add("cours/ssiap_1_2_4.webp",
            "Combien de vantaux et de bras voit-on ?",
            "La porte présente deux vantaux avec leurs bras en partie haute. La photo ne montre pas la séquence de fermeture.",
            "","","das compartimentage igh-compartiment ke-ferme-porte ke-selecteur ke-recoupement");
        add("cours/ssiap_1_2_5.webp",
            "Quel repère fixe citer pour décrire ce passage ?",
            "La porte vitrée au fond du couloir est un repère. Ajouter le niveau et le secteur pour lever l’ambiguïté.",
            "","","serre-file ke-erp-degagement-accessoire ke-erp-cul-de-sac");
        add("cours/ssiap_1_2_6.webp",
            "Que voit-on au-dessus du hall ?",
            "Un ouvrant en toiture et son mécanisme. Sa position sur l’image ne démontre ni sa commande ni le fonctionnement de l’ensemble.",
            "","","desenfumage df-principe df-naturel df-escalier ke-amen-air ke-df-exutoire ke-df-ouvrant ke-df-balancement");
        add("cours/ssiap_1_2_7.webp",
            "Où se trouve le bloc lumineux ?",
            "Au-dessus de la porte. L’éclairement visible ne permet pas de connaître son autonomie.",
            "","","eclairage baes-baeh ke-eclairage-test ke-igh-signalisation");
        add("cours/ssiap_1_2_8.webp",
            "Quels équipements distincts voyez-vous ?",
            "Un dévidoir avec tuyau et un appareil portatif. Leurs formes et leurs supports sont différents.",
            "","","ria ms1-familles ke-ultra-ria-orientation ke-ultra-moyen-secours-inventaire");
        add("cours/ssiap_1_3_1.webp",
            "Quelles informations manquent pour identifier une armoire précise ?",
            "Le local, le numéro du coffret et le repère du circuit. La couleur du pictogramme ne suffit pas.",
            "","","alimentation aes erp-locaux-risques extinction-gaz ke-isolateur ke-habilitation ke-gaz-protection ke-erp-local-technique ke-ultra-defaut-secteur ke-ultra-defaut-batterie ke-ultra-defaut-terre ke-ultra-bus-communication");
        add("cours/ssiap_1_3_2.webp",
            "Comment distinguer les deux appareils lors d’un signalement ?",
            "Donner le niveau, la batterie d’ascenseurs et le numéro de cabine s’il est connu. Une porte fermée ne situe pas la cabine.",
            "","","ascenseur-incendie ke-ascenseur-interphone");
        add("cours/ssiap_1_3_3.webp",
            "Où se situe l’ampoule par rapport au déflecteur ?",
            "L’ampoule se trouve dans le corps de la tête, à proximité de la petite pièce métallique qui répartit l’eau. La référence complète reste à vérifier.",
            "","","sprinkleur sprinkleur-tete ke-sprinkleur-type ke-ultra-sprinkleur-gel");
        add("cours/ssiap_1_3_4.webp",
            "Que voit-on au débouché du raccord ?",
            "Un bouchon sur une prise reliée à la canalisation verticale. Son aspect ne renseigne pas sur la présence d’eau dans la colonne.",
            "","","colonne-seche colonne-humide colonne-comparatif ke-colonne-bouchon ke-colonne-signal");
        add("cours/ssiap_1_3_5.webp",
            "Quels éléments du tableau distinguer avant de décrire un événement fictif ?",
            "L’afficheur présente le message, les voyants donnent des indications et les boutons sont des commandes. Pour l’exercice, relever le libellé et le repère de zone.",
            "","","ssi ssi-cat ssi-a-b ecs cmsi ue us ucmc etat-veille igh-ssi-a alarme-restreinte-pc ke-adressage ke-report-deporte ke-alarme-multiple ke-ssi-liaison ke-ultra-journal-ssi ke-ultra-point-hors-service ke-ultra-etat-test ke-ultra-dispositif-sonore ke-ultra-commande-locale ke-ultra-accumulation-defauts ke-ultra-adresse-inconnue ke-ultra-interface-constructeur");
        add("cours/ssiap_1_4_1.webp",
            "Que manque-t-il pour comprendre la répartition des rôles ?",
            "L’image montre trois agents. Elle ne précise ni le chef de l’équipe, ni la tâche confiée à chacun.",
            "","","agent");
        add("cours/ssiap_1_4_2.webp",
            "Quelles précisions rendent une note utile à la relève ?",
            "Une heure, un lieu, un fait attribué à sa source et ce qui reste à confirmer. Distinguer une action demandée d’une action achevée.",
            "","","registre-igh registre-erp main-courante suivi-ctrl ke-releve-non-cloture ke-indispo-registre ke-crise-journal ke-ultra-historique-maintenance ke-ultra-documentation-igh");
        add("cours/ssiap_1_4_3.webp",
            "Les écrans suffisent-ils à établir la présence de quelqu’un dans un local ?",
            "Il manque le point de vue, la date et l’heure des images. Distinguer la zone affichée du lieu réellement observé.",
            "","","erp-type-w pc ke-photos-confidentialite ke-pc-uae ke-pc-gtc ke-ultra-defaut-reseau ke-ultra-pc-interruption");
        add("cours/ssiap_1_4_4.webp",
            "Quel repère aide à situer le chantier pendant la ronde ?",
            "La limite matérialisée par les barrières. Préciser de quel côté se trouvent le matériel et le passage.",
            "","","ronde ke-ronde-non-realisee ke-ultra-ronde-travaux");
        add("cours/ssiap_1_4_5.webp",
            "Que pouvez-vous décrire sans lire le marquage ?",
            "La position de l’appareil, sa poignée et son flexible. La couleur du corps ne suffit pas à identifier son contenu ou ses performances.",
            "","","extincteurs extincteur-eau extincteur-mousse extincteur-co2 extincteur-poudre ke-ext-marquage ke-ext-scellage ke-ext-etiquette ke-ext-eau-additif ke-ext-co2-tromblon ke-ext-masse ke-ultra-extincteur-identite ke-ultra-extincteur-corrosion ke-ultra-extincteur-tuyau ke-ultra-extincteur-consigne");
        add("cours/ssiap_1_4_6.webp",
            "Quelle ambiguïté peut présenter le mot « entrée » ?",
            "Un site peut en avoir plusieurs. Le nom de la voie et le repère du portail distinguent le point d’accueil choisi pour l’exercice.",
            "","","accueil ke-ultra-accueil-intervenant");
        add("cours/ssiap_1_4_7.webp",
            "Le geste de l’agent prouve-t-il que les occupants ont compris ?",
            "Non. Une personne peut reformuler la direction indiquée avec ses propres mots pour vérifier la compréhension.",
            "","","evacuation guide-file alarme-generale-pc ke-ultra-evac-info-partielle");
        add("cours/ssiap_1_5_1.webp",
            "Où porter le regard pour décrire le volume ?",
            "Comparer le niveau occupé par le groupe, la hauteur du hall et la verrière. La technique de détection ne se déduit pas de cette vue.",
            "","","ke-detecteur-lineaire ke-aspiration");
        add("cours/ssiap_1_5_2.webp",
            "Que peut-on affirmer sur ce binôme ?",
            "Deux agents se concertent devant une porte. La photo ne prouve ni le contenu de leur échange ni la réception du message par le PC.",
            "","","levee-doute rel-equip ke-limite-reconnaissance");
        add("cours/ssiap_2_1_1.webp",
            "Quelles précisions ajouter à la distribution des tâches ?",
            "Pour chaque emplacement du plan, associer une personne, une période et le retour attendu. Une case vide reste à expliquer.",
            "","","chef prise-service objectifs planning-equipe management-delegation management-recrutement ke-briefing ke-absence-imprevue ke-charge-travail ke-planning-relief ke-crise-ressources ke-ultra-cas-fictif");
        add("cours/ssiap_2_1_2.webp",
            "Comment vérifier qu’une explication a été comprise ?",
            "Demander à la personne de décrire la tâche avec ses propres mots, puis comparer sa réponse à l’objectif annoncé.",
            "","","accueil-agent management-motivation ke-formation-erreur ke-management-feedback ke-ultra-question-ouverte ke-ultra-question-reformulee ke-ultra-formation-pair");
        add("cours/ssiap_2_1_3.webp",
            "Quelle question poser au groupe à partir du matériel présenté ?",
            "« Quels indices pouvez-vous relever sur cet appareil ? » Inviter ensuite un participant à expliquer son choix.",
            "","","pedagogie management-cours-objectif ke-formation-prerequis ke-formation-demonstration ke-pedagogie-diagnostic ke-ultra-exemple-contre ke-ultra-progression-cours ke-ultra-supports-lisibles ke-ultra-exercice-pause");
        add("cours/ssiap_2_1_4.webp",
            "Comment décrire la scène sans attribuer d’intentions ?",
            "Distinguer ce que chacun a dit ou fait de l’interprétation du désaccord. Une expression du visage ne suffit pas.",
            "","","conflit ke-conflit-trace ke-conflit-cadre");
        add("cours/ssiap_2_1_5.webp",
            "Quel critère pourrait figurer sur la grille ?",
            "« Le participant cite le lieu dans son message » est observable. « Le participant semble à l’aise » dépend davantage de l’évaluateur.",
            "","","evaluation ke-matrice-competences ke-evaluation-critere ke-evaluation-remediation ke-eval-indicateur ke-ultra-objectif-mesurable ke-ultra-exercice-criteres ke-ultra-evaluation-differee ke-ultra-correction-argumentee");
        add("cours/ssiap_2_1_6.webp",
            "Que faudrait-il connaître avant de comparer deux chiffres du bilan ?",
            "La période, l’unité et le nombre total de cas. Deux groupes de tailles différentes ne se comparent pas sur un total isolé.",
            "","","rapport ke-pedagogie-synthese");
        add("cours/ssiap_2_1_7.webp",
            "Deux agents lisent la même affiche. Est-elle actuelle ?",
            "Il faut encore en vérifier la version, la date et le champ d’application. Le simple affichage ne donne pas cette garantie.",
            "","","regles-particulieres consignes ke-consigne-version ke-consigne-controle");
        add("cours/ssiap_2_1_8.webp",
            "Que garder de cet échange pour la relève ?",
            "Le repère de l’équipement, le constat, l’interlocuteur, l’état de la demande et le retour restant à obtenir.",
            "","","rearmement incident-tech mesures-compensatoires ke-consignation-electrique ke-df-coffret ke-df-rearmement ke-incident-retablissement ke-ultra-identification-coffret ke-ultra-retour-anomalie");
        add("cours/ssiap_2_1_9.webp",
            "Un document tenu en main prouve-t-il que le chantier est autorisé ?",
            "Non. Pour l’exercice, rapprocher l’opération décrite, le lieu et la période du document applicable.",
            "","","permis-feu management-permis ke-accueil-prestataire ke-ronde-fin-travaux ke-ultra-dossier-travaux ke-ultra-risque-residuel");
        add("cours/ssiap_2_2_1.webp",
            "Quels détails sont visibles au plafond ?",
            "Le boîtier, ses ouvertures et un repère lumineux. La technologie exacte du détecteur reste à identifier dans la documentation.",
            "","","sdi da ke-detecteur-optique ke-detecteur-thermique");
        add("cours/ssiap_2_2_2.webp",
            "Que révèle la position des deux portes ?",
            "Les deux vantaux sont ouverts au moment de la scène. L’image ne démontre ni leur mode de maintien ni leur fermeture effective.",
            "","","smsi zc-zf df-surpression ke-ventouse ke-contact-position ke-igh-sas ke-ultra-retour-position");
        add("cours/ssiap_2_2_3.webp",
            "Quels éléments du local peut-on localiser visuellement ?",
            "Les tuyauteries, les cadrans et le groupe de pompage. Un cadran isolé ne résume pas l’état de tout le réseau.",
            "","","brouillard-eau ke-sprinkleur-poste ke-sprinkleur-pompe ke-reserve-eau ke-sprinkleur-vannes ke-sprinkleur-alarme");
        add("cours/ssiap_2_3_1.webp",
            "Quels espaces le tracé au sol distingue-t-il ?",
            "Le marquage matérialise des limites dans l’atelier. Comparer les circulations observées aux zones définies sur le plan.",
            "","","code-travail-feu ke-ultra-rangement-outillage");
        add("cours/ssiap_2_3_2.webp",
            "Quels détails décrivent l’approche du bâtiment ?",
            "La rampe, les mains courantes et le seuil donnent des repères. Une photo en perspective ne suffit pas pour en mesurer la pente.",
            "","","commission ke-commission-observation ke-visite-ecart ke-ultra-controle-exploitation");
        add("cours/ssiap_2_4_1.webp",
            "Quels rôles voit-on au poste ?",
            "Une personne communique à la radio pendant qu’une autre observe les écrans. Un échange oral et un événement affiché peuvent avoir des heures différentes.",
            "","","alarme message crise-pc igh-service management-priorites ke-igh-liaison ke-appel-muet ke-pc-appel-interne ke-hierarchie-priorite ke-ultra-pc-source-message ke-ultra-pc-information-double");
        add("cours/ssiap_2_4_2.webp",
            "Que faut-il préciser en montrant un point du plan ?",
            "Nommer le bâtiment, le niveau et un accès repérable. Confirmer que les deux interlocuteurs lisent le même niveau.",
            "","","plan-intervention bilan-secours ke-secours-accueil-plan");
        add("terrain/acces.webp",
            "Qu’est-ce qui a changé sur cette voie ?",
            "Une fourgonnette occupe une partie du passage. Préciser le côté et un repère de façade pour localiser le véhicule.",
            "","","ke-ultra-secours-acces-change");
        add("pcs/accueil.webp",
            "Quelles informations de localisation manquent au PC ?",
            "Le hall est visible. Son nom, le niveau et le point de rencontre restent à préciser. La posture de la personne ne permet aucun diagnostic.",
            "","","ke-victime-localisation");
        add("terrain/bagages.webp",
            "Que voit-on à l’approche de la rampe ?",
            "Des bagages sont posés près du passage. Leur propriétaire et la durée du dépôt sont inconnus.",
            "","","ke-ultra-ronde-objet");
        add("terrain/bidons.webp",
            "Peut-on identifier les produits par leur couleur ?",
            "Aucune étiquette lisible ne permet ici de nommer le contenu. Garder la mention « produit inconnu » dans la description de l’image.",
            "","","atex ke-fds ke-stock-incompatible ke-ultra-contenants-abimes ke-ultra-produit-inconnu");
        add("pcs/bureau.webp",
            "Quel élément de signalement repère-t-on dans les bureaux ?",
            "Un boîtier de déclenchement manuel est visible. Son emplacement doit être distingué de l’origine éventuelle d’un incident.",
            "","","dm");
        add("terrain/cable.webp",
            "Où se trouve la dégradation apparente ?",
            "Elle est visible sur la gaine du câble au sol. La photo ne renseigne pas sur son état électrique.",
            "","","risque-electrique ke-multiprise ke-surcharge-cables");
        add("terrain/cadran.webp",
            "Que montre ce cadran et que laisse-t-il inconnu ?",
            "La position de l’aiguille est visible. La photo ne permet pas de confirmer l’état complet de l’extincteur ni la date de contrôle.",
            "","","controle-visuel-ext ke-ext-manometre");
        add("pcs/cale.webp",
            "Quel objet attire l’attention au pied de la porte ?",
            "Une cale occupe le bas du vantail. Le motif, la durée de sa présence et la fonction exacte de la porte restent à préciser.",
            "","","portes ke-ultra-sas-usage");
        add("terrain/capot.webp",
            "Quel détail contraste avec le plafond ?",
            "Un élément rouge recouvre une partie du détecteur. L’image ne dit pas si des travaux sont encore en cours.",
            "","","ke-faux-plafond ke-film-protection ke-ultra-detecteur-protection");
        add("terrain/chaises.webp",
            "Combien de sièges occupent l’allée centrale ?",
            "Trois chaises sont placées entre les rangées. Cette disposition est à comparer au plan de salle.",
            "","","erp-up ke-ultra-configuration-salle");
        add("pcs/chantier.webp",
            "Peut-on identifier l’origine du dégagement visible ?",
            "La scène montre un voile dans une zone en travaux. Attribuer ce voile à un outil précis sans autre information serait une hypothèse.",
            "","","ke-poussieres ke-chantier-poussiere");
        add("terrain/chargeur.webp",
            "Que décrire sans attribuer de cause ?",
            "Des traces brunes sont visibles sur le boîtier. Leur présence ne permet pas de dater le dommage ni d’établir l’état d’une batterie.",
            "","","ke-lithium-emballement ke-lithium-charge ke-lithium-dommage ke-ultra-chargeurs-inadaptes ke-ultra-zone-recharge-ventil");
        add("terrain/choc.webp",
            "Le véhicule visible est-il forcément responsable du choc ?",
            "La protection métallique est déformée et un engin est proche. Aucune chronologie n’est établie par cette image.",
            "","","ke-ultra-sprinkleur-choc");
        add("terrain/cinema.webp",
            "Que faut-il distinguer pour décrire la salle ?",
            "Rangées de fauteuils, gradins et allées. L’effectif autorisé ne se déduit pas de cette vue partielle.",
            "","","erp-cat erp-type-l");
        add("terrain/cles.webp",
            "Qu’est-ce qui risque de créer une confusion ?",
            "Deux trousseaux se ressemblent. Seuls leurs repères et l’inventaire permettent de les attribuer.",
            "","","ke-acces-badge");
        add("terrain/concert.webp",
            "Comment décrire le passage près de la scène ?",
            "Il se situe entre des barrières et des installations temporaires. Vérifier la configuration prévue pour cet événement.",
            "","","erp-type-p ke-ultra-effectif-evenement");
        add("terrain/cuisine.webp",
            "La couleur du dégagement permet-elle d’en établir la nature ?",
            "Un dégagement blanc est visible au-dessus d’une machine. Une photo seule ne permet pas de conclure à de la vapeur inoffensive.",
            "","","huiles-cuisson extincteur-f ke-fuite-gaz ke-ultra-filtre-encrasse");
        add("terrain/debrief.webp",
            "Que noter sur le plan au retour d’exercice ?",
            "Relier un fait daté au point précis où il a été observé. Ajouter le responsable du suivi et l’échéance retenue.",
            "","","retex ke-retex-action ke-ultra-retour-collectif");
        add("terrain/ecrit.webp",
            "Quel support complète l’échange oral ?",
            "L’agente présente un carnet. La personne peut y lire un message et préciser ce qu’elle a compris.",
            "","","ke-esa-communication ke-sensibilisation-accessible ke-ultra-formation-accessibilite");
        add("pcs/escalier.webp",
            "Quel renseignement manque pour localiser cette personne ?",
            "Préciser le niveau et le repère de l’escalier. Les besoins de la personne se recueillent auprès d’elle.",
            "","","esa handicap-evac");
        add("pcs/etage.webp",
            "Quel constat peut-on transmettre sans extrapoler ?",
            "Un dégagement est visible en partie haute de la porte. L’image ne permet pas de connaître la situation derrière celle-ci.",
            "","","convection ke-fumee-stratification ke-ultra-opacite-fumees");
        add("terrain/flash.webp",
            "Quel élément gêne la visibilité du dispositif ?",
            "Les décorations passent devant le diffuseur. Un cliché ne permet pas de conclure sur son fonctionnement.",
            "","","ke-diffuseur-visuel ke-ultra-diffuseur-obstacle");
        add("pcs/fumee.webp",
            "Que voit-on entre les rayonnages ?",
            "Un dégagement de fumée. Ni la cause ni la toxicité ne se déterminent à partir de sa seule couleur.",
            "","","fumees co-fumees ke-combustion-incomplete ke-ultra-feu-couvant ke-ultra-irritation-fumees");
        add("terrain/grille.webp",
            "Qu’est-ce qui recouvre une partie de la grille ?",
            "Une feuille en masque une partie. Préciser la position de la grille et vérifier sa fonction sur les documents du site.",
            "","","clapet df-mecanique df-volet ke-bouche-df ke-df-conduit ke-df-ventilateur");
        add("terrain/horloges.webp",
            "Comment rapprocher deux événements si les horloges diffèrent ?",
            "Conserver l’heure de chaque source et noter l’écart observé avant de reconstruire la chronologie.",
            "","","ke-chrono-evenement ke-ultra-horloge-ssi ke-ultra-pc-journal-heure ke-ultra-temps-pedagogique");
        add("terrain/hydrant.webp",
            "Quels repères permettent de situer l’obstacle ?",
            "La position du camion par rapport au poteau et le nom du quai permettent un signalement précis.",
            "","","poteaux-bouches ke-deci-acces ke-secours-plan-eau ke-ultra-source-eau-accès ke-ultra-point-eau-reperage");
        add("pcs/issue.webp",
            "Qu’est-ce qui réduit le passage devant la porte ?",
            "Des cartons occupent l’approche de la sortie. Leur nombre ou la largeur disponible ne doivent pas être inventés.",
            "","","ke-erp-porte-issue");
        add("terrain/linge.webp",
            "Quel indice rechercher dans les rondes précédentes ?",
            "Le même chariot a-t-il déjà été décrit à cet endroit et au même horaire ? Croiser les comptes rendus avant de parler de récurrence.",
            "","","anomalie ke-ronde-ecart-recurrent");
        add("terrain/meuble.webp",
            "Qu’est-ce qui masque une partie de l’appareil ?",
            "Une armoire se trouve devant l’extincteur. Distinguer sa présence de sa visibilité et de son accessibilité.",
            "","","ke-moyen-indispo ke-ext-fixation ke-ultra-extincteur-remplacement ke-ultra-moyen-secours-transfert");
        add("terrain/musee.webp",
            "Quel support utilisent les visiteurs ?",
            "Les audioguides donnent un indice sur la visite. La photo seule ne permet pas de déduire le classement officiel du bâtiment.",
            "","","erp-type-y");
        add("pcs/nuit.webp",
            "La faible luminosité prouve-t-elle une panne générale ?",
            "Seule cette circulation est visible. Décrire le tronçon observé et distinguer le constat de l’hypothèse technique.",
            "","","ke-ultra-ronde-eclairage");
        add("terrain/palettes.webp",
            "Quels éléments fixes permettent de situer le dépôt ?",
            "La double porte et son environnement identifient le secteur où se trouvent les palettes.",
            "","","ke-dechets ke-ultra-stockage-temporaire");
        add("terrain/paroi.webp",
            "Où observe-t-on une discontinuité de la paroi ?",
            "Des câbles traversent une ouverture. L’aspect en surface ne prouve pas la performance de la traversée.",
            "","","ke-gaine-tech ke-erp-traversee ke-ultra-marquage-cables ke-ultra-isolant-expose");
        add("pcs/passage.webp",
            "Qu’est-ce qui modifie l’itinéraire visible ?",
            "Une barrière traverse le passage. Le plan affiché et la situation réelle peuvent différer pendant les travaux.",
            "","","ke-chantier-issue ke-ultra-zone-fermee");
        add("terrain/peinture.webp",
            "Quelle anomalie apparente distingue cette tête de sprinkleur ?",
            "Des traces de peinture sont visibles sur la tête. Une photo ne permet pas d’en attester le fonctionnement.",
            "","","sprinkleur-defaut ke-ultra-sprinkleur-peinture");
        add("terrain/pince.webp",
            "Où le câble est-il comprimé ?",
            "Il passe sous le pied d’un meuble. La partie masquée reste impossible à examiner sur cette vue.",
            "","","ke-ultra-cable-ecrase");
        add("terrain/plan.webp",
            "Pourquoi ce plan est-il difficile à exploiter ?",
            "Une protection détériorée en gêne la lecture. Il faut distinguer la lisibilité du document et sa date de mise à jour.",
            "","","plan-evac ke-plan-version ke-ultra-signalisation-effacee ke-ultra-pc-doc-incomplet");
        add("pcs/plan.webp",
            "Quel premier point vérifier quand deux personnes consultent un plan ?",
            "S’assurer qu’elles parlent du même bâtiment, du même étage et de la même version du document.",
            "","","zones dossier-ssi ke-ultra-plan-niveau ke-ultra-pc-localisation-alt");
        add("terrain/quai.webp",
            "Quelles circulations se croisent ?",
            "Des piétons et des véhicules partagent la cour. La position des camions à cet instant ne donne pas leur trajectoire.",
            "","","coactivite ke-ultra-cour-interieure");
        add("terrain/radiateur.webp",
            "Quels objets se trouvent près de la source de chaleur ?",
            "Des cartons et du papier sont visibles à proximité du radiateur. L’image ne permet pas de mesurer sa température.",
            "","","source-chaleur rayonnement chauffage-incendie ke-chaleur-flux ke-ultra-radiateur-stockage");
        add("pcs/radio.webp",
            "Un appareil en main prouve-t-il que le message est reçu ?",
            "Non. Distinguer une tentative de transmission d’une réponse identifiée et horodatée.",
            "","","alerte radio ke-radio-reception ke-radio-indispo ke-transmission-incertitude ke-ultra-travail-isole ke-ultra-pc-message-bref ke-ultra-pc-rappel");
        add("terrain/rassemblement.webp",
            "Le groupe réuni permet-il de conclure que tout le monde est présent ?",
            "Non. Il manque la liste de référence, les présences vérifiées et les éventuels doublons.",
            "","","rassemblement exercice-evac ke-evacuation-comptage");
        add("pcs/reserve.webp",
            "Quelles informations manquent pour décrire le stockage ?",
            "Les rayonnages sont visibles. Il manque la nature précise des produits, les quantités et la localisation dans la réserve.",
            "","","stockage ke-charge-calorifique ke-auto-echauffement ke-ultra-dechets-atelier");
        add("terrain/retour.webp",
            "La personne qui désigne l’entrée veut-elle forcément rentrer ?",
            "Le geste donne une direction. Son intention et le contenu du message restent à recueillir.",
            "","","ke-evacuation-retour");
        add("terrain/ria.webp",
            "L’eau au sol prouve-t-elle une fuite du dévidoir ?",
            "L’eau est visible sous l’équipement. L’origine de l’écoulement reste à confirmer.",
            "","","ria-controle ke-ria-tuyau ke-ria-robinet ke-ria-pression ke-ultra-ria-coffret ke-ultra-ria-fuite");
        add("terrain/stand.webp",
            "Quel élément change la perception du hall ?",
            "Une cloison temporaire traverse la zone d’exposition et masque une partie du volume.",
            "","","erp-type-t ke-ultra-changement-activite");
        add("terrain/stockage.webp",
            "Quels deux éléments se trouvent proches en partie haute ?",
            "Le sommet des cartons et les canalisations du plafond. Une photo en perspective ne donne pas la distance réelle.",
            "","","ke-sprinkleur-obstacle");
        add("encyclopedie/m.webp",
            "Qu’est-ce qui distingue cette allée d’une simple réserve ?",
            "Les produits sont présentés au client et un chariot circule entre les rayons. La scène représente une surface de vente.",
            "M","Magasin de vente","erp-types erp-type-m");
        add("encyclopedie/n.webp",
            "Quels espaces sépare le comptoir ?",
            "Le passe-plat relie la salle dressée et la cuisine. Ici, l’activité principale est la restauration.",
            "N","Restaurant","erp-type-n ke-couverture");
        add("encyclopedie/o.webp",
            "Quels indices suggèrent une chambre de passage ?",
            "La valise sur son support et le lit préparé évoquent un séjour. L’exercice situe la chambre dans un hôtel.",
            "O","Hôtel","erp-type-o ke-erp-type-oa");
        add("encyclopedie/u.webp",
            "Quel détail permet de distinguer cette chambre d’une chambre d’hôtel ?",
            "Le lit médicalisé, le pied à perfusion et les équipements muraux situent la scène dans un service de soins.",
            "U","Établissement de soins","erp-type-u transfert-horizontal");
        add("encyclopedie/j.webp",
            "Que suggère le déambulateur près du salon ?",
            "Une aide à la marche est présente. Le scénario précise qu’il s’agit d’un établissement d’accueil pour personnes âgées. Le mobilier seul ne suffit pas au classement.",
            "J","Structure d’accueil pour personnes âgées","erp-type-j");
        add("encyclopedie/r.webp",
            "Que révèle la disposition du mobilier ?",
            "Les pupitres font face au tableau. Le scénario porte sur une salle d’enseignement dans une école.",
            "R","École","erp-type-r");
        add("encyclopedie/ps.webp",
            "À quoi correspondent les deux marquages au sol ?",
            "Les lignes délimitent les places et la flèche indique le sens de circulation dans le parking couvert.",
            "PS","Parc de stationnement couvert","erp-type-ps");
        add("encyclopedie/s.webp",
            "Quels usages coexistent dans cette salle ?",
            "Les rayonnages servent au choix des ouvrages et les tables à leur consultation sur place.",
            "S","Bibliothèque","ke-erp-type-s");
        add("encyclopedie/ga.webp",
            "Quels indices situent cette scène ?",
            "Le quai longe la voie ferrée sous une verrière. Une rame est à quai.",
            "GA","Gare ferroviaire","ke-erp-type-ga");
        add("encyclopedie/cts.webp",
            "Quels éléments distinguent ce lieu d’un bâtiment permanent ?",
            "La toile tendue, les mâts et les haubans évoquent le montage d’un chapiteau temporaire.",
            "CTS","Chapiteau","ke-erp-type-cts");
        add("encyclopedie/ref.webp",
            "Le paysage suffit-il à distinguer un refuge d’un hôtel d’altitude ?",
            "Non. Le scénario précise qu’il s’agit d’un refuge isolé pour randonneurs. L’usage est déterminant.",
            "REF","Refuge de montagne","ke-erp-type-ref");
        add("encyclopedie/ef.webp",
            "Quel élément relie le lieu au quai ?",
            "La passerelle relie le quai à une structure flottante. L’exercice porte sur le support du restaurant, pas seulement sur les tables.",
            "EF","Établissement flottant","ke-erp-type-ef");
        add("encyclopedie/v.webp",
            "Quels éléments aident à reconnaître la nef ?",
            "Les rangées de bancs encadrent une allée centrale sous les voûtes, face au chœur.",
            "V","Lieu de culte","ke-erp-type-v");
        add("encyclopedie/pa.webp",
            "La couverture des gradins signifie-t-elle que la piste est couverte ?",
            "Non. L’auvent protège une partie des tribunes. La piste d’athlétisme est à ciel ouvert.",
            "PA","Stade de plein air","ke-erp-type-pa ke-ultra-espace-exterieur");
        add("encyclopedie/x.webp",
            "Quels éléments situent la pratique sportive en intérieur ?",
            "Le panier, les tracés de terrain et les espaliers sont sous une charpente permanente.",
            "X","Gymnase couvert","erp-type-x");
        add("encyclopedie/sg.webp",
            "Qu’est-ce qui distingue ce terrain d’un gymnase ordinaire ?",
            "La scène représente un court sous une enveloppe gonflable. Le type demandé porte sur la structure, quelle que soit la discipline.",
            "SG","Structure gonflable","ke-erp-type-sg");
    }
}
