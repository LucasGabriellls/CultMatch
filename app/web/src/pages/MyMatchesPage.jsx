import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import Footer from '../components/Footer.jsx'
import LoadingState from '../components/LoadingState.jsx'
import Navbar from '../components/Navbar.jsx'
import { useAuth } from '../contexts/useAuth.js'
import matchingService from '../services/matchingService.js'
import './MyMatchesPage.css'

const sphereLabels = {
  MUNICIPAL: 'Municipal',
  ESTADUAL: 'Estadual',
  FEDERAL: 'Federal',
}

function formatDate(dateValue) {
  if (!dateValue) {
    return 'Não informada'
  }

  const date = new Date(`${dateValue}T00:00:00`)
  return Number.isNaN(date.getTime())
    ? 'Não informada'
    : date.toLocaleDateString('pt-BR')
}

function formatCurrency(value) {
  const amount = Number(value)
  return value == null || !Number.isFinite(amount)
    ? 'Não informado'
    : amount.toLocaleString('pt-BR', {
        style: 'currency',
        currency: 'BRL',
      })
}

function getCriteriaCounts(match) {
  const metCount = Array.isArray(match.metCriteria)
    ? match.metCriteria.length
    : Array.isArray(match.criteriaResults)
      ? match.criteriaResults.filter((criterion) => criterion.met).length
      : 0
  const totalCount =
    Array.isArray(match.criteriaResults) && match.criteriaResults.length > 0
      ? match.criteriaResults.length
      : metCount + (Array.isArray(match.failedCriteria) ? match.failedCriteria.length : 0)

  return { metCount, totalCount }
}

function MatchCard({ match, onShowCriteria }) {
  const { metCount, totalCount } = getCriteriaCounts(match)
  const location =
    [match.city, match.state].filter(Boolean).join(' - ') ||
    'Localidade não informada'

  return (
    <article className="match-card">
      <div className="match-card__top">
        <span
          className={`match-card__eligibility ${match.eligible ? 'is-eligible' : 'needs-review'}`}
        >
          {match.eligible ? 'Compatível' : 'Pode exigir ajustes'}
        </span>
        <span className="match-card__sphere">
          {sphereLabels[match.sphere] || match.sphere || 'Esfera não informada'}
        </span>
      </div>

      <h2 className="match-card__title">{match.title}</h2>
      <p className="match-card__location">
        {match.artisticArea || 'Área artística não informada'} · {location}
      </p>

      <p className="match-card__criteria-count">
        {totalCount > 0
          ? `${metCount} de ${totalCount} critérios atendidos`
          : 'Compatibilidade avaliada pelo perfil'}
      </p>

      <dl className="match-card__details">
        <div>
          <dt>Prazo de inscrição</dt>
          <dd>{formatDate(match.registrationDeadline)}</dd>
        </div>
        <div>
          <dt>Valor máximo</dt>
          <dd>{formatCurrency(match.financialCeiling)}</dd>
        </div>
      </dl>

      <div className="match-card__actions">
        <button
          className="match-card__criteria-button"
          onClick={() => onShowCriteria(match.fundingCallId)}
          type="button"
        >
          Ver critérios do match
        </button>
        <Link
          className="match-card__open-button"
          to={`/editais/${match.fundingCallId}`}
        >
          Abrir edital
        </Link>
      </div>
    </article>
  )
}

