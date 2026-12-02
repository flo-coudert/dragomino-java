'use strict';

const TERRAINS = {
  DESERT: { nom: 'Désert', icone: '🏜️', couleur: '#e3b765' },
  NEIGE: { nom: 'Neige', icone: '❄️', couleur: '#cfe3f1' },
  PRAIRIE: { nom: 'Prairie', icone: '🌿', couleur: '#79b95f' },
  VOLCAN: { nom: 'Volcan', icone: '🌋', couleur: '#d2552f' },
};

const NOMBRE_MINIMUM_DE_JOUEURS = 2;
const NOMBRE_MAXIMUM_DE_JOUEURS = 4;

const app = document.getElementById('app');
const toast = document.getElementById('toast');

let etat = { phase: 'AUCUNE' };
let noms = ['', ''];
let domino = null; // indice, dans la rivière, du domino choisi
let poses = []; // cases cliquées pour le domino choisi : { ligne, colonne, terrain }
let possibles = []; // poses acceptées par le domaine pour le domino choisi
let minuteur;

const echapper = (texte) =>
  String(texte).replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' })[c]);

function terrain(code) {
  if (TERRAINS[code]) return TERRAINS[code];
  const teinte = [...code].reduce((somme, c) => (somme * 31 + c.charCodeAt(0)) % 360, 7);
  return { nom: code.charAt(0) + code.slice(1).toLowerCase(), icone: '◆', couleur: `hsl(${teinte} 45% 58%)` };
}

const teinteDuJoueur = (indice) => [32, 205, 135, 285][indice % 4];
const initiale = (nom) => [...nom][0]?.toUpperCase() ?? '?';

function annoncer(texte, genre = 'info') {
  toast.textContent = texte;
  toast.className = `visible ${genre}`;
  clearTimeout(minuteur);
  minuteur = setTimeout(() => (toast.className = ''), 4500);
}

async function api(chemin, parametres) {
  const options = parametres
    ? {
        method: 'POST',
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
        body: new URLSearchParams(parametres),
      }
    : {};
  const reponse = await fetch(chemin, options);
  const corps = await reponse.json();
  if (!reponse.ok) throw new Error(corps.erreur ?? 'Erreur inconnue');
  return corps;
}

/* ---------- Rendu ---------- */

function pastille(code) {
  const t = terrain(code);
  return `<span class="terrain-chip" style="--c:${t.couleur}">${t.icone} ${t.nom}</span>`;
}

function dominoHtml(d) {
  const moitie = (code) => `<span class="moitie" style="--c:${terrain(code).couleur}">${terrain(code).icone}</span>`;
  return `<span class="domino">${moitie(d.premier)}${moitie(d.second)}</span>`;
}

/** Les cases où l'on peut cliquer : celles du premier terrain, puis, une fois celui-ci posé, celles du second. */
function casesEligibles() {
  if (domino === null) return new Map();
  const premiere = poses[0];
  const cases = new Map();
  for (const p of possibles) {
    if (!premiere) cases.set(`${p.ligne1},${p.colonne1}`, { ligne: p.ligne1, colonne: p.colonne1 });
    else if (p.ligne1 === premiere.ligne && p.colonne1 === premiere.colonne)
      cases.set(`${p.ligne2},${p.colonne2}`, { ligne: p.ligne2, colonne: p.colonne2 });
  }
  return cases;
}

/**
 * Le plateau d'un joueur. Pour le joueur actif, une couronne de cases vides l'entoure, et seules les cases où le
 * domaine accepte le terrain à placer sont cliquables.
 */
function plateauHtml(joueur, actif) {
  const cases = new Map(joueur.plateau.map((c) => [`${c.ligne},${c.colonne}`, c.terrain]));
  const apercus = new Map(poses.map((p, i) => [`${p.ligne},${p.colonne}`, { ...p, rang: i + 1 }]));
  const eligibles = actif ? casesEligibles() : new Map();
  const marge = actif ? 1 : 0;
  const lignes = joueur.plateau.map((c) => c.ligne);
  const colonnes = joueur.plateau.map((c) => c.colonne);
  const ligneMin = Math.min(Math.min(...lignes) - marge, ...[...eligibles.values()].map((c) => c.ligne));
  const ligneMax = Math.max(Math.max(...lignes) + marge, ...[...eligibles.values()].map((c) => c.ligne));
  const colonneMin = Math.min(Math.min(...colonnes) - marge, ...[...eligibles.values()].map((c) => c.colonne));
  const colonneMax = Math.max(Math.max(...colonnes) + marge, ...[...eligibles.values()].map((c) => c.colonne));

  let html = `<div class="plateau" style="grid-template-columns:repeat(${colonneMax - colonneMin + 1}, var(--case))">`;
  for (let l = ligneMin; l <= ligneMax; l++) {
    for (let c = colonneMin; c <= colonneMax; c++) {
      const cle = `${l},${c}`;
      if (cases.has(cle)) {
        const t = terrain(cases.get(cle));
        html += `<div class="case terrain" style="--c:${t.couleur}" title="${t.nom}">${t.icone}</div>`;
      } else if (apercus.has(cle)) {
        const a = apercus.get(cle);
        const t = terrain(a.terrain);
        html += `<button type="button" class="case apercu" style="--c:${t.couleur}" data-action="recommencer-pose" title="Annuler ce choix"><span class="rang">${a.rang}</span>${t.icone}</button>`;
      } else if (eligibles.has(cle)) {
        html += `<button type="button" class="case vide pret" data-action="case" data-ligne="${l}" data-colonne="${c}" aria-label="Poser ici"></button>`;
      } else {
        html += '<div class="case vide"></div>';
      }
    }
  }
  return `${html}</div>`;
}

