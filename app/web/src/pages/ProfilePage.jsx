import { useEffect, useState } from 'react'
import Footer from '../components/Footer.jsx'
import LoadingState from '../components/LoadingState.jsx'
import Navbar from '../components/Navbar.jsx'
import { useAuth } from '../contexts/useAuth.js'
import proponentService from '../services/proponentService.js'
import './ProfilePage.css'

const initialForm = {
  name: '',
  legalNature: '',
  document: '',
  state: '',
  city: '',
  artisticArea: '',
  experienceYears: '',
  cnaes: '',
}

const guideByLegalNature = {
  PESSOA_FISICA: {
    name: 'Pessoa Física',
    documents: [
      'CPF regular e documento oficial de identificação.',
      'Comprovante de residência, quando solicitado pelo edital.',
      'Portfólio, currículo cultural e comprovantes de atuação.',
      'Dados de conta bancária em seu nome, se exigidos para o pagamento.',
      'Certidões e declarações específicas indicadas no edital.',
    ],
  },
  MEI: {
    name: 'MEI',
    documents: [
      'Certificado da Condição de Microempreendedor Individual (CCMEI) atualizado.',
      'Comprovante de inscrição e situação cadastral do CNPJ.',
      'CNAE compatível com a atividade cultural e com o objeto do edital.',
      'Comprovantes de regularidade fiscal e declarações exigidos no edital.',
      'Portfólio e dados bancários da empresa, quando solicitados.',
    ],
  },
  ASSOCIACAO: {
    name: 'Associação',
    documents: [
      'Comprovante de inscrição e situação cadastral do CNPJ.',
      'Estatuto social registrado e ata vigente de eleição da diretoria.',
      'Documento de identificação de quem representa a associação.',
      'Comprovantes de regularidade fiscal e trabalhista, se exigidos.',
      'Portfólio institucional e dados bancários vinculados à associação.',
    ],
  },
}

const regularizationSteps = [
  'Confira quem pode participar, os prazos e os documentos obrigatórios em cada edital.',
  'Verifique a validade das certidões e se os dados cadastrais estão atualizados.',
  'Organize portfólio, orçamento, cronograma e declarações antes de iniciar a inscrição.',
  'Envie a proposta pelo canal indicado e guarde o protocolo de inscrição.',
]

function toFormValues(profile) {
  return {
    name: profile.name || '',
    legalNature: profile.legalNature || '',
    document: profile.document || '',
    state: profile.state || '',
    city: profile.city || '',
    artisticArea: profile.artisticArea || '',
    experienceYears: profile.experienceYears ?? '',
    cnaes: Array.isArray(profile.cnaes) ? profile.cnaes.join(', ') : '',
  }
}

function getErrorMessage(error, fallback) {
  return error instanceof Error ? error.message : fallback
}

