import { Link } from "react-router-dom";

export default function NotFoundPage() {
  return (
    <main className="mx-auto flex min-h-[65vh] w-full max-w-3xl flex-col items-center justify-center px-4 py-16 text-center">
      <div className="ui-panel w-full max-w-lg rounded-3xl border border-[#d6d0c4] bg-[#faf8f3] p-8 shadow-sm sm:p-10">
        <p className="font-editorial text-6xl font-bold text-[#5e642c] sm:text-7xl">
          404
        </p>
        <h1 className="font-editorial mt-3 text-2xl font-bold text-[#241d18] sm:text-3xl">
          Página não encontrada
        </h1>
        <p className="mt-3 text-sm leading-relaxed text-[#5d534a] sm:text-base">
          O endereço que você tentou acessar não existe ou foi movido.
        </p>
        <div className="mt-7 flex justify-center">
          <Link
            to="/"
            className="btn bg-[#5e642c] text-white hover:bg-[#4b5022] border-none px-6"
          >
            <i className="fa-solid fa-house mr-2" aria-hidden="true" />
            Voltar para a Home
          </Link>
        </div>
      </div>
    </main>
  );
}
