package fr.philou.calepinssiap;

import java.util.*;

/** Exercices originaux de révision en France. Aucun scénario ne constitue une autorisation d’agir. */
final class ApsTraining {
    static final String NOTICE="Révisions APS · France · 15 décembre 2026. Situations fictives, illustrations IA. Ce support non certifiant ne délivre ni diplôme ni carte professionnelle. Respectez les textes en vigueur, vos habilitations et les consignes licites du site.";
    static final class Source {
        final String label,url;
        Source(String label,String url){this.label=label;this.url=url;}
    }
    static Source law(String title,String id){
        return new Source(title,"https://www.legifrance.gouv.fr/codes/article_lc/LEGIARTI"+id);
    }
    static final Source CARD=law("CSI · L. 612-20 · Carte professionnelle","000045453711"),
        ZONE=law("CSI · L. 613-1 · Périmètre de la mission","000043540720"),
        RESPECT=law("CSI · R. 631-27 · Accueil du public","000029656422"),
        SECRET=law("CSI · R. 631-9 · Confidentialité","000029656382"),
        ETHICS=law("CSI · R. 631-10 · Limites d’intervention","000029656384"),
        BAG=law("CSI · L. 613-2 · Bagages et palpations","000054725427"),
        ID=law("CPP · 78-2 · Contrôles d’identité","000037399447"),
        DEFENCE=law("Code pénal · 122-5 · Légitime défense","000006417218"),
        FLAGRANT=law("CPP · 53 · Flagrance","000006575016"),
        CPP73=law("CPP · 73 · Appréhension","000029000766"),
        HELP=law("Code pénal · 223-6 · Assistance","000037289588"),
        NUMBERS=new Source("Service public · Numéros d’urgence","https://www.service-public.gouv.fr/particuliers/vosdroits/F33954"),
        MIN=new Source("CNIL · Minimisation des données","https://www.cnil.fr/fr/definition/minimisation"),
        VIDEO=new Source("CNIL · Qui peut consulter les images ?","https://www.cnil.fr/fr/cnil-direct/question/1589?visiteur=pro"),
        ALONE=new Source("INRS · Travail isolé (PDF)","https://www.inrs.fr/dam/inrs/CataloguePapier/TS/TI-TS875page46.pdf"),
        PROGRAM=new Source("Référentiel APS · Annexe III","https://www.legifrance.gouv.fr/loda/article_lc/LEGIARTI000052207265"),
        COACT=new Source("INRS · Entreprises extérieures","https://www.inrs.fr/risques/entreprises-exterieures/mesures-prevention-prealables-intervention.html"),
        QUAI=new Source("INRS · Protocole de sécurité","https://www.inrs.fr/risques/entreprises-exterieures/protocole-securite.html"),
        DUERP=new Source("INRS · Document unique","https://www.inrs.fr/demarche/document-unique/ce-qu-il-faut-retenir.html"),
        FIRST=new Source("INRS · Alerte et secours","https://www.inrs.fr/demarche/organisation-secours/alerte-signalisation-moyens-secours.html"),
        FIRE=new Source("INRS · Consignes et évacuation","https://www.inrs.fr/risques/incendie-lieu-travail/evacuation-intervention-consignes-securite.html"),
        CHEM=new Source("INRS · Étiquetage des produits","https://www.inrs.fr/risques/classification-etiquetage-produits-chimiques/comprendre-systemes-etiquetage-produits-chimiques.html"),
        SUPPORT=new Source("INRS · Prévention des violences externes","https://www.inrs.fr/risques/agressions-violences-externes/prevention.html"),
        CODE=new Source("CSI · Code de déontologie","https://www.legifrance.gouv.fr/codes/section_lc/LEGITEXT000025503132/LEGISCTA000029656360/");
    static final class Question {
        final String prompt,correct,other,third,why;
        Question(String prompt,String correct,String other,String third,String why){
            this.prompt=prompt;this.correct=correct;this.other=other;this.third=third;this.why=why;
        }
        List<String> choices(){
            List<String> list=new ArrayList<>(Arrays.asList(correct,other,third));
            Collections.shuffle(list);return list;
        }
    }
    static final class Lesson {
        final String id,title,caption,course,example,memo;
        final Source[] sources;
        final Question scenario;
        final Question[] quiz;
        Lesson(String id,String title,String caption,String course,String example,String memo,Source[] sources,
               Question scenario,Question... quiz){
            this.id=id;this.title=title;this.caption=caption;this.course=course;
            this.example=example;this.memo=memo;this.sources=sources;this.scenario=scenario;this.quiz=quiz;
        }
        String asset(){
            switch(id){
                case "cles":case "quai":case "concert":case "bidons":return "terrain/"+id+".webp";
                case "passage":case "issue":return "pcs/"+id+".webp";
                default:return "surete/"+id+".webp";
            }
        }
        String asText(){
            StringBuilder s=new StringBuilder(title+"\n\n"+course+"\n\nExemple\n"+example+"\n\nÀ retenir\n"+memo+"\n\n"+NOTICE);
            for(Source link:sources)s.append("\n").append(link.label).append("\n").append(link.url);
            return s.toString();
        }
    }
    private static Question q(String prompt,String correct,String other,String third,String why){
        return new Question(prompt,correct,other,third,why);
    }
    static final Lesson[] LESSONS={
        new Lesson("carte","Métier, carte professionnelle et périmètre",
            "Une agente présente un badge à son responsable. Que prouve ce badge à lui seul ?",
            "L’agent de prévention et de sécurité (APS) surveille les lieux confiés, accueille, observe et transmet. La carte professionnelle du CNAPS doit couvrir l’activité réglementée exercée. Un titre SSIAP atteste une qualification incendie distincte.",
            "Avant un remplacement, rapprocher l’activité demandée, la validité du titre et les limites du site confié. Les missions sur la voie publique relèvent de conditions particulières. Une demande orale du client ne suffit pas.",
            "Distinguer qualification, carte professionnelle et badge d’accès.",new Source[]{CARD,ZONE,CODE},
            q("Une société te propose une vacation de gardiennage. Tu possèdes le SSIAP 1 et un badge du client. Ta carte APS est expirée. Que fais-tu ?","Signaler la situation et ne pas assurer la mission réglementée","Accepter pour une nuit","Utiliser le badge du client comme justificatif","Un badge ouvre un accès. Il ne remplace pas le titre professionnel valide correspondant à la mission."),
            q("Que désigne le sigle APS ?","Agent de prévention et de sécurité","Assistant de protection sanitaire","Agent de police de secteur","L’APS exerce une mission de sécurité privée."),
            q("Que vérifier sur son titre avant une affectation ?","L’activité couverte et la validité","Uniquement le nom de l’employeur","La couleur du badge local","La qualification requise dépend de l’activité confiée."),
            q("Un client peut-il à lui seul étendre la mission habituelle à toute la rue ?","Non, le périmètre légal reste applicable","Oui, par téléphone","Oui, si le responsable est présent","L’article L. 613-1 encadre le périmètre et prévoit des exceptions strictes.")),
        new Lesson("accueil","Déontologie et accueil du public",
            "Un agent s’adresse directement à la personne qui se présente à l’accueil.",
            "Présenter sa fonction avec courtoisie. Appliquer les critères objectifs prévus pour la visite, sans discrimination. Expliquer les étapes et s’adresser à l’intéressé, même en présence d’un accompagnant.",
            "Une personne entend difficilement. Proposer une consigne écrite ou une reformulation, puis vérifier que la personne a compris. Préserver la confidentialité de l’échange.",
            "Même règle pour une situation comparable, communication adaptée à la personne.",new Source[]{RESPECT,SECRET},
            q("Un visiteur en fauteuil vient avec un collègue. À qui demandes-tu le motif de sa visite ?","Au visiteur, en lui proposant une aide si utile","Uniquement au collègue","À une personne dans la file","La personne concernée reste l’interlocuteur principal. Une aide se propose sans présumer du besoin."),
            q("Quel motif est pertinent pour vérifier une invitation ?","Le rendez-vous annoncé","L’accent du visiteur","Son apparence","La visite se vérifie à partir de faits utiles à l’accès."),
            q("Comment annoncer un refus prévu par la consigne ?","Expliquer sobrement le motif et le recours disponible","Faire un commentaire sur la personne","Annoncer le motif à toute la file","La discrétion et le respect restent nécessaires en cas de refus."),
            q("Un collègue te demande une anecdote sur un visiteur. Quelle réponse convient ?","Préserver les informations de service","Donner le nom mais pas la date","Partager la photo sans commentaire","La curiosité personnelle ne justifie pas la transmission.")),
        new Lesson("releve","Prise de poste, clés et relève",
            "La relève compare le bordereau et les clés remises au poste.",
            "Relire les consignes applicables et leurs mises à jour. Vérifier le matériel confié, les contacts et les événements encore ouverts. Signaler tout écart au responsable suivant la procédure du site.",
            "À 06 h 55, le bordereau prévoit trois trousseaux. Deux sont présents. Noter l’écart, l’interlocuteur prévenu et le suivi demandé. Si le troisième est retrouvé, ajouter l’heure de restitution.",
            "Une demande envoyée et une anomalie résolue sont deux événements différents.",new Source[]{CODE,SECRET},
            q("À la relève, la radio affectée au poste ne fonctionne pas. Quelle transmission est utile ?","Signaler le défaut et demander la solution prévue avant le départ","Valider le matériel sans réserve","Attendre que l’équipe suivante le découvre","Le défaut doit être visible dans la relève. L’organisation doit prévoir une liaison adaptée."),
            q("Une clé manque au comptage. Quel fait inscrire ?","L’écart entre quantité prévue et quantité reçue","Le nom d’un coupable présumé","La mention « tout reçu »","Un écart vérifié ne donne pas à lui seul la cause."),
            q("Deux versions d’une consigne circulent. Que faire ?","Faire confirmer la version applicable par le responsable","Additionner les deux textes","Suivre celle que l’on préfère","La date, l’émetteur et la validation permettent de retrouver la consigne applicable."),
            q("Que transmettre pour une demande non clôturée ?","Le fait, l’heure, le destinataire et le retour attendu","Seulement le prénom du collègue","Uniquement l’heure de fin de poste","La relève doit pouvoir poursuivre le suivi sans en deviner l’état.")),
        new Lesson("badge","Accès, visiteurs et livraisons",
            "Un visiteur présente son titre d’accès à l’agent d’accueil.",
            "Comparer les éléments demandés par la procédure licite du site avec l’autorisation prévue pour cette visite. Vérifier le service destinataire, le créneau et la zone concernée. Une vérification d’accès privée ne confère aucun pouvoir de contrôle d’identité de police.",
            "Un livreur est attendu par un autre service. Expliquer l’écart et demander confirmation au contact prévu. Si l’autorisation manque, appliquer la procédure d’attente ou de refus sans contrainte.",
            "Limiter les données recueillies à celles nécessaires à l’accueil.",new Source[]{ID,MIN,RESPECT},
            q("Un prestataire connu se présente sans l’autorisation prévue pour cette journée. Que fais-tu ?","Demander confirmation au service compétent avant l’accès","L’admettre sur sa seule ancienneté","Garder sa pièce d’identité pour le contraindre","Une visite antérieure ne prouve pas une autorisation actuelle. Le contrôle reste limité à l’accès."),
            q("Un badge de visite permet-il d’accéder à tous les locaux ?","Seulement aux espaces autorisés pour la visite","Oui, si le visiteur est accompagné","Oui, dès que le badge est imprimé","L’étendue de l’autorisation est définie par le site."),
            q("Un APS peut-il imposer le contrôle d’identité de police de l’article 78-2 ?","Non, sa mission privée ne lui donne pas ce pouvoir","Oui, en uniforme","Oui, à la demande du client","Il faut distinguer la présentation d’un justificatif pour entrer et le contrôle exercé par les autorités habilitées."),
            q("Quelles données garder pour une livraison ?","Les seules informations nécessaires selon la procédure","Une copie systématique de tout document","Les coordonnées privées de tous les passagers","La minimisation limite la collecte à la finalité annoncée.")),
        new Lesson("bagage","Bagages et consentement",
            "La visiteuse ouvre elle-même son sac. L’agente observe sans manipuler le contenu.",
            "Le Code de la sécurité intérieure (CSI), article L. 613-2, distingue l’inspection visuelle des bagages et leur fouille. Pour les agents de surveillance concernés, la fouille implique le consentement du propriétaire. L’inspection visuelle ne permet pas de forcer l’ouverture.",
            "« Je vous explique la règle d’accès. Pouvez-vous ouvrir vous-même votre sac pour la vérification visuelle ? » En cas de refus, ne rien imposer. Appliquer les règles d’accès licites et solliciter le responsable. Si le différend lié à un contrôle légal demeure insoluble à l’amiable, faire appel à la police ou à la gendarmerie.",
            "L’accord pour regarder ne vaut pas accord pour fouiller.",new Source[]{BAG,ETHICS},
            q("Le propriétaire laisse regarder son sac ouvert, mais refuse qu’on en déplace le contenu. Que fais-tu ?","Respecter ce refus et appliquer la procédure d’accès","Considérer l’ouverture comme un accord général","Confisquer le sac jusqu’à son accord","L’inspection visuelle et la fouille sont distinctes. Le refus ne crée pas un pouvoir de contrainte."),
            q("Qui doit consentir à la fouille du bagage selon L. 613-2 ?","Son propriétaire","Le client du site à sa place","Le chef de poste à sa place","Un ordre hiérarchique ne remplace pas le consentement demandé par le texte."),
            q("Que permet la seule inspection visuelle ?","Observer ce qui est présenté sans fouiller","Vider les poches du sac","Écarter les objets avec la main","Manipuler le contenu dépasse le simple regard."),
            q("Un refus de fouille suffit-il à établir une infraction ?","Non, ce seul refus ne la prouve pas","Oui, pour toute entrée privée","Oui, si un panneau annonce la vérification","Le traitement d’un accès et la preuve d’une infraction sont deux questions différentes.")),
        new Lesson("palpation","Palpations et limites de mission",
            "L’agente explique les conditions d’entrée avant toute vérification.",
            "Dans le cadre de l’article L. 613-2 du CSI, il faut un contexte légal particulier, le consentement exprès de la personne et un intervenant du même sexe. Sont visés un périmètre de protection institué ou des circonstances de menaces graves établies par arrêté. Vérifier les lieux et la période concernés.",
            "Une file se forme à l’entrée. L’affluence et une instruction du client ne suffisent pas à créer ce cadre. Vérifier le régime applicable avec le responsable. Les manifestations peuvent relever de dispositions spécifiques distinctes.",
            "Un accord explicite reste indispensable et ne crée pas à lui seul l’autorisation légale.",new Source[]{BAG,ETHICS},
            q("Dans le cadre de L. 613-2, une personne reste silencieuse après la demande d’accord. Peut-on poursuivre la palpation ?","Non, il manque un accord exprès","Oui, l’absence d’opposition suffit","Oui, si la file est longue","Le silence ne constitue pas le consentement exprès requis."),
            q("Quelle condition vise le choix de la personne réalisant la palpation sous L. 613-2 ?","Elle doit être du même sexe que la personne concernée","Elle doit avoir la même ancienneté","Elle doit travailler seule","Cette exigence s’ajoute au cadre légal et à l’accord exprès."),
            q("La consigne du client et le consentement suffisent-ils à eux seuls sous L. 613-2 ?","Non, vérifier aussi le cadre légal et les autres conditions","Oui, dans tout bâtiment","Oui, pendant les heures de pointe","Il faut notamment vérifier le cadre particulier applicable au lieu et à la date."),
            q("Une personne retire son accord. Que faire ?","Arrêter et traiter l’accès selon les règles licites","Ignorer le retrait si l’accord était oral","Demander à un collègue de continuer","La vérification ne doit pas être imposée.")),
        new Lesson("ronde","Ronde, anomalie et travail isolé",
            "Un agent prend des notes lors d’une ronde en entrepôt.",
            "Avant la ronde, connaître la mission, les contacts et les moyens d’alerte prévus. Le travail isolé demande une organisation des secours. Un appareil d’alarme ne suffit pas si personne ne reçoit et ne traite le message.",
            "En zone de stockage, des cartons occupent une circulation. Décrire le lieu et le fait observé, transmettre selon l’urgence et noter le suivi. Ne pas s’exposer pour obtenir une confirmation.",
            "Noter aussi les secteurs non vérifiés et le motif. Une ronde interrompue reste partielle.",new Source[]{ALONE,ZONE},
            q("La ronde doit être interrompue pour une demande prioritaire du PC. Que notes-tu ?","L’heure, le motif et les parties qui restent à contrôler","La mention « ronde complète »","Aucune trace puisque le PC a appelé","Une transmission précise permet à l’équipe de décider de la suite sans confondre zone non vue et absence d’anomalie."),
            q("Que signifie DATI ?","Dispositif d’alarme pour travailleur isolé","Document annuel de transmission interne","Dossier administratif de travail individuel","Le dispositif participe à l’alerte dans une organisation plus large."),
            q("Un appareil d’alarme suffit-il à organiser les secours ?","Non, il faut aussi prévoir la réception et la réponse","Oui, s’il est neuf","Oui, si le salarié est expérimenté","Une alerte doit parvenir à un destinataire capable de la traiter."),
            q("Quel message est vérifiable ?","À 21 h 10, deux cartons dans le passage du quai B","Le magasinier néglige toujours le quai","Le quai est probablement mal géré","Le premier énoncé précise le fait, le lieu et l’heure sans désigner de responsable.")),
        new Lesson("video","Images, confidentialité et RGPD",
            "Au poste, une opératrice consulte les images dans le cadre de sa mission.",
            "Pour la vidéo au travail, seules les personnes habilitées dans leurs fonctions peuvent consulter les images. Respecter la finalité prévue, la confidentialité et les circuits de demande. Un accès technique ne constitue pas une autorisation de diffusion.",
            "Un salarié demande à revoir une scène le concernant. L’orienter vers le service chargé des demandes d’accès. Une demande légitime doit être traitée par la voie prévue, en tenant compte des droits des tiers.",
            "Pas de copie personnelle ni de partage informel. Ne consigner que les données utiles.",new Source[]{VIDEO,MIN,SECRET},
            q("Un collègue absent du service demande une photo de l’écran sur sa messagerie personnelle. Quelle réponse donner ?","Refuser l’envoi et indiquer la procédure autorisée","Envoyer une capture temporaire","Filmer l’écran sans le son","Une messagerie privée ne garantit ni l’autorisation d’accès, ni le respect de la finalité."),
            q("Qui peut consulter les images au travail ?","Les personnes habilitées dans le cadre de leurs fonctions","Toute personne en uniforme","Tous les employés du client","Le besoin et l’habilitation priment sur la simple appartenance à l’entreprise."),
            q("Que signifie minimiser les données d’un rapport ?","Retenir les données pertinentes nécessaires à son but","Supprimer le lieu de tout incident","Recopier tout le dossier du visiteur","La minimisation évite les données excessives tout en gardant les faits utiles."),
            q("Une image ne permet pas d’identifier une personne. Quelle mention choisir ?","Identification non établie","Identité certaine d’après la silhouette","Nom suggéré par un collègue sans précision","Le rapport doit refléter la limite réelle de l’observation.")),
        new Lesson("conflit","Désescalade et légitime défense",
            "Un usager exprime son désaccord. L’agent écoute sa demande.",
            "Laisser la personne s’exprimer, reformuler le problème et annoncer les solutions autorisées. Garder la possibilité de se mettre en sécurité et solliciter du renfort si nécessaire. Une provocation verbale ne justifie pas une punition.",
            "Pour la défense des personnes, l’article 122-5 du Code pénal exige une atteinte injustifiée, une réaction concomitante, nécessaire et proportionnée. La défense des biens obéit à des conditions distinctes et plus strictes. Une riposte après la fin du danger ne se justifie pas comme défense immédiate.",
            "Rechercher l’apaisement. En cas de danger immédiat, se protéger et alerter les services compétents.",new Source[]{RESPECT,ETHICS,DEFENCE},
            q("Un visiteur proteste à voix haute contre le délai. Il ne menace personne. Quelle première réponse proposer ?","Reformuler sa demande puis expliquer la prochaine étape","Le ridiculiser devant la file","Présenter son désaccord comme une infraction","La reformulation permet de vérifier le motif réel et de revenir aux options disponibles."),
            q("La légitime défense des personnes dispense-t-elle de proportionnalité ?","Non, la réponse doit rester nécessaire et proportionnée","Oui, pendant une vacation","Oui, quand le client le demande","Le statut professionnel n’écarte pas les conditions de l’article 122-5."),
            q("Quelle phrase aide à clarifier une situation ?","Si je comprends bien, vous attendez une confirmation du service ?","Vous faites toujours des histoires.","C’est inutile de parler.","Une question de reformulation invite à corriger ou confirmer les faits."),
            q("La menace a cessé. Quel objectif reste légitime ?","Préserver la sécurité et rendre compte des faits","Sanctionner soi-même le comportement passé","Obtenir des excuses sous contrainte","La légitime défense ne couvre pas une vengeance.")),
        new Lesson("temoin","Témoignage, flagrance et article 73",
            "Une employée décrit un événement à l’agente qui prend des notes.",
            "L’article 53 du Code de procédure pénale (CPP) encadre la flagrance, notamment l’infraction en cours ou qui vient de se commettre. Distinguer ce que l’on voit de ce qu’un témoin rapporte. Une simple rumeur ne suffit pas.",
            "L’article 73 permet à toute personne d’appréhender l’auteur d’un crime flagrant ou d’un délit flagrant puni d’emprisonnement pour le conduire devant l’officier de police judiciaire le plus proche. C’est une faculté encadrée. Pour l’APS, aviser sans délai la police ou la gendarmerie en cas d’appréhension, protéger la personne, respecter sa dignité et faire appeler les soins nécessaires.",
            "Aucun pouvoir général d’enquête, de sanction ou de garde à vue. Ne pas se mettre en danger.",new Source[]{FLAGRANT,CPP73,ETHICS},
            q("Une vendeuse évoque un vol survenu la semaine dernière sans autre élément actuel. Que peux-tu affirmer ?","Je rapporte son témoignage en précisant sa source","La flagrance est établie par le récit seul","Je peux imposer un interrogatoire","Le récit tardif isolé ne suffit pas à établir la flagrance. Recueillir les faits utiles et transmettre selon le cadre prévu."),
            q("Quel délit vise l’article 73 ?","Un délit flagrant puni d’emprisonnement","Toute incivilité","Toute contravention constatée","Le texte vise aussi le crime flagrant. Il ne s’étend pas à toute infraction."),
            q("L’article 73 crée-t-il un pouvoir réservé aux APS ?","Non, il concerne toute personne sous les conditions du texte","Oui, avec une carte valide","Oui, uniquement en magasin","Une fonction privée ne confère pas les pouvoirs de police."),
            q("Après une appréhension sous l’article 73, qui l’APS avise-t-il sans délai ?","La police ou la gendarmerie compétente","Uniquement la direction commerciale","Uniquement la prochaine relève","L’article R. 631-10 impose cet avis sans délai et la protection de la personne.")),
        new Lesson("alerte","Assistance à personne et alerte",
            "Une agente appelle les secours auprès d’une personne assise dans le hall.",
            "Face à une personne en péril, apporter l’aide possible sans risque pour soi ou pour autrui. L’aide peut notamment consister à faire intervenir les secours. En urgence médicale en France, appeler le 15 ou le 112. Pour une urgence de police ou de gendarmerie, appeler le 17 ou le 112.",
            "« Hall du bâtiment B, entrée rue des Lilas. Une personne est assise, elle répond et dit se sentir mal. » Compléter avec la commune, l’adresse exacte, les risques visibles et un numéro de rappel. Suivre les indications des secours et faciliter leur accueil.",
            "Décrire les signes observés sans diagnostic. La transmission interne ne doit pas retarder les secours.",new Source[]{HELP,NUMBERS},
            q("Dans le hall, une personne présente un malaise qui nécessite une aide urgente. Le responsable ne répond pas. Quelle priorité ?","Appeler immédiatement le 15 ou le 112 et suivre les consignes","Attendre l’accord du responsable","Rédiger d’abord le rapport complet","La chaîne interne ne doit pas retarder l’alerte aux secours."),
            q("Quel message localise le mieux la demande ?","Commune, adresse, bâtiment, niveau et accès précis","Seulement le nom du groupe industriel","Seulement le prénom du visiteur","Les secours doivent pouvoir identifier l’endroit et l’accès."),
            q("Quelle information médicale transmettre sans interpréter ?","La personne répond et décrit une douleur","Une maladie supposée d’après son âge","Une certitude issue d’une rumeur","Séparer les signes observés des propos de la personne."),
            q("Comment contribuer à l’assistance sans s’exposer à un danger ?","Provoquer l’intervention des secours depuis un endroit sûr","Attendre systématiquement la relève","S’exposer même si cela crée une seconde victime","L’article 223-6 prévoit aussi l’assistance en provoquant un secours.")),
        new Lesson("rapport","Radio, main courante et rapport",
            "L’agent complète une note chronologique au poste.",
            "Un message radio court identifie le destinataire, l’émetteur, le lieu, le fait et la demande. Confirmer la réception des éléments importants. Réserver les données sensibles aux circuits prévus. La main courante suit les événements dans l’ordre. Le rapport détaille un événement particulier.",
            "« 14 h 08, accueil nord. Un visiteur signale la perte de son badge. 14 h 10, PC informé. 14 h 17, le PC confirme la désactivation. » La déclaration et la confirmation sont deux faits distincts.",
            "Dater, localiser, attribuer les propos, préciser l’action et le résultat. Garder les éléments non confirmés comme tels.",new Source[]{SECRET,MIN},
            q("À 18 h 12, le PC reçoit une demande de vérification. À 18 h 20, aucune réponse n’est arrivée. Quelle phrase écrire ?","18 h 12, vérification demandée. À 18 h 20, retour en attente.","18 h 12, anomalie résolue.","18 h 20, l’équipe a refusé d’intervenir.","Une absence de réponse ne prouve ni une résolution ni un refus. La chronologie conserve les deux heures."),
            q("Comment introduire un fait rapporté par un témoin ?","Selon la déclaration du témoin…","Je certifie avoir vu…","Il est évident que…","Attribuer la source évite de transformer un témoignage en observation personnelle."),
            q("Quelle information rend un message radio exploitable ?","Le lieu précis et la demande attendue","Une appréciation personnelle sur le visiteur","L’historique privé de son dossier","Un message bref contient les éléments nécessaires au destinataire."),
            q("Une erreur d’horaire est découverte après rédaction. Que privilégier ?","Une rectification traçable selon la procédure","Une modification discrète sans explication","La suppression complète du rapport","Une correction datée préserve l’historique et permet de comprendre le changement.")),
        new Lesson("cles","Clés, prêts et restitution",
            "Deux trousseaux se ressemblent. Comment vérifier lequel a été rendu ?",
            "Au poste de contrôle (PC), comparer le repère du trousseau à la demande et à la liste des autorisations. Suivre la consigne de prêt du site. Inscrire le repère, le bénéficiaire habilité et les heures de sortie et de retour dans le registre prévu. Au retour, vérifier le contenu avant de solder le prêt.",
            "À 18 h, la ligne K4 est encore ouverte. Le prestataire dit avoir rendu ses clés à un collègue. Vérifier la remise avec celui-ci et signaler l’écart au responsable. Transmettre le suivi à la relève.",
            "Un prêt reste ouvert tant que la restitution n’est pas vérifiée.",new Source[]{PROGRAM,SECRET,MIN},
            q("Le registre attend le retour du trousseau B. Le prestataire rend un trousseau A et s’en va. Quelle trace laisser ?","Noter le retour réel de A et signaler B en attente","Clôturer B et corriger au prochain inventaire","Remplacer B par A sur la ligne de départ","Le repère permet de reconstituer le prêt. Modifier le départ ferait disparaître l’écart."),
            q("Le demandeur habituel envoie un remplaçant. Que vérifier avant le prêt ?","Son autorisation pour ce trousseau","Son ancienneté dans la société","Sa connaissance du nom du titulaire","Le remplacement ne transmet pas automatiquement une autorisation personnelle."),
            q("Quelle donnée suffit pour identifier le matériel rendu ?","Le repère du trousseau prévu au registre","L’adresse personnelle du porteur","La liste de ses déplacements","Le repère relie le matériel au prêt sans collecter de données étrangères à la mission."),
            q("À la relève, un prêt est en retard. Que transmettre ?","Le repère, les démarches et la suite attendue","La liste de tous les prêts clôturés","Seulement le nombre de clés du site","Le collègue doit savoir ce qui reste à vérifier et qui a déjà été prévenu.")),
        new Lesson("radio","Radio et collationnement",
            "Dans un hall fréquenté, quelles informations peuvent attendre un échange confidentiel ?",
            "Préparer une transmission courte. Appeler le destinataire, s’identifier avec son indicatif, situer le fait et formuler la demande. Collationner consiste à répéter les éléments essentiels reçus pour faire confirmer leur exactitude. En cas de doute, faire préciser la consigne avant de l’exécuter.",
            "« PC de Hall, ascenseur B indisponible au rez-de-chaussée. Demande un agent pour orienter les visiteurs. » Réponse du PC « Je confirme, ascenseur B au rez-de-chaussée, j’envoie un agent. »",
            "Dire le lieu, le fait et le besoin. Faire répéter les points ambigus.",new Source[]{PROGRAM,SECRET},
            q("Tu entends « rejoindre le hall … à 14 h ». Le nom du hall a été couvert par le bruit. Que réponds-tu ?","« Horaire reçu, répétez le nom du hall »","« Reçu, je vais au hall habituel »","« Bien reçu » puis tu attends une relance","Préciser le seul élément manquant évite un déplacement au mauvais endroit."),
            q("Le PC demande de collationner « accueil nord à 16 h 10 ». Que dire ?","« Je confirme, accueil nord à 16 h 10 »","« Reçu cinq sur cinq »","« Je suis disponible »","Un accusé de réception seul ne vérifie ni le lieu ni l’heure."),
            q("Quelle formulation décrit un fait observable à la radio ?","« Sept personnes attendent à l’accueil »","« Ils sont sûrement en retard »","« Ce groupe cherche des ennuis »","Un décompte observable aide à évaluer le besoin sans attribuer d’intention."),
            q("Une information nominative sensible est nécessaire au responsable. Quel canal choisir ?","Le moyen confidentiel autorisé par le site","La fréquence collective en parlant plus bas","Un message sur le groupe personnel des collègues","Baisser la voix ne limite pas les destinataires d’une transmission collective.")),
        new Lesson("appel","Appel inhabituel au PC",
            "Un correspondant se dit responsable du site. Que noter avant de transmettre sa demande ?",
            "Distinguer l’identité annoncée de l’identité vérifiée. Si une demande sort du cadre habituel, ne pas communiquer d’informations internes. Relever l’heure, la demande et les propos utiles. Prévenir le responsable par le circuit connu du site. En cas de danger immédiat, donner priorité à la mise en sécurité et à l’alerte.",
            "Une personne se présente comme la direction et réclame les horaires d’une salariée. Répondre « Je peux transmettre votre demande au service concerné. » Utiliser l’annuaire interne pour vérifier.",
            "L’urgence invoquée au téléphone ne prouve aucune habilitation.",new Source[]{SECRET,MIN,NUMBERS},
            q("Un interlocuteur demande où se trouve un salarié. Il propose son propre numéro pour confirmer son identité. Comment vérifier ?","Joindre le service par les coordonnées internes connues","Rappeler le numéro dicté et confirmer la présence","Donner uniquement l’heure de départ du salarié","Un numéro fourni par le demandeur ne constitue pas une vérification indépendante."),
            q("Quelle phrase convient à la main courante après un appel non vérifié ?","« À 11 h 05, un homme se présente comme le directeur »","« À 11 h 05, le directeur confirme »","« À 11 h 05, un escroc téléphone »","Rapporter la qualité annoncée évite d’affirmer une identité ou une intention non vérifiée."),
            q("Un appel signale un danger immédiat pour le public. Que privilégier ?","La protection et l’alerte sans attendre la rédaction","La rédaction complète avant tout signalement","La vérification de l’identité avant toute alerte","La traçabilité complète vient après les mesures urgentes de protection et d’alerte."),
            q("Quel suivi donner à une demande confidentielle inhabituelle ?","La transmettre au responsable habilité selon la consigne","La diffuser à tous les prestataires","La recopier sur un carnet personnel emporté chez soi","Le circuit prévu limite la diffusion et permet une réponse adaptée.")),
        new Lesson("indices","Préserver les lieux et rendre compte",
            "Une enveloppe est au sol. Que peut-on affirmer sans la déplacer ?",
            "Après un incident, se protéger et faire porter secours en priorité. Depuis une zone sûre, signaler les faits et limiter les passages selon les consignes. Laisser les objets en place. Séparer observations personnelles, déclarations de tiers et actions effectuées. Les constatations d’enquête relèvent des services compétents.",
            "À 7 h 20, un salarié signale une disparition. À 7 h 23, l’agent voit une enveloppe au sol près de l’accueil. Les deux informations sont datées séparément. Aucun lien entre elles n’est affirmé.",
            "Préserver les lieux sans retarder les secours. Dater et attribuer chaque information.",new Source[]{PROGRAM,ETHICS,HELP},
            q("Après un vol signalé, un collègue veut ramasser une enveloppe au sol dans un espace déjà isolé et sans danger apparent. Que proposer ?","La laisser en place et signaler sa position","La déposer au PC pour libérer le passage","L’ouvrir pour chercher le nom du propriétaire","Déplacer ou ouvrir l’objet modifierait les lieux sans nécessité immédiate."),
            q("Une personne blessée a besoin de secours sur les lieux. Quelle priorité ?","Permettre l’assistance et alerter sans délai","Attendre un relevé complet de la zone","Conserver les lieux inchangés en toutes circonstances","La préservation des lieux ne doit jamais empêcher le secours à une personne."),
            q("Un témoin évoque un sac bleu que tu n’as pas vu. Comment écrire ?","« Le témoin déclare avoir vu un sac bleu »","« Je constate la présence du sac bleu »","« Le sac bleu appartient à l’auteur »","L’origine du renseignement doit rester identifiable."),
            q("Un objet a dû être déplacé pour laisser passer les secours. Que consigner ?","Le déplacement, son motif et son heure si connue","Uniquement sa position initiale supposée","Une heure précise estimée et présentée comme certaine","La trace d’une modification nécessaire aide à comprendre l’état des lieux.")),
        new Lesson("quai","Livraisons et circulation sur les quais",
            "Des piétons et des poids lourds partagent la cour. Où orienter le conducteur à pied ?",
            "À l’arrivée d’un transporteur, vérifier le rendez-vous et le point de réception. Expliquer les itinéraires indiqués par le site, les zones d’attente et les consignes du protocole de sécurité applicable au chargement ou au déchargement. Signaler au service logistique toute incompatibilité entre le plan et la situation réelle.",
            "Le quai annoncé est occupé. Depuis l’accueil, indiquer au chauffeur l’attente prévue et demander au logisticien une nouvelle affectation. Confirmer le numéro du quai avant de le transmettre.",
            "Une livraison attendue ne vaut pas autorisation de circuler partout.",new Source[]{PROGRAM,QUAI},
            q("Un chauffeur veut rejoindre le bureau à pied. Le chemin balisé est fermé par des travaux. Quelle réponse ?","L’orienter vers l’attente sûre et demander le parcours validé","Lui dire de suivre le trajet des camions","L’inviter à couper par le quai qui paraît vide","La fermeture modifie le risque de circulation. Un raccourci improvisé peut exposer le piéton aux manœuvres."),
            q("Quel document concerne spécifiquement les risques d’une opération de chargement ou de déchargement par un transporteur extérieur ?","Le protocole de sécurité","Le bon de livraison","Le registre des visiteurs","Le protocole organise la prévention pour cette opération. Le bon décrit la marchandise."),
            q("Le chauffeur connaît déjà le site. Quelle information reste utile ?","Les modifications de circulation du jour","Le planning de toute l’équipe du PC","Les coordonnées personnelles des autres chauffeurs","Un usager régulier peut ignorer qu’une zone a changé depuis sa dernière visite."),
            q("Qui solliciter si le quai attribué est indisponible ?","Le service désigné pour les affectations de quais","Le prochain conducteur dans la file","Le visiteur qui connaît les bâtiments","Le service compétent peut confirmer une affectation compatible avec les opérations en cours.")),
        new Lesson("plan","Accueillir et guider les secours",
            "Sur ce plan, comment distinguer l’adresse du site et le lieu où les secours sont attendus ?",
            "À l’alerte, transmettre l’adresse complète, la commune, l’entrée utilisable, la nature des faits, le nombre de personnes concernées et un moyen de rappel. Répondre aux questions du service d’urgence. Organiser l’accueil selon les consignes, désigner un point de rendez-vous sûr et transmettre tout changement.",
            "« Site des Tilleuls, 4 rue des Prés à Belleville, entrée visiteurs. Une personne est tombée au premier étage du bâtiment C. Un collègue vous attend au portail visiteurs. » Préciser ensuite l’état observé et les risques connus.",
            "Indiquer où arriver, qui attend et où se trouve la personne.",new Source[]{FIRST,NUMBERS},
            q("Les secours sont en route vers un site à trois entrées. Le portail prévu est désormais inaccessible. Quelle priorité ?","Informer les secours et coordonner un accueil à l’entrée utilisable","Changer le rendez-vous dans la main courante uniquement","Envoyer le guide au bâtiment sans informer les secours","Un changement de point d’accueil doit être communiqué aux intervenants et au guide."),
            q("Pourquoi préciser la commune lors de l’alerte ?","Des rues de même nom existent dans plusieurs communes","Le nom du bâtiment remplace toujours la commune","Le numéro de rappel donne toujours la position exacte","Une adresse complète réduit les ambiguïtés sur le lieu de l’intervention."),
            q("Qui indique quand mettre fin à l’appel d’urgence ?","L’interlocuteur du service de secours","La personne qui attend au standard","Le premier collègue arrivé au PC","Rester en ligne permet de recevoir les consignes et de compléter les renseignements."),
            q("Quel renseignement aide le guide à poursuivre l’accueil à l’intérieur ?","Le bâtiment, le niveau et le local concernés","La liste de tous les occupants du site","La date du dernier exercice annuel","L’entrée du site et l’emplacement de la personne sont deux repères différents.")),
        new Lesson("concert","Événementiel et gestion des files",
            "Une entrée de concert se prépare. Quels passages doivent rester dégagés ?",
            "Au briefing, repérer les zones ouvertes au public, les cheminements accessibles et le responsable des flux. Distinguer un billet public d’une accréditation professionnelle, qui peut être limitée dans le temps et l’espace. Surveiller l’évolution de la file et transmettre rapidement tout débordement ou signe de malaise.",
            "À 19 h 15, la file atteint un croisement piéton. Prévenir la coordination en indiquant le point atteint et le sens de progression. Donner au public une indication courte et cohérente avec les consignes de l’organisateur.",
            "Observer la file sur toute sa longueur. Signaler la gêne avant que le passage soit bloqué.",new Source[]{PROGRAM,RESPECT,FIRE},
            q("La file du concert empiète sur une sortie. Quelle action retenir ?","Alerter la coordination et réorienter la file selon le plan prévu","Attendre de connaître le nombre exact de visiteurs","Créer une seconde file devant la même sortie","La sortie doit rester disponible. Le plan prévu évite de déporter la difficulté vers un autre passage."),
            q("Une accréditation mentionne « presse, jour 1 ». Que vérifier pour le jour 2 ?","La validité du jour et de la zone demandée","La notoriété du média","La couleur du tour de cou uniquement","La validité du titre dépend des droits associés et de la période indiquée."),
            q("Quel message décrit une évolution utile au responsable des flux ?","« Depuis cinq minutes, la file atteint la traversée piétonne »","« Le public est impatient comme hier »","« Il y a beaucoup de monde quelque part »","Une durée et un repère visible permettent d’évaluer l’évolution de la file."),
            q("Le public reçoit deux indications contradictoires. Que faire ?","Faire confirmer la direction puis relayer une consigne commune","Continuer à donner les deux itinéraires au hasard","Choisir le chemin le plus court sans vérifier","Des indications cohérentes réduisent les demi-tours et les croisements.")),
        new Lesson("ecrit","Accueil accessible et handicap",
            "Un visiteur préfère lire les indications. Comment adapter l’échange ?",
            "S’adresser à la personne directement. Lui demander comment elle souhaite communiquer et proposer une aide sans l’imposer. Parler face à elle, à un rythme naturel. En environnement bruyant, proposer un endroit plus calme si possible, un plan ou un échange écrit. Vérifier que l’orientation proposée lui convient.",
            "Le visiteur ne comprend pas l’annonce sonore. Avec son accord, écrire « Rendez-vous à 14 h 30, accueil B, rez-de-chaussée » et montrer le repère B sur le plan. Lui laisser le temps de répondre.",
            "Demander la préférence, adapter le support, vérifier la compréhension.",new Source[]{RESPECT,PROGRAM,MIN},
            q("Une visiteuse malentendante accompagnée te demande le lieu d’une réunion. Comment commencer ?","Lui faire face et lui proposer le plan ou l’écrit","Répondre uniquement à son accompagnateur","Répéter plus fort en regardant l’écran","La personne reste l’interlocutrice. Elle peut indiquer le support qui lui est utile."),
            q("Que demander pour adapter l’accueil ?","« Comment préférez-vous recevoir les indications ? »","« Quel est votre diagnostic exact ? »","« Pourquoi venez-vous sans aide ? »","On recherche le besoin de communication utile à l’accueil, sans collecter de renseignement médical superflu."),
            q("Une personne décline ton aide pour se déplacer. Comment poursuivre l’accueil ordinaire ?","Respecter son choix et rester disponible","La guider physiquement malgré son refus","Exiger qu’elle revienne accompagnée","Une proposition d’aide respecte le choix et l’autonomie de la personne."),
            q("Le trajet accessible est temporairement fermé. Que proposer ?","Un autre cheminement accessible confirmé avec l’accueil","Le même trajet sans préciser la fermeture","Un escalier en supposant qu’il conviendra","La solution proposée doit être praticable et correspondre au besoin exprimé.")),
        new Lesson("passage","Coactivité et prévention des risques",
            "Une barrière modifie le trajet habituel. Quelles équipes doivent en être informées ?",
            "La coactivité peut créer un risque à la rencontre de plusieurs activités. Avant l’intervention d’une entreprise extérieure, les entreprises examinent notamment les interférences entre leurs activités. L’agent applique les consignes qui en résultent et signale les changements. Le document unique d’évaluation des risques professionnels (DUERP) recense les risques évalués par l’employeur.",
            "Une intervention de maintenance dévie les visiteurs vers un passage emprunté par des engins. Signaler le croisement à la coordination, indiquer qui est exposé et demander un itinéraire validé avant de réorienter les visiteurs.",
            "Décrire l’activité, les personnes exposées et ce qui a changé.",new Source[]{COACT,DUERP},
            q("La maintenance a déplacé le balisage. L’itinéraire affiché conduit maintenant dans la zone de travaux. Que faire ?","Suspendre cette orientation et faire confirmer un trajet sûr","Continuer à indiquer le trajet imprimé","Déplacer soi-même la barrière pour rétablir le chemin","Le plan affiché ne correspond plus à la réalité. La coordination doit valider la nouvelle circulation."),
            q("Quel exemple illustre un risque de coactivité ?","Des livreurs traversent une zone où une équipe lave le sol","Une visite est prévue le mois prochain","Un badge arrive à sa date de renouvellement","Le sol rendu glissant par une activité expose les personnes qui en exercent une autre."),
            q("Que consigne le DUERP ?","Les résultats de l’évaluation des risques professionnels","Les prêts de trousseaux du poste","Les entrées quotidiennes de tous les fournisseurs","L’employeur y transcrit les résultats de son évaluation des risques."),
            q("À quoi sert l’inspection commune préalable avec une entreprise extérieure ?","À examiner ensemble les lieux et les risques d’interférence","À signer la réception définitive des travaux","À remplacer la formation de chaque intervenant","Les entreprises peuvent ainsi définir les mesures adaptées aux interactions sur le site.")),
        new Lesson("bidons","Risque chimique sur site industriel",
            "Les inscriptions ne sont pas visibles sur la photo. Peut-on en déduire le contenu ?",
            "Le règlement européen CLP encadre la classification, l’étiquetage et l’emballage des substances et mélanges. Sur une étiquette, distinguer l’identification du produit, les indications de danger et les conseils de prudence. Face à une fuite inconnue, rester à distance, s’éloigner du danger et alerter selon le plan du site sans manipuler le récipient.",
            "Depuis un endroit sûr, indiquer « Local de stockage B, liquide visible au sol près de deux récipients, produit inconnu ». Préciser les personnes éventuellement exposées. Ne pas revenir chercher une étiquette.",
            "Un aspect ou une couleur ne suffit jamais à identifier un produit.",new Source[]{CHEM,FIRST,PROGRAM},
            q("Tu aperçois un écoulement sous un bidon sans identification lisible. Que transmettre depuis un point sûr ?","Le lieu, ce que tu vois et les expositions connues, sans supposer le produit","Le nom du produit habituellement stocké comme une certitude","Une estimation après avoir approché le bidon pour sentir le liquide","L’identification incertaine doit être signalée comme telle. S’approcher ou sentir peut exposer l’agent."),
            q("Sur une étiquette CLP, que décrit une mention de danger ?","La nature du danger associé au produit","Le nom de l’entreprise de surveillance","L’autorisation d’entrer dans le stockage","La mention caractérise un danger. Les conseils de prudence indiquent les précautions recommandées."),
            q("Que signifie FDS dans le contexte des produits chimiques ?","Fiche de données de sécurité","Feuille de distribution du stock","Fiche de disponibilité du service","La fiche de données de sécurité complète les informations sur les dangers et les mesures de prévention."),
            q("Le contenant photographié est opaque et fermé. Quelle conclusion tirer du seul cliché ?","Le contenu reste à identifier","Le produit est sans danger","Le récipient est nécessairement vide","Une photo ne prouve ni le contenu ni l’absence de danger.")),
        new Lesson("issue","Incendie, alarme et alerte",
            "Des cartons gênent un dégagement. Comment rendre compte de l’anomalie ?",
            "L’alarme avertit les occupants. L’alerte transmet la demande d’intervention aux secours. Connaître les consignes du site, les cheminements et le rôle attribué à son poste. Signaler sans délai les dégagements encombrés et suivre le rétablissement. En évacuation, tenir compte des personnes qui ont besoin d’une assistance prévue par l’organisation.",
            "Hors sinistre, à 9 h 10, des cartons réduisent le passage devant la sortie B. Signaler la gêne et demander le dégagement. À 9 h 22, constater que le passage est libre avant de clôturer l’anomalie.",
            "Distinguer occupants à prévenir, secours à alerter et situation à suivre.",new Source[]{FIRE,FIRST},
            q("En ronde hors sinistre, un prestataire promet d’enlever des cartons devant une issue dans la matinée. Comment assurer le suivi ?","Signaler la gêne, demander le dégagement immédiat et vérifier le résultat","Clôturer dès la promesse de retrait","Reporter le contrôle à la prochaine visite annuelle","Une promesse ne rétablit pas le passage. Il faut vérifier la levée de l’anomalie."),
            q("À qui l’alarme incendie s’adresse-t-elle en premier lieu ?","Aux occupants concernés","Uniquement au service de facturation","Uniquement aux secours publics","L’alarme avertit les personnes qui doivent appliquer les consignes du site."),
            q("L’alarme retentit. Peut-on en déduire que les secours publics ont reçu l’alerte ?","Non, il faut s’assurer que l’alerte prévue est effectuée","Oui, dans tout bâtiment sans exception","Oui, dès que quelqu’un rejoint le point de rassemblement","L’alarme et la transmission de l’alerte ont deux fonctions distinctes."),
            q("Au rassemblement, une personne manque à l’appel. Quelle information transmettre ?","Son dernier emplacement connu et la source de l’information","Une confirmation de sa sortie sans vérification","Uniquement le nombre de places de stationnement libres","Transmettre ce qui est connu au responsable et aux secours facilite le suivi sans se réexposer.")),
        new Lesson("soutien","Après un incident et soutien à l’équipe",
            "Une collègue reste bouleversée après un incident. Comment lui proposer du soutien ?",
            "Une fois le danger écarté, ne pas laisser seule une personne en difficulté. Écouter sans imposer de récit détaillé. Prévenir l’encadrement, organiser le relais et solliciter l’aide adaptée selon l’état observé. Distinguer l’accompagnement individuel confidentiel du retour d’expérience collectif sur le travail.",
            "Après une altercation verbale, une collègue tremble. Un responsable organise sa relève et propose un accompagnement. Plus tard, l’équipe examine le problème d’attente à l’accueil et fixe une action de prévention à vérifier.",
            "Soutenir la personne maintenant. Analyser ensuite les conditions de travail.",new Source[]{SUPPORT,FIRST,SECRET},
            q("Après une altercation terminée, un collègue très éprouvé n’arrive plus à assurer l’accueil. Que faire ?","Rester avec lui, demander le relais et organiser l’aide adaptée","Lui demander de tenir seul jusqu’à la fin du service","Exiger un récit devant le public avant la relève","La priorité est l’accompagnement immédiat. Le compte rendu peut être organisé après la prise en charge."),
            q("Quelle phrase facilite une première écoute ?","« Je reste avec toi. De quoi as-tu besoin maintenant ? »","« Ce n’était rien, oublie »","« Tu dois tout raconter au groupe tout de suite »","Une question ouverte laisse la personne exprimer ses besoins sans minimiser son vécu."),
            q("Quel objectif donner au retour d’expérience collectif ?","Identifier un facteur de risque et suivre une mesure concrète","Désigner publiquement le collègue le plus ému","Lire les informations médicales à toute l’équipe","L’analyse du travail aide à prévenir la répétition sans exposer des informations privées."),
            q("Quel élément inscrire dans un suivi opérationnel après l’incident ?","L’heure du relais et le responsable prévenu","Un diagnostic supposé sur le collègue","La totalité des confidences personnelles reçues","Le suivi retrace les actions utiles au service en respectant la confidentialité."))
    };
    static final class Item {
        final Lesson lesson;
        final Question question;
        final String key;
        final boolean practical;
        Item(Lesson lesson,int index){
            this.lesson=lesson;practical=index<0;
            question=practical?lesson.scenario:lesson.quiz[index];
            key=lesson.id+"."+(practical?"cas":"q"+index);
        }
    }
    static List<Item> series(Lesson focus,boolean practical){
        List<Item> list=new ArrayList<>();
        for(Lesson l:LESSONS)if(focus==null||l==focus){
            if(practical)list.add(new Item(l,-1));
            else for(int i=0;i<l.quiz.length;i++)list.add(new Item(l,i));
        }
        Collections.shuffle(list);
        return list;
    }
    enum Mode {
        CASES("24 cas pratiques"), QUIZ("QCM · 72 questions"), EXPRESS("Série express · 10 questions");
        final String label;
        Mode(String label){this.label=label;}
        List<Item> draw(){
            List<Item> pool=series(null,this==CASES);
            if(this!=EXPRESS)return pool;
            List<Item> sample=new ArrayList<>();
            Set<String> seen=new HashSet<>();
            for(Item item:pool){
                if(seen.add(item.lesson.id))sample.add(item);
                if(sample.size()==10)break;
            }
            return sample;
        }
        // Les clés stables permettent de reconstituer une série sans stocker les textes.
        Session restore(String data){
            if(data==null||data.isEmpty())return null;
            String[] entries=data.split(",",-1);
            Map<String,Item> pool=new HashMap<>();
            for(Item item:series(null,this==CASES))pool.put(item.key,item);
            if(entries.length!=(this==EXPRESS?10:pool.size()))return null;
            Set<String> topics=new HashSet<>();
            List<Item> order=new ArrayList<>();
            int answered=0;
            for(String entry:entries){
                if(entry.length()<2)return null;
                Item item=pool.remove(entry.substring(1));
                if(item==null||(this==EXPRESS&&!topics.add(item.lesson.id)))return null;
                char flag=entry.charAt(0);
                if(flag!='?'){
                    if(answered!=order.size()||(flag!='+'&&flag!='-'))return null;
                    answered++;
                }
                order.add(item);
            }
            if(answered==order.size())return null;
            Session result=new Session(order,this);
            result.answered=answered;
            for(int i=0;i<answered;i++)if(entries[i].charAt(0)=='-')result.errors.add(order.get(i));
            return result;
        }
    }
    static final class Session {
        final List<Item> items,errors=new ArrayList<>();
        final Mode mode;
        int answered;
        Session(List<Item> items){this(items,null);}
        Session(List<Item> items,Mode mode){this.items=new ArrayList<>(items);this.mode=mode;}
        String snapshot(){
            StringBuilder out=new StringBuilder();
            for(int i=0;i<items.size();i++){
                if(i>0)out.append(',');
                Item item=items.get(i);
                out.append(i>=answered?'?':errors.contains(item)?'-':'+').append(item.key);
            }
            return out.toString();
        }
        boolean submit(Item current,String choice){
            if(answered>=items.size()||items.get(answered)!=current||!Arrays.asList(current.question.correct,current.question.other,current.question.third).contains(choice))return false;
            if(!current.question.correct.equals(choice))errors.add(current);
            answered++;
            return true;
        }
        int score(){return answered-errors.size();}
        double grade(){return answered==0?0:score()*20.0/answered;}
    }
}
