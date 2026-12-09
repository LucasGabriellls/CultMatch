import { useEffect, useMemo, useState } from 'react'
import Footer from '../components/Footer.jsx'
import LoadingState from '../components/LoadingState.jsx'
import Navbar from '../components/Navbar.jsx'
import FundingCallCard from '../components/FundingCallCard.jsx'
import logo from '../assets/logo-cultmatch.png'
import fundingCallService from '../services/fundingCallService.js'
import './HomePage.css'

const initialFilters = {
  sphere: '',
  city: '',
  artisticArea: '',
  openOnly: false,
}

function HomePage() {
  const [filters, setFilters] = useState(initialFilters)
  const [fundingCalls, setFundingCalls] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true

    async function loadFundingCalls() {
      setLoading(true)
      setError('')

      try {
        const result = await fundingCallService.getAll({
          sphere: filters.sphere,
          city: filters.city.trim(),
          artisticArea: filters.artisticArea.trim(),
        })

        if (!Array.isArray(result)) {
          throw new Error('A API retornou uma lista de editais inválida.')
        }

        if (active) {
          setFundingCalls(result)
        }
      } catch (requestError) {
        if (active) {
          setFundingCalls([])
          setError(
            requestError instanceof Error
              ? requestError.message
              : 'Não foi possível carregar os editais.',
          )
        }
      } finally {
        if (active) {
          setLoading(false)
        }
      }
    }

    const timeoutId = setTimeout(loadFundingCalls, 250)

    return () => {
      active = false
      clearTimeout(timeoutId)
    }
  }, [filters.sphere, filters.city, filters.artisticArea])

  const visibleFundingCalls = useMemo(
    () =>
      filters.openOnly
        ? fundingCalls.filter((fundingCall) => fundingCall.open)
        : fundingCalls,
    [fundingCalls, filters.openOnly],
  )
  const openCount = visibleFundingCalls.filter((fundingCall) => fundingCall.open).length
  const hasActiveFilters =
    Boolean(filters.sphere || filters.city.trim() || filters.artisticArea.trim()) ||
    filters.openOnly

  function updateFilter(event) {
    const { name, type, value, checked } = event.target
    setFilters((current) => ({
      ...current,
      [name]: type === 'checkbox' ? checked : value,
    }))
  }

  function clearFilters() {
    setFilters(initialFilters)
  }

  return (
    <div className="home-page">
      <Navbar />

      <main>
        <section className="home-hero">
          <div className="home-hero__art" aria-hidden="true">
            <span className="home-hero__shape home-hero__shape--orange" />
            <span className="home-hero__shape home-hero__shape--terracotta" />
            <span className="home-hero__shape home-hero__shape--sage" />
            <span className="home-hero__shape home-hero__shape--corner" />
            <img className="home-hero__logo" src={logo} alt="" />
          </div>
          <div className="home-hero__inner">
            <div className="home-hero__copy">
              <h1>Encontre o edital certo para o seu projeto cultural.</h1>
              <p>
                O CultMatch reúne editais municipais, estaduais e federais e
                mostra os que combinam com a sua área artística e a sua cidade.
              </p>
            </div>
          </div>
        </section>

        <section className="home-catalog" aria-label="Buscar editais">
          <form
            className="funding-filters"
            onSubmit={(event) => event.preventDefault()}
          >
            <label className="funding-filters__field" htmlFor="filter-sphere">
              <span>Esfera</span>
              <select
                id="filter-sphere"
                name="sphere"
                onChange={updateFilter}
                value={filters.sphere}
              >
                <option value="">Todas as esferas</option>
                <option value="MUNICIPAL">Municipal</option>
                <option value="ESTADUAL">Estadual</option>
                <option value="FEDERAL">Federal</option>
              </select>
            </label>

            <label className="funding-filters__field" htmlFor="filter-city">
              <span>Cidade</span>
              <input
                id="filter-city"
                name="city"
                onChange={updateFilter}
                placeholder="Ex.: Maceió"
                type="search"
                value={filters.city}
              />
            </label>

            <label className="funding-filters__field" htmlFor="filter-area">
              <span>Área artística</span>
              <input
                id="filter-area"
                name="artisticArea"
                onChange={updateFilter}
                placeholder="Ex.: Música, Teatro, Audiovisual"
                type="search"
                value={filters.artisticArea}
              />
            </label>

            <label className="funding-filters__open" htmlFor="filter-open">
              <input
                checked={filters.openOnly}
                id="filter-open"
                name="openOnly"
                onChange={updateFilter}
                type="checkbox"
              />
              <span>Somente com inscrições abertas</span>
            </label>

            <button
              className="funding-filters__clear"
              onClick={clearFilters}
              type="button"
            >
              Limpar filtros
            </button>
          </form>

          <div className="funding-results">
            {!loading && !error && (
              <p className="funding-results__count" aria-live="polite">
                {visibleFundingCalls.length} edital(is) encontrado(s) • {openCount}{' '}
                com inscrições abertas
              </p>
            )}

            {loading && (
              <LoadingState className="funding-results__message">
                Carregando editais...
              </LoadingState>
            )}

            {!loading && error && (
              <p className="funding-results__message is-error" role="alert">
                {error}
              </p>
            )}

            {!loading && !error && visibleFundingCalls.length === 0 && (
              <div className="funding-results__message funding-results__empty" role="status">
                <p>
                  {hasActiveFilters
                    ? 'Nenhum edital encontrado com os filtros atuais. Ajuste os critérios ou limpe os filtros.'
                    : 'Ainda não há editais disponíveis. Volte em breve para conferir novas oportunidades.'}
                </p>
                {hasActiveFilters && (
                  <button onClick={clearFilters} type="button">
                    Limpar filtros
                  </button>
                )}
              </div>
            )}

            {!loading && !error && visibleFundingCalls.length > 0 && (
              <div className="funding-grid">
                {visibleFundingCalls.map((fundingCall) => (
                  <FundingCallCard edital={fundingCall} key={fundingCall.id} />
                ))}
              </div>
            )}
          </div>
        </section>
      </main>
      <Footer />
    </div>
  )
}

export default HomePage
