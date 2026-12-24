const TOKEN_KEY = "meuFinanceiroToken";
const elements = {
  authScreen: document.querySelector("#tela-autenticacao"),
  appScreen: document.querySelector("#tela-app"),
  nav: document.querySelector("#nav-app"),
  account: document.querySelector("#conta"),
  username: document.querySelector("#nome-usuario"),
  authForm: document.querySelector("#form-auth"),
  authNotice: document.querySelector("#auth-aviso"),
  authNameField: document.querySelector("#campo-nome"),
  authName: document.querySelector("#auth-nome"),
  authEmail: document.querySelector("#auth-email"),
  authPassword: document.querySelector("#auth-senha"),
  authSubmit: document.querySelector("#auth-submit"),
  loginTab: document.querySelector("#tab-login"),
  registerTab: document.querySelector("#tab-cadastro"),
  transactionForm: document.querySelector("#form-transacao"),
  expenseFields: document.querySelector("#campos-despesa"),
  transactionList: document.querySelector("#lista-transacoes"),
  emptyList: document.querySelector("#lista-vazia"),
  notice: document.querySelector("#aviso"),
  budgetMonth: document.querySelector("#mes-orcamento"),
  budgetForm: document.querySelector("#form-orcamento"),
  budgetList: document.querySelector("#lista-orcamentos"),
  emptyBudgets: document.querySelector("#orcamentos-vazios"),
  budgetNotice: document.querySelector("#aviso-orcamento"),
};

let transactions = [];
let budgets = [];
let currentFilter = "todas";
let authMode = "login";

function getToken() {
  return sessionStorage.getItem(TOKEN_KEY);
}

function showMessage(element, message, isError = false) {
  element.textContent = message;
  element.classList.toggle("erro", isError);
}

async function api(path, options = {}) {
  const headers = new Headers(options.headers || {});
  if (options.body && !headers.has("Content-Type")) {
    headers.set("Content-Type", "application/json");
  }
  if (getToken()) headers.set("Authorization", `Bearer ${getToken()}`);

  let response;
  try {
    response = await fetch(path, { ...options, headers });
  } catch {
    throw new Error("Não foi possível conectar ao backend. Verifique se a API está iniciada.");
  }

  if (response.status === 401 && getToken()) {
    signOut();
    throw new Error("Sua sessão expirou. Entre novamente.");
  }
  if (!response.ok) {
    const body = await response.text();
    throw new Error(body || `A API respondeu com erro (${response.status}).`);
  }
  if (response.status === 204) return null;

  const text = await response.text();
  if (!text) return null;
  try {
    return JSON.parse(text);
  } catch {
    return text;
  }
}

function setAuthMode(mode) {
  authMode = mode;
  const registering = mode === "cadastro";
  elements.authNameField.hidden = !registering;
  elements.authName.required = registering;
  elements.authPassword.autocomplete = registering ? "new-password" : "current-password";
  elements.authSubmit.textContent = registering ? "Criar conta" : "Entrar";
  elements.loginTab.classList.toggle("active", !registering);
  elements.registerTab.classList.toggle("active", registering);
  elements.loginTab.setAttribute("aria-pressed", String(!registering));
  elements.registerTab.setAttribute("aria-pressed", String(registering));
  showMessage(elements.authNotice, "");
}

function showDashboard() {
  elements.authScreen.hidden = true;
  elements.appScreen.hidden = false;
  elements.nav.hidden = false;
  elements.account.hidden = false;
}

function signOut() {
  sessionStorage.removeItem(TOKEN_KEY);
  transactions = [];
  elements.appScreen.hidden = true;
  elements.nav.hidden = true;
  elements.account.hidden = true;
  elements.authScreen.hidden = false;
  elements.authPassword.value = "";
  showMessage(elements.notice, "");
}

function todayLocal() {
  const now = new Date();
  const month = String(now.getMonth() + 1).padStart(2, "0");
  const day = String(now.getDate()).padStart(2, "0");
  return `${now.getFullYear()}-${month}-${day}`;
}

