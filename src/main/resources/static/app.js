const state = {
    categories: [],
    items: [],
    filter: 'all',
    editingId: null
};

const categoryForm = document.getElementById('categoryForm');
const itemForm = document.getElementById('itemForm');
const categorySelect = document.getElementById('categorySelect');
const categoriesList = document.getElementById('categoriesList');
const itemsList = document.getElementById('itemsList');
const message = document.getElementById('message');
const refreshBtn = document.getElementById('refreshBtn');
const cancelEditBtn = document.getElementById('cancelEditBtn');
const itemFormTitle = document.getElementById('itemFormTitle');

const apiBase = 'http://localhost:8080';

const api = {
    categories: `${apiBase}/api/categories`,
    items: `${apiBase}/api/roadmap-items`,
    incomplete: `${apiBase}/api/roadmap-items/incomplete`
};

function showMessage(text, isError = false) {
    message.textContent = text;
    message.classList.toggle('error', isError);
    message.classList.add('show');
    window.clearTimeout(showMessage.timer);
    showMessage.timer = window.setTimeout(() => message.classList.remove('show'), 3000);
}

async function request(url, options = {}) {
    const response = await fetch(url, {
        headers: {
            'Content-Type': 'application/json',
            ...(options.headers || {})
        },
        ...options
    });

    if (!response.ok) {
        const error = await response.json().catch(() => null);
        const details = error?.message || error?.error || 'Request failed';
        throw new Error(details);
    }

    if (response.status === 204) {
        return null;
    }

    return response.json();
}

function setEditingMode(item) {
    state.editingId = item.id;
    itemFormTitle.textContent = `Edytuj element #${item.id}`;
    cancelEditBtn.classList.remove('hidden');
    itemForm.elements.id.value = item.id;
    itemForm.elements.title.value = item.title;
    itemForm.elements.description.value = item.description;
    itemForm.elements.resourceUrl.value = item.resourceUrl || '';
    itemForm.elements.dueDate.value = item.dueDate || '';
    itemForm.elements.status.value = item.status;
    itemForm.elements.priority.value = String(item.priority ?? 3);
    itemForm.elements.categoryId.value = String(item.category.id);
    window.scrollTo({ top: 0, behavior: 'smooth' });
}

function clearEditingMode() {
    state.editingId = null;
    itemForm.reset();
    itemForm.elements.priority.value = '3';
    itemForm.elements.status.value = 'IDEA';
    itemForm.elements.categoryId.value = state.categories[0]?.id ? String(state.categories[0].id) : '';
    itemForm.elements.id.value = '';
    itemFormTitle.textContent = 'Dodaj element roadmapy';
    cancelEditBtn.classList.add('hidden');
}

function renderCategories() {
    categoriesList.innerHTML = state.categories.length
        ? state.categories.map(category => `
            <div class="list-item">
                <h3>${escapeHtml(category.name)}</h3>
                <p class="meta">${escapeHtml(category.description)}</p>
                <div class="tags">
                    <span class="tag">ID ${category.id}</span>
                </div>
            </div>
        `).join('')
        : '<p class="meta">Brak kategorii.</p>';

    categorySelect.innerHTML = state.categories.length
        ? state.categories.map(category => `<option value="${category.id}">${escapeHtml(category.name)}</option>`).join('')
        : '<option value="">Brak kategorii</option>';

    if (!itemForm.elements.categoryId.value && state.categories[0]) {
        itemForm.elements.categoryId.value = String(state.categories[0].id);
    }
}

function statusLabel(status) {
    const labels = {
        IDEA: 'Idea',
        PLANNED: 'Zaplanowane',
        IN_PROGRESS: 'W trakcie',
        DONE: 'Ukończone'
    };
    return labels[status] || status;
}

function renderItems() {
    const items = state.items;
    itemsList.innerHTML = items.length
        ? items.map(item => `
            <article class="item-card">
                <h3>${escapeHtml(item.title)}</h3>
                <p>${escapeHtml(item.description)}</p>
                <div class="tags">
                    <span class="tag">${escapeHtml(item.category.name)}</span>
                    <span class="tag ${item.status === 'DONE' ? 'done' : ''}">${statusLabel(item.status)}</span>
                    <span class="tag">${item.priority}/5</span>
                    ${item.dueDate ? `<span class="tag ${isOverdue(item.dueDate, item.status) ? 'warn' : ''}">${item.dueDate}</span>` : ''}
                </div>
                <p class="meta">
                    ${item.resourceUrl ? `<a href="${escapeAttr(item.resourceUrl)}" target="_blank" rel="noreferrer">Link do materiału</a>` : 'Brak linku'}
                </p>
                <div class="item-actions">
                    <button type="button" data-edit="${item.id}">Edytuj</button>
                    <button type="button" class="secondary" data-move="${item.id}">Przenieś</button>
                    <button type="button" class="danger" data-delete="${item.id}">Usuń</button>
                </div>
                <div class="move-box hidden" id="move-box-${item.id}">
                    <div class="two-cols" style="margin-top: 12px;">
                        <select id="move-select-${item.id}">
                            ${state.categories.map(category => `<option value="${category.id}">${escapeHtml(category.name)}</option>`).join('')}
                        </select>
                        <button type="button" data-confirm-move="${item.id}">Potwierdź przeniesienie</button>
                    </div>
                </div>
            </article>
        `).join('')
        : '<p class="meta">Brak elementów do wyświetlenia.</p>';
}