function MatchCriteriaDialog({ detail, loading, error, onClose }) {
  const criteriaResults = Array.isArray(detail?.criteriaResults)
    ? detail.criteriaResults
    : []
  const metCriteria = Array.isArray(detail?.metCriteria) ? detail.metCriteria : []
  const failedCriteria = Array.isArray(detail?.failedCriteria)
    ? detail.failedCriteria
    : []
  const suggestions = Array.isArray(detail?.suggestions) ? detail.suggestions : []

  return (
    <div
      className="match-dialog-backdrop"
      onMouseDown={(event) => {
        if (event.target === event.currentTarget) {
          onClose()
        }
      }}
    >
      <section
        aria-labelledby="match-dialog-title"
        aria-modal="true"
        className="match-dialog"
        role="dialog"
      >
        <header className="match-dialog__header">
          <div>
            <p className="match-dialog__eyebrow">ANÁLISE DE COMPATIBILIDADE</p>
            <h2 id="match-dialog-title">
              {detail?.title || 'Critérios do match'}
            </h2>
          </div>
          <button
            aria-label="Fechar critérios"
            className="match-dialog__close"
            onClick={onClose}
            type="button"
          >
            Fechar
          </button>
        </header>

        {loading && (
          <LoadingState className="match-dialog__message">
            Carregando critérios...
          </LoadingState>
        )}

        {!loading && error && (
          <p className="match-dialog__message is-error" role="alert">
            {error}
          </p>
        )}

        {!loading && !error && detail && (
          <div className="match-dialog__body">
            <p
              className={`match-dialog__summary ${detail.eligible ? 'is-eligible' : 'needs-review'}`}
            >
              {detail.eligible
                ? 'Este edital atende aos critérios avaliados para o seu perfil.'
                : 'Este edital não atende a todos os critérios do seu perfil.'}
            </p>

            {criteriaResults.length > 0 ? (
              <ul className="match-criteria-list">
                {criteriaResults.map((criterion, index) => (
                  <li
                    className={`match-criterion ${criterion.met ? 'is-met' : 'is-failed'}`}
                    key={`${criterion.criterionName}-${index}`}
                  >
                    <div className="match-criterion__heading">
                      <h3>{criterion.criterionName}</h3>
                      <span>{criterion.met ? 'Atendido' : 'Não atendido'}</span>
                    </div>
                    {criterion.reason && <p>{criterion.reason}</p>}
                    {!criterion.met && criterion.suggestion && (
                      <p className="match-criterion__suggestion">
                        Sugestão: {criterion.suggestion}
                      </p>
                    )}
                  </li>
                ))}
              </ul>
            ) : (
              <div className="match-dialog__fallback-criteria">
                {metCriteria.length > 0 && (
                  <section>
                    <h3>Critérios atendidos</h3>
                    <ul>
                      {metCriteria.map((criterion, index) => (
                        <li key={`${criterion}-${index}`}>{criterion}</li>
                      ))}
                    </ul>
                  </section>
                )}
                {failedCriteria.length > 0 && (
                  <section>
                    <h3>Critérios não atendidos</h3>
                    <ul>
                      {failedCriteria.map((criterion, index) => (
                        <li key={`${criterion}-${index}`}>{criterion}</li>
                      ))}
                    </ul>
                  </section>
                )}
                {suggestions.length > 0 && (
                  <section>
                    <h3>Sugestões</h3>
                    <ul>
                      {suggestions.map((suggestion, index) => (
                        <li key={`${suggestion}-${index}`}>{suggestion}</li>
                      ))}
                    </ul>
                  </section>
                )}
                {metCriteria.length === 0 &&
                  failedCriteria.length === 0 &&
                  suggestions.length === 0 && (
                    <p className="match-dialog__message">
                      A API não retornou critérios detalhados para esta avaliação.
                    </p>
                  )}
              </div>
            )}
          </div>
        )}
      </section>
    </div>
  )
}