function formatCurrency(value) {
  return new Intl.NumberFormat("pt-BR", {
    style: "currency",
    currency: "BRL",
  }).format(Number(value) || 0);
}

function formatDate(value) {
  if (!value) return "";
  const [year, month, day] = value.split("-").map(Number);
  return new Intl.DateTimeFormat("pt-BR").format(new Date(year, month - 1, day));
}

function categoryLabel(category) {
  return {
    ALIMENTACAO: "Alimentação",
    TRANSPORTE: "Transporte",
    SAUDE: "Saúde",
    EDUCACAO: "Educação",
    LAZER: "Lazer",
    MORADIA: "Moradia",
  }[category] || category;
}

function statusLabel(status) {
  return {
    PENDENTE: "Pendente",
    PAGO: "Pago",
    ATRASADO: "Atrasado",
  }[status] || "Sem status";
}

function renderSummary(summary) {
  document.querySelector("#valor-saldo").textContent = formatCurrency(summary.saldoAtual);
  document.querySelector("#valor-receitas").textContent = formatCurrency(summary.receitasMes);
  document.querySelector("#valor-despesas").textContent = formatCurrency(summary.despesasMes);
  document.querySelector("#barra-saldo").style.width = `${summary.percentualDespesasReceitas}%`;
}

function renderTopSpendingCategory(expenses, month) {
  const totals = new Map();
  for (const expense of expenses) {
    if (expense.data?.slice(0, 7) !== month || !expense.categoriaEnum) continue;
    totals.set(
      expense.categoriaEnum,
      (totals.get(expense.categoriaEnum) || 0) + Number(expense.valor),
    );
  }

  const [category, total] = [...totals.entries()]
    .sort(([, firstTotal], [, secondTotal]) => secondTotal - firstTotal)[0] || [];
  document.querySelector("#categoria-maior-gasto").textContent =
    category ? categoryLabel(category) : "Sem gastos";
  document.querySelector("#valor-maior-gasto").textContent =
    category ? `${formatCurrency(total)} neste mês` : "Nenhuma despesa categorizada neste mês";
}

function renderTransactions() {
  elements.transactionList.replaceChildren();
  const visible = transactions
    .filter((item) => currentFilter === "todas" || item.type === currentFilter)
    .sort((a, b) => b.date.localeCompare(a.date));

  elements.emptyList.hidden = visible.length > 0;
  for (const transaction of visible) {
    const item = document.createElement("li");
    const info = document.createElement("div");
    info.className = "transacao-info";
    const title = document.createElement("span");
    title.textContent = transaction.description;
    const tag = document.createElement("span");
    tag.className = "tipo-tag";
    tag.textContent = transaction.type === "receita"
      ? "Receita"
      : `${categoryLabel(transaction.category)} · ${statusLabel(transaction.status)}`;
    const metadata = document.createElement("small");
    metadata.textContent = formatDate(transaction.date);
    info.append(title, tag, metadata);

    const amount = document.createElement("b");
    amount.className = transaction.type;
    amount.textContent = `${transaction.type === "despesa" ? "−" : "+"} ${formatCurrency(transaction.value)}`;

    const remove = document.createElement("button");
    remove.type = "button";
    remove.className = "excluir";
    remove.textContent = "Excluir";
    remove.setAttribute("aria-label", `Excluir ${transaction.description}`);
    remove.addEventListener("click", () => removeTransaction(transaction));

    item.append(info, amount, remove);
    elements.transactionList.append(item);
  }
}

