const API = "/api/movies";
const state = { movies: [], view: "dashboard" };

const elements = {
    modal: document.querySelector("#movieModal"),
    detailsModal: document.querySelector("#detailsModal"),
    form: document.querySelector("#movieForm"),
    formErrors: document.querySelector("#formErrors"),
    toast: document.querySelector("#toast")
};

document.addEventListener("DOMContentLoaded", () => {
    bindNavigation();
    bindModals();
    bindFilters();
    loadMovies();
});

function bindNavigation() {
    document.querySelectorAll("[data-view]").forEach(button => button.addEventListener("click", () => showView(button.dataset.view)));
    document.querySelectorAll("[data-view-link]").forEach(button => button.addEventListener("click", () => showView(button.dataset.viewLink)));
    document.querySelectorAll("[data-action='add']").forEach(button => button.addEventListener("click", () => openMovieForm()));
    document.querySelector("#menuToggle").addEventListener("click", () => document.querySelector(".sidebar").classList.toggle("open"));
}

function bindModals() {
    document.querySelectorAll(".modal-close").forEach(button => button.addEventListener("click", closeMovieForm));
    document.querySelector(".details-close").addEventListener("click", () => elements.detailsModal.hidden = true);
    elements.modal.addEventListener("click", event => { if (event.target === elements.modal) closeMovieForm(); });
    elements.detailsModal.addEventListener("click", event => { if (event.target === elements.detailsModal) elements.detailsModal.hidden = true; });
    document.addEventListener("keydown", event => {
        if (event.key === "Escape") {
            closeMovieForm();
            elements.detailsModal.hidden = true;
        }
    });
    elements.form.addEventListener("submit", saveMovie);
}

function bindFilters() {
    document.querySelector("#searchInput").addEventListener("input", renderCollection);
    document.querySelector("#genreFilter").addEventListener("change", renderCollection);
    document.querySelector("#statusFilter").addEventListener("change", renderCollection);
    document.querySelector("#sortFilter").addEventListener("change", renderCollection);
}

async function loadMovies() {
    try {
        const [movies, stats] = await Promise.all([apiGet(API), apiGet(`${API}/stats`)]);
        state.movies = movies;
        renderStats(stats);
        renderGenres();
        renderDashboard();
        renderCollection();
        renderStatusViews();
    } catch (error) {
        showToast(error.message, true);
    }
}

function showView(view) {
    state.view = view;
    document.querySelectorAll(".view").forEach(section => section.classList.remove("active"));
    document.querySelector(`#${view}View`).classList.add("active");
    document.querySelectorAll(".nav-item").forEach(item => item.classList.toggle("active", item.dataset.view === view));
    const titles = { dashboard: "Dashboard", collection: "My Collection", watched: "Watched Movies", watchlist: "Watchlist" };
    document.querySelector("#pageTitle").textContent = titles[view];
    document.querySelector(".sidebar").classList.remove("open");
}

function renderStats(stats) {
    document.querySelector("#statsGrid").innerHTML = [
        ["Total movies", stats.totalMovies, "accent"],
        ["Watched", stats.watchedMovies, ""],
        ["Watchlist", stats.unwatchedMovies, ""],
        ["Average rating", `${stats.averageRating.toFixed(1)} / 10`, ""]
    ].map(([label, value, extra]) => `<article class="stat-card ${extra}"><span>${label}</span><strong>${value}</strong></article>`).join("");
}

function renderGenres() {
    const select = document.querySelector("#genreFilter");
    const current = select.value;
    const genres = [...new Set(state.movies.map(movie => movie.genre))].sort();
    select.innerHTML = '<option value="">All genres</option>' + genres.map(genre => `<option value="${escapeHtml(genre)}">${escapeHtml(genre)}</option>`).join("");
    select.value = genres.includes(current) ? current : "";
}