function ProfilePage() {
  const { user } = useAuth()
  const proponentId = user?.proponentId
  const hasProponentId = proponentId !== null && proponentId !== undefined
  const [request, setRequest] = useState({
    id: null,
    profile: null,
    error: '',
  })
  const [form, setForm] = useState(initialForm)
  const [saving, setSaving] = useState(false)
  const [feedback, setFeedback] = useState(null)

  const loading = hasProponentId && request.id !== proponentId
  const profile = request.id === proponentId ? request.profile : null
  const loadError = hasProponentId
    ? request.id === proponentId
      ? request.error
      : ''
    : 'Esta conta não possui um perfil de proponente associado.'

  useEffect(() => {
    let active = true

    if (!hasProponentId) {
      return () => {
        active = false
      }
    }

    async function loadProfile() {
      try {
        const result = await proponentService.getById(proponentId)
        if (!result || typeof result !== 'object') {
          throw new Error('A API retornou um perfil inválido.')
        }

        if (active) {
          setRequest({ id: proponentId, profile: result, error: '' })
          setForm(toFormValues(result))
        }
      } catch (requestError) {
        if (active) {
          setRequest({
            id: proponentId,
            profile: null,
            error: getErrorMessage(
              requestError,
              'Não foi possível carregar o perfil do proponente.',
            ),
          })
        }
      }
    }

    loadProfile()

    return () => {
      active = false
    }
  }, [hasProponentId, proponentId])

  function handleChange(event) {
    const { name, value } = event.target
    const nextValue =
      name === 'state'
        ? value.toUpperCase().replace(/[^A-Z]/g, '').slice(0, 2)
        : value

    setForm((current) => ({ ...current, [name]: nextValue }))
    setFeedback(null)
  }

  async function handleSubmit(event) {
    event.preventDefault()
    setFeedback(null)

    const requiredValues = [
      form.name,
      form.legalNature,
      form.document,
      form.state,
      form.city,
      form.artisticArea,
    ]

    if (requiredValues.some((value) => !value.trim())) {
      setFeedback({
        type: 'error',
        message: 'Preencha todos os campos obrigatórios.',
      })
      return
    }

    if (!/^[A-Z]{2}$/.test(form.state)) {
      setFeedback({
        type: 'error',
        message: 'Informe a UF com duas letras, por exemplo, AL.',
      })
      return
    }

    const documentDigits = form.document.replace(/\D/g, '')
    const expectedDocumentLength =
      form.legalNature === 'PESSOA_FISICA' ? 11 : 14
    if (documentDigits.length !== expectedDocumentLength) {
      setFeedback({
        type: 'error',
        message:
          form.legalNature === 'PESSOA_FISICA'
            ? 'Informe os 11 dígitos do CPF.'
            : 'Informe os 14 dígitos do CNPJ.',
      })
      return
    }

    if (
      form.experienceYears !== '' &&
      (!Number.isInteger(Number(form.experienceYears)) ||
        Number(form.experienceYears) < 0)
    ) {
      setFeedback({
        type: 'error',
        message: 'A experiência deve ser um número inteiro igual ou maior que zero.',
      })
      return
    }

    const cnaes = form.cnaes
      .split(/[,\n;]/)
      .map((cnae) => cnae.trim())
      .filter(Boolean)

    if (cnaes.some((cnae) => !/\d/.test(cnae))) {
      setFeedback({
        type: 'error',
        message: 'Informe códigos CNAE válidos, separados por vírgula.',
      })
      return
    }

    if (form.legalNature !== 'PESSOA_FISICA' && cnaes.length === 0) {
      setFeedback({
        type: 'error',
        message: 'Informe ao menos um CNAE para MEI ou Associação.',
      })
      return
    }

    const payload = {
      name: form.name.trim(),
      legalNature: form.legalNature,
      document: documentDigits,
      state: form.state,
      city: form.city.trim(),
      artisticArea: form.artisticArea.trim(),
      experienceYears:
        form.experienceYears === '' ? null : Number(form.experienceYears),
      cnaes,
    }

    setSaving(true)
    try {
      const updatedProfile = await proponentService.update(proponentId, payload)
      if (!updatedProfile || typeof updatedProfile !== 'object') {
        throw new Error('A API retornou um perfil atualizado inválido.')
      }

      setRequest({ id: proponentId, profile: updatedProfile, error: '' })
      setForm(toFormValues(updatedProfile))
      setFeedback({
        type: 'success',
        message: 'Perfil atualizado com sucesso',
      })
    } catch (requestError) {
      setFeedback({
        type: 'error',
        message: getErrorMessage(
          requestError,
          'Não foi possível atualizar o perfil.',
        ),
      })
    } finally {
      setSaving(false)
    }
  }

  const selectedGuide = guideByLegalNature[form.legalNature]

  return (
    <div className="profile-page">
      <Navbar />

      <main className="profile-content">
        <header className="profile-heading">
          <div>
            <p className="profile-eyebrow">SUA PRESENÇA CULTURAL</p>
            <h1>Meu perfil</h1>
            <p>Revise seus dados para encontrar oportunidades que combinam com você.</p>
          </div>
          {profile && (
            <span className="profile-id">
              Perfil #{profile.id}
            </span>
          )}
        </header>

        {loading && (
          <LoadingState className="profile-message">
            Carregando perfil...
          </LoadingState>
        )}

        {!loading && loadError && (
          <p className="profile-message is-error" role="alert">
            {loadError}
          </p>
        )}

        {!loading && !loadError && profile && (
          <div className="profile-layout">
            <form className="profile-form" onSubmit={handleSubmit}>
              <section className="profile-card">
                <div className="profile-card__heading">
                  <div>
                    <p className="profile-card__eyebrow">01 / IDENTIFICAÇÃO</p>
                    <h2>Dados do proponente</h2>
                  </div>
                </div>

                <label className="profile-field profile-field--full" htmlFor="profile-email">
                  <span>E-mail da conta</span>
                  <input
                    autoComplete="email"
                    id="profile-email"
                    readOnly
                    type="email"
                    value={user?.email || ''}
                  />
                </label>

                <div className="profile-form-grid">
                  <label className="profile-field" htmlFor="profile-name">
                    <span>
                      {form.legalNature === 'PESSOA_FISICA'
                        ? 'Nome completo'
                        : 'Nome ou razão social'}
                    </span>
                    <input
                      autoComplete="name"
                      id="profile-name"
                      name="name"
                      onChange={handleChange}
                      required
                      value={form.name}
                    />
                  </label>

                  <label className="profile-field" htmlFor="profile-legal-nature">
                    <span>Natureza jurídica</span>
                    <select
                      id="profile-legal-nature"
                      name="legalNature"
                      onChange={handleChange}
                      required
                      value={form.legalNature}
                    >
                      <option value="">Selecione</option>
                      <option value="PESSOA_FISICA">Pessoa Física</option>
                      <option value="MEI">MEI</option>
                      <option value="ASSOCIACAO">Associação</option>
                    </select>
                  </label>

                  <label className="profile-field profile-field--full" htmlFor="profile-document">
                    <span>
                      {form.legalNature === 'PESSOA_FISICA' ? 'CPF' : 'CNPJ'}
                    </span>
                    <input
                      autoComplete="off"
                      id="profile-document"
                      inputMode="numeric"
                      name="document"
                      onChange={handleChange}
                      required
                      value={form.document}
                    />
                  </label>
                </div>
              </section>

              <section className="profile-card">
                <div className="profile-card__heading">
                  <div>
                    <p className="profile-card__eyebrow">02 / ATUAÇÃO</p>
                    <h2>Perfil cultural</h2>
                  </div>
                </div>

                <div className="profile-form-grid">
                  <label className="profile-field profile-field--full" htmlFor="profile-area">
                    <span>Área artística</span>
                    <input
                      id="profile-area"
                      name="artisticArea"
                      onChange={handleChange}
                      required
                      value={form.artisticArea}
                    />
                  </label>

                  <label className="profile-field" htmlFor="profile-experience">
                    <span>Tempo de experiência (anos)</span>
                    <input
                      id="profile-experience"
                      min="0"
                      name="experienceYears"
                      onChange={handleChange}
                      step="1"
                      type="number"
                      value={form.experienceYears}
                    />
                  </label>

                  <label className="profile-field" htmlFor="profile-cnaes">
                    <span>CNAEs</span>
                    <textarea
                      id="profile-cnaes"
                      name="cnaes"
                      onChange={handleChange}
                      placeholder="Separe os códigos por vírgula"
                      rows="2"
                      value={form.cnaes}
                    />
                  </label>
                </div>
              </section>

              <section className="profile-card">
                <div className="profile-card__heading">
                  <div>
                    <p className="profile-card__eyebrow">03 / LOCALIZAÇÃO</p>
                    <h2>Onde você atua</h2>
                  </div>
                </div>

                <div className="profile-form-grid">
                  <label className="profile-field" htmlFor="profile-city">
                    <span>Município</span>
                    <input
                      autoComplete="address-level2"
                      id="profile-city"
                      name="city"
                      onChange={handleChange}
                      required
                      value={form.city}
                    />
                  </label>

                  <label className="profile-field" htmlFor="profile-state">
                    <span>UF</span>
                    <input
                      autoComplete="address-level1"
                      id="profile-state"
                      maxLength="2"
                      name="state"
                      onChange={handleChange}
                      required
                      value={form.state}
                    />
                  </label>
                </div>
              </section>

              {feedback && (
                <p
                  className={`profile-feedback is-${feedback.type}`}
                  role={feedback.type === 'error' ? 'alert' : 'status'}
                >
                  {feedback.message}
                </p>
              )}

              <button
                aria-busy={saving}
                className="profile-submit"
                disabled={saving}
                type="submit"
              >
                {saving ? 'Salvando...' : 'Salvar alterações'}
              </button>
            </form>

            <aside className="regularization-guide">
              <p className="profile-card__eyebrow">GUIA PRÁTICO</p>
              <h2>Regularização cultural</h2>
              <p className="regularization-guide__intro">
                {selectedGuide
                  ? `Checklist indicativo para ${selectedGuide.name}.`
                  : 'Selecione sua natureza jurídica para ver um checklist direcionado.'}
              </p>

              {selectedGuide && (
                <>
                  <h3>Documentos para organizar</h3>
                  <ul>
                    {selectedGuide.documents.map((document) => (
                      <li key={document}>{document}</li>
                    ))}
                  </ul>
                </>
              )}

              <h3>Passos recomendados</h3>
              <ol>
                {regularizationSteps.map((step) => (
                  <li key={step}>{step}</li>
                ))}
              </ol>

              <p className="regularization-guide__note">
                As exigências variam entre editais municipais, estaduais e
                federais. Este guia é informativo: confirme documentos, prazos
                e regras diretamente no edital e nos canais oficiais.
              </p>
            </aside>
          </div>
        )}
      </main>
      <Footer />
    </div>
  )
}

export default ProfilePage
