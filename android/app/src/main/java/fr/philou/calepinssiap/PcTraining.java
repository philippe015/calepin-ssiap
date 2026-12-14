package fr.philou.calepinssiap;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** Support visuel et dialogue fictif de chaque incident. Aucun appel radio réel. */
final class PcTraining {
    static final class Scene {
        final String asset, source, caption, question, fact, assumption;
        Scene(String image,String source,String caption,String question,String fact,String assumption) {
            asset=(image.startsWith("ssiap_")?"cours/":"pcs/")+image+".webp";
            this.source=source;
            this.caption=caption;
            this.question=question;
            this.fact=fact;
            this.assumption=assumption;
        }
    }

    static Scene[] scenes(String id) {
        switch(id) {
            case "erp-feu": return new Scene[]{
                new Scene("reserve","Tableau SSI","Rayonnages de la réserve au niveau 0.","PC, que sait-on à cette heure ?","Signal en réserve, feu non confirmé.","Incendie confirmé dans le magasin."),
                new Scene("fumee","Agent de ronde","Fumée entre les rayonnages.","PC, quel constat l’agent transmet-il ?","Fumée visible, agent en zone sûre.","Feu éteint, réserve accessible."),
                new Scene("issue","Agent de renfort","Des cartons encombrent une sortie.","PC, quel est l’état des passages ?","Un cheminement signalé encombré.","Toutes les sorties sont bloquées."),
                new Scene("ssiap_1_4_6","Secours","Échange à l’entrée du commerce.","PC, quelle difficulté reste à signaler ?","Un obstacle a été signalé pendant la mise en sécurité.","La circulation est rétablie partout.")};
            case "igh-crise": return new Scene[]{
                new Scene("ssiap_1_2_1","Tableau SSI","Tour de bureaux du scénario.","PC, quelle est la localisation du signal ?","Un compartiment du huitième étage.","Tous les compartiments de la tour."),
                new Scene("etage","Agent en étage","Palier de bureaux et fumée à proximité d’une porte.","PC, quel renseignement concerne les occupants ?","Présence signalée au huitième étage.","Étage intégralement évacué."),
                new Scene("ssiap_1_3_2","Interphone","Palier des ascenseurs de l’immeuble.","PC, où se situe la cabine signalée ?","Hors du compartiment sinistré.","Dans le compartiment sinistré."),
                new Scene("ssiap_2_4_2","Secours","Consultation du plan avec un intervenant.","PC, quel incident parallèle figure au bilan ?","Une personne a appelé depuis une cabine arrêtée.","La personne est déjà sortie de la cabine.")};
            case "defaut-ssi": return new Scene[]{
                new Scene("ssiap_1_3_5","Tableau SSI","Façade d’un tableau de signalisation fictif.","PC, quel signal est apparu en premier ?","Un défaut sans signal feu.","Une alarme feu confirmée sur place."),
                new Scene("cale","Agent de ronde","Cale visible au bas d’une porte.","PC, que décrit le témoin ?","Un obstacle maintient la porte ouverte.","La porte a été réparée et vérifiée."),
                new Scene("bureau","Tableau SSI","Vue de la seconde zone de bureaux.","PC, où apparaît la nouvelle alarme ?","Dans une autre zone que celle du défaut.","Sur la ligne déjà signalée en dérangement."),
                new Scene("ssiap_2_1_6","Hiérarchie","Présentation du compte rendu.","PC, que sait-on du premier défaut ?","Il a été signalé, sa résolution reste à confirmer.","Il a disparu à l’apparition de l’alarme.")};
            case "victime": return new Scene[]{
                new Scene("accueil","Accueil","Une personne assise dans le hall d’accueil.","PC, quelle information a été rapportée ?","Un malaise à l’accueil, cause inconnue.","Une intoxication confirmée à l’accueil."),
                new Scene("ssiap_1_3_1","Tableau SSI","Armoires du local technique.","PC, le second événement concerne quel lieu ?","Une alarme dans un local technique.","Une alarme au point d’accueil."),
                new Scene("radio","Liaison radio","Agent équipé d’un poste portatif.","PC, avez-vous des nouvelles de l’agent ?","Aucune réponse, situation à vérifier.","Agent en sécurité, mission terminée."),
                new Scene("relais","Secours","Arrivée des intervenants dans le hall.","PC, quel élément s’ajoute à l’assistance et à l’alarme ?","Une absence de réponse radio a été signalée.","Tous les agents ont confirmé leur retour.")};
            case "travaux": return new Scene[]{
                new Scene("ssiap_2_1_9","Entreprise","Échange avant le travail en atelier.","PC, que manque-t-il au dossier présenté ?","L’équipe ne peut présenter les conditions de sécurité prévues.","Toutes les vérifications sont documentées."),
                new Scene("ssiap_1_4_4","Agent de ronde","Zone de travaux et matériel entreposé.","PC, quel est l’effet du matériel signalé ?","Une circulation est gênée.","Tout l’établissement est inaccessible."),
                new Scene("chantier","Témoin","Fumée dans une zone en travaux.","PC, que peut-on affirmer sur l’origine ?","Fumée signalée, origine non établie.","La fumée provient forcément des travaux."),
                new Scene("ssiap_1_4_2","Responsable","Rédaction du compte rendu d’exercice.","PC, quel est le statut de la reprise ?","Aucune autorisation de reprise n’a été communiquée.","La fin de l’exercice vaut autorisation de reprise.")};
            case "eau": return new Scene[]{
                new Scene("ssiap_2_2_3","Signal technique","Canalisations dans le local de pompage.","PC, quel élément est connu ?","Un défaut hydraulique est signalé.","La cause du défaut a été identifiée."),
                new Scene("eau","Tableau SSI","Illustration d’un écoulement dans une réserve.","PC, quels signaux viennent de parvenir ?","Écoulement et alarme feu.","Fuite isolée sans autre signal."),
                new Scene("entrepot","Agent de ronde","Fumée visible depuis le quai.","PC, quel est le dernier retour du terrain ?","Un feu est confirmé en réserve.","L’extinction complète est confirmée."),
                new Scene("ssiap_2_1_8","Secours","Point sur la situation technique avec un agent.","PC, quel historique transmettre ?","Un défaut hydraulique a précédé l’écoulement.","Aucun défaut avant le signal d’écoulement.")};
            case "accessibilite": return new Scene[]{
                new Scene("ssiap_1_2_2","Tableau SSI","Galerie accessible au public.","PC, où l’alarme est-elle signalée ?","Dans un local voisin de la zone publique.","Dans toutes les boutiques simultanément."),
                new Scene("escalier","Agent en étage","Une personne échange avec l’agente près de l’escalier.","PC, quelle difficulté est signalée ?","Une personne ne peut emprunter seule l’escalier.","Toutes les personnes ont rejoint la sortie."),
                new Scene("passage","Agent en étage","Une barrière bloque un passage.","PC, qu’est-ce qui a changé ?","Un passage prévu est devenu impraticable.","Tous les itinéraires sont à nouveau disponibles."),
                new Scene("plan","Secours","Échange autour d’un plan du bâtiment.","PC, dispose-t-on d’une confirmation de sortie ?","La sortie de la personne assistée reste à confirmer.","La personne a quitté le bâtiment.")};
            case "energie": return new Scene[]{
                new Scene("nuit","Agent de ronde","Couloir privé de son éclairage habituel.","PC, quelle panne est constatée ?","Perte de l’éclairage normal.","Perte confirmée de tous les équipements de sécurité."),
                new Scene("ssiap_1_2_7","Agent de ronde","Exemple de bloc lumineux au-dessus d’une porte.","PC, que signale la ronde ?","Une circulation insuffisamment éclairée.","La totalité des blocs est hors service."),
                new Scene("ssiap_2_2_1","Tableau SSI","Illustration d’un détecteur au plafond.","PC, quel événement se rajoute à la coupure ?","Un signal feu dans un local électrique.","Une confirmation de fausse alarme."),
                new Scene("ssiap_1_4_3","Poste central","Vue du poste de sécurité après le retour du courant.","PC, tout est-il revenu à la normale ?","L’alimentation est revenue, un défaut persiste.","La disparition de tous les défauts est confirmée.")};
            default: throw new IllegalArgumentException(id);
        }
    }