function renderDashboard() {
    const recent = [...state.movies].sort((a, b) => b.id - a.id).slice(0, 3);
    document.querySelector("#recentMovies").innerHTML = recent.map(movieCard).join("");
    document.querySelector("#dashboardCollection").innerHTML = [...state.movies]
        .sort((a, b) => b.personalRating - a.personalRating).slice(0, 6).map(movieCard).join("");
    bindCardActions();
}

function renderCollection() {
    const search = document.querySelector("#searchInput").value.trim().toLowerCase();
    const genre = document.querySelector("#genreFilter").value;
    const status = document.querySelector("#statusFilter").value;
    const sort = document.querySelector("#sortFilter").value;
    let movies = state.movies.filter(movie =>
        (!search || movie.title.toLowerCase().includes(search)) &&
        (!genre || movie.genre === genre) &&
        (!status || movie.status === status)
    );
    movies = [...movies].sort((a, b) => {
        if (sort === "title") return a.title.localeCompare(b.title);
        if (sort === "year") return b.releaseYear - a.releaseYear;
        if (sort === "rating") return b.personalRating - a.personalRating;
        return b.id - a.id;
    });
    document.querySelector("#collectionGrid").innerHTML = movies.map(movieCard).join("");
    document.querySelector("#emptyState").hidden = movies.length > 0;
    bindCardActions();
}

function renderStatusViews() {
    const watched = state.movies.filter(movie => movie.status === "WATCHED");
    const watchlist = state.movies.filter(movie => movie.status === "UNWATCHED");
    document.querySelector("#watchedGrid").innerHTML = watched.length ? watched.map(movieCard).join("") : emptyMarkup("No watched movies yet");
    document.querySelector("#watchlistGrid").innerHTML = watchlist.length ? watchlist.map(movieCard).join("") : emptyMarkup("Your watchlist is empty");
    bindCardActions();
}

function emptyMarkup(message) {
    return `<div class="empty-state" style="grid-column:1/-1"><span>🎬</span><h2>${message}</h2></div>`;
}

function movieCard(movie) {
    const colors = [
        ["#34265f", "#17213d"], ["#4a243d", "#251b36"], ["#1e4860", "#26213d"],
        ["#5c3a25", "#251f31"], ["#244d42", "#1d2535"]
    ][movie.id % 5];
    return `
        <article class="movie-card">
            <div class="poster" style="--card-a:${colors[0]};--card-b:${colors[1]}">
                <span class="rating-badge">★ ${movie.personalRating}/10</span>
                <span class="status-badge ${movie.status.toLowerCase()}">${movie.status === "WATCHED" ? "Watched" : "Watchlist"}</span>
            </div>
            <div class="card-body">
                <h3 title="${escapeHtml(movie.title)}">${escapeHtml(movie.title)}</h3>
                <p class="card-meta">${escapeHtml(movie.genre)} · ${movie.releaseYear}</p>
                <div class="card-actions">
                    <button data-details="${movie.id}">Details</button>
                    <button data-edit="${movie.id}">Edit</button>
                    <button class="delete-button" data-delete="${movie.id}">Delete</button>
                </div>
            </div>
        </article>`;
}

function bindCardActions() {
    document.querySelectorAll("[data-details]").forEach(button => button.onclick = () => showDetails(Number(button.dataset.details)));
    document.querySelectorAll("[data-edit]").forEach(button => button.onclick = () => openMovieForm(Number(button.dataset.edit)));
    document.querySelectorAll("[data-delete]").forEach(button => button.onclick = () => deleteMovie(Number(button.dataset.delete)));
}

async function openMovieForm(id = null) {
    elements.form.reset();
    elements.formErrors.textContent = "";
    document.querySelector("#movieId").value = id || "";
    document.querySelector("#modalTitle").textContent = id ? "Edit movie" : "Add movie";
    if (id) {
        const movie = state.movies.find(item => item.id === id);
        if (!movie) return;
        for (const field of ["title", "description", "genre", "releaseYear", "director", "durationMinutes", "personalRating", "status"]) {
            document.querySelector(`#${field}`).value = movie[field];
        }
    }
    elements.modal.hidden = false;
    document.querySelector("#title").focus();
}

