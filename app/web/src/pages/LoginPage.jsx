import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import Footer from '../components/Footer.jsx'
import logo from '../assets/logo-cultmatch.png'
import { useAuth } from '../contexts/useAuth.js'
import '../styles/AuthPages.css'
import './LoginPage.css'

function LoginPage() {
  const { login, sessionError } = useAuth()
  const location = useLocation()
  const navigate = useNavigate()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  async function handleSubmit(event) {
    event.preventDefault()
    setError('')
    setSubmitting(true)

    try {
      const user = await login({ email: email.trim(), password })
      const destination =
        location.state?.from ??
        (user.role === 'CURATOR' ? '/curadoria' : '/meus-matches')
      navigate(destination, { replace: true })
    } catch (requestError) {
      setError(
        requestError instanceof Error
          ? requestError.message
          : 'Não foi possível entrar. Tente novamente.',
      )
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <div className="auth-page auth-page--login">
      <main className="auth-shell">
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
            <p className="auth-eyebrow">CULTURA EM MOVIMENTO</p>
            <h1>O próximo passo do seu projeto começa aqui.</h1>
            <p>
              Encontre oportunidades que conectam boas ideias a quem acredita
              nelas.
            </p>
          </div>

          <Link className="auth-back-link" to="/">
            Voltar à vitrine
          </Link>
        </aside>

        <section className="auth-content" aria-labelledby="login-title">
          <div className="auth-form-wrap">
            <p className="auth-eyebrow">BEM-VINDO DE VOLTA</p>
            <h2 id="login-title">Entre na sua conta</h2>
            <p className="auth-intro">
              Acesse editais e oportunidades para a sua jornada cultural.
            </p>

            {location.state?.message ? (
              <p className="auth-notice" role="status">
                {location.state.message}
              </p>
            ) : sessionError ? (
              <p className="auth-error" role="alert">
                {sessionError}
              </p>
            ) : null}

            <form className="auth-form" onSubmit={handleSubmit}>
              <label className="auth-field" htmlFor="login-email">
                <span>E-mail</span>
                <input
                  autoComplete="email"
                  id="login-email"
                  name="email"
                  onChange={(event) => setEmail(event.target.value)}
                  placeholder="voce@exemplo.com"
                  required
                  type="email"
                  value={email}
                />
              </label>

              <label className="auth-field" htmlFor="login-password">
                <span>Senha</span>
                <input
                  autoComplete="current-password"
                  id="login-password"
                  name="password"
                  onChange={(event) => setPassword(event.target.value)}
                  placeholder="Sua senha"
                  required
                  type="password"
                  value={password}
                />
              </label>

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
                {submitting ? 'Entrando...' : 'Entrar'}
              </button>
            </form>

            <p className="auth-switch">
              Ainda não tem conta? <Link to="/register">Criar conta</Link>
            </p>
          </div>
        </section>
      </main>
      <Footer />
    </div>
  )
}

export default LoginPage
