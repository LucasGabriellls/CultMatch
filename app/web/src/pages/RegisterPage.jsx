import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import Footer from '../components/Footer.jsx'
import logo from '../assets/logo-cultmatch.png'
import { useAuth } from '../contexts/useAuth.js'
import '../styles/AuthPages.css'
import './RegisterPage.css'

const initialForm = {
  email: '',
  password: '',
  name: '',
  legalNature: '',
  document: '',
  state: '',
  city: '',
  artisticArea: '',
  experienceYears: '',
  cnaes: '',
}

function RegisterPage() {
  const { register, sessionError } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState(initialForm)
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  function handleChange(event) {
    const { name, value } = event.target
    setForm((current) => ({ ...current, [name]: value }))
  }

  async function handleSubmit(event) {
    event.preventDefault()
    setError('')

    const requiredValues = [
      form.email,
      form.password,
      form.name,
      form.legalNature,
      form.document,
      form.state,
      form.city,
      form.artisticArea,
    ]

    if (requiredValues.some((value) => !value.trim())) {
      setError('Preencha todos os campos obrigatórios.')
      return
    }

    if (form.password.length < 6) {
      setError('A senha deve ter pelo menos 6 caracteres.')
      return
    }

    if (
      form.experienceYears !== '' &&
      (!Number.isInteger(Number(form.experienceYears)) ||
        Number(form.experienceYears) < 0)
    ) {
      setError('A experiência deve ser um número inteiro igual ou maior que zero.')
      return
    }

    const payload = {
      email: form.email.trim(),
      password: form.password,
      proponent: {
        name: form.name.trim(),
        legalNature: form.legalNature,
        document: form.document.trim(),
        state: form.state.trim(),
        city: form.city.trim(),
        artisticArea: form.artisticArea.trim(),
        ...(form.experienceYears !== '' && {
          experienceYears: Number(form.experienceYears),
        }),
        ...(form.cnaes.trim() && {
          cnaes: form.cnaes
            .split(',')
            .map((cnae) => cnae.trim())
            .filter(Boolean),
        }),
      },
    }

    setSubmitting(true)
    try {
      const response = await register(payload)
      if (response?.token) {
        navigate('/meus-matches', { replace: true })
      } else {
        navigate('/login', {
          replace: true,
          state: { message: 'Cadastro realizado. Entre com seu e-mail e senha.' },
        })
      }
    } catch (requestError) {
      setError(
        requestError instanceof Error
          ? requestError.message
          : 'Não foi possível concluir o cadastro. Tente novamente.',
      )
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <div className="auth-page">
      <main className="auth-shell auth-shell--register">
        <aside className="auth-editorial">
          <div className="auth-shapes" aria-hidden="true">
            <span className="auth-shape auth-shape--orange" />
            <span className="auth-shape auth-shape--sage" />
            <span className="auth-shape auth-shape--terracotta" />
            <span className="auth-shape auth-shape--cobalt" />
          </div>

          <Link className="auth-brand" to="/" aria-label="CultMatch, voltar à vitrine">
            <img className="auth-brand__mark" src={logo} alt="" />
            <span>CultMatch</span>
          </Link>

          <div className="auth-editorial__copy">
            <p className="auth-eyebrow">PARA QUEM FAZ A CULTURA</p>
            <h1>Seu trabalho merece encontrar novas oportunidades.</h1>
            <p>
              Crie seu perfil de proponente e encontre editais que combinam
              com o seu projeto.
            </p>
          </div>

          <Link className="auth-back-link" to="/">
            Voltar à vitrine
          </Link>
        </aside>

        <section className="auth-content" aria-labelledby="register-title">
          <div className="auth-form-wrap">
            <p className="auth-eyebrow">CADASTRO DE PROPONENTE</p>
            <h2 id="register-title">Crie sua conta</h2>
            <p className="auth-intro">
              Conte um pouco sobre você e sua atuação cultural.
            </p>

            {sessionError && (
              <p className="auth-error" role="alert">
                {sessionError}
              </p>
            )}

            <form className="auth-form register-form" onSubmit={handleSubmit}>
              <div className="auth-form-grid">
                <label className="auth-field auth-field--full" htmlFor="register-name">
                  <span>Nome completo ou nome da organização</span>
                  <input
                    autoComplete="name"
                    id="register-name"
                    name="name"
                    onChange={handleChange}
                    required
                    value={form.name}
                  />
                </label>

                <label className="auth-field" htmlFor="register-email">
                  <span>E-mail</span>
                  <input
                    autoComplete="email"
                    id="register-email"
                    name="email"
                    onChange={handleChange}
                    required
                    type="email"
                    value={form.email}
                  />
                </label>

                <label className="auth-field" htmlFor="register-password">
                  <span>Senha</span>
                  <input
                    autoComplete="new-password"
                    id="register-password"
                    minLength={6}
                    name="password"
                    onChange={handleChange}
                    required
                    type="password"
                    value={form.password}
                  />
                </label>

                <label className="auth-field" htmlFor="register-legal-nature">
                  <span>Natureza jurídica</span>
                  <select
                    id="register-legal-nature"
                    name="legalNature"
                    onChange={handleChange}
                    required
                    value={form.legalNature}
                  >
                    <option value="">Selecione</option>
                    <option value="PESSOA_FISICA">Pessoa física</option>
                    <option value="MEI">MEI</option>
                    <option value="ASSOCIACAO">Associação</option>
                  </select>
                </label>

                <label className="auth-field" htmlFor="register-document">
                  <span>CPF ou CNPJ</span>
                  <input
                    id="register-document"
                    name="document"
                    onChange={handleChange}
                    required
                    value={form.document}
                  />
                </label>

                <label className="auth-field" htmlFor="register-state">
                  <span>Estado</span>
                  <input
                    autoComplete="address-level1"
                    id="register-state"
                    name="state"
                    onChange={handleChange}
                    required
                    value={form.state}
                  />
                </label>

                <label className="auth-field" htmlFor="register-city">
                  <span>Cidade</span>
                  <input
                    autoComplete="address-level2"
                    id="register-city"
                    name="city"
                    onChange={handleChange}
                    required
                    value={form.city}
                  />
                </label>

                <label className="auth-field auth-field--full" htmlFor="register-artistic-area">
                  <span>Área artística</span>
                  <input
                    id="register-artistic-area"
                    name="artisticArea"
                    onChange={handleChange}
                    placeholder="Ex.: Música, teatro, audiovisual"
                    required
                    value={form.artisticArea}
                  />
                </label>

                <label className="auth-field" htmlFor="register-experience">
                  <span>Anos de experiência <small>(opcional)</small></span>
                  <input
                    id="register-experience"
                    min="0"
                    name="experienceYears"
                    onChange={handleChange}
                    step="1"
                    type="number"
                    value={form.experienceYears}
                  />
                </label>

                <label className="auth-field" htmlFor="register-cnaes">
                  <span>CNAEs <small>(opcional)</small></span>
                  <input
                    id="register-cnaes"
                    name="cnaes"
                    onChange={handleChange}
                    placeholder="Separe por vírgula"
                    value={form.cnaes}
                  />
                </label>
              </div>

              {error && (
                <p className="auth-error" role="alert">
                  {error}
                </p>
              )}

              <button
                aria-busy={submitting}
                className="auth-submit"
                disabled={submitting}
                type="submit"
              >
                {submitting ? 'Criando conta...' : 'Criar conta'}
              </button>
            </form>

            <p className="auth-switch">
              Já tem uma conta? <Link to="/login">Entrar</Link>
            </p>
          </div>
        </section>
      </main>
      <Footer />
    </div>
  )
}

export default RegisterPage
