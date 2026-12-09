import { Link, NavLink } from 'react-router-dom'
import logo from '../assets/logo-cultmatch.png'
import { useAuth } from '../contexts/useAuth.js'
import './Navbar.css'

function Navbar() {
  const { user, isAuthenticated, isProponent, isCurator, loading, logout } = useAuth()

  return (
    <header className="site-navbar">
      <div className="site-navbar__inner">
        <Link className="site-navbar__brand" to="/" aria-label="CultMatch - Editais">
          <img src={logo} alt="" />
          <span>CultMatch</span>
        </Link>

        <nav className="site-navbar__links" aria-label="Navegação principal">
          <NavLink className="site-navbar__link" end to="/">
            Editais
          </NavLink>
          {isProponent && (
            <NavLink className="site-navbar__link" to="/meus-matches">
              Meus Matches
            </NavLink>
          )}
          {isProponent && (
            <NavLink className="site-navbar__link" to="/perfil">
              Meu perfil
            </NavLink>
          )}
          {isCurator && (
            <NavLink className="site-navbar__link" to="/curadoria">
              Curadoria
            </NavLink>
          )}
        </nav>

        <div className="site-navbar__account">
          {loading ? (
            <span className="site-navbar__session-loading" role="status">
              Verificando sessão...
            </span>
          ) : isAuthenticated ? (
            <>
              <span className="site-navbar__user" title={user.email}>
                {user.name || user.email}
              </span>
              <button
                className="site-navbar__button"
                onClick={logout}
                type="button"
              >
                Sair
              </button>
            </>
          ) : (
            <Link className="site-navbar__button" to="/login">
              Entrar
            </Link>
          )}
        </div>
      </div>
    </header>
  )
}

export default Navbar
