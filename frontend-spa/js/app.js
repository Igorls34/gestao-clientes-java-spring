/* ==========================================================================
   SPA — consome a API REST via fetch (sem framework, sem build).
   ========================================================================== */
(function () {
    "use strict";

    var API = (typeof API_BASE !== "undefined" ? API_BASE : "http://localhost:8080").replace(/\/$/, "");
    var TAMANHO = 10;

    var clientes = [];
    var pagina = 1;
    var termo = "", status = "", ativo = "";

    var tbody = document.querySelector("[data-tbody]");
    var busca = document.querySelector("[data-search]");
    var filtroStatus = document.querySelector("[data-filtro-status]");
    var filtroAtivo = document.querySelector("[data-filtro-ativo]");
    var paginacao = document.querySelector("[data-paginacao]");
    var contador = document.querySelector("[data-count]");
    var vazio = document.querySelector("[data-vazio]");

    var modal = document.querySelector("[data-modal]");
    var modalTitulo = document.querySelector("[data-modal-titulo]");
    var formCliente = document.querySelector("[data-form-cliente]");
    var formErro = document.querySelector("[data-form-erro]");

    var modalNotas = document.querySelector("[data-modal-notas]");
    var notasTitulo = document.querySelector("[data-notas-titulo]");
    var formNota = document.querySelector("[data-form-nota]");
    var notasLista = document.querySelector("[data-notas-lista]");

    var editandoId = null;
    var clienteNotas = null;

    function esc(s) {
        return String(s == null ? "" : s).replace(/[&<>"']/g, function (c) {
            return { "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c];
        });
    }

    function carregar() {
        var params = new URLSearchParams();
        if (termo) params.set("termo", termo);
        if (status) params.set("status", status);
        if (ativo) params.set("ativo", ativo);
        fetch(API + "/clientes?" + params.toString())
            .then(function (r) { if (!r.ok) throw new Error("HTTP " + r.status); return r.json(); })
            .then(function (lista) { clientes = lista; pagina = 1; renderizar(); })
            .catch(function () {
                tbody.innerHTML = "";
                contador.textContent = "0";
                vazio.hidden = false;
                vazio.querySelector("h3").textContent = "Não foi possível conectar";
                vazio.querySelector("p").textContent = "Verifique se a API está no ar em " + API;
            });
    }

    function renderizar() {
        var total = Math.max(1, Math.ceil(clientes.length / TAMANHO));
        if (pagina > total) pagina = total;
        var inicio = (pagina - 1) * TAMANHO;
        var visiveis = clientes.slice(inicio, inicio + TAMANHO);

        tbody.innerHTML = "";
        contador.textContent = clientes.length;
        vazio.hidden = clientes.length !== 0;
        if (clientes.length) {
            vazio.querySelector("h3").textContent = "Nenhum cliente encontrado";
            vazio.querySelector("p").textContent = "Ajuste a busca ou cadastre um novo cliente.";
        }

        visiveis.forEach(function (c, i) {
            var tr = document.createElement("tr");
            tr.style.animationDelay = (i * 0.04) + "s";
            var acoes =
                '<button class="icon-btn" data-editar="' + c.id + '">✎ Editar</button>' +
                '<button class="icon-btn" data-notas="' + c.id + '">💬 Notas</button>' +
                (c.ativo
                    ? '<button class="icon-btn icon-btn--danger" data-arquivar="' + c.id + '">Arquivar</button>'
                    : '<button class="icon-btn" data-reativar="' + c.id + '">↺ Reativar</button>');
            tr.innerHTML =
                '<td class="num">' + c.id + '</td>' +
                '<td class="nome">' + esc(c.nome) + '</td>' +
                '<td>' + esc(c.documento) + '</td>' +
                '<td>' + esc(c.email || "") + '</td>' +
                '<td><span class="badge badge--' + c.status + '">' + c.status + '</span></td>' +
                '<td><span class="pill ' + (c.ativo ? "pill--ativo" : "pill--arquivado") + '">' + (c.ativo ? "Ativo" : "Arquivado") + '</span></td>' +
                '<td><div class="actions">' + acoes + '</div></td>';
            tbody.appendChild(tr);
        });

        renderPaginacao(total);
    }

    function renderPaginacao(total) {
        paginacao.innerHTML = "";
        function btn(rotulo, alvo, desab, ativo) {
            var b = document.createElement("button");
            b.type = "button"; b.textContent = rotulo; b.disabled = desab;
            if (ativo) b.classList.add("active");
            b.addEventListener("click", function () { pagina = alvo; renderizar(); });
            paginacao.appendChild(b);
        }
        btn("‹", pagina - 1, pagina <= 1, false);
        for (var i = 1; i <= total; i++) {
            if (total <= 7 || i === 1 || i === total || Math.abs(i - pagina) <= 1) {
                btn(String(i), i, false, i === pagina);
            } else if (i === pagina - 2 || i === pagina + 2) {
                var s = document.createElement("span"); s.textContent = "…"; paginacao.appendChild(s);
            }
        }
        btn("›", pagina + 1, pagina >= total, false);
    }

    /* ---------- modal cliente ---------- */
    function abrirNovo() {
        editandoId = null;
        modalTitulo.textContent = "Novo cliente";
        formCliente.reset();
        formErro.hidden = true;
        modal.hidden = false;
    }

    function abrirEditar(id) {
        var c = clientes.find(function (x) { return x.id === id; });
        if (!c) return;
        editandoId = id;
        modalTitulo.textContent = "Editar cliente #" + id;
        formCliente.elements.nome.value = c.nome;
        formCliente.elements.documento.value = c.documento;
        formCliente.elements.telefone.value = c.telefone || "";
        formCliente.elements.email.value = c.email || "";
        formCliente.elements.origem.value = c.origem || "";
        formCliente.elements.status.value = c.status;
        formErro.hidden = true;
        modal.hidden = false;
    }

    formCliente.addEventListener("submit", function (e) {
        e.preventDefault();
        var dados = {
            nome: formCliente.elements.nome.value,
            documento: formCliente.elements.documento.value,
            telefone: formCliente.elements.telefone.value || null,
            email: formCliente.elements.email.value || null,
            origem: formCliente.elements.origem.value || null,
            status: formCliente.elements.status.value
        };
        var url = editandoId == null ? API + "/clientes" : API + "/clientes/" + editandoId;
        var metodo = editandoId == null ? "POST" : "PUT";
        fetch(url, {
            method: metodo,
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(dados)
        })
            .then(function (r) {
                return r.json().then(function (corpo) { return { ok: r.ok, corpo: corpo }; });
            })
            .then(function (res) {
                if (!res.ok) {
                    formErro.textContent = res.corpo && res.corpo.mensagem ? res.corpo.mensagem : "Erro ao salvar";
                    formErro.hidden = false;
                    return;
                }
                modal.hidden = true;
                carregar();
            })
            .catch(function () { formErro.textContent = "Erro de conexão"; formErro.hidden = false; });
    });

    document.querySelector("[data-cancelar]").addEventListener("click", function () { modal.hidden = true; });

    /* ---------- notas ---------- */
    function abrirNotas(id) {
        clienteNotas = id;
        var c = clientes.find(function (x) { return x.id === id; });
        notasTitulo.textContent = "Notas de " + (c ? c.nome : "#" + id);
        modalNotas.hidden = false;
        carregarNotas();
    }

    function carregarNotas() {
        fetch(API + "/clientes/" + clienteNotas + "/notas")
            .then(function (r) { return r.json(); })
            .then(function (notas) {
                notasLista.innerHTML = "";
                if (notas.length === 0) {
                    var li = document.createElement("li");
                    li.className = "note-item"; li.textContent = "Nenhuma nota ainda.";
                    notasLista.appendChild(li);
                } else {
                    notas.forEach(function (n) {
                        var li = document.createElement("li");
                        li.className = "note-item";
                        li.innerHTML = '<div class="note-item__date">' + esc(n.criadoEm) + '</div><div>' + esc(n.texto) + '</div>';
                        notasLista.appendChild(li);
                    });
                }
            })
            .catch(function () { notasLista.innerHTML = '<li class="note-item">Erro ao carregar notas.</li>'; });
    }

    formNota.addEventListener("submit", function (e) {
        e.preventDefault();
        var texto = formNota.elements.texto.value.trim();
        if (!texto) return;
        fetch(API + "/clientes/" + clienteNotas + "/notas", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ texto: texto })
        })
            .then(function (r) { if (!r.ok) throw new Error(); return r.json(); })
            .then(function () { formNota.reset(); carregarNotas(); })
            .catch(function () {});
    });

    document.querySelector("[data-cancelar-notas]").addEventListener("click", function () { modalNotas.hidden = true; });

    /* ---------- ações ---------- */
    function acao(url, mensagem) {
        if (!window.confirm(mensagem)) return;
        fetch(url, { method: "POST" }).then(function (r) { if (r.ok) carregar(); });
    }

    document.querySelector("[data-novo]").addEventListener("click", abrirNovo);

    tbody.addEventListener("click", function (e) {
        var alvo = e.target.closest("button");
        if (!alvo) return;
        if (alvo.dataset.editar) abrirEditar(Number(alvo.dataset.editar));
        else if (alvo.dataset.notas) abrirNotas(Number(alvo.dataset.notas));
        else if (alvo.dataset.arquivar) acao(API + "/clientes/" + alvo.dataset.arquivar + "/arquivar", "Arquivar este cliente?");
        else if (alvo.dataset.reativar) acao(API + "/clientes/" + alvo.dataset.reativar + "/reativar", "Reativar este cliente?");
    });

    [modal, modalNotas].forEach(function (m) {
        m.addEventListener("click", function (e) { if (e.target === m) m.hidden = true; });
    });

    document.querySelectorAll("[data-export]").forEach(function (a) {
        a.addEventListener("click", function (e) {
            e.preventDefault();
            window.open(API + "/exportacoes/clientes?formato=" + a.dataset.export, "_blank");
        });
    });

    var timer;
    busca.addEventListener("input", function () {
        clearTimeout(timer);
        timer = setTimeout(function () { termo = busca.value.trim(); carregar(); }, 300);
    });
    filtroStatus.addEventListener("change", function () { status = filtroStatus.value; carregar(); });
    filtroAtivo.addEventListener("change", function () { ativo = filtroAtivo.value; carregar(); });

    carregar();
})();
