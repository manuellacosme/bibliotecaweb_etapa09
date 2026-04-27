const API_CLIENTES = "http://localhost:8080/clientes";
const API_LIVROS = "http://localhost:8080/livros";
const API_EMPRESTIMOS = "http://localhost:8080/emprestimos";
const API_RESERVAS = "http://localhost:8080/reservas";

let clientes = [];
let livros = [];

if (typeof localStorage !== "undefined") {
    clientes = JSON.parse(localStorage.getItem("clientes")) || [];
    livros = JSON.parse(localStorage.getItem("livros")) || [];
}

function formatarDataBR(data) {
    if (!data)
        return "";

    const partes = data.split("T")[0].split("-");

    const ano = partes[0];
    const mes = partes[1];
    const dia = partes[2];

    return `${dia}/${mes}/${ano}`;
}

// =========================
// CLIENTES
// =========================

let clienteEditando = null;

// FUNÇÕES DE FORMATAÇÃO
function formatarCPF(cpf) {
    cpf = cpf.replace(/\D/g, "");

    if (cpf.length !== 11)
        return cpf;

    return cpf.replace(/(\d{3})(\d{3})(\d{3})(\d{2})/, "$1.$2.$3-$4");
}

function formatarTelefone(tel) {
    if (!tel)
        return "";

    tel = tel.toString().replace(/\D/g, "").slice(0, 11);

    if (tel.length !== 11)
        return tel;

    return `(${tel.slice(0, 2)}) ${tel.slice(2, 3)} ${tel.slice(3, 7)}-${tel.slice(7)}`;
}

// CADASTRAR CLIENTE
function cadastrarCliente() {

    const cliente = {
        nome: document.getElementById("nomeCliente").value.trim(),
        cpf: document.getElementById("cpfCliente").value.trim(),
        email: document.getElementById("emailCliente").value.trim(),
        telefone: document.getElementById("telefoneCliente").value.trim()
    };

    if (!cliente.nome || !cliente.cpf) {
        alert("Nome e CPF são obrigatórios.");
        return;
    }

    fetch(API_CLIENTES)
            .then(r => r.json())
            .then(lista => {

                const cpfDigitado = cliente.cpf.replace(/\D/g, "");

                const cpfExistente = lista.some(c =>
                    c.cpf.replace(/\D/g, "") === cpfDigitado
                );

                if (cpfExistente) {
                    alert("CPF já cadastrado!");
                    return;
                }

                fetch(API_CLIENTES, {
                    method: "POST",
                    headers: {"Content-Type": "application/json"},
                    body: JSON.stringify(cliente)
                })
                        .then(r => r.text())
                        .then(msg => {
                            alert(msg);
                            limparCampos();
                            carregarClientes();
                            carregarSelects();
                        });

            });
}

// LISTAR CLIENTES
function carregarClientes() {

    const tabela = document.querySelector("#tabelaClientes tbody");
    if (!tabela)
        return;

    fetch(API_CLIENTES)
            .then(r => r.json())
            .then(lista => {

                tabela.innerHTML = "";

                lista.forEach(c => {

                    const tr = document.createElement("tr");

                    tr.innerHTML = `
                        <td>${c.nome}</td>
                        <td>${formatarCPF(c.cpf)}</td>
                        <td>${c.email || ""}</td>
                        <td>${formatarTelefone(c.telefone)}</td>
                        <td></td>
                    `;

                    const td = tr.querySelector("td:last-child");

                    const btnEditar = document.createElement("button");
                    btnEditar.textContent = "Editar";
                    btnEditar.onclick = () =>
                        abrirModal(c.id, c.nome, c.cpf, c.email || "", c.telefone || "");

                    const btnExcluir = document.createElement("button");
                    btnExcluir.textContent = "Excluir";
                    btnExcluir.onclick = () => excluirCliente(c.id);

                    td.appendChild(btnEditar);
                    td.appendChild(btnExcluir);

                    tabela.appendChild(tr);
                });

            });
}

// EXCLUIR CLIENTE
function excluirCliente(id) {

    fetch(`${API_CLIENTES}/${id}`, {
        method: "DELETE"
    })
            .then(r => r.text())
            .then(msg => {
                alert(msg);
                carregarClientes();
                carregarSelects();
            });
}

