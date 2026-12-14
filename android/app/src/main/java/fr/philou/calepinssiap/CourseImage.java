package fr.philou.calepinssiap;

/** Identifiants du référentiel, indépendants de l'ordre d'affichage des cours. */
final class CourseImage {
    final String asset, caption;

    private CourseImage(String key, String caption) {
        this.asset = "cours/ssiap_" + key + ".webp";
        this.caption = caption;
    }

    static CourseImage forLesson(int level, SsiapOneProgram.Lesson lesson) {
        String key = level + "_" + lesson.part + "_" + lesson.sequence;
        String caption = caption(key);
        return caption == null ? null : new CourseImage(key, caption);
    }

    private static String caption(String key) {
        switch (key) {
            case "1_1_1": return "Dans le bac d’exercice, distinguez le bois, les flammes et les fumées qui s’élèvent.";
            case "1_1_2": return "Comparez la surface carbonisée de la poutre et le bois encore visible à cœur.";
            case "1_2_1": return "Une tour côtoie un bâtiment bas. Quelles informations manquent pour classer chaque bâtiment ?";
            case "1_2_2": return "Dans cet atrium, repérez les différents niveaux et les espaces ouverts sur le hall.";
            case "1_2_3": return "Observez la place occupée par le fourgon et l’espace disponible le long de la façade.";
            case "1_2_4": return "Sur cette porte à deux vantaux, repérez les ferme-portes en partie haute.";
            case "1_2_5": return "Suivez du regard le couloir jusqu’aux portes vitrées. Quels éléments jalonnent le parcours ?";
            case "1_2_6": return "Vu depuis le hall, le lanterneau ouvert laisse apparaître son mécanisme et l’ouverture en toiture.";
            case "1_2_7": return "Au-dessus de la porte, distinguez le bloc lumineux et le pictogramme d’évacuation.";
            case "1_2_8": return "Comparez le dévidoir du robinet d’incendie armé et l’extincteur portatif placé à côté.";
            case "1_3_1": return "Dans le local électrique, repérez les armoires fermées et le pictogramme de danger.";
            case "1_3_2": return "Sur ce palier, repérez les deux portes d’ascenseur et la commande d’appel.";
            case "1_3_3": return "Vue rapprochée d’une tête de sprinkleur. Repérez l’ampoule rouge et le déflecteur.";
            case "1_3_4": return "Dans l’escalier, suivez la canalisation verticale jusqu’au raccord muni d’un bouchon.";
            case "1_3_5": return "Sur ce tableau fictif, distinguez l’afficheur, les voyants et les commandes.";
            case "1_4_1": return "Trois agents échangent dans le hall. Quelles missions pourraient-ils se répartir ?";
            case "1_4_2": return "Un agent renseigne un registre. Quelles précisions permettront à la relève de comprendre le fait rapporté ?";
            case "1_4_3": return "Au poste de sécurité, distinguez les écrans de supervision et le poste de travail de l’opérateur.";
            case "1_4_4": return "Lors de cette ronde, observez les barrières, le matériel entreposé et le passage disponible.";
            case "1_4_5": return "Sur cet extincteur d’exercice, repérez le flexible et la poignée. L’étiquette du modèle réel reste indispensable.";
            case "1_4_6": return "À l’entrée du bâtiment, un agent accueille les secours. Quelles informations doit-il avoir préparées ?";
            case "1_4_7": return "Un agent montre une direction aux occupants. Comment vérifier que chacun a compris son message ?";
            case "1_5_1": return "Lors d’une visite, le formateur attire l’attention du groupe sur la verrière et le volume du hall.";
            case "1_5_2": return "Deux agents équipés de radios se concertent devant une porte. Imaginez leur compte rendu au poste.";
            case "2_1_1": return "La cheffe d’équipe réunit les agents autour d’un plan. Quels points du planning reste-t-il à confirmer ?";
            case "2_1_2": return "Un collègue présente la radio à une nouvelle agente. Comment vérifier qu’elle a compris les explications ?";
            case "2_1_3": return "La formatrice dispose d’un support de projection et d’un extincteur. Quel objectif donner à la séance ?";
            case "2_1_4": return "Deux personnes expriment un désaccord. Observez la posture d’écoute de la responsable.";
            case "2_1_5": return "Un évaluateur observe un exercice avec une grille. Quel critère pourrait-il relever sans jugement personnel ?";
            case "2_1_6": return "Un responsable présente un bilan chiffré. Quel fait important mettriez-vous en avant à l’oral ?";
            case "2_1_7": return "Deux agents consultent un affichage. Comment vérifier la version et la date des consignes ?";
            case "2_1_8": return "Le technicien et l’agent échangent devant une armoire. Quelles informations garder pour la relève ?";
            case "2_1_9": return "Avant les travaux, l’agent et le soudeur examinent un document dans l’atelier. Quel périmètre est concerné ?";
            case "2_2_1": return "Vue rapprochée d’un détecteur au plafond. Distinguez le boîtier, les ouvertures et le voyant.";
            case "2_2_2": return "Dans ce couloir, observez les deux vantaux ouverts et les bras articulés en partie haute.";
            case "2_2_3": return "Dans le local de pompage, repérez la pompe, les canalisations et les cadrans.";
            case "2_3_1": return "Dans cet atelier, observez le marquage au sol et la séparation des circulations.";
            case "2_3_2": return "Un groupe examine l’accès à un bâtiment. Repérez la rampe, les mains courantes et le seuil d’entrée.";
            case "2_4_1": return "Au poste central, la cheffe d’équipe communique par radio pendant qu’un agent surveille les écrans.";
            case "2_4_2": return "L’agent et le sapeur-pompier consultent un plan. Quels repères du bâtiment pourraient-ils partager ?";
            default: return null;
        }
    }
}
