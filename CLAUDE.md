# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

Dragomino board game core: a minimal DDD foundation, plain Java 25, no framework. Code, identifiers, exception messages and docs are in **French** (`Partie`, `Joueur`, `Domino`, `Plateau`, `Terrain`); keep new code in French to match. Package root: `io.shodo.dragomino`.

## Commands

Maven, Java 25 (`<release>25</release>`). There is no formatter or linter configured in the `pom.xml`.

```bash
mvn -B clean test                              # compile + full test suite
mvn -B test -Dtest=PartieTest                  # one test class
mvn -B test -Dtest=PartieTest#methodName       # one test method
```

Environment gotchas:
- Java 25 is required. If the default JDK is older, set `JAVA_HOME` to a JDK 25 (sdkman). The old macOS path `/Users/cjuste/...` does not exist on the Linux machine.
- In the Claude Code sandbox, Maven ignores the proxy from environment variables. Use a temporary `settings.xml` in `$TMPDIR`, or ask the user to run `! mvn -B test`. `.claude/settings.local.json` already allows writes to `~/.m2`.
- The CLI needs the full runtime classpath (slf4j + logback). `java -cp target/classes` alone fails.

## Architecture

Two layers, no dependency from `domaine` to `application`:

- `domaine/` holds the business rules.
  - `common/`: `Terrain` (enum: DESERT, VOLCAN, NEIGE, PRAIRIE, FORET, ROCHER), `Domino` (record of two `Terrain`, constant `Domino.DE_DEPART` = desert/neige).
  - `plateau/`: `Plateau` is a grid (`Map<Position, Terrain>`) starting with `DE_DEPART` at (0,0)/(0,1). `poser(domino, posPremier, posSecond)` requires adjacent, free cells, glued to the board, and returns the `Connexion`s (one per same-terrain neighbour). `Position(ligne, colonne)` is a record.
  - `domino/BoiteDominos`: the 28 official dominos, shuffled. `piocher(n)`.
  - `oeuf/`: `Oeuf` (terrain + `Contenu` VIDE/BEBE_DRAGON), `BoiteOeufs` (per-terrain shuffled stacks, 7 baby dragons per terrain).
  - `riviere/Riviere`: the 4 dominos on offer; `remplirRiviere`, `choisirUnDomino`, `vider`.
  - `personne/`: `Personne` (record, non-blank name). It is the human identity.
  - `partie/`: `Joueur` is a participant, a `Personne` plus its own `Plateau`. Its constructor is private and `Joueur.pour(Personne)` always creates a fresh board. `Partie` is the aggregate and owns the boxes and the river. `Partie.creer(List<Personne>)` builds one `Joueur` per `Personne`. `designerLePlusJeune` sets the first player. `choisirEtPoser` takes a river domino and places it for the current player, and empties the river once each player has picked. `passerAuJoueurSuivant` advances the turn.
- `application/` has two entry points:
  - `Dragomino`: CLI. Takes names as arguments, or prompts. Plays turns and draws the board in ASCII (`dessiner`).
  - `ServeurWeb` + `JeuWeb`: webapp on the JDK `HttpServer` (no framework), default port 8080, optional port argument. Static files in `src/main/resources/web/` (`index.html`, `app.js`, `app.css`). JSON API under `/api/*`. `JeuWeb` tracks the phase (AUCUNE, PLUS_JEUNE, EN_COURS, TERMINEE) and exposes state. Rules stay in the domain.

Invariants live in the domain, not in `Dragomino`: 2 to 4 players, non-empty name, no duplicate `Personne`. They surface as `IllegalArgumentException`. `Dragomino` only catches them and logs the error and usage on stderr with exit code 1. The 2 and 4 bounds are duplicated as constants in `Dragomino` only to drive the interactive prompt loop.

Output goes through slf4j/logback, not `System.out`. `src/main/resources/logback.xml` uses the bare pattern `%msg%n`, with levels below ERROR on stdout and ERROR on stderr. Interactive prompts are the exception: they are written directly to the `PrintStream` passed in, because they are user dialogue rather than logs.

Out of scope so far: scoring, egg collection, end-of-game detection beyond the empty river.

## Working conventions

- Test first. Tests are JUnit 5 + AssertJ and mirror the main package layout under `src/test/java`. `Dragomino` helpers (`initialiser`, `saisirNoms`, `jouerUnTour`, `dessiner`, `resume`) and `JeuWeb` are package-private so tests can drive them with `StringReader`.
- Randomness is injectable: `BoiteDominos(Random)` and `BoiteOeufs(Random)` are package-private, so tests can use a seeded `Random`.
- The project is a git repository (branch `main`).