// MODAL EDITAR CLIENTE
function abrirModal(id, nome, cpf, email, telefone) {

    clienteEditando = id;

    document.getElementById("editNome").value = nome;
    document.getElementById("editCpf").value = cpf;
    document.getElementById("editEmail").value = email;
    document.getElementById("editTelefone").value = telefone;

    document.getElementById("modalEditar").style.display = "block";
}

function fecharModal() {
    document.getElementById("modalEditar").style.display = "none";
}


// SALVAR EDIÇÃO CLIENTE
function salvarEdicao() {

    const cliente = {
        id: clienteEditando,
        nome: document.getElementById("editNome").value.trim(),
        cpf: document.getElementById("editCpf").value.trim(),
        email: document.getElementById("editEmail").value.trim(),
        telefone: document.getElementById("editTelefone").value.trim()
    };

    fetch(`${API_CLIENTES}/${clienteEditando}`, {
        method: "PUT",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify(cliente)
    })
            .then(r => r.text())
            .then(msg => {
                alert(msg);
                fecharModal();
                carregarClientes();
                carregarSelects();
            });
}

// LIMPAR CAMPOS CLIENTE
function limparCampos() {
    document.getElementById("nomeCliente").value = "";
    document.getElementById("cpfCliente").value = "";
    document.getElementById("emailCliente").value = "";
    document.getElementById("telefoneCliente").value = "";
}

// =========================
// LIVROS
// =========================

let livroEditando = null;

// CADASTRAR LIVRO
function cadastrarLivro() {

    const livro = {
        titulo: document.getElementById("titulo").value.trim(),
        autor: document.getElementById("autor").value.trim(),
        ano: document.getElementById("ano").value.trim(),
        quantidade: Number(document.getElementById("quantidade").value)
    };

    if (!livro.titulo || !livro.autor) {
        alert("Título e autor são obrigatórios.");
        return;
    }

    fetch(API_LIVROS, {
        method: "POST",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify(livro)
    })
            .then(r => r.text())
            .then(msg => {
                alert(msg);
                limparCamposLivro();
                carregarLivros();
                carregarSelects();
            });
}

// LISTAR LIVROS
function carregarLivros() {

    const tabela = document.querySelector("#tabelaLivros tbody");
    if (!tabela)
        return;

    Promise.all([
        fetch(API_LIVROS).then(r => r.json()),
        fetch(API_EMPRESTIMOS).then(r => r.json()),
        fetch(API_RESERVAS).then(r => r.json())
    ])
            .then(([livros, emprestimos, reservas]) => {

                tabela.innerHTML = "";

                livros.forEach(l => {

                    const qtdEmprestada = emprestimos.filter(e =>
                        e.tituloLivro === l.titulo && e.status !== "DEVOLVIDO"
                    ).length;

                    const qtdReservada = reservas.filter(r =>
                        r.livroId === l.id && r.status !== "FINALIZADO"
                    ).length;

                    const tr = document.createElement("tr");

                    tr.innerHTML = `
                <td>${l.titulo}</td>
                <td>${l.autor}</td>
                <td>${l.ano}</td>
                <td>${l.quantidade}</td>
                <td>${qtdEmprestada}</td>
                <td>${qtdReservada}</td>
                <td></td>
            `;

                    const td = tr.querySelector("td:last-child");

                    const btnEditar = document.createElement("button");
                    btnEditar.textContent = "Editar";
                    btnEditar.onclick = () =>
                        abrirModalLivro(l.id, l.titulo, l.autor, l.ano, l.quantidade);

                    const btnExcluir = document.createElement("button");
                    btnExcluir.textContent = "Excluir";
                    btnExcluir.onclick = () => excluirLivro(l.id);

                    td.appendChild(btnEditar);
                    td.appendChild(btnExcluir);

                    tabela.appendChild(tr);
                });
            })
            .catch(err => {
                console.error("Erro ao carregar livros:", err);
            });
}
// EXCLUIR LIVRO
function excluirLivro(id) {

    fetch(`${API_LIVROS}/${id}`, {
        method: "DELETE"
    })
            .then(r => r.text())
            .then(msg => {
                alert(msg);
                carregarLivros();
                carregarSelects();
            });
}

