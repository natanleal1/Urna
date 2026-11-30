
const themeButton = document.getElementById("themeButton");
const menuButton = document.getElementById("menuButton");
const navLinks = document.getElementById("navLinks");

// Alternar entre modo claro e escuro

themeButton.addEventListener("click", function () {

    document.body.classList.toggle("dark");

    if (document.body.classList.contains("dark")) {
        themeButton.textContent = "☀";
        themeButton.setAttribute("aria-label", "Ativar modo claro");
    } else {
        themeButton.textContent = "☾";
        themeButton.setAttribute("aria-label", "Ativar modo escuro");
    }

});

// Abrir e fechar o menu em dispositivos menores

menuButton.addEventListener("click", function () {

    navLinks.classList.toggle("ativo");

    const menuAberto = navLinks.classList.contains("ativo");

    menuButton.textContent = menuAberto ? "✕" : "☰";
    menuButton.setAttribute("aria-expanded", menuAberto);

});

// Fechar o menu depois de clicar em uma seção

const links = navLinks.querySelectorAll("a");

links.forEach(function (link) {

    link.addEventListener("click", function () {

        navLinks.classList.remove("ativo");

        menuButton.textContent = "☰";
        menuButton.setAttribute("aria-expanded", "false");

    });

});
