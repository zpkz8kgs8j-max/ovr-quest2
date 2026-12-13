# OVR Quest 2

Projet expérimental d'interface compagnon pour VRChat sur Meta Quest 2, sans PC.

## Objectif

Créer une application Android installable sur Quest 2 qui propose une interface simple pour les fonctions réellement accessibles depuis un casque autonome.

## Périmètre du premier prototype

- Interface de commandes OSC pour VRChat.
- Configuration de l'adresse et du port OSC, sans demander de mot de passe Meta ou VRChat.
- Affichage de l'état de connexion et aide au dépannage.
- Documentation claire pour activer OSC dans VRChat.

## Limites techniques importantes

OSC permet d'envoyer les commandes et paramètres que VRChat expose. Il ne donne pas, à lui seul, le droit de déplacer librement le playspace, de modifier la gravité du monde ou de téléporter le joueur.

Les fonctions Space Drag, Fly, réglage de gravité et téléportation ne seront donc pas annoncées comme disponibles tant qu'une méthode compatible avec Quest 2 autonome n'aura pas été démontrée et testée.

Une éventuelle interface flottante par-dessus VRChat dépend aussi des possibilités et restrictions de Meta Quest OS. Elle sera étudiée séparément du contrôle OSC.

## Sécurité et confidentialité

- Aucun identifiant ni mot de passe Meta/VRChat demandé.
- Aucun accès aux fichiers privés de VRChat.
- Pas de root ni de modification de l'application VRChat.
- Permissions Android limitées au strict nécessaire.
- Code source public pour permettre l'inspection.

## État du projet

Le dépôt contient pour le moment la définition du projet. Aucun APK n'est encore disponible. Le premier jalon sera un prototype OSC minimal, puis sa compilation et ses essais sur Quest 2.

## Plateforme cible

- Meta Quest 2
- VRChat en mode autonome
- Android / Meta Quest OS