function isOverdue(dueDate, status) {
    return status !== 'DONE' && new Date(dueDate) < new Date(new Date().toISOString().slice(0, 10));
}

function escapeHtml(text) {
    return String(text ?? '')
        .replaceAll('&', '&amp;')
        .replaceAll('<', '&lt;')
        .replaceAll('>', '&gt;')
        .replaceAll('"', '&quot;')
        .replaceAll("'", '&#39;');
}

function escapeAttr(text) {
    return escapeHtml(text).replaceAll('`', '&#96;');
}

async function loadCategories() {
    state.categories = await request(api.categories);
    renderCategories();
}

async function loadItems() {
    const url = state.filter === 'incomplete' ? api.incomplete : api.items;
    state.items = await request(url);
    renderItems();
}

async function refreshAll() {
    await loadCategories();
    await loadItems();
}

categoryForm.addEventListener('submit', async event => {
    event.preventDefault();
    const payload = Object.fromEntries(new FormData(categoryForm).entries());

    try {
        await request(api.categories, {
            method: 'POST',
            body: JSON.stringify(payload)
        });
        categoryForm.reset();
        showMessage('Kategoria zapisana');
        await refreshAll();
    } catch (error) {
        showMessage(error.message, true);
    }
});

itemForm.addEventListener('submit', async event => {
    event.preventDefault();
    const formData = new FormData(itemForm);
    const payload = {
        title: formData.get('title'),
        description: formData.get('description'),
        resourceUrl: formData.get('resourceUrl') || null,
        dueDate: formData.get('dueDate') || null,
        status: formData.get('status'),
        priority: Number(formData.get('priority')),
        categoryId: Number(formData.get('categoryId'))
    };

    try {
        if (state.editingId) {
            await request(`${api.items}/${state.editingId}`, {
                method: 'PUT',
                body: JSON.stringify(payload)
            });
            showMessage('Element zaktualizowany');
        } else {
            await request(api.items, {
                method: 'POST',
                body: JSON.stringify(payload)
            });
            showMessage('Element dodany');
        }
        clearEditingMode();
        await loadItems();
    } catch (error) {
        showMessage(error.message, true);
    }
});

cancelEditBtn.addEventListener('click', clearEditingMode);

refreshBtn.addEventListener('click', async () => {
    try {
        await refreshAll();
        showMessage('Dane odświeżone');
    } catch (error) {
        showMessage(error.message, true);
    }
});

document.querySelectorAll('.filter').forEach(button => {
    button.addEventListener('click', async () => {
        document.querySelectorAll('.filter').forEach(item => item.classList.remove('active'));
        button.classList.add('active');
        state.filter = button.dataset.filter;
        try {
            await loadItems();
        } catch (error) {
            showMessage(error.message, true);
        }
    });
});

itemsList.addEventListener('click', async event => {
    const editId = event.target.dataset.edit;
    const deleteId = event.target.dataset.delete;
    const moveId = event.target.dataset.move;
    const confirmMoveId = event.target.dataset.confirmMove;

    try {
        if (editId) {
            const item = state.items.find(current => String(current.id) === String(editId));
            if (item) {
                setEditingMode(item);
            }
            return;
        }

        if (deleteId) {
            await request(`${api.items}/${deleteId}`, { method: 'DELETE' });
            showMessage('Element usunięty');
            await loadItems();
            return;
        }

        if (moveId) {
            document.getElementById(`move-box-${moveId}`).classList.toggle('hidden');
            return;
        }

        if (confirmMoveId) {
            const categoryId = Number(document.getElementById(`move-select-${confirmMoveId}`).value);
            await request(`${api.items}/${confirmMoveId}/move`, {
                method: 'PATCH',
                body: JSON.stringify({ categoryId })
            });
            showMessage('Element przeniesiony');
            await refreshAll();
        }
    } catch (error) {
        showMessage(error.message, true);
    }
});

refreshAll()
    .then(() => showMessage('Panel gotowy'))
    .catch(error => showMessage(error.message, true));
