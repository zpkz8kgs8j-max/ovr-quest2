# OVR Quest 2

Compagnon Android expérimental pour VRChat sur Meta Quest 2 autonome.

## Fonctions implémentées

- Configuration de l'hôte et du port OSC.
- Déplacement du joueur via les commandes OSC Input de VRChat :
  - axe avant / arrière : `/input/Vertical` (float de -1 à 1)
  - axe gauche / droite : `/input/Horizontal` (float de -1 à 1)
  - boutons directionnels maintenus : `/input/MoveForward`, `MoveBackward`, `MoveLeft`, `MoveRight`
  - saut et course : `/input/Jump`, `/input/Run`
- Envoi de messages dans la chatbox VRChat.
- Envoi de paramètres booléens d'avatar.

Les axes sont remis à zéro lorsque l'utilisateur relâche le curseur ou utilise le bouton d'arrêt.

## Ce que ce déplacement fait — et ne fait pas

Les commandes `/input/` demandent à VRChat d'effectuer les mouvements normaux du joueur. Elles peuvent donc déplacer le joueur dans le monde, mais ne constituent pas un Space Drag : elles ne déplacent pas directement le playspace, ne modifient pas la position du suivi physique et ne changent pas la hauteur du tracking VR.

Le fonctionnement des commandes Input dépend du mode VR, du monde et des réglages de VRChat. À tester sur Quest 2.

## Sécurité

- Aucun mot de passe Meta ou VRChat demandé.
- Aucun accès aux fichiers privés de VRChat.
- Pas de root ni de modification de VRChat.
- Le code source est public.

## Plateforme

- Meta Quest 2 autonome.
- VRChat autonome.
- Android / Meta Horizon OS.

## Documentation

- [VRChat OSC Input](https://docs.vrchat.com/docs/osc-as-input-controller)
- [VRChat OSC Overview](https://docs.vrchat.com/docs/osc-overview)
- [VRChat OSC Avatar Parameters](https://docs.vrchat.com/docs/osc-avatar-parameters)
