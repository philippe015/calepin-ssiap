package fr.philou.calepinssiap;
import java.text.Normalizer;
import java.util.Locale;
final class SsiapRegulations {
    static final String CHECKED="Sources consultées le 06/12/2026 · résumés pédagogiques non exhaustifs";
    static final String[] THEMES={"Tous les thèmes","ERP","IGH","SSI","Désenfumage","Moyens de secours"};
    static final class Entry {
        final String theme,code,title,summary,url,question,correct,wrong1,wrong2;
        Entry(String theme,String code,String title,String summary,String id,String question,String correct,String wrong1,String wrong2){
            this.theme=theme;this.code=code;this.title=title;this.summary=summary;
            this.url=id.startsWith("LEGISCTA")?"https://www.legifrance.gouv.fr/codes/section_lc/JORFTEXT000000290033/"+id+"/":"https://www.legifrance.gouv.fr/codes/article_lc/"+id;
            this.question=question;this.correct=correct;this.wrong1=wrong1;this.wrong2=wrong2;
        }
    }
    static final Entry[] ENTRIES={
        new Entry("ERP","GN 1","Classement des établissements","Le type dépend de l’activité ; les catégories 1 à 4 forment le premier groupe, la 5e le second. Le calcul de l’effectif suit les dispositions du type.","LEGIARTI000045143487","Que détermine le type ERP ?","L’activité","La hauteur de toiture","Le nombre de détecteurs"),
        new Entry("SSI","MS 53","Principes du SSI","Le SSI traite les informations incendie et assure les fonctions de mise en sécurité prévues. Cinq catégories A à E.","LEGIARTI000020317726","Combien de catégories SSI ?","Cinq","Deux","Sept"),
        new Entry("SSI","MS 56","Détection incendie","La détection peut compléter la surveillance humaine ; les installations doivent respecter les normes et prescriptions applicables.","LEGIARTI000020317738","Quel système participe à la détection ?","SDI","RIA","Éclairage normal"),
        new Entry("SSI","MS 59","Mise en sécurité incendie","Le SMSI met en œuvre les fonctions de sécurité à partir des informations de détection, si présente, ou de commandes manuelles.","LEGIARTI000020317740","Quel système assure les fonctions de mise en sécurité ?","SMSI","RIA","Interphone"),
        new Entry("Désenfumage","DF 1","Objet du désenfumage","L’extraction d’une partie des fumées et gaz facilite l’évacuation et peut limiter la propagation et faciliter les secours.","LEGIARTI000020304549","Quel objectif est associé au désenfumage ?","Maintenir les cheminements praticables","Augmenter la charge combustible","Remplacer toutes les issues"),
        new Entry("Désenfumage","DF 2","Documents à fournir","Le dossier technique décrit les équipements de désenfumage, notamment les emplacements des évacuations, amenées d’air et ventilateurs selon le système.","LEGIARTI000020304550","Quel document permet de repérer les équipements ?","Le dossier technique","La fiche de paie","Le registre des visiteurs"),
        new Entry("ERP","CO 25","Compartiments","Cette disposition encadre les compartiments lorsqu’ils sont admis par le règlement ; la séparation, les communications et les issues répondent à des prescriptions spécifiques.","LEGIARTI000020304244","Le compartimentage est-il soumis à des prescriptions ?","Oui, selon le règlement applicable","Non, jamais","Uniquement selon la décoration"),
        new Entry("IGH","GH 49","Système de sécurité incendie","Le règlement IGH prévoit un SSI de catégorie A, option IGH, avec zones de détection automatique. Les modalités dépendent des dispositions applicables.","LEGIARTI000025170231","Quelle catégorie de SSI prévoit GH 49 ?","A","D","E"),
        new Entry("Moyens de secours","MS 14 à MS 17","Robinets d’incendie armés","Ces dispositions encadrent la conception, l’implantation, l’alimentation et les caractéristiques des RIA. Consulter les articles et le dossier du site.","LEGISCTA000020317640","Que signifie RIA ?","Robinet d’incendie armé","Réseau interne d’alarme","Registre incendie annuel")
    };
    static String normalize(String s){return Normalizer.normalize(s,Normalizer.Form.NFD).replaceAll("\\p{M}","").toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]","");}
    static boolean matches(Entry e,String query,int theme){return (theme==0||THEMES[theme].equals(e.theme))&&(normalize(e.code+" "+e.title+" "+e.summary+" "+e.theme).contains(normalize(query))||("MS 14 à MS 17".equals(e.code)&&normalize(query).matches("ms1[4-7]")));}
}
