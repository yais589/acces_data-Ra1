# Botiga Online

Aplicació Java amb JDBC i MySQL per gestionar productes, clients, comandes i descomptes.

## Base de dades

Executa l'script SQL:

```bash
mysql -u root -p < sql/schema.sql
```

Crea la base de dades `botiga`, les taules i unes dades de prova.

**Atenció:** si ja existeix, tornar a executar l'script esborra les taules i
totes les dades.

## Configuració

La connexió està a `src/util/Connexio.java`. Per defecte:

- URL: `jdbc:mysql://localhost:3306/botiga`
- Usuari: `root`
- Contrasenya: `1234`

També es poden indicar amb les variables d'entorn `DB_URL`, `DB_USER` i
`DB_PASSWORD`, o amb les propietats `db.url`, `db.user` i `db.password`.

## Driver

Cal tenir el connector JDBC de MySQL a la carpeta `lib/`:

```bash
mkdir -p lib
curl -L -o lib/mysql-connector-j-9.1.0.jar \
  https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/9.1.0/mysql-connector-j-9.1.0.jar
```

## Compilació

Linux, Git Bash o WSL:

```bash
javac -encoding UTF-8 -cp "lib/*" -d out $(find src -name "*.java")
```

Windows (PowerShell):

```powershell
javac -encoding UTF-8 -cp "lib/*" -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
```

## Execució

```bash
java -cp "out:lib/*" App
```

A Windows, canvia els dos punts per un punt i coma: `"out;lib/*"`.

## Proves

Després de compilar `src`, les comprovacions de la comanda (estoc, rollback i
savepoint) es poden executar amb la base de dades en marxa:

```bash
javac -encoding UTF-8 -cp "out:lib/*" -d out proves/ProvesComanda.java
java -cp "out:lib/*" ProvesComanda
```

A Windows, canvia els dos punts per un punt i coma: `"out;lib/*"`.

## Menú

```
1. Gestionar productes
2. Gestionar clients
3. Crear comanda
4. Consultes (JOIN)
5. Gestionar descomptes
0. Sortir
```
