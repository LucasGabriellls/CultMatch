import { Link } from 'react-router-dom'
import './Footer.css'

const currentYear = new Date().getFullYear()

function Footer() {
  return (
    <footer className="site-footer" aria-label="Rodapé institucional">
      <div className="site-footer__inner">
        <Link className="site-footer__brand" to="/">
          CultMatch
        </Link>
        <p>Conectando projetos culturais a novas oportunidades.</p>
        <span>© {currentYear} CultMatch</span>
      </div>
    </footer>
  )
}

export default Footer
