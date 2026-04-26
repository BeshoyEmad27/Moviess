/**
 * CineVault - Browse Page
 * /static/js/browse.js
 *
 * Handles: movie grid, search, genre filter, detail slide panel, reviews
 */

const BrowsePage = (() => {
  let allMovies = [];
  let selectedStars = 0;

  // ---- Init ----
  async function init() {
    _bindSearch();
    _bindFilters();

    const data = await API.movies.getAll();
    allMovies = (data?.content || data || []).map(_normalizeMovie);
    State.set('movies', allMovies);

    _renderGrid();
  }

  // ---- Render grid filtered by current state ----
  function _renderGrid() {
    const genre = State.get('filterGenre');
    const query = State.get('searchQuery').toLowerCase().trim();
    let list = allMovies;

    if (genre !== 'All')   list = list.filter(m => m.genre === genre);
    if (query)             list = list.filter(m =>
      m.title.toLowerCase().includes(query) ||
      m.genre.toLowerCase().includes(query)
    );

    const container = document.getElementById('browse-grid');
    if (!list.length) {
      container.innerHTML = `
        <div class="empty-state" style="grid-column:1/-1;">
          <span class="empty-state__icon">🎞️</span>
          <p class="empty-state__title">No movies found</p>
          <p class="empty-state__sub">Try a different search or filter</p>
        </div>`;
      return;
    }
    Helpers.renderMovieGrid('browse-grid', list);
  }

  // ---- Search ----
  function _bindSearch() {
    const input    = document.getElementById('search-input');
    const dropdown = document.getElementById('search-dropdown');

    const handleInput = Helpers.debounce((val) => {
      State.set('searchQuery', val);
      _renderGrid();
      _renderDropdown(val, dropdown);
    }, 200);

    input.addEventListener('input', e => handleInput(e.target.value));
    input.addEventListener('keydown', e => { if (e.key === 'Escape') { input.value=''; State.set('searchQuery',''); _renderGrid(); dropdown.classList.remove('open'); } });
    document.addEventListener('click', e => { if (!e.target.closest('#search-bar')) dropdown.classList.remove('open'); });
  }

  function _renderDropdown(query, dropdown) {
    if (!query.trim()) { dropdown.classList.remove('open'); return; }
    const matches = allMovies.filter(m => m.title.toLowerCase().includes(query.toLowerCase())).slice(0, 5);
    if (!matches.length) { dropdown.classList.remove('open'); return; }
    dropdown.innerHTML = matches.map(m => `
      <div class="search-result-item" onclick="BrowsePage.openDetail(${m.id}); document.getElementById('search-dropdown').classList.remove('open');">
        <span class="search-result-item__emoji">${m.emoji || '🎬'}</span>
        <div>
          <div class="search-result-item__title">${m.title}</div>
          <div class="search-result-item__sub">${m.genre} · ${m.year} · ★ ${m.rating}</div>
        </div>
      </div>`).join('');
    dropdown.classList.add('open');
  }

  // ---- Genre Filter Chips ----
  function _bindFilters() {
    document.querySelectorAll('#genre-chips .chip').forEach(chip => {
      chip.addEventListener('click', () => {
        document.querySelectorAll('#genre-chips .chip').forEach(c => c.classList.remove('active'));
        chip.classList.add('active');
        State.set('filterGenre', chip.dataset.genre);
        _renderGrid();
      });
    });
  }

  // ---- Detail Panel ----
  async function openDetail(movieId) {
    const movie = allMovies.find(m => m.id === movieId);
    if (!movie) return;

    const reviewData = await API.reviews.getByMovie(movieId);
    const reviewList = reviewData || [];
    const currentUser = State.get('currentUser');
    const isAdmin = currentUser?.role === 'ADMIN';
    const favUsers = isAdmin ? (await API.favourites.getUsersByMovie(movieId) || []) : [];

    const isFav = State.get('favourites').has(movieId);

    DetailPanel.open(_detailHtml(movie, isFav, reviewList, isAdmin, favUsers));
    selectedStars = 0;
    _bindStarInput();
    _bindReviewSubmit(movieId);
  }

  function _detailHtml(movie, isFav, reviewList, isAdmin, favUsers) {
    return `
      <div class="detail-panel__poster">
        ${movie.posterUrl ? `<img src="${movie.posterUrl}" alt="${movie.title}"/>` : movie.emoji || '🎬'}
      </div>
      <h2 class="detail-panel__title">${movie.title}</h2>
      <div class="detail-panel__meta">
        <span>★ ${movie.rating}</span>
        <span>${movie.year}</span>
        <span>${movie.duration}</span>
        <span class="badge badge-genre">${movie.genre}</span>
        <span style="color:var(--text3);">Dir. ${movie.director}</span>
      </div>
      <p class="detail-panel__desc">${movie.description}</p>
      <div class="detail-panel__actions">
        ${!isAdmin ? `<button class="btn btn-${isFav ? 'danger' : 'primary'}" id="detail-fav-btn"
          onclick="FavouritesManager.toggle(event, ${movie.id}); BrowsePage.openDetail(${movie.id})">
          ${isFav ? '💔 Remove Favourite' : '❤️ Add to Favourites'}
        </button>` : ''}
        <button class="btn btn-ghost" onclick="Toast.show('🔗 Copied link to clipboard')">Share</button>
      </div>

      ${isAdmin ? `
      <h3 class="reviews-section-title">Users who favourited this movie</h3>
      ${favUsers.length
        ? favUsers.map(u => `<p style="font-size:13px;color:var(--text2);">${u.username} (${u.email})</p>`).join('')
        : '<p style="font-size:13px;color:var(--text3);">No users added this movie to favourites yet.</p>'
      }` : `
      <h3 class="reviews-section-title">Write a Review</h3>
      <div class="review-form">
        <label class="review-form__label">Your Rating</label>
        <div class="stars-input" id="detail-stars">
          ${[1,2,3,4,5].map(n => `<span class="stars-input__star" data-val="${n}">★</span>`).join('')}
        </div>
        <textarea class="review-form__textarea" id="review-text" placeholder="Share your thoughts about ${movie.title}..."></textarea>
        <button class="btn btn-primary" style="margin-top:10px;width:100%;" id="review-submit-btn">
          Submit Review
        </button>
      </div>`}

      <h3 class="reviews-section-title">${reviewList.length} Review${reviewList.length !== 1 ? 's' : ''}</h3>
      ${reviewList.length
        ? reviewList.map(r => `
          <div class="review-card">
            <div class="review-card__header">
              <span class="review-card__user">${r.username || 'user'}</span>
              <span class="review-card__stars">${Helpers.starDisplay(r.rating)}</span>
            </div>
            <p class="review-card__text">${r.text}</p>
            <p class="review-card__date">${r.status || 'pending'}</p>
          </div>`).join('')
        : '<p style="font-size:13px;color:var(--text3);">No reviews yet — be the first!</p>'
      }`;
  }

  function _bindStarInput() {
    document.querySelectorAll('#detail-stars .stars-input__star').forEach(star => {
      star.addEventListener('click', () => {
        selectedStars = parseInt(star.dataset.val);
        document.querySelectorAll('#detail-stars .stars-input__star').forEach((s, i) => {
          s.classList.toggle('selected', i < selectedStars);
        });
      });
    });
  }

  function _bindReviewSubmit(movieId) {
    if (State.get('currentUser')?.role === 'ADMIN') return;
    document.getElementById('review-submit-btn')?.addEventListener('click', async () => {
      const text = document.getElementById('review-text')?.value.trim();
      if (!selectedStars) { Toast.show('⚠️ Please select a star rating'); return; }
      if (!text)          { Toast.show('⚠️ Please write your review'); return; }

      const res = await API.reviews.create(movieId, { rating: selectedStars, text });
      if (!res) {
        Toast.show('❌ Could not submit review');
        return;
      }
      Toast.show('✅ Review submitted');
      document.getElementById('review-text').value = '';
      selectedStars = 0;
      document.querySelectorAll('#detail-stars .stars-input__star').forEach(s => s.classList.remove('selected'));
      await openDetail(movieId);
    });
  }

  function _normalizeMovie(movie) {
    return {
      id: movie.id,
      title: movie.title,
      description: movie.description || '',
      genre: movie.genre || 'Unknown',
      releaseDate: movie.releaseDate || '',
      year: parseInt((movie.releaseDate || '').slice(0, 4), 10) || '',
      rating: typeof movie.rating === 'number' ? movie.rating : 0,
      duration: movie.duration || '',
      director: movie.director || ''
    };
  }

  // Register with router
  Router.register('browse', init);

  return { init, openDetail };
})();
