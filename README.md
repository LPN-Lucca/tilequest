# TileQuest

TileQuest est un petit RPG en 2D vu de dessus, fait en Java avec LibGDX pour le cours de
Programmation et conception orientée objet (L3 Informatique).

Le héros se promène sur des cartes reliées par des portails. Il ramasse des pièces pour
augmenter son score et des potions pour se soigner, et croise des habitants et des monstres.
Pour gagner, il doit battre le boss au fond du donjon, puis prendre le trésor.

Le but du projet est surtout le moteur : **les cartes, les monstres et les objets s'ajoutent
avec Tiled et le fichier `entities.json`, sans modifier le code Java.**

Dépôt GitHub : https://github.com/LPN-Lucca/tilequest

## Équipe

- Lucca Lepan
- Elyass Khelifi
- Ali Admessiev
- Enass Kioua

## Installer et lancer le jeu

Il faut **Java 17** ou plus récent (https://adoptium.net). Gradle se télécharge tout seul la
première fois, il faut donc une connexion Internet.

```bash
git clone https://github.com/LPN-Lucca/tilequest
cd tilequest
```

| Système | Lancer le jeu |
| --- | --- |
| Linux et macOS | `./run.sh` |
| Windows | `run.bat` (ou `.\run.bat` dans PowerShell) |

Le script vérifie la version de Java, compile le projet et ouvre le jeu.

Pour compiler sans lancer le jeu : `./gradlew build` (Windows : `gradlew.bat build`).

## Touches

| Touche | Action |
| --- | --- |
| Entrée | Commencer la partie |
| Flèches ou ZQSD | Se déplacer, aussi en diagonale |
| Espace | Frapper devant soi |
| F | Lancer un shuriken, qui se recharge en 20 secondes |
| C | Foncer (dash) : le héros est intouchable pendant ce temps |
| E | Parler à un personnage, puis passer à la réplique suivante |

## Ajouter du contenu

Il faut Tiled 1.10 ou plus récent (https://www.mapeditor.org). Les cartes sont dans
`assets/maps`, les images dans `assets/sprites` et les types d'entités dans
`assets/data/entities.json`.

### Une carte

1. Créer une carte avec des tuiles de 16 x 16 pixels et l'enregistrer dans `assets/maps`, par
   exemple `forest.tmx`.
2. Dessiner le décor. Une tuile bloque le passage si elle a la propriété `solid` (type bool)
   cochée dans le tileset.
3. Ajouter un calque d'objets `spawns`, avec un point nommé pour chaque endroit où le héros
   peut arriver, par exemple `from_village`.
4. Ajouter un calque d'objets `entities`, même vide, pour les monstres, les objets, les
   personnages et les portails.
5. Relier la carte : dans le calque `entities` du village, dessiner un rectangle avec la
   *Class* `portal` et deux propriétés, `map` = `forest` et `spawn` = `from_village`.
6. Pour mettre une musique, ajouter à la carte la propriété `music`, par exemple
   `sounds/forest.ogg`. Le fichier va dans `assets/sounds`. Sans cette propriété, la carte est
   silencieuse.

### Les images

Une image est découpée en cases de 16 x 16 pixels. Pour un monstre, il faut 4 colonnes, une par
direction (bas, haut, gauche, droite), et 4 lignes pour la marche. Pour un objet ou un
personnage, seule la première case est dessinée.

### Un monstre

1. Ajouter un type dans `entities.json`, avec une virgule entre deux types :

   ```json
   "big_slime": {
     "kind": "monster",
     "sprite": "sprites/slime.png",
     "width": 12,
     "height": 12,
     "hp": 5,
     "speed": 40,
     "damage": 1,
     "recoil": 10,
     "points": 20,
     "move": "chase",
     "range": 100
   }
   ```

2. Dans Tiled, poser un point dans le calque `entities` et écrire `big_slime` dans sa *Class*.

`damage` est la vie que le monstre retire au héros quand il le touche, et `recoil` son recul
en pixels quand le héros le frappe (0 pour un monstre qui ne bouge pas). `points` est ajouté au score quand il meurt.

| `move` | Déplacement | Valeurs à donner |
| --- | --- | --- |
| `wander` | Se promène au hasard | `stepTime` (secondes) |
| `chase` | Poursuit le héros | `range` (pixels) |
| `guard` | Garde une zone : attaque si le héros y entre, puis revient à sa place | `range` (pixels) |
| `patrol` | Fait des allers-retours | `direction` (`up`, `down`, `left`, `right`) et `distance` (pixels) |

Une propriété ajoutée sur l'objet dans Tiled remplace la valeur du JSON pour cet objet
seulement : avec `speed` = `80`, ce slime va deux fois plus vite que les autres.

### Un boss

C'est un monstre avec `"kind": "boss"` et quatre valeurs en plus. Quand il ne lui reste que
`rageHp` points de vie, il devient enragé : il prend l'image `rageSprite` et la vitesse
`rageSpeed`, et poursuit le héros jusqu'à `rageRange` pixels.

### Un personnage

C'est un type avec `"kind": "npc"` :

```json
"merchant": {
  "kind": "npc",
  "sprite": "sprites/villager.png",
  "width": 12,
  "height": 12,
  "talkRange": 24,
  "lines": "Bonjour !|Bienvenue dans ma boutique."
}
```

`talkRange` est la distance en pixels à laquelle le héros peut lui parler. `lines` contient ses
répliques, séparées par `|`. Avec une propriété `lines` sur l'objet dans Tiled, chaque personnage
peut dire autre chose.

### Un objet

C'est pareil, avec `"kind": "item"` et un effet :

```json
"big_coin": {
  "kind": "item",
  "sprite": "sprites/coin.png",
  "width": 10,
  "height": 10,
  "effect": "coin",
  "points": 50
}
```

| `effect` | Effet | Valeur à donner |
| --- | --- | --- |
| `coin` | Augmente le score | `points` |
| `heal` | Rend de la vie | `amount` |
| `victory` | Fait gagner la partie, une fois le boss de la carte battu | aucune |

### Un vase

Le type `jar` existe déjà : dans Tiled, poser un point dans le calque `entities` et écrire
`jar` dans sa *Class*. Le vase bloque le passage jusqu'à ce que le héros le casse avec Espace.

Pour en créer un autre, ajouter un type avec `"kind": "jar"`, l'image des morceaux
(`brokenSprite`) et le temps pendant lequel ils restent au sol, en secondes (`brokenTime`).

## Organisation du code

Le code est dans `core/src/main/java/com/tilequest` et suit le modèle MVC :

- **Modèle** : `world` (la partie et les cartes), `entity`, `move` et `item`
- **Vue** : `view`
- **Contrôleur** : `controller`
- **Chargement** : `data` lit les cartes Tiled et `entities.json`

## Tests

Les tests utilisent JUnit 4 :

```bash
./gradlew test
```

Si rien ne s'affiche, tous les tests passent.

## Crédits

- Images et sons : [Ninja Adventure](https://pixel-boy.itch.io/ninja-adventure-asset-pack) de
  pixel-boy, sous licence CC0
- [LibGDX](https://libgdx.com) pour le jeu et [Gson](https://github.com/google/gson) pour le JSON
