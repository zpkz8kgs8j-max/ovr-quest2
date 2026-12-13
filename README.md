# OVR Quest 2

Compagnon Android expérimental pour VRChat sur Meta Quest 2 autonome.

## État actuel

Le prototype Android est compilable via GitHub Actions et permet d'envoyer des messages OSC à VRChat. Le test utilisateur a confirmé qu'un message « Salut ! » apparaît dans la chatbox VRChat.

Fonctions présentes :
- Configuration de l'hôte et du port OSC.
- Envoi de messages dans la chatbox VRChat.
- Envoi de paramètres booléens d'avatar.

## Limite essentielle : déplacement du joueur

Les fonctions suivantes ne sont PAS implémentées :
- Réglage de la hauteur du playspace de VRChat.
- Space Drag.
- Fly / gravité personnalisée.
- Téléportation du joueur.

OSC ne fournit pas ces commandes de déplacement. Les API OpenXR et Meta de tracking permettent à une application de lire et gérer son propre espace de référence, mais ne donnent pas à une application compagnon le contrôle de l'espace de référence d'une autre application comme VRChat. La documentation Meta précise qu'une application ne dispose pas d'une API pour demander une modification de la définition de l'espace local système.

Il serait donc trompeur d'ajouter des boutons de hauteur ou de Space Drag qui ne feraient qu'envoyer des paquets OSC sans effet réel.

## Sécurité

- Aucun mot de passe Meta ou VRChat demandé.
- Aucun accès aux fichiers privés de VRChat.
- Pas de root ni de modification de VRChat.
- Le code source est public.

## Plateforme

- Meta Quest 2 autonome.
- VRChat autonome.
- Android / Meta Horizon OS.

## Pistes de développement

Toute future tentative de contrôle du playspace devra reposer sur une API officiellement accessible et être testée sur Quest 2 avant d'être présentée comme fonctionnelle. Une interface flottante Spatial SDK ne doit pas être confondue avec un contrôle du playspace de VRChat.

## Documentation technique

- [Meta OpenXR Input API](https://developers.meta.com/vr/documentation/native/android/mobile-openxr-input/)
- [Meta Spatial SDK – VR basics](https://developers.meta.com/vr/documentation/android-apps/spatial-sdk/spatial-sdk-vr-basics/)
- [Meta Mobile SDK – tracking space notes](https://developers.meta.com/vr/documentation/native/android/mobile-native-migration-archive/)
