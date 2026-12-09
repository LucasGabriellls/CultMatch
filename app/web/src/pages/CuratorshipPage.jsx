import { useEffect, useState } from 'react'
import Footer from '../components/Footer.jsx'
import LoadingState from '../components/LoadingState.jsx'
import Navbar from '../components/Navbar.jsx'
import fundingCallService from '../services/fundingCallService.js'
import './CuratorshipPage.css'

const legalNatureOptions = [
  { value: 'PESSOA_FISICA', label: 'Pessoa física' },
  { value: 'MEI', label: 'MEI' },
  { value: 'ASSOCIACAO', label: 'Associação' },
]

const sphereOptions = [
  { value: 'MUNICIPAL', label: 'Municipal' },
  { value: 'ESTADUAL', label: 'Estadual' },
  { value: 'FEDERAL', label: 'Federal' },
]

const sphereLabels = Object.fromEntries(
  sphereOptions.map(({ value, label }) => [value, label]),
)

const initialForm = {
  title: '',
  sphere: '',
  state: '',
  city: '',
  artisticArea: '',
  registrationDeadline: '',
  financialCeiling: '',
  officialLink: '',
  acceptedLegalNatures: [],
  minimumExperienceYears: '0',
  allowedCnaes: '',
}

function getErrorMessage(error, fallback) {
  return error instanceof Error ? error.message : fallback
}

function toFormValues(fundingCall) {
  return {
    title: fundingCall.title || '',
    sphere: fundingCall.sphere || '',
    state: fundingCall.state || '',
    city: fundingCall.city || '',
    artisticArea: fundingCall.artisticArea || '',
    registrationDeadline: fundingCall.registrationDeadline || '',
    financialCeiling: fundingCall.financialCeiling ?? '',
    officialLink: fundingCall.officialLink || '',
    acceptedLegalNatures: Array.isArray(fundingCall.acceptedLegalNatures)
      ? fundingCall.acceptedLegalNatures
      : [],
    minimumExperienceYears: String(fundingCall.minimumExperienceYears ?? 0),
    allowedCnaes: Array.isArray(fundingCall.allowedCnaes)
      ? fundingCall.allowedCnaes.join(', ')
      : '',
  }
}

function getTodayDate() {
  const today = new Date()
  const month = String(today.getMonth() + 1).padStart(2, '0')
  const day = String(today.getDate()).padStart(2, '0')
  return `${today.getFullYear()}-${month}-${day}`
}

