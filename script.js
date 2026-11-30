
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

// Animações e interações

const semMovimento = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
const podeAnimar = !semMovimento && "IntersectionObserver" in window;

// O vídeo de abertura começa sozinho (sem som) e pausa quando sai da tela

const videoAbertura = document.getElementById("videoAbertura");

if (podeAnimar) {

    let retomar = true;
    let visivel = false;

    new IntersectionObserver(function (entradas) {

        const apareceu = entradas[0].intersectionRatio >= 0.35;

        if (apareceu === visivel) {
            return;
        }

        visivel = apareceu;

        if (visivel) {
            if (retomar) {
                videoAbertura.play().catch(function () {});
            }
        } else {
            // Se a pessoa já tinha pausado, não volta a tocar sozinho
            retomar = !videoAbertura.paused;
            videoAbertura.pause();
        }

    }, { threshold: 0.35 }).observe(videoAbertura);

}

// Os blocos aparecem conforme a pessoa rola a página

if (podeAnimar) {

    const blocos = document.querySelectorAll(
        ".titulo-secao, .projeto-destaque, .projeto-texto, .etapa, .filtro, " +
        ".cargo-topo, .candidato, .videos figure, .integrante, .tecnologia, .aviso"
    );

    const observador = new IntersectionObserver(function (entradas) {

        entradas.forEach(function (entrada) {
            if (entrada.isIntersecting) {
                entrada.target.classList.add("visivel");
                observador.unobserve(entrada.target);
            }
        });

    }, { threshold: 0.12 });

    blocos.forEach(function (bloco) {

        const posicao = Array.from(bloco.parentElement.children).indexOf(bloco);

        bloco.style.setProperty("--atraso", (posicao % 5) * 0.1 + "s");
        bloco.classList.add("revelar");

        // Depois de aparecer, o bloco volta ao normal
        bloco.addEventListener("animationend", function (evento) {
            if (evento.animationName === "revelar") {
                bloco.classList.remove("revelar", "visivel");
            }
        });

        observador.observe(bloco);

    });

}

// Barra de progresso e destaque da seção atual no menu

const progresso = document.getElementById("progresso");
const secoes = document.querySelectorAll("main section[id]");

function aoRolar() {

    const total = document.documentElement.scrollHeight - window.innerHeight;
    progresso.style.transform = "scaleX(" + (total > 0 ? window.scrollY / total : 0) + ")";

    let atual = "";

    secoes.forEach(function (secao) {
        if (secao.getBoundingClientRect().top <= 140) {
            atual = secao.id;
        }
    });

    links.forEach(function (link) {
        link.classList.toggle("atual", link.getAttribute("href") === "#" + atual);
    });

}

window.addEventListener("scroll", aoRolar, { passive: true });
window.addEventListener("resize", aoRolar);
aoRolar();

// Filtro de candidatos por cargo

const botoesFiltro = document.querySelectorAll(".filtro button");

botoesFiltro.forEach(function (botao) {

    botao.addEventListener("click", function () {

        botoesFiltro.forEach(function (outro) {
            outro.setAttribute("aria-pressed", outro === botao);
        });

        document.querySelectorAll(".cargo").forEach(function (cargo) {
            const filtro = botao.dataset.filtro;
            cargo.hidden = filtro !== "todos" && cargo.dataset.cargo !== filtro;
        });

        aoRolar();

    });

});
