import { useEffect, useMemo, useState } from 'react'
import Footer from '../components/Footer.jsx'
import LoadingState from '../components/LoadingState.jsx'
import Navbar from '../components/Navbar.jsx'
import FundingCallCard from '../components/FundingCallCard.jsx'
import logo from '../assets/logo-cultmatch.png'
import fundingCallService from '../services/fundingCallService.js'
import './HomePage.css'

const legalNatureLabels = {
  PESSOA_FISICA: 'Pessoa física',
  MEI: 'MEI',
  ASSOCIACAO: 'Associação',
}

const initialFilters = {
  search: '',
  sphere: '',
  artisticArea: '',
  legalNature: '',
  state: '',
  city: '',
  status: 'ALL',
}

const initialFilterOptions = {
  artisticAreas: [],
  states: [],
  cities: [],
}

function mergeOptions(current, incoming) {
  return [...new Set([...current, ...incoming.filter(Boolean)])].sort((a, b) =>
    a.localeCompare(b, 'pt-BR'),
  )
}

function formatLegalNature(value) {
  return (
    legalNatureLabels[value] ||
    value
      .toLowerCase()
      .split('_')
      .map((part) => part.charAt(0).toUpperCase() + part.slice(1))
      .join(' ')
  )
}

function HomePage() {
  const [filters, setFilters] = useState(initialFilters)
  const [filtersExpanded, setFiltersExpanded] = useState(false)
  const [filterOptions, setFilterOptions] = useState(initialFilterOptions)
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
          city: filters.city,
          artisticArea: filters.artisticArea,
        })

        if (!Array.isArray(result)) {
          throw new Error('A API retornou uma lista de editais inválida.')
        }

        if (active) {
          setFundingCalls(result)
          setFilterOptions((current) => {
            const incomingCities = result
              .filter((fundingCall) => fundingCall.city)
              .map((fundingCall) => ({
                city: fundingCall.city,
                state: fundingCall.state || '',
              }))
            const cities = [...current.cities, ...incomingCities].filter(
              (option, index, options) =>
                options.findIndex(
                  (item) =>
                    item.city === option.city && item.state === option.state,
                ) === index,
            )

            return {
              artisticAreas: mergeOptions(
                current.artisticAreas,
                result.map((fundingCall) => fundingCall.artisticArea),
              ),
              states: mergeOptions(
                current.states,
                result.map((fundingCall) => fundingCall.state),
              ),
              cities,
            }
          })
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
    () => {
      const searchTerm = filters.search.trim().toLocaleLowerCase('pt-BR')
      return fundingCalls.filter((fundingCall) => {
        const searchableText = `${fundingCall.title || ''} ${fundingCall.id || ''}`
          .toLocaleLowerCase('pt-BR')
        const legalNatures = Array.isArray(fundingCall.acceptedLegalNatures)
          ? fundingCall.acceptedLegalNatures
          : []

        return (
          (!searchTerm || searchableText.includes(searchTerm)) &&
          (!filters.legalNature || legalNatures.includes(filters.legalNature)) &&
          (!filters.state || fundingCall.state === filters.state) &&
          (filters.status !== 'OPEN' || fundingCall.open)
        )
      })
    },
    [filters, fundingCalls],
  )
  const openCount = visibleFundingCalls.filter((fundingCall) => fundingCall.open).length
  const availableLegalNatures = mergeOptions(
    Object.keys(legalNatureLabels),
    fundingCalls.flatMap((fundingCall) =>
      Array.isArray(fundingCall.acceptedLegalNatures)
        ? fundingCall.acceptedLegalNatures
        : [],
    ),
  )
  const availableCities = filterOptions.cities.filter(
    (option) => !filters.state || option.state === filters.state,
  )
  const hasActiveFilters =
    Boolean(
      filters.search.trim() ||
        filters.sphere ||
        filters.artisticArea ||
        filters.legalNature ||
        filters.state ||
        filters.city ||
        filters.status !== 'ALL',
    )
  const activeFilterCount = Object.entries(filters).filter(([name, value]) =>
    name === 'status' ? value !== 'ALL' : value.length > 0,
  ).length

  function updateFilter(event) {
    const { name, value } = event.target
    setFilters((current) => ({
      ...current,
      [name]: value,
      ...(name === 'state' ? { city: '' } : {}),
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
          <div className="funding-filters">
            <form
              className="funding-filters__toolbar"
              onSubmit={(event) => event.preventDefault()}
              role="search"
            >
              <label className="visually-hidden" htmlFor="filter-search">
                Pesquisar número ou nome do edital
              </label>
              <div className="funding-filters__search">
                <svg
                  aria-hidden="true"
                  className="funding-filters__search-icon"
                  fill="none"
                  viewBox="0 0 24 24"
                >
                  <circle cx="10.8" cy="10.8" r="6.8" />
                  <path d="m16 16 4.2 4.2" />
                </svg>
                <input
                  autoComplete="off"
                  id="filter-search"
                  name="search"
                  onChange={updateFilter}
                  placeholder="Pesquisar Número / Nome do Edital"
                  type="search"
                  value={filters.search}
                />
              </div>
              <button
                aria-controls="funding-advanced-filters"
                aria-expanded={filtersExpanded}
                className="funding-filters__toggle"
                onClick={() => setFiltersExpanded((expanded) => !expanded)}
                type="button"
              >
                <svg
                  aria-hidden="true"
                  className="funding-filters__toggle-icon"
                  fill="none"
                  viewBox="0 0 24 24"
                >
                  <path d="M4 7h9m4 0h3M4 17h3m4 0h9" />
                  <circle cx="15" cy="7" r="2" />
                  <circle cx="9" cy="17" r="2" />
                </svg>
                <span>Filtros</span>
                {activeFilterCount > 0 && (
                  <span className="funding-filters__count">
                    {activeFilterCount}
                  </span>
                )}
              </button>
            </form>

            <div
              aria-label="Filtros avançados"
              className="funding-filters__advanced"
              hidden={!filtersExpanded}
              id="funding-advanced-filters"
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

              <label className="funding-filters__field" htmlFor="filter-area">
                <span>Área artística / Linguagem</span>
                <select
                  id="filter-area"
                  name="artisticArea"
                  onChange={updateFilter}
                  value={filters.artisticArea}
                >
                  <option value="">Todas as áreas</option>
                  {filterOptions.artisticAreas.map((area) => (
                    <option key={area} value={area}>
                      {area}
                    </option>
                  ))}
                </select>
              </label>

              <label className="funding-filters__field" htmlFor="filter-legal-nature">
                <span>Quem pode se inscrever</span>
                <select
                  id="filter-legal-nature"
                  name="legalNature"
                  onChange={updateFilter}
                  value={filters.legalNature}
                >
                  <option value="">Todas as naturezas jurídicas</option>
                  {availableLegalNatures.map((nature) => (
                    <option key={nature} value={nature}>
                      {formatLegalNature(nature)}
                    </option>
                  ))}
                </select>
              </label>

              <label className="funding-filters__field" htmlFor="filter-state">
                <span>Estado (UF)</span>
                <select
                  id="filter-state"
                  name="state"
                  onChange={updateFilter}
                  value={filters.state}
                >
                  <option value="">Todos os estados</option>
                  {filterOptions.states.map((state) => (
                    <option key={state} value={state}>
                      {state}
                    </option>
                  ))}
                </select>
              </label>

              <label className="funding-filters__field" htmlFor="filter-city">
                <span>Município</span>
                <select
                  disabled={availableCities.length === 0}
                  id="filter-city"
                  name="city"
                  onChange={updateFilter}
                  value={filters.city}
                >
                  <option value="">Todos os municípios</option>
                  {availableCities.map(({ city, state }) => (
                    <option key={`${city}-${state}`} value={city}>
                      {city}
                      {state ? ` - ${state}` : ''}
                    </option>
                  ))}
                </select>
              </label>

              <div className="funding-filters__status">
                <label className="funding-filters__field" htmlFor="filter-status">
                  <span>Inscrições / Status</span>
                  <select
                    id="filter-status"
                    name="status"
                    onChange={updateFilter}
                    value={filters.status}
                  >
                    <option value="ALL">Todos</option>
                    <option value="OPEN">Somente abertos</option>
                  </select>
                </label>
                <button
                  className="funding-filters__clear"
                  onClick={clearFilters}
                  type="button"
                >
                  Limpar filtros
                </button>
              </div>
            </div>
            <p className="funding-filters__note">
              A API atual lista editais abertos e dentro do prazo; “Todos”
              considera todos os resultados retornados por ela.
            </p>
          </div>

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