    static final class Session {
        final PcSimulator.Scenario scenario;
        final Scene[] scenes;
        final boolean exam, review;
        final int[] order;
        final String[] choices, notes, times;
        final int[] radioAttempts;
        final boolean[] clarified;
        final long start;
        int cursor, correct, critical;
        boolean finished;
        Session(PcSimulator.Scenario scenario,boolean exam,int[] subset,long start) {
            this.scenario=scenario;
            this.start=start;
            scenes=scenes(scenario.id);
            int n=scenario.steps.length;
            review=subset!=null;
            this.exam=exam&&!review;
            order=review?subset.clone():new int[n];
            if(!review)for(int i=0;i<n;i++)order[i]=i;
            if(order.length==0||scenes.length!=n)throw new IllegalArgumentException();
            for(int i=0;i<order.length;i++)
                if(order[i]<0||order[i]>=n||(i>0&&order[i]<=order[i-1]))throw new IllegalArgumentException();
            choices=new String[n];notes=new String[n];Arrays.fill(notes,"");
            times=new String[n];radioAttempts=new int[n];clarified=new boolean[n];
        }
        int index(){return order[cursor];}
        int total(){return order.length;}
        int answered(){int n=0;for(int i:order)if(choices[i]!=null)n++;return n;}
        boolean expired(long now){return exam&&now-start>=PcSimulator.EXAM_SECONDS*1000L;}
        boolean decide(int i,String choice,long now){
            if(finished||expired(now)||i!=index()||choices[i]!=null)return false;
            PcSimulator.Step s=scenario.steps[i];
            if(!s.accepts(choice)&&!s.wrong1.equals(choice)&&!s.wrong2.equals(choice))return false;
            choices[i]=choice;
            long seconds=(now-start)/1000;
            times[i]=String.format(Locale.FRANCE,"T+%02d:%02d",seconds/60,seconds%60);
            if(s.accepts(choice))correct++;else if(s.critical)critical++;
            return true;
        }
        boolean needsRadio(int i){
            return !exam&&choices[i]!=null&&!scenario.steps[i].accepts(choices[i])&&!clarified[i];
        }
        boolean transmit(int i,String reply){
            if(finished||i!=index()||!needsRadio(i))return false;
            radioAttempts[i]++;
            return clarified[i]=scenes[i].fact.equals(reply);
        }
        boolean canAdvance(int i){
            return !finished&&i==index()&&choices[i]!=null&&!needsRadio(i);
        }
        int[] missed(){
            int[] ids=new int[total()];int n=0;
            for(int i:order)if(!scenario.steps[i].accepts(choices[i]))ids[n++]=i;
            return Arrays.copyOf(ids,n);
        }
        String journal(){
            StringBuilder out=new StringBuilder();
            for(int i:order){
                if(choices[i]==null&&notes[i].trim().isEmpty())continue;
                out.append(times[i]==null?"Non validé":times[i]).append(" · ").append(scenes[i].source)
                   .append("\n").append(scenario.steps[i].signal).append("\n").append(scenario.steps[i].event)
                   .append("\nDécision : ").append(choices[i]==null?"Non répondue":choices[i]).append("\n");
                if(clarified[i])out.append("Précision radio : ").append(scenes[i].fact).append(" (essais : ").append(radioAttempts[i]).append(")\n");
                if(!notes[i].trim().isEmpty())out.append("Note personnelle : ").append(notes[i]).append("\n");
                out.append("\n");
            }
            return out.toString();
        }
    }
}
