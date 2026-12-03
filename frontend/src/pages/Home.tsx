
import BarraBusca from '../components/BarraBusca.tsx'
import PontosColeta from '../data/pontos-coleta.json'
import type {PontoColeta} from '../types/index.ts'
import { useState } from 'react'
import CardPontoColeta from '../components/CardPontoColeta.tsx'
import PontoColetaModal from '../components/PontoColetaModal.tsx'
import Map from '../components/Map.tsx'

import '../css/pages/home.css'
function Home(){
    const pontosColeta: PontoColeta[] = PontosColeta.map((ponto) => ({
        ...ponto,
        horarioFuncionamento: ponto.horario,
    }));
    const [bairroSelecionado, setBairroSelecionado] = useState('');
    const [materialSelecionado, setMaterialSelecionado] = useState('');
    const [pontoSelecionado, setPontoSelecionado] = useState<PontoColeta | null>(null);
    const list = pontosColeta.filter((ponto) =>
        (!bairroSelecionado || ponto.bairrosProximos.includes(bairroSelecionado)) &&
        (!materialSelecionado || ponto.materiaisAceitos.includes(materialSelecionado))
    );
  
  //handlers
  const handleSelectBairro = (bairroId: string) => {
    setBairroSelecionado(bairroId);
  }
  const handleSelectMaterial = (materialId: string) => {
    setMaterialSelecionado(materialId);
  }

    return(
        <div id="home-container">
            <div id="busca-container">
                <section className="ui-panel w-full h-auto rounded-xl p-6">
                    <h2 className="mb-4 border-b-2 border-custom-secondary pb-2 text-[1.7rem] font-semibold text-custom-primary">
                       <i className="fa-solid fa-magnifying-glass mr-2" aria-hidden="true"></i>Encontre um local
                    </h2>
                    <BarraBusca 
                    bairroSelecionado={bairroSelecionado}
                    materialSelecionado={materialSelecionado}
                    onSelectBairro={(bairroId) => {
                        handleSelectBairro(bairroId);
                    }}
                    onSelectMaterial={(materialId) => {
                        handleSelectMaterial(materialId);
                    }}
                    />
                </section>

                <div className="w-full">
                    <h2 className="mb-3 px-4 py-1.5 text-2xl font-bold text-custom-primary">
                        Pontos de Coleta Encontrados
                    </h2>
                    
                    {list.length === 0 ? (
                    <p className="ui-card rounded-xl px-4 py-3 text-custom-quinary italic">
                        Nenhum ponto encontrado para os filtros selecionados.
                    </p>
                    ) : (
                    <div className="flex w-full overflow-x-auto snap-x snap-mandatory gap-4 pb-2 scrollbar scrollbar-thumb-custom-quaternary">
                        {list.map((ponto) => (
                        <div key={ponto.id} className="snap-center shrink-0 w-80">
                            <CardPontoColeta
                              ponto={ponto}
                              onSaibaMais={setPontoSelecionado}
                            />
                        </div>
                        ))}
                    </div>
                    )}
                </div>
            </div>
            <Map pontosColeta={list} />
            <PontoColetaModal
              ponto={pontoSelecionado}
              onClose={() => setPontoSelecionado(null)}
            />
         </div>
    )
}
export default Home;