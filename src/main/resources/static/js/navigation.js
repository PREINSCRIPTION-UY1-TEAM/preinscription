
"use strict";

/* Gestion de la navigation publique */

document.addEventListener("DOMContentLoaded", () => {

    const boutonMenu = document.querySelector(".menu-toggle");
    const navigation = document.querySelector(".site-navigation");

    // Vérifie que les éléments existent sur la page.
    if (!boutonMenu || !navigation) {
        return;
    }

    // Centralise l'ouverture et la fermeture du menu.
    function modifierEtatMenu(ouvert) {

        navigation.classList.toggle("is-open", ouvert);

        boutonMenu.setAttribute(
            "aria-expanded",
            String(ouvert)
        );

        boutonMenu.setAttribute(
            "aria-label",
            ouvert ? "Fermer le menu" : "Ouvrir le menu"
        );
    }

    // Ouvre ou ferme le menu lors d'un clic.
    boutonMenu.addEventListener("click", () => {

        const ouvert =
            boutonMenu.getAttribute("aria-expanded") === "true";

        modifierEtatMenu(!ouvert);
    });

    // Ferme le menu après la sélection d'un lien.
    navigation.querySelectorAll("a").forEach(lien => {

        lien.addEventListener("click", () => {
            modifierEtatMenu(false);
        });
    });

    // Permet la fermeture du menu avec la touche Échap.
    document.addEventListener("keydown", evenement => {

        if (
            evenement.key === "Escape" &&
            boutonMenu.getAttribute("aria-expanded") === "true"
        ) {
            modifierEtatMenu(false);
            boutonMenu.focus();
        }
    });

    // Ferme le menu lorsque l'utilisateur clique en dehors.
    document.addEventListener("click", evenement => {

        if (
            !navigation.contains(evenement.target) &&
            !boutonMenu.contains(evenement.target)
        ) {
            modifierEtatMenu(false);
        }
    });

    // Réinitialise le menu lors du passage en mode ordinateur.
    const ecranOrdinateur = window.matchMedia(
        "(min-width: 1101px)"
    );

    ecranOrdinateur.addEventListener("change", evenement => {

        if (evenement.matches) {
            modifierEtatMenu(false);
        }
    });
});