function formatDate(dateValue) {
  if (!dateValue) {
    return 'Não informado'
  }
  const date = new Date(`${dateValue}T00:00:00`)
  return Number.isNaN(date.getTime())
    ? 'Não informado'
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

function getLocation(fundingCall) {
  return (
    [fundingCall.city, fundingCall.state].filter(Boolean).join(' - ') ||
    (fundingCall.sphere === 'FEDERAL' ? 'Abrangência nacional' : 'Local não informado')
  )
}

function CuratorshipPage() {
  const [listRequest, setListRequest] = useState({
    loaded: false,
    calls: [],
    error: '',
  })
  const [editorOpen, setEditorOpen] = useState(false)
  const [editingId, setEditingId] = useState(null)
  const [form, setForm] = useState(initialForm)
  const [formError, setFormError] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [closingIds, setClosingIds] = useState(() => new Set())
  const [notice, setNotice] = useState(null)

  useEffect(() => {
    let active = true

    async function loadFundingCalls() {
      try {
        const result = await fundingCallService.getAll()
        if (!Array.isArray(result)) {
          throw new Error('A API retornou uma lista de editais inválida.')
        }

        if (active) {
          setListRequest({ loaded: true, calls: result, error: '' })
        }
      } catch (requestError) {
        if (active) {
          setListRequest({
            loaded: true,
            calls: [],
            error: getErrorMessage(
              requestError,
              'Não foi possível carregar os editais.',
            ),
          })
        }
      }
    }

    loadFundingCalls()

    return () => {
      active = false
    }
  }, [])

  const fundingCalls = listRequest.calls
  const openCount = fundingCalls.filter((fundingCall) => fundingCall.open).length
  const closedCount = fundingCalls.length - openCount

  function openCreateForm() {
    setEditingId(null)
    setForm({ ...initialForm })
    setFormError('')
    setNotice(null)
    setEditorOpen(true)
  }

  function openEditForm(fundingCall) {
    setEditingId(fundingCall.id)
    setForm(toFormValues(fundingCall))
    setFormError('')
    setNotice(null)
    setEditorOpen(true)
  }

  function closeForm() {
    setEditorOpen(false)
    setEditingId(null)
    setFormError('')
  }

  function handleChange(event) {
    const { name, value, checked, type } = event.target
    if (type === 'checkbox' && name === 'acceptedLegalNatures') {
      setForm((current) => ({
        ...current,
        acceptedLegalNatures: checked
          ? [...new Set([...current.acceptedLegalNatures, value])]
          : current.acceptedLegalNatures.filter((nature) => nature !== value),
      }))
      setFormError('')
      return
    }

    setForm((current) => ({ ...current, [name]: value }))
    setFormError('')
  }

  function validateAndBuildPayload() {
    const requiredFields = [form.title, form.sphere, form.artisticArea]
    if (requiredFields.some((value) => !value.trim())) {
      return { error: 'Preencha o título, a esfera e a área artística.' }
    }

    if (form.sphere === 'MUNICIPAL' && (!form.state.trim() || !form.city.trim())) {
      return {
        error: 'Editais municipais precisam informar estado e cidade.',
      }
    }

    if (form.sphere === 'ESTADUAL' && !form.state.trim()) {
      return { error: 'Editais estaduais precisam informar o estado.' }
    }

    if (!form.registrationDeadline) {
      return { error: 'Informe o prazo de inscrição.' }
    }
    if (form.registrationDeadline < getTodayDate()) {
      return { error: 'O prazo de inscrição não pode ser anterior à data atual.' }
    }

    const financialCeiling = Number(form.financialCeiling)
    if (!Number.isFinite(financialCeiling) || financialCeiling <= 0) {
      return { error: 'O teto financeiro deve ser maior que zero.' }
    }

    if (!/^https?:\/\/.+/i.test(form.officialLink.trim())) {
      return {
        error: 'O link oficial deve iniciar com http:// ou https://.',
      }
    }

    if (form.acceptedLegalNatures.length === 0) {
      return { error: 'Selecione ao menos uma natureza jurídica aceita.' }
    }

    const minimumExperienceYears =
      form.minimumExperienceYears === ''
        ? 0
        : Number(form.minimumExperienceYears)
    if (
      !Number.isInteger(minimumExperienceYears) ||
      minimumExperienceYears < 0
    ) {
      return {
        error: 'A experiência mínima deve ser um número inteiro igual ou maior que zero.',
      }
    }

    const allowedCnaes = form.allowedCnaes
      .split(/[,\n;]/)
      .map((cnae) => cnae.trim())
      .filter(Boolean)
    if (allowedCnaes.some((cnae) => !/\d/.test(cnae))) {
      return {
        error: 'Informe códigos CNAE válidos, separados por vírgula.',
      }
    }

    return {
      payload: {
        title: form.title.trim(),
        sphere: form.sphere,
        state:
          form.sphere === 'FEDERAL' ? null : form.state.trim() || null,
        city: form.sphere === 'MUNICIPAL' ? form.city.trim() : null,
        artisticArea: form.artisticArea.trim(),
        registrationDeadline: form.registrationDeadline,
        financialCeiling,
        officialLink: form.officialLink.trim(),
        acceptedLegalNatures: [...form.acceptedLegalNatures],
        minimumExperienceYears,
        allowedCnaes,
      },
    }
  }

  async function handleSubmit(event) {
    event.preventDefault()
    setNotice(null)
    const validation = validateAndBuildPayload()
    if (validation.error) {
      setFormError(validation.error)
      return
    }

    setFormError('')
    setSubmitting(true)
    try {
      const savedFundingCall =
        editingId === null
          ? await fundingCallService.create(validation.payload)
          : await fundingCallService.update(editingId, validation.payload)

      if (!savedFundingCall || savedFundingCall.id == null) {
        throw new Error('A API retornou um edital salvo inválido.')
      }

      setListRequest((current) => ({
        ...current,
        calls:
          editingId === null
            ? [savedFundingCall, ...current.calls]
            : current.calls.map((fundingCall) =>
                fundingCall.id === editingId ? savedFundingCall : fundingCall,
              ),
      }))
      setEditorOpen(false)
      setEditingId(null)
      setNotice({
        type: 'success',
        message:
          editingId === null
            ? 'Edital criado com sucesso.'
            : 'Edital atualizado com sucesso.',
      })
    } catch (requestError) {
      setFormError(
        getErrorMessage(requestError, 'Não foi possível salvar o edital.'),
      )
    } finally {
      setSubmitting(false)
    }
  }

  async function handleClose(fundingCall) {
    const confirmed = window.confirm(
      `Tem certeza que deseja encerrar "${fundingCall.title}"?`,
    )
    if (!confirmed) {
      return
    }

    const previousFundingCall = fundingCall
    setNotice(null)
    setClosingIds((current) => new Set(current).add(fundingCall.id))
    setListRequest((current) => ({
      ...current,
      calls: current.calls.map((item) =>
        item.id === fundingCall.id
          ? { ...item, status: 'ENCERRADO', open: false }
          : item,
      ),
    }))

    try {
      await fundingCallService.close(fundingCall.id)
      setNotice({
        type: 'success',
        message: 'Edital encerrado com sucesso.',
      })
    } catch (requestError) {
      setListRequest((current) => ({
        ...current,
        calls: current.calls.map((item) =>
          item.id === fundingCall.id ? previousFundingCall : item,
        ),
      }))
      setNotice({
        type: 'error',
        message: getErrorMessage(
          requestError,
          'Não foi possível encerrar o edital.',
        ),
      })
    } finally {
      setClosingIds((current) => {
        const next = new Set(current)
        next.delete(fundingCall.id)
        return next
      })
    }
  }

  return (
    <div className="curatorship-page">
      <Navbar />

      <main className="curatorship-content">
        <header className="curatorship-heading">
          <div className="curatorship-heading__copy">
            <p className="curatorship-eyebrow">GESTÃO DE OPORTUNIDADES</p>
            <h1>Painel de curadoria</h1>
            <p>
              Publique, atualize e acompanhe os editais disponíveis para a
              comunidade cultural.
            </p>
          </div>
          <button
            aria-busy={submitting}
            className="curatorship-primary-button"
            onClick={openCreateForm}
            type="button"
          >
            + Novo edital
          </button>

          <div className="curatorship-stats" aria-label="Resumo de editais">
            <div className="curatorship-stat">
              <span>Total carregado</span>
              <strong>{listRequest.loaded ? fundingCalls.length : '—'}</strong>
            </div>
            <div className="curatorship-stat">
              <span>Abertos</span>
              <strong>{listRequest.loaded ? openCount : '—'}</strong>
            </div>
            <div className="curatorship-stat">
              <span>Encerrados</span>
              <strong>{listRequest.loaded ? closedCount : '—'}</strong>
            </div>
          </div>
        </header>

        <p className="curatorship-api-note">
          A listagem disponível na API inclui apenas editais com status aberto e
          prazo vigente. Encerrados podem deixar de aparecer após recarregar.
        </p>

        {notice && (
          <p
            className={`curatorship-notice is-${notice.type}`}
            role={notice.type === 'error' ? 'alert' : 'status'}
          >
            {notice.message}
          </p>
        )}

        {editorOpen && (
          <section className="curatorship-editor" aria-labelledby="editor-title">
            <div className="curatorship-editor__heading">
              <div>
                <p className="curatorship-eyebrow">
                  {editingId === null ? 'NOVO REGISTRO' : `EDITAL #${editingId}`}
                </p>
                <h2 id="editor-title">
                  {editingId === null ? 'Cadastrar edital' : 'Editar edital'}
                </h2>
              </div>
              <button
                aria-label="Fechar formulário"
                className="curatorship-icon-button"
                onClick={closeForm}
                type="button"
              >
                Fechar
              </button>
            </div>

            <form className="curatorship-form" onSubmit={handleSubmit}>
              <div className="curatorship-form-grid">
                <label className="curatorship-field field-span-2" htmlFor="call-title">
                  <span>Título do edital</span>
                  <input
                    id="call-title"
                    name="title"
                    onChange={handleChange}
                    required
                    value={form.title}
                  />
                </label>

                <label className="curatorship-field" htmlFor="call-sphere">
                  <span>Esfera</span>
                  <select
                    id="call-sphere"
                    name="sphere"
                    onChange={handleChange}
                    required
                    value={form.sphere}
                  >
                    <option value="">Selecione</option>
                    {sphereOptions.map(({ value, label }) => (
                      <option key={value} value={value}>
                        {label}
                      </option>
                    ))}
                  </select>
                </label>

                {form.sphere !== 'FEDERAL' && (
                  <label className="curatorship-field" htmlFor="call-state">
                    <span>Estado/UF{form.sphere ? ' *' : ''}</span>
                    <input
                      id="call-state"
                      name="state"
                      onChange={handleChange}
                      required={form.sphere === 'MUNICIPAL' || form.sphere === 'ESTADUAL'}
                      value={form.state}
                    />
                  </label>
                )}

                {form.sphere === 'MUNICIPAL' && (
                  <label className="curatorship-field" htmlFor="call-city">
                    <span>Município *</span>
                    <input
                      id="call-city"
                      name="city"
                      onChange={handleChange}
                      required
                      value={form.city}
                    />
                  </label>
                )}

                <label className="curatorship-field" htmlFor="call-area">
                  <span>Área artística</span>
                  <input
                    id="call-area"
                    name="artisticArea"
                    onChange={handleChange}
                    required
                    value={form.artisticArea}
                  />
                </label>

                <label className="curatorship-field" htmlFor="call-deadline">
                  <span>Prazo de inscrição</span>
                  <input
                    id="call-deadline"
                    min={getTodayDate()}
                    name="registrationDeadline"
                    onChange={handleChange}
                    required
                    type="date"
                    value={form.registrationDeadline}
                  />
                </label>

                <label className="curatorship-field" htmlFor="call-ceiling">
                  <span>Teto financeiro (R$)</span>
                  <input
                    id="call-ceiling"
                    min="0.01"
                    name="financialCeiling"
                    onChange={handleChange}
                    required
                    step="any"
                    type="number"
                    value={form.financialCeiling}
                  />
                </label>

                <label className="curatorship-field field-span-2" htmlFor="call-link">
                  <span>Link oficial</span>
                  <input
                    id="call-link"
                    name="officialLink"
                    onChange={handleChange}
                    placeholder="https://..."
                    required
                    type="text"
                    value={form.officialLink}
                  />
                </label>

                <fieldset className="curatorship-fieldset field-span-2">
                  <legend>Naturezas jurídicas aceitas</legend>
                  <div className="curatorship-options">
                    {legalNatureOptions.map(({ value, label }) => (
                      <label className="curatorship-checkbox" key={value}>
                        <input
                          checked={form.acceptedLegalNatures.includes(value)}
                          name="acceptedLegalNatures"
                          onChange={handleChange}
                          type="checkbox"
                          value={value}
                        />
                        <span>{label}</span>
                      </label>
                    ))}
                  </div>
                </fieldset>

                <label className="curatorship-field" htmlFor="call-experience">
                  <span>Experiência mínima (anos)</span>
                  <input
                    id="call-experience"
                    min="0"
                    name="minimumExperienceYears"
                    onChange={handleChange}
                    step="1"
                    type="number"
                    value={form.minimumExperienceYears}
                  />
                </label>

                <label className="curatorship-field" htmlFor="call-cnaes">
                  <span>CNAEs permitidos (opcional)</span>
                  <textarea
                    id="call-cnaes"
                    name="allowedCnaes"
                    onChange={handleChange}
                    placeholder="Separe por vírgula"
                    rows="2"
                    value={form.allowedCnaes}
                  />
                </label>
              </div>

              {formError && (
                <p className="curatorship-form-error" role="alert">
                  {formError}
                </p>
              )}

              <div className="curatorship-form__actions">
                <button
                  className="curatorship-secondary-button"
                  disabled={submitting}
                  onClick={closeForm}
                  type="button"
                >
                  Cancelar
                </button>
                <button
                  className="curatorship-primary-button"
                  disabled={submitting}
                  type="submit"
                >
                  {submitting
                    ? 'Salvando...'
                    : editingId === null
                      ? 'Criar edital'
                      : 'Salvar alterações'}
                </button>
              </div>
            </form>
          </section>
        )}

        {listRequest.error && (
          <p className="curatorship-list-message is-error" role="alert">
            {listRequest.error}
          </p>
        )}

        {!listRequest.loaded && (
          <LoadingState className="curatorship-list-message">
            Carregando editais...
          </LoadingState>
        )}

        {listRequest.loaded &&
          !listRequest.error &&
          fundingCalls.length === 0 && (
            <div className="curatorship-empty">
              <h2>Nenhum edital retornado</h2>
              <p>
                Cadastre um edital para começar a disponibilizar oportunidades
                para a comunidade cultural.
              </p>
              <button
                className="curatorship-primary-button"
                onClick={openCreateForm}
                type="button"
              >
                + Novo edital
              </button>
            </div>
          )}

        {fundingCalls.length > 0 && (
          <section className="curatorship-list" aria-label="Editais cadastrados">
            {fundingCalls.map((fundingCall) => {
              const isClosing = closingIds.has(fundingCall.id)
              const canClose = Boolean(fundingCall.open) || isClosing
              const canEdit = fundingCall.status !== 'ENCERRADO'

              return (
                <article className="curatorship-call" key={fundingCall.id}>
                  <div className="curatorship-call__main">
                    <div className="curatorship-call__tags">
                      <span
                        className={`curatorship-status ${fundingCall.open ? 'is-open' : 'is-closed'}`}
                      >
                        {fundingCall.open ? 'Aberto' : 'Encerrado'}
                      </span>
                      <span className="curatorship-call__sphere">
                        {sphereLabels[fundingCall.sphere] || fundingCall.sphere}
                      </span>
                    </div>
                    <h2>{fundingCall.title}</h2>
                    <p className="curatorship-call__location">
                      {fundingCall.artisticArea} · {getLocation(fundingCall)}
                    </p>
                    <dl className="curatorship-call__details">
                      <div>
                        <dt>Prazo</dt>
                        <dd>{formatDate(fundingCall.registrationDeadline)}</dd>
                      </div>
                      <div>
                        <dt>Valor máximo</dt>
                        <dd>{formatCurrency(fundingCall.financialCeiling)}</dd>
                      </div>
                    </dl>
                  </div>

                  <div className="curatorship-call__actions">
                    {canEdit && (
                      <button
                        className="curatorship-secondary-button"
                        disabled={isClosing}
                        onClick={() => openEditForm(fundingCall)}
                        type="button"
                      >
                        Editar
                      </button>
                    )}
                    {canClose && (
                      <button
                        aria-busy={isClosing}
                        className="curatorship-danger-button"
                        disabled={isClosing}
                        onClick={() => handleClose(fundingCall)}
                        type="button"
                      >
                        {isClosing ? 'Encerrando...' : 'Encerrar edital'}
                      </button>
                    )}
                  </div>
                </article>
              )
            })}
          </section>
        )}
      </main>
      <Footer />
    </div>
  )
}

export default CuratorshipPage