function consigne() {
  if (domino === null) return '① Choisissez un domino dans la rivière.';
  const d = etat.riviere[domino];
  if (possibles.length === 0) return 'Ce domino ne peut être posé nulle part.';
  if (poses.length === 0) return `② Cliquez la case du <strong>premier</strong> terrain ${pastille(d.premier)}`;
  return `③ Cliquez la case voisine du <strong>second</strong> terrain ${pastille(d.second)}`;
}

function rendreAccueil() {
  const champs = noms
    .map(
      (nom, i) => `
      <div class="champ">
        <label for="nom-${i}">Joueur ${i + 1}</label>
        <input id="nom-${i}" data-nom="${i}" value="${echapper(nom)}" maxlength="30" autocomplete="off" placeholder="Nom du joueur ${i + 1}">
        ${noms.length > NOMBRE_MINIMUM_DE_JOUEURS ? `<button type="button" class="icone" data-action="retirer-joueur" data-index="${i}" aria-label="Retirer ce joueur">✕</button>` : ''}
      </div>`,
    )
    .join('');
  return `
    <section class="carte accueil">
      <h2>Nouvelle partie</h2>
      <p class="aide">${NOMBRE_MINIMUM_DE_JOUEURS} à ${NOMBRE_MAXIMUM_DE_JOUEURS} joueurs, avec des noms différents.</p>
      <form data-form="commencer">
        ${champs}
        <div class="actions">
          ${noms.length < NOMBRE_MAXIMUM_DE_JOUEURS ? '<button type="button" class="bouton secondaire" data-action="ajouter-joueur">+ Ajouter un joueur</button>' : ''}
          <button type="submit" class="bouton">Commencer la partie</button>
        </div>
      </form>
    </section>`;
}

function rendrePlusJeune() {
  const choix = etat.joueurs
    .map(
      (j, i) => `
      <button type="button" class="choix-joueur" data-action="plus-jeune" data-numero="${i + 1}">
        <span class="avatar" style="--h:${teinteDuJoueur(i)}">${echapper(initiale(j.nom))}</span>${echapper(j.nom)}
      </button>`,
    )
    .join('');
  return `
    <section class="carte accueil">
      <h2>Qui est le plus jeune joueur ?</h2>
      <p class="aide">Il commencera, puis on jouera dans l'ordre de la table.</p>
      <div class="choix-joueurs">${choix}</div>
    </section>`;
}

function rendrePartie() {
  const termine = etat.phase === 'TERMINEE';
  const courant = etat.joueurs[etat.courant];
  const puces = etat.joueurs
    .map(
      (j, i) => `
      <div class="puce ${i === etat.courant && !termine ? 'actif' : ''}">
        <span class="avatar" style="--h:${teinteDuJoueur(i)}">${echapper(initiale(j.nom))}</span>${echapper(j.nom)}
      </div>`,
    )
    .join('');

  if (termine) {
    const plateaux = etat.joueurs
      .map(
        (j, i) => `
        <section class="carte">
          <div class="carte-nom"><span class="avatar" style="--h:${teinteDuJoueur(i)}">${echapper(initiale(j.nom))}</span><h2>${echapper(j.nom)}</h2></div>
          <div class="plateau-cadre">${plateauHtml(j, false)}</div>
        </section>`,
      )
      .join('');
    return `
      <div class="joueurs">${puces}</div>
      <section class="carte fin">
        <h2>Manche terminée 🎉</h2>
        <p class="aide">La rivière est vide : voici les plateaux de chacun.</p>
        <div class="actions" style="justify-content:center"><button type="button" class="bouton" data-action="nouvelle-partie">Nouvelle partie</button></div>
      </section>
      <div class="autres">${plateaux}</div>`;
  }

  const riviere = etat.riviere
    .map(
      (d, i) => `
      <button type="button" class="domino-choix ${i === domino ? 'choisi' : ''}" data-action="domino" data-index="${i}">
        ${dominoHtml(d)}<span class="libelle">${terrain(d.premier).nom} / ${terrain(d.second).nom}</span>
      </button>`,
    )
    .join('');
  const autres = etat.joueurs
    .map((j, i) => [j, i])
    .filter(([, i]) => i !== etat.courant)
    .map(
      ([j, i]) => `
      <section class="carte mini">
        <div class="carte-nom"><span class="avatar" style="--h:${teinteDuJoueur(i)}">${echapper(initiale(j.nom))}</span><h3 style="margin:0">${echapper(j.nom)}</h3></div>
        <div class="plateau-cadre">${plateauHtml(j, false)}</div>
      </section>`,
    )
    .join('');

  return `
    <div class="joueurs">${puces}</div>
    <div class="table">
      <section class="carte">
        <h2>Tour de ${echapper(courant.nom)}</h2>
        <p class="consigne">${consigne()}${poses.length ? ' <button type="button" class="icone" data-action="recommencer-pose">↺ Recommencer</button>' : ''}</p>
        <div class="plateau-cadre">${plateauHtml(courant, true)}</div>
      </section>
      <section class="carte">
        <h3>Rivière</h3>
        <div class="riviere">${riviere}</div>
      </section>
    </div>
    <div class="autres">${autres}</div>`;
}

