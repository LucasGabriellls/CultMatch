import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import Footer from '../components/Footer.jsx'
import LoadingState from '../components/LoadingState.jsx'
import Navbar from '../components/Navbar.jsx'
import fundingCallService from '../services/fundingCallService.js'
import './FundingCallDetailPage.css'

const sphereLabels = {
  MUNICIPAL: 'Municipal',
  ESTADUAL: 'Estadual',
  FEDERAL: 'Federal',
}

const legalNatureLabels = {
  PESSOA_FISICA: 'Pessoa física',
  MEI: 'MEI',
  ASSOCIACAO: 'Associação',
}

const callStatusLabels = {
  ABERTO: 'Aberto',
  ENCERRADO: 'Encerrado',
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

function FundingCallDetailPage() {
  const { id } = useParams()
  const [request, setRequest] = useState({
    id: null,
    fundingCall: null,
    error: '',
  })
  const loading = request.id !== id
  const fundingCall = loading ? null : request.fundingCall
  const error = loading ? '' : request.error

  useEffect(() => {
    let active = true

    async function loadFundingCall() {
      try {
        const result = await fundingCallService.getById(id)
        if (!result || typeof result !== 'object' || Array.isArray(result)) {
          throw new Error('Não encontramos este edital. Verifique o endereço e tente novamente.')
        }
        if (active) {
          setRequest({ id, fundingCall: result, error: '' })
        }
      } catch (requestError) {
        if (active) {
          setRequest({
            id,
            fundingCall: null,
            error:
              requestError instanceof Error
                ? requestError.message
                : 'Não foi possível carregar os detalhes do edital.',
          })
        }
      }
    }

    loadFundingCall()

    return () => {
      active = false
    }
  }, [id])

  const acceptedLegalNatures =
    fundingCall?.acceptedLegalNatures?.map(
      (nature) => legalNatureLabels[nature] || nature,
    ) || []

  return (
    <div className="funding-detail-page">
      <Navbar />

      <main className="funding-detail">
        <Link className="funding-detail__back" to="/">
          Voltar para editais
        </Link>

        {loading && (
          <LoadingState className="funding-detail__message">
            Carregando edital...
          </LoadingState>
        )}

        {!loading && error && (
          <p className="funding-detail__message is-error" role="alert">
            {error}
          </p>
        )}

        {!loading && !error && fundingCall && (
          <>
            <header className="funding-detail__header">
              <div className="funding-detail__tags">
                <span
                  className={`funding-detail__status ${fundingCall.open ? 'is-open' : 'is-closed'}`}
                >
                  {fundingCall.open ? 'Inscrições abertas' : 'Encerrado'}
                </span>
                <span className="funding-detail__sphere">
                  {sphereLabels[fundingCall.sphere] || fundingCall.sphere}
                </span>
              </div>
              <h1>{fundingCall.title}</h1>
              <p>
                {fundingCall.artisticArea || 'Área artística não informada'}
                {' • '}
                {[fundingCall.city, fundingCall.state].filter(Boolean).join(' - ') ||
                  'Local não informado'}
              </p>
            </header>

            <div className="funding-detail__layout">
              <div className="funding-detail__main">
                <section className="funding-detail__section">
                  <h2>Sobre o edital</h2>
                  <p>
                    A API ainda não disponibiliza uma descrição completa do
                    edital. Consulte o link oficial para acessar as informações
                    e orientações publicadas pela instituição responsável.
                  </p>
                </section>

                <section className="funding-detail__section">
                  <h2>Requisitos</h2>
                  <dl className="funding-detail__requirements">
                    <div>
                      <dt>Naturezas jurídicas aceitas</dt>
                      <dd>
                        {acceptedLegalNatures.length > 0
                          ? acceptedLegalNatures.join(', ')
                          : 'Não informado'}
                      </dd>
                    </div>
                    <div>
                      <dt>Experiência mínima</dt>
                      <dd>
                        {fundingCall.minimumExperienceYears > 0
                          ? `${fundingCall.minimumExperienceYears} ano(s)`
                          : 'Não exigida'}
                      </dd>
                    </div>
                    <div>
                      <dt>CNAEs permitidos</dt>
                      <dd>
                        {fundingCall.allowedCnaes?.length > 0
                          ? fundingCall.allowedCnaes.join(', ')
                          : 'Sem restrição de CNAE informada'}
                      </dd>
                    </div>
                  </dl>
                </section>

                <section className="funding-detail__section">
                  <h2>Documentação</h2>
                  {fundingCall.officialLink ? (
                    <a
                      className="funding-detail__official-link"
                      href={fundingCall.officialLink}
                      rel="noreferrer"
                      target="_blank"
                    >
                      Consultar edital e documentação oficial
                    </a>
                  ) : (
                    <p>O link da documentação oficial não foi informado.</p>
                  )}
                </section>
              </div>

              <aside className="funding-detail__summary">
                <h2>Informações principais</h2>
                <dl>
                  <div>
                    <dt>Esfera</dt>
                    <dd>{sphereLabels[fundingCall.sphere] || fundingCall.sphere}</dd>
                  </div>
                  <div>
                    <dt>Status</dt>
                    <dd>
                      {callStatusLabels[fundingCall.status] || fundingCall.status}
                      {!fundingCall.open && fundingCall.status === 'ABERTO'
                        ? ' • inscrições encerradas'
                        : ''}
                    </dd>
                  </div>
                  <div>
                    <dt>Prazo de inscrição</dt>
                    <dd>{formatDate(fundingCall.registrationDeadline)}</dd>
                  </div>
                  <div>
                    <dt>Valor máximo</dt>
                    <dd>{formatCurrency(fundingCall.financialCeiling)}</dd>
                  </div>
                  <div>
                    <dt>Área artística</dt>
                    <dd>{fundingCall.artisticArea || 'Não informada'}</dd>
                  </div>
                  <div>
                    <dt>Localidade</dt>
                    <dd>
                      {[fundingCall.city, fundingCall.state]
                        .filter(Boolean)
                        .join(' - ') || 'Não informada'}
                    </dd>
                  </div>
                </dl>
              </aside>
            </div>
          </>
        )}
      </main>
      <Footer />
    </div>
  )
}

export default FundingCallDetailPage