function renderBudgets() {
  elements.budgetList.replaceChildren();
  elements.emptyBudgets.hidden = budgets.length > 0;

  for (const budget of budgets) {
    const item = document.createElement("li");
    item.className = "orcamento-item";

    const heading = document.createElement("div");
    heading.className = "orcamento-topo";
    const category = document.createElement("strong");
    category.textContent = categoryLabel(budget.categoriaEnum);
    const limit = document.createElement("span");
    limit.textContent = `Limite: ${formatCurrency(budget.valorLimite)}`;
    heading.append(category, limit);

    const progress = document.createElement("progress");
    progress.max = 100;
    progress.value = Math.min(100, Math.max(0, Number(budget.percentualUtilizado)));
    progress.setAttribute(
      "aria-label",
      `${categoryLabel(budget.categoriaEnum)}: ${formatCurrency(budget.valorGasto)} gastos`,
    );

    const totals = document.createElement("small");
    totals.textContent = `${formatCurrency(budget.valorGasto)} gastos · ${
      Number(budget.valorDisponivel) >= 0 ? "Restam" : "Excedido em"
    } ${formatCurrency(Math.abs(Number(budget.valorDisponivel)))}`;

    const remove = document.createElement("button");
    remove.type = "button";
    remove.className = "excluir";
    remove.textContent = "Excluir";
    remove.setAttribute(
      "aria-label",
      `Excluir orçamento de ${categoryLabel(budget.categoriaEnum)} para ${budget.mes}`,
    );
    remove.addEventListener("click", () => removeBudget(budget));

    item.append(heading, progress, totals, remove);
    elements.budgetList.append(item);
  }
}

async function loadBudgets(month = elements.budgetMonth.value) {
  budgets = await api(`/orcamentos?mes=${encodeURIComponent(month)}`);
  renderBudgets();
}

async function removeBudget(budget) {
  if (!window.confirm(`Excluir o orçamento de ${categoryLabel(budget.categoriaEnum)} para ${budget.mes}?`)) {
    return;
  }

  showMessage(elements.budgetNotice, "Excluindo orçamento...");
  try {
    await api(`/orcamentos/${budget.id}`, { method: "DELETE" });
    await loadBudgets();
    showMessage(elements.budgetNotice, "Orçamento excluído.");
  } catch (error) {
    showMessage(elements.budgetNotice, error.message, true);
  }
}

async function loadDashboard() {
  showMessage(elements.notice, "Carregando seus dados...");
  const user = await api("/usuarios/me");
  elements.username.textContent = user.nome;
  const month = todayLocal().slice(0, 7);
  if (!elements.budgetMonth.value) elements.budgetMonth.value = month;

  const [revenues, expenses, summary, loadedBudgets] = await Promise.all([
    api(`/receita/usuarios/${user.id}`),
    api(`/despesas/usuarios/${user.id}/`),
    api(`/dashboard/usuarios/${user.id}/resumo?mes=${month}`),
    api(`/orcamentos?mes=${encodeURIComponent(elements.budgetMonth.value)}`),
  ]);
  budgets = loadedBudgets;
  transactions = [
    ...revenues.map((entry) => ({
      id: entry.id,
      type: "receita",
      description: entry.descricao,
      value: entry.valor,
      date: entry.data,
    })),
    ...expenses.map((entry) => ({
      id: entry.id,
      type: "despesa",
      description: entry.descricao,
      value: entry.valor,
      date: entry.data,
      category: entry.categoriaEnum,
      status: entry.statusPagamentoEnum,
    })),
  ];

  renderSummary(summary);
  renderTopSpendingCategory(expenses, month);
  renderTransactions();
  renderBudgets();
  showDashboard();
  showMessage(elements.notice, "");
}

async function removeTransaction(transaction) {
  if (!window.confirm(`Excluir "${transaction.description}"?`)) return;
  try {
    if (transaction.type === "receita") {
      await api(`/receita/${transaction.id}`, { method: "DELETE" });
    } else {
      await api("/despesas/remover", {
        method: "DELETE",
        body: JSON.stringify({ id: transaction.id }),
      });
    }
    await loadDashboard();
    showMessage(elements.notice, "Transação excluída.");
  } catch (error) {
    showMessage(elements.notice, error.message, true);
  }
}

elements.loginTab.addEventListener("click", () => setAuthMode("login"));
elements.registerTab.addEventListener("click", () => setAuthMode("cadastro"));
document.querySelector("#sair").addEventListener("click", signOut);

