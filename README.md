# UltraEnchants — Minecraft 26.4

Port Fabric d'UltraEnchants pour **Minecraft 26.4**, compilé avec **Java 25**.
Le mod définit 40 enchantements sous forme de ressources de données. Le port des
effets est encore partiel : seuls les enchantements listés ci-dessous ont un
comportement implémenté dans cette branche.

## Prérequis

- Minecraft 26.4
- Fabric Loader 0.20.1 ou supérieur
- Fabric API 0.169.3+26.4 ou compatible avec Minecraft 26.4
- Java 25 ou supérieur

## Compilation

Depuis la racine du dépôt :

```bash
./gradlew build
```

Le JAR est généré dans `build/libs/`. La compilation CI utilise le workflow
GitHub Actions `26.4 Java CI with Gradle` sur la branche `26.4`.

## Effets actuellement implémentés

- **Combat rapproché** : Vol de Vie, Vampirisme, Lame Venimeuse, Saignement,
  Inferno, Graviton, Berserker, Exécution, Déchirement d'Âme et Foudre Céleste.
- **Projectiles** : Flèche Explosive, Flèche de Wither, Tir Glacé, Sniper,
  Foudre en Chaîne et Guidage.
- **Armure et survie** : Réflexion, Résistance au Wither, Immortalité,
  Anti-Gravité, Vitesse Accrue, Ressort, Peau de Fer, Ailes d'Ange et
  Magnétisme.
- **Outils** : Pioche Magnétique, Replantation, Extraction Minière, Pioche
  Titan, Bûcheron, Fusion Automatique et Mine Explosive.

Les enchantements Multitir+, Ricochet, Gardien, Marcheur de Lave, Dash,
Malédiction de Dégradation, Lié à l'Âme et Épines Acérées sont définis mais
leurs effets ne sont pas encore implémentés.

## Ressources

Les définitions d'enchantements sont dans
`src/main/resources/data/ultraenchants/enchantment/`. Les traductions sont dans
`src/main/resources/assets/ultraenchants/lang/`. Les effets serveur sont gérés
par `src/main/java/com/ultraenchants/init/ModEnchantments.java`.

## Licence

MIT — libre d'utilisation, modification et redistribution.
