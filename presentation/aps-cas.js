// Cas 13 à 24 du module ApsTraining de la RC21.
const casesAPS = [
  {
    "id": "cles",
    "title": "Clés, prêts et restitution",
    "prompt": "Le registre attend le retour du trousseau B. Le prestataire rend un trousseau A et s’en va. Quelle trace laisser ?",
    "answer": "Noter le retour réel de A et signaler B en attente",
    "others": [
      "Clôturer B et corriger au prochain inventaire",
      "Remplacer B par A sur la ligne de départ"
    ],
    "why": "Le repère permet de reconstituer le prêt. Modifier le départ ferait disparaître l’écart."
  },
  {
    "id": "radio",
    "title": "Radio et collationnement",
    "prompt": "Tu entends « rejoindre le hall … à 14 h ». Le nom du hall a été couvert par le bruit. Que réponds-tu ?",
    "answer": "« Horaire reçu, répétez le nom du hall »",
    "others": [
      "« Reçu, je vais au hall habituel »",
      "« Bien reçu » puis tu attends une relance"
    ],
    "why": "Préciser le seul élément manquant évite un déplacement au mauvais endroit."
  },
  {
    "id": "appel",
    "title": "Appel inhabituel au PC",
    "prompt": "Un interlocuteur demande où se trouve un salarié. Il propose son propre numéro pour confirmer son identité. Comment vérifier ?",
    "answer": "Joindre le service par les coordonnées internes connues",
    "others": [
      "Rappeler le numéro dicté et confirmer la présence",
      "Donner uniquement l’heure de départ du salarié"
    ],
    "why": "Un numéro fourni par le demandeur ne constitue pas une vérification indépendante."
  },
  {
    "id": "indices",
    "title": "Préserver les lieux et rendre compte",
    "prompt": "Après un vol signalé, un collègue veut ramasser une enveloppe au sol dans un espace déjà isolé et sans danger apparent. Que proposer ?",
    "answer": "La laisser en place et signaler sa position",
    "others": [
      "La déposer au PC pour libérer le passage",
      "L’ouvrir pour chercher le nom du propriétaire"
    ],
    "why": "Déplacer ou ouvrir l’objet modifierait les lieux sans nécessité immédiate."
  },
  {
    "id": "quai",
    "title": "Livraisons et circulation sur les quais",
    "prompt": "Un chauffeur veut rejoindre le bureau à pied. Le chemin balisé est fermé par des travaux. Quelle réponse ?",
    "answer": "L’orienter vers l’attente sûre et demander le parcours validé",
    "others": [
      "Lui dire de suivre le trajet des camions",
      "L’inviter à couper par le quai qui paraît vide"
    ],
    "why": "La fermeture modifie le risque de circulation. Un raccourci improvisé peut exposer le piéton aux manœuvres."
  },
  {
    "id": "plan",
    "title": "Accueillir et guider les secours",
    "prompt": "Les secours sont en route vers un site à trois entrées. Le portail prévu est désormais inaccessible. Quelle priorité ?",
    "answer": "Informer les secours et coordonner un accueil à l’entrée utilisable",
    "others": [
      "Changer le rendez-vous dans la main courante uniquement",
      "Envoyer le guide au bâtiment sans informer les secours"
    ],
    "why": "Un changement de point d’accueil doit être communiqué aux intervenants et au guide."
  },
  {
    "id": "concert",
    "title": "Événementiel et gestion des files",
    "prompt": "La file du concert empiète sur une sortie. Quelle action retenir ?",
    "answer": "Alerter la coordination et réorienter la file selon le plan prévu",
    "others": [
      "Attendre de connaître le nombre exact de visiteurs",
      "Créer une seconde file devant la même sortie"
    ],
    "why": "La sortie doit rester disponible. Le plan prévu évite de déporter la difficulté vers un autre passage."
  },
  {
    "id": "ecrit",
    "title": "Accueil accessible et handicap",
    "prompt": "Une visiteuse malentendante accompagnée te demande le lieu d’une réunion. Comment commencer ?",
    "answer": "Lui faire face et lui proposer le plan ou l’écrit",
    "others": [
      "Répondre uniquement à son accompagnateur",
      "Répéter plus fort en regardant l’écran"
    ],
    "why": "La personne reste l’interlocutrice. Elle peut indiquer le support qui lui est utile."
  },
  {
    "id": "passage",
    "title": "Coactivité et prévention des risques",
    "prompt": "La maintenance a déplacé le balisage. L’itinéraire affiché conduit maintenant dans la zone de travaux. Que faire ?",
    "answer": "Suspendre cette orientation et faire confirmer un trajet sûr",
    "others": [
      "Continuer à indiquer le trajet imprimé",
      "Déplacer soi-même la barrière pour rétablir le chemin"
    ],
    "why": "Le plan affiché ne correspond plus à la réalité. La coordination doit valider la nouvelle circulation."
  },
  {
    "id": "bidons",
    "title": "Risque chimique sur site industriel",
    "prompt": "Tu aperçois un écoulement sous un bidon sans identification lisible. Que transmettre depuis un point sûr ?",
    "answer": "Le lieu, ce que tu vois et les expositions connues, sans supposer le produit",
    "others": [
      "Le nom du produit habituellement stocké comme une certitude",
      "Une estimation après avoir approché le bidon pour sentir le liquide"
    ],
    "why": "L’identification incertaine doit être signalée comme telle. S’approcher ou sentir peut exposer l’agent."
  },
  {
    "id": "issue",
    "title": "Incendie, alarme et alerte",
    "prompt": "En ronde hors sinistre, un prestataire promet d’enlever des cartons devant une issue dans la matinée. Comment assurer le suivi ?",
    "answer": "Signaler la gêne, demander le dégagement immédiat et vérifier le résultat",
    "others": [
      "Clôturer dès la promesse de retrait",
      "Reporter le contrôle à la prochaine visite annuelle"
    ],
    "why": "Une promesse ne rétablit pas le passage. Il faut vérifier la levée de l’anomalie."
  },
  {
    "id": "soutien",
    "title": "Après un incident et soutien à l’équipe",
    "prompt": "Après une altercation terminée, un collègue très éprouvé n’arrive plus à assurer l’accueil. Que faire ?",
    "answer": "Rester avec lui, demander le relais et organiser l’aide adaptée",
    "others": [
      "Lui demander de tenir seul jusqu’à la fin du service",
      "Exiger un récit devant le public avant la relève"
    ],
    "why": "La priorité est l’accompagnement immédiat. Le compte rendu peut être organisé après la prise en charge."
  }
];
if (typeof module !== "undefined") module.exports = casesAPS;
