# Sécurité des traitements Java

## 1. Package `overflow` — `OverflowDemo`

Un montant dépasse la capacité de int et devient faux. Les méthodes Math...Exact refusent le calcul.

## 2. Package `conversion` — `ConversionDemo`

Un nombre trop grand change de valeur lors de sa conversion. Vérifier ses limites avant de le convertir.

## 3. Package `decimal` — `BigDecimalDemo`

Un prix décimal peut être stocké avec une petite erreur en double. BigDecimal construit à partir du texte conserve le prix exact et permet de choisir les arrondis.

## 4. Package `validation` — `AmountValidationDemo`

Une valeur qui ne représente pas un nombre (NaN) peut passer un contrôle de limites. Double.isFinite refuse NaN et les infinis.

## 5. Package `chemins` — `PathDemo`

Un nom de fichier peut conduire en dehors du dossier autorisé, même avec un lien symbolique. Vérifier le véritable emplacement du fichier avant de le lire.

## 6. Package `creation` — `CreationDemo`

Enregistrer sous un nom déjà utilisé peut effacer un document. CREATE_NEW refuse de remplacer un fichier existant.


## 7. Package `flux` — `FileResourceDemo`

Si une erreur survient avant close(), le fichier reste ouvert. try-with-resources le ferme automatiquement, même en cas d’erreur.

## 8. Package `taille` — `FileSizeDemo`

Un fichier trop gros peut remplir la mémoire. Lire au maximum la limite autorisée plus un octet permet de détecter et refuser le dépassement.

