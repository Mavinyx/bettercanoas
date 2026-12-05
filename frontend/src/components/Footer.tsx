import { Link } from "react-router-dom";

export default function Footer() {
  return (
    <footer className="site-footer">
      <div className="site-footer__inner">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-6">
          <p className="text-xs text-[#a99f91]">
            © {new Date().getFullYear()} BetterCanoas — Guia de Descarte e Coleta Seletiva.
          </p>

          <div className="flex flex-wrap items-center gap-4">
            <span className="text-sm font-medium text-[#e9e4d9]">
              Viu descarte irregular no seu bairro?
            </span>
            <Link
              to="/denuncia"
              className="inline-flex items-center gap-2.5 rounded-full bg-[#faf8f3] px-5 py-2.5 text-sm font-bold text-[#241d18] transition-colors hover:bg-[#dfdec8]"
            >
              <span>Denunciar agora</span>
              <i className="fa-solid fa-arrow-right text-xs text-[#5e642c]" aria-hidden="true" />
            </Link>
          </div>
        </div>

        <div className="site-footer__wordmark" aria-hidden="true">
          BETTER CANOAS
        </div>
      </div>
    </footer>
  );
}
