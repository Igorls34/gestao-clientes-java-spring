/* ==========================================================================
   Interações client-side (nenhum código Java é alterado).
   - Busca instantânea, filtro por status/situação
   - Ordenação por coluna
   - Paginação
   - Modal de confirmação (arquivar/reativar)
   ========================================================================== */
(function () {
    "use strict";

    /* ---------- Modal de confirmação ---------- */
    function confirmar(mensagem, aoConfirmar) {
        var backdrop = document.createElement("div");
        backdrop.className = "modal-backdrop";
        backdrop.innerHTML =
            '<div class="modal">' +
            '<div class="modal__title">Confirmação</div>' +
            '<div class="modal__text">' + mensagem + '</div>' +
            '<div class="modal__actions">' +
            '<button class="btn btn--ghost" data-cancel type="button">Cancelar</button>' +
            '<button class="btn btn--danger" data-ok type="button">Confirmar</button>' +
            '</div>' +
            '</div>';
        backdrop.querySelector("[data-ok]").onclick = function () {
            backdrop.remove();
            aoConfirmar();
        };
        backdrop.querySelector("[data-cancel]").onclick = function () { backdrop.remove(); };
        backdrop.addEventListener("click", function (e) { if (e.target === backdrop) backdrop.remove(); });
        document.body.appendChild(backdrop);
    }

    var formularios = document.querySelectorAll("form[data-confirm]");
    formularios.forEach(function (form) {
        form.addEventListener("submit", function (e) {
            e.preventDefault();
            confirmar(form.getAttribute("data-confirm"), function () { form.submit(); });
        });
    });

    /* ---------- Tabela (busca + filtro + ordenação + paginação) ---------- */
    var table = document.querySelector("[data-table]");
    if (!table) return;

    var tbody = table.querySelector("tbody");
    var linhas = Array.prototype.slice.call(tbody.querySelectorAll("tr[data-status]"));
    var linhaVazia = tbody.querySelector("tr[data-empty]");

    var busca = document.querySelector("[data-search]");
    var filtroStatus = document.querySelector("[data-filter-status]");
    var filtroAtivo = document.querySelector("[data-filter-ativo]");
    var seletorTamanho = document.querySelector("[data-page-size]");
    var paginacao = document.querySelector("[data-pagination]");
    var contador = document.querySelector("[data-count]");

    var pagina = 1;
    var tamanho = seletorTamanho ? parseInt(seletorTamanho.value, 10) : 10;
    var ordenacao = null; // { coluna, tipo, asc }

    function filtrar() {
        var termo = busca ? busca.value.trim().toLowerCase() : "";
        var status = filtroStatus ? filtroStatus.value : "";
        var ativo = filtroAtivo ? filtroAtivo.value : "";
        return linhas.filter(function (linha) {
            var okTermo = !termo || linha.textContent.toLowerCase().indexOf(termo) !== -1;
            var okStatus = !status || linha.getAttribute("data-status") === status;
            var okAtivo = !ativo || linha.getAttribute("data-ativo") === ativo;
            return okTermo && okStatus && okAtivo;
        });
    }

    function ordenarLista(lista) {
        if (!ordenacao) return lista;
        return lista.slice().sort(function (a, b) {
            var av = a.children[ordenacao.coluna].textContent.trim();
            var bv = b.children[ordenacao.coluna].textContent.trim();
            var resultado;
            if (ordenacao.tipo === "number") {
                resultado = parseInt(av, 10) - parseInt(bv, 10);
            } else {
                resultado = av.localeCompare(bv, "pt", { sensitivity: "base" });
            }
            return ordenacao.asc ? resultado : -resultado;
        });
    }

    function renderizar() {
        var lista = ordenarLista(filtrar());
        var totalPaginas = Math.max(1, Math.ceil(lista.length / tamanho));
        if (pagina > totalPaginas) pagina = totalPaginas;

        linhas.forEach(function (l) { l.style.display = "none"; });
        var inicio = (pagina - 1) * tamanho;
        lista.slice(inicio, inicio + tamanho).forEach(function (l) { l.style.display = ""; });

        if (linhaVazia) linhaVazia.style.display = lista.length === 0 ? "" : "none";
        if (contador) contador.textContent = lista.length;
        desenharPaginacao(pagina, totalPaginas);
        animarLinhasVisiveis();
    }

    function desenharPaginacao(paginaAtual, totalPaginas) {
        if (!paginacao) return;
        paginacao.innerHTML = "";
        function botao(rotulo, alvo, desabilitado, ativo) {
            var b = document.createElement("button");
            b.type = "button";
            b.textContent = rotulo;
            if (desabilitado) b.disabled = true;
            if (ativo) b.classList.add("active");
            b.addEventListener("click", function () {
                if (!desabilitado) { pagina = alvo; renderizar(); }
            });
            paginacao.appendChild(b);
        }
        botao("‹", paginaAtual - 1, paginaAtual <= 1, false);
        for (var i = 1; i <= totalPaginas; i++) {
            var deveMostrar = totalPaginas <= 7 || i === 1 || i === totalPaginas || Math.abs(i - paginaAtual) <= 1;
            if (deveMostrar) {
                botao(String(i), i, false, i === paginaAtual);
            } else if (i === paginaAtual - 2 || i === paginaAtual + 2) {
                var reticencias = document.createElement("span");
                reticencias.textContent = "…";
                paginacao.appendChild(reticencias);
            }
        }
        botao("›", paginaAtual + 1, paginaAtual >= totalPaginas, false);
    }

    function animarLinhasVisiveis() {
        linhas.forEach(function (l, i) {
            if (l.style.display === "none") return;
            l.style.animation = "none";
            void l.offsetHeight; // reflow para reiniciar a animação
            l.style.animation = "";
            l.style.animationDelay = (i * 0.04) + "s";
        });
    }

    function ordenarPor(coluna, tipo) {
        if (ordenacao && ordenacao.coluna === coluna) {
            ordenacao.asc = !ordenacao.asc;
        } else {
            ordenacao = { coluna: coluna, tipo: tipo, asc: true };
        }
        // reordena o DOM para manter a consistência visual
        var lista = ordenarLista(Array.prototype.slice.call(tbody.querySelectorAll("tr[data-status]")));
        lista.forEach(function (l) { tbody.appendChild(l); });
        linhas = Array.prototype.slice.call(tbody.querySelectorAll("tr[data-status]"));
        renderizar();
    }

    function debounce(fn, ms) {
        var t;
        return function () {
            var args = arguments, ctx = this;
            clearTimeout(t);
            t = setTimeout(function () { fn.apply(ctx, args); }, ms);
        };
    }

    if (busca) busca.addEventListener("input", debounce(function () { pagina = 1; renderizar(); }, 150));
    if (filtroStatus) filtroStatus.addEventListener("change", function () { pagina = 1; renderizar(); });
    if (filtroAtivo) filtroAtivo.addEventListener("change", function () { pagina = 1; renderizar(); });
    if (seletorTamanho) seletorTamanho.addEventListener("change", function () {
        tamanho = parseInt(seletorTamanho.value, 10);
        pagina = 1;
        renderizar();
    });

    table.querySelectorAll("th[data-sort]").forEach(function (th) {
        th.addEventListener("click", function () {
            ordenarPor(parseInt(th.getAttribute("data-column"), 10), th.getAttribute("data-type"));
        });
    });

    renderizar();
})();