function MyMatchesPage() {
  const { user } = useAuth()
  const proponentId = user?.proponentId
  const hasProponentId = proponentId !== null && proponentId !== undefined
  const [request, setRequest] = useState({
    proponentId: null,
    matches: null,
    error: '',
  })
  const [activeFundingCallId, setActiveFundingCallId] = useState(null)
  const [detailRequest, setDetailRequest] = useState({
    fundingCallId: null,
    detail: null,
    error: '',
  })

  const loading = hasProponentId && request.proponentId !== proponentId
  const matches =
    request.proponentId === proponentId && Array.isArray(request.matches)
      ? request.matches
      : []
  const error = hasProponentId
    ? request.proponentId === proponentId
      ? request.error
      : ''
    : 'Esta conta não possui um perfil de proponente associado.'
  const compatibleCount = matches.filter((match) => match.eligible).length

  useEffect(() => {
    let active = true

    if (!hasProponentId) {
      return () => {
        active = false
      }
    }

    async function loadMatches() {
      try {
        const result = await matchingService.getMatchesByProponent(proponentId)
        if (!Array.isArray(result)) {
          throw new Error('A API retornou uma lista de matches inválida.')
        }

        if (active) {
          setRequest({ proponentId, matches: result, error: '' })
        }
      } catch (requestError) {
        if (active) {
          setRequest({
            proponentId,
            matches: [],
            error:
              requestError instanceof Error
                ? requestError.message
                : 'Não foi possível carregar seus matches.',
          })
        }
      }
    }

    loadMatches()

    return () => {
      active = false
    }
  }, [hasProponentId, proponentId])

  useEffect(() => {
    if (activeFundingCallId === null || !hasProponentId) {
      return undefined
    }

    let active = true

    async function loadMatchDetail() {
      try {
        const detail = await matchingService.getMatchDetail(
          proponentId,
          activeFundingCallId,
        )
        if (active) {
          setDetailRequest({ fundingCallId: activeFundingCallId, detail, error: '' })
        }
      } catch (requestError) {
        if (active) {
          setDetailRequest({
            fundingCallId: activeFundingCallId,
            detail: null,
            error:
              requestError instanceof Error
                ? requestError.message
                : 'Não foi possível carregar os critérios deste match.',
          })
        }
      }
    }

    loadMatchDetail()

    return () => {
      active = false
    }
  }, [activeFundingCallId, hasProponentId, proponentId])

  useEffect(() => {
    if (activeFundingCallId === null) {
      return undefined
    }

    function handleKeyDown(event) {
      if (event.key === 'Escape') {
        setActiveFundingCallId(null)
      }
    }

    window.addEventListener('keydown', handleKeyDown)
    return () => window.removeEventListener('keydown', handleKeyDown)
  }, [activeFundingCallId])

  const detailLoading =
    activeFundingCallId !== null &&
    detailRequest.fundingCallId !== activeFundingCallId
  const matchDetail =
    detailRequest.fundingCallId === activeFundingCallId
      ? detailRequest.detail
      : null
  const detailError =
    detailRequest.fundingCallId === activeFundingCallId
      ? detailRequest.error
      : ''

  return (
    <div className="my-matches-page">
      <Navbar />

      <main className="my-matches-content">
        <header className="my-matches-hero">
          <div>
            <p className="my-matches-hero__eyebrow">CULTURA QUE COMBINA</p>
            <h1>
              {loading
                ? 'Buscando editais compatíveis...'
                : error
                  ? 'Não foi possível carregar seus matches'
                  : `${compatibleCount} ${
                      compatibleCount === 1 ? 'edital combina' : 'editais combinam'
                    } com o seu perfil`}
            </h1>
            <p>
              {loading
                ? 'Analisando seus dados culturais e as oportunidades disponíveis.'
                : 'Oportunidades avaliadas a partir dos dados do seu perfil cultural. Abra os critérios para entender cada resultado.'}
            </p>
          </div>
          <Link className="my-matches-hero__profile-link" to="/perfil">
            Atualizar meu perfil
          </Link>
        </header>

        <section className="my-matches-results" aria-label="Editais compatíveis">
          {loading && (
            <LoadingState className="my-matches-message">
              Buscando editais compatíveis...
            </LoadingState>
          )}

          {!loading && error && (
            <p className="my-matches-message is-error" role="alert">
              {error}
            </p>
          )}

          {!loading && !error && matches.length === 0 && (
            <div className="my-matches-empty">
              <span className="my-matches-empty__mark" aria-hidden="true">
                CM
              </span>
              <h2>Ainda não encontramos matches</h2>
              <p>
                Revise sua área artística, cidade, natureza jurídica e demais
                dados do perfil. Novos editais compatíveis podem aparecer a
                qualquer momento.
              </p>
              <Link className="my-matches-empty__link" to="/perfil">
                Revisar meu perfil
              </Link>
            </div>
          )}

          {!loading && !error && matches.length > 0 && (
            <>
              {compatibleCount === 0 && (
                <p className="my-matches-note">
                  Ainda não há compatibilidades completas. Confira os critérios
                  de cada oportunidade para ver o que pode ser ajustado.
                </p>
              )}
              <div className="my-matches-grid">
                {matches.map((match) => (
                  <MatchCard
                    key={match.fundingCallId}
                    match={match}
                    onShowCriteria={setActiveFundingCallId}
                  />
                ))}
              </div>
            </>
          )}
        </section>
      </main>
      <Footer />

      {activeFundingCallId !== null && (
        <MatchCriteriaDialog
          detail={matchDetail}
          error={detailError}
          loading={detailLoading}
          onClose={() => setActiveFundingCallId(null)}
        />
      )}
    </div>
  )
}

export default MyMatchesPage