// MODAL LIVRO
function abrirModalLivro(id, titulo, autor, ano, quantidade) {

    livroEditando = id;
    if (isNaN(livroEditando) || livroEditando <= 0) {
        alert("ID inválido para edição");
        return;
    }
    console.log("Livro selecionado para edição:", livroEditando);

    document.getElementById("editTitulo").value = titulo;
    document.getElementById("editAutor").value = autor;
    document.getElementById("editAno").value = ano;
    document.getElementById("editQuantidade").value = quantidade;

    document.getElementById("modalLivro").style.display = "block";
}

function fecharModalLivro() {
    document.getElementById("modalLivro").style.display = "none";
}

// SALVAR EDIÇÃO LIVRO
function salvarLivroEditado() {

    console.log("ID no salvar:", livroEditando);

    if (!livroEditando || livroEditando <= 0) {
        alert("Nenhum livro selecionado para edição.");
        return;
    }

    const livro = {
        id: livroEditando,
        titulo: document.getElementById("editTitulo").value.trim(),
        autor: document.getElementById("editAutor").value.trim(),
        ano: document.getElementById("editAno").value.trim(),
        quantidade: Number(document.getElementById("editQuantidade").value)
    };

    if (!livro.titulo || !livro.autor) {
        alert("Título e autor são obrigatórios.");
        return;
    }

    fetch(`${API_LIVROS}/${livroEditando}`, {
        method: "PUT",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify(livro)
    })
            .then(r => {
                if (!r.ok)
                    throw new Error("Erro ao atualizar livro");
                return r.text();
            })
            .then(msg => {
                alert(msg);
                fecharModalLivro();
                carregarLivros();
                carregarSelects();
            })
            .catch(err => {
                console.error("Erro no PUT /livros:", err);
                alert("Falha ao atualizar livro. Verifique o console.");
            });
}

// LIMPAR CAMPOS LIVRO
function limparCamposLivro() {
    document.getElementById("titulo").value = "";
    document.getElementById("autor").value = "";
    document.getElementById("ano").value = "";
    document.getElementById("quantidade").value = "";
}

// =========================
// AUTO LOAD
// =========================

document.addEventListener("DOMContentLoaded", () => {

    carregarClientes();
    carregarLivros();
    carregarSelects();
    carregarEmprestimos();
    carregarReservas();

    const hoje = new Date().toISOString().split("T")[0];
    const campoData = document.getElementById("dataEmprestimo");
    if (campoData) {
        campoData.value = hoje;
    }
});


// =========================
// EMPRESTIMOS
// =========================

// CARREGAR SELECTS
function carregarSelects() {

    fetch(API_CLIENTES)
            .then(r => r.json())
            .then(lista => {
                const select = document.getElementById("clienteId");
                if (!select)
                    return;

                select.innerHTML = "";

                lista.forEach(c => {
                    const option = document.createElement("option");
                    option.value = c.id;
                    option.textContent = c.nome;
                    select.appendChild(option);
                });
            });

    fetch(API_LIVROS)
            .then(r => r.json())
            .then(lista => {
                const select = document.getElementById("livroId");
                if (!select)
                    return;

                select.innerHTML = "";

                lista.forEach(l => {
                    const option = document.createElement("option");
                    option.value = l.id;
                    option.textContent = l.titulo;
                    select.appendChild(option);
                });
            });
}

// REGISTRAR EMPRESTIMOS
function emprestar() {

    const emprestimo = {
        clienteId: Number(document.getElementById("clienteId").value),
        livroId: Number(document.getElementById("livroId").value)
    };

    fetch(API_EMPRESTIMOS, {
        method: "POST",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify(emprestimo)
    })
            .then(r => r.text())
            .then(msg => {
                alert(msg);
                carregarEmprestimos();
            });
}


