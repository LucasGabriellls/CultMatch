import { Link } from 'react-router-dom'
import logo from '../assets/logo-cultmatch.png'
import './Footer.css'

function Footer() {
  return (
    <footer className="site-footer" aria-label="Rodapé institucional">
      <div className="site-footer__main">
        <div className="site-footer__content">
          <div className="site-footer__institution-card">
            <Link
              className="site-footer__institution site-footer__institution--brand"
              to="/"
            >
              <img src={logo} alt="Logo do arco CultMatch" />
              <span>
                <small>Plataforma</small>
                <strong>CultMatch</strong>
              </span>
            </Link>
            <div className="site-footer__institution">
              <small>Política pública de cultura</small>
              <strong>Política Nacional Aldir Blanc de Fomento à Cultura</strong>
            </div>
            <div className="site-footer__institution">
              <small>Instituição de ensino</small>
              <strong>IFAL — Instituto Federal de Alagoas</strong>
            </div>
          </div>

          <div className="site-footer__columns">
            <section className="site-footer__column">
              <h2>CultMatch</h2>
              <p>
                Plataforma de conexão entre proponentes culturais e editais de
                fomento em Alagoas e no Brasil.
              </p>
            </section>

            <nav className="site-footer__column" aria-label="Informações">
              <h2>INFORMAÇÕES</h2>
              <ul>
                <li>
                  <Link to="/">Editais abertos</Link>
                </li>
                <li>
                  <Link to="/register">Criar conta de proponente</Link>
                </li>
                <li>
                  <Link to="/login">Acesso Curadoria</Link>
                </li>
              </ul>
            </nav>

            <nav className="site-footer__column" aria-label="Ajuda">
              <h2>AJUDA</h2>
              <ul>
                <li>
                  <Link to="/perfil">Guia de Regularização</Link>
                </li>
                <li>
                  <Link to="/meus-matches">Meus Matches</Link>
                </li>
                <li>
                  <Link to="/">Orientações para participar de editais</Link>
                </li>
              </ul>
            </nav>

            <section className="site-footer__column">
              <h2>ACESSO RÁPIDO</h2>
              <p>
                Proponentes e curadores: acompanhem os prazos e consultem os
                editais vigentes para organizar inscrições e atualizações.
              </p>
              <div className="site-footer__quick-links">
                <Link to="/meus-matches">Ver meus matches</Link>
                <Link to="/curadoria">Acessar curadoria</Link>
              </div>
            </section>
          </div>
        </div>
      </div>

      <div className="site-footer__bottom">
        <p>CultMatch — Conexão Cultural e Fomento • Desenvolvido no IFAL</p>
      </div>
    </footer>
  )
}

export default Footer
