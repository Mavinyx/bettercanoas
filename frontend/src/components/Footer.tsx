import { Link } from "react-router-dom";
import logo from "../assets/logo.png";

export default function Footer() {
  return (
    <footer className="site-footer">
      <div className="site-footer__inner">
        <p className="site-footer__tagline">
          Iniciativa de orientação e conscientização sustentável para Canoas / RS
        </p>

        <Link
          to="/"
          className="site-brand site-footer__brand"
          aria-label="Better Canoas — ir para a página inicial"
        >
          <img src={logo} alt="" />
          <span>Better Canoas</span>
        </Link>
      </div>
    </footer>
  );
}
