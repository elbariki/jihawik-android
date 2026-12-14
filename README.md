# جهويك – Android 1.2 Offline

Application de révision de التربية الإسلامية pour la première année du baccalauréat. Tous les cours, examens et corrigés, le support de 20 pages, le cadre de référence et les QCM sont intégrés dans l'APK. Les cartes mentales utilisent les textes déjà présents dans chaque leçon. Aucun accès Internet n'est demandé par l'application; la WebView bloque les chargements réseau. La compilation nécessite les outils Android/Gradle et leurs dépendances.

## Compiler et tester
- GitHub Actions > Build Jihawik APK > sélectionner la branche release/1.2-offline.
- Le workflow contrôle les ressources locales, construit l'APK debug et exécute des tests sur émulateur Android.
- Télécharger Jihawik-APK dans Artifacts et extraire Jihawik.apk.
- Sur un téléphone : installer, couper Wi-Fi et données mobiles avant le premier lancement, vérifier cours, cartes mentales, examens, cadre de référence, support, QCM et dernier score.
- Le stockage local conserve le dernier score sur le même appareil; il n'est pas synchronisé.

## Signature
L'APK debug est réservé aux tests. Une diffusion durable exige une clé de signature release privée et stable, conservée par le propriétaire. Ne jamais publier le fichier de clé ni ses mots de passe dans GitHub. La mise à jour depuis un APK signé par une autre clé peut nécessiter une désinstallation (avec perte des données locales). Aucune clé de production n'est créée ni commise ici.
