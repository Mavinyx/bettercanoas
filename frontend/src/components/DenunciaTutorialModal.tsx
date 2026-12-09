import { useId, useState } from "react";
import ModalDialog from "./ModalDialog";

interface DenunciaTutorialModalProps {
  open: boolean;
  onClose: () => void;
}

export default function DenunciaTutorialModal({
  open,
  onClose,
}: DenunciaTutorialModalProps) {
  const titleId = useId();
  const [step, setStep] = useState<1 | 2>(1);

  function handleClose() {
    setStep(1);
    onClose();
  }

  return (
    <ModalDialog
      open={open}
      onClose={handleClose}
      ariaLabelledBy={titleId}
      maxWidthClass="max-w-xl"
    >
      <div className="space-y-5">
        <div className="flex items-start justify-between gap-3">
          <div className="space-y-1">
            <span className="inline-flex items-center gap-1.5 rounded-full bg-[#eef2e2] px-3 py-1 text-xs font-bold text-[#5e642c]">
              <i className="fa-solid fa-compass" aria-hidden="true" />
              Passo {step} de 2
            </span>
            <h2
              id={titleId}
              className="font-editorial text-2xl sm:text-3xl font-normal text-[#241d18]"
            >
              {step === 1
                ? "Como funciona o Mapa dos Bairros?"
                : "Como enviar uma denúncia"}
            </h2>
          </div>

          <button
            type="button"
            onClick={handleClose}
            className="btn btn-ghost btn-sm btn-circle text-[#6b6257] hover:text-[#241d18]"
            aria-label="Fechar tutorial"
          >
            <i className="fa-solid fa-xmark text-base" aria-hidden="true" />
          </button>
        </div>

        {step === 1 ? (
          <div className="space-y-4 text-sm text-[#241d18] leading-relaxed">
            <p className="rounded-2xl border border-[#e2dcce] bg-[#f5f1e8] p-4">
              Para tornar o cuidado com Canoas mais visual e colaborativo, cada
              bairro tem um <strong>&ldquo;Boss&rdquo; (chefão de jogo)</strong>{" "}
              no mapa. Mesmo que você não jogue videogame, é simples: pense nele
              como um <strong>termômetro da sujeira acumulada</strong> naquela
              região.
            </p>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
              <div className="rounded-2xl border border-[#e2dcce] bg-white p-3.5 space-y-1.5">
                <p className="font-bold text-[#991b1b] flex items-center gap-2">
                  <i className="fa-solid fa-heart-pulse" aria-hidden="true" />
                  Barra de vida (HP)
                </p>
                <p className="text-xs text-[#6b6257]">
                  Quanto maior a barra vermelha ou laranja, maior o acúmulo de
                  descarte irregular no bairro. Cada denúncia válida reduz essa
                  barra.
                </p>
              </div>

              <div className="rounded-2xl border border-[#e2dcce] bg-white p-3.5 space-y-1.5">
                <p className="font-bold text-[#2d5a27] flex items-center gap-2">
                  <i className="fa-solid fa-shield-heart" aria-hidden="true" />
                  Bairro &ldquo;Derrotado&rdquo;
                </p>
                <p className="text-xs text-[#6b6257]">
                  Quando a barra chega a zero, o bairro fica verde no mapa —
                  sinal de que a comunidade colaborou para limpar os focos
                  relatados.
                </p>
              </div>
            </div>

            <p className="text-xs text-[#6b6257]">
              Você pode usar os botões <strong>Todos</strong>,{" "}
              <strong>Ativos</strong> e <strong>Derrotados</strong> acima do
              mapa para visualizar a situação de cada região.
            </p>
          </div>
        ) : (
          <div className="space-y-3 text-sm text-[#241d18]">
            <div className="flex items-start gap-3 rounded-2xl border border-[#e2dcce] bg-white p-3.5">
              <span className="flex h-7 w-7 shrink-0 items-center justify-center rounded-full bg-[#5e642c] text-xs font-bold text-[#faf8f3]">
                1
              </span>
              <div>
                <p className="font-bold">Envie uma foto do foco de lixo</p>
                <p className="text-xs text-[#6b6257] mt-0.5">
                  Tire uma foto na hora ou escolha uma imagem da galeria
                  mostrando o descarte irregular.
                </p>
              </div>
            </div>

            <div className="flex items-start gap-3 rounded-2xl border border-[#e2dcce] bg-white p-3.5">
              <span className="flex h-7 w-7 shrink-0 items-center justify-center rounded-full bg-[#5e642c] text-xs font-bold text-[#faf8f3]">
                2
              </span>
              <div>
                <p className="font-bold">Marque o local em Canoas</p>
                <p className="text-xs text-[#6b6257] mt-0.5">
                  Clique em <strong>Usar minha localização</strong>, digite o
                  endereço e clique em <strong>Buscar</strong>, ou toque
                  diretamente no mapa ao lado.
                </p>
              </div>
            </div>

            <div className="flex items-start gap-3 rounded-2xl border border-[#e2dcce] bg-white p-3.5">
              <span className="flex h-7 w-7 shrink-0 items-center justify-center rounded-full bg-[#5e642c] text-xs font-bold text-[#faf8f3]">
                3
              </span>
              <div>
                <p className="font-bold">Validação automática e pontos XP</p>
                <p className="text-xs text-[#6b6257] mt-0.5">
                  Nossa IA analisa a foto na hora. Se confirmada, você causa dano
                  ao foco do bairro e ganha pontos de XP no seu perfil!
                </p>
              </div>
            </div>
          </div>
        )}

        <div className="flex flex-wrap items-center justify-between gap-2 pt-2 border-t border-[#e2dcce]">
          <button
            type="button"
            onClick={handleClose}
            className="btn btn-sm btn-ghost text-[#6b6257] hover:text-[#241d18]"
          >
            Pular tutorial
          </button>

          <div className="flex items-center gap-2">
            {step === 2 && (
              <button
                type="button"
                onClick={() => setStep(1)}
                className="btn btn-sm rounded-full border-[#d5cebe] bg-[#f5f1e8] text-[#241d18] hover:bg-[#ede7da]"
              >
                Voltar
              </button>
            )}
            {step === 1 ? (
              <button
                type="button"
                onClick={() => setStep(2)}
                className="btn btn-sm rounded-full border-none bg-[#5e642c] px-5 text-[#faf8f3] hover:bg-[#4c5123]"
              >
                Próximo
              </button>
            ) : (
              <button
                type="button"
                onClick={handleClose}
                className="btn btn-sm rounded-full border-none bg-[#5e642c] px-5 text-[#faf8f3] hover:bg-[#4c5123]"
              >
                Entendi, começar!
              </button>
            )}
          </div>
        </div>
      </div>
    </ModalDialog>
  );
}