function rendre() {
  app.innerHTML =
    etat.phase === 'PLUS_JEUNE'
      ? rendrePlusJeune()
      : etat.phase === 'EN_COURS' || etat.phase === 'TERMINEE'
        ? rendrePartie()
        : rendreAccueil();
}

/* ---------- Actions ---------- */

async function executer(chemin, parametres, succes) {
  try {
    etat = await api(chemin, parametres);
    domino = null;
    poses = [];
    possibles = [];
    if (succes) annoncer(succes, 'ok');
  } catch (erreur) {
    poses = [];
    annoncer(erreur.message, 'erreur');
  }
  rendre();
}

async function poser() {
  const [premier, second] = poses;
  await executer(
    '/api/jouer',
    [
      ['domino', domino + 1],
      ['ligne1', premier.ligne],
      ['colonne1', premier.colonne],
      ['ligne2', second.ligne],
      ['colonne2', second.colonne],
    ],
    'Domino posé ✔',
  );
}

async function cliquerSurUneCase(ligne, colonne) {
  if (domino === null) return;
  const d = etat.riviere[domino];
  if (poses.length === 0) {
    poses = [{ ligne, colonne, terrain: d.premier }];
    rendre();
  } else if (poses[0].ligne === ligne && poses[0].colonne === colonne) {
    poses = [];
    rendre();
  } else {
    poses.push({ ligne, colonne, terrain: d.second });
    await poser();
  }
}

document.addEventListener('click', async (evenement) => {
  const cible = evenement.target.closest('[data-action]');
  if (!cible) return;
  const { action, index, numero, ligne, colonne } = cible.dataset;
  switch (action) {
    case 'ajouter-joueur':
      noms.push('');
      rendre();
      document.getElementById(`nom-${noms.length - 1}`)?.focus();
      break;
    case 'retirer-joueur':
      noms.splice(Number(index), 1);
      rendre();
      break;
    case 'plus-jeune':
      await executer('/api/plus-jeune', [['numero', numero]]);
      break;
    case 'domino': {
      const choix = Number(index);
      poses = [];
      if (domino === choix) {
        domino = null;
        possibles = [];
      } else {
        try {
          possibles = (await api(`/api/poses?domino=${choix + 1}`)).poses;
          domino = choix;
        } catch (erreur) {
          annoncer(erreur.message, 'erreur');
        }
      }
      rendre();
      break;
    }
    case 'case':
      await cliquerSurUneCase(Number(ligne), Number(colonne));
      break;
    case 'recommencer-pose':
      poses = [];
      rendre();
      break;
    case 'nouvelle-partie':
      noms = etat.joueurs.map((j) => j.nom);
      await executer('/api/reinitialiser', []);
      break;
  }
});

document.addEventListener('input', (evenement) => {
  const i = evenement.target.dataset?.nom;
  if (i !== undefined) noms[Number(i)] = evenement.target.value;
});

document.addEventListener('submit', async (evenement) => {
  if (evenement.target.dataset.form !== 'commencer') return;
  evenement.preventDefault();
  const saisis = noms.map((nom) => nom.trim());
  if (saisis.some((nom) => nom === '')) {
    annoncer('Chaque joueur doit avoir un nom.', 'erreur');
    return;
  }
  noms = saisis;
  await executer('/api/partie', saisis.map((nom) => ['noms', nom]));
});

(async function demarrer() {
  try {
    etat = await api('/api/etat');
  } catch (erreur) {
    annoncer('Serveur injoignable : ' + erreur.message, 'erreur');
  }
  rendre();
})();