elements.authForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  elements.authSubmit.disabled = true;
  showMessage(elements.authNotice, authMode === "cadastro" ? "Criando sua conta..." : "Entrando...");
  try {
    const credentials = {
      email: elements.authEmail.value.trim(),
      senha: elements.authPassword.value,
    };
    if (authMode === "cadastro") {
      await api("/usuarios/cadastrar", {
        method: "POST",
        body: JSON.stringify({ ...credentials, nome: elements.authName.value.trim() }),
      });
    }
    const result = await api("/usuarios/login", {
      method: "POST",
      body: JSON.stringify(credentials),
    });
    sessionStorage.setItem(TOKEN_KEY, result.token);
    await loadDashboard();
  } catch (error) {
    showMessage(elements.authNotice, error.message, true);
  } finally {
    elements.authSubmit.disabled = false;
  }
});

elements.budgetMonth.value = todayLocal().slice(0, 7);
elements.budgetMonth.addEventListener("change", async () => {
  try {
    await loadBudgets();
    showMessage(elements.budgetNotice, "");
  } catch (error) {
    showMessage(elements.budgetNotice, error.message, true);
  }
});

elements.budgetForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  const form = new FormData(elements.budgetForm);
  const submit = elements.budgetForm.querySelector('button[type="submit"]');
  submit.disabled = true;
  showMessage(elements.budgetNotice, "Salvando orçamento...");

  try {
    await api("/orcamentos", {
      method: "POST",
      body: JSON.stringify({
        categoriaEnum: form.get("categoriaEnum"),
        valorLimite: Number(form.get("valorLimite")),
        mes: elements.budgetMonth.value,
      }),
    });
    elements.budgetForm.reset();
    await loadBudgets();
    showMessage(elements.budgetNotice, "Orçamento criado.");
  } catch (error) {
    showMessage(elements.budgetNotice, error.message, true);
  } finally {
    submit.disabled = false;
  }
});

document.querySelectorAll("[data-filtro]").forEach((button) => {
  button.addEventListener("click", () => {
    currentFilter = button.dataset.filtro;
    document.querySelectorAll("[data-filtro]").forEach((filterButton) => {
      filterButton.setAttribute("aria-pressed", String(filterButton === button));
    });
    renderTransactions();
  });
});

document.querySelectorAll('input[name="tipo"]').forEach((input) => {
  input.addEventListener("change", () => {
    const isExpense = input.value === "despesa" && input.checked;
    elements.expenseFields.hidden = !isExpense;
    elements.expenseFields.querySelectorAll("input, select").forEach((field) => {
      field.disabled = !isExpense;
      field.required = isExpense;
    });
  });
});

elements.transactionForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  const form = new FormData(elements.transactionForm);
  const type = form.get("tipo");
  const common = {
    descricao: String(form.get("descricao")).trim(),
    valor: Number(form.get("valor")),
    data: form.get("data"),
  };
  const submit = elements.transactionForm.querySelector('button[type="submit"]');
  submit.disabled = true;
  showMessage(elements.notice, "Salvando transação...");

  try {
    if (type === "receita") {
      await api("/receita/salvar", {
        method: "POST",
        body: JSON.stringify(common),
      });
    } else {
      await api("/despesas/salvar", {
        method: "POST",
        body: JSON.stringify({
          ...common,
          categoriaEnum: form.get("categoriaEnum"),
          formaPagamentoEnum: form.get("formaPagamentoEnum"),
          statusPagamentoEnum: form.get("statusPagamentoEnum"),
        }),
      });
    }
    elements.transactionForm.reset();
    document.querySelector('input[name="tipo"][value="despesa"]').dispatchEvent(new Event("change"));
    elements.transactionForm.elements.data.value = todayLocal();
    await loadDashboard();
    showMessage(elements.notice, "Transação adicionada.");
  } catch (error) {
    showMessage(elements.notice, error.message, true);
  } finally {
    submit.disabled = false;
  }
});

document.querySelector('input[name="tipo"][value="despesa"]').dispatchEvent(new Event("change"));
elements.transactionForm.elements.data.value = todayLocal();

if (getToken()) {
  loadDashboard().catch((error) => showMessage(elements.authNotice, error.message, true));
}