// LISTAR EMPRESTIMOS
function carregarEmprestimos() {

    const tabela = document.querySelector("#tabela");
    if (!tabela)
        return;

    fetch(API_EMPRESTIMOS)
            .then(r => r.json())
            .then(lista => {

                tabela.innerHTML = "";

                lista.sort((a, b) => b.id - a.id);

                lista.forEach(e => {

                    const tr = document.createElement("tr");

                    tr.innerHTML = `
                    <td>${e.id}</td>
                    <td>${e.nomeCliente}</td>
                    <td>${e.tituloLivro}</td>
                    <td>${e.dataEmprestimo || "-"}</td>
                    <td>${e.dataDevolucao || "-"}</td>
                    <td>${e.status}</td>
                    <td></td>
                `;

                    const td = tr.querySelector("td:last-child");

                    const btnDevolver = document.createElement("button");
                    btnDevolver.textContent = "Devolver";
                    btnDevolver.onclick = () => devolverLivro(e.id);

                    td.appendChild(btnDevolver);

                    tabela.appendChild(tr);
                });
            });
}


// DEVOLVER LIVRO
function devolverLivro(id) {

    fetch(`${API_EMPRESTIMOS}/devolver/${id}`, {
        method: "PUT"
    })
            .then(r => r.text())
            .then(msg => {
                alert(msg);
                carregarEmprestimos();
            });
}


// =========================
// RESERVAS
// =========================


// CARREGAR RESERVAS
function carregarReservas() {

    const tabela = document.getElementById("tabelaReservas");
    if (!tabela) return;

    fetch(API_RESERVAS)
        .then(r => r.json())
        .then(lista => {

            tabela.innerHTML = "";

            // Ordena do mais antigo para o mais novo
            lista.sort((a, b) => a.id - b.id);

            lista.forEach(rsv => {

                const tr = document.createElement("tr");

                tr.innerHTML = `
                    <td>${rsv.id}</td>
                    <td>${rsv.nomeCliente}</td>
                    <td>${rsv.tituloLivro}</td>
                    <td>${rsv.status}</td>
                    <td></td>
                `;

                const td = tr.querySelector("td:last-child");

                const btnExcluir = document.createElement("button");
                btnExcluir.textContent = "Excluir";
                btnExcluir.onclick = () => excluirReserva(rsv.id);

                td.appendChild(btnExcluir);

                tabela.appendChild(tr);
            });
        });
}

//RESERVAR
function reservar() {

    const clienteId = Number(document.getElementById("clienteId").value);
    const livroId = Number(document.getElementById("livroId").value);

    const reserva = {
        clienteId,
        livroId
    };

    console.log("ENVIANDO:", reserva);

    fetch(API_RESERVAS, {
        method: "POST",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify(reserva)
    })
            .then(r => r.text())
            .then(msg => {
                alert(msg);
                carregarReservas();
            });
}

// EXCLUIR RESERVAS
function excluirReserva(id) {

    fetch(`${API_RESERVAS}/${id}`, {
        method: "DELETE"
    })
            .then(r => {
                if (!r.ok) {
                    throw new Error("Erro ao excluir reserva");
                }
                return r.text();
            })
            .then(msg => {
                alert(msg);
                carregarReservas();
            })
            .catch(err => {
                console.error(err);
                alert("Erro ao excluir reserva!");
            });
}


// =========================
// BACKUP DO SISTEMA
// =========================

function backup() {

    Promise.all([
        fetch(API_CLIENTES).then(r => r.json()),
        fetch(API_LIVROS).then(r => r.json()),
        fetch(API_EMPRESTIMOS).then(r => r.json()),
        fetch(API_RESERVAS).then(r => r.json())
    ])
            .then(([clientes, livros, emprestimos, reservas]) => {

                const dados = {
                    data_backup: new Date().toISOString(),
                    clientes,
                    livros,
                    emprestimos,
                    reservas
                };

                const blob = new Blob([JSON.stringify(dados, null, 2)], {
                    type: "application/json"
                });

                const url = URL.createObjectURL(blob);

                const a = document.createElement("a");
                a.href = url;
                a.download = `backup_biblioteca_${new Date().toISOString().slice(0, 10)}.json`;
                a.click();

                URL.revokeObjectURL(url);

                alert("Backup gerado com sucesso!");
            })
            .catch(() => {
                alert("Erro ao gerar backup.");
            });
}    