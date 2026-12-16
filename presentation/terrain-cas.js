// Les 20 duos de TerrainAcademy.DUOS, application Android RC24.
// Première question pour l’agent, seconde pour le chef d’équipe.
const terrainCases = [
  {
    "id": "chaises",
    "name": "Salle de conférence",
    "caption": "Trois chaises supplémentaires dans l’allée centrale.",
    "questions": [
      {
        "title": "Les places de dernière minute",
        "prompt": "À cinq minutes de l’ouverture, trois sièges ont été ajoutés dans le passage central. Quel écart signalez-vous ?",
        "answer": "L’allée prévue pour circuler est occupée par des sièges",
        "others": [
          "Les chaises ne sont pas de la même couleur",
          "La scène paraît trop éloignée du dernier rang"
        ],
        "why": "Le point à relever est la réduction du passage. Précisez l’allée concernée et faites rétablir la disposition prévue selon les consignes."
      },
      {
        "title": "Contrôle avant ouverture",
        "prompt": "L’organisateur assure que les sièges supplémentaires viennent d’être retirés. Quel retour demandez-vous à l’agent ?",
        "answer": "La confirmation sur place de l’allée libre et de la disposition prévue",
        "others": [
          "Le nombre de billets déjà vendus pour la prochaine séance",
          "Le nom de la personne qui a apporté les chaises"
        ],
        "why": "Le contrôle porte sur l’état réel du passage avant l’accueil du public. Une promesse de retrait ne suffit pas."
      }
    ]
  },
  {
    "id": "linge",
    "name": "Étage d’hôtel",
    "caption": "Chariot de linge au milieu d’un couloir d’hôtel.",
    "questions": [
      {
        "title": "Livraison à l’étage",
        "prompt": "Un chariot est immobilisé devant la double porte du troisième étage. Quel message est le plus utile au PC ?",
        "answer": "Troisième étage, chariot devant la double porte, passage gêné",
        "others": [
          "Chariot certainement abandonné par le personnel de nuit",
          "Défaillance du mécanisme de la double porte"
        ],
        "why": "Décrivez le lieu et l’obstacle constaté. Ni l’auteur ni une panne de porte ne sont établis."
      },
      {
        "title": "Obstacle récurrent à l’hôtel",
        "prompt": "Le même problème revient à chaque livraison de linge. Comment agir sur la cause ?",
        "answer": "Convenir avec l’hôtel d’un emplacement adapté et contrôler les prochaines livraisons",
        "others": [
          "Faire retirer le chariot cette fois sans revoir l’organisation",
          "Interdire toutes les livraisons sans concertation avec l’hôtel"
        ],
        "why": "Une solution durable tient compte du circuit du linge et du maintien des passages libres. Vérifiez son efficacité avec l’équipe."
      }
    ]
  },
  {
    "id": "ecrit",
    "name": "Accueil accessible",
    "caption": "Une agente présente un carnet à un visiteur.",
    "questions": [
      {
        "title": "Message à un visiteur malentendant",
        "prompt": "Un visiteur vous indique qu’il ne perçoit pas l’annonce et préfère lire. Comment lui transmettre la consigne sans perdre de temps ?",
        "answer": "Utiliser un message écrit bref et vérifier sa compréhension",
        "others": [
          "Répéter l’annonce plus fort en restant derrière lui",
          "Attendre une personne de son entourage avant tout échange"
        ],
        "why": "Utilisez un moyen de communication accessible à la personne, en cohérence avec la consigne du site."
      },
      {
        "title": "Consigne accessible en exercice",
        "prompt": "Lors du débriefing, une visiteuse explique qu’elle n’a pas compris le message oral. Comment évaluer la correction ?",
        "answer": "Tester le support visuel prévu et faire reformuler le message",
        "others": [
          "Vérifier uniquement le niveau sonore de l’annonce",
          "Compter les supports imprimés sans les tester"
        ],
        "why": "Un support est utile si ses destinataires comprennent l’action attendue. La reformulation permet de l’observer."
      }
    ]
  },
  {
    "id": "rassemblement",
    "name": "Point de rassemblement",
    "caption": "Un groupe attend dehors près du panneau de rassemblement.",
    "questions": [
      {
        "title": "Un nom manque à l’appel",
        "prompt": "Un salarié inscrit sur la liste ne répond pas. On ignore s’il était présent aujourd’hui. Que transmettez-vous ?",
        "answer": "Nom non pointé au rassemblement, présence initiale à confirmer",
        "others": [
          "Personne restée avec certitude dans le bureau",
          "Personne absente du site depuis ce matin"
        ],
        "why": "Une absence au pointage n’établit pas la localisation. Signalez immédiatement l’incertitude selon l’organisation du site."
      },
      {
        "title": "Deux listes de présence",
        "prompt": "Un prestataire apparaît à la fois sur la liste des visiteurs et sur celle de son entreprise. Que faites-vous du comptage ?",
        "answer": "Recouper l’identité et les deux pointages en signalant l’incertitude",
        "others": [
          "Additionner les deux listes pour produire un total immédiat",
          "Écarter tous les prestataires du bilan du rassemblement"
        ],
        "why": "Le doublon peut fausser le bilan. Gardez une trace des écarts et actualisez les informations transmises."
      }
    ]
  },
  {
    "id": "fuite",
    "name": "Fuite dans le hall",
    "caption": "De l’eau tombe du plafond sur un sol carrelé.",
    "questions": [
      {
        "title": "Sol glissant près de l’accueil",
        "prompt": "De l’eau tombe du plafond au milieu du passage. Quelle première action relève de votre mission ?",
        "answer": "Éloigner le public de la zone à risque et prévenir le PC",
        "others": [
          "Monter sur le comptoir pour examiner le faux plafond",
          "Laisser le public traverser pendant la recherche du responsable"
        ],
        "why": "Protégez les passants sans vous exposer. Décrivez la zone touchée et sollicitez le service compétent."
      },
      {
        "title": "Passage à réévaluer",
        "prompt": "Le service de nettoyage a séché le sol mais la fuite se poursuit. Quel point reste à suivre ?",
        "answer": "Le risque de nouvelle accumulation et le maintien d’un passage sûr",
        "others": [
          "Uniquement l’heure du dernier passage de la machine",
          "La réouverture automatique dès que le sol paraît sec"
        ],
        "why": "Le nettoyage a retiré l’eau présente. Tant que la cause persiste, il faut réévaluer la protection du public avec les services concernés."
      }
    ]
  },
  {
    "id": "bagages",
    "name": "Bagagerie temporaire",
    "caption": "Des valises sont déposées à proximité d’une rampe.",
    "questions": [
      {
        "title": "Bagages au pied de la rampe",
        "prompt": "Un groupe dépose ses valises sur l’approche de la rampe. Un visiteur en fauteuil arrive. Que faites-vous ?",
        "answer": "Faire libérer l’approche et proposer l’aide adaptée prévue sur place",
        "others": [
          "Demander au visiteur de patienter jusqu’au départ du groupe",
          "Faire porter le fauteuil par des visiteurs sans préparation"
        ],
        "why": "L’accès doit rester utilisable. Tenez compte de la demande de la personne et des dispositions du site."
      },
      {
        "title": "Arrivées de groupes",
        "prompt": "Plusieurs groupes arrivent en même temps et le hall se remplit de bagages. Quelle organisation proposez-vous à l’accueil ?",
        "answer": "Prévoir une zone de dépôt hors cheminements et en contrôler l’usage",
        "others": [
          "Réserver le pied de la rampe pour les séjours courts",
          "Repousser le contrôle des circulations à la fin de journée"
        ],
        "why": "Un emplacement défini et surveillé réduit les dépôts gênants, en particulier lors des arrivées simultanées."
      }
    ]
  },
  {
    "id": "stockage",
    "name": "Réserve logistique",
    "caption": "Des cartons sont stockés près des canalisations du plafond.",
    "questions": [
      {
        "title": "Stockage en hauteur",
        "prompt": "Le dernier niveau du rayonnage a été rehaussé sous des sprinkleurs. Quel renseignement faut-il transmettre ?",
        "answer": "La travée concernée et le changement de hauteur observé",
        "others": [
          "Une hauteur réglementaire estimée à partir de la photo",
          "Une panne certaine de toute l’installation d’extinction"
        ],
        "why": "Le changement mérite une vérification par une personne compétente. Une vue en perspective ne permet pas de mesurer un écart."
      },
      {
        "title": "Nouvelle configuration des rayonnages",
        "prompt": "L’exploitant souhaite reproduire cette configuration dans toute la réserve. Quelle vérification demander ?",
        "answer": "Comparer le projet aux prescriptions de l’installation avec le spécialiste compétent",
        "others": [
          "Retenir la même hauteur dans chaque réserve quel que soit le matériel",
          "Se limiter à l’avis du livreur sur la stabilité des cartons"
        ],
        "why": "La configuration du stockage et les caractéristiques de la protection doivent être examinées ensemble avant validation."
      }
    ]
  },
  {
    "id": "hydrant",
    "name": "Stationnement sur le quai",
    "caption": "Un camion stationne au ras d’un poteau d’incendie.",
    "questions": [
      {
        "title": "Livraison près d’un poteau",
        "prompt": "Un camion gêne l’accès au poteau d’incendie. Quelle précision aide le PC à faire intervenir le bon interlocuteur ?",
        "answer": "Le repère du poteau, le quai et le véhicule concerné",
        "others": [
          "La capacité supposée du réseau d’eau du quartier",
          "La durée habituelle des tournées du transporteur"
        ],
        "why": "Décrivez l’obstacle et sa localisation. Faites rétablir l’accès selon les consignes, sans vous exposer à la circulation."
      },
      {
        "title": "Accès à vérifier après départ",
        "prompt": "Le chauffeur annonce son départ. Quel élément permet de clôturer le signalement ?",
        "answer": "Un contrôle du dégagement effectif de l’accès avec retour au PC",
        "others": [
          "La seule confirmation que le camion a quitté le quai",
          "L’heure prévue du départ sur le bon de livraison"
        ],
        "why": "Un autre obstacle peut subsister. Vérifiez le résultat attendu avant de le consigner."
      }
    ]
  },
  {
    "id": "stand",
    "name": "Salon professionnel",
    "caption": "Une cloison temporaire traverse une zone d’exposition.",
    "questions": [
      {
        "title": "Visibilité depuis le stand",
        "prompt": "Un panneau était bien visible avant le montage. Depuis le fond du stand, la cloison gêne sa lecture. Que rapportez-vous ?",
        "answer": "Le point de vue concerné et le masque créé par la cloison",
        "others": [
          "L’absence de signalisation dans l’ensemble du salon",
          "La conformité du panneau depuis le seul couloir principal"
        ],
        "why": "La visibilité dépend de l’endroit où se trouve le public. Décrivez l’écart à partir de la zone concernée."
      },
      {
        "title": "Réception d’un stand",
        "prompt": "L’exposant propose de déplacer sa cloison. Quelle vérification demandez-vous après intervention ?",
        "answer": "Parcourir les trajets concernés et contrôler la visibilité depuis les stands",
        "others": [
          "Prendre uniquement une photo face au panneau",
          "Accepter le déplacement sur la seule foi du nouveau plan"
        ],
        "why": "Un contrôle du parcours permet de voir si la modification a résolu le problème sans en créer un autre."
      }
    ]
  },
  {
    "id": "cuisine",
    "name": "Cuisine collective",
    "caption": "Un dégagement blanc est visible au-dessus d’une machine de cuisine.",
    "questions": [
      {
        "title": "Origine du dégagement blanc",
        "prompt": "Une alarme survient en cuisine. Un témoin parle de vapeur au-dessus du lave-vaisselle. Quelle transmission est rigoureuse ?",
        "answer": "Alarme en cuisine, vapeur évoquée par un témoin, origine à vérifier",
        "others": [
          "Fausse alarme confirmée par la couleur du dégagement",
          "Incendie certain du moteur du lave-vaisselle"
        ],
        "why": "Distinguez le signal reçu du commentaire du témoin. La couleur d’un dégagement ne prouve pas sa cause. Appliquez les consignes d’alarme sans délai."
      },
      {
        "title": "Signalements au même horaire",
        "prompt": "Le personnel dit que cela arrive souvent au lavage. Comment traiter une nouvelle alarme ?",
        "answer": "Appliquer les consignes dès le signal et faire étudier ensuite la récurrence",
        "others": [
          "Classer chaque signal de cet horaire comme incident de lavage",
          "Attendre le prochain cycle pour comparer les deux signaux"
        ],
        "why": "L’historique sert à l’analyse technique ultérieure. Il ne justifie pas de négliger une nouvelle alarme."
      }
    ]
  },
  {
    "id": "retour",
    "name": "Demande de retour",
    "caption": "Une visiteuse désigne l’entrée en parlant à un agent.",
    "questions": [
      {
        "title": "Objet oublié après évacuation",
        "prompt": "Une visiteuse veut rentrer chercher son sac. La réintégration n’a pas été autorisée. Que lui dites-vous ?",
        "answer": "De rester au lieu prévu et de signaler sa demande au personnel",
        "others": [
          "De rejoindre son bureau en passant par une autre entrée",
          "De revenir seulement si elle peut faire vite"
        ],
        "why": "Expliquez la consigne de non-retour et transmettez toute demande urgente au responsable."
      },
      {
        "title": "Deux entrées à coordonner",
        "prompt": "Des personnes attendent devant deux entrées. L’une des équipes a entendu une rumeur de réouverture. Que faites-vous ?",
        "answer": "Faire confirmer la décision compétente et diffuser la même consigne aux deux équipes",
        "others": [
          "Demander à chaque entrée de fixer son propre horaire",
          "Autoriser le premier groupe pour tester le retour"
        ],
        "why": "Une information commune et vérifiée évite des instructions incompatibles. Contrôlez sa bonne réception aux deux accès."
      }
    ]
  },
  {
    "id": "accueil",
    "name": "Deux ailes similaires",
    "caption": "Deux couloirs semblables partent du même accueil.",
    "questions": [
      {
        "title": "Aile mal identifiée",
        "prompt": "Un appelant dit « au fond à gauche ». Il est face à l’accueil et vous êtes derrière le comptoir. Quel repère demandez-vous ?",
        "answer": "Le nom du service et le numéro visible sur la porte",
        "others": [
          "Une nouvelle indication gauche ou droite sans autre précision",
          "La couleur du sol commun aux deux couloirs"
        ],
        "why": "Un repère fixe évite l’inversion liée au sens d’observation. Reformulez la localisation obtenue."
      },
      {
        "title": "Noms de locaux en doublon",
        "prompt": "Deux ailes possèdent une salle 12. Quel format de transmission proposez-vous pour les exercices suivants ?",
        "answer": "Bâtiment, niveau, aile et numéro, avec confirmation par le destinataire",
        "others": [
          "Numéro seul, complété si un agent se trompe de porte",
          "Nom du dernier occupant connu de la salle"
        ],
        "why": "Des repères partagés et une reformulation permettent de repérer une confusion avant la fin de la transmission."
      }
    ]
  },
  {
    "id": "concert",
    "name": "Installation extérieure",
    "caption": "Des tentes et des barrières délimitent un passage devant la scène.",
    "questions": [
      {
        "title": "Barrières déplacées",
        "prompt": "Le passage extérieur validé lors du repérage a été réduit par des barrières. Que signalez-vous avant l’arrivée du public ?",
        "answer": "L’emplacement du rétrécissement et la modification depuis le repérage",
        "others": [
          "Un nombre maximal de visiteurs estimé à vue",
          "Une situation inchangée puisque la scène est au même endroit"
        ],
        "why": "Un changement du cheminement est à transmettre même si les installations principales n’ont pas bougé."
      },
      {
        "title": "Dernières modifications du montage",
        "prompt": "Plusieurs prestataires interviennent encore sur le passage prévu. Comment organiser le contrôle final ?",
        "answer": "Désigner un responsable du contrôle après montage et demander un retour avant accueil",
        "others": [
          "Utiliser la photo du site prise avant la livraison des barrières",
          "Laisser chaque prestataire valider uniquement sa propre zone"
        ],
        "why": "Les interfaces entre les installations peuvent modifier le parcours global. Une vérification coordonnée évite les angles morts."
      }
    ]
  },
  {
    "id": "choc",
    "name": "Choc dans un entrepôt",
    "caption": "Un chariot élévateur se trouve près d’une protection métallique déformée.",
    "questions": [
      {
        "title": "Protection métallique heurtée",
        "prompt": "Un cariste signale un choc à proximité d’une canalisation. Il n’y a pas d’eau visible. Quel constat notez-vous ?",
        "answer": "Protection déformée après choc signalé, état de la canalisation à vérifier",
        "others": [
          "Canalisation intacte puisque le sol est sec",
          "Rupture du réseau confirmée par la seule déformation"
        ],
        "why": "Distinguez ce que vous voyez de ce que vous rapporte le cariste. L’absence de fuite visible ne suffit pas à conclure."
      },
      {
        "title": "Suite d’un incident de manutention",
        "prompt": "Le secteur a été protégé et le technicien est attendu. Quel suivi organisez-vous ?",
        "answer": "Faire évaluer les conséquences et suivre les dispositions prévues jusqu’au retour technique",
        "others": [
          "Clore le dossier dès le départ du chariot",
          "Déclarer le réseau réparé dès la prise de rendez-vous"
        ],
        "why": "La protection de la zone et le diagnostic de l’installation sont deux sujets distincts. Tracez la conclusion du contrôle."
      }
    ]
  },
  {
    "id": "cles",
    "name": "Trousseaux au PC",
    "caption": "Deux trousseaux similaires sont posés sur un plan.",
    "questions": [
      {
        "title": "Deux trousseaux sans repère",
        "prompt": "Pendant l’inventaire au PC, deux trousseaux se ressemblent et leur étiquette manque. Que faites-vous ?",
        "answer": "Signaler l’écart et vérifier avec le référent selon l’inventaire du site",
        "others": [
          "Attribuer chaque trousseau en fonction de sa taille",
          "Modifier l’inventaire d’après un souvenir non vérifié"
        ],
        "why": "L’identification doit être fiable et conforme aux règles de gestion du site. Une ressemblance ne suffit pas."
      },
      {
        "title": "Suivi de l’inventaire",
        "prompt": "Le référent a identifié les deux trousseaux. Quelle suite prévient une nouvelle confusion à la relève ?",
        "answer": "Faire rétablir le repérage prévu et contrôler la concordance avec le registre",
        "others": [
          "Compter les clés sans vérifier leurs références",
          "S’en remettre à la mémoire de l’équipe présente"
        ],
        "why": "Un repérage cohérent et vérifié permet à l’équipe suivante de reprendre le matériel sans ambiguïté."
      }
    ]
  },
  {
    "id": "cinema",
    "name": "Fin de séance",
    "caption": "Une salle de cinéma et son allée en gradins.",
    "questions": [
      {
        "title": "Dernier rang du cinéma",
        "prompt": "En fin de séance normale, le dernier rang n’a pas pu être vérifié. Quelle formulation retenez-vous ?",
        "answer": "Salle contrôlée sauf le dernier rang, vérification à compléter",
        "others": [
          "Salle entièrement vide selon la fréquentation annoncée",
          "Une personne est certainement restée au dernier rang"
        ],
        "why": "Préciser la limite du contrôle évite de certifier un résultat qui n’a pas été observé."
      },
      {
        "title": "Relève entre deux séances",
        "prompt": "Une seconde équipe arrive alors qu’un rang reste à contrôler. Quelle consigne est la plus précise ?",
        "answer": "Attribuer le contrôle du rang repéré et demander un retour avant clôture",
        "others": [
          "Dire que la salle est presque vérifiée sans désigner de responsable",
          "Noter le contrôle complet pour éviter un doublon de ronde"
        ],
        "why": "La tâche restante doit avoir un périmètre, un destinataire et un retour attendu."
      }
    ]
  },
  {
    "id": "quai",
    "name": "Circulation sur le quai",
    "caption": "Des piétons circulent dans une cour où stationnent des camions.",
    "questions": [
      {
        "title": "Débouché sur une cour active",
        "prompt": "Le groupe d’exercice arrive au bord d’une voie de livraison où un camion manœuvre. Quelle priorité retenez-vous ?",
        "answer": "Maintenir le groupe hors de la trajectoire et alerter l’encadrement de l’exercice",
        "others": [
          "Faire traverser rapidement avant la fin de la manœuvre",
          "Se placer derrière le camion pour le guider sans coordination"
        ],
        "why": "L’exercice ne doit pas exposer les participants à un danger réel. Signalez le conflit de circulation et suivez le parcours sûr prévu."
      },
      {
        "title": "Coordination avec les livraisons",
        "prompt": "L’exercice a révélé un croisement entre un flux de piétons et les livraisons. Que préparer pour le prochain essai ?",
        "answer": "Coordonner les flux avec la logistique et vérifier le trajet sur place",
        "others": [
          "Réduire le compte rendu au seul temps de sortie",
          "Conserver le trajet en supposant qu’aucun camion ne se présentera"
        ],
        "why": "La préparation doit tenir compte de l’activité réelle du site et de ses interactions avec l’exercice."
      }
    ]
  },
  {
    "id": "debrief",
    "name": "Retour d’exercice",
    "caption": "Deux responsables examinent le plan après un exercice.",
    "questions": [
      {
        "title": "Observation ou interprétation",
        "prompt": "Pendant l’exercice, six personnes se sont arrêtées à une intersection. Quel élément peut figurer comme fait observé ?",
        "answer": "Six personnes se sont arrêtées au croisement du hall",
        "others": [
          "Les six personnes n’avaient pas lu les consignes",
          "Le groupe a délibérément refusé d’avancer"
        ],
        "why": "L’arrêt est observable. La cause doit être recherchée auprès des participants avant d’être affirmée."
      },
      {
        "title": "Action corrective mesurable",
        "prompt": "Après ce constat, quelle action permettra de vérifier une amélioration ?",
        "answer": "Prévoir un observateur au même croisement et comparer les hésitations après correction",
        "others": [
          "Changer simultanément tous les parcours sans indicateur",
          "Demander uniquement si le nouvel affichage paraît plus joli"
        ],
        "why": "Un lieu, une mesure comparable et un responsable permettent de suivre l’effet de la correction."
      }
    ]
  },
  {
    "id": "musee",
    "name": "Visite du musée",
    "caption": "Un agent échange avec des visiteurs munis d’audioguides.",
    "questions": [
      {
        "title": "Groupe avec audioguides",
        "prompt": "Lors d’une sensibilisation, des visiteurs continuent d’écouter leur audioguide. Comment vérifier que le groupe vous suit ?",
        "answer": "Obtenir son attention puis faire montrer le cheminement présenté",
        "others": [
          "Terminer l’explication sans interrompre les audioguides",
          "Considérer que le guide traduira plus tard le message"
        ],
        "why": "Un geste de restitution permet de vérifier la compréhension malgré le bruit ou la langue."
      },
      {
        "title": "Briefing multilingue",
        "prompt": "Le musée reçoit plusieurs groupes de langues différentes. Quel dispositif pédagogique tester avec les guides ?",
        "answer": "Des indications visuelles adaptées et une restitution pratique par chaque groupe",
        "others": [
          "Un exposé plus long dans une seule langue",
          "Une seule vérification auprès du premier guide arrivé"
        ],
        "why": "La restitution par groupe aide à repérer les incompréhensions et à ajuster le support."
      }
    ]
  },
  {
    "id": "hall",
    "name": "Hall à portes multiples",
    "caption": "Une porte tournante et une porte battante donnent sur le même hall.",
    "questions": [
      {
        "title": "Repérage dans le hall",
        "prompt": "En visite de formation, deux portes voisines donnent dehors. Comment identifier le cheminement prévu sur ce site ?",
        "answer": "Comparer la signalisation, les consignes et le parcours avec le formateur",
        "others": [
          "Choisir la porte la plus large sur l’image",
          "Suivre systématiquement la porte utilisée à l’arrivée"
        ],
        "why": "L’aspect des portes ne suffit pas pour déterminer le cheminement retenu sur ce site."
      },
      {
        "title": "Vérifier un repérage",
        "prompt": "Un nouvel agent désigne une porte uniquement parce qu’il l’utilise chaque matin. Comment vérifier son acquis ?",
        "answer": "Lui faire expliquer le parcours prévu et ses repères sur place",
        "others": [
          "Valider la réponse sur la seule base de son ancienneté",
          "Lui demander uniquement le nombre de portes du hall"
        ],
        "why": "L’évaluation porte sur le raisonnement et la capacité à retrouver le cheminement prévu, au-delà d’une habitude."
      }
    ]
  }
];
if (typeof module !== "undefined") module.exports = terrainCases;
