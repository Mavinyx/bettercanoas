import type { Bairro, TipoColeta } from "../types/index.ts";
import { bairroService } from "../services/bairroService.ts";
import CardColetaDom from "../components/CardColetaDom.tsx";
import { useEffect, useState } from "react";
import { usePersistedState } from "../hooks/usePersistedState.ts";
import "../css/pages/coleta-domiciliar.css";

interface ColetaPrefsState {
    busca: string;
    tipoColeta: TipoColeta;
}

const COLETA_PREFS_OPTIONS = {
    version: 1,
    defaultValue: { busca: "", tipoColeta: "seletiva" } as ColetaPrefsState,
    validate: (value: unknown): value is ColetaPrefsState =>
        typeof value === "object" &&
        value !== null &&
        typeof (value as ColetaPrefsState).busca === "string" &&
        ((value as ColetaPrefsState).tipoColeta === "seletiva" ||
            (value as ColetaPrefsState).tipoColeta === "organica"),
};

export default function ColetaDomiciliar(){
    const [bairros, setBairros] = useState<Bairro[]>([]);
    const [carregando, setCarregando] = useState(true);
    const [erro, setErro] = useState<string | null>(null);
    const [prefs, setPrefs] = usePersistedState<ColetaPrefsState>(
        "coleta-prefs",
        COLETA_PREFS_OPTIONS
    );
    const busca = prefs.busca;
    const setBusca = (value: string) =>
        setPrefs((prev) => ({ ...prev, busca: value }));
    const [sugestoes,setSugestoes] = useState(false);

    useEffect(() => {
        let cancelled = false;
        bairroService
            .getBairros()
            .then((data) => {
                if (!cancelled) {
                    setBairros(data);
                    setErro(null);
                }
            })
            .catch(() => {
                if (!cancelled) {
                    setErro("Não foi possível carregar os horários de coleta dos bairros.");
                }
            })
            .finally(() => {
                if (!cancelled) {
                    setCarregando(false);
                }
            });
        return () => {
            cancelled = true;
        };
    }, []);

    const tipoColeta = prefs.tipoColeta;
    const setTipoColeta = (value: TipoColeta) =>
        setPrefs((prev) => ({ ...prev, tipoColeta: value }));
    const bairrosFiltrados = bairros.filter((bairro)=>
        bairro.nome.toLowerCase().includes(busca.toLowerCase())
    )
    const [bairroSelecionado, setBairro] = useState<Bairro | null>(null);
    const turnosSelecionados = bairroSelecionado
        ? tipoColeta === "seletiva"
            ? bairroSelecionado.turnoSeletiva
            : bairroSelecionado.turnoOrganica
        : null;
    console.log(turnosSelecionados);
    return (
        <main className="coleta-page">
            <section className="coleta-info ui-panel rounded-box p-6">
                <div className="flex flex-col gap-2 items-center text-center text-custom-primary">
                    <i className="fa-solid fa-truck text-3xl font-bold" aria-hidden="true"></i>
                    <h2 className="text-3xl font-bold">Coleta {tipoColeta === "seletiva" ? "Seletiva" : "Orgânica"}</h2>  
                    <p className="text-sm text-custom-quinary">Consulte os horários oficiais do recolhimento domiciliar e seletivo no seu bairro!</p> 
                </div>

                
                <label htmlFor="tipo-coleta" className="text-sm font-semibold text-[#8f3f31]">Tipo de coleta</label>
                <select
                    id="tipo-coleta"
                    value={tipoColeta}
                    onChange={(event) => setTipoColeta(
                        event.target.value === "organica" ? "organica" : "seletiva"
                    )}
                    className="select border-[#d98472] bg-[#f9dcd4] font-medium text-[#4a1f18] shadow-xs transition-colors hover:bg-[#f4cec4] focus:border-[#b85e50] focus:bg-[#fdf0ec] focus:outline-[#b85e50]"
                >
                    <option value="seletiva">Coleta seletiva</option>
                    <option value="organica">Lixo orgânico</option>
                </select>

                <div className="relative w-full">
                    <input
                        type="text"
                        placeholder="Digite o nome do seu Bairro"
                        value={busca}
                        onChange={(event) => setBusca(event.target.value)}
                        onFocus={() => setSugestoes(true)}
                        className="input input-bordered w-full border-[#d49e72] bg-[#faecdc] text-custom-quinary placeholder:text-[#6e452d] transition-colors focus:border-[#9e5438] focus:bg-[#fdf7f0] focus:outline-none"
                    />

                    {sugestoes && busca.trim() !== "" && (
                        <ul className="absolute left-0 top-full z-20 mt-2 max-h-56 w-full overflow-y-auto rounded-box border border-[#c5cec7] bg-white p-1 shadow-xl">
                            {bairrosFiltrados.length > 0 ? bairrosFiltrados.map((bairro) => (
                                <li key={bairro.slug}>
                                    <button
                                        type="button"
                                        onClick={() => {
                                            setBusca(bairro.nome)
                                            setSugestoes(false)
                                        }}
                                        className="w-full rounded-md px-3 py-2 text-left text-sm text-custom-quinary transition-colors hover:bg-custom-secondary/70"
                                    >
                                        <i className="fa-solid fa-location-dot mr-2 text-custom-primary"></i>
                                        {bairro.nome}
                                    </button>
                                </li>
                            )) : (
                                <li className="px-3 py-2 text-sm text-custom-quinary">Nenhum bairro encontrado</li>
                            )}
                        </ul>
                    )}
                </div>
                <div className="mt-8 flex flex-col gap-3">
                    <p className="inline-flex items-center gap-2 rounded-full border border-amber-300 bg-amber-100 px-3 py-2 font-semibold text-amber-950">
                        <i className="fa-solid fa-sun" aria-hidden="true"></i>Turno Diurno
                        <span className="ml-auto rounded-full bg-amber-300 px-2.5 py-0.5 text-sm font-bold text-amber-950">07:00 às 15:20</span>
                    </p>
                    <p className="inline-flex items-center gap-2 rounded-full border border-[#172c48] bg-[#1e3a5f] px-3 py-2 font-semibold text-white">
                        <i className="fa-solid fa-moon" aria-hidden="true"></i>Turno Noturno
                        <span className="ml-auto rounded-full bg-[#0f223a] px-2.5 py-0.5 text-sm font-bold text-white">16:00 às 00:20</span>
                    </p>
                </div>
            </section>
            <div className="coleta-bairros-grid rounded-box p-2">
            {carregando ? (
                <p className="col-span-full self-start rounded-box border border-[#c5cec7] bg-white px-4 py-3 font-medium text-custom-quinary shadow-sm">
                    Carregando bairros...
                </p>
            ) : erro ? (
                <p className="col-span-full self-start rounded-box border border-[#d98472] bg-white px-4 py-3 font-medium text-[#8f3f31] shadow-sm">
                    {erro}
                </p>
            ) : bairrosFiltrados.length > 0 ? (bairrosFiltrados.map((bairro)=>(
                <CardColetaDom 
                key={bairro.slug} 
                bairro={bairro} 
                tipoColeta={tipoColeta}
                onSelecionar={setBairro}
                />
            ))
            ):(<p className="col-span-full self-start rounded-box border border-[#c5cec7] bg-white px-4 py-3 font-medium text-custom-quinary shadow-sm">Nenhum bairro encontrado.</p>)}
            </div>
            <dialog open={Boolean(bairroSelecionado)} className="modal">
                <div className="modal-box relative border border-[#c5cec7] bg-white text-custom-quinary shadow-xl">
                    <button
                        type="button"
                        onClick={() => setBairro(null)}
                        className="btn btn-sm btn-circle btn-ghost absolute right-2 top-2 text-custom-quinary"
                        aria-label="Fechar diálogo"
                    >
                        x
                    </button>
                    <h2 className="mb-4 text-2xl font-bold text-custom-primary">
                        Turnos de coleta: {bairroSelecionado?.nome}
                    </h2>
                    <div className="space-y-3">
                        {turnosSelecionados && Object.entries(turnosSelecionados).length > 0 ? (
                            Object.entries(turnosSelecionados).map(([dia, turnos]) => (
                                <div key={dia} className="flex items-center justify-between gap-4 border-b border-custom-secondary py-2 last:border-b-0">
                                    <span className="font-semibold text-custom-primary">{dia}</span>
                                    <div className="flex flex-wrap justify-end gap-2">
                                        {turnos.map((turno) => (
                                            <span key={turno} className="badge badge-outline border-custom-primary text-custom-primary">
                                                {turno}
                                            </span>
                                        ))}
                                    </div>
                                </div>
                            ))
                        ) : (
                            <p className="text-custom-quinary">Não há turnos cadastrados para este tipo de coleta.</p>
                        )}
                    </div>
                </div>
            </dialog>
        </main>
    )
}
