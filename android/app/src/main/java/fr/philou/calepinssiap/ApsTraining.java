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
        String asset(){return "surete/"+id+".webp";}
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
            q("Une erreur d’horaire est découverte après rédaction. Que privilégier ?","Une rectification traçable selon la procédure","Une modification discrète sans explication","La suppression complète du rapport","Une correction datée préserve l’historique et permet de comprendre le changement."))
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
    static final class Session {
        final List<Item> items,errors=new ArrayList<>();
        int answered;
        Session(List<Item> items){this.items=new ArrayList<>(items);}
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
