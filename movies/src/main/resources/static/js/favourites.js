/**
 * CineVault - Favourites Page
 * /static/js/favourites.js
 *
 * Renders the current user's favourite movies.
 * Spring Boot: GET /api/favourites
 */

const FavouritesPage = (() => {

  async function init() {
    const container = document.getElementById('fav-grid');
    const empty     = document.getElementById('fav-empty');
    const countEl   = document.getElementById('fav-count');

    const data = await API.favourites.getAll();
    const favMovies = (data?.content || data || []).map(m => ({
      id: m.id,
      title: m.title,
      description: m.description || '',
      genre: m.genre || 'Unknown',
      releaseDate: m.releaseDate || '',
      year: parseInt((m.releaseDate || '').slice(0, 4), 10) || '',
      rating: 0
    }));

    countEl.textContent = `${favMovies.length} movie${favMovies.length !== 1 ? 's' : ''}`;

    if (!favMovies.length) {
      container.style.display = 'none';
      empty.style.display     = 'block';
      return;
    }

    container.style.display = 'grid';
    empty.style.display     = 'none';
    State.set('movies', State.get('movies') || []);
    Helpers.renderMovieGrid('fav-grid', favMovies);
  }

  // Re-render when favourites change
  State.on('favourites', () => {
    if (State.get('currentPage') === 'favourites') init();
  });

  Router.register('favourites', init);

  return { init };
})();
