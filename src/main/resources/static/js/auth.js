
"use strict";

/* ==========================================================
   INTERACTIONS DES FORMULAIRES D'AUTHENTIFICATION
   ========================================================== */

document.addEventListener("DOMContentLoaded", () => {

    // Icône utilisée lorsque le mot de passe est masqué.
    const iconeOeil = `
        <svg xmlns="http://www.w3.org/2000/svg"
             width="20"
             height="20"
             viewBox="0 0 24 24"
             fill="none"
             stroke="currentColor"
             stroke-width="1.7"
             stroke-linecap="round"
             stroke-linejoin="round"
             aria-hidden="true">

            <path d="M2 12s3.6-7 10-7 10 7 10 7
                     -3.6 7-10 7-10-7-10-7Z"/>

            <circle cx="12" cy="12" r="3"/>

        </svg>
    `;

    // Icône barrée lorsque le mot de passe est visible.
    const iconeOeilBarre = `
        <svg xmlns="http://www.w3.org/2000/svg"
             width="20"
             height="20"
             viewBox="0 0 24 24"
             fill="none"
             stroke="currentColor"
             stroke-width="1.7"
             stroke-linecap="round"
             stroke-linejoin="round"
             aria-hidden="true">

            <path d="m3 3 18 18"/>

            <path d="M10.6 10.6a2 2 0 0 0 2.8 2.8"/>

            <path d="M9.9 5.2A10.8 10.8 0 0 1 12 5
                     c6.4 0 10 7 10 7
                     a18 18 0 0 1-3 3.8"/>

            <path d="M6.3 6.3C3.5 8.2 2 12 2 12
                     s3.6 7 10 7
                     a10.8 10.8 0 0 0 5.7-1.7"/>

        </svg>
    `;


    // Centralise la visibilité et l'apparence du bouton.
    function modifierVisibilite(champ, bouton, visible) {

        champ.type = visible ? "text" : "password";

        bouton.innerHTML = visible
            ? iconeOeilBarre
            : iconeOeil;

        // Libellé accessible aux lecteurs d'écran.
        bouton.setAttribute(
            "aria-label",
            "Afficher le mot de passe"
        );

        bouton.setAttribute(
            "aria-pressed",
            String(visible)
        );

        // Indication affichée au survol de l'icône.
        bouton.title = visible
            ? "Masquer le mot de passe"
            : "Afficher le mot de passe";
    }


    // Initialise tous les boutons associés aux mots de passe.
    const boutons = document.querySelectorAll(
        "[data-password-toggle]"
    );

    boutons.forEach(bouton => {

        const identifiant = bouton.getAttribute(
            "data-password-toggle"
        );

        const champ = document.getElementById(identifiant);

        // Vérifie que le champ associé existe.
        if (!(champ instanceof HTMLInputElement)) {
            return;
        }

        // Le mot de passe est masqué par défaut.
        modifierVisibilite(champ, bouton, false);

        bouton.hidden = false;

        // Alterne entre les deux états lors d'un clic.
        bouton.addEventListener("click", () => {

            const visible = champ.type === "password";

            modifierVisibilite(champ, bouton, visible);
        });
    });


    // Masque les mots de passe avant l'envoi du formulaire.
    document.querySelectorAll(".auth-form").forEach(formulaire => {

        formulaire.addEventListener("submit", () => {

            formulaire.querySelectorAll(
                "[data-password-toggle]"
            ).forEach(bouton => {

                const champ = document.getElementById(
                    bouton.getAttribute("data-password-toggle")
                );

                if (champ instanceof HTMLInputElement) {

                    modifierVisibilite(
                        champ,
                        bouton,
                        false
                    );
                }
            });
        });
    });
});
