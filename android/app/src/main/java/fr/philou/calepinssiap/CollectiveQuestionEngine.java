package fr.philou.calepinssiap;
import java.util.*;
import java.util.regex.*;

/** Deterministic retrieval, no generated legal statements and no network request. */
final class CollectiveQuestionEngine {
    static final class Result {
        final List<CollectiveAgreement.Entry> entries;
        final boolean identity, needsDetails;
        Result(List<CollectiveAgreement.Entry> entries,boolean identity,boolean needsDetails){
            this.entries=Collections.unmodifiableList(new ArrayList<>(entries));this.identity=identity;this.needsDetails=needsDetails;
        }
    }
    private static final class Rule {
        final String title;final String[] phrases;
        Rule(String title,String... phrases){this.title=title;this.phrases=phrases;}
    }
    private static final Rule[] RULES={
        new Rule("Travail le 1er mai","1er mai","premier mai","1 mai"),
        new Rule("Jour férié travaillé","ferie","feries"),
        new Rule("Dimanches de repos à temps plein","dimanches libres","dimanche libre","dimanches de repos","dimanche de repos","week end","weekend"),
        new Rule("Coupure entre deux prises de poste","coupure","coupures","service coupe","vacation coupee","interruption non remuneree"),
        new Rule("Exceptions au minimum de six heures","astreinte","visite medicale","temps partiel therapeutique","vacation courte","minimum 6 h"),
        new Rule("Panier et vacation de 12 heures","panier","paniers","prime repas","indemnite repas"),
        new Rule("Prime d’étalement des vacances","etalement","prime vacances","prime de vacances","prime conges","prime de conges","4 pour cent"),
        new Rule("Congés payés et fractionnement","fractionnement","fractionner","cinquieme semaine","5e semaine"),
        new Rule("Rentrée scolaire","rentree","rentree des classes"),
        new Rule("Enfant malade ou hospitalisé","enfant malade","enfant hospitalise","garde enfant","garde d enfant","enfants malades"),
        new Rule("Congé légal pour enfant malade","enfant malade","enfant hospitalise","garde enfant","garde d enfant","enfants malades"),
        new Rule("Ordre des départs en congé","prioritaire","priorites","ordre des departs","meme date","conges simultanes","priorite conges"),
        new Rule("Solde N-1 et congés non pris","n 1","n1","reliquat","report","solde conges","solde de conges","solde des conges","conges restants","conges non pris","date limite"),
        new Rule("Dates de congés et modification","dates de conges","deplacer mes conges","modifier mes conges","poser mes conges","annuler mes conges","refus de conges"),
        new Rule("Jours ouvrables et jours ouvrés","ouvres","ouvrables","ouvrable","ouvre","decompte conges"),
        new Rule("Coefficients en magasin","magasin","arriere caisse","prevention vols"),
        new Rule("Coefficients en télésurveillance","telesurveillance","tele surveillance"),
        new Rule("Incendie industriel et coefficient","industriel","industrielle"),
        new Rule("Vérifier sa fiche de paie","fiche de paye","fiche de paie","bulletin","erreur de paie","erreur de salaire"),
        new Rule("Modification du planning et délai de prévenance","planning","changer mon planning","modification du planning","delai de prevenance","horaire modifie","changement horaire","changer mes horaires","modifier mes horaires","changement d horaires"),
        new Rule("Ajustement ponctuel du service","planning","delai de prevenance","ajustement ponctuel","heures ajoutees","service supplementaire","refuser une vacation"),
        new Rule("Réduction du délai avec consentement","delai de prevenance","consentement","planning","accord du salarie"),
        new Rule("Communication du planning initial","planning initial","remise du planning","communication du planning"),
        new Rule("Changement de prestataire et reprise du personnel","prestataire","reprise du personnel","transfert","perte de marche","changement de marche"),
        new Rule("Pause de vingt minutes","pause","pauses","temps de pause","pause repas"),
        new Rule("Vacation de douze heures","12 h","12 heures","douze heures","vacation de 12"),
        new Rule("Limites hebdomadaires de la branche","48 heures","48 h","46 heures","duree maximale","limite hebdomadaire"),
        new Rule("Repos entre deux services","repos quotidien","repos entre","entre deux vacations","entre deux services","temps de repos"),
        new Rule("Durée minimale de période de travail","vacation de 4 heures","vacation de 5 heures","duree minimale","minimum de 6 heures","vacation courte"),
        new Rule("Repos compensateur de nuit","repos de nuit","repos compensateur de nuit","repos travail de nuit"),
        new Rule("Majoration du dimanche","dimanche","dimanches","dominical"),
        new Rule("Indemnité de panier générale","panier","prime repas"),
        new Rule("Panier sûreté aéroportuaire","panier aeroportuaire","annexe viii"),
        new Rule("Entretien des tenues","entretien des tenues","prime tenue","uniforme","tenue de travail"),
        new Rule("Indemnité cynophile","prime chien","indemnite cynophile","entretien chien"),
        new Rule("Congés acquis pendant maladie non professionnelle","conges maladie","conges pendant maladie","conges pendant un arret","conges arret maladie"),
        new Rule("Report des congés en cas de maladie","report des conges","report de conges","conges non pris"),
        new Rule("Acquisition des congés payés","conges payes","acquisition des conges","jours ouvrables","jours de conge"),
        new Rule("Durée légale hebdomadaire","35 heures","35 h","duree legale"),

        new Rule("Coefficients minimaux SSIAP 1, 2 et 3","ssiap","chef d equipe incendie","chef de service incendie","agent incendie"),
        new Rule("Coefficients surveillance","aps","agent qualifie","agent confirme","chef de poste","cynophile","agent mobile","coefficient surveillance"),
        new Rule("Salaire minimum et coefficient","salaire","salaires","smic","grille salariale","minimum conventionnel","paye","paie","remuneration","coefficient","coefficients"),
        new Rule("Prime d’ancienneté","prime anciennete","prime d anciennete","prime d anciennete apres","anciennete prime"),
        new Rule("Vacations et amplitude","vacation","vacations","amplitude","periode de travail","12 heures","12 h","service coupe"),
        new Rule("Travail du dimanche","dimanche","dimanches","dominical"),
        new Rule("Travail de nuit","nuit","nuits","nocturne","nocturnes"),
        new Rule("Heures supplémentaires et repos","heures supplementaires","heure supplementaire","heures sup","repos compensateur","contingent","heures en plus"),
        new Rule("Primes et indemnités","panier","repas","indemnites","indemnite","prime","primes"),
        new Rule("Congés payés et fractionnement","conges","conge","vacances","fractionnement","jours de conge","jours de vacances"),
        new Rule("Congés supplémentaires","conges anciennete","conges d anciennete","conges pour anciennete","jours anciennete","conges supplementaires"),
        new Rule("Mariage, naissance, décès et absences","mariage","naissance","deces","enfant malade","evenements familiaux","pacse","pacs","rentree scolaire"),
        new Rule("Durée et renouvellement","periode d essai","periode essai","renouvellement essai","essai"),
        new Rule("Calcul de l’ancienneté","anciennete","reprise anciennete"),
        new Rule("Préavis de licenciement","preavis","licenciement"),
        new Rule("Arrêt maladie pendant l’essai","maladie pendant l essai","malade pendant l essai")
    };
    private static final Set<String> STOP=new HashSet<>(Arrays.asList(
        "a","au","aux","de","du","des","d","l","le","la","les","un","une","et","ou","en","sur","pour","par","dans","avec","sans","que","qu","qui","quel","quelle","quels","quelles","quoi","est","sont","ce","c","ces","mon","ma","mes","moi","je","j","me","il","elle","on","nous","vous","ai","as","ont","peut","puis","dois","doit","combien","comment","quand","avoir","droit","droits","suis","etre","faire","convention","collective","idcc","1351","securite","prevention","branche","salarié","salarie","employeur","entreprise","travail","travaille","ans","annees","an","bonjour","merci","svp","stp","savoir","dit","dis"));
    private static boolean phrase(String text,String p){return (" "+text+" ").contains(" "+p+" ");}
    private static CollectiveAgreement.Entry findTitle(String title){
        for(CollectiveAgreement.Entry e:CollectiveAgreement.ENTRIES)if(e.title.equals(title))return e;return null;
    }
    private static String aliases(String q){
        return q.replace("s s i a p","ssiap").replaceAll("ssiap([123])","ssiap $1")
            .replaceAll("\\b(\\d{1,2})h(?:00)?\\b","$1 h")
            .replaceAll("\\b(cp|c p)\\b","conges payes")
            .replaceAll("\\b(coef|coeff)(?:icient)?(\\d{3})?\\b","coefficient $2")
            .replaceAll("\\b(am|exploitation)(\\d{3})\\b","$1 $2")
            .replaceAll("\\b(planing|plannings|plannning|planin)\\b","planning")
            .replaceAll("\\b(vac|vacs|vaction)\\b","vacation")
            .replaceAll("\\b(ancienete|anciente)\\b","anciennete")
            .replaceAll("\\b(hs|heures supp)\\b","heures sup")
            .replaceAll("\\bart ","article ").replaceAll(" +"," ").trim();
    }
    static List<CollectiveAgreement.Entry> search(String raw,int theme){
        String q=aliases(ProfessionalSearch.normalize(raw));
        List<CollectiveAgreement.Entry> matches=new ArrayList<>();
        List<CollectiveAgreement.Entry> answers=q.length()<2?Collections.emptyList():answer(q).entries;
        Map<CollectiveAgreement.Entry,Integer> scores=new HashMap<>();
        for(CollectiveAgreement.Entry e:CollectiveAgreement.ENTRIES){
            if(theme>0&&!e.theme.equals(CollectiveAgreement.THEMES[theme]))continue;
            if(q.isEmpty()){matches.add(e);continue;}
            String title=ProfessionalSearch.normalize(e.title);
            int rank=ProfessionalSearch.rank(title,ProfessionalSearch.normalize(e.code+" "+e.title+" "+e.summary+" "+e.theme+" IDCC 1351"),q);
            int pos=answers.indexOf(e);
            if(pos>=0)rank=Math.max(rank,900-pos);
            if(rank>=0){matches.add(e);scores.put(e,rank);}
        }
        if(!q.isEmpty())matches.sort((a,b)->Integer.compare(scores.get(b),scores.get(a)));
        return matches;
    }
    static Result answer(String raw){
        String q=ProfessionalSearch.normalize(raw);
        if(q.length()<2)return new Result(Collections.emptyList(),false,true);
        boolean identity=phrase(q,"idcc")||phrase(q,"brochure")||phrase(q,"numero de convention")||phrase(q,"numero convention")||phrase(q,"3196");
        boolean precision=q.matches(".*\\b(combien|montant|taux|pourcentage|calcul|calcule|euros|brut|net|legal|illegal|obligatoire|202[0-9])\\b.*");
        LinkedHashSet<CollectiveAgreement.Entry> hits=new LinkedHashSet<>();
        Matcher articles=Pattern.compile("\\barticle\\s+([1-9]|1[0-4])\\b(?!\\s+\\d)").matcher(q);
        while(articles.find()){
            String code="Article "+articles.group(1);
            for(CollectiveAgreement.Entry e:CollectiveAgreement.ENTRIES)if(e.code.equals(code))hits.add(e);
        }
        // Specific compound topics precede generic terms, and generic hits are
        // omitted when a more useful specific rule already covers that topic.
        String alias=aliases(q);
        Matcher sub=Pattern.compile("\\b(?:article )?([679]) (\\d{2})( bis)?\\b").matcher(alias);
        while(sub.find()){
            String code=sub.group(1)+" "+sub.group(2);
            for(CollectiveAgreement.Entry e:CollectiveAgreement.ENTRIES)
                if(phrase(ProfessionalSearch.normalize(e.code),code))hits.add(e);
        }
        if(phrase(alias,"l3141 5 1")||phrase(alias,"l 3141 5 1"))hits.add(findTitle("Congés acquis pendant maladie non professionnelle"));
        for(CollectiveAgreement.Entry e:CollectiveAgreement.ENTRIES){
            String code=ProfessionalSearch.normalize(e.code);
            if(code.startsWith("art l")&&alias.replace(" ","").contains(code.substring(4).replace(" ","")))hits.add(e);
        }
        boolean sunday=alias.matches(".*\\b(dimanches?|dominical)\\b.*");
        boolean night=alias.matches(".*\\b(nuits?|nocturnes?)\\b.*");
        boolean leave=phrase(alias,"conge")||phrase(alias,"conges");
        boolean trial=phrase(alias,"essai");
        if(sunday&&night)hits.add(findTitle("Cumul nuit et dimanche"));
        if(sunday&&phrase(alias,"repos"))hits.add(findTitle("Dimanches de repos à temps plein"));
        if(night&&phrase(alias,"repos"))hits.add(findTitle("Repos compensateur de nuit"));
        if(leave&&alias.matches(".*\\b(priorite|prioritaire|conjoint|conjointe|simultanes|couple|pacs)\\b.*"))hits.add(findTitle("Ordre des départs en congé"));
        if(leave&&alias.matches(".*\\b(annuler|annulation|changer|modification|modifie|modifier|imposer|refuser|refuse|decaler|poser|dates|deplacer)\\b.*"))hits.add(findTitle("Dates de congés et modification"));
        if(!leave&&!trial&&(phrase(alias,"arret maladie")||phrase(alias,"arret de travail")))hits.add(findTitle("Prévenir le poste en cas d’arrêt maladie"));
        if(alias.matches(".*\\b(vacation|vacations)\\b.*\\b([1-5]) (h|heures)\\b.*"))hits.add(findTitle("Durée minimale de période de travail"));
        if(alias.matches(".*\\b(am|exploitation|maitrise) [1-8][0-9]{2}\\b.*"))hits.add(findTitle("Salaire minimum et coefficient"));
        boolean seniorityPrime=phrase(alias,"anciennete")&&phrase(alias,"prime");
        boolean seniorityLeave=phrase(alias,"anciennete")&&(phrase(alias,"conges")||phrase(alias,"conge"));
        boolean illness=phrase(alias,"maladie")&&(phrase(alias,"essai")||phrase(alias,"periode d essai"));
        boolean leaveIllness=(phrase(alias,"conges")||phrase(alias,"conge"))&&(phrase(alias,"maladie")||phrase(alias,"arret maladie"));
        if(leaveIllness&&(phrase(alias,"report")||phrase(alias,"reporter")))hits.add(findTitle("Report des congés en cas de maladie"));
        if(leaveIllness)hits.add(findTitle("Congés acquis pendant maladie non professionnelle"));
        if(seniorityPrime)hits.add(findTitle("Prime d’ancienneté"));
        if(seniorityLeave)hits.add(findTitle("Congés supplémentaires"));
        if(illness)hits.add(findTitle("Arrêt maladie pendant l’essai"));
        for(Rule rule:RULES){
            if(!illness&&rule.title.equals("Arrêt maladie pendant l’essai"))continue;
            if(!leaveIllness&&rule.title.equals("Report des congés en cas de maladie")&&!phrase(alias,"maladie"))continue;
            if((leaveIllness&&rule.title.equals("Arrêt maladie pendant l’essai"))||(seniorityPrime&&(rule.title.equals("Primes et indemnités")||rule.title.equals("Calcul de l’ancienneté")))
                ||(seniorityLeave&&(rule.title.equals("Congés payés et fractionnement")||rule.title.equals("Calcul de l’ancienneté")))
                ||(illness&&rule.title.equals("Durée et renouvellement")))continue;
            for(String p:rule.phrases)if(phrase(alias,p)){
                CollectiveAgreement.Entry e=findTitle(rule.title);if(e!=null)hits.add(e);break;
            }
        }
        for(CollectiveAgreement.Entry e:CollectiveAgreement.ENTRIES){String code=ProfessionalSearch.normalize(e.code);if(q.equals(code)||alias.equals("article "+code.replace("ccn art ","")))hits.add(e);}
        hits.remove(null);
        // Fallback: only exact title/code match or multiple significant title
        // words, never random matches against an entire long summary.
        if(hits.isEmpty()){
            ArrayList<String> words=new ArrayList<>();
            for(String w:q.split(" "))if(w.length()>2&&!STOP.contains(w)&&!w.matches("[0-9]+"))words.add(w);
            for(CollectiveAgreement.Entry e:CollectiveAgreement.ENTRIES){
                String t=ProfessionalSearch.normalize(e.title+" "+e.code);
                if(q.equals(ProfessionalSearch.normalize(e.title))||q.equals(ProfessionalSearch.normalize(e.code))){hits.add(e);continue;}
                int count=0;for(String w:words)if(phrase(t,w))count++;
                if(count>=2&&count==words.size())hits.add(e);
            }
        }
        ArrayList<CollectiveAgreement.Entry> output=new ArrayList<>(hits);
        if(output.size()>5)output=new ArrayList<>(output.subList(0,5));
        return new Result(output,identity,precision||output.size()>1);
    }
    static String document(Result result){
        StringBuilder b=new StringBuilder("IDCC 1351 — Réponse documentaire hors connexion\n");
        if(result.identity)b.append("\nConvention du 15 février 1985 · IDCC 1351 · brochure 3196.\n");
        if(result.entries.isEmpty()&&!result.identity)b.append("\nAucune réponse suffisamment documentée dans les fiches embarquées. Consultez le texte officiel ou précisez votre question.\n");
        for(CollectiveAgreement.Entry e:result.entries)b.append("\n").append(e.theme.equals("Code du travail")?"[Code du travail] ":"[Convention / branche] ").append(e.title).append("\n").append(e.summary).append("\nRéférence : ").append(e.code).append("\n").append(e.url).append("\n");
        if(result.needsDetails)b.append("\nCes repères ne permettent pas de conclure automatiquement à votre droit individuel ni de calculer un montant. Vérifiez la date, la catégorie, le contrat et les accords applicables.\n");
        return b.append("\n").append(CollectiveAgreement.CHECKED).append("\n").append(CollectiveAgreement.NOTICE).toString();
    }
}