function closeMovieForm() {
    elements.modal.hidden = true;
    elements.formErrors.textContent = "";
}

async function saveMovie(event) {
    event.preventDefault();
    const id = document.querySelector("#movieId").value;
    const movie = {
        title: document.querySelector("#title").value,
        description: document.querySelector("#description").value,
        genre: document.querySelector("#genre").value,
        releaseYear: Number(document.querySelector("#releaseYear").value),
        director: document.querySelector("#director").value,
        durationMinutes: Number(document.querySelector("#durationMinutes").value),
        personalRating: Number(document.querySelector("#personalRating").value),
        status: document.querySelector("#status").value
    };
    try {
        await apiRequest(id ? `${API}/${id}` : API, id ? "PUT" : "POST", movie);
        closeMovieForm();
        showToast(id ? "Movie updated" : "Movie added");
        await loadMovies();
    } catch (error) {
        elements.formErrors.textContent = error.message;
    }
}

async function deleteMovie(id) {
    const movie = state.movies.find(item => item.id === id);
    if (!movie || !confirm(`Delete "${movie.title}" from your collection?`)) return;
    try {
        await apiRequest(`${API}/${id}`, "DELETE");
        showToast("Movie deleted");
        await loadMovies();
    } catch (error) {
        showToast(error.message, true);
    }
}

function showDetails(id) {
    const movie = state.movies.find(item => item.id === id);
    if (!movie) return;
    document.querySelector("#detailsContent").innerHTML = `
        <div class="details-hero">
            <p class="eyebrow">${escapeHtml(movie.genre)} · ${movie.releaseYear}</p>
            <h2 id="detailsTitle">${escapeHtml(movie.title)}</h2>
            <span class="status-badge ${movie.status.toLowerCase()}">${movie.status === "WATCHED" ? "Watched" : "Watchlist"}</span>
        </div>
        <div class="details-grid">
            <div><span>DIRECTOR</span><strong>${escapeHtml(movie.director)}</strong></div>
            <div><span>DURATION</span><strong>${movie.durationMinutes} minutes</strong></div>
            <div><span>PERSONAL RATING</span><strong>★ ${movie.personalRating}/10</strong></div>
            <div><span>DATE ADDED</span><strong>${movie.dateAdded}</strong></div>
            <div class="details-description"><span>DESCRIPTION</span>${escapeHtml(movie.description)}</div>
        </div>`;
    elements.detailsModal.hidden = false;
}

async function apiGet(url) {
    const response = await fetch(url);
    if (!response.ok) throw await apiError(response);
    return response.json();
}

async function apiRequest(url, method, body) {
    const response = await fetch(url, {
        method,
        headers: body ? { "Content-Type": "application/json" } : undefined,
        body: body ? JSON.stringify(body) : undefined
    });
    if (!response.ok) throw await apiError(response);
    return response.status === 204 ? null : response.json();
}

async function apiError(response) {
    let payload;
    try { payload = await response.json(); } catch (_) {}
    if (payload?.validationErrors && Object.keys(payload.validationErrors).length) {
        return new Error(Object.values(payload.validationErrors).join(". "));
    }
    return new Error(payload?.message || `Request failed (${response.status})`);
}

function showToast(message, isError = false) {
    elements.toast.textContent = message;
    elements.toast.style.borderColor = isError ? "#ff6b81" : "#3d3d4b";
    elements.toast.classList.add("show");
    clearTimeout(showToast.timeout);
    showToast.timeout = setTimeout(() => elements.toast.classList.remove("show"), 3000);
}

function escapeHtml(value) {
    return String(value).replace(/[&<>"']/g, character => ({
        "&": "&amp;", "<": "&lt;", ">": "&gt;", "\"": "&quot;", "'": "&#039;"
    })[character]);
}
