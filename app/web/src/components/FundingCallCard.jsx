import { Link } from 'react-router-dom'
import './FundingCallCard.css'

const sphereLabels = {
  MUNICIPAL: 'Municipal',
  ESTADUAL: 'Estadual',
  FEDERAL: 'Federal',
}

function formatDeadline(deadline) {
  if (!deadline) {
    return 'Não informada'
  }

  const date = new Date(`${deadline}T00:00:00`)
  return Number.isNaN(date.getTime())
    ? 'Não informada'
    : date.toLocaleDateString('pt-BR')
}

function getDaysRemaining(deadline) {
  if (!deadline) {
    return null
  }

  const deadlineDate = new Date(`${deadline}T00:00:00`)
  if (Number.isNaN(deadlineDate.getTime())) {
    return null
  }

  const today = new Date()
  today.setHours(0, 0, 0, 0)
  return Math.ceil((deadlineDate.getTime() - today.getTime()) / 86400000)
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

function formatLocation(city, state) {
  return [city, state].filter(Boolean).join(' - ') || 'Local não informado'
}

function FundingCallCard({ edital }) {
  const daysRemaining = getDaysRemaining(edital.registrationDeadline)
  const deadlineIsNear =
    edital.open && daysRemaining !== null && daysRemaining >= 0 && daysRemaining <= 7
  const sphereClass = edital.sphere?.toLowerCase() || 'unknown'
  const experience =
    edital.minimumExperienceYears > 0
      ? `${edital.minimumExperienceYears} ano(s)`
      : 'Não exigida'

  return (
    <Link
      className="funding-card"
      to={`/editais/${edital.id}`}
      aria-label={`Ver edital ${edital.title}`}
    >
      <div className="funding-card__top">
        <span
          className={`funding-card__status ${edital.open ? 'is-open' : 'is-closed'}`}
        >
          {edital.open ? 'Inscrições abertas' : 'Encerrado'}
        </span>
        <span className={`funding-card__sphere sphere-${sphereClass}`}>
          {sphereLabels[edital.sphere] || edital.sphere || 'Esfera não informada'}
        </span>
      </div>

      <h2 className="funding-card__title">{edital.title}</h2>
      <p className="funding-card__subtitle">
        {edital.artisticArea || 'Área não informada'} •{' '}
        {formatLocation(edital.city, edital.state)}
      </p>

      <div className="funding-card__meta">
        <div className="funding-card__meta-item">
          <span>Prazo</span>
          <strong className={deadlineIsNear ? 'is-deadline-near' : ''}>
            {formatDeadline(edital.registrationDeadline)}
            {deadlineIsNear && ` (${daysRemaining} d)`}
          </strong>
        </div>
        <div className="funding-card__meta-item">
          <span>Valor até</span>
          <strong>{formatCurrency(edital.financialCeiling)}</strong>
        </div>
        <div className="funding-card__meta-item">
          <span>Experiência</span>
          <strong>{experience}</strong>
        </div>
      </div>
    </Link>
  )
}

export default FundingCallCard
