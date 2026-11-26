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

Environment gotchas (recorded in `docs/plans/2026-11-10-socle-ddd-dragomino.md`):
- The default JDK on this machine is 17, so force `JAVA_HOME=/Users/cjuste/.sdkman/candidates/java/25.0.3-tem` before running Maven.
- In the Claude Code sandbox, Maven ignores the proxy from environment variables. Use a temporary `settings.xml` in `$TMPDIR`, or ask the user to run `! mvn -B test`. `.claude/settings.local.json` already allows writes to `~/.m2`.
- The CLI needs the full runtime classpath (slf4j + logback). `java -cp target/classes` alone fails.

## Architecture

Two layers, no dependency from `domaine` to `application`:

- `domaine/` holds the business rules.
  - `common/`: `Terrain` (enum: DESERT, VOLCAN, PRAIRIE), `Domino` (record of two `Terrain`, with the constant `omino.DE_DEPART` = desert/volcan), `Plateau` (starts with only `DE_DEPART`, exposes an unmodifiable list).
  - `personne/`: `Personne` (record, non-blank name). It is the human identity.
  - `partie/`: `Joueur` is a participant, a `Personne` plus its own `Plateau`. Its constructor is private and `Joueur.pour(Personne)` always creates a fresh board. `Partie` is the aggregate. `Partie.creer(List<Personne>)` builds one `Joueur` per `Personne`.
- `application/Dragomino` is the CLI entry point. It takes names as arguments, or prompts interactively when there are none.

Invariants live in the domain, not in `Dragomino`: 2 to 4 players, non-empty name, no duplicate `Personne`. They surface as `IllegalArgumentException`. `Dragomino` only catches them and logs the error and usage on stderr with exit code 1. The 2 and 4 bounds are duplicated as constants in `Dragomino` only to drive the interactive prompt loop.

Output goes through slf4j/logback, not `System.out`. `src/main/resources/logback.xml` uses the bare pattern `%msg%n`, with levels below ERROR on stdout and ERROR on stderr. Interactive prompts are the exception: they are written directly to the `PrintStream` passed in, because they are user dialogue rather than logs.

Out of scope so far: placing tiles, drawing, scoring, turns.

## Working conventions

- Test first. Tests are JUnit 5 + AssertJ and mirror the main package layout under `src/test/java`. `Dragomino` helpers (`initialiser`, `saisirNoms`, `resume`) are package-private so tests can drive them with `StringReader`.
- `docs/plans/` holds the dated plan and step log for the work done so far. Update it as steps complete, and add new plans there.
- The project is not a git repository.
