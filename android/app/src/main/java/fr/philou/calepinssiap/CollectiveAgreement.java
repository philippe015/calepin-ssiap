package fr.philou.calepinssiap;
final class CollectiveAgreement {
    static final String OFFICIAL="https://www.legifrance.gouv.fr/conv_coll/id/KALICONT000005635405";
    static final String GUIDE="https://code.travail.gouv.fr/convention-collective/1351-entreprises-de-prevention-et-de-securite";
    static final String CLASSIFICATION="https://www.legifrance.gouv.fr/conv_coll/article/KALIARTI000053471146";
    static final String CHECKED="Sources consultées le 7 décembre 2026. Vérifiez la version applicable à la date des faits, les accords d’entreprise et le contrat.";
    static final String NOTICE="Repères de consultation, pas le texte intégral ni un avis juridique. Le champ d’application dépend notamment de l’activité principale de l’employeur, pas du seul diplôme SSIAP. Les liens officiels nécessitent Internet.";
    static final String[] THEMES={"Tous","Texte de base","Classification","Temps de travail","Rémunération","Congés","Contrat"};
    static final class Entry {
        final String theme,code,title,summary,url;
        Entry(String theme,String code,String title,String summary,String url){this.theme=theme;this.code=code;this.title=title;this.summary=summary;this.url=url;}
    }
    static Entry base(int n,String title,String summary){return new Entry("Texte de base","Article "+n,title,summary+" Ouvrir le sommaire officiel et sélectionner cet article.",OFFICIAL);}
    static final Entry[] ENTRIES={
        base(1,"Champ d’application","Identifier les activités et employeurs relevant de la branche."),
        base(2,"Application de la convention","Vérifier les modalités d’application des dispositions conventionnelles."),
        base(3,"Interprétation et conciliation","Repérer les mécanismes paritaires de traitement des questions d’interprétation."),
        base(4,"Droit syndical","Consulter les dispositions relatives à l’exercice des droits syndicaux."),
        base(5,"Représentation du personnel","Examiner les dispositions conventionnelles et le Code du travail actuel."),
        base(6,"Emploi","Rechercher les dispositions concernant la relation de travail."),
        base(7,"Réglementation du travail","Consulter les règles de temps de travail, absences et congés, avec leurs avenants."),
        base(8,"Classifications","Identifier la catégorie professionnelle et le coefficient correspondant à l’emploi."),
        base(9,"Rémunération","Vérifier les minima et les accessoires de rémunération applicables."),
        base(10,"Hygiène et conditions de travail","Repérer les dispositions relatives à la santé et à la sécurité au travail."),
        base(11,"Sécurité professionnelle","Consulter les dispositions de protection professionnelle."),
        base(12,"Changement de situation de l’employeur","Examiner les textes applicables lors d’un changement juridique ou de prestataire."),
        base(13,"Formation professionnelle","Consulter les dispositions et accords concernant la formation."),
        base(14,"Prévoyance","Vérifier les garanties en vigueur et leurs textes complémentaires."),
        new Entry("Classification","Accord 26/09/2016 · annexe II","Coefficients minimaux SSIAP 1, 2 et 3","Filière incendie : agent des services de sécurité incendie 140 ; chef d’équipe AM 150 ; chef de service SSIAP 3 AM 235. Ces classifications minimales concernent les emplois effectivement occupés sous réserve des conditions de l’accord. AM signifie agent de maîtrise. Version consultée en vigueur depuis le 1er mars 2026.",CLASSIFICATION),
        new Entry("Classification","Accord 26/09/2016 · annexe II","Coefficients surveillance","Agent qualifié 120, agent confirmé 130, chef de poste 140, agent cynophile 140 et agent mobile 140. Vérifier la définition de l’emploi repère et les conditions de l’accord avant de conclure à un droit.",CLASSIFICATION),
        new Entry("Temps de travail","Accord 01/04/2021 · avenant 03/09/2025","Vacations et amplitude","L’avenant du 3 septembre 2025 distingue période de travail et amplitude. Consulter le texte, sa date d’effet et les cas exclus avant de calculer la rémunération d’une vacation.", "https://www.legifrance.gouv.fr/conv_coll/id/KALITEXT000053576553?idConteneur=KALICONT000005635405"),
        new Entry("Temps de travail","Accord 29/10/2003","Travail du dimanche","Consulter les contreparties du travail dominical et les dispositions particulières, notamment celles de la sûreté aéroportuaire. Vérifier également l’accord applicable dans l’entreprise.","https://code.travail.gouv.fr/contribution/1351-travail-du-dimanche-quelle-contrepartie"),
        new Entry("Temps de travail","Avenant 25/09/2001","Travail de nuit","Le sommaire officiel comporte un avenant relatif au travail nocturne. Vérifier les règles en vigueur, les conditions d’application, les repos et les contreparties sans assimiler toutes les heures de nuit à un même régime.",OFFICIAL),
        new Entry("Temps de travail","Article 7 · annexe I","Heures supplémentaires et repos","Identifier l’accord d’aménagement du temps de travail applicable, le décompte des heures, les repos et les plafonds légaux. Ne pas déduire une majoration du seul nombre d’heures d’une vacation.",OFFICIAL),
        new Entry("Rémunération","Article 9.03","Prime d’ancienneté","Selon la fiche du ministère, les salariés hors cadres sont concernés après quatre ans ; les taux progressent à 2 %, 5 %, 8 %, 10 % et 12 % aux seuils de 4, 7, 10, 12 et 15 ans. La base est le minimum conventionnel de la qualification, non le salaire réel. Vérifier le mois d’effet et les dispositions applicables.","https://code.travail.gouv.fr/contribution/1351-quand-le-salarie-a-t-il-droit-a-une-prime-danciennete-quel-est-son-montant"),
        new Entry("Rémunération","Accords salaires","Salaire minimum et coefficient","Comparer le coefficient et la catégorie du bulletin de paie avec la grille applicable au mois travaillé et le SMIC en vigueur. L’accord du 25 septembre 2023 couvre les revalorisations 2024 à 2026 ; vérifier les textes postérieurs. Aucun montant automatique n’est figé dans cette fiche.","https://www.legifrance.gouv.fr/conv_coll/id/KALIARTI000049067304/"),
        new Entry("Rémunération","Primes conventionnelles","Primes et indemnités","Consulter les conditions propres à chaque prime : ancienneté, étalement des vacances, panier et autres indemnités selon la situation. Ne pas supposer qu’une prime est due pour chaque vacation.","https://code.travail.gouv.fr/contribution/1351-quelles-sont-les-primes-prevues-par-la-convention-collective"),
        new Entry("Congés","Article 7.04 · congés","Congés payés et fractionnement","Le Code du travail numérique ne relève pas de règle de branche particulière concernant les jours de fractionnement. Vérifier les règles légales et un éventuel accord d’entreprise avant de calculer ces jours.","https://code.travail.gouv.fr/contribution/1351-conges-payes-les-jours-supplementaires-pour-fractionnement"),
        new Entry("Congés","Congés pour ancienneté","Congés supplémentaires","Le guide ministériel identifie des droits supplémentaires pour agents de maîtrise et cadres selon leur ancienneté. Vérifier la catégorie, les seuils et la date d’appréciation.","https://code.travail.gouv.fr/contribution/1351-conges-supplementaires-pour-anciennete"),
        new Entry("Congés","Événements familiaux","Mariage, naissance, décès et absences","Des congés liés aux événements familiaux existent sans ancienneté sous conditions et justificatifs. Consulter le détail des durées et dispositions spécifiques, notamment rentrée scolaire et enfant malade.","https://code.travail.gouv.fr/contribution/les-conges-pour-evenements-familiaux/1351-entreprises-de-prevention-et-de-securite"),
        new Entry("Contrat","Période d’essai","Durée et renouvellement","Le renouvellement conventionnel de l’essai d’un CDI est encadré : il n’est pas automatique et ne peut intervenir qu’une fois, sous les conditions applicables. Vérifier le contrat et l’accord.","https://code.travail.gouv.fr/contribution/1351-la-periode-dessai-peut-elle-etre-renouvelee"),
        new Entry("Contrat","Ancienneté","Calcul de l’ancienneté","Vérifier les périodes de travail et absences assimilées, ainsi que les éventuelles règles de reprise. Le guide ministériel détaille les périodes prises en compte.","https://code.travail.gouv.fr/contribution/1351-comment-determiner-lanciennete-du-salarie"),
        new Entry("Contrat","Préavis","Préavis de licenciement","Consulter la durée selon la catégorie, l’ancienneté et le motif de rupture. Examiner aussi les cas de dispense ou suspension.","https://code.travail.gouv.fr/contribution/1351-quelle-est-la-duree-de-preavis-en-cas-de-licenciement"),
        new Entry("Contrat","Absence maladie","Arrêt maladie pendant l’essai","Le guide ministériel indique que l’essai est prolongé d’une durée correspondant à l’absence. Consulter les protections contre la rupture liée à l’état de santé et les règles de suspension.","https://code.travail.gouv.fr/contribution/1351-arret-maladie-pendant-la-periode-dessai-quelles-sont-les-regles")
    };
}
