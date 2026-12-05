import type { Bairro, TipoColeta } from "../types";
interface ICardeColetaDom{
    bairro: Bairro;
    tipoColeta: TipoColeta;
    onSelecionar: (bairro: Bairro) => void;
}
const DIA_BADGE_CLASS =
    "rounded-md border border-[#c5cec7] bg-custom-secondary px-3 py-1 text-sm font-medium text-custom-quinary";

function CardColetaDom({bairro, tipoColeta, onSelecionar}: ICardeColetaDom){
    const dias = tipoColeta === "seletiva" ? bairro.diasSeletiva : bairro.diasOrganica;

    return(
        <div className="card h-50 w-[260px] shrink-0">
            <div className="card-body ui-card h-full rounded-box text-custom-quinary">
            <h2 className="flex items-center gap-2 text-xl font-semibold text-custom-quinary">
                <i className="fa-solid fa-location-dot text-custom-primary" aria-hidden="true"></i>
                <span>{bairro.nome}</span>
            </h2>
            <div className="flex flex-wrap gap-2" aria-label="Dias de coleta">
                {dias.length ? dias.map((dia) => (
                    <span
                        key={dia}
                        className={DIA_BADGE_CLASS}
                    >
                        {dia}
                    </span>
                )) : (
                    <span className={DIA_BADGE_CLASS}>
                        A consultar
                    </span>
                )}
            </div>
            <button
                type="button"
                className="mt-auto cursor-pointer text-sm font-bold text-custom-primary transition-colors hover:text-custom-quinary hover:underline"
                onClick={() => onSelecionar(bairro)}
            >
                Clique para Consultar Turnos
            </button>
            </div>
        </div>
    )
}
export default CardColetaDom;